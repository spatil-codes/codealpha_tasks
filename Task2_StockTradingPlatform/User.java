
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Represents a platform user and manages trading activity.
 */
public class User {
    private final String name;
    private double cashBalance;
    private final Portfolio portfolio;
    private final ArrayList<Transaction> transactionHistory;
    private final ArrayList<PerformanceRecord> performanceHistory;

    // One snapshot of the account's total value.
    public static class PerformanceRecord {
        private final LocalDateTime dateTime;
        private final double totalValue;

        public PerformanceRecord(LocalDateTime dateTime, double totalValue) {
            this.dateTime = dateTime;
            this.totalValue = totalValue;
        }

        public LocalDateTime getDateTime() {
            return dateTime;
        }

        public double getTotalValue() {
            return totalValue;
        }
    }

    // Creates a new user with the required starting balance.
    public User(String name) {
        this(name, 10000.00);
    }

    public User(String name, double cashBalance) {
        this.name = name;
        this.cashBalance = cashBalance;
        this.portfolio = new Portfolio();
        this.transactionHistory = new ArrayList<>();
        this.performanceHistory = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public double getCashBalance() {
        return cashBalance;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }

    public ArrayList<Transaction> getTransactionHistory() {
        return new ArrayList<>(transactionHistory);
    }

    public ArrayList<PerformanceRecord> getPerformanceHistory() {
        return new ArrayList<>(performanceHistory);
    }

    // Checks funds before purchasing and records successful transactions.
    public boolean buyStock(Stock stock, int quantity) {
        if (stock == null || quantity <= 0) {
            return false;
        }

        double cost = stock.getCurrentPrice() * quantity;

        if (cost > cashBalance) {
            System.out.println("Insufficient cash. You need $"
                    + String.format("%.2f", cost)
                    + " but have $" + String.format("%.2f", cashBalance));
            return false;
        }

        cashBalance -= cost;
        portfolio.buyStock(stock.getSymbol(), quantity,
                stock.getCurrentPrice());

        transactionHistory.add(new Transaction(
                "BUY", stock.getSymbol(), quantity,
                stock.getCurrentPrice()));

        return true;
    }

    // Checks ownership before selling and records successful transactions.
    public boolean sellStock(Stock stock, int quantity) {
        if (stock == null || quantity <= 0) {
            return false;
        }

        if (quantity > portfolio.getQuantity(stock.getSymbol())) {
            System.out.println("You do not own enough shares to sell.");
            return false;
        }

        double proceeds = stock.getCurrentPrice() * quantity;

        if (!portfolio.sellStock(stock.getSymbol(), quantity)) {
            return false;
        }

        cashBalance += proceeds;

        transactionHistory.add(new Transaction(
                "SELL", stock.getSymbol(), quantity,
                stock.getCurrentPrice()));

        return true;
    }

    // Records the account value after a market simulation.
    public void recordPerformance(Market market) {
        double accountValue = cashBalance
                + portfolio.getCurrentValue(market);

        performanceHistory.add(
                new PerformanceRecord(LocalDateTime.now(), accountValue));
    }

    // Restores previously saved transaction history.
    public void addTransaction(Transaction transaction) {
        if (transaction != null) {
            transactionHistory.add(transaction);
        }
    }

    // Restores previously saved performance records.
    public void addPerformanceRecord(PerformanceRecord record) {
        if (record != null && Double.isFinite(record.getTotalValue())
                && record.getTotalValue() >= 0) {
            performanceHistory.add(record);
        }
    }

    // Displays all completed transactions.
    public void displayTransactionHistory() {
        System.out.println("\n========== TRANSACTION HISTORY ==========");

        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions have been made yet.");
            return;
        }

        System.out.printf("%-5s %-8s %8s %12s %12s %s%n",
                "Type", "Symbol", "Quantity", "Price", "Total",
                "Date and Time");

        for (Transaction transaction : transactionHistory) {
            System.out.println(transaction);
        }
    }

    // Displays saved account value snapshots as a table.
    public void displayPerformanceHistory() {
        System.out.println("\n========== PORTFOLIO PERFORMANCE HISTORY ==========");

        if (performanceHistory.isEmpty()) {
            System.out.println(
                    "No performance records yet. Simulate the market first.");
            return;
        }

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        System.out.printf("%-22s %18s%n", "Date and Time",
                "Total Account Value");
        System.out.println("------------------------------------------");

        for (int i = 0; i < performanceHistory.size(); i++) {
            PerformanceRecord record = performanceHistory.get(i);

            System.out.printf("%-22s $%,17.2f%n",
                    record.getDateTime().format(formatter),
                    record.getTotalValue());
        }

        System.out.println("------------------------------------------");

        if (performanceHistory.size() >= 2) {
            double first = performanceHistory.get(0).getTotalValue();
            double last = performanceHistory
                    .get(performanceHistory.size() - 1).getTotalValue();

            System.out.printf("Change since first recorded snapshot: $%.2f%n",
                    last - first);
        }
    }

    // Updates the cash balance when loading saved account data.
    public void setCashBalance(double cashBalance) {
        if (Double.isFinite(cashBalance) && cashBalance >= 0) {
            this.cashBalance = cashBalance;
        }
    }
}
