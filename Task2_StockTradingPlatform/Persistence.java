
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Saves and restores the user's trading data.
 */
public class Persistence {
    private static final Path FILE =
            Paths.get("trading_data.txt");

    // Loads a saved user. If the file is missing or unreadable,
    // a new user with $10,000 is returned.
    public static User load(String defaultName, Market market) {
        if (!Files.exists(FILE)) {
            return new User(defaultName);
        }

        User user = null;
        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(
                FILE, StandardCharsets.UTF_8)) {
            String line;

            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            System.out.println("Could not read saved data: "
                    + e.getMessage());
            return new User(defaultName);
        }

        try {
            for (String line : lines) {
                String[] parts = line.split("\\|", -1);

                if (parts.length == 0) {
                    continue;
                }

                try {
                    switch (parts[0]) {
                        case "USER":
                            if (parts.length >= 3) {
                                double cash = Double.parseDouble(parts[2]);
                                if (Double.isFinite(cash) && cash >= 0) {
                                    user = new User(parts[1], cash);
                                }
                            }
                            break;

                        case "HOLDING":
                            if (user != null && parts.length >= 4) {
                                user.getPortfolio().restoreHolding(
                                        parts[1],
                                        Integer.parseInt(parts[2]),
                                        Double.parseDouble(parts[3]));
                            }
                            break;

                        case "TRANSACTION":
                            if (user != null && parts.length >= 6) {
                                String type = parts[1];
                                String symbol = parts[2];
                                int quantity = Integer.parseInt(parts[3]);
                                double price = Double.parseDouble(parts[4]);
                                LocalDateTime dateTime =
                                        LocalDateTime.parse(parts[5]);

                                if ((type.equals("BUY") || type.equals("SELL"))
                                        && market.findStock(symbol) != null
                                        && quantity > 0
                                        && Double.isFinite(price)
                                        && price > 0) {
                                    user.addTransaction(new Transaction(
                                            type, symbol, quantity,
                                            price, dateTime));
                                }
                            }
                            break;

                        case "PERFORMANCE":
                            if (user != null && parts.length >= 3) {
                                LocalDateTime dateTime =
                                        LocalDateTime.parse(parts[1]);
                                double value =
                                        Double.parseDouble(parts[2]);

                                user.addPerformanceRecord(
                                        new User.PerformanceRecord(
                                                dateTime, value));
                            }
                            break;

                        default:
                            // Ignore unknown record types.
                            break;
                    }
                } catch (RuntimeException e) {
                    // Skip an individual malformed record.
                }
            }
        } catch (Exception e) {
            System.out.println("Some saved data could not be restored.");
        }

        if (user == null) {
            System.out.println(
                    "Saved data was invalid. Starting a new account.");
            return new User(defaultName);
        }

        return user;
    }

    // Writes the complete current state to the text file.
    public static void save(User user) {
        try (BufferedWriter writer = Files.newBufferedWriter(
                FILE, StandardCharsets.UTF_8)) {

            writer.write("USER|" + user.getName()
                    + "|" + user.getCashBalance());
            writer.newLine();

            for (Map.Entry<String, Portfolio.Holding> entry
                    : user.getPortfolio().getHoldings().entrySet()) {
                Portfolio.Holding holding = entry.getValue();

                writer.write("HOLDING|" + entry.getKey()
                        + "|" + holding.getQuantity()
                        + "|" + holding.getAveragePurchasePrice());
                writer.newLine();
            }

            for (Transaction transaction : user.getTransactionHistory()) {
                writer.write("TRANSACTION|" + transaction.getType()
                        + "|" + transaction.getStockSymbol()
                        + "|" + transaction.getQuantity()
                        + "|" + transaction.getPrice()
                        + "|" + transaction.getDateTime());
                writer.newLine();
            }

            for (User.PerformanceRecord record
                    : user.getPerformanceHistory()) {
                writer.write("PERFORMANCE|" + record.getDateTime()
                        + "|" + record.getTotalValue());
                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }
}
