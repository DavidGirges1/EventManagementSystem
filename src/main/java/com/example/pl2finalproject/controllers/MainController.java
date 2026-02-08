package com.example.pl2finalproject.controllers;

import com.example.pl2finalproject.App;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.IOException;

public class MainController {

    @FXML private ImageView bannerImageView;

    @FXML
    public void initialize() {
        try {
            Image img = new Image(getClass().getResourceAsStream(
                    "/com/example/pl2finalproject/images/banner.png"
            ));
            bannerImageView.setImage(img);
        } catch (Exception ignored) {}
    }

    @FXML
    private void onContinueToLogin() {
        try {
            App.setRoot("login-view");
        } catch (IOException e) {
            showAlert("Failed to open login view: " + e.getMessage());
        }
    }

    @FXML
    private void onGoToSignup() {
        try {
            App.setRoot("register-view");
        } catch (IOException e) {
            showAlert("Failed to open register view: " + e.getMessage());
        }
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle("Warning");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
