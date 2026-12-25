
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Main menu and user interaction for the Hotel Reservation System.
 */
public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Hotel hotel = new Hotel();

    // Loads saved data before displaying the main menu.
    public static void main(String[] args) {
        GuestPersistence.loadGuests(hotel);
        Persistence.loadBookings(hotel);

        System.out.println("==================================================");
        System.out.println("             HOTEL RESERVATION SYSTEM");
        System.out.println("==================================================");

        boolean running = true;

        while (running) {
            showMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    searchRooms();
                    break;
                case 2:
                    bookRoom();
                    break;
                case 3:
                    cancelBooking();
                    break;
                case 4:
                    viewBookingDetails();
                    break;
                case 5:
                    viewAllBookings();
                    break;
                case 6:
                    viewAllGuests();
                    break;
                case 7:
                    searchGuest();
                    break;
                case 8:
                    viewGuestProfile();
                    break;
                case 9:
                    GuestPersistence.saveGuests(hotel);
                    Persistence.saveBookings(hotel);
                    System.out.println("All records saved. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println(
                            "Invalid choice. Please select 1 to 9.");
            }
        }

        scanner.close();
    }

    // Displays all available menu options.
    private static void showMenu() {
        System.out.println("\n---------------- MAIN MENU ----------------");
        System.out.println("1. Search available rooms");
        System.out.println("2. Book a room");
        System.out.println("3. Cancel a reservation");
        System.out.println("4. View booking details");
        System.out.println("5. View all bookings");
        System.out.println("6. View all guests");
        System.out.println("7. Search a guest by name or phone");
        System.out.println("8. View guest profile and booking history");
        System.out.println("9. Exit");
        System.out.println("-------------------------------------------");
    }

    // Reads an integer and handles invalid input.
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    // Reads a date in the required yyyy-MM-dd format.
    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                LocalDate date = LocalDate.parse(input);

                if (!date.toString().equals(input)) {
                    System.out.println(
                            "Use the exact format yyyy-MM-dd.");
                    continue;
                }

                return date;
            } catch (DateTimeParseException e) {
                System.out.println(
                        "Invalid date. Example: 2027-01-15");
            }
        }
    }

    // Reads and validates the stay dates.
    private static LocalDate[] readStayDates() {
        while (true) {
            LocalDate checkIn = readDate(
                    "Enter check-in date (yyyy-MM-dd): ");
            LocalDate checkOut = readDate(
                    "Enter check-out date (yyyy-MM-dd): ");

            if (hotel.areDatesValid(checkIn, checkOut)) {
                return new LocalDate[]{checkIn, checkOut};
            }

            System.out.println(
                    "Check-in cannot be in the past, and check-out "
                    + "must be after check-in. Please try again.");
        }
    }

    // Displays room categories and returns the selected category.
    private static RoomCategory chooseCategory() {
        while (true) {
            System.out.println("\nRoom categories:");
            System.out.println("0. All categories");
            System.out.println("1. Standard");
            System.out.println("2. Deluxe");
            System.out.println("3. Suite");

            int choice = readInt("Choose category: ");

            switch (choice) {
                case 0:
                    return null;
                case 1:
                    return RoomCategory.STANDARD;
                case 2:
                    return RoomCategory.DELUXE;
                case 3:
                    return RoomCategory.SUITE;
                default:
                    System.out.println("Choose 0, 1, 2, or 3.");
            }
        }
    }

    // Searches for available rooms and prints them in a table.
    private static void searchRooms() {
        System.out.println("\n--- SEARCH AVAILABLE ROOMS ---");

        RoomCategory category = chooseCategory();
        LocalDate[] dates = readStayDates();

        ArrayList<Room> rooms = hotel.searchAvailableRooms(
                category, dates[0], dates[1]);

        List<String[]> rows = new ArrayList<>();

        for (Room room : rooms) {
            rows.add(new String[]{
                    String.valueOf(room.getRoomNumber()),
                    room.getCategory().name(),
                    money(room.getPricePerNight()),
                    room.getCategory().getDescription()
            });
        }

        TablePrinter.printTable(
                new String[]{
                        "Room No", "Category",
                        "Price/Night", "Description"
                },
                new int[]{8, 12, 14, 38},
                rows);
    }

    // Books a room, reusing a guest record when the phone already exists.
    private static void bookRoom() {
        System.out.println("\n--- BOOK A ROOM ---");

        LocalDate[] dates = readStayDates();

        ArrayList<Room> availableRooms =
                hotel.searchAvailableRooms(null, dates[0], dates[1]);

        if (availableRooms.isEmpty()) {
            System.out.println(
                    "No rooms are available for those dates.");
            return;
        }

        printRoomTable(availableRooms);

        int roomNumber = readInt("Enter room number to book: ");
        Room room = hotel.findRoom(roomNumber);

        if (room == null
                || !hotel.isAvailable(room, dates[0], dates[1])) {
            System.out.println(
                    "Invalid room or room unavailable for those dates.");
            return;
        }

        // Phone is collected first to prevent duplicate guest records.
        String phone = readPhone();
        Guest guest = hotel.findGuestByPhone(phone);

        if (guest != null) {
            System.out.println("\nExisting guest found!");
            System.out.println("Guest ID: " + guest.getGuestId());
            System.out.println("Guest name: " + guest.getName());
            System.out.println("Using the existing guest record.");
        } else {
            guest = createNewGuest(phone);

            if (guest == null) {
                return;
            }

            GuestPersistence.saveGuests(hotel);
            System.out.println("New guest saved: " + guest.getGuestId());
        }

        long nights = ChronoUnit.DAYS.between(dates[0], dates[1]);
        double total = nights * room.getPricePerNight();

        System.out.println("\n--------------- BOOKING SUMMARY ---------------");
        System.out.println("Guest ID: " + guest.getGuestId());
        System.out.println("Guest name: " + guest.getName());
        System.out.println("Number of guests: "
                + guest.getNumberOfGuests());
        System.out.println("Room number: " + room.getRoomNumber());
        System.out.println("Category: " + room.getCategory());
        System.out.println("Check-in: " + dates[0]);
        System.out.println("Check-out: " + dates[1]);
        System.out.println("Number of nights: " + nights);
        System.out.printf(Locale.US,
                "Price per night: Rs. %.2f%n",
                room.getPricePerNight());
        System.out.printf(Locale.US,
                "Total amount: Rs. %.2f%n", total);
        System.out.println("-----------------------------------------------");

        Payment.Method method = choosePaymentMethod();

        try {
            Booking booking = hotel.bookRoom(
                    guest.getGuestId(), roomNumber,
                    dates[0], dates[1], method);

            Persistence.saveBookings(hotel);

            System.out.println("\nSimulating payment...");
            System.out.println("Payment successful!");
            System.out.println("Reservation confirmed.");
            System.out.println("Booking ID: " + booking.getBookingId());
            System.out.println("Guest ID: " + booking.getGuestId());
            System.out.println("Transaction ID: "
                    + booking.getPayment().getTransactionId());
            System.out.printf(Locale.US,
                    "Amount paid: Rs. %.2f%n",
                    booking.getTotalAmount());

        } catch (IllegalArgumentException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }

    // Collects a new guest's details after phone lookup fails.
    private static Guest createNewGuest(String phone) {
        System.out.println("\n--- NEW GUEST DETAILS ---");

        String name;

        while (true) {
            System.out.print("Enter guest name: ");
            name = scanner.nextLine().trim();

            if (Guest.isValidName(name)) {
                break;
            }

            System.out.println(
                    "Name cannot be empty or contain |.");
        }

        String email;

        while (true) {
            System.out.print("Enter email address: ");
            email = scanner.nextLine().trim();

            if (Guest.isValidEmail(email)) {
                break;
            }

            System.out.println("Enter a valid email address.");
        }

        String address;

        while (true) {
            System.out.print("Enter address: ");
            address = scanner.nextLine().trim();

            if (Guest.isValidText(address)) {
                break;
            }

            System.out.println(
                    "Address cannot be empty or contain |.");
        }

        int numberOfGuests;

        while (true) {
            numberOfGuests = readInt(
                    "Enter number of guests (1-20): ");

            if (numberOfGuests >= 1 && numberOfGuests <= 20) {
                break;
            }

            System.out.println(
                    "Number of guests must be between 1 and 20.");
        }

        try {
            return hotel.createGuest(
                    name, phone, email, address, numberOfGuests);
        } catch (IllegalArgumentException e) {
            System.out.println(
                    "Could not create guest: " + e.getMessage());
            return null;
        }
    }

    // Reads and validates a 10-digit phone number.
    private static String readPhone() {
        while (true) {
            System.out.print("Enter guest phone number (10 digits): ");
            String phone = scanner.nextLine().trim();

            if (phone.matches("[0-9]{10}")) {
                return phone;
            }

            System.out.println(
                    "Phone number must contain exactly 10 digits.");
        }
    }

    // Lets the user select a simulated payment method.
    private static Payment.Method choosePaymentMethod() {
        while (true) {
            System.out.println("\nPayment methods:");
            System.out.println("1. CARD (simulation only)");
            System.out.println("2. UPI (simulation only)");
            System.out.println("3. CASH");

            int choice = readInt("Choose payment method: ");

            switch (choice) {
                case 1:
                    return Payment.Method.CARD;
                case 2:
                    return Payment.Method.UPI;
                case 3:
                    return Payment.Method.CASH;
                default:
                    System.out.println("Choose 1, 2, or 3.");
            }
        }
    }

    // Prints room search results using the shared table helper.
    private static void printRoomTable(List<Room> rooms) {
        List<String[]> rows = new ArrayList<>();

        for (Room room : rooms) {
            rows.add(new String[]{
                    String.valueOf(room.getRoomNumber()),
                    room.getCategory().name(),
                    money(room.getPricePerNight()),
                    room.getCategory().getDescription()
            });
        }

        TablePrinter.printTable(
                new String[]{
                        "Room No", "Category",
                        "Price/Night", "Description"
                },
                new int[]{8, 12, 14, 38},
                rows);
    }

    // Cancels a reservation and displays its refund.
    private static void cancelBooking() {
        System.out.println("\n--- CANCEL RESERVATION ---");

        int id = readInt("Enter booking ID: ");
        Booking booking = hotel.findBooking(id);

        if (booking == null) {
            System.out.println("Booking ID not found.");
            return;
        }

        if (booking.getStatus() == Booking.Status.CANCELLED) {
            System.out.println("This booking is already cancelled.");
            return;
        }

        try {
            double refund = hotel.cancelBooking(id);
            Persistence.saveBookings(hotel);

            System.out.println("Reservation cancelled successfully.");
            System.out.printf(Locale.US,
                    "Refund amount: Rs. %.2f%n", refund);
            System.out.println(
                    "This is a simulated refund. No money was transferred.");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    // Shows a single booking in a formatted card layout.
    private static void viewBookingDetails() {
        System.out.println("\n--- VIEW BOOKING DETAILS ---");

        int id = readInt("Enter booking ID: ");
        Booking booking = hotel.findBooking(id);

        if (booking == null) {
            System.out.println("Booking ID not found.");
            return;
        }

        displayBookingCard(booking);
    }

    // Displays full booking and guest information in a card.
    private static void displayBookingCard(Booking booking) {
        Guest guest = hotel.findGuestById(booking.getGuestId());
        Room room = booking.getRoom();
        Payment payment = booking.getPayment();

        System.out.println("\n+================================================+");
        System.out.printf("| %-46s |%n", "                 BOOKING DETAILS");
        System.out.println("+================================================+");
        System.out.printf("| %-18s : %-26s |%n",
                "Booking ID", booking.getBookingId());
        System.out.printf("| %-18s : %-26s |%n",
                "Booking Status", booking.getStatus());
        System.out.println("+------------------------------------------------+");
        System.out.printf("| %-18s : %-26s |%n",
                "Guest ID", booking.getGuestId());

        if (guest != null) {
            System.out.printf("| %-18s : %-26s |%n",
                    "Guest Name", guest.getName());
            System.out.printf("| %-18s : %-26s |%n",
                    "Phone", guest.getPhone());
            System.out.printf("| %-18s : %-26s |%n",
                    "Email", guest.getEmail());
            System.out.printf("| %-18s : %-26s |%n",
                    "Address", clip(guest.getAddress(), 26));
            System.out.printf("| %-18s : %-26s |%n",
                    "Guests", guest.getNumberOfGuests());
        }

        System.out.println("+------------------------------------------------+");
        System.out.printf("| %-18s : %-26s |%n",
                "Room Number", room.getRoomNumber());
        System.out.printf("| %-18s : %-26s |%n",
                "Category", room.getCategory());
        System.out.printf("| %-18s : %-26s |%n",
                "Check-in", booking.getCheckIn());
        System.out.printf("| %-18s : %-26s |%n",
                "Check-out", booking.getCheckOut());
        System.out.printf("| %-18s : %-26s |%n",
                "Nights", booking.getNumberOfNights());
        System.out.printf("| %-18s : %-26s |%n",
                "Price/Night", money(room.getPricePerNight()));
        System.out.printf("| %-18s : %-26s |%n",
                "Total Amount", money(booking.getTotalAmount()));
        System.out.println("+------------------------------------------------+");
        System.out.printf("| %-18s : %-26s |%n",
                "Payment Method", payment.getMethod());
        System.out.printf("| %-18s : %-26s |%n",
                "Payment Status", payment.getStatus());
        System.out.printf("| %-18s : %-26s |%n",
                "Transaction ID", payment.getTransactionId());
        System.out.println("+================================================+");
    }

    // Displays all bookings in a fixed-width table.
    private static void viewAllBookings() {
        System.out.println("\n--- ALL BOOKINGS ---");

        List<String[]> rows = new ArrayList<>();

        for (Booking booking : hotel.getAllBookingsSorted()) {
            Guest guest = hotel.findGuestById(booking.getGuestId());
            String guestName = guest == null
                    ? "Unknown" : guest.getName();

            rows.add(new String[]{
                    String.valueOf(booking.getBookingId()),
                    guestName,
                    String.valueOf(booking.getRoom().getRoomNumber()),
                    booking.getRoom().getCategory().name(),
                    booking.getCheckIn().toString(),
                    booking.getCheckOut().toString(),
                    String.valueOf(booking.getNumberOfNights()),
                    money(booking.getTotalAmount()),
                    booking.getPayment().getMethod().name(),
                    booking.getStatus().name()
            });
        }

        TablePrinter.printTable(
                new String[]{
                        "Booking ID", "Guest", "Room", "Category",
                        "Check-in", "Check-out", "Nights",
                        "Total (Rs.)", "Payment", "Status"
                },
                new int[]{10, 16, 6, 10, 12, 12, 6, 12, 8, 12},
                rows);
    }

    // Displays all registered guests in a table.
    private static void viewAllGuests() {
        System.out.println("\n--- ALL GUESTS ---");

        List<String[]> rows = new ArrayList<>();

        for (Guest guest : hotel.getAllGuestsSorted()) {
            rows.add(new String[]{
                    guest.getGuestId(),
                    guest.getName(),
                    guest.getPhone(),
                    guest.getEmail(),
                    guest.getAddress()
            });
        }

        TablePrinter.printTable(
                new String[]{
                        "Guest ID", "Name", "Phone", "Email", "Address"
                },
                new int[]{10, 18, 12, 25, 30},
                rows);
    }

    // Searches guests by a partial name or exact phone number.
    private static void searchGuest() {
        System.out.println("\n--- SEARCH GUEST ---");
        System.out.print("Enter guest name or phone: ");
        String query = scanner.nextLine().trim();

        List<String[]> rows = new ArrayList<>();
        String lowerQuery = query.toLowerCase(Locale.ROOT);

        for (Guest guest : hotel.getAllGuestsSorted()) {
            if (guest.getName().toLowerCase(Locale.ROOT)
                    .contains(lowerQuery)
                    || guest.getPhone().equals(query)) {

                rows.add(new String[]{
                        guest.getGuestId(),
                        guest.getName(),
                        guest.getPhone(),
                        guest.getEmail(),
                        guest.getAddress()
                });
            }
        }

        TablePrinter.printTable(
                new String[]{
                        "Guest ID", "Name", "Phone", "Email", "Address"
                },
                new int[]{10, 18, 12, 25, 30},
                rows);
    }

    // Displays one guest's profile, booking history, and amount spent.
    private static void viewGuestProfile() {
        System.out.println("\n--- GUEST PROFILE AND BOOKING HISTORY ---");
        System.out.print("Enter guest ID or phone number: ");
        String query = scanner.nextLine().trim();

        Guest guest = query.startsWith("G")
                ? hotel.findGuestById(query)
                : hotel.findGuestByPhone(query);

        if (guest == null) {
            System.out.println("Guest record not found.");
            return;
        }

        System.out.println("\n--------------- GUEST PROFILE ---------------");
        System.out.println("Guest ID: " + guest.getGuestId());
        System.out.println("Name: " + guest.getName());
        System.out.println("Phone: " + guest.getPhone());
        System.out.println("Email: " + guest.getEmail());
        System.out.println("Address: " + guest.getAddress());
        System.out.println("Number of guests: "
                + guest.getNumberOfGuests());
        System.out.println("----------------------------------------------");

        List<String[]> rows = new ArrayList<>();
        double totalSpent = 0.0;

        for (Booking booking : hotel.getAllBookingsSorted()) {
            if (booking.getGuestId().equals(guest.getGuestId())) {
                rows.add(new String[]{
                        String.valueOf(booking.getBookingId()),
                        String.valueOf(booking.getRoom().getRoomNumber()),
                        booking.getCheckIn().toString(),
                        booking.getCheckOut().toString(),
                        money(booking.getTotalAmount()),
                        booking.getStatus().name()
                });

                // Cancelled reservations are not counted as spending.
                if (booking.getStatus() == Booking.Status.CONFIRMED) {
                    totalSpent += booking.getTotalAmount();
                }
            }
        }

        System.out.println("\n--- GUEST BOOKING HISTORY ---");

        TablePrinter.printTable(
                new String[]{
                        "Booking ID", "Room", "Check-in",
                        "Check-out", "Amount (Rs.)", "Status"
                },
                new int[]{10, 6, 12, 12, 14, 12},
                rows);

        System.out.printf(Locale.US,
                "Total amount spent on confirmed bookings: Rs. %.2f%n",
                totalSpent);
    }

    // Formats rupee amounts consistently to two decimal places.
    private static String money(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }

    // Clips long values when displaying a fixed-width booking card.
    private static String clip(String value, int maxLength) {
        if (value == null) {
            return "";
        }

        return value.length() > maxLength
                ? value.substring(0, maxLength) : value;
    }
}
