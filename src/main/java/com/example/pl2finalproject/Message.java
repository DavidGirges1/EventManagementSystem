package com.example.pl2finalproject;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

public class Message {
    private final int messageId;
    private final int bookingId;
    private final int senderId;
    private final int receiverId;
    private final MessageType type;
    private final long createdAtEpochMs;
    private boolean read;
    private final String body;

    public Message(int messageId,
                   int bookingId,
                   int senderId,
                   int receiverId,
                   MessageType type,
                   long createdAtEpochMs,
                   boolean read,
                   String body) {
        this.messageId = messageId;
        this.bookingId = bookingId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.type = type;
        this.createdAtEpochMs = createdAtEpochMs;
        this.read = read;
        this.body = body;
    }

    public int getMessageId() { return messageId; }
    public int getBookingId() { return bookingId; }
    public int getSenderId() { return senderId; }
    public int getReceiverId() { return receiverId; }
    public MessageType getType() { return type; }
    public long getCreatedAtEpochMs() { return createdAtEpochMs; }
    public boolean isRead() { return read; }
    public String getBody() { return body; }

    public void markRead() { this.read = true; }

    public String getCreatedAtDisplay() {
        LocalDateTime dt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(createdAtEpochMs),
                ZoneId.systemDefault()
        );
        return dt.toString().replace('T', ' ');
    }
}
