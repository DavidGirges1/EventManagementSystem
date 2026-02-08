package com.example.pl2finalproject.controllers;

import com.example.pl2finalproject.*;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class AdminDashboardController {

    @FXML private Label welcomeLabel;

    // Tab A: Pending Requests
    @FXML private TableView<Booking> pendingTable;
    @FXML private TableColumn<Booking, Integer> pColRes;
    @FXML private TableColumn<Booking, String> pColStatus;
    @FXML private ComboBox<ProjectManager> pmCombo;

    // Tab B: Users CRUD
    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Integer> uColId;
    @FXML private TableColumn<User, String> uColUsername;
    @FXML private TableColumn<User, String> uColEmail;
    @FXML private TableColumn<User, String> uColRole;

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> roleCombo;

    private Admin admin;

    @FXML
    public void initialize() {
        // Pending table
        pColRes.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getReservationNumber()));
        pColStatus.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getStatus()));

        // Users table
        uColId.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getUserId()));
        uColUsername.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getUsername()));
        uColEmail.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getEmail()));
        uColRole.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getClass().getSimpleName()));

        roleCombo.setItems(FXCollections.observableArrayList(
                "Admin", "Customer", "ProjectManager", "ServiceProvider"
        ));

        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                usernameField.setText(newV.getUsername());
                emailField.setText(newV.getEmail());
                passwordField.setText(""); // don’t auto-show
                roleCombo.setValue(newV.getClass().getSimpleName());
            }
        });
    }

    public void setAdmin(Admin admin) {
        this.admin = admin;
        welcomeLabel.setText("Welcome, " + admin.getUsername() + " (Admin)");
        refreshAll();
    }

    @FXML
    private void onLogout() {
        try { App.setRoot("main-view"); }
        catch (IOException e) { alertError(e.getMessage()); }
    }

    @FXML
    private void onRefreshPending() {
        refreshPending();
    }

    @FXML
    private void onAssignToPm() {
        Booking selected = pendingTable.getSelectionModel().getSelectedItem();
        ProjectManager pm = pmCombo.getValue();

        if (selected == null) { alertError("Select a pending booking."); return; }
        if (pm == null) { alertError("Select a Project Manager."); return; }

        admin.resendRequestToPM(selected, pm.getUserId());
        refreshPending();
    }

    @FXML
    private void onRefreshUsers() {
        refreshUsers();
    }

    @FXML
    private void onAddUser() {
        String u = safe(usernameField.getText());
        String p = safe(passwordField.getText());
        String e = safe(emailField.getText());
        String role = roleCombo.getValue();

        if (u.isEmpty() || p.isEmpty() || e.isEmpty() || role == null) {
            alertError("Fill username, password, email, and role.");
            return;
        }
        if (!e.contains("@")) { alertError("Invalid email."); return; }

        int id = AppData.getNextUserId();
        User newUser = createUserByRole(role, id, u, p, e);
        if (newUser == null) { alertError("Invalid role."); return; }

        admin.addUser(newUser);
        refreshUsers();
        refreshPmCombo();
        clearForm();
    }

    @FXML
    private void onUpdateUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) { alertError("Select a user to update."); return; }

        String newU = safe(usernameField.getText());
        String newP = safe(passwordField.getText());
        String newE = safe(emailField.getText());

        admin.updateUser(
                selected.getUserId(),
                newU.isEmpty() ? null : newU,
                newP.isEmpty() ? null : newP,
                newE.isEmpty() ? null : newE
        );
        refreshUsers();
        refreshPmCombo();

    }

    @FXML
    private void onDeleteUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) { alertError("Select a user to delete."); return; }

        Alert c = new Alert(Alert.AlertType.CONFIRMATION);
        c.setTitle("Delete User");
        c.setHeaderText("Delete user ID " + selected.getUserId() + "?");
        if (c.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            admin.deleteUser(selected.getUserId());
            refreshUsers();
            refreshPmCombo();
            clearForm();
        }
    }

    private void refreshAll() {
        refreshPending();
        refreshUsers();
        refreshPmCombo();
    }

    private void refreshPending() {
        List<Booking> pending = admin.receiveRequestFromCustomer();
        pendingTable.setItems(FXCollections.observableArrayList(pending));
    }

    private void refreshUsers() {
        usersTable.setItems(FXCollections.observableArrayList(AppData.users));
    }

    private void refreshPmCombo() {
        List<ProjectManager> pms = AppData.users.stream()
                .filter(u -> u instanceof ProjectManager)
                .map(u -> (ProjectManager) u)
                .collect(Collectors.toList());
        pmCombo.setItems(FXCollections.observableArrayList(pms));
    }

    private User createUserByRole(String role, int id, String u, String p, String e) {
        return switch (role) {
            case "Admin" -> new Admin(id, u, p, e);
            case "Customer" -> new Customer(id, u, p, e);
            case "ProjectManager" -> new ProjectManager(id, u, p, e);
            case "ServiceProvider" -> new ServiceProvider(id, u, p, e);
            default -> null;
        };
    }

    private void clearForm() {
        usernameField.clear();
        passwordField.clear();
        emailField.clear();
        roleCombo.setValue(null);
    }

    private String safe(String s) { return s == null ? "" : s.trim(); }

    private void alertError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
