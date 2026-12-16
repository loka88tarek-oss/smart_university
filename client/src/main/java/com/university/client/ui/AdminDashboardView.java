package com.university.client.ui;

import com.university.client.network.ServerConnection;
import com.university.common.model.UserDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.util.function.Supplier;

/** Main screen for a logged-in ADMIN: sidebar on the left, content in the center. */
public class AdminDashboardView {

    private final BorderPane root = new BorderPane();
    private final UserDTO user;

    public AdminDashboardView(UserDTO user, Runnable onLogout) {
        this.user = user;

        VBox menu = new VBox(8,
                nav("Dashboard", this::homeScreen),
                nav("Accounts", () -> new AdminUsersView().getRoot()),
                nav("Courses", () -> new AdminCoursesView().getRoot()),
                nav("Reports", () -> new AdminReportsView().getRoot()));
        Button logout = new Button("Log out");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> {
            ServerConnection server = ServerConnection.getInstance();
            server.sendAsync(Request.of(Op.LOGOUT),
                    r -> { server.close(); onLogout.run(); },
                    f -> { server.close(); onLogout.run(); });
        });
        menu.getChildren().add(logout);
        menu.setPadding(new Insets(12));
        menu.setPrefWidth(170);
        menu.getStyleClass().add("sidebar");

        root.setLeft(menu);
        root.setCenter(homeScreen());
    }

    /** The welcome screen of the admin. */
    private Parent homeScreen() {
        Label welcome = new Label("Welcome, " + user.fullName);
        welcome.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1e3a5f;");

        Label subtitle = new Label("Admin Dashboard");
        subtitle.setStyle("-fx-text-fill: #0f766e; -fx-font-weight: bold;");

        VBox box = new VBox(12, welcome, subtitle);
        box.setPadding(new Insets(24));
        return box;
    }

    private Button nav(String title, Supplier<Parent> screen) {
        Button b = new Button(title);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(e -> root.setCenter(screen.get()));
        return b;
    }

    public Parent getRoot() {
        return root;
    }
}