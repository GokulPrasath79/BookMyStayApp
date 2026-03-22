/**
 * UseCase7AddOnServicesApp
 *
 * Demonstrates adding optional services to reservations without modifying
 * core booking or inventory logic.
 *
 * Key Concepts:
 * - One-to-Many (Reservation → List of Services)
 * - Map + List combination
 * - Composition over inheritance
 * - Cost aggregation
 * - Separation of concerns
 *
 * SINGLE FILE implementation.
 *
 * @author YourName
 * @version 1.0
 */

import java.util.*;

public class UC7addon {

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

        public String getReservationId() {
            return reservationId;
        }

        public String getGuestName() {
            return guestName;
        }

        public String getRoomType() {
            return roomType;
        }
    }

    // -------------------- ADD-ON SERVICE --------------------
    static class AddOnService {
        private String serviceName;
        private double price;

        public AddOnService(String serviceName, double price) {
            this.serviceName = serviceName;
            this.price = price;
        }

        public String getServiceName() {
            return serviceName;
        }

        public double getPrice() {
            return price;
        }

        public void display() {
            System.out.println(serviceName + " ($" + price + ")");
        }
    }

    // -------------------- ADD-ON SERVICE MANAGER --------------------
    static class AddOnServiceManager {

        // Map: Reservation ID → List of Services
        private Map<String, List<AddOnService>> serviceMap = new HashMap<>();

        // Add service to reservation
        public void addService(String reservationId, AddOnService service) {

            serviceMap
                    .computeIfAbsent(reservationId, k -> new ArrayList<>())
                    .add(service);

            System.out.println("Added service '" + service.getServiceName() +
                    "' to Reservation " + reservationId);
        }

        // Display services for a reservation
        public void displayServices(String reservationId) {

            System.out.println("\n=== Services for Reservation " + reservationId + " ===");

            List<AddOnService> services = serviceMap.get(reservationId);

            if (services == null || services.isEmpty()) {
                System.out.println("No services selected.");
                return;
            }

            for (AddOnService s : services) {
                s.display();
            }
        }

        // Calculate total cost
        public double calculateTotalCost(String reservationId) {

            List<AddOnService> services = serviceMap.get(reservationId);

            if (services == null) return 0;

            double total = 0;
            for (AddOnService s : services) {
                total += s.getPrice();
            }

            return total;
        }
    }

    // -------------------- MAIN --------------------
    public static void main(String[] args) {

        // Existing reservation (from previous system)
        Reservation reservation = new Reservation("RES-101", "Alice", "Single Room");

        // Initialize Add-On Manager
        AddOnServiceManager serviceManager = new AddOnServiceManager();

        // Guest selects services
        serviceManager.addService(reservation.getReservationId(),
                new AddOnService("Breakfast", 20.0));

        serviceManager.addService(reservation.getReservationId(),
                new AddOnService("Airport Pickup", 50.0));

        serviceManager.addService(reservation.getReservationId(),
                new AddOnService("Extra Bed", 30.0));

        // Display selected services
        serviceManager.displayServices(reservation.getReservationId());

        // Calculate total add-on cost
        double totalCost = serviceManager.calculateTotalCost(reservation.getReservationId());

        System.out.println("\nTotal Add-On Cost: $" + totalCost);

        System.out.println("\nCore booking and inventory remain unchanged.");
    }
}