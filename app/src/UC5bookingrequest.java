/**
 * UseCase5BookingQueueApp
 *
 * Demonstrates booking request intake using a Queue (FIFO).
 *
 * Key Features:
 * - Reservation class (represents booking intent)
 * - Queue to store requests in arrival order
 * - No inventory updates (read-only stage)
 * - Fairness using FIFO principle
 *
 * This is a SINGLE FILE implementation.
 *
 * @author YourName
 * @version 1.0
 */

import java.util.LinkedList;
import java.util.Queue;

public class UC5bookingrequest {

    // -------------------- RESERVATION --------------------
    static class Reservation {
        private String guestName;
        private String roomType;

        public Reservation(String guestName, String roomType) {
            this.guestName = guestName;
            this.roomType = roomType;
        }

        public String getGuestName() {
            return guestName;
        }

        public String getRoomType() {
            return roomType;
        }

        public void display() {
            System.out.println("Guest: " + guestName + " | Requested Room: " + roomType);
        }
    }

    // -------------------- BOOKING QUEUE --------------------
    static class BookingRequestQueue {

        private Queue<Reservation> queue;

        public BookingRequestQueue() {
            queue = new LinkedList<>();
        }

        // Add request to queue (FIFO order preserved)
        public void addRequest(Reservation reservation) {
            queue.offer(reservation);
            System.out.println("Request added for " + reservation.getGuestName());
        }

        // View all requests (without removing)
        public void displayQueue() {
            System.out.println("\n=== Booking Request Queue (FIFO Order) ===");

            for (Reservation r : queue) {
                r.display();
            }
        }
    }

    // -------------------- MAIN --------------------
    public static void main(String[] args) {

        BookingRequestQueue bookingQueue = new BookingRequestQueue();

        // Simulate guest booking requests
        bookingQueue.addRequest(new Reservation("Alice", "Single Room"));
        bookingQueue.addRequest(new Reservation("Bob", "Double Room"));
        bookingQueue.addRequest(new Reservation("Charlie", "Suite Room"));
        bookingQueue.addRequest(new Reservation("Diana", "Single Room"));

        // Display queue (arrival order preserved)
        bookingQueue.displayQueue();

        System.out.println("\nAll requests stored. No allocation performed yet.");
    }
}