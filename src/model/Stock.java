
package model;

public class Stock {

    private int stockId;
    private String symbol;
    private String stockName;
    private double currentPrice;
    private double previousPrice;

    public Stock(int stockId, String symbol,
                 String stockName, double currentPrice,
                 double previousPrice) {
        this.stockId = stockId;
        this.symbol = symbol;
        this.stockName = stockName;
        this.currentPrice = currentPrice;
        this.previousPrice = previousPrice;
    }

    public int getStockId() {
        return stockId;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getStockName() {
        return stockName;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public double getPreviousPrice() {
        return previousPrice;
    }

    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }
}
