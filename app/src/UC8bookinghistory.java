/**
 * UseCase8BookingHistoryApp
 *
 * Demonstrates:
 * - Storing confirmed bookings (history)
 * - Maintaining order using List
 * - Generating reports without modifying data
 *
 * Concepts:
 * - Historical tracking
 * - Separation of storage and reporting
 * - Read-only reporting
 *
 * SINGLE FILE implementation.
 *
 * @author YourName
 * @version 1.0
 */

import java.util.*;

public class UC8bookinghistory {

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

        public void display() {
            System.out.println("Reservation ID: " + reservationId +
                    " | Guest: " + guestName +
                    " | Room: " + roomType);
        }
    }

    // -------------------- BOOKING HISTORY --------------------
    static class BookingHistory {

        // List preserves insertion order
        private List<Reservation> history = new ArrayList<>();

        // Add confirmed reservation
        public void addReservation(Reservation reservation) {
            history.add(reservation);
        }

        // Retrieve all bookings (read-only style usage)
        public List<Reservation> getAllReservations() {
            return history;
        }
    }

    // -------------------- REPORT SERVICE --------------------
    static class BookingReportService {

        private BookingHistory history;

        public BookingReportService(BookingHistory history) {
            this.history = history;
        }

        // Display all bookings
        public void displayAllBookings() {

            System.out.println("=== Booking History ===");

            List<Reservation> reservations = history.getAllReservations();

            if (reservations.isEmpty()) {
                System.out.println("No bookings found.");
                return;
            }

            for (Reservation r : reservations) {
                r.display();
            }
        }

        // Generate summary report
        public void generateSummaryReport() {

            System.out.println("\n=== Booking Summary Report ===");

            Map<String, Integer> roomTypeCount = new HashMap<>();

            for (Reservation r : history.getAllReservations()) {
                roomTypeCount.put(
                        r.getRoomType(),
                        roomTypeCount.getOrDefault(r.getRoomType(), 0) + 1
                );
            }

            for (String type : roomTypeCount.keySet()) {
                System.out.println(type + " Bookings: " + roomTypeCount.get(type));
            }
        }
    }

    // -------------------- MAIN --------------------
    public static void main(String[] args) {

        // Initialize booking history
        BookingHistory history = new BookingHistory();

        // Simulate confirmed bookings
        history.addReservation(new Reservation("RES-101", "Alice", "Single Room"));
        history.addReservation(new Reservation("RES-102", "Bob", "Double Room"));
        history.addReservation(new Reservation("RES-103", "Charlie", "Single Room"));
        history.addReservation(new Reservation("RES-104", "Diana", "Suite Room"));

        // Admin views reports
        BookingReportService reportService = new BookingReportService(history);

        reportService.displayAllBookings();
        reportService.generateSummaryReport();

        System.out.println("\nReports generated without modifying booking history.");
    }
}