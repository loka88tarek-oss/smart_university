package com.university.client.ui;

import com.university.common.model.CourseSummaryDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Map;

/** Admin screen: university totals (cards) and a per-course seats table, from GET_REPORTS. */
public class AdminReportsView {

    /** Matches the "data" object that AdminService.getReports() returns. */
    private static class ReportsData {
        Map<String, Integer> totals;
        List<CourseSummaryDTO> courses;
    }

    private final TableView<CourseSummaryDTO> table = new TableView<>();
    private final Label students = new Label("-");
    private final Label instructors = new Label("-");
    private final Label courses = new Label("-");
    private final Label enrollments = new Label("-");
    private final VBox root;

    public AdminReportsView() {
        Label title = new Label("Reports");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1e3a5f;");

        HBox cards = new HBox(12,
                card("Students", students),
                card("Instructors", instructors),
                card("Courses", courses),
                card("Enrollments", enrollments));

        table.getColumns().addAll(
                Ui.<CourseSummaryDTO>column("Course", 220, c -> c.courseName),
                Ui.<CourseSummaryDTO>column("Instructor", 170,
                        c -> c.instructorName == null ? "Not assigned" : c.instructorName),
                Ui.<CourseSummaryDTO>column("Capacity", 90, c -> c.capacity),
                Ui.<CourseSummaryDTO>column("Enrolled", 90, c -> c.enrolled),
                Ui.<CourseSummaryDTO>column("Available seats", 120, c -> c.availableSeats));
        table.setPlaceholder(new Label("No courses to show."));
        // Full courses are shown in red so the admin can spot them quickly
        table.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(CourseSummaryDTO item, boolean empty) {
                super.updateItem(item, empty);
                setStyle(!empty && item != null && item.availableSeats <= 0
                        ? "-fx-text-background-color: #b91c1c;" : "");
            }
        });

        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> load());

        root = new VBox(12, title, cards, refresh, table);
        root.setPadding(new Insets(24));
        VBox.setVgrow(table, Priority.ALWAYS);

        load();
    }

    private void load() {
        Ui.call(Request.of(Op.GET_REPORTS), response -> {
            ReportsData data = response.getData(ReportsData.class);
            Map<String, Integer> t = data.totals == null ? Map.of() : data.totals;
            students.setText(String.valueOf(t.getOrDefault("students", 0)));
            instructors.setText(String.valueOf(t.getOrDefault("instructors", 0)));
            courses.setText(String.valueOf(t.getOrDefault("courses", 0)));
            enrollments.setText(String.valueOf(t.getOrDefault("enrollments", 0)));
            table.setItems(FXCollections.observableArrayList(
                    data.courses == null ? List.<CourseSummaryDTO>of() : data.courses));
        });
    }

    /** A small box with a big number and a caption under it. */
    private static VBox card(String caption, Label value) {
        value.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #0f766e;");
        Label cap = new Label(caption);
        cap.setStyle("-fx-text-fill: #475569;");
        VBox box = new VBox(4, value, cap);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(14));
        box.setPrefWidth(150);
        box.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1;"
                + " -fx-border-radius: 6; -fx-background-radius: 6;");
        return box;
    }

    public Parent getRoot() {
        return root;
    }
}
