package com.university.client.ui;

import com.university.client.network.ServerConnection;
import com.university.common.protocol.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.*;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/** Shared helpers for the student screens. */
final class Ui {

    /** Sends without blocking the window; onOk runs only on success. */
    static void call(Request request, Consumer<Response> onOk) {
        ServerConnection.getInstance().sendAsync(request,
                response -> {
                    if (!response.isSuccess()) {
                        error(text(response));
                        return;
                    }
                    try {
                        onOk.accept(response);
                    } catch (RuntimeException e) {
                        error("The server sent data in an unexpected format.");
                    }
                },
                failure -> error("Connection to the server was lost. Log out and log in again."));
    }

    private static String text(Response r) {
        String code = r.code == null ? "" : r.code;
        switch (code) {
            case ErrorCode.COURSE_FULL: return "This course has no available seats.";
            case ErrorCode.ALREADY_REGISTERED: return "You are already registered in this course.";
            case ErrorCode.NOT_LOGGED_IN: return "Please log in again.";
            case ErrorCode.NOT_AUTHORIZED: return "You are not allowed to do this.";
            case ErrorCode.NOT_FOUND: return "This record no longer exists.";
            case ErrorCode.DB_ERROR:
            case ErrorCode.SERVER_ERROR: return "Server problem. Try again later.";
            default: return r.message;
        }
    }

    /** Returns an empty list if the server did not send a list. */
    static <T> List<T> list(Response r, Class<T> type) {
        return r.data != null && r.data.isJsonArray() ? r.getDataList(type) : List.of();
    }

    static <T> TableColumn<T, Object> column(String title, int width, Function<T, Object> value) {
        TableColumn<T, Object> c = new TableColumn<>(title);
        c.setPrefWidth(width);
        c.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(value.apply(cell.getValue())));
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
                .showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }
}
