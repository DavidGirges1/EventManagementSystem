package com.example.pl2finalproject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ServiceProvider extends User {

    private List<Booking> assignedBookings = new ArrayList<>();

    public ServiceProvider(int id, String name, String pass, String email) {
        super(id, name, pass, email);
    }

    public void receiveRequestFromPM() {
        System.out.println(">> Scanning for new tasks...");
        assignedBookings.clear();

        for (Booking b : AppData.bookings) {
            boolean isMyId = b.getAssignedSpId() == this.getUserId();
            boolean isWithSpStatus = b.getStatus().equals(Booking.STATUS_WITH_SP);

            if (isMyId && isWithSpStatus) {
                assignedBookings.add(b);
                System.out.println("Found Booking #" + b.getReservationNumber() + ": " + b.getEventDetails());
            }
        }

        if (assignedBookings.isEmpty()) {
            System.out.println("No new tasks found.");
        }
    }

    public void priceRequest(Booking booking, double price) {
        booking.setPrice(price);
        System.out.println(">> Price set to $" + price + " for Booking #" + booking.getReservationNumber());

        FileManager.saveBookings();
    }

    public void determineReadyDate(Booking booking, LocalDate date) {
        LocalDate old = booking.getReadyDate();
        booking.setReadyDate(date);
        System.out.println(">> Ready Date set to " + date + " for Booking #" + booking.getReservationNumber());
        FileManager.saveBookings();

        if (old == null || !old.equals(date)) {
            MessageService.sendSystemScheduleMessage(
                    booking,
                    "Ready date has been set/updated to: " + date
            );
        }
    }


    public void returnRequestToPM(Booking booking) {
        booking.setStatus(Booking.STATUS_READY);
        System.out.println(">> Booking #" + booking.getReservationNumber() + " sent back to PM.");
        FileManager.saveBookings();

        MessageService.sendSystemScheduleMessage(
                booking,
                "Your booking is now marked READY by the Service Provider."
        );
    }



}