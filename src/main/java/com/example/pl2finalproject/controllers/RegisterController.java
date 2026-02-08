package com.example.pl2finalproject.controllers;

import com.example.pl2finalproject.App;
import com.example.pl2finalproject.AppData;
import com.example.pl2finalproject.Customer;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField emailField;
    @FXML private Button createBtn;
    @FXML private Button backBtn;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
    }

    @FXML
    private void onCreate() {
        errorLabel.setVisible(false);

        String u = safe(usernameField.getText());
        String p = safe(passwordField.getText());
        String e = safe(emailField.getText());

        if (u.isEmpty() || p.isEmpty() || e.isEmpty()) {
            showError("All fields are required.");
            return;
        }
        if (!e.contains("@")) {
            showError("Email must contain '@'.");
            return;
        }
        boolean usernameTaken = AppData.users.stream().anyMatch(x -> x.getUsername().equals(u));
        if (usernameTaken) {
            showError("Username already exists.");
            return;
        }

        Customer created = Customer.createAccount(u, p, e);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Account Created");
        alert.setHeaderText("Customer account created successfully");
        alert.setContentText("Your User ID: " + created.getUserId() + "\n(Email simulation printed in console)");
        alert.showAndWait();

        try {
            App.setRoot("login-view");
        } catch (IOException ex) {
            showError("Failed to open login page: " + ex.getMessage());
        }
    }

    @FXML
    private void onBack() {
        try {
            App.setRoot("main-view");
        } catch (IOException e) {
            showError("Failed to go back: " + e.getMessage());
        }
    }

    private String safe(String s) { return s == null ? "" : s.trim(); }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }
}
