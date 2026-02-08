package com.example.pl2finalproject.controllers;

import com.example.pl2finalproject.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import javafx.scene.control.ListCell;
import javafx.util.StringConverter;

public class PmDashboardController {

    @FXML private Label welcomeLabel;

    // Tab A
    @FXML private TableView<Booking> myRequestsTable;
    @FXML private TableColumn<Booking, Integer> aColRes;
    @FXML private TableColumn<Booking, String> aColStatus;

    // Tab B
    @FXML private TableView<Booking> assignableTable;
    @FXML private ComboBox<ServiceProvider> spCombo;
    @FXML private TableColumn<Booking, Integer> bColRes;
    @FXML private TableColumn<Booking, String> bColStatus;

    // Tab C (Generate Bill)
    @FXML private ComboBox<Customer> customerCombo;
    @FXML private TextArea billArea;

    // Tab D (OLD: Contact Customer) - optional now
    @FXML private ComboBox<Customer> contactCustomerCombo;
    @FXML private TextArea messageArea;

    // Messages tab (NEW) - optional now
    @FXML private ComboBox<Booking> pmMsgBookingCombo;
    @FXML private TableView<Message> pmMessagesTable;
    @FXML private TableColumn<Message, String> pmMColTime;
    @FXML private TableColumn<Message, String> pmMColFrom;
    @FXML private TableColumn<Message, String> pmMColType;
    @FXML private TableColumn<Message, String> pmMColPreview;
    @FXML private TextArea pmMessageBodyArea;
    @FXML private TextArea pmComposeArea;

    private ProjectManager pm;

