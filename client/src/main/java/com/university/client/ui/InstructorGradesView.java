package com.university.client.ui;

import com.university.common.model.ClassListEntryDTO;
import com.university.common.model.CourseDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/** Instructor screen: pick a course, pick a student, enter or update the grade. */
public class InstructorGradesView {

    private final ComboBox<CourseDTO> courseBox = new ComboBox<>();
    private final TableView<ClassListEntryDTO> studentsTable = new TableView<>();
    private final Label selectedStudent = new Label("Select a student from the table.");
    private final TextField gradeField = new TextField();
    private final Button saveButton = new Button("Save grade");
    private final VBox root;

    public InstructorGradesView() {
        Label title = new Label("Grades");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1e3a5f;");

        courseBox.setPromptText("Choose a course");
        courseBox.setPrefWidth(320);
        courseBox.setConverter(new StringConverter<>() {
            @Override public String toString(CourseDTO c) { return c == null ? "" : c.courseName; }
            @Override public CourseDTO fromString(String s) { return null; }
        });
        courseBox.setOnAction(e -> loadStudents());

        studentsTable.getColumns().addAll(
                Ui.<ClassListEntryDTO>column("Student", 200, s -> s.fullName),
                Ui.<ClassListEntryDTO>column("Email", 220, s -> s.email),
                Ui.<ClassListEntryDTO>column("Grade", 120,
                        s -> s.grade == null ? "Not graded" : s.grade));
        studentsTable.setPlaceholder(new Label("Choose a course to see its students."));

        // When a student is selected, show the name and put the current grade in the field
        studentsTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldStudent, student) -> {
                    if (student == null) {
                        selectedStudent.setText("Select a student from the table.");
                        gradeField.clear();
                    } else {
                        selectedStudent.setText("Student: " + student.fullName);
                        gradeField.setText(student.grade == null ? "" : String.valueOf(student.grade));
                    }
                });

        gradeField.setPromptText("0 - 100");
        gradeField.setMaxWidth(120);
        saveButton.setOnAction(e -> saveGrade());

        HBox form = new HBox(12, selectedStudent, gradeField, saveButton);
        form.setAlignment(Pos.CENTER_LEFT);

        root = new VBox(12, title, courseBox, studentsTable, form);
        root.setPadding(new Insets(24));
        VBox.setVgrow(studentsTable, Priority.ALWAYS);

        loadCourses();
    }

    private void loadCourses() {
        Ui.call(Request.of(Op.GET_ASSIGNED_COURSES), response ->
                courseBox.setItems(FXCollections.observableArrayList(
                        Ui.list(response, CourseDTO.class))));
    }

    private void loadStudents() {
        CourseDTO course = courseBox.getValue();
        if (course == null) return;
        studentsTable.getItems().clear();

        Request request = Request.of(Op.GET_COURSE_STUDENTS).with("courseId", course.courseId);
        Ui.call(request, response -> {
            // Ignore a late answer if the instructor already chose another course
            CourseDTO current = courseBox.getValue();
            if (current == null || current.courseId != course.courseId) return;
            studentsTable.setItems(FXCollections.observableArrayList(
                    Ui.list(response, ClassListEntryDTO.class)));
        });
    }

    private void saveGrade() {
        CourseDTO course = courseBox.getValue();
        ClassListEntryDTO student = studentsTable.getSelectionModel().getSelectedItem();
        if (course == null || student == null) {
            Ui.error("Choose a course and a student first.");
            return;
        }

        Double value = parseGrade(gradeField.getText().trim());
        if (value == null) {
            Ui.error("The grade must be a number between 0 and 100.");
            return;
        }

        Request request = Request.of(Op.UPDATE_GRADE)
                .with("courseId", course.courseId)
                .with("studentId", student.studentId)
                .with("grade", value);
        Ui.call(request, response -> {
            student.grade = value;          // show the new grade in the table
            studentsTable.refresh();
            Ui.info("Grade saved for " + student.fullName + ".");
        });
    }

    /** Returns the grade, or null if the text is empty, not a number, or outside 0-100. */
    private Double parseGrade(String text) {
        try {
            double v = Double.parseDouble(text);
            return (Double.isNaN(v) || v < 0 || v > 100) ? null : v;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public Parent getRoot() {
        return root;
    }
}