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

public class CustomerDashboardController {

    @FXML private Label welcomeLabel;

    // Tab A: Book Event
    @FXML private TextArea eventDetailsArea;

    // Tab B: My Bookings
    @FXML private TableView<Booking> bookingsTable;
    @FXML private TableColumn<Booking, Integer> colRes;
    @FXML private TableColumn<Booking, String> colStatus;
    @FXML private TableColumn<Booking, Double> colPrice;
    @FXML private TableColumn<Booking, LocalDate> colReadyDate;

    // Tab C: Messages
    @FXML private ComboBox<Booking> msgBookingCombo;
    @FXML private TableView<Message> messagesTable;
    @FXML private TableColumn<Message, String> mColTime;
    @FXML private TableColumn<Message, String> mColFrom;
    @FXML private TableColumn<Message, String> mColType;
    @FXML private TableColumn<Message, String> mColPreview;
    @FXML private TextArea messageBodyArea;
    @FXML private TextArea composeArea;

    private Customer customer;

    @FXML
    public void initialize() {
        // --- My Bookings table columns ---
        if (colRes != null) {
            colRes.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getReservationNumber()));
        }
        if (colStatus != null) {
            colStatus.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getStatus()));
        }
        if (colPrice != null) {
            colPrice.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getPrice()));
        }
        if (colReadyDate != null) {
            colReadyDate.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getReadyDate()));
        }

        // --- Messages table columns ---
        if (messagesTable != null) {
            if (mColTime != null) {
                mColTime.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getCreatedAtDisplay()));
            }
            if (mColFrom != null) {
                mColFrom.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(displayUser(d.getValue().getSenderId())));
            }
            if (mColType != null) {
                mColType.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getType().name()));
            }
            if (mColPreview != null) {
                mColPreview.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(preview(d.getValue().getBody())));
            }

            messagesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
                if (messageBodyArea == null) return;
                if (newV == null) messageBodyArea.clear();
                else messageBodyArea.setText(newV.getBody());
            });
        }

        if (msgBookingCombo != null) {
            msgBookingCombo.valueProperty().addListener((obs, oldV, newV) -> {
                if (newV != null) refreshMessages();
            });
        }
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
        if (welcomeLabel != null) {
            welcomeLabel.setText("Welcome, " + customer.getUsername() + " (Customer)");
        }

        refreshBookings();

        // Auto-load messages if we have a selected booking
        if (msgBookingCombo != null && msgBookingCombo.getValue() != null) {
            refreshMessages();
        }
    }

    // ---------------- Topbar ----------------

    @FXML
    private void onLogout() {
        try {
            App.setRoot("main-view");
        } catch (IOException e) {
            alertError("Logout failed: " + e.getMessage());
        }
    }

    // ---------------- Tab A: Book Event ----------------

    @FXML
    private void onBookEvent() {
        if (customer == null) return;

        String details = (eventDetailsArea == null || eventDetailsArea.getText() == null)
                ? ""
                : eventDetailsArea.getText().trim();

        if (details.isEmpty()) {
            alertError("Event details cannot be empty.");
            return;
        }

        Booking b = customer.bookEvent(details);
        alertInfo("Booking Created",
                "Booking #" + b.getReservationNumber() + " created.\nStatus: " + b.getStatus());

        if (eventDetailsArea != null) eventDetailsArea.clear();

        refreshBookings();

        // Optional: refresh messages for the currently selected booking
        if (msgBookingCombo != null && msgBookingCombo.getValue() != null) {
            refreshMessages();
        }
    }

    // ---------------- Tab B: My Bookings ----------------

    @FXML
    private void onRefresh() {
        refreshBookings();

        // Optional: keep Messages in sync
        if (msgBookingCombo != null && msgBookingCombo.getValue() != null) {
            refreshMessages();
        }
    }

    @FXML
    private void onEdit() {
        Booking selected = bookingsTable == null ? null : bookingsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alertError("Select a booking first.");
            return;
        }

        if (!Booking.STATUS_PENDING.equals(selected.getStatus())) {
            alertError("You can only edit while status is: " + Booking.STATUS_PENDING);
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selected.getEventDetails());
        dialog.setTitle("Edit Booking");
        dialog.setHeaderText("Edit details for Booking #" + selected.getReservationNumber());
        dialog.setContentText("New Details:");

        dialog.showAndWait().ifPresent(newDetails -> {
            String nd = newDetails == null ? "" : newDetails.trim();
            if (nd.isEmpty()) {
                alertError("Details cannot be empty.");
                return;
            }
            customer.editBooking(selected.getReservationNumber(), nd);
            refreshBookings();

            if (msgBookingCombo != null && msgBookingCombo.getValue() != null) {
                refreshMessages();
            }
        });
    }

    @FXML
    private void onCancel() {
        Booking selected = bookingsTable == null ? null : bookingsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alertError("Select a booking first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Cancel Booking");
        confirm.setHeaderText("Cancel Booking #" + selected.getReservationNumber() + "?");
        confirm.setContentText("This will set status to Cancelled.");

        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            customer.cancelBooking(selected.getReservationNumber());
            refreshBookings();

            if (msgBookingCombo != null && msgBookingCombo.getValue() != null) {
                refreshMessages();
            }
        }
    }

    @FXML
    private void onViewDetails() {
        Booking selected = bookingsTable == null ? null : bookingsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alertError("Select a booking first.");
            return;
        }

        alertInfo("Booking Details",
                "Reservation: #" + selected.getReservationNumber() +
                        "\nStatus: " + selected.getStatus() +
                        "\nPrice: $" + selected.getPrice() +
                        "\nReady Date: " + selected.getReadyDate() +
                        "\n\nDetails:\n" + selected.getEventDetails());
    }

    // ---------------- Tab C: Messages ----------------

    @FXML
    private void onRefreshMessages() {
        refreshMessages();
    }

    @FXML
    private void onSendMessage() {
        if (customer == null) return;

        Booking b = (msgBookingCombo == null) ? null : msgBookingCombo.getValue();
        if (b == null) {
            alertError("Select a booking.");
            return;
        }

        String body = (composeArea == null || composeArea.getText() == null) ? "" : composeArea.getText().trim();

        try {
            MessageService.sendCustomerToPm(customer.getUserId(), b.getReservationNumber(), body);
            if (composeArea != null) composeArea.clear();
            refreshMessages();
        } catch (IllegalArgumentException ex) {
            alertError(ex.getMessage());
        }
    }

    // ---------------- Internal refresh helpers ----------------

    private void refreshBookings() {
        if (customer == null) return;

        List<Booking> mine = AppData.bookings.stream()
                .filter(b -> b.getCustomerId() == customer.getUserId())
                .collect(Collectors.toList());

        if (bookingsTable != null) {
            bookingsTable.setItems(FXCollections.observableArrayList(mine));
        }

        // Messages booking selector
        if (msgBookingCombo != null) {
            Booking current = msgBookingCombo.getValue();
            msgBookingCombo.setItems(FXCollections.observableArrayList(mine));

            // Keep selection stable if possible
            if (current != null && mine.stream().anyMatch(x -> x.getReservationNumber() == current.getReservationNumber())) {
                // Re-select the same booking object from the new list
                Booking reselect = mine.stream()
                        .filter(x -> x.getReservationNumber() == current.getReservationNumber())
                        .findFirst()
                        .orElse(null);
                msgBookingCombo.setValue(reselect);
            } else if (!mine.isEmpty()) {
                msgBookingCombo.setValue(mine.get(0));
            } else {
                msgBookingCombo.setValue(null);
            }
        }
    }

    private void refreshMessages() {
        if (customer == null) return;
        if (msgBookingCombo == null || messagesTable == null) return;

        Booking b = msgBookingCombo.getValue();
        if (b == null) {
            messagesTable.setItems(FXCollections.observableArrayList());
            if (messageBodyArea != null) messageBodyArea.clear();
            return;
        }

        try {
            List<Message> thread = MessageService.getThreadForBooking(customer.getUserId(), b.getReservationNumber());
            messagesTable.setItems(FXCollections.observableArrayList(thread));
            MessageService.markThreadRead(customer.getUserId(), b.getReservationNumber());
        } catch (IllegalArgumentException ex) {
            alertError(ex.getMessage());
        }
    }

    // ---------------- Small UI helpers ----------------

    private String displayUser(int userId) {
        if (userId == MessageService.SYSTEM_ID) return "SYSTEM";
        return AppData.users.stream()
                .filter(u -> u.getUserId() == userId)
                .map(User::getUsername)
                .findFirst()
                .orElse("Unknown");
    }

    private String preview(String body) {
        if (body == null) return "";
        String s = body.replace("\n", " ").trim();
        return (s.length() <= 60) ? s : (s.substring(0, 60) + "...");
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
