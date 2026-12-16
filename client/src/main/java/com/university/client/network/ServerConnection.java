package com.university.client.network;

import com.google.gson.JsonParseException;
import com.university.common.protocol.MessageIO;
import com.university.common.protocol.Request;
import com.university.common.protocol.Response;
import javafx.application.Platform;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * Single TCP connection to the server. All I/O runs on ONE background thread,
 * so requests/responses never interleave and the JavaFX thread is never blocked.
 */
public class ServerConnection {

    private static final int CONNECT_TIMEOUT_MS = 5_000;
    private static final int READ_TIMEOUT_MS = 15_000;

    private static final ServerConnection INSTANCE = new ServerConnection();
    public static ServerConnection getInstance() { return INSTANCE; }

    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "server-connection-io");
        t.setDaemon(true);
        return t;
    });
    private final AtomicInteger nextRequestId = new AtomicInteger(1);

    private volatile Socket socket;
    private DataInputStream in;
    private DataOutputStream out;

    private ServerConnection() { }

    /** Connects using host/port from config.properties. Call it off the FX thread. */
    public void connect() throws IOException {
        connect(ClientConfig.getHost(), ClientConfig.getPort());
    }

    /** Connects (blocking). Call it off the FX thread. */
    public synchronized void connect(String host, int port) throws IOException {
        close();
        Socket s = new Socket();
        s.connect(new InetSocketAddress(host, port), CONNECT_TIMEOUT_MS);
        s.setSoTimeout(READ_TIMEOUT_MS);
        this.socket = s;
        this.in = new DataInputStream(new BufferedInputStream(s.getInputStream()));
        this.out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()));
    }

    public boolean isConnected() {
        Socket s = socket;
        return s != null && s.isConnected() && !s.isClosed();
    }

    /** Core call: future completes with the Response, or fails with IOException. */
    public CompletableFuture<Response> send(Request request) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (!isConnected()) throw new IOException("Not connected to server");
                int id = nextRequestId.getAndIncrement();
                request.requestId = id;
                MessageIO.writeRequest(out, request);   // flushes internally
                Response response = MessageIO.readResponse(in);
                if (response.requestId != id) {
                    throw new IOException("requestId mismatch: sent " + id
                            + " got " + response.requestId);
                }
                return response;
            } catch (IOException | JsonParseException e) {
                // After a timeout / bad frame the stream is out of sync -> drop the connection.
                close();
                throw new CompletionException(
                        e instanceof IOException ? e : new IOException(e.getMessage(), e));
            }
        }, executor);
    }

    /** UI-friendly: callbacks always run on the JavaFX Application Thread. */
    public void sendAsync(Request request,
                          Consumer<Response> onResponse,
                          Consumer<Throwable> onFailure) {
        send(request).whenComplete((resp, err) -> Platform.runLater(() -> {
            if (err != null) {
                Throwable cause = (err instanceof CompletionException && err.getCause() != null)
                        ? err.getCause() : err;
                onFailure.accept(cause);
            } else {
                onResponse.accept(resp);
            }
        }));
    }

    public synchronized void close() {
        try { if (socket != null) socket.close(); } catch (IOException ignored) { }
        socket = null; in = null; out = null;
    }
}