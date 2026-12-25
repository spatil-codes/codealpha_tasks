
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Stores a reservation and links it to a guest using guestId.
 */
public class Booking {
    public enum Status {
        CONFIRMED, CANCELLED
    }

    private final int bookingId;
    private final String guestId;
    private final Room room;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final long numberOfNights;
    private final double totalAmount;
    private final Payment payment;
    private Status status;

    // Creates a new confirmed booking.
    public Booking(int bookingId, String guestId, Room room,
                   LocalDate checkIn, LocalDate checkOut,
                   Payment payment) {
        this(bookingId, guestId, room, checkIn, checkOut,
                payment, Status.CONFIRMED);
    }

    // Restores a booking with its saved status.
    public Booking(int bookingId, String guestId, Room room,
                   LocalDate checkIn, LocalDate checkOut,
                   Payment payment, Status status) {
        if (bookingId <= 0 || guestId == null || room == null
                || checkIn == null || checkOut == null
                || !checkOut.isAfter(checkIn)
                || payment == null || status == null) {
            throw new IllegalArgumentException(
                    "Invalid booking information.");
        }

        this.bookingId = bookingId;
        this.guestId = guestId;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.numberOfNights =
                ChronoUnit.DAYS.between(checkIn, checkOut);
        this.totalAmount =
                numberOfNights * room.getPricePerNight();
        this.payment = payment;
        this.status = status;
    }

    // Calculates the refund according to the cancellation date.
    public double calculateRefund(LocalDate cancellationDate) {
        long daysBeforeCheckIn = ChronoUnit.DAYS.between(
                cancellationDate, checkIn);

        return daysBeforeCheckIn >= 2
                ? totalAmount : totalAmount * 0.50;
    }

    // Marks the booking as cancelled.
    public void cancel() {
        status = Status.CANCELLED;
    }

    public int getBookingId() {
        return bookingId;
    }

    public String getGuestId() {
        return guestId;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public long getNumberOfNights() {
        return numberOfNights;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public Payment getPayment() {
        return payment;
    }

    public Status getStatus() {
        return status;
    }
}
