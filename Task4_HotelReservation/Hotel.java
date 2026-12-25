
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Manages hotel rooms, guests, bookings, and availability.
 */
public class Hotel {
    private final ArrayList<Room> rooms = new ArrayList<>();
    private final HashMap<Integer, Booking> bookings = new HashMap<>();
    private final HashMap<String, Guest> guestsById = new HashMap<>();
    private final HashMap<String, Guest> guestsByPhone = new HashMap<>();

    private int nextBookingId = 1001;
    private int nextGuestNumber = 1;

    // Creates six Standard, six Deluxe, and three Suite rooms.
    public Hotel() {
        for (int i = 101; i <= 106; i++) {
            rooms.add(new Room(i, RoomCategory.STANDARD));
        }

        for (int i = 201; i <= 206; i++) {
            rooms.add(new Room(i, RoomCategory.DELUXE));
        }

        for (int i = 301; i <= 303; i++) {
            rooms.add(new Room(i, RoomCategory.SUITE));
        }
    }

    public ArrayList<Room> getRooms() {
        return new ArrayList<>(rooms);
    }

    public Room findRoom(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                return room;
            }
        }
        return null;
    }

    public Booking findBooking(int bookingId) {
        return bookings.get(bookingId);
    }

    public Guest findGuestById(String guestId) {
        return guestsById.get(guestId);
    }

    public Guest findGuestByPhone(String phone) {
        return guestsByPhone.get(phone);
    }

    // Returns a copy so callers cannot modify the internal guest registry.
    public ArrayList<Guest> getAllGuestsSorted() {
        ArrayList<Guest> result =
                new ArrayList<>(guestsById.values());

        result.sort((a, b) ->
                a.getGuestId().compareTo(b.getGuestId()));

        return result;
    }

    public ArrayList<Booking> getAllBookingsSorted() {
        ArrayList<Booking> result =
                new ArrayList<>(bookings.values());

        result.sort((a, b) ->
                Integer.compare(a.getBookingId(), b.getBookingId()));

        return result;
    }

    // Creates a guest with the next available ID.
    public Guest createGuest(String name, String phone, String email,
                             String address, int numberOfGuests) {
        if (findGuestByPhone(phone) != null) {
            throw new IllegalArgumentException(
                    "A guest with this phone already exists.");
        }

        Guest guest;

        do {
            guest = new Guest(
                    String.format("G%03d", nextGuestNumber++),
                    name, phone, email, address, numberOfGuests);
        } while (guestsById.containsKey(guest.getGuestId()));

        registerGuest(guest);
        return guest;
    }

    // Loads a saved guest while preserving its original ID.
    public void addLoadedGuest(Guest guest) {
        if (guestsById.containsKey(guest.getGuestId())) {
            throw new IllegalArgumentException(
                    "Duplicate guest ID: " + guest.getGuestId());
        }

        if (guestsByPhone.containsKey(guest.getPhone())) {
            throw new IllegalArgumentException(
                    "Duplicate guest phone number.");
        }

        registerGuest(guest);
    }

    // Registers a guest and updates the ID counter.
    private void registerGuest(Guest guest) {
        guestsById.put(guest.getGuestId(), guest);
        guestsByPhone.put(guest.getPhone(), guest);

        try {
            int numericId = Integer.parseInt(
                    guest.getGuestId().substring(1));

            nextGuestNumber = Math.max(
                    nextGuestNumber, numericId + 1);
        } catch (NumberFormatException ignored) {
            // Guest IDs are validated before reaching this method.
        }
    }

    // Creates a guest record when migrating an older booking file.
    public Guest getOrCreateMigratedGuest(
            String name, String phone, String email) {

        Guest existing = findGuestByPhone(phone);

        if (existing != null) {
            return existing;
        }

        return createGuest(
                name, phone, email, "Not provided", 1);
    }

    // Validates check-in and check-out dates.
    public boolean areDatesValid(
            LocalDate checkIn, LocalDate checkOut) {

        return checkIn != null
                && checkOut != null
                && !checkIn.isBefore(LocalDate.now())
                && checkOut.isAfter(checkIn);
    }

    // Checks whether the room has an overlapping confirmed booking.
    public boolean isAvailable(
            Room room, LocalDate checkIn, LocalDate checkOut) {

        for (Booking booking : bookings.values()) {
            if (booking.getRoom().getRoomNumber()
                    == room.getRoomNumber()
                    && booking.getStatus() == Booking.Status.CONFIRMED) {

                boolean overlaps =
                        checkIn.isBefore(booking.getCheckOut())
                        && checkOut.isAfter(booking.getCheckIn());

                if (overlaps) {
                    return false;
                }
            }
        }

        return true;
    }

    // Searches rooms by category and date range.
    // A null category means all categories.
    public ArrayList<Room> searchAvailableRooms(
            RoomCategory category,
            LocalDate checkIn, LocalDate checkOut) {

        ArrayList<Room> result = new ArrayList<>();

        if (!areDatesValid(checkIn, checkOut)) {
            return result;
        }

        for (Room room : rooms) {
            boolean categoryMatches =
                    category == null || room.getCategory() == category;

            if (categoryMatches
                    && isAvailable(room, checkIn, checkOut)) {
                result.add(room);
            }
        }

        return result;
    }

    // Creates a booking and simulates its payment.
    public Booking bookRoom(
            String guestId, int roomNumber,
            LocalDate checkIn, LocalDate checkOut,
            Payment.Method method) {

        Guest guest = findGuestById(guestId);
        Room room = findRoom(roomNumber);

        if (guest == null) {
            throw new IllegalArgumentException(
                    "Guest record not found.");
        }

        if (room == null) {
            throw new IllegalArgumentException(
                    "Room number does not exist.");
        }

        if (method == null) {
            throw new IllegalArgumentException(
                    "Choose a valid payment method.");
        }

        if (!areDatesValid(checkIn, checkOut)) {
            throw new IllegalArgumentException(
                    "Invalid check-in or check-out dates.");
        }

        if (!isAvailable(room, checkIn, checkOut)) {
            throw new IllegalArgumentException(
                    "Room is unavailable for those dates.");
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double total = nights * room.getPricePerNight();

        Payment payment = new Payment(method, total);

        Booking booking = new Booking(
                nextBookingId++, guest.getGuestId(), room,
                checkIn, checkOut, payment);

        bookings.put(booking.getBookingId(), booking);
        return booking;
    }

    // Cancels a confirmed booking and calculates the refund.
    public double cancelBooking(int bookingId) {
        Booking booking = findBooking(bookingId);

        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking ID not found.");
        }

        if (booking.getStatus() == Booking.Status.CANCELLED) {
            throw new IllegalArgumentException(
                    "This booking is already cancelled.");
        }

        double refund = booking.calculateRefund(LocalDate.now());
        booking.cancel();

        return refund;
    }

    // Loads a saved booking while preserving its ID.
    public void addLoadedBooking(Booking booking) {
        if (bookings.containsKey(booking.getBookingId())) {
            throw new IllegalArgumentException(
                    "Duplicate booking ID.");
        }

        if (findGuestById(booking.getGuestId()) == null) {
            throw new IllegalArgumentException(
                    "Booking references an unknown guest.");
        }

        bookings.put(booking.getBookingId(), booking);

        nextBookingId = Math.max(
                nextBookingId, booking.getBookingId() + 1);
    }
}
