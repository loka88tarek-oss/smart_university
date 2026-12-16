
package com.university.client.network;

import com.university.common.protocol.Request;
import com.university.common.protocol.Response;
import javafx.concurrent.Task;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadFactory;

/**
 * Runs server requests in the background
 * without blocking the JavaFX Application Thread.
 */
public class AsyncTask extends Task<Response> {

    private static final ExecutorService EXECUTOR =
            Executors.newFixedThreadPool(4, new ThreadFactory() {
                private int count = 1;

                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "client-async-" + count++);
                    t.setDaemon(true);
                    return t;
                }
            });

    private final Request request;

    public AsyncTask(Request request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }

        this.request = request;
    }

    @Override
    protected Response call() throws Exception {

        if (isCancelled()) {
            throw new InterruptedException("Task was cancelled");
        }

        try {
            return ServerConnection.getInstance()
                    .send(request)
                    .get();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw e;

        } catch (ExecutionException e) {
            Throwable cause = e.getCause();

            if (cause instanceof Exception) {
                throw (Exception) cause;
            }

            throw new RuntimeException("Server request failed", cause);
        }
    }

    /**
     * Starts the task in a background thread.
     * Must be called from the JavaFX Application Thread.
     */
    public void start() {
        EXECUTOR.execute(this);
    }

    /**
     * Shuts down the background executor.
     */
    public static void shutdown() {
        EXECUTOR.shutdown();
    }
}
