package com.university.client.ui;

import com.university.client.network.ServerConnection;
import com.university.common.model.UserDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

import java.util.function.Supplier;

public class DashboardView {

    private final BorderPane root = new BorderPane();

    public DashboardView(UserDTO user, Runnable onLogout) {
        VBox menu = new VBox(8,
                nav("Courses", () -> new CoursesView().getRoot()),
                nav("My courses", () -> new MyCoursesView().getRoot()),
                nav("Grades", () -> new GradesView().getRoot()),
                nav("Profile", () -> new ProfileView(user).getRoot()));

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
        root.setCenter(new Label("Welcome, " + user.fullName));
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