    @FXML
    public void initialize() {
        // Booking tables
        if (bColRes != null) bColRes.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getReservationNumber()));
        if (bColStatus != null) bColStatus.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getStatus()));

        if (aColRes != null) aColRes.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getReservationNumber()));
        if (aColStatus != null) aColStatus.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getStatus()));

        // Messages table (guard in case the tab / ids aren’t in FXML)
        if (pmMessagesTable != null) {
            if (pmMColTime != null) pmMColTime.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getCreatedAtDisplay()));
            if (pmMColFrom != null) pmMColFrom.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(displayUser(d.getValue().getSenderId())));
            if (pmMColType != null) pmMColType.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getType().name()));
            if (pmMColPreview != null) pmMColPreview.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(preview(d.getValue().getBody())));

            pmMessagesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
                if (pmMessageBodyArea == null) return;
                if (newV == null) pmMessageBodyArea.clear();
                else pmMessageBodyArea.setText(newV.getBody());
            });
        }

        if (pmMsgBookingCombo != null) {
            pmMsgBookingCombo.valueProperty().addListener((obs, oldV, newV) -> {
                if (newV != null) refreshMessages();
            });
        }
    }

    public void setProjectManager(ProjectManager pm) {
        this.pm = pm;
        if (welcomeLabel != null) {
            welcomeLabel.setText("Welcome, " + pm.getUsername() + " (Project Manager)");
        }
        refreshAll();
    }

    @FXML
    private void onLogout() {
        try { App.setRoot("main-view"); }
        catch (IOException e) { alertError(e.getMessage()); }
    }

    // Tab A
    @FXML
    private void onReceiveRequests() {
        refreshRequestsTables();
    }

    // Tab B
    @FXML
    private void onSendToSp() {
        Booking b = (assignableTable == null) ? null : assignableTable.getSelectionModel().getSelectedItem();
        ServiceProvider sp = (spCombo == null) ? null : spCombo.getValue();

        if (b == null) { alertError("Select a booking to assign."); return; }
        if (sp == null) { alertError("Select a Service Provider."); return; }

        pm.sendRequestToSP(b, sp.getUserId());
        refreshRequestsTables();
        refreshPmMsgBookingCombo(); // keep messages booking list in sync
    }

    // Tab C
    @FXML
    private void onGenerateBill() {
        if (customerCombo == null || billArea == null) {
            alertError("Bill UI is missing from FXML.");
            return;
        }

        Customer c = customerCombo.getValue();
        if (c == null) { alertError("Select a customer."); return; }

        Bill bill = pm.generateBill(c.getUserId());
        if (bill == null) {
            billArea.appendText("No READY + priced (unbilled) booking found for this customer.\n\n");
            return;
        }

        billArea.appendText(
                "----------- Bill -----------\n" +
                        "Bill ID: " + bill.getBillId() + "\n" +
                        "Customer ID: " + c.getUserId() + "\n" +
                        "Details: " + bill.getDetails() + "\n" +
                        "Amount: $" + bill.getAmount() + "\n" +
                        "----------------------------\n\n"
        );

        Customer selected = customerCombo.getValue();
        refreshCustomerCombos(); // safe now (guards)
        customerCombo.setValue(selected);
    }

    // Tab D (optional old feature)
    @FXML
    private void onSendMessageToCustomer() {
        if (contactCustomerCombo == null || messageArea == null) {
            alertError("Contact Customer UI is missing from FXML.");
            return;
        }

        Customer c = contactCustomerCombo.getValue();
        String msg = messageArea.getText() == null ? "" : messageArea.getText().trim();

        if (c == null) { alertError("Select a customer."); return; }
        if (msg.isEmpty()) { alertError("Message cannot be empty."); return; }

        pm.contactCustomer(c.getUserId(), msg); // console
        alertInfo("Message Sent", "Message sent to Customer ID " + c.getUserId());
        messageArea.clear();
    }

    // Messages tab (new)
    @FXML
    private void onRefreshMessages() {
        refreshMessages();
    }

    @FXML
    private void onSendMessage() {
        if (pm == null) return;
        if (pmMsgBookingCombo == null || pmComposeArea == null) {
            alertError("Messages UI is missing from FXML.");
            return;
        }

        Booking b = pmMsgBookingCombo.getValue();
        String body = pmComposeArea.getText() == null ? "" : pmComposeArea.getText().trim();

        if (b == null) { alertError("Select a booking."); return; }

        try {
            MessageService.sendPmToCustomer(pm.getUserId(), b.getReservationNumber(), body);
            pmComposeArea.clear();
            refreshMessages();
        } catch (IllegalArgumentException ex) {
            alertError(ex.getMessage());
        }
    }

    // ---------------- Refresh helpers ----------------

    private void refreshAll() {
        refreshRequestsTables();
        refreshSpCombo();
        refreshCustomerCombos();      // now guarded
        refreshPmMsgBookingCombo();   // now guarded
    }

    private void refreshRequestsTables() {
        if (pm == null) return;

        List<Booking> mine = AppData.bookings.stream()
                .filter(b -> b.getAssignedPmId() == pm.getUserId())
                .collect(Collectors.toList());

        if (myRequestsTable != null) {
            myRequestsTable.setItems(FXCollections.observableArrayList(mine));
        }

        List<Booking> assignable = mine.stream()
                .filter(b -> Booking.STATUS_ASSIGNED_PM.equals(b.getStatus()))
                .collect(Collectors.toList());

        if (assignableTable != null) {
            assignableTable.setItems(FXCollections.observableArrayList(assignable));
        }
    }

    private void refreshSpCombo() {
        if (spCombo == null) return;

        List<ServiceProvider> sps = AppData.users.stream()
                .filter(u -> u instanceof ServiceProvider)
                .map(u -> (ServiceProvider) u)
                .collect(Collectors.toList());

        spCombo.setItems(FXCollections.observableArrayList(sps));
    }

    private void refreshCustomerCombos() {
        if (pm == null) return;

        // If Tab C combos aren’t present, skip safely
        if (customerCombo == null && contactCustomerCombo == null) return;

        List<Integer> myCustomerIds = AppData.bookings.stream()
                .filter(b -> b.getAssignedPmId() == pm.getUserId())
                .map(Booking::getCustomerId)
                .distinct()
                .collect(Collectors.toList());

        List<Customer> customers = AppData.users.stream()
                .filter(u -> u instanceof Customer)
                .map(u -> (Customer) u)
                .filter(c -> myCustomerIds.contains(c.getUserId()))
                .collect(Collectors.toList());

        if (customerCombo != null) {
            customerCombo.setItems(FXCollections.observableArrayList(customers));
            applyCustomerComboRenderer(); // only applies to customerCombo
        }
        if (contactCustomerCombo != null) {
            contactCustomerCombo.setItems(FXCollections.observableArrayList(customers));
        }
    }

    private void refreshPmMsgBookingCombo() {
        if (pm == null) return;
        if (pmMsgBookingCombo == null) return;

        List<Booking> mine = AppData.bookings.stream()
                .filter(b -> b.getAssignedPmId() == pm.getUserId())
                .collect(Collectors.toList());

        Booking current = pmMsgBookingCombo.getValue();
        pmMsgBookingCombo.setItems(FXCollections.observableArrayList(mine));

        if (current != null && mine.stream().anyMatch(x -> x.getReservationNumber() == current.getReservationNumber())) {
            Booking reselect = mine.stream()
                    .filter(x -> x.getReservationNumber() == current.getReservationNumber())
                    .findFirst()
                    .orElse(null);
            pmMsgBookingCombo.setValue(reselect);
        } else if (!mine.isEmpty()) {
            pmMsgBookingCombo.setValue(mine.get(0));
        } else {
            pmMsgBookingCombo.setValue(null);
        }

        // Optional: refresh messages when booking selection changes
        if (pmMsgBookingCombo.getValue() != null) refreshMessages();
    }

    private void applyCustomerComboRenderer() {
        if (customerCombo == null) return;

        customerCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : customerBillDisplay(item));
            }
        });

        customerCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : customerBillDisplay(item));
            }
        });

        customerCombo.setConverter(new StringConverter<>() {
            @Override public String toString(Customer c) {
                return c == null ? "" : customerBillDisplay(c);
            }
            @Override public Customer fromString(String s) { return null; }
        });
    }

    private int findNextBillIdForCustomer(int customerId) {
        if (pm == null) return -1;

        for (Booking b : AppData.bookings) {
            boolean sameCustomer = b.getCustomerId() == customerId;
            boolean assignedToMe = b.getAssignedPmId() == pm.getUserId();
            boolean ready = Booking.STATUS_READY.equals(b.getStatus());
            boolean priced = b.getPrice() > 0.0;

            if (sameCustomer && assignedToMe && ready && priced) {
                return b.getReservationNumber();
            }
        }
        return -1;
    }

    private String customerBillDisplay(Customer c) {
        int nextBillId = findNextBillIdForCustomer(c.getUserId());
        String billText = (nextBillId > 0) ? ("Next Bill: #" + nextBillId) : "Next Bill: None";
        return c.getUsername() + " (ID: " + c.getUserId() + ") | " + billText;
    }

    private void refreshMessages() {
        if (pm == null) return;
        if (pmMsgBookingCombo == null || pmMessagesTable == null) return;

        Booking b = pmMsgBookingCombo.getValue();
        if (b == null) {
            pmMessagesTable.setItems(FXCollections.observableArrayList());
            if (pmMessageBodyArea != null) pmMessageBodyArea.clear();
            return;
        }

        try {
            List<Message> thread = MessageService.getThreadForBooking(pm.getUserId(), b.getReservationNumber());
            pmMessagesTable.setItems(FXCollections.observableArrayList(thread));
            MessageService.markThreadRead(pm.getUserId(), b.getReservationNumber());
        } catch (IllegalArgumentException ex) {
            alertError(ex.getMessage());
        }
    }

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
        return s.length() <= 60 ? s : s.substring(0, 60) + "...";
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
