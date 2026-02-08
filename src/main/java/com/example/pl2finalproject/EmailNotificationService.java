package com.example.pl2finalproject;

public class EmailNotificationService {
    public static void sendReservationEmail(String email, int resNumber, String password) {
        System.out.println("\n[SYSTEM EMAIL] To: " + email);
        System.out.println("Subject: Reservation #" + resNumber + " Confirmed");
        System.out.println("Body: Your account password is: " + password);
        System.out.println("--------------------------------------------------\n");
    }
}