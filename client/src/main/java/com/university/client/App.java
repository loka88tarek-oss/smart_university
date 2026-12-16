package com.university.client;

import com.university.client.network.AsyncTask;
import com.university.client.network.ServerConnection;
import com.university.client.ui.AdminDashboardView;
import com.university.client.ui.DashboardView;
import com.university.client.ui.InstructorDashboardView;
import com.university.client.ui.LoginView;
import com.university.client.ui.Theme;
import com.university.client.ui.Ui;
import com.university.common.model.UserDTO;
import javafx.application.Application;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Smart University");
        Ui.onSessionLost = this::showLogin;   // connection lost / session expired -> back to login
        Scene scene = new Scene(new LoginView(this::showDashboard).getRoot(), 900, 600);
        scene.getStylesheets().add(Theme.stylesheet());
        stage.setScene(scene);
        stage.show();
    }

    private void showDashboard(UserDTO user) {
        Parent screen;
        if ("ADMIN".equals(user.role)) {
            screen = new AdminDashboardView(user, this::showLogin).getRoot();
        } else if ("INSTRUCTOR".equals(user.role)) {
            screen = new InstructorDashboardView(user, this::showLogin).getRoot();
        } else if ("STUDENT".equals(user.role)) {
            screen = new DashboardView(user, this::showLogin).getRoot();
        } else {
            showLogin();
            return;
        }
        stage.getScene().setRoot(screen);
    }

    private void showLogin() {
        stage.getScene().setRoot(new LoginView(this::showDashboard).getRoot());
    }

    @Override
    public void stop() {
        ServerConnection.getInstance().close();
        AsyncTask.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}