package com.university.server;

import com.university.database.dao.jdbc.JdbcUserDAO;
import com.university.server.service.AuthService;

import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Entry point: accepts clients and gives each one its own ClientHandler. */
public class Server {

    /** A connection with no requests for this long is closed. */
    private static final int IDLE_TIMEOUT_MS = 30 * 60 * 1000;

    public static void main(String[] args) throws IOException {
        int port = readPort();
        Dispatcher dispatcher = new Dispatcher(new AuthService(new JdbcUserDAO()));
        // One thread per connected client (Person 5 may tune the pool).
        ExecutorService pool = Executors.newCachedThreadPool();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server listening on port " + port);
            while (true) {
                try {
                    Socket client = serverSocket.accept();
                    try {
                        client.setSoTimeout(IDLE_TIMEOUT_MS);
                        pool.execute(new ClientHandler(client, dispatcher));
                    } catch (IOException e) {
                        client.close();
                        throw e;
                    }
                } catch (IOException e) {
                    // One bad connection must not stop the server.
                    System.err.println("Could not accept a client: " + e.getMessage());
                    pause();
                }
            }
        } finally {
            pool.shutdown();
        }
    }

    /** Avoids a busy loop if accept() keeps failing. */
    private static void pause() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** server.port from config.properties (searched upwards), 5000 if missing. */
    private static int readPort() throws IOException {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null) {
            Path file = dir.resolve("config.properties");
            if (Files.isRegularFile(file)) {
                Properties p = new Properties();
                try (InputStream in = Files.newInputStream(file)) {
                    p.load(in);
                }
                return Integer.parseInt(p.getProperty("server.port", "5000").trim());
            }
            dir = dir.getParent();
        }
        return 5000;
    }
}