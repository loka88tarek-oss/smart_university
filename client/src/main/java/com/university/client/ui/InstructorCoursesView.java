package com.university.client.ui;

import com.university.common.model.ClassListEntryDTO;
import com.university.common.model.CourseDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Instructor screen: assigned courses on top, the selected course's class list below. */
public class InstructorCoursesView {

    private final TableView<CourseDTO> coursesTable = new TableView<>();
    private final TableView<ClassListEntryDTO> studentsTable = new TableView<>();
    private final Label enrollmentInfo = new Label("Select a course to see its class list.");
    private final VBox root;

    public InstructorCoursesView() {
        Label title = new Label("My courses");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1e3a5f;");

        coursesTable.getColumns().addAll(
                Ui.<CourseDTO>column("Course", 220, c -> c.courseName),
                Ui.<CourseDTO>column("Schedule", 170, c -> c.schedule),
                Ui.<CourseDTO>column("Capacity", 80, c -> c.capacity),
                Ui.<CourseDTO>column("Enrolled", 80, c -> c.enrolled),
                Ui.<CourseDTO>column("Available", 80, c -> c.availableSeats));
        coursesTable.setPlaceholder(new Label("No courses are assigned to you."));
        coursesTable.setPrefHeight(200);

        studentsTable.getColumns().addAll(
                Ui.<ClassListEntryDTO>column("Student", 180, s -> s.fullName),
                Ui.<ClassListEntryDTO>column("Email", 200, s -> s.email),
                Ui.<ClassListEntryDTO>column("Department", 140, s -> s.department),
                Ui.<ClassListEntryDTO>column("Year", 60, s -> s.academicYear),
                Ui.<ClassListEntryDTO>column("Grade", 100,
                        s -> s.grade == null ? "Not graded" : s.grade));
        studentsTable.setPlaceholder(new Label("No students to show."));

        // When the instructor picks a course, load its class list
        coursesTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldCourse, course) -> {
                    if (course != null) loadStudents(course);
                });

        enrollmentInfo.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f766e;");

        root = new VBox(12, title, coursesTable, enrollmentInfo, studentsTable);
        root.setPadding(new Insets(24));
        VBox.setVgrow(studentsTable, Priority.ALWAYS);

        loadCourses();
    }

    private void loadCourses() {
        Ui.call(Request.of(Op.GET_ASSIGNED_COURSES), response ->
                coursesTable.setItems(FXCollections.observableArrayList(
                        Ui.list(response, CourseDTO.class))));
    }

    private void loadStudents(CourseDTO course) {
        studentsTable.getItems().clear();
        enrollmentInfo.setText(course.courseName + ": " + course.enrolled + " / "
                + course.capacity + " enrolled (" + course.availableSeats + " seats available)");

        Request request = Request.of(Op.GET_COURSE_STUDENTS).with("courseId", course.courseId);
        Ui.call(request, response -> {
            // Ignore a late answer if the instructor already picked another course
            CourseDTO current = coursesTable.getSelectionModel().getSelectedItem();
            if (current == null || current.courseId != course.courseId) return;
            studentsTable.setItems(FXCollections.observableArrayList(
                    Ui.list(response, ClassListEntryDTO.class)));
        });
    }

    public Parent getRoot() {
        return root;
    }
}