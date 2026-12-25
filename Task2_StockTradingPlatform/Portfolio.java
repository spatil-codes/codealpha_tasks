
import java.util.HashMap;
import java.util.Map;

/**
 * Stores stock holdings and calculates investment performance.
 */
public class Portfolio {

    // Details for one stock holding.
    public static class Holding {
        private int quantity;
        private double averagePurchasePrice;

        public Holding(int quantity, double averagePurchasePrice) {
            this.quantity = quantity;
            this.averagePurchasePrice = averagePurchasePrice;
        }

        public int getQuantity() {
            return quantity;
        }

        public double getAveragePurchasePrice() {
            return averagePurchasePrice;
        }
    }

    // Key = stock symbol, value = holding details.
    private final HashMap<String, Holding> holdings = new HashMap<>();

    public Map<String, Holding> getHoldings() {
        return new HashMap<>(holdings);
    }

    public int getQuantity(String symbol) {
        Holding holding = holdings.get(symbol.toUpperCase());
        return holding == null ? 0 : holding.getQuantity();
    }

    // Adds shares and recalculates their weighted average cost.
    public void buyStock(String symbol, int quantity, double price) {
        String key = symbol.toUpperCase();
        Holding holding = holdings.get(key);

        if (holding == null) {
            holdings.put(key, new Holding(quantity, price));
        } else {
            int oldQuantity = holding.quantity;
            int newQuantity = oldQuantity + quantity;

            holding.averagePurchasePrice =
                    ((oldQuantity * holding.averagePurchasePrice)
                    + (quantity * price)) / newQuantity;

            holding.quantity = newQuantity;
        }
    }

    // Removes shares; returns false if the holding is insufficient.
    public boolean sellStock(String symbol, int quantity) {
        String key = symbol.toUpperCase();
        Holding holding = holdings.get(key);

        if (holding == null || quantity <= 0
                || quantity > holding.quantity) {
            return false;
        }

        holding.quantity -= quantity;

        if (holding.quantity == 0) {
            holdings.remove(key);
        }

        return true;
    }

    // Restores a holding from saved data.
    public void restoreHolding(String symbol, int quantity,
                               double averagePurchasePrice) {
        if (symbol != null && quantity > 0
                && Double.isFinite(averagePurchasePrice)
                && averagePurchasePrice > 0) {
            holdings.put(symbol.toUpperCase(),
                    new Holding(quantity, averagePurchasePrice));
        }
    }

    // Calculates the original cost basis of shares still held.
    public double getTotalInvested() {
        double total = 0;

        for (Holding holding : holdings.values()) {
            total += holding.quantity * holding.averagePurchasePrice;
        }

        return total;
    }

    // Calculates the current market value of all holdings.
    public double getCurrentValue(Market market) {
        double total = 0;

        for (Map.Entry<String, Holding> entry : holdings.entrySet()) {
            Stock stock = market.findStock(entry.getKey());

            if (stock != null) {
                total += entry.getValue().quantity
                        * stock.getCurrentPrice();
            }
        }

        return total;
    }

    // Returns unrealized profit/loss on shares currently held.
    public double getProfitLoss(Market market) {
        return getCurrentValue(market) - getTotalInvested();
    }

    // Displays the portfolio and its current performance.
    public void displayPortfolio(Market market) {
        System.out.println("\n========== YOUR PORTFOLIO ==========");
        System.out.printf("%-8s %8s %14s %14s %14s%n",
                "Symbol", "Shares", "Avg. Cost", "Market Price",
                "Current Value");

        if (holdings.isEmpty()) {
            System.out.println("You do not own any stocks yet.");
        } else {
            for (Map.Entry<String, Holding> entry : holdings.entrySet()) {
                String symbol = entry.getKey();
                Holding holding = entry.getValue();
                Stock stock = market.findStock(symbol);

                if (stock == null) {
                    continue;
                }

                double value = holding.quantity * stock.getCurrentPrice();

                System.out.printf("%-8s %8d %14.2f %14.2f %14.2f%n",
                        symbol, holding.quantity,
                        holding.averagePurchasePrice,
                        stock.getCurrentPrice(), value);
            }
        }

        double invested = getTotalInvested();
        double currentValue = getCurrentValue(market);
        double profitLoss = currentValue - invested;
        double percentage = invested == 0 ? 0
                : (profitLoss / invested) * 100;

        System.out.println("-----------------------------------------------");
        System.out.printf("Total invested (remaining shares): $%.2f%n",
                invested);
        System.out.printf("Current value:                     $%.2f%n",
                currentValue);
        System.out.printf("Unrealized profit/loss:            $%.2f%n",
                profitLoss);
        System.out.printf("Profit/loss percentage:             %.2f%%%n",
                percentage);
    }
}
