
package com.university.client.ui;

import com.university.client.network.AsyncTask;
import com.university.client.network.ServerConnection;
import com.university.common.protocol.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.Node;
import javafx.scene.control.*;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Shared helpers for the student screens.
 */
public final class Ui {

    /**
     * App sets this to return to the login screen
     * when the session or connection is lost.
     */
    public static Runnable onSessionLost = () -> {};

    private Ui() {}

    /**
     * Sends the request inside an AsyncTask.
     * onOk runs on the JavaFX Application Thread.
     */
    static void call(Request request,
                     Consumer<Response> onOk,
                     Node... busy) {

        setDisabled(busy, true);

        AsyncTask task = new AsyncTask(request);

        task.setOnSucceeded(e -> {
            setDisabled(busy, false);

            Response response = task.getValue();

            if (response == null) {
                error("The server returned an empty response.");
                return;
            }

            if (!response.isSuccess()) {
                handleError(response);
                return;
            }

            try {
                onOk.accept(response);
            } catch (RuntimeException ex) {
                ex.printStackTrace();
                error("The server sent data in an unexpected format.");
            }
        });

        task.setOnFailed(e -> {
            setDisabled(busy, false);

            Throwable ex = task.getException();

            if (ex instanceof IOException) {
                connectionLost();
            } else if (ex instanceof CancellationException) {
                error("The request was cancelled.");
            } else {
                if (ex != null) {
                    ex.printStackTrace();
                }
                error("An unexpected error occurred. Please try again.");
            }
        });

        task.start();
    }

    private static void setDisabled(Node[] nodes, boolean value) {
        if (nodes == null) return;

        for (Node n : nodes) {
            if (n != null) {
                n.setDisable(value);
            }
        }
    }

    private static void handleError(Response r) {
        error(text(r));

        if (ErrorCode.NOT_LOGGED_IN.equals(r.code)) {
            onSessionLost.run();
        }
    }

    private static void connectionLost() {
        ServerConnection.getInstance().close();

        error("Connection to the server was lost. Please log in again.");

        onSessionLost.run();
    }

    /**
     * Converts a failed Response into a user-friendly message.
     */
    static String text(Response r) {
        String code = r.code == null ? "" : r.code;

        switch (code) {
            case ErrorCode.INVALID_CREDENTIALS:
                return "Wrong username or password.";

            case ErrorCode.INVALID_REQUEST:
                return "The request was not valid. Please try again.";

            case ErrorCode.VALIDATION_ERROR:
                return Objects.toString(
                        r.message,
                        "Please check the data you entered."
                );

            case ErrorCode.COURSE_FULL:
                return "This course has no available seats.";

            case ErrorCode.ALREADY_REGISTERED:
                return "You are already registered in this course.";

            case ErrorCode.DUPLICATE:
                return "This record already exists.";

            case ErrorCode.CONFLICT:
                return "This action conflicts with the current data. Refresh and try again.";

            case ErrorCode.NOT_LOGGED_IN:
                return "Please log in again.";

            case ErrorCode.NOT_AUTHORIZED:
                return "You are not allowed to do this.";

            case ErrorCode.NOT_FOUND:
                return "This record no longer exists.";

            case ErrorCode.DB_ERROR:
            case ErrorCode.SERVER_ERROR:
                return "Server problem. Try again later.";

            default:
                return r.message == null
                        ? "Something went wrong."
                        : r.message;
        }
    }

    /**
     * Returns an empty list if the server did not send a list.
     */
    static <T> List<T> list(Response r, Class<T> type) {
        return r.data != null && r.data.isJsonArray()
                ? r.getDataList(type)
                : List.of();
    }

    static <T> TableColumn<T, Object> column(
            String title,
            int width,
            Function<T, Object> value) {

        TableColumn<T, Object> c = new TableColumn<>(title);
        c.setPrefWidth(width);
        c.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(
                        value.apply(cell.getValue())
                )
        );
        return c;
    }

    static void info(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).show();
    }

    static void error(String message) {
        new Alert(Alert.AlertType.ERROR, message).show();
    }

    static boolean confirm(String message) {
        return new Alert(Alert.AlertType.CONFIRMATION, message)
                .showAndWait()
                .filter(b -> b == ButtonType.OK)
                .isPresent();
    }
}
