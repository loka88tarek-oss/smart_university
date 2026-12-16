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
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.function.Supplier;

/** Main screen for a logged-in INSTRUCTOR: sidebar on the left, content in the center. */
public class InstructorDashboardView {

    private final BorderPane root = new BorderPane();
    private final UserDTO user;

    public InstructorDashboardView(UserDTO user, Runnable onLogout) {
        this.user = user;

        VBox menu = new VBox(8,
                nav("Dashboard", this::homeScreen),
                nav("My courses", () -> new InstructorCoursesView().getRoot()),
                nav("Grades", () -> new InstructorGradesView().getRoot()));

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

    /** The welcome screen with the instructor's own information. */
    private Parent homeScreen() {
        Label welcome = new Label("Welcome, " + user.fullName);
        welcome.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1e3a5f;");

        Label subtitle = new Label("Instructor Dashboard");
        subtitle.setStyle("-fx-text-fill: #0f766e; -fx-font-weight: bold;");

        GridPane info = new GridPane();
        info.setHgap(16);
        info.setVgap(10);
        addRow(info, 0, "Username", user.username);
        addRow(info, 1, "Email", user.email);
        addRow(info, 2, "Department", user.department);
        addRow(info, 3, "Role", user.role);

        VBox card = new VBox(14, info);
        card.setPadding(new Insets(20));
        card.setMaxWidth(420);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12;"
                + " -fx-border-color: #c5d2e0; -fx-border-radius: 12;");

        VBox box = new VBox(12, welcome, subtitle, card);
        box.setPadding(new Insets(24));
        return box;
    }

    private void addRow(GridPane grid, int row, String label, String value) {
        Label name = new Label(label + ":");
        name.setStyle("-fx-font-weight: bold;");
        grid.add(name, 0, row);
        grid.add(new Label(value == null || value.isBlank() ? "-" : value), 1, row);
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