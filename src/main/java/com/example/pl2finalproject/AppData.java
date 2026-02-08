package com.example.pl2finalproject;

import java.util.ArrayList;
import java.util.List;

public class AppData {
    public static List<User> users = new ArrayList<>();
    public static List<Booking> bookings = new ArrayList<>();
    public static List<Message> messages = new ArrayList<>();

    public static int getNextUserId() {
        int max = 0;
        for(User u : users) {
            if(u.getUserId() > max) max = u.getUserId();
        }
        return max + 1;
    }

    public static int getNextBookingId() {
        int max = 0;
        for(Booking b : bookings) {
            if(b.getReservationNumber() > max) max = b.getReservationNumber();
        }
        return max + 1;
    }


    public static int getNextMessageId() {
        int max = 0;
        for (Message m : messages) {
            if (m.getMessageId() > max) max = m.getMessageId();
        }
        return max + 1;
    }

}