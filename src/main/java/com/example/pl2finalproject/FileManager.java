package com.example.pl2finalproject;

import java.io.*;
import java.time.LocalDate;
import java.util.Base64;

public class FileManager {
    private static final String USERS_FILE = "users.txt";
    private static final String BOOKINGS_FILE = "bookings.txt";
    private static final String MESSAGES_FILE = "messages.txt";

    public static void saveUsers() {
        try (PrintWriter out = new PrintWriter(new FileOutputStream(USERS_FILE))) {
            for (User u : AppData.users) {
                // Format: ID,Role,Username,Password,Email
                String line = u.getUserId() + "," +
                        u.getClass().getSimpleName() + "," +
                        u.getUsername() + "," +
                        u.getPassword() + "," +
                        u.getEmail();
                out.println(line);
            }
            System.out.println(">> Data Saved: Users updated.");
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    public static void loadUsers() {
        AppData.users.clear();
        File file = new File(USERS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 5) continue;

                int id = Integer.parseInt(parts[0]);
                String role = parts[1];
                String user = parts[2];
                String pass = parts[3];
                String email = parts[4];

                User newUser = null;
                switch (role) {
                    case "Admin": newUser = new Admin(id, user, pass, email); break;
                    case "Customer": newUser = new Customer(id, user, pass, email); break;
                    case "ProjectManager": newUser = new ProjectManager(id, user, pass, email); break;
                    case "ServiceProvider": newUser = new ServiceProvider(id, user, pass, email); break;
                }

                if (newUser != null) AppData.users.add(newUser);
            }
            System.out.println(">> Data Loaded: " + AppData.users.size() + " users found.");
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
        }
    }

    public static void saveBookings() {
        try (PrintWriter out = new PrintWriter(new FileOutputStream(BOOKINGS_FILE))) {
            for (Booking b : AppData.bookings) {
                String dateStr = (b.getReadyDate() == null) ? "null" : b.getReadyDate().toString();

                // Format: ResNum,Details,Price,ReadyDate,Status,CustID,PmID,SpID
                String line = b.getReservationNumber() + "," +
                        b.getEventDetails().replace(",", " ") + "," +
                        b.getPrice() + "," +
                        dateStr + "," +
                        b.getStatus() + "," +
                        b.getCustomerId() + "," +
                        b.getAssignedPmId() + "," +
                        b.getAssignedSpId();

                out.println(line);
            }
            System.out.println(">> Data Saved: Bookings updated.");
        } catch (IOException e) {
            System.out.println("Error saving bookings: " + e.getMessage());
        }
    }

    public static void loadBookings() {
        AppData.bookings.clear();
        File file = new File(BOOKINGS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 8) continue;

                try {
                    int resNum = Integer.parseInt(parts[0]);
                    String details = parts[1];
                    double price = Double.parseDouble(parts[2]);
                    LocalDate date = parts[3].equals("null") ? null : LocalDate.parse(parts[3]);
                    String status = parts[4];
                    int custId = Integer.parseInt(parts[5]);
                    int pmId = Integer.parseInt(parts[6]);
                    int spId = Integer.parseInt(parts[7]);

                    Booking b = new Booking(resNum, details, custId);
                    b.setPrice(price);
                    b.setReadyDate(date);
                    b.setStatus(status);
                    b.setAssignedPmId(pmId);
                    b.setAssignedSpId(spId);

                    AppData.bookings.add(b);
                } catch (Exception e) {
                    System.out.println("Skipping corrupted line: " + line);
                }
            }
            System.out.println(">> Data Loaded: " + AppData.bookings.size() + " bookings found.");
        } catch (IOException e) {
            System.out.println("Error loading bookings: " + e.getMessage());
        }
    }

    public static void saveMessages() {
        try (PrintWriter out = new PrintWriter(new FileOutputStream(MESSAGES_FILE))) {
            for (Message m : AppData.messages) {
                String bodyB64 = Base64.getEncoder().encodeToString(
                        m.getBody().getBytes() // default charset is fine for English
                );

                // messageId,bookingId,senderId,receiverId,type,createdAtEpochMs,read,bodyBase64
                String line =
                        m.getMessageId() + "," +
                                m.getBookingId() + "," +
                                m.getSenderId() + "," +
                                m.getReceiverId() + "," +
                                m.getType().name() + "," +
                                m.getCreatedAtEpochMs() + "," +
                                m.isRead() + "," +
                                bodyB64;

                out.println(line);
            }
            System.out.println(">> Data Saved: Messages updated.");
        } catch (IOException e) {
            System.out.println("Error saving messages: " + e.getMessage());
        }
    }

    public static void loadMessages() {
        AppData.messages.clear();
        File file = new File(MESSAGES_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 8);
                if (parts.length < 8) continue;

                try {
                    int messageId = Integer.parseInt(parts[0]);
                    int bookingId = Integer.parseInt(parts[1]);
                    int senderId = Integer.parseInt(parts[2]);
                    int receiverId = Integer.parseInt(parts[3]);
                    MessageType type = MessageType.valueOf(parts[4]);
                    long createdAt = Long.parseLong(parts[5]);
                    boolean read = Boolean.parseBoolean(parts[6]);

                    String body = new String(
                            Base64.getDecoder().decode(parts[7])
                    );

                    AppData.messages.add(new Message(
                            messageId, bookingId, senderId, receiverId, type, createdAt, read, body
                    ));
                } catch (Exception ex) {
                    System.out.println("Skipping corrupted message line: " + line);
                }
            }
            System.out.println(">> Data Loaded: " + AppData.messages.size() + " messages found.");
        } catch (IOException e) {
            System.out.println("Error loading messages: " + e.getMessage());
        }
    }
}
