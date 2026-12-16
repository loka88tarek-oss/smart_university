package com.university.client.ui;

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

/** Admin screen: table of all user accounts, with adding new accounts. */
public class AdminUsersView {

    private final TableView<UserDTO> usersTable = new TableView<>();
    private final VBox root;

    public AdminUsersView() {
        Label title = new Label("Accounts");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1e3a5f;");

        usersTable.getColumns().addAll(
                Ui.<UserDTO>column("Username", 120, u -> u.username),
                Ui.<UserDTO>column("Full name", 180, u -> u.fullName),
                Ui.<UserDTO>column("Email", 200, u -> u.email),
                Ui.<UserDTO>column("Role", 100, u -> u.role),
                Ui.<UserDTO>column("Department", 140, u -> u.department),
                Ui.<UserDTO>column("Year", 60, u -> u.academicYear));
        usersTable.setPlaceholder(new Label("No users to show."));

        Button add = new Button("Add user");
        add.setOnAction(e -> showAddDialog());
        Button edit = new Button("Edit user");
        edit.setOnAction(e -> showEditDialog());
        Button delete = new Button("Delete user");
        delete.setOnAction(e -> deleteSelected());

        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> loadUsers());

        root = new VBox(12, title, new  HBox(8, add, edit, delete, refresh), usersTable);        root.setPadding(new Insets(24));
        VBox.setVgrow(usersTable, Priority.ALWAYS);

        loadUsers();
    }

    private void loadUsers() {
        Ui.call(Request.of(Op.GET_USERS), response ->
                usersTable.setItems(FXCollections.observableArrayList(
                        Ui.list(response, UserDTO.class))));
    }

    /** Opens a small window to create a student or an instructor. */
    private void showAddDialog() {
        TextField username = new TextField();
        PasswordField password = new PasswordField();
        TextField fullName = new TextField();
        TextField email = new TextField();
        TextField department = new TextField();
        TextField year = new TextField();

        ComboBox<String> role = new ComboBox<>(
                FXCollections.observableArrayList("STUDENT", "INSTRUCTOR"));
        role.setValue("STUDENT");
        // Academic year is for students only
        role.setOnAction(e -> year.setDisable(!"STUDENT".equals(role.getValue())));

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Role"), role);
        form.addRow(1, new Label("Username"), username);
        form.addRow(2, new Label("Password"), password);
        form.addRow(3, new Label("Full name"), fullName);
        form.addRow(4, new Label("Email"), email);
        form.addRow(5, new Label("Department"), department);
        form.addRow(6, new Label("Academic year"), year);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add user");
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Check the fields before the window closes
        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(ActionEvent.ACTION, event -> {
            String problem = null;
            if (username.getText().isBlank() || password.getText().isBlank()
                    || fullName.getText().isBlank() || email.getText().isBlank()
                    || department.getText().isBlank()) {
                problem = "Please fill in all fields.";
            } else if (!email.getText().contains("@")) {
                problem = "Please enter a valid email.";
            } else if ("STUDENT".equals(role.getValue()) && !year.getText().trim().matches("[1-9]")) {
                problem = "Academic year must be a number from 1 to 9.";
            }
            if (problem != null) {
                Ui.error(problem);
                event.consume();   // keep the window open
            }
        });

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        Request request = Request.of(Op.CREATE_USER);
        request.data.addProperty("username", username.getText().trim());
        request.data.addProperty("password", password.getText());
        request.data.addProperty("role", role.getValue());
        request.data.addProperty("fullName", fullName.getText().trim());
        request.data.addProperty("email", email.getText().trim());
        request.data.addProperty("department", department.getText().trim());
        if ("STUDENT".equals(role.getValue())) {
            request.data.addProperty("academicYear", Integer.parseInt(year.getText().trim()));
        }

        Ui.call(request, response -> {
            Ui.info("User created.");
            loadUsers();
        });
    }
    /** Deletes the selected student or instructor after a confirmation. */
    private void deleteSelected() {
        UserDTO selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Ui.error("Select a user first.");
            return;
        }
        if ("ADMIN".equals(selected.role)) {
            Ui.error("Admin accounts cannot be deleted here.");
            return;
        }
        if (!Ui.confirm("Delete the account \"" + selected.username + "\"?")) return;

        Request request = Request.of(Op.DELETE_USER);
        request.data.addProperty("userId", selected.userId);

        Ui.call(request, response -> {
            Ui.info("User deleted.");
            loadUsers();
        });
    }    /** Edits the profile fields of the selected student or instructor. */
    private void showEditDialog() {
        UserDTO selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Ui.error("Select a user first.");
            return;
        }
        if ("ADMIN".equals(selected.role)) {
            Ui.error("Admin accounts cannot be edited here.");
            return;
        }
        boolean student = "STUDENT".equals(selected.role);

        // The fields start with the current values
        TextField fullName = new TextField(selected.fullName);
        TextField email = new TextField(selected.email);
        TextField department = new TextField(selected.department);
        TextField year = new TextField(
                selected.academicYear == null ? "" : String.valueOf(selected.academicYear));
        year.setDisable(!student);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Full name"), fullName);
        form.addRow(1, new Label("Email"), email);
        form.addRow(2, new Label("Department"), department);
        form.addRow(3, new Label("Academic year"), year);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit " + selected.username);
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.getDialogPane().lookupButton(ButtonType.OK).addEventFilter(ActionEvent.ACTION, event -> {
            String problem = null;
            if (fullName.getText().isBlank() || email.getText().isBlank()
                    || department.getText().isBlank()) {
                problem = "Please fill in all fields.";
            } else if (!email.getText().contains("@")) {
                problem = "Please enter a valid email.";
            } else if (student && !year.getText().trim().matches("[1-9]")) {
                problem = "Academic year must be a number from 1 to 9.";
            }
            if (problem != null) {
                Ui.error(problem);
                event.consume();
            }
        });

        if (dialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

        Request request = Request.of(Op.UPDATE_USER);
        request.data.addProperty("userId", selected.userId);
        request.data.addProperty("fullName", fullName.getText().trim());
        request.data.addProperty("email", email.getText().trim());
        request.data.addProperty("department", department.getText().trim());
        if (student) {
            request.data.addProperty("academicYear", Integer.parseInt(year.getText().trim()));
        }

        Ui.call(request, response -> {
            Ui.info("User updated.");
            loadUsers();
        });
    }
    public Parent getRoot() {
        return root;
    }
}