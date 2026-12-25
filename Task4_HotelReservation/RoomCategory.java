
/**
 * Defines the available room categories, prices, and descriptions.
 */
public enum RoomCategory {
    STANDARD(1500.00, "Comfortable room with basic facilities"),
    DELUXE(2500.00, "Spacious room with upgraded facilities"),
    SUITE(4500.00, "Premium room with extra space and comfort");

    private final double pricePerNight;
    private final String description;

    // Initializes the price and description of a category.
    RoomCategory(double pricePerNight, String description) {
        this.pricePerNight = pricePerNight;
        this.description = description;
    }

    public double getPricePerNight() {
        return pricePerNight;
    }

    public String getDescription() {
        return description;
    }
}
