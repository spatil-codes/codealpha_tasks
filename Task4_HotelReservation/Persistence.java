
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;

/**
 * Saves and loads bookings using bookings.txt.
 */
public class Persistence {
    private static final Path FILE_PATH = Paths.get("bookings.txt");

    // Saves all booking records, including cancelled bookings.
    public static void saveBookings(Hotel hotel) {
        try (BufferedWriter writer = Files.newBufferedWriter(
                FILE_PATH, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE)) {

            for (Booking booking : hotel.getAllBookingsSorted()) {
                Payment payment = booking.getPayment();

                String line = String.join("|",
                        String.valueOf(booking.getBookingId()),
                        booking.getGuestId(),
                        String.valueOf(booking.getRoom().getRoomNumber()),
                        booking.getRoom().getCategory().name(),
                        booking.getCheckIn().toString(),
                        booking.getCheckOut().toString(),
                        String.valueOf(booking.getTotalAmount()),
                        payment.getMethod().name(),
                        payment.getTransactionId(),
                        payment.getStatus().name(),
                        booking.getStatus().name());

                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println(
                    "Warning: Could not save bookings: "
                    + e.getMessage());
        }
    }

    // Loads new-format records and migrates valid older records.
    public static void loadBookings(Hotel hotel) {
        if (!Files.exists(FILE_PATH)) {
            return;
        }

        int loaded = 0;
        int skipped = 0;
        boolean migratedOldRecords = false;

        try (BufferedReader reader = Files.newBufferedReader(
                FILE_PATH, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {
                try {
                    String[] fields = line.split("\\|", -1);
                    Booking booking;

                    if (fields.length == 11) {
                        booking = parseNewRecord(fields, hotel);
                    } else if (fields.length == 13) {
                        booking = parseLegacyRecord(fields, hotel);
                        migratedOldRecords = true;
                    } else {
                        throw new IllegalArgumentException(
                                "Invalid booking record length.");
                    }

                    hotel.addLoadedBooking(booking);
                    loaded++;
                } catch (RuntimeException e) {
                    skipped++;
                }
            }
        } catch (IOException e) {
            System.out.println(
                    "Warning: Could not load bookings: "
                    + e.getMessage());
        }

        if (skipped > 0) {
            System.out.println("Warning: Skipped " + skipped
                    + " invalid booking record(s).");
        }

        if (loaded > 0) {
            System.out.println("Loaded " + loaded
                    + " booking record(s).");
        }

        // Rewrite old records in the new format after loading.
        if (migratedOldRecords) {
            GuestPersistence.saveGuests(hotel);
            saveBookings(hotel);
            System.out.println("Older booking records were migrated.");
        }
    }

    // Reads a booking record that contains a guest ID.
    private static Booking parseNewRecord(
            String[] f, Hotel hotel) {

        int id = Integer.parseInt(f[0]);
        String guestId = f[1];
        int roomNumber = Integer.parseInt(f[2]);
        RoomCategory category = RoomCategory.valueOf(f[3]);
        LocalDate checkIn = LocalDate.parse(f[4]);
        LocalDate checkOut = LocalDate.parse(f[5]);
        double savedTotal = Double.parseDouble(f[6]);
        Payment.Method method = Payment.Method.valueOf(f[7]);
        String transactionId = f[8];
        Payment.Status paymentStatus = Payment.Status.valueOf(f[9]);
        Booking.Status bookingStatus = Booking.Status.valueOf(f[10]);

        Room room = validateCommon(
                id, roomNumber, category, checkIn,
                checkOut, savedTotal, transactionId, hotel);

        validatePaymentStatus(paymentStatus, bookingStatus);

        double expectedTotal =
                (double) java.time.temporal.ChronoUnit.DAYS.between(
                        checkIn, checkOut) * room.getPricePerNight();

        if (Math.abs(savedTotal - expectedTotal) > 0.01) {
            throw new IllegalArgumentException("Incorrect total.");
        }

        return new Booking(
                id, guestId, room, checkIn, checkOut,
                new Payment(method, savedTotal,
                        transactionId, paymentStatus),
                bookingStatus);
    }

    // Migrates the previous format, which stored guest details inline.
    private static Booking parseLegacyRecord(
            String[] f, Hotel hotel) {

        int id = Integer.parseInt(f[0]);
        String name = f[1];
        String phone = f[2];
        String email = f[3];
        int roomNumber = Integer.parseInt(f[4]);
        RoomCategory category = RoomCategory.valueOf(f[5]);
        LocalDate checkIn = LocalDate.parse(f[6]);
        LocalDate checkOut = LocalDate.parse(f[7]);
        double savedTotal = Double.parseDouble(f[8]);
        Payment.Method method = Payment.Method.valueOf(f[9]);
        String transactionId = f[10];
        Payment.Status paymentStatus = Payment.Status.valueOf(f[11]);
        Booking.Status bookingStatus = Booking.Status.valueOf(f[12]);

        Room room = validateCommon(
                id, roomNumber, category, checkIn,
                checkOut, savedTotal, transactionId, hotel);

        validatePaymentStatus(paymentStatus, bookingStatus);

        double expectedTotal =
                (double) java.time.temporal.ChronoUnit.DAYS.between(
                        checkIn, checkOut) * room.getPricePerNight();

        if (Math.abs(savedTotal - expectedTotal) > 0.01) {
            throw new IllegalArgumentException("Incorrect total.");
        }

        Guest guest = hotel.getOrCreateMigratedGuest(
                name, phone, email);

        return new Booking(
                id, guest.getGuestId(), room, checkIn, checkOut,
                new Payment(method, savedTotal,
                        transactionId, paymentStatus),
                bookingStatus);
    }

    // Validates room details, dates, amount, and transaction reference.
    private static Room validateCommon(
            int id, int roomNumber, RoomCategory category,
            LocalDate checkIn, LocalDate checkOut,
            double savedTotal, String transactionId, Hotel hotel) {

        Room room = hotel.findRoom(roomNumber);

        if (id <= 0 || room == null
                || room.getCategory() != category
                || checkIn == null || checkOut == null
                || !checkOut.isAfter(checkIn)
                || !Double.isFinite(savedTotal)
                || savedTotal < 0
                || transactionId == null
                || transactionId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid booking data.");
        }

        return room;
    }

    // Ensures only supported payment and booking states are loaded.
    private static void validatePaymentStatus(
            Payment.Status paymentStatus,
            Booking.Status bookingStatus) {

        if (paymentStatus != Payment.Status.PAID
                || bookingStatus == null) {
            throw new IllegalArgumentException(
                    "Invalid payment or booking status.");
        }
    }
}
