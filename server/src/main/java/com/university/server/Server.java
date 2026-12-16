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

    public static void main(String[] args) throws IOException {
        int port = readPort();
        Dispatcher dispatcher = new Dispatcher(new AuthService(new JdbcUserDAO()));
        // One thread per connected client (Person 5 may tune the pool).
        ExecutorService pool = Executors.newCachedThreadPool();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server listening on port " + port);
            while (true) {
                Socket client = serverSocket.accept();
                pool.execute(new ClientHandler(client, dispatcher));
            }
        } finally {
            pool.shutdown();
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
