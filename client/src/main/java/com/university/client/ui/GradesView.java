package com.university.client.ui;

import com.university.common.model.GradeDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

class GradesView {

    private final VBox root;

    GradesView() {
        TableView<GradeDTO> table = new TableView<>();
        table.getColumns().add(Ui.column("Course", 220, g -> g.courseName));
        table.getColumns().add(Ui.column("Grade", 100, g -> g.grade == null ? "Not graded" : g.grade));
        table.getColumns().add(Ui.column("Remarks", 250, g -> g.remarks));
        table.setPlaceholder(new Label("No grades yet."));
        Label average = new Label();

        Ui.call(Request.of(Op.VIEW_GRADES), r -> {
            List<GradeDTO> grades = Ui.list(r, GradeDTO.class);
            table.getItems().setAll(grades);
            grades.stream().filter(g -> g.grade != null).mapToDouble(g -> g.grade).average()
                    .ifPresent(a -> average.setText(String.format("Average: %.1f", a)));
        });

        root = new VBox(10, table, average);
        root.setPadding(new Insets(12));
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    Parent getRoot() {
        return root;
    }
}
