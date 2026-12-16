package com.university.client.ui;

import com.university.common.model.CourseDTO;
import com.university.common.model.UserDTO;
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
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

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
        Button assign = new Button("Assign instructor");
        assign.setOnAction(e -> showAssignDialog());
        Button setCap = new Button("Set capacity");
        setCap.setOnAction(e -> showCapacityDialog());
        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> loadCourses());

        root = new VBox(12, title, new HBox(8, add, edit, delete, assign, setCap, refresh), coursesTable);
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
        loadInstructors(this::openAddDialog);
    }

    /** Gets all instructors from the server; the first item means "no instructor". */
    private void loadInstructors(Consumer<List<UserDTO>> onLoaded) {
        Request request = Request.of(Op.GET_USERS);
        request.data.addProperty("role", "INSTRUCTOR");
        Ui.call(request, response -> {
            List<UserDTO> items = new ArrayList<>();
            UserDTO none = new UserDTO();
            none.fullName = "Not assigned";
            items.add(none); // profileId == null -> no instructor
            items.addAll(Ui.list(response, UserDTO.class));
            onLoaded.accept(items);
        });
    }

    private ComboBox<UserDTO> instructorBox(List<UserDTO> items, Integer currentInstructorId) {
        ComboBox<UserDTO> box = new ComboBox<>(FXCollections.observableArrayList(items));
        box.setConverter(new StringConverter<>() {
            @Override public String toString(UserDTO u) {
                if (u == null) return "";
                return u.profileId == null ? u.fullName : u.fullName + " (" + u.department + ")";
            }
            @Override public UserDTO fromString(String s) { return null; }
        });
        UserDTO selected = items.get(0);
        for (UserDTO u : items) {
            if (u.profileId != null && u.profileId.equals(currentInstructorId)) selected = u;
        }
        box.getSelectionModel().select(selected);
        box.setMaxWidth(Double.MAX_VALUE);
        return box;
    }

    private void openAddDialog(List<UserDTO> instructors) {
        TextField name = new TextField();
        TextField description = new TextField();
        TextField department = new TextField();
        TextField schedule = new TextField();
        TextField capacity = new TextField();
        ComboBox<UserDTO> instructor = instructorBox(instructors, null);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Course name"), name);
        form.addRow(1, new Label("Description"), description);
        form.addRow(2, new Label("Department"), department);
        form.addRow(3, new Label("Schedule"), schedule);
        form.addRow(4, new Label("Capacity"), capacity);
        form.addRow(5, new Label("Instructor"), instructor);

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
        UserDTO chosen = instructor.getValue();
        if (chosen != null && chosen.profileId != null) {
            request.data.addProperty("instructorId", chosen.profileId); // profileId, not userId
        }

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
    /** Assigns (or removes) the instructor of the selected course. */
    private void showAssignDialog() {
        CourseDTO selected = coursesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Ui.error("Select a course first.");
            return;
        }
        loadInstructors(instructors -> {
            if (instructors.size() == 1) {
                Ui.error("There are no instructors in the system yet.");
                return;
            }
            ComboBox<UserDTO> instructor = instructorBox(instructors, selected.instructorId);

            GridPane form = new GridPane();
            form.setHgap(10);
            form.setVgap(10);
            form.addRow(0, new Label("Course"), new Label(selected.courseName));
            form.addRow(1, new Label("Instructor"), instructor);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Assign instructor");
            dialog.getDialogPane().setContent(form);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
            if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

            UserDTO chosen = instructor.getValue();
            if (chosen == null || chosen.profileId == null) {
                Ui.error("Choose an instructor. (Removing an instructor is not supported by the server.)");
                return;
            }
            Request request = Request.of(Op.ASSIGN_INSTRUCTOR);
            request.data.addProperty("courseId", selected.courseId);
            request.data.addProperty("instructorId", chosen.profileId);
            Ui.call(request, response -> {
                Ui.info("Instructor assigned.");
                loadCourses();
            });
        });
    }

    /** Changes the capacity of the selected course (the server rejects values below the enrolled count). */
    private void showCapacityDialog() {
        CourseDTO selected = coursesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Ui.error("Select a course first.");
            return;
        }
        TextField capacity = new TextField(String.valueOf(selected.capacity));

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Course"), new Label(selected.courseName));
        form.addRow(1, new Label("Enrolled now"), new Label(String.valueOf(selected.enrolled)));
        form.addRow(2, new Label("New capacity"), capacity);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Set capacity");
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(ActionEvent.ACTION, event -> {
            if (!capacity.getText().trim().matches("[1-9][0-9]{0,2}")) {
                Ui.error("Capacity must be a number from 1 to 999.");
                event.consume();
            }
        });

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        Request request = Request.of(Op.SET_CAPACITY);
        request.data.addProperty("courseId", selected.courseId);
        request.data.addProperty("capacity", Integer.parseInt(capacity.getText().trim()));
        Ui.call(request, response -> {
            Ui.info("Capacity updated.");
            loadCourses();
        });
    }

    public Parent getRoot() {
        return root;
    }
}