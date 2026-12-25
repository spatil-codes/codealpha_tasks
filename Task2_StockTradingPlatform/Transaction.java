
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a completed BUY or SELL transaction.
 */
public class Transaction {
    private final String type;
    private final String stockSymbol;
    private final int quantity;
    private final double price;
    private final LocalDateTime dateTime;

    public Transaction(String type, String stockSymbol, int quantity,
                       double price) {
        this(type, stockSymbol, quantity, price, LocalDateTime.now());
    }

    // Constructor used when restoring transactions from a saved file.
    public Transaction(String type, String stockSymbol, int quantity,
                       double price, LocalDateTime dateTime) {
        this.type = type;
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.price = price;
        this.dateTime = dateTime;
    }

    public String getType() {
        return type;
    }

    public String getStockSymbol() {
        return stockSymbol;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public double getTotalAmount() {
        return quantity * price;
    }

    // Formats the transaction as a readable table row.
    @Override
    public String toString() {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        return String.format("%-5s %-8s %8d %12.2f %12.2f %s",
                type, stockSymbol, quantity, price, getTotalAmount(),
                dateTime.format(formatter));
    }
}
