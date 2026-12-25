
import java.util.ArrayList;
import java.util.Random;

/**
 * Holds available stocks and simulates market price changes.
 */
public class Market {
    private final ArrayList<Stock> stocks = new ArrayList<>();
    private final Random random = new Random();

    public Market() {
        // Sample stocks and starting prices.
        stocks.add(new Stock("AAPL", "Apple Inc.", 225.00));
        stocks.add(new Stock("MSFT", "Microsoft Corp.", 425.00));
        stocks.add(new Stock("GOOGL", "Alphabet Inc.", 175.00));
        stocks.add(new Stock("AMZN", "Amazon.com Inc.", 220.00));
        stocks.add(new Stock("TSLA", "Tesla Inc.", 350.00));
        stocks.add(new Stock("NVDA", "NVIDIA Corp.", 140.00));
        stocks.add(new Stock("META", "Meta Platforms", 600.00));
        stocks.add(new Stock("NFLX", "Netflix Inc.", 900.00));
    }

    public ArrayList<Stock> getStocks() {
        return new ArrayList<>(stocks);
    }

    // Finds a stock by symbol, ignoring letter case.
    public Stock findStock(String symbol) {
        if (symbol == null) {
            return null;
        }

        for (Stock stock : stocks) {
            if (stock.getSymbol().equalsIgnoreCase(symbol.trim())) {
                return stock;
            }
        }
        return null;
    }

    // Changes every stock price randomly by -5% to +5%.
    public void simulateMarketChange() {
        for (Stock stock : stocks) {
            double change = -0.05 + random.nextDouble() * 0.10;
            double newPrice = stock.getCurrentPrice() * (1 + change);
            stock.setCurrentPrice(Math.max(0.01, newPrice));
        }
    }

    // Displays the current market table.
    public void displayMarket() {
        System.out.println("\n========== MARKET DATA ==========");
        System.out.printf("%-8s %-24s %12s%n",
                "Symbol", "Company", "Price");
        System.out.println("------------------------------------------------");

        for (Stock stock : stocks) {
            System.out.println(stock);
        }
    }
}
