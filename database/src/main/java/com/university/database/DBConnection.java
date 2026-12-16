package com.university.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DBConnection {
    private static Properties config;

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        Properties p = config();
        return DriverManager.getConnection(
                p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password"));
    }

    private static synchronized Properties config() throws SQLException {
        if (config == null) {
            Path dir = Paths.get("").toAbsolutePath();
            while (dir != null) {
                Path file = dir.resolve("config.properties");
                if (Files.isRegularFile(file)) {
                    Properties p = new Properties();
                    try (InputStream in = Files.newInputStream(file)) {
                        p.load(in);
                    } catch (IOException e) {
                        throw new SQLException("Cannot read " + file, e);
                    }
                    config = p;
                    return config;
                }
                dir = dir.getParent();
            }
            throw new SQLException("config.properties not found");
        }
        return config;
    }
}
