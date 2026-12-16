package com.university.client.ui;

import com.university.common.model.CourseDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Admin screen: table of all courses, with adding new courses. */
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

        Button add = new Button("Add course");
        add.setOnAction(e -> showAddDialog());
        Button edit = new Button("Edit course");
        edit.setOnAction(e -> showEditDialog());
        Button delete = new Button("Delete course");
        delete.setOnAction(e -> deleteSelected());
        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> loadCourses());

        root = new VBox(12, title, new HBox(8, add, edit, delete, refresh), coursesTable);
        root.setPadding(new Insets(24));
        VBox.setVgrow(coursesTable, Priority.ALWAYS);

        loadCourses();
    }

    private void loadCourses() {
        Ui.call(Request.of(Op.GET_COURSES), response ->
                coursesTable.setItems(FXCollections.observableArrayList(
                        Ui.list(response, CourseDTO.class))));
    }

    /** Opens a small window to create a new course. */
    private void showAddDialog() {
        TextField name = new TextField();
        TextField description = new TextField();
        TextField department = new TextField();
        TextField schedule = new TextField();
        TextField capacity = new TextField();

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Course name"), name);
        form.addRow(1, new Label("Description"), description);
        form.addRow(2, new Label("Department"), department);
        form.addRow(3, new Label("Schedule"), schedule);
        form.addRow(4, new Label("Capacity"), capacity);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add course");
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Check the fields before the window closes
        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(ActionEvent.ACTION, event -> {
            String problem = null;
            if (name.getText().isBlank() || department.getText().isBlank()
                    || schedule.getText().isBlank()) {
                problem = "Name, department and schedule are required.";
            } else if (!capacity.getText().trim().matches("[1-9][0-9]{0,2}")) {
                problem = "Capacity must be a number from 1 to 999.";
            }
            if (problem != null) {
                Ui.error(problem);
                event.consume();
            }
        });

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        Request request = Request.of(Op.ADD_COURSE);
        request.data.addProperty("courseName", name.getText().trim());
        request.data.addProperty("description", description.getText().trim());
        request.data.addProperty("department", department.getText().trim());
        request.data.addProperty("schedule", schedule.getText().trim());
        request.data.addProperty("capacity", Integer.parseInt(capacity.getText().trim()));

        Ui.call(request, response -> {
            Ui.info("Course added.");
            loadCourses();
        });
    }
    /** Deletes the selected course after a confirmation. */
    private void deleteSelected() {
        CourseDTO selected = coursesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Ui.error("Select a course first.");
            return;
        }
        if (!Ui.confirm("Delete the course \"" + selected.courseName + "\"?")) return;

        Request request = Request.of(Op.DELETE_COURSE);
        request.data.addProperty("courseId", selected.courseId);

        Ui.call(request, response -> {
            Ui.info("Course deleted.");
            loadCourses();
        });
    }    /** Edits the details of the selected course. */
    private void showEditDialog() {
        CourseDTO selected = coursesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Ui.error("Select a course first.");
            return;
        }

        // The fields start with the current values
        TextField name = new TextField(selected.courseName);
        TextField description = new TextField(
                selected.description == null ? "" : selected.description);
        TextField department = new TextField(
                selected.department == null ? "" : selected.department);
        TextField schedule = new TextField(
                selected.schedule == null ? "" : selected.schedule);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Course name"), name);
        form.addRow(1, new Label("Description"), description);
        form.addRow(2, new Label("Department"), department);
        form.addRow(3, new Label("Schedule"), schedule);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit course");
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(ActionEvent.ACTION, event -> {
            if (name.getText().isBlank() || department.getText().isBlank()
                    || schedule.getText().isBlank()) {
                Ui.error("Name, department and schedule are required.");
                event.consume();
            }
        });

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        Request request = Request.of(Op.UPDATE_COURSE);
        request.data.addProperty("courseId", selected.courseId);
        request.data.addProperty("courseName", name.getText().trim());
        request.data.addProperty("description", description.getText().trim());
        request.data.addProperty("department", department.getText().trim());
        request.data.addProperty("schedule", schedule.getText().trim());

        Ui.call(request, response -> {
            Ui.info("Course updated.");
            loadCourses();
        });
    }
    public Parent getRoot() {
        return root;
    }
}