
/**
 * Represents a hotel room and its category.
 */
public class Room {
    private final int roomNumber;
    private final RoomCategory category;
    private final double pricePerNight;

    // Creates a room using its room number and category.
    public Room(int roomNumber, RoomCategory category) {
        this.roomNumber = roomNumber;
        this.category = category;
        this.pricePerNight = category.getPricePerNight();
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomCategory getCategory() {
        return category;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    // Displays the main details of the room.
    @Override
    public String toString() {
        return "Room " + roomNumber
                + " | " + category
                + " | " + category.getDescription()
                + " | Rs. " + String.format("%.2f", pricePerNight)
                + " per night";
    }
}
