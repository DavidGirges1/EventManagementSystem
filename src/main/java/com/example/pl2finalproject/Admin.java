package com.example.pl2finalproject;

import java.util.ArrayList;
import java.util.List;

public class Admin extends User {

    public Admin(int id, String username, String password, String email) {
        super(id, username, password, email);
    }

    public List<Booking> receiveRequestFromCustomer() {
        List<Booking> pendingBookings = new ArrayList<>();
        for (Booking booking : AppData.bookings) {
            if (Booking.STATUS_PENDING.equals(booking.getStatus())) {
                pendingBookings.add(booking);
            }
        }

        if (pendingBookings.isEmpty()) {
            System.out.println("No pending requests found.");
        } else {
            System.out.println("Found " + pendingBookings.size() + " pending requests.");
        }
        return pendingBookings;
    }

    public void resendRequestToPM(Booking booking, int pmId) {
        if (!Booking.STATUS_PENDING.equals(booking.getStatus())) {
            System.out.println("[ERROR] Only PENDING bookings can be assigned to PM.");
            return;
        }

        boolean pmExists = AppData.users.stream()
                .anyMatch(u -> u instanceof ProjectManager && u.getUserId() == pmId);

        if (!pmExists) {
            System.out.println("[ERROR] PM ID not found.");
            return;
        }

        booking.setAssignedPmId(pmId);
        booking.setStatus(Booking.STATUS_ASSIGNED_PM);
        FileManager.saveBookings();
        MessageService.sendSystemAssignmentMessage(booking, pmId);

    }


    public void addUser(User user) {
        AppData.users.add(user);
        FileManager.saveUsers();
        System.out.println("User " + user.getUsername() + " added successfully.");
    }

    public void deleteUser(int userId) {
        User userToDelete = null;
        for(User u : AppData.users) {
            if(u.getUserId() == userId) {
                userToDelete = u;
                break;
            }
        }

        if(userToDelete != null) {
            AppData.users.remove(userToDelete);
            FileManager.saveUsers();
            System.out.println("User ID " + userId + " deleted.");
        } else {
            System.out.println("User not found.");
        }
    }

    public void updateUser(int userId, String newUsername, String newPassword, String newEmail) {
        for (User u : AppData.users) {
            if (u.getUserId() == userId) {
                if(newUsername != null) u.setUsername(newUsername);
                if(newPassword != null) u.setPassword(newPassword);
                if(newEmail != null) u.setEmail(newEmail);

                FileManager.saveUsers();
                System.out.println("User ID " + userId + " updated successfully.");
                return;
            }
        }
        System.out.println("User not found.");
    }


}