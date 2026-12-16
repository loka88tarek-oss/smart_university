package com.university.client.network;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClientConfigTest {

    @Test
    void usesDefaultsWhenKeysMissing() {
        ClientConfig c = ClientConfig.from(new Properties());
        assertEquals("localhost", c.host());
        assertEquals(5000, c.port());
    }

    @Test
    void readsHostAndPort() {
        Properties p = new Properties();
        p.setProperty("client.server.host", " 192.168.1.20 ");
        p.setProperty("client.server.port", "6001");
        ClientConfig c = ClientConfig.from(p);
        assertEquals("192.168.1.20", c.host());
        assertEquals(6001, c.port());
    }

    @Test
    void invalidPortFallsBackToDefault() {
        Properties p = new Properties();
        p.setProperty("client.server.port", "abc");
        assertEquals(5000, ClientConfig.from(p).port());
        p.setProperty("client.server.port", "70000");
        assertEquals(5000, ClientConfig.from(p).port());
    }

    @Test
    void findsConfigInParentDirectory(@TempDir Path tmp) throws IOException {
        Files.writeString(tmp.resolve("config.properties"),
                "client.server.host=example.org\nclient.server.port=7000\n");
        Path child = Files.createDirectories(tmp.resolve("client/sub"));
        ClientConfig c = ClientConfig.load(child);
        assertEquals("example.org", c.host());
        assertEquals(7000, c.port());
    }
}
