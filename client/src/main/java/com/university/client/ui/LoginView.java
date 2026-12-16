package com.university.client.ui;

import com.university.client.network.AsyncTask;
import com.university.client.network.ServerConnection;
import com.university.common.model.UserDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import com.university.common.protocol.Response;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class LoginView {


    private final TextField username = new TextField();
    private final PasswordField password = new PasswordField();
    private final Button loginButton = new Button("Log in");
    private final Label message = new Label();
    private final VBox root;
    private final Consumer<UserDTO> onLogin;

    public LoginView(Consumer<UserDTO> onLogin) {
        this.onLogin = onLogin;

        username.setPromptText("Username");
        password.setPromptText("Password");
        username.setMaxWidth(250);
        password.setMaxWidth(250);
        loginButton.setDefaultButton(true);   // Enter key logs in
        loginButton.setOnAction(e -> login());
        message.setStyle("-fx-text-fill: #fde68a;");

        Label title = new Label("Smart University");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        root = new VBox(12, title, username, password, loginButton, message);
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("login");
    }

    public Parent getRoot() {
        return root;
    }

    private void login() {
        String user = username.getText().trim();
        String pass = password.getText();
        if (user.isEmpty() || pass.isEmpty()) {
            message.setText("Enter your username and password.");
            return;
        }

        loginButton.setDisable(true);
        message.setText("");

        Request request = Request.of(Op.LOGIN)
                .with("username", user)
                .with("password", pass);

        // Step 1: connect in the background (if needed)
        ServerConnection server = ServerConnection.getInstance();
        Task<Void> connect = new Task<>() {
            @Override
            protected Void call() throws Exception {
                if (!server.isConnected()) server.connect();
                return null;
            }
        };
        connect.setOnFailed(e -> serverUnreachable());
        connect.setOnSucceeded(e -> sendLogin(request));

        Thread t = new Thread(connect, "login-connect");
        t.setDaemon(true);
        t.start();
    }

    // Step 2: send LOGIN through AsyncTask
    private void sendLogin(Request request) {
        AsyncTask task = new AsyncTask(request);
        task.setOnSucceeded(e -> handle(task.getValue()));
        task.setOnFailed(e -> serverUnreachable());
        task.start();
    }

    private void serverUnreachable() {
        loginButton.setDisable(false);
        message.setText("Cannot reach the server. Make sure it is running.");
    }

    private void handle(Response response) {
        loginButton.setDisable(false);

        if (!response.isSuccess()) {
            message.setText(Ui.text(response));   // message chosen by error code
            password.clear();
            return;
        }

        UserDTO user = response.getData(UserDTO.class);
        if (user == null || user.role == null) {
            message.setText("The server sent an invalid reply.");
            return;
        }
        boolean supported = "STUDENT".equals(user.role)
                || "INSTRUCTOR".equals(user.role)
                || "ADMIN".equals(user.role);
        if (!supported) {
            message.setText("This account type is not supported yet.");
            return;
        }
        onLogin.accept(user);
    }
}