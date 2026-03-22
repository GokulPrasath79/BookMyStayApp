/**
 * UseCase11ConcurrentBookingApp
 *
 * Demonstrates:
 * - Race conditions in multi-threaded bookings
 * - Thread-safe inventory updates
 * - Synchronized critical sections for allocation
 *
 * SINGLE FILE implementation.
 *
 * @author YourName
 * @version 1.0
 */

import java.util.*;

public class UC11currentbooking {

    // -------------------- RESERVATION --------------------
    static class Reservation {
        private String guestName;
        private String roomType;

        public Reservation(String guestName, String roomType) {
            this.guestName = guestName;
            this.roomType = roomType;
        }

        public String getGuestName() { return guestName; }
        public String getRoomType() { return roomType; }
    }

    // -------------------- THREAD-SAFE INVENTORY --------------------
    static class Inventory {
        private Map<String, Integer> availability = new HashMap<>();

        public Inventory() {
            availability.put("Single Room", 2);
            availability.put("Double Room", 2);
            availability.put("Suite Room", 1);
        }

        // Synchronized access ensures thread safety
        public synchronized boolean allocateRoom(String roomType) {
            int available = availability.getOrDefault(roomType, 0);
            if (available <= 0) return false;
            availability.put(roomType, available - 1);
            return true;
        }

        public synchronized void displayInventory() {
            System.out.println("\n=== Inventory Status ===");
            for (String type : availability.keySet()) {
                System.out.println(type + " : " + availability.get(type));
            }
        }
    }

    // -------------------- BOOKING SERVICE --------------------
    static class BookingService {
        private Inventory inventory;
        private Set<String> allocatedRooms = new HashSet<>();
        private int roomCounter = 1;

        public BookingService(Inventory inventory) {
            this.inventory = inventory;
        }

        public void processBooking(Reservation reservation) {
            synchronized (this) { // Critical section
                boolean success = inventory.allocateRoom(reservation.getRoomType());
                if (success) {
                    String roomId = generateRoomId(reservation.getRoomType());
                    allocatedRooms.add(roomId);
                    System.out.println("✅ Booking Confirmed: " + reservation.getGuestName() +
                            " | Room Type: " + reservation.getRoomType() +
                            " | Room ID: " + roomId);
                } else {
                    System.out.println("❌ Booking Failed (No availability): " + reservation.getGuestName() +
                            " | Room Type: " + reservation.getRoomType());
                }
            }
        }

        private String generateRoomId(String roomType) {
            return roomType.substring(0, 2).toUpperCase() + "-" + (roomCounter++);
        }
    }

    // -------------------- GUEST THREAD --------------------
    static class GuestThread extends Thread {
        private BookingService bookingService;
        private Reservation reservation;

        public GuestThread(BookingService bookingService, Reservation reservation) {
            this.bookingService = bookingService;
            this.reservation = reservation;
        }

        @Override
        public void run() {
            bookingService.processBooking(reservation);
        }
    }

    // -------------------- MAIN --------------------
    public static void main(String[] args) throws InterruptedException {

        Inventory inventory = new Inventory();
        BookingService bookingService = new BookingService(inventory);

        // Simulate multiple guests booking concurrently
        List<Thread> threads = new ArrayList<>();
        threads.add(new GuestThread(bookingService, new Reservation("Alice", "Single Room")));
        threads.add(new GuestThread(bookingService, new Reservation("Bob", "Single Room")));
        threads.add(new GuestThread(bookingService, new Reservation("Charlie", "Single Room"))); // Should fail
        threads.add(new GuestThread(bookingService, new Reservation("Diana", "Double Room")));
        threads.add(new GuestThread(bookingService, new Reservation("Eve", "Suite Room")));
        threads.add(new GuestThread(bookingService, new Reservation("Frank", "Suite Room"))); // Should fail

        // Start threads
        for (Thread t : threads) t.start();

        // Wait for all threads to complete
        for (Thread t : threads) t.join();

        // Display final inventory
        inventory.displayInventory();

        System.out.println("\nAll concurrent booking requests processed safely.");
    }
}