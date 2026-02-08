package com.example.pl2finalproject;


public class ProjectManager extends User {


    public ProjectManager(int id, String name, String pass, String email) {
        super(id, name, pass, email);
    }



    public void sendRequestToSP(Booking booking, int spId) {
        booking.setAssignedSpId(spId);
        booking.setStatus(Booking.STATUS_WITH_SP);

        System.out.println(">> Assigning Booking #" + booking.getReservationNumber() + " to SP ID: " + spId);

        FileManager.saveBookings();
    }


    public Bill generateBill(int customerId) {
        System.out.println(">> Generating bill for Customer ID: " + customerId);

        for (Booking b : AppData.bookings) {

            boolean sameCustomer = b.getCustomerId() == customerId;
            boolean assignedToMe = b.getAssignedPmId() == this.getUserId();
            boolean readyToBill = Booking.STATUS_READY.equals(b.getStatus());
            boolean hasPrice = b.getPrice() > 0.0;

            if (sameCustomer && assignedToMe && readyToBill && hasPrice) {

                Bill newBill = new Bill(
                        b.getReservationNumber(),
                        b.getPrice(),
                        b.getEventDetails()
                );

                b.setStatus(Booking.STATUS_BILLED);
                FileManager.saveBookings();

                MessageService.sendSystemBillMessage(newBill, b);
                return newBill;
            }
        }

        System.out.println("No READY + priced (unbilled) bookings found for this customer.");
        return null;
    }




    public void contactCustomer(int customerId, String message) {
        boolean hasRelation = AppData.bookings.stream()
                .anyMatch(b -> b.getAssignedPmId() == this.getUserId() && b.getCustomerId() == customerId);

        if (!hasRelation) {
            System.out.println("[ERROR] You are not assigned to this customer.");
            return;
        }
        System.out.println(">> Sending message to Customer ID " + customerId + ": " + message);
    }

}