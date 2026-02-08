package com.example.pl2finalproject.controllers;

import com.example.pl2finalproject.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class SpDashboardController {

    @FXML private Label welcomeLabel;

    @FXML private TableView<Booking> assignedTable;
    @FXML private TableColumn<Booking, Integer> sColRes;
    @FXML private TableColumn<Booking, String> sColStatus;

    // Pricing tab
    @FXML private Label selectedBookingLabel;
    @FXML private TextField priceField;
    @FXML private DatePicker readyDatePicker;

    private ServiceProvider sp;

    @FXML
    public void initialize() {
        sColRes.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getReservationNumber()));
        sColStatus.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getStatus()));

        assignedTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV == null) {
                selectedBookingLabel.setText("No booking selected");
            } else {
                selectedBookingLabel.setText("Selected: #" + newV.getReservationNumber() + " | " + newV.getEventDetails());
                priceField.setText(newV.getPrice() > 0 ? String.valueOf(newV.getPrice()) : "");
                readyDatePicker.setValue(newV.getReadyDate());
            }
        });
    }

    public void setServiceProvider(ServiceProvider sp) {
        this.sp = sp;
        welcomeLabel.setText("Welcome, " + sp.getUsername() + " (Service Provider)");
        refreshAssigned();
    }

    @FXML
    private void onLogout() {
        try { App.setRoot("main-view"); }
        catch (IOException e) { alertError(e.getMessage()); }
    }

    @FXML
    private void onReceive() {
        sp.receiveRequestFromPM(); // console scan
        refreshAssigned();
    }

    @FXML
    private void onViewDetails() {
        Booking b = assignedTable.getSelectionModel().getSelectedItem();
        if (b == null) { alertError("Select a booking first."); return; }

        alertInfo("Booking Details",
                "Reservation: #" + b.getReservationNumber() +
                        "\nStatus: " + b.getStatus() +
                        "\nPrice: $" + b.getPrice() +
                        "\nReady Date: " + b.getReadyDate() +
                        "\n\nDetails:\n" + b.getEventDetails());
    }

    @FXML
    private void onSetPrice() {
        Booking b = assignedTable.getSelectionModel().getSelectedItem();
        if (b == null) { alertError("Select a booking first."); return; }

        String txt = priceField.getText() == null ? "" : priceField.getText().trim();
        try {
            double price = Double.parseDouble(txt);
            if (price < 0) { alertError("Price must be >= 0"); return; }
            sp.priceRequest(b, price);
            refreshAssigned();
        } catch (NumberFormatException e) {
            alertError("Invalid price number.");
        }
    }

    @FXML
    private void onSetReadyDate() {
        Booking b = assignedTable.getSelectionModel().getSelectedItem();
        if (b == null) { alertError("Select a booking first."); return; }

        LocalDate d = readyDatePicker.getValue();
        if (d == null) { alertError("Select a ready date."); return; }

        if (d.isBefore(LocalDate.now())) {
            alertError("Ready date must be today or later.");
            return;
        }
        sp.determineReadyDate(b, d);
        refreshAssigned();
    }

    @FXML
    private void onMarkReady() {
        Booking b = assignedTable.getSelectionModel().getSelectedItem();
        if (b == null) { alertError("Select a booking first."); return; }

        if (b.getPrice() <= 0) { alertError("Set a valid price first."); return; }
        if (b.getReadyDate() == null) { alertError("Set a ready date first."); return; }

        sp.returnRequestToPM(b);
        refreshAssigned();
    }


    private void refreshAssigned() {
        if (sp == null) return;

        List<Booking> mine = AppData.bookings.stream()
                .filter(b -> b.getAssignedSpId() == sp.getUserId())
                .filter(b -> Booking.STATUS_WITH_SP.equals(b.getStatus()))
                .collect(Collectors.toList());

        assignedTable.setItems(FXCollections.observableArrayList(mine));
    }

    private void alertError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void alertInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
