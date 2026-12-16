package com.university.client.ui;

import com.university.client.network.ClientConfig;
import com.university.client.network.ServerConnection;
import com.university.common.model.UserDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import com.university.common.protocol.Response;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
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

        ServerConnection server = ServerConnection.getInstance();
        Request request = Request.of(Op.LOGIN)
                .with("username", user)
                .with("password", pass);

        // Connect and send in the background, so the window does not freeze
        CompletableFuture
                .runAsync(() -> {
                    try {
                        if (!server.isConnected()) {
                            ClientConfig config = ClientConfig.load();
                            server.connect(config.host(), config.port());
                        }
                    } catch (IOException e) {
                        throw new CompletionException(e);
                    }
                })
                .thenCompose(ignored -> server.send(request))
                .whenComplete((response, error) ->
                        Platform.runLater(() -> handle(response, error)));
    }

    private void handle(Response response, Throwable error) {
        loginButton.setDisable(false);

        if (error != null) {
            message.setText("Cannot reach the server. Make sure it is running.");
            return;
        }
        if (!response.isSuccess()) {
            message.setText(response.message);
            return;
        }

        UserDTO user = response.getData(UserDTO.class);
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