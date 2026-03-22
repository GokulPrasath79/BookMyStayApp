/**
 * UseCase9BookingValidationApp
 *
 * Demonstrates structured validation and error handling in a booking system:
 * - Validates room type input
 * - Checks inventory constraints
 * - Uses custom exceptions
 * - Fail-fast and informative error messages
 *
 * SINGLE FILE implementation.
 *
 * @author YourName
 * @version 1.0
 */

import java.util.*;

public class UC9errorhandling {

    // -------------------- CUSTOM EXCEPTION --------------------
    static class InvalidBookingException extends Exception {
        public InvalidBookingException(String message) {
            super(message);
        }
    }

    // -------------------- RESERVATION --------------------
    static class Reservation {
        private String reservationId;
        private String guestName;
        private String roomType;

        public Reservation(String reservationId, String guestName, String roomType) {
            this.reservationId = reservationId;
            this.guestName = guestName;
            this.roomType = roomType;
        }

        public String getReservationId() { return reservationId; }
        public String getGuestName() { return guestName; }
        public String getRoomType() { return roomType; }

        public void display() {
            System.out.println("Reservation ID: " + reservationId +
                    " | Guest: " + guestName +
                    " | Room: " + roomType);
        }
    }

    // -------------------- INVENTORY SERVICE --------------------
    static class InventoryService {
        private Map<String, Integer> availability = new HashMap<>();

        public InventoryService() {
            availability.put("Single Room", 2);
            availability.put("Double Room", 1);
            availability.put("Suite Room", 1);
        }

        // Get availability safely
        public int getAvailability(String type) throws InvalidBookingException {
            if (!availability.containsKey(type)) {
                throw new InvalidBookingException("Invalid room type: " + type);
            }
            return availability.get(type);
        }

        // Decrement inventory safely
        public void decrement(String type) throws InvalidBookingException {
            int count = getAvailability(type);
            if (count <= 0) {
                throw new InvalidBookingException("No rooms available for type: " + type);
            }
            availability.put(type, count - 1);
        }

        public void displayInventory() {
            System.out.println("\n=== Current Inventory ===");
            for (String type : availability.keySet()) {
                System.out.println(type + " : " + availability.get(type));
            }
        }
    }

    // -------------------- BOOKING SERVICE --------------------
    static class BookingService {

        private InventoryService inventory;
        private Set<String> allocatedRoomIds = new HashSet<>();
        private Map<String, Set<String>> roomAllocations = new HashMap<>();
        private int roomCounter = 1;

        public BookingService(InventoryService inventory) {
            this.inventory = inventory;
        }

        public void processBooking(Reservation reservation) {

            try {
                // Validate room type
                int available = inventory.getAvailability(reservation.getRoomType());

                if (available <= 0) {
                    throw new InvalidBookingException(
                            "Booking failed: No rooms available for " + reservation.getRoomType());
                }

                // Generate unique room ID
                String roomId = generateRoomId(reservation.getRoomType());

                if (allocatedRoomIds.contains(roomId)) {
                    throw new InvalidBookingException("Duplicate room ID detected: " + roomId);
                }

                // Allocation atomic step
                allocatedRoomIds.add(roomId);
                roomAllocations.computeIfAbsent(reservation.getRoomType(), k -> new HashSet<>()).add(roomId);
                inventory.decrement(reservation.getRoomType());

                // Confirmation
                System.out.println("✅ Booking Confirmed!");
                System.out.println("Guest: " + reservation.getGuestName());
                System.out.println("Room Type: " + reservation.getRoomType());
                System.out.println("Assigned Room ID: " + roomId + "\n");

            } catch (InvalidBookingException e) {
                System.out.println("❌ Booking Failed: " + e.getMessage() + "\n");
            }
        }

        private String generateRoomId(String type) {
            return type.substring(0, 2).toUpperCase() + "-" + (roomCounter++);
        }

        public void displayAllocations() {
            System.out.println("\n=== Room Allocations ===");
            for (String type : roomAllocations.keySet()) {
                System.out.println(type + " -> " + roomAllocations.get(type));
            }
        }
    }

    // -------------------- MAIN --------------------
    public static void main(String[] args) {

        InventoryService inventory = new InventoryService();
        BookingService bookingService = new BookingService(inventory);

        // Simulate bookings (valid and invalid)
        Reservation r1 = new Reservation("RES-101", "Alice", "Single Room");
        Reservation r2 = new Reservation("RES-102", "Bob", "Single Room");
        Reservation r3 = new Reservation("RES-103", "Charlie", "Single Room"); // should fail (overbooking)
        Reservation r4 = new Reservation("RES-104", "Diana", "Penthouse"); // invalid room type

        // Process bookings
        bookingService.processBooking(r1);
        bookingService.processBooking(r2);
        bookingService.processBooking(r3);
        bookingService.processBooking(r4);

        // Display allocations and inventory
        bookingService.displayAllocations();
        inventory.displayInventory();

        System.out.println("\nSystem remains stable after invalid input attempts.");
    }
}