package com.university.client.ui;

import com.university.common.model.EnrollmentDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

class MyCoursesView {

    private final TableView<EnrollmentDTO> table = new TableView<>();
    private final VBox root;

    MyCoursesView() {
        table.getColumns().add(Ui.column("Course", 190, e -> e.courseName));
        table.getColumns().add(Ui.column("Instructor", 140, e -> e.instructorName));
        table.getColumns().add(Ui.column("Schedule", 160, e -> e.schedule));
        table.getColumns().add(Ui.column("Status", 90, e -> e.status));
        table.setPlaceholder(new Label("No registered courses yet."));

        Button drop = new Button("Drop course");
        drop.setDisable(true);
        table.getSelectionModel().selectedItemProperty().addListener(
                (o, a, e) -> drop.setDisable(e == null || "DROPPED".equals(e.status)));
        drop.setOnAction(event -> {
            EnrollmentDTO e = table.getSelectionModel().getSelectedItem();
            if (e == null || !Ui.confirm("Drop " + e.courseName + "?")) return;
            Ui.call(Request.of(Op.DROP_COURSE).with("courseId", e.courseId), r -> {
                Ui.info("Course dropped.");
                load();
            }, drop);
        });

        root = new VBox(10, table, drop);
        root.setPadding(new Insets(12));
        VBox.setVgrow(table, Priority.ALWAYS);
        load();
    }

    private void load() {
        Ui.call(Request.of(Op.GET_MY_COURSES),
                r -> table.getItems().setAll(Ui.list(r, EnrollmentDTO.class)));
    }

    Parent getRoot() {
        return root;
    }
}
