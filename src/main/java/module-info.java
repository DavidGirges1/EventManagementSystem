module com.example.pl2finalproject {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;


    opens com.example.pl2finalproject to javafx.fxml;
    opens com.example.pl2finalproject.controllers to javafx.fxml;
    exports com.example.pl2finalproject;
}