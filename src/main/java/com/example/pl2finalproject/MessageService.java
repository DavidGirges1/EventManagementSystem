package com.example.pl2finalproject;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class MessageService {
    public static final int SYSTEM_ID = 0;
    private static final int MAX_BODY_LEN = 2000;


    public static Message sendCustomerToPm(int customerId, int bookingId, String body) {
        Booking b = requireBooking(bookingId);

        if (b.getCustomerId() != customerId) {
            throw new IllegalArgumentException("Authorization failed: not your booking.");
        }
        if (b.getAssignedPmId() <= 0) {
            throw new IllegalArgumentException("No PM assigned yet for this booking.");
        }

        return sendMessage(customerId, b.getAssignedPmId(), bookingId, MessageType.TEXT, body);
    }

    public static Message sendPmToCustomer(int pmId, int bookingId, String body) {
        Booking b = requireBooking(bookingId);

        if (b.getAssignedPmId() != pmId) {
            throw new IllegalArgumentException("Authorization failed: booking not assigned to you.");
        }
        return sendMessage(pmId, b.getCustomerId(), bookingId, MessageType.TEXT, body);
    }

    public static void sendSystemBillMessage(Bill bill, Booking booking) {
        String msg =
                "✅ Your bill is ready.\n\n" +
                        "Bill ID: " + bill.getBillId() + "\n" +
                        "Booking #: " + booking.getReservationNumber() + "\n" +
                        "Amount: $" + bill.getAmount() + "\n\n" +
                        "Details:\n" + bill.getDetails();

        sendMessage(SYSTEM_ID, booking.getCustomerId(), booking.getReservationNumber(), MessageType.BILL, msg);
    }

    public static void sendSystemScheduleMessage(Booking booking, String scheduleText) {
        String msg =
                "📅 Schedule update for Booking #" + booking.getReservationNumber() + "\n\n" +
                        scheduleText + "\n\n" +
                        "Status: " + booking.getStatus() + "\n" +
                        "Ready Date: " + booking.getReadyDate();

        sendMessage(SYSTEM_ID, booking.getCustomerId(), booking.getReservationNumber(), MessageType.SCHEDULE, msg);
    }

    public static void sendSystemAssignmentMessage(Booking booking, int pmId) {
        String pmName = findUserName(pmId);
        String msg =
                "👤 A Project Manager has been assigned to your booking.\n\n" +
                        "Booking #: " + booking.getReservationNumber() + "\n" +
                        "PM: " + pmName + " (ID: " + pmId + ")\n" +
                        "You can now message your PM from the Messages tab.";

        sendMessage(SYSTEM_ID, booking.getCustomerId(), booking.getReservationNumber(), MessageType.ASSIGNMENT, msg);
    }

    public static List<Message> getThreadForBooking(int userId, int bookingId) {
        Booking b = requireBooking(bookingId);
        requireParticipant(userId, b);

        return AppData.messages.stream()
                .filter(m -> m.getBookingId() == bookingId)
                .filter(m -> m.getSenderId() == userId || m.getReceiverId() == userId || m.getSenderId() == SYSTEM_ID)
                .sorted(Comparator.comparingLong(Message::getCreatedAtEpochMs))
                .collect(Collectors.toList());
    }

    public static List<Message> getAllForUser(int userId) {
        return AppData.messages.stream()
                .filter(m -> m.getSenderId() == userId || m.getReceiverId() == userId)
                .sorted(Comparator.comparingLong(Message::getCreatedAtEpochMs).reversed())
                .collect(Collectors.toList());
    }

    public static void markThreadRead(int userId, int bookingId) {
        Booking b = requireBooking(bookingId);
        requireParticipant(userId, b);

        boolean changed = false;
        for (Message m : AppData.messages) {
            if (m.getBookingId() == bookingId && m.getReceiverId() == userId && !m.isRead()) {
                m.markRead();
                changed = true;
            }
        }
        if (changed) FileManager.saveMessages();
    }


    private static Message sendMessage(int senderId, int receiverId, int bookingId, MessageType type, String body) {
        String clean = safeBody(body);

        Booking b = requireBooking(bookingId);

        // Only allow: (customer <-> assigned PM) or SYSTEM -> participant
        if (senderId != SYSTEM_ID) {
            requireParticipant(senderId, b);
        }
        if (receiverId != SYSTEM_ID) {
            requireParticipant(receiverId, b);
        }

        if (senderId != SYSTEM_ID && receiverId != SYSTEM_ID) {
            int cust = b.getCustomerId();
            int pm = b.getAssignedPmId();
            boolean okPair =
                    (senderId == cust && receiverId == pm) ||
                            (senderId == pm && receiverId == cust);

            if (!okPair) {
                throw new IllegalArgumentException("Authorization failed: sender/receiver not valid for this booking.");
            }
        }

        int id = AppData.getNextMessageId();
        Message m = new Message(
                id,
                bookingId,
                senderId,
                receiverId,
                type,
                System.currentTimeMillis(),
                false,
                clean
        );

        AppData.messages.add(m);
        FileManager.saveMessages();
        return m;
    }

    private static String safeBody(String body) {
        String s = (body == null) ? "" : body.trim();
        if (s.isEmpty()) throw new IllegalArgumentException("Message cannot be empty.");
        if (s.length() > MAX_BODY_LEN) throw new IllegalArgumentException("Message too long (max " + MAX_BODY_LEN + ").");
        return s;
    }

    private static Booking requireBooking(int bookingId) {
        Optional<Booking> ob = AppData.bookings.stream()
                .filter(x -> x.getReservationNumber() == bookingId)
                .findFirst();
        if (ob.isEmpty()) throw new IllegalArgumentException("Booking not found.");
        return ob.get();
    }

    private static void requireParticipant(int userId, Booking b) {
        if (userId == SYSTEM_ID) return;
        boolean isCustomer = b.getCustomerId() == userId;
        boolean isPm = b.getAssignedPmId() == userId;
        if (!isCustomer && !isPm) {
            throw new IllegalArgumentException("Authorization failed: you are not a participant in this booking.");
        }
    }

    private static String findUserName(int userId) {
        return AppData.users.stream()
                .filter(u -> u.getUserId() == userId)
                .map(User::getUsername)
                .findFirst()
                .orElse("Unknown");
    }
}
