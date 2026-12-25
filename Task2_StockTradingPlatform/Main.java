
import java.util.Scanner;

/**
 * Main class for the Stock Trading Platform.
 * Displays the menu and manages the user's interaction with the application.
 */
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Market market = new Market();

        System.out.println("======================================");
        System.out.println("       STOCK TRADING PLATFORM");
        System.out.println("======================================");
        System.out.print("Enter your name: ");

        String name = scanner.nextLine().trim();

        // Use a default name if the user enters nothing.
        if (name.isEmpty()) {
            name = "Trader";
        }

        // Remove the file separator to prevent saved data corruption.
        name = name.replace("|", "");

        // Load previously saved account data, if available.
        User user = Persistence.load(name, market);

        System.out.println("\nWelcome, " + user.getName() + "!");
        System.out.printf("Available cash: $%,.2f%n",
                user.getCashBalance());

        boolean running = true;

        // Keep displaying the menu until the user chooses Exit.
        while (running) {
            displayMenu();

            System.out.print("Enter your choice (1-8): ");
            String input = scanner.nextLine().trim();

            int choice;

            // Handle non-numeric menu input without crashing.
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid input. Enter a number from 1 to 8.");
                continue;
            }

            switch (choice) {
                case 1:
                    // Display all available stocks and their prices.
                    market.displayMarket();
                    break;

                case 2:
                    // Buy stocks after validating the symbol and quantity.
                    buyStock(scanner, user, market);
                    break;

                case 3:
                    // Sell only the shares the user currently owns.
                    sellStock(scanner, user, market);
                    break;

                case 4:
                    // Display holdings and their current market value.
                    user.getPortfolio().displayPortfolio(market);
                    System.out.printf("Available cash: $%,.2f%n",
                            user.getCashBalance());
                    break;

                case 5:
                    // Display completed buy and sell transactions.
                    user.displayTransactionHistory();
                    break;

                case 6:
                    // Change market prices and record account performance.
                    market.simulateMarketChange();
                    user.recordPerformance(market);
                    Persistence.save(user);

                    System.out.println(
                            "\nMarket prices have been updated randomly.");
                    System.out.println(
                            "A portfolio performance snapshot was recorded.");

                    market.displayMarket();
                    break;

                case 7:
                    // Display portfolio performance and snapshot history.
                    user.getPortfolio().displayPortfolio(market);

                    System.out.printf("Cash balance: $%,.2f%n",
                            user.getCashBalance());

                    System.out.printf("Total account value: $%,.2f%n",
                            user.getCashBalance()
                            + user.getPortfolio().getCurrentValue(market));

                    user.displayPerformanceHistory();
                    break;

                case 8:
                    // Save the account before closing the application.
                    Persistence.save(user);

                    System.out.println("\nYour data has been saved.");
                    System.out.println(
                            "Thank you for using the Stock Trading Platform!");

                    running = false;
                    break;

                default:
                    System.out.println(
                            "Invalid choice. Please enter a number from 1 to 8.");
            }
        }

        scanner.close();
    }

    /**
     * Displays the available menu options.
     */
    private static void displayMenu() {
        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("1. View market data");
        System.out.println("2. Buy stock");
        System.out.println("3. Sell stock");
        System.out.println("4. View portfolio");
        System.out.println("5. View transaction history");
        System.out.println("6. Simulate market change");
        System.out.println("7. View portfolio performance");
        System.out.println("8. Exit");
        System.out.println("===============================");
    }

    /**
     * Reads a positive whole-number quantity.
     * Returns -1 if the input is invalid.
     */
    private static int readQuantity(Scanner scanner) {
        System.out.print("Enter quantity (whole shares): ");
        String input = scanner.nextLine().trim();

        try {
            int quantity = Integer.parseInt(input);

            if (quantity <= 0) {
                System.out.println(
                        "Quantity must be a positive whole number.");
                return -1;
            }

            return quantity;

        } catch (NumberFormatException e) {
            System.out.println(
                    "Invalid quantity. Enter a positive whole number.");
            return -1;
        }
    }

    /**
     * Handles a stock purchase and saves successful transactions.
     */
    private static void buyStock(
            Scanner scanner, User user, Market market) {

        market.displayMarket();

        System.out.print("\nEnter the stock symbol to buy: ");
        String symbol = scanner.nextLine().trim().toUpperCase();

        Stock stock = market.findStock(symbol);

        if (stock == null) {
            System.out.println(
                    "Stock not found. Please check the symbol.");
            return;
        }

        int quantity = readQuantity(scanner);

        if (quantity <= 0) {
            return;
        }

        double cost = stock.getCurrentPrice() * quantity;

        System.out.printf("Purchase cost: $%,.2f%n", cost);

        // User.buyStock checks whether sufficient cash is available.
        if (user.buyStock(stock, quantity)) {
            Persistence.save(user);

            System.out.println("Stock purchased successfully.");
            System.out.printf("Remaining cash: $%,.2f%n",
                    user.getCashBalance());
        }
    }

    /**
     * Handles a stock sale and saves successful transactions.
     */
    private static void sellStock(
            Scanner scanner, User user, Market market) {

        user.getPortfolio().displayPortfolio(market);

        System.out.print("\nEnter the stock symbol to sell: ");
        String symbol = scanner.nextLine().trim().toUpperCase();

        Stock stock = market.findStock(symbol);

        if (stock == null) {
            System.out.println(
                    "Stock not found. Please check the symbol.");
            return;
        }

        int owned = user.getPortfolio().getQuantity(symbol);

        if (owned == 0) {
            System.out.println(
                    "You do not own any shares of " + symbol + ".");
            return;
        }

        System.out.println("Shares owned: " + owned);

        int quantity = readQuantity(scanner);

        if (quantity <= 0) {
            return;
        }

        // Prevent selling more shares than are currently owned.
        if (quantity > owned) {
            System.out.println(
                    "You cannot sell more shares than you currently own.");
            return;
        }

        double proceeds = stock.getCurrentPrice() * quantity;

        System.out.printf("Sale proceeds: $%,.2f%n", proceeds);

        if (user.sellStock(stock, quantity)) {
            Persistence.save(user);

            System.out.println("Stock sold successfully.");
            System.out.printf("Available cash: $%,.2f%n",
                    user.getCashBalance());
        }
    }
}
