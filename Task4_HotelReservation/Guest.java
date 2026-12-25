
/**
 * Stores a guest's details and validates the information.
 */
public class Guest {
    private final String guestId;
    private final String name;
    private final String phone;
    private final String email;
    private final String address;
    private final int numberOfGuests;

    // Creates a guest with a generated or previously saved ID.
    public Guest(String guestId, String name, String phone,
                 String email, String address, int numberOfGuests) {
        if (guestId == null || !guestId.matches("G[0-9]{3,}")) {
            throw new IllegalArgumentException("Invalid guest ID.");
        }
        if (!isValidName(name)) {
            throw new IllegalArgumentException(
                    "Name cannot be empty or contain |.");
        }
        if (phone == null || !phone.matches("[0-9]{10}")) {
            throw new IllegalArgumentException(
                    "Phone must contain exactly 10 digits.");
        }
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email address.");
        }
        if (!isValidText(address)) {
            throw new IllegalArgumentException(
                    "Address cannot be empty or contain |.");
        }
        if (numberOfGuests < 1 || numberOfGuests > 20) {
            throw new IllegalArgumentException(
                    "Number of guests must be between 1 and 20.");
        }

        this.guestId = guestId;
        this.name = name.trim();
        this.phone = phone.trim();
        this.email = email.trim();
        this.address = address.trim();
        this.numberOfGuests = numberOfGuests;
    }

    // Validates the guest's name.
    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty()
                && !name.contains("|");
    }

    // Validates general text fields such as addresses.
    public static boolean isValidText(String value) {
        return value != null && !value.trim().isEmpty()
                && !value.contains("|");
    }

    // Performs basic email format validation.
    public static boolean isValidEmail(String email) {
        return email != null && email.trim().matches(
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                && !email.contains("|");
    }

    public String getGuestId() {
        return guestId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    // Retains compatibility with code using the older getter name.
    public String getPhoneNumber() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public int getNumberOfGuests() {
        return numberOfGuests;
    }
}
