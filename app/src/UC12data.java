/**
 * UseCase12PersistenceApp
 *
 * Demonstrates:
 * - Persisting booking history and inventory to a file
 * - Restoring state after application restart
 * - Handling missing or corrupted files gracefully
 * - Preparing for durable, stateful applications
 *
 * SINGLE FILE implementation.
 *
 * @author YourName
 * @version 1.0
 */

import java.io.*;
import java.util.*;

// -------------------- MAIN CLASS --------------------
public class UC12data {

    // -------------------- RESERVATION --------------------
    static class Reservation implements Serializable {
        private static final long serialVersionUID = 1L;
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

    // -------------------- INVENTORY --------------------
    static class Inventory implements Serializable {
        private static final long serialVersionUID = 1L;
        private Map<String, Integer> availability = new HashMap<>();

        public Inventory() {
            availability.put("Single Room", 2);
            availability.put("Double Room", 1);
            availability.put("Suite Room", 1);
        }

        public void allocate(String roomType) {
            availability.put(roomType, availability.getOrDefault(roomType, 0) - 1);
        }

        public void increment(String roomType) {
            availability.put(roomType, availability.getOrDefault(roomType, 0) + 1);
        }

        public void display() {
            System.out.println("\n=== Inventory Status ===");
            for (String type : availability.keySet()) {
                System.out.println(type + " : " + availability.get(type));
            }
        }
    }

    // -------------------- PERSISTENCE SERVICE --------------------
    static class PersistenceService {

        private static final String FILE_NAME = "hotel_system_state.ser";

        // Save system state
        public static void saveState(Inventory inventory, List<Reservation> bookings) {
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
                oos.writeObject(inventory);
                oos.writeObject(bookings);
                System.out.println("\n✅ System state persisted successfully.");
            } catch (IOException e) {
                System.out.println("❌ Error saving state: " + e.getMessage());
            }
        }

        // Load system state
        @SuppressWarnings("unchecked")
        public static Map<String, Object> loadState() {
            Map<String, Object> state = new HashMap<>();
            File file = new File(FILE_NAME);
            if (!file.exists()) {
                System.out.println("⚠️ No previous state found. Starting fresh.");
                state.put("inventory", new Inventory());
                state.put("bookings", new ArrayList<Reservation>());
                return state;
            }

            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
                Inventory inventory = (Inventory) ois.readObject();
                List<Reservation> bookings = (List<Reservation>) ois.readObject();
                state.put("inventory", inventory);
                state.put("bookings", bookings);
                System.out.println("✅ System state restored from file.");
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("❌ Error loading state. Starting fresh. " + e.getMessage());
                state.put("inventory", new Inventory());
                state.put("bookings", new ArrayList<Reservation>());
            }
            return state;
        }
    }

    // -------------------- MAIN --------------------
    public static void main(String[] args) {

        // Load persisted state
        Map<String, Object> state = PersistenceService.loadState();
        Inventory inventory = (Inventory) state.get("inventory");
        List<Reservation> bookingHistory = (List<Reservation>) state.get("bookings");

        // Display restored state
        System.out.println("\n=== Restored Booking History ===");
        if (bookingHistory.isEmpty()) {
            System.out.println("No previous bookings.");
        } else {
            for (Reservation r : bookingHistory) r.display();
        }
        inventory.display();

        // Simulate new bookings
        Reservation r1 = new Reservation("RES-101", "Alice", "Single Room");
        Reservation r2 = new Reservation("RES-102", "Bob", "Double Room");

        bookingHistory.add(r1);
        bookingHistory.add(r2);

        inventory.allocate(r1.getRoomType());
        inventory.allocate(r2.getRoomType());

        System.out.println("\n=== New Bookings Added ===");
        r1.display();
        r2.display();
        inventory.display();

        // Persist updated state
        PersistenceService.saveState(inventory, bookingHistory);
    }
}