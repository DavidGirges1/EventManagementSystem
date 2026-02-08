package com.example.pl2finalproject;



public class Customer extends User{
    public Customer(int id, String name, String pass, String email) {
        super(id, name, pass, email);
    }

    public static Customer createAccount(String username, String password, String email) {
        int newId = AppData.getNextUserId();
        Customer newCustomer = new Customer(newId, username, password, email);
        AppData.users.add(newCustomer);
        FileManager.saveUsers();
        EmailNotificationService.sendReservationEmail(email , newId , password);
        System.out.println("[SUCCESS] Account created for: " + username);
        return newCustomer;
    }

    public Booking bookEvent(String details){
        int resNum = AppData.getNextBookingId();
        Booking newBooking = new Booking(resNum , details , this.userId);
        AppData.bookings.add(newBooking);
        System.out.println("\n[Bookimg Confirmation] Booking #" + resNum + " created by " + this.username);
        System.out.println("Details : " + details);
        System.out.println("Initial Status : " + newBooking.getStatus());
        FileManager.saveBookings();
        EmailNotificationService.sendReservationEmail(this.email, resNum, this.password);
        return newBooking;
    }



    public void cancelBooking(int resNum) {
        for (Booking b : AppData.bookings) {

            if (b.getReservationNumber() == resNum && b.getCustomerId() == this.userId) {
                if (!Booking.STATUS_PENDING.equals(b.getStatus())) {
                    System.out.println("Error: Cannot cancel Booking #" + resNum +
                            " because it is already in progress. Current Status: " + b.getStatus());
                    return;
                }
                if (Booking.STATUS_CANCELLED.equals(b.getStatus())) {
                    System.out.println("Info: Booking #" + resNum + " is already cancelled.");
                    return;
                }
                b.setStatus(Booking.STATUS_CANCELLED);
                System.out.println("Success: Booking #" + resNum + " has been cancelled.");
                FileManager.saveBookings();
                return;
            }
        }

        System.out.println("Error: Booking not found or does not belong to you.");
    }


    public void editBooking(int resNum, String newDetails) {
        boolean found = false;
        for (Booking b : AppData.bookings) {
            if (b.getReservationNumber() == resNum && b.getCustomerId() == this.userId) {
                // Only allow editing if the admin hasn't processed it yet
                if (b.getStatus().equals(Booking.STATUS_PENDING)) {
                    b.setEventDetails(newDetails);
                    System.out.println("Success: Booking #" + resNum + " details updated.");
                    FileManager.saveBookings();
                } else {
                    System.out.println("Error: Cannot edit. Booking is already in progress.");
                }
                found = true;
                break;
            }
        }
        if (!found) {
            System.out.println("Error: Booking not found.");
        }
    }
}