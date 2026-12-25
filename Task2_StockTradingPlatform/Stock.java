
/**
 * Represents one stock available in the market.
 */
public class Stock {
    private final String symbol;
    private final String companyName;
    private double currentPrice;

    public Stock(String symbol, String companyName, double currentPrice) {
        this.symbol = symbol;
        this.companyName = companyName;
        this.currentPrice = currentPrice;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    // Updates the price while preventing zero or negative prices.
    public void setCurrentPrice(double currentPrice) {
        if (Double.isFinite(currentPrice) && currentPrice > 0) {
            this.currentPrice = currentPrice;
        }
    }

    @Override
    public String toString() {
        return String.format("%-8s %-24s $%,10.2f",
                symbol, companyName, currentPrice);
    }
}
