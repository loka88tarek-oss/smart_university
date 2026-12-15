package com.university.server.mock;

import com.google.gson.JsonParseException;
import com.university.common.protocol.*;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;

/**
 * Fake server for the UI team. NO database. Returns hard-coded data.
 * Run main(), then point the client at localhost:5000.
 * LOGIN: any username works; password "wrong" -> INVALID_CREDENTIALS.
 */
public class MockServer {

    public static final int PORT = 5000;

    public static void main(String[] args) throws IOException {
        try (ServerSocket server = new ServerSocket(PORT)) {
            System.out.println("MockServer listening on port " + PORT);
            while (true) {
                Socket client = server.accept();
                System.out.println("Client connected: " + client.getRemoteSocketAddress());
                Thread t = new Thread(() -> handle(client), "mock-client");
                t.setDaemon(true);
                t.start();
            }
        }
    }

    private static void handle(Socket socket) {
        try (socket;
             DataInputStream in = new DataInputStream(new BufferedInputStream(socket.getInputStream()));
             DataOutputStream out = new DataOutputStream(new BufferedOutputStream(socket.getOutputStream()))) {
            while (true) {
                Response resp;
                try {
                    Request req = MessageIO.readRequest(in);
                    resp = respond(req);
                } catch (JsonParseException e) {
                    // bad JSON: reply INVALID_REQUEST, keep the connection open
                    resp = Response.error(0, ErrorCode.INVALID_REQUEST, "Malformed JSON");
                }
                MessageIO.writeResponse(out, resp);
            }
        } catch (EOFException e) {
            System.out.println("Client disconnected");
        } catch (IOException e) {
            System.out.println("Connection closed: " + e.getMessage());
        }
    }

    private static Response respond(Request req) {
        int id = req.requestId;
        String op = req.op == null ? "" : req.op;

        switch (op) {
            case Op.LOGIN: {
                String password = req.data.has("password") && !req.data.get("password").isJsonNull()
                        ? req.data.get("password").getAsString() : "";
                if (password.equals("wrong")) {
                    return Response.error(id, ErrorCode.INVALID_CREDENTIALS, "Wrong username or password");
                }
                Map<String, Object> user = new LinkedHashMap<>();
                user.put("id", 1);
                user.put("username", "student1");
                user.put("fullName", "Test Student");
                user.put("role", "STUDENT");
                return Response.ok(id, "Logged in", (Object) user);
            }
            case Op.GET_COURSES: {
                List<Map<String, Object>> courses = new ArrayList<>();
                courses.add(course(1, "CS101", "Intro to Programming", 30, 12));
                courses.add(course(2, "CS201", "Data Structures", 25, 25));
                courses.add(course(3, "MA101", "Calculus I", 40, 8));
                return Response.ok(id, "OK", (Object) courses);
            }
            case "":
                return Response.error(id, ErrorCode.INVALID_REQUEST, "Missing op");
            default:
                // Anything else: generic success so the UI can keep going
                return Response.ok(id, "Mock OK for " + op, (Object) new LinkedHashMap<String, Object>());
        }
    }

    private static Map<String, Object> course(int id, String code, String name, int cap, int enrolled) {
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("id", id);
        c.put("code", code);
        c.put("name", name);
        c.put("capacity", cap);
        c.put("enrolled", enrolled);
        return c;
    }
}
