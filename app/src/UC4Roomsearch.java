/**
 * UseCase4RoomSearchApp
 *
 * Demonstrates read-only room search with:
 * - Abstract class (Room)
 * - Inheritance (Single, Double, Suite)
 * - Centralized inventory (HashMap)
 * - Search service (no state modification)
 *
 * This is a SINGLE FILE version to avoid duplicate class issues.
 *
 * @author YourName
 * @version 1.0
 */

import java.util.HashMap;
import java.util.Map;

public class UC4Roomsearch {

    // -------------------- DOMAIN MODEL --------------------
    static abstract class Room {
        private int beds;
        private double price;

        public Room(int beds, double price) {
            this.beds = beds;
            this.price = price;
        }

        public int getBeds() {
            return beds;
        }

        public double getPrice() {
            return price;
        }

        public abstract String getRoomType();

        public void displayDetails() {
            System.out.println("Room Type: " + getRoomType());
            System.out.println("Beds: " + beds);
            System.out.println("Price: $" + price);
        }
    }

    static class SingleRoom extends Room {
        public SingleRoom() {
            super(1, 100.0);
        }

        public String getRoomType() {
            return "Single Room";
        }
    }

    static class DoubleRoom extends Room {
        public DoubleRoom() {
            super(2, 180.0);
        }

        public String getRoomType() {
            return "Double Room";
        }
    }

    static class SuiteRoom extends Room {
        public SuiteRoom() {
            super(3, 350.0);
        }

        public String getRoomType() {
            return "Suite Room";
        }
    }

    // -------------------- INVENTORY --------------------
    static class RoomInventory {
        private Map<String, Integer> availabilityMap;

        public RoomInventory() {
            availabilityMap = new HashMap<>();
            availabilityMap.put("Single Room", 5);
            availabilityMap.put("Double Room", 0); // unavailable
            availabilityMap.put("Suite Room", 2);
        }

        // Read-only method
        public int getAvailability(String roomType) {
            return availabilityMap.getOrDefault(roomType, 0);
        }
    }

    // -------------------- SEARCH SERVICE --------------------
    static class RoomSearchService {
        private RoomInventory inventory;
        private Map<String, Room> roomCatalog;

        public RoomSearchService(RoomInventory inventory) {
            this.inventory = inventory;

            roomCatalog = new HashMap<>();
            roomCatalog.put("Single Room", new SingleRoom());
            roomCatalog.put("Double Room", new DoubleRoom());
            roomCatalog.put("Suite Room", new SuiteRoom());
        }

        public void searchAvailableRooms() {
            System.out.println("=== Available Rooms ===\n");

            for (String type : roomCatalog.keySet()) {
                int available = inventory.getAvailability(type);

                // Defensive check
                if (available > 0) {
                    Room room = roomCatalog.get(type);

                    room.displayDetails();
                    System.out.println("Available: " + available);
                    System.out.println();
                }
            }
        }
    }

    // -------------------- MAIN --------------------
    public static void main(String[] args) {

        RoomInventory inventory = new RoomInventory();
        RoomSearchService searchService = new RoomSearchService(inventory);

        // Guest performs search (read-only)
        searchService.searchAvailableRooms();

        System.out.println("Search completed. Inventory unchanged.");
    }
}