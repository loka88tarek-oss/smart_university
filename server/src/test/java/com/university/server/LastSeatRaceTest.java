package com.university.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.university.common.protocol.ErrorCode;
import com.university.common.protocol.MessageIO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import com.university.common.protocol.Response;
import com.university.database.DBConnection;
import com.university.database.dao.CourseDAO;
import com.university.database.dao.jdbc.JdbcCourseDAO;
import com.university.database.dao.jdbc.JdbcUserDAO;
import com.university.server.service.AuthService;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

/** Three clients, connected over real sockets, race for the only seat in a course. */
class LastSeatRaceTest {

    private static final int ROUNDS = 20;

    @Test
    void onlyOneClientGetsTheLastSeat() throws Exception {
        Assumptions.assumeTrue(databaseAvailable(), "Database is not available");

        CourseDAO courses = new JdbcCourseDAO();
        Dispatcher dispatcher = new Dispatcher(new AuthService(new JdbcUserDAO()));
        ExecutorService pool = Executors.newCachedThreadPool();
        List<Client> clients = new ArrayList<>();

        try (ServerSocket server = new ServerSocket(0)) {
            for (String username : List.of("student1", "student2", "student3")) {
                Client client = new Client(server.getLocalPort());
                clients.add(client);
                pool.execute(new ClientHandler(server.accept(), dispatcher));
                Response login = client.send(Request.of(Op.LOGIN)
                        .with("username", username).with("password", "1234"));
                assertTrue(login.isSuccess(), login.message);
            }

            for (int round = 0; round < ROUNDS; round++) {
                int courseId = courses.addCourse(
                        "Race Test", null, "CS", "Mon 10:00-11:00", 1, null).courseId;
                try {
                    CyclicBarrier start = new CyclicBarrier(clients.size());
                    List<Future<Response>> futures = new ArrayList<>();
                    for (Client client : clients) {
                        futures.add(pool.submit(() -> {
                            start.await(5, TimeUnit.SECONDS);
                            return client.send(Request.of(Op.REGISTER_COURSE).with("courseId", courseId));
                        }));
                    }
                    int won = 0;
                    int full = 0;
                    for (Future<Response> future : futures) {
                        Response r = future.get(15, TimeUnit.SECONDS);
                        if (r.isSuccess()) won++;
                        else if (ErrorCode.COURSE_FULL.equals(r.code)) full++;
                    }
                    assertEquals(1, won, "winners in round " + round);
                    assertEquals(clients.size() - 1, full, "COURSE_FULL replies in round " + round);
                    assertEquals(1, courses.getCourse(courseId).enrolled);
                } finally {
                    delete(courseId);
                }
            }
        } finally {
            for (Client client : clients) client.socket.close();
            pool.shutdown();
        }
    }

    private static boolean databaseAvailable() {
        try (Connection con = DBConnection.getConnection()) {
            return con.isValid(2);
        } catch (Exception e) {
            return false;
        }
    }

    private static void delete(int courseId) throws Exception {
        try (Connection con = DBConnection.getConnection()) {
            for (String sql : List.of("DELETE FROM Enrollments WHERE course_id = ?",
                    "DELETE FROM Courses WHERE course_id = ?")) {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, courseId);
                    ps.executeUpdate();
                }
            }
        }
    }

    private static final class Client {
        final Socket socket;
        private final DataInputStream in;
        private final DataOutputStream out;

        Client(int port) throws IOException {
            socket = new Socket("localhost", port);
            socket.setSoTimeout(10_000);
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());
        }

        Response send(Request request) throws IOException {
            MessageIO.writeRequest(out, request);
            return MessageIO.readResponse(in);
        }
    }
}