/**
 * UseCase2RoomModelingApp
 *
 * This application demonstrates object modeling using abstraction,
 * inheritance, encapsulation, and polymorphism in a Hotel Booking System.
 *
 * It creates different room types and displays their details along with
 * availability using simple variables.
 *
 * @author YourName
 * @version 1.0
 */

// Abstract class representing a general Room
abstract class Room {

    private int numberOfBeds;
    private double size;
    private double price;

    // Constructor
    public Room(int numberOfBeds, double size, double price) {
        this.numberOfBeds = numberOfBeds;
        this.size = size;
        this.price = price;
    }

    // Getters (Encapsulation)
    public int getNumberOfBeds() {
        return numberOfBeds;
    }

    public double getSize() {
        return size;
    }

    public double getPrice() {
        return price;
    }

    // Abstract method (to be implemented by subclasses)
    public abstract String getRoomType();

    // Common method
    public void displayRoomDetails() {
        System.out.println("Room Type: " + getRoomType());
        System.out.println("Beds: " + numberOfBeds);
        System.out.println("Size: " + size + " sq.ft");
        System.out.println("Price: $" + price);
    }
}

// Single Room class
class SingleRoom extends Room {

    public SingleRoom() {
        super(1, 150.0, 100.0);
    }

    @Override
    public String getRoomType() {
        return "Single Room";
    }
}

// Double Room class
class DoubleRoom extends Room {

    public DoubleRoom() {
        super(2, 250.0, 180.0);
    }

    @Override
    public String getRoomType() {
        return "Double Room";
    }
}

// Suite Room class
class SuiteRoom extends Room {

    public SuiteRoom() {
        super(3, 500.0, 350.0);
    }

    @Override
    public String getRoomType() {
        return "Suite Room";
    }
}

public class UC2RoomTypes {

    public static void main(String[] args) {

        // Create Room objects (Polymorphism)
        Room singleRoom = new SingleRoom();
        Room doubleRoom = new DoubleRoom();
        Room suiteRoom = new SuiteRoom();

        // Static availability variables
        int singleRoomAvailable = 5;
        int doubleRoomAvailable = 3;
        int suiteRoomAvailable = 2;

        // Display details
        System.out.println("=== Hotel Room Details & Availability ===\n");

        singleRoom.displayRoomDetails();
        System.out.println("Available: " + singleRoomAvailable + "\n");

        doubleRoom.displayRoomDetails();
        System.out.println("Available: " + doubleRoomAvailable + "\n");

        suiteRoom.displayRoomDetails();
        System.out.println("Available: " + suiteRoomAvailable + "\n");

        System.out.println("Application terminated successfully.");
    }
}