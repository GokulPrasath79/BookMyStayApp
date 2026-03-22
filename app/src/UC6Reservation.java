/**
 * UseCase6BookingAllocationApp
 *
 * Demonstrates safe room allocation with:
 * - FIFO booking queue
 * - Inventory management
 * - Unique room ID generation
 * - Prevention of double booking using Set
 *
 * All logic is implemented in a SINGLE FILE.
 *
 * @author YourName
 * @version 1.0
 */

import java.util.*;

public class UC6Reservation {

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
    }

    // -------------------- BOOKING QUEUE --------------------
    static class BookingQueue {
        private Queue<Reservation> queue = new LinkedList<>();

        public void addRequest(Reservation r) {
            queue.offer(r);
        }

        public Reservation getNextRequest() {
            return queue.poll(); // FIFO
        }

        public boolean isEmpty() {
            return queue.isEmpty();
        }
    }

    // -------------------- INVENTORY --------------------
    static class InventoryService {
        private Map<String, Integer> availability = new HashMap<>();

        public InventoryService() {
            availability.put("Single Room", 2);
            availability.put("Double Room", 1);
            availability.put("Suite Room", 1);
        }

        public int getAvailability(String type) {
            return availability.getOrDefault(type, 0);
        }

        public void decrement(String type) {
            availability.put(type, getAvailability(type) - 1);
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

        // Track allocated room IDs globally
        private Set<String> allocatedRoomIds = new HashSet<>();

        // Map room type → assigned room IDs
        private Map<String, Set<String>> roomAllocations = new HashMap<>();

        // Counter for unique ID generation
        private int roomCounter = 1;

        public BookingService(InventoryService inventory) {
            this.inventory = inventory;
        }

        public void processBookings(BookingQueue queue) {

            System.out.println("=== Processing Booking Requests ===\n");

            while (!queue.isEmpty()) {

                Reservation request = queue.getNextRequest();
                String type = request.getRoomType();

                System.out.println("Processing request for " + request.getGuestName());

                // Check availability
                if (inventory.getAvailability(type) > 0) {

                    // Generate unique room ID
                    String roomId = generateRoomId(type);

                    // Ensure uniqueness (extra safety)
                    if (!allocatedRoomIds.contains(roomId)) {

                        // Record globally
                        allocatedRoomIds.add(roomId);

                        // Map room type → room IDs
                        roomAllocations
                                .computeIfAbsent(type, k -> new HashSet<>())
                                .add(roomId);

                        // Update inventory (atomic step)
                        inventory.decrement(type);

                        // Confirm booking
                        System.out.println("✅ Booking Confirmed!");
                        System.out.println("Guest: " + request.getGuestName());
                        System.out.println("Room Type: " + type);
                        System.out.println("Assigned Room ID: " + roomId + "\n");

                    } else {
                        System.out.println("❌ Error: Duplicate Room ID detected!\n");
                    }

                } else {
                    System.out.println("❌ Booking Failed - No rooms available for " + type + "\n");
                }
            }
        }

        // Unique Room ID Generator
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

        // Initialize components
        InventoryService inventory = new InventoryService();
        BookingQueue queue = new BookingQueue();
        BookingService bookingService = new BookingService(inventory);

        // Add booking requests (FIFO)
        queue.addRequest(new Reservation("Alice", "Single Room"));
        queue.addRequest(new Reservation("Bob", "Single Room"));
        queue.addRequest(new Reservation("Charlie", "Single Room")); // should fail
        queue.addRequest(new Reservation("Diana", "Suite Room"));

        // Process bookings
        bookingService.processBookings(queue);

        // Display results
        bookingService.displayAllocations();
        inventory.displayInventory();

        System.out.println("\nAll bookings processed safely.");
    }
}