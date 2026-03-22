/**
 * UseCase3RoomInventoryApp
 *
 * This application demonstrates centralized inventory management
 * using HashMap to manage room availability in a Hotel Booking System.
 *
 * It replaces scattered availability variables with a single source of truth.
 *
 * @author YourName
 * @version 1.0
 */

import java.util.HashMap;
import java.util.Map;

// Inventory class responsible for managing room availability
class RoomInventory {

    private Map<String, Integer> availabilityMap;

    // Constructor - initialize inventory
    public RoomInventory() {
        availabilityMap = new HashMap<>();

        // Initial room availability
        availabilityMap.put("Single Room", 5);
        availabilityMap.put("Double Room", 3);
        availabilityMap.put("Suite Room", 2);
    }

    // Get availability of a specific room type
    public int getAvailability(String roomType) {
        return availabilityMap.getOrDefault(roomType, 0);
    }

    // Update availability (increase or decrease)
    public void updateAvailability(String roomType, int change) {
        int current = getAvailability(roomType);
        availabilityMap.put(roomType, current + change);
    }

    // Display full inventory
    public void displayInventory() {
        System.out.println("=== Current Room Inventory ===");

        for (Map.Entry<String, Integer> entry : availabilityMap.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }
}

public class UC3Roominventory {

    public static void main(String[] args) {

        // Initialize inventory
        RoomInventory inventory = new RoomInventory();

        // Display initial inventory
        inventory.displayInventory();

        // Simulate updates
        System.out.println("\nUpdating inventory...\n");

        inventory.updateAvailability("Single Room", -1); // booking
        inventory.updateAvailability("Suite Room", -1);  // booking
        inventory.updateAvailability("Double Room", +1); // cancellation

        // Display updated inventory
        inventory.displayInventory();

        System.out.println("\nApplication terminated successfully.");
    }
}