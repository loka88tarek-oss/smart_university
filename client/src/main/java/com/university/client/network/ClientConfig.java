package com.university.client.network;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Where the client connects to.
 *
 * Reads {@code client.server.host} and {@code client.server.port} from
 * {@code config.properties}. The file is searched from the current directory
 * upwards (same rule the server uses), so it works whether the client is
 * started from the repo root or from the {@code client/} folder.
 * If the file or a key is missing, or the port is invalid, it falls back to
 * {@code localhost:5000}.
 */
public final class ClientConfig {

    public static final String DEFAULT_HOST = "localhost";
    public static final int DEFAULT_PORT = 5000;

    private static final String HOST_KEY = "client.server.host";
    private static final String PORT_KEY = "client.server.port";

    private final String host;
    private final int port;

    ClientConfig(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String host() { return host; }
    public int port() { return port; }

    /** Loads the config, searching upwards from the current working directory. */
    public static ClientConfig load() {
        return load(Path.of("").toAbsolutePath());
    }

    /** Same as {@link #load()}, but starts the search from {@code startDir}. */
    static ClientConfig load(Path startDir) {
        Path dir = startDir;
        while (dir != null) {
            Path file = dir.resolve("config.properties");
            if (Files.isRegularFile(file)) {
                try (InputStream in = Files.newInputStream(file)) {
                    Properties p = new Properties();
                    p.load(in);
                    return from(p);
                } catch (IOException e) {
                    return defaults();
                }
            }
            dir = dir.getParent();
        }
        return defaults();
    }

    static ClientConfig from(Properties p) {
        String host = p.getProperty(HOST_KEY, DEFAULT_HOST).trim();
        if (host.isEmpty()) host = DEFAULT_HOST;

        int port = DEFAULT_PORT;
        try {
            int parsed = Integer.parseInt(p.getProperty(PORT_KEY, "").trim());
            if (parsed >= 1 && parsed <= 65535) port = parsed;
        } catch (NumberFormatException ignored) {
            // missing or not a number -> keep the default
        }
        return new ClientConfig(host, port);
    }

    private static ClientConfig defaults() {
        return new ClientConfig(DEFAULT_HOST, DEFAULT_PORT);
    }
}
