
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

public class ServerConnection {

    private static final int CONNECT_TIMEOUT_MS = 5_000;
    private static final int READ_TIMEOUT_MS = 15_000;

    private static final ServerConnection INSTANCE = new ServerConnection();

    public static ServerConnection getInstance() {
        return INSTANCE;
    }

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor(r -> {
                Thread t = new Thread(r, "server-connection-io");
                t.setDaemon(true);
                return t;
            });

    private final AtomicInteger nextRequestId = new AtomicInteger(1);

    private volatile Socket socket;
    private DataInputStream in;
    private DataOutputStream out;

    private ServerConnection() {}

    /**
     * Connects using host/port from config.properties.
     */
    public void connect() throws IOException {
        connect(ClientConfig.getHost(), ClientConfig.getPort());
    }

    /**
     * Establishes the TCP connection.
     * Must be called outside the JavaFX Application Thread.
     */
    public synchronized void connect(String host, int port)
            throws IOException {

        close();

        Socket newSocket = new Socket();

        try {
            newSocket.connect(
                    new InetSocketAddress(host, port),
                    CONNECT_TIMEOUT_MS
            );

            newSocket.setSoTimeout(READ_TIMEOUT_MS);

            DataInputStream newIn = new DataInputStream(
                    new BufferedInputStream(newSocket.getInputStream())
            );

            DataOutputStream newOut = new DataOutputStream(
                    new BufferedOutputStream(newSocket.getOutputStream())
            );

            socket = newSocket;
            in = newIn;
            out = newOut;

        } catch (IOException ex) {
            try {
                newSocket.close();
            } catch (IOException ignored) {
            }

            throw ex;
        }
    }

    public boolean isConnected() {
        Socket s = socket;
        return s != null && s.isConnected() && !s.isClosed();
    }

    /**
     * Sends a request asynchronously and returns its response.
     */
    public CompletableFuture<Response> send(Request request) {

        if (request == null) {
            return CompletableFuture.failedFuture(
                    new IllegalArgumentException("Request cannot be null")
            );
        }

        return CompletableFuture.supplyAsync(() -> {
            try {
                if (!isConnected()) {
                    throw new IOException("Not connected to server");
                }

                int id = nextRequestId.getAndIncrement();
                request.requestId = id;

                MessageIO.writeRequest(out, request);

                Response response = MessageIO.readResponse(in);

                if (response.requestId != id) {
                    throw new IOException(
                            "requestId mismatch: sent " + id
                                    + " got " + response.requestId
                    );
                }

                return response;

            } catch (IOException | JsonParseException ex) {
                close();

                throw new CompletionException(
                        ex instanceof IOException
                                ? ex
                                : new IOException(ex.getMessage(), ex)
                );
            }
        }, executor);
    }

    /**
     * UI-friendly method.
     * Callbacks always run on the JavaFX Application Thread.
     */
    public void sendAsync(
            Request request,
            Consumer<Response> onResponse,
            Consumer<Throwable> onFailure) {

        send(request).whenComplete((response, error) -> {

            Platform.runLater(() -> {

                if (error != null) {
                    Throwable cause = error;

                    while (cause instanceof CompletionException
                            && cause.getCause() != null) {
                        cause = cause.getCause();
                    }

                    onFailure.accept(cause);

                } else {
                    onResponse.accept(response);
                }
            });
        });
    }

    /**
     * Closes the TCP connection.
     */
    public synchronized void close() {
        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException ignored) {
        } finally {
            socket = null;
            in = null;
            out = null;
        }
    }
}
