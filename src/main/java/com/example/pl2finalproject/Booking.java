package com.example.pl2finalproject;

import java.time.LocalDate;

public class Booking {
    // Constants to prevent Typos across the team
    public static final String STATUS_PENDING = "Pending Admin";
    public static final String STATUS_ASSIGNED_PM = "Assigned to PM";
    public static final String STATUS_WITH_SP = "With SP";
    public static final String STATUS_READY = "Ready";
    public static final String STATUS_BILLED = "Billed";
    public static final String STATUS_CANCELLED = "Cancelled";


    private int reservationNumber;
    private String eventDetails;
    private double price;
    private LocalDate readyDate;
    private String status;

    // Foreign Keys to link other data in tables
    private int customerId;
    private int assignedPmId;
    private int assignedSpId;

    public Booking(int reservationNumber, String eventDetails, int customerId) {
        this.reservationNumber = reservationNumber;
        this.eventDetails = eventDetails;
        this.customerId = customerId;
        this.status = STATUS_PENDING;
        this.price = 0.0;
        this.readyDate = null;
        this.assignedPmId = 0;
        this.assignedSpId = 0;
    }

    public void setEventDetails(String eventDetails) {
        this.eventDetails = eventDetails;
    }

    // Setters
    public void setStatus(String status) { this.status = status; }
    public void setPrice(double price) { this.price = price; }
    public void setReadyDate(LocalDate readyDate) { this.readyDate = readyDate; }
    public void setAssignedPmId(int assignedPmId) { this.assignedPmId = assignedPmId; }
    public void setAssignedSpId(int assignedSpId) { this.assignedSpId = assignedSpId; }

    // Getters
    public int getReservationNumber() { return reservationNumber; }
    public String getEventDetails() { return eventDetails; }
    public double getPrice() { return price; }
    public LocalDate getReadyDate() { return readyDate; }
    public String getStatus() { return status; }
    public int getCustomerId() { return customerId; }
    public int getAssignedPmId() { return assignedPmId; }
    public int getAssignedSpId() { return assignedSpId; }

    @Override
    public String toString() {
        return "Booking #" + reservationNumber + " | Status: " + status + " | Price: $" + price;
    }
}