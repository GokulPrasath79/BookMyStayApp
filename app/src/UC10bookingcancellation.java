/**
 * UseCase10BookingCancellationApp
 *
 * Demonstrates safe cancellation of confirmed bookings:
 * - Undo booking allocation
 * - Restore inventory
 * - Maintain booking history
 * - Track released room IDs with LIFO stack
 * - Validate cancellations
 *
 * SINGLE FILE implementation.
 *
 * @author YourName
 * @version 1.0
 */

import java.util.*;

public class UC10bookingcancellation {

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

        public void increment(String roomType) {
            availability.put(roomType, availability.getOrDefault(roomType, 0) + 1);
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

        // Track allocated room IDs: room type -> Set of room IDs
        private Map<String, Set<String>> roomAllocations = new HashMap<>();
        private Set<String> allocatedRoomIds = new HashSet<>();
        private int roomCounter = 1;

        // Track rollback using stack
        private Stack<String> releasedRoomIds = new Stack<>();

        // Booking history
        private List<Reservation> bookingHistory = new ArrayList<>();

        public BookingService(InventoryService inventory) {
            this.inventory = inventory;
        }

        // Confirm booking
        public Reservation confirmBooking(String guestName, String roomType) {

            int available = inventory.availability.getOrDefault(roomType, 0);
            if (available <= 0) {
                System.out.println("❌ Booking Failed: No rooms available for " + roomType);
                return null;
            }

            String roomId = generateRoomId(roomType);

            allocatedRoomIds.add(roomId);
            roomAllocations.computeIfAbsent(roomType, k -> new HashSet<>()).add(roomId);

            inventory.availability.put(roomType, available - 1);

            Reservation reservation = new Reservation("RES-" + roomCounter, guestName, roomType);
            bookingHistory.add(reservation);

            System.out.println("✅ Booking Confirmed for " + guestName + " | Room ID: " + roomId);
            return reservation;
        }

        // Cancel booking
        public void cancelBooking(Reservation reservation) {

            if (reservation == null || !bookingHistory.contains(reservation)) {
                System.out.println("❌ Cancellation Failed: Reservation does not exist or already cancelled.");
                return;
            }

            String roomType = reservation.getRoomType();

            // Retrieve and remove a room ID from allocated set (LIFO-like)
            Set<String> allocatedRooms = roomAllocations.get(roomType);
            if (allocatedRooms == null || allocatedRooms.isEmpty()) {
                System.out.println("❌ Cancellation Failed: No allocated rooms found for " + roomType);
                return;
            }

            // Remove a room ID (simulate LIFO stack behavior)
            String roomId = allocatedRooms.iterator().next();
            allocatedRooms.remove(roomId);
            allocatedRoomIds.remove(roomId);
            releasedRoomIds.push(roomId);

            // Restore inventory
            inventory.increment(roomType);

            // Remove from booking history
            bookingHistory.remove(reservation);

            System.out.println("✅ Booking Cancelled for " + reservation.getGuestName() +
                    " | Released Room ID: " + roomId);
        }

        private String generateRoomId(String roomType) {
            return roomType.substring(0, 2).toUpperCase() + "-" + (roomCounter++);
        }

        public void displayBookingHistory() {
            System.out.println("\n=== Booking History ===");
            if (bookingHistory.isEmpty()) {
                System.out.println("No active bookings.");
                return;
            }
            for (Reservation r : bookingHistory) {
                r.display();
            }
        }

        public void displayReleasedRooms() {
            System.out.println("\n=== Released Room IDs (LIFO) ===");
            if (releasedRoomIds.isEmpty()) {
                System.out.println("No rooms released yet.");
                return;
            }
            for (String id : releasedRoomIds) {
                System.out.println(id);
            }
        }
    }

    // -------------------- MAIN --------------------
    public static void main(String[] args) {

        InventoryService inventory = new InventoryService();
        BookingService bookingService = new BookingService(inventory);

        // Confirm some bookings
        Reservation r1 = bookingService.confirmBooking("Alice", "Single Room");
        Reservation r2 = bookingService.confirmBooking("Bob", "Single Room");
        Reservation r3 = bookingService.confirmBooking("Charlie", "Suite Room");

        // Display active bookings
        bookingService.displayBookingHistory();
        inventory.displayInventory();

        // Cancel bookings
        bookingService.cancelBooking(r2); // valid cancellation
        bookingService.cancelBooking(r3); // valid cancellation
        bookingService.cancelBooking(r3); // duplicate cancellation attempt

        // Display updated state
        bookingService.displayBookingHistory();
        bookingService.displayReleasedRooms();
        inventory.displayInventory();
    }
}