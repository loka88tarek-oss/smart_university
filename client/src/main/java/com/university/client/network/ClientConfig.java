package com.university.client.network;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class ClientConfig {

    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 5000;

    private static final Properties props = load();

    private static Properties load() {
        Properties p = new Properties();
        // IntelliJ may run from the module folder or the project root
        for (String location : new String[]{"config.properties", "../config.properties"}) {
            Path path = Path.of(location);
            if (Files.exists(path)) {
                try (InputStream in = Files.newInputStream(path)) {
                    p.load(in);
                    return p;
                } catch (IOException e) {
                    System.err.println("Could not read " + path + ": " + e.getMessage());
                }
            }
        }
        System.err.println("config.properties not found, using defaults.");
        return p;
    }

    public static String getHost() {
        return props.getProperty("client.server.host", DEFAULT_HOST).trim();
    }

    public static int getPort() {
        try {
            return Integer.parseInt(props.getProperty("client.server.port", String.valueOf(DEFAULT_PORT)).trim());
        } catch (NumberFormatException e) {
            return DEFAULT_PORT;
        }
    }
}
