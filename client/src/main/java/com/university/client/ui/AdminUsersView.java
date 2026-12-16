package com.university.client.ui;

import com.university.common.model.UserDTO;
import com.university.common.protocol.Op;
import com.university.common.protocol.Request;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Admin screen: table of all user accounts. */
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

        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> loadUsers());

        root = new VBox(12, title, refresh, usersTable);
        root.setPadding(new Insets(24));
        VBox.setVgrow(usersTable, Priority.ALWAYS);

        loadUsers();
    }

    private void loadUsers() {
        Ui.call(Request.of(Op.GET_USERS), response ->
                usersTable.setItems(FXCollections.observableArrayList(
                        Ui.list(response, UserDTO.class))));
    }

    public Parent getRoot() {
        return root;
    }
}