package com.example.pl2finalproject;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;


public class App extends Application {
    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        FileManager.loadUsers();
        FileManager.loadBookings();
        FileManager.loadMessages();

        boolean hasAdmin = AppData.users.stream().anyMatch(u -> u instanceof Admin);
        if (!hasAdmin) {
            AppData.users.add(new Admin(AppData.getNextUserId(), "admin", "admin", "admin@sys.com"));
            FileManager.saveUsers();
        }

        scene = new Scene(loadFXML(), 900, 600);

        scene.getStylesheets().add(
                App.class.getResource("style.css").toExternalForm()
        );

        stage.setTitle("Event Management System");
        stage.setScene(scene);
        stage.show();
    }

    public static <T> T setRoot(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        Parent root = loader.load();
        scene.setRoot(root);
        return loader.getController();
    }

    private static Parent loadFXML() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("main-view" + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}
