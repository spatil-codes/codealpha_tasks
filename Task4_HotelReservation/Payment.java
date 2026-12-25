
import java.util.UUID;

/**
 * Simulates a payment without collecting real payment credentials.
 */
public class Payment {
    public enum Method {
        CARD, UPI, CASH
    }

    public enum Status {
        PAID
    }

    private final Method method;
    private final double amount;
    private final String transactionId;
    private final Status status;

    // Creates a simulated successful payment.
    public Payment(Method method, double amount) {
        this(method, amount, generateTransactionId(), Status.PAID);
    }

    // Restores a previously saved payment.
    public Payment(Method method, double amount,
                   String transactionId, Status status) {
        this.method = method;
        this.amount = amount;
        this.transactionId = transactionId;
        this.status = status;
    }

    // Generates a unique-looking transaction reference.
    private static String generateTransactionId() {
        return "TXN-" + UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase();
    }

    public Method getMethod() {
        return method;
    }

    public double getAmount() {
        return amount;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Status getStatus() {
        return status;
    }
}
