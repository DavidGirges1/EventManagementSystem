package com.example.pl2finalproject;

public class Bill {
    private int billId;
    private double amount;
    private String details;

    public Bill(int billId, double amount, String details) {
        this.billId = billId;
        this.amount = amount;
        this.details = details;
    }


    public int getBillId() { return billId; }
    public double getAmount() { return amount; }
    public String getDetails() { return details; }
}