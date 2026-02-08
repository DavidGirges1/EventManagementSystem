package com.example.pl2finalproject.controllers;


import com.example.pl2finalproject.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.util.Optional;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginBtn;
    @FXML private Hyperlink ReturnHomeLink;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
    }

    @FXML
    private void onLogin() {
        errorLabel.setVisible(false);

        String u = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String p = passwordField.getText() == null ? "" : passwordField.getText().trim();

        if (u.isEmpty() || p.isEmpty()) {
            showError("Username and password are required.");
            return;
        }

        Optional<User> match = AppData.users.stream()
                .filter(user -> user.getUsername().equals(u) && user.getPassword().equals(p))
                .findFirst();

        if (match.isEmpty()) {
            showError("Invalid username or password.");
            return;
        }

        User user = match.get();

        try {
            if (user instanceof Admin) {
                AdminDashboardController ctrl = App.setRoot("admin-dashboard");
                ctrl.setAdmin((Admin) user);
            } else if (user instanceof Customer) {
                CustomerDashboardController ctrl = App.setRoot("customer-dashboard");
                ctrl.setCustomer((Customer) user);
            } else if (user instanceof ProjectManager) {
                PmDashboardController ctrl = App.setRoot("pm-dashboard");
                ctrl.setProjectManager((ProjectManager) user);
            } else if (user instanceof ServiceProvider) {
                SpDashboardController ctrl = App.setRoot("sp-dashboard");
                ctrl.setServiceProvider((ServiceProvider) user);
            } else {
                showError("Unknown user role.");
            }
        } catch (IOException e) {
            showError("Failed to open dashboard: " + e.getMessage());
        }
    }

    @FXML
    private void onReturnHome() {
        try {
            App.setRoot("main-view");
        } catch (IOException e) {
            showError("Failed to return Home page: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }
}
