package com.university.client.ui;

import com.university.common.model.CourseDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Objects;

class CoursesView {

    private final ObservableList<CourseDTO> courses = FXCollections.observableArrayList();
    private final FilteredList<CourseDTO> shown = new FilteredList<>(courses);
    private final TableView<CourseDTO> table = new TableView<>(shown);
    private final TextField search = new TextField();
    private final ComboBox<String> department = new ComboBox<>();
    private final CheckBox onlyAvailable = new CheckBox("Available only");
    private final VBox root;

    CoursesView() {
        table.getColumns().add(Ui.column("Course", 190, c -> c.courseName));
        table.getColumns().add(Ui.column("Department", 120, c -> c.department));
        table.getColumns().add(Ui.column("Instructor", 140, c -> c.instructorName));
        table.getColumns().add(Ui.column("Seats left", 80, c -> c.capacity - c.enrolled));

        search.setPromptText("Search course or instructor");
        department.getItems().add("All departments");
        department.setValue("All departments");
        search.textProperty().addListener((o, a, b) -> filter());
        department.setOnAction(e -> filter());
        onlyAvailable.setOnAction(e -> filter());

        Label details = new Label("Select a course to see its details.");
        details.setWrapText(true);
        Button register = new Button("Register");
        register.setDisable(true);
        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> load());

        table.getSelectionModel().selectedItemProperty().addListener((o, a, c) -> {
            register.setDisable(c == null || c.capacity - c.enrolled <= 0);
            details.setText(c == null ? "Select a course to see its details." :
                    "Instructor: " + Objects.toString(c.instructorName, "Not assigned")
                            + "\nSchedule: " + Objects.toString(c.schedule, "Not set")
                            + "\nAvailable seats: " + (c.capacity - c.enrolled) + " of " + c.capacity
                            + "\n" + Objects.toString(c.description, ""));
        });
        register.setOnAction(e -> {
            CourseDTO c = table.getSelectionModel().getSelectedItem();
            if (c == null || !Ui.confirm("Register in " + c.courseName + "?")) return;
            Ui.call(Request.of(Op.REGISTER_COURSE).with("courseId", c.courseId), r -> {
                Ui.info("You are now registered.");
                load();
            }, register);
        });

        root = new VBox(10, new HBox(10, search, department, onlyAvailable, refresh),
                table, details, register);
        root.setPadding(new Insets(12));
        VBox.setVgrow(table, Priority.ALWAYS);
        load();
    }

    private void load() {
        Ui.call(Request.of(Op.GET_COURSES), r -> {
            courses.setAll(Ui.list(r, CourseDTO.class));
            courses.stream().map(c -> c.department)
                    .filter(d -> d != null && !department.getItems().contains(d))
                    .forEach(d -> department.getItems().add(d));
        });
    }

    private void filter() {
        String text = search.getText().trim().toLowerCase();
        String dep = department.getValue();
        shown.setPredicate(c ->
                (text.isEmpty() || (Objects.toString(c.courseName, "") + " "
                        + Objects.toString(c.instructorName, "")).toLowerCase().contains(text))
                        && (dep == null || dep.equals("All departments") || dep.equals(c.department))
                        && (!onlyAvailable.isSelected() || c.capacity > c.enrolled));
    }

    Parent getRoot() {
        return root;
    }
}