package com.university.client.ui;

import com.university.common.model.CourseDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Admin screen: table of all courses. */
public class AdminCoursesView {

    private final TableView<CourseDTO> coursesTable = new TableView<>();
    private final VBox root;

    public AdminCoursesView() {
        Label title = new Label("Courses management");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1e3a5f;");

        coursesTable.getColumns().addAll(
                Ui.<CourseDTO>column("Course", 200, c -> c.courseName),
                Ui.<CourseDTO>column("Department", 140, c -> c.department),
                Ui.<CourseDTO>column("Schedule", 170, c -> c.schedule),
                Ui.<CourseDTO>column("Capacity", 80, c -> c.capacity),
                Ui.<CourseDTO>column("Enrolled", 80, c -> c.enrolled),
                Ui.<CourseDTO>column("Instructor", 150,
                        c -> c.instructorName == null ? "Not assigned" : c.instructorName));
        coursesTable.setPlaceholder(new Label("No courses to show."));

        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> loadCourses());

        root = new VBox(12, title, new HBox(8, refresh), coursesTable);
        root.setPadding(new Insets(24));
        VBox.setVgrow(coursesTable, Priority.ALWAYS);

        loadCourses();
    }

    private void loadCourses() {
        Ui.call(Request.of(Op.GET_COURSES), response ->
                coursesTable.setItems(FXCollections.observableArrayList(
                        Ui.list(response, CourseDTO.class))));
    }

    public Parent getRoot() {
        return root;
    }
}