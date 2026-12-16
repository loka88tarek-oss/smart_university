package com.university.client.ui;

import com.university.client.network.ServerConnection;
import com.university.common.model.EnrollmentDTO;
import com.university.common.model.GradeDTO;
import com.university.common.model.UserDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import com.university.client.network.AsyncTask;

import java.util.function.Supplier;

public class DashboardView {

    private final BorderPane root = new BorderPane();

    public DashboardView(UserDTO user, Runnable onLogout) {
        VBox menu = new VBox(8,
                nav("Home", () -> home(user)),
                nav("Courses", () -> new CoursesView().getRoot()),
                nav("My courses", () -> new MyCoursesView().getRoot()),
                nav("Grades", () -> new GradesView().getRoot()),
                nav("Profile", () -> new ProfileView(user).getRoot()));

        Button logout = new Button("Log out");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> {
            AsyncTask task = new AsyncTask(Request.of(Op.LOGOUT));
            task.setOnSucceeded(ev -> {
                ServerConnection.getInstance().close();
                onLogout.run();
            });
            task.setOnFailed(ev -> {
                ServerConnection.getInstance().close();
                onLogout.run();
            });
            task.start();
        });
        menu.getChildren().add(logout);
        menu.setPadding(new Insets(12));
        menu.setPrefWidth(170);
        menu.getStyleClass().add("sidebar");

        root.setLeft(menu);
        root.setCenter(home(user));
    }

    private Parent home(UserDTO user) {
        Label welcome = new Label("Welcome, " + user.fullName);
        welcome.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label coursesValue = new Label("...");
        Label averageValue = new Label("...");
        HBox cards = new HBox(16,
                card("Registered courses", coursesValue),
                card("Average grade", averageValue));

        Ui.call(Request.of(Op.GET_MY_COURSES), r -> {
            long count = Ui.list(r, EnrollmentDTO.class).stream()
                    .filter(e -> !"DROPPED".equals(e.status)).count();
            coursesValue.setText(String.valueOf(count));
        });
        Ui.call(Request.of(Op.VIEW_GRADES), r -> {
            String avg = Ui.list(r, GradeDTO.class).stream()
                    .filter(g -> g.grade != null).mapToDouble(g -> g.grade).average()
                    .stream().mapToObj(a -> String.format("%.1f", a)).findFirst().orElse("-");
            averageValue.setText(avg);
        });

        VBox box = new VBox(20, welcome, cards);
        box.setPadding(new Insets(20));
        return box;
    }

    private VBox card(String title, Label value) {
        value.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        VBox c = new VBox(6, new Label(title), value);
        c.setPadding(new Insets(16));
        c.setPrefWidth(200);
        c.setStyle("-fx-border-color: #888; -fx-border-radius: 8; -fx-background-radius: 8;");
        return c;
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