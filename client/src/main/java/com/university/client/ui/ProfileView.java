package com.university.client.ui;

import com.university.common.model.UserDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.util.Objects;

class ProfileView {

    private final TextField fullName = new TextField();
    private final TextField email = new TextField();
    private final Label info = new Label();
    private final VBox root;

    ProfileView(UserDTO user) {
        fill(user);
        Button save = new Button("Save changes");
        save.setOnAction(e -> {
            String name = fullName.getText().trim();
            String mail = email.getText().trim();
            if (name.isEmpty() || !mail.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                Ui.error("Enter your name and a valid email.");
                return;
            }
            Ui.call(Request.of(Op.UPDATE_PROFILE).with("fullName", name).with("email", mail), r -> {
                user.fullName = name;
                user.email = mail;
                Ui.info("Profile saved.");
            }, save);
        });

        root = new VBox(8, info, new Label("Full name"), fullName, new Label("Email"), email, save);
        root.setPadding(new Insets(12));
        root.setMaxWidth(350);

        Ui.call(Request.of(Op.GET_PROFILE), r -> {
            UserDTO fresh = r.getData(UserDTO.class);
            if (fresh != null && fresh.fullName != null) fill(fresh);
        });
    }

    private void fill(UserDTO u) {
        fullName.setText(Objects.toString(u.fullName, ""));
        email.setText(Objects.toString(u.email, ""));
        info.setText("Username: " + u.username
                + "\nDepartment: " + Objects.toString(u.department, "-")
                + "\nAcademic year: " + Objects.toString(u.academicYear, "-"));
    }

    Parent getRoot() {
        return root;
    }
}
