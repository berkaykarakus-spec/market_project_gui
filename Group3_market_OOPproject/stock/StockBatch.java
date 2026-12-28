package market.stock;

// Represents one delivery with its own unit cost, quantity and last day of sale.
public class StockBatch implements Expirable {
    private final String code;
    private final int unitCost;
    private final int lastSaleDay;
    private int quantity;

    public StockBatch(String code, int quantity, int unitCost, int lastSaleDay) {
        this.code = code;
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.lastSaleDay = lastSaleDay;
    }

    @Override
    // The last sale day is included because removal happens after checkout.
    public boolean expiresOnOrBefore(int day) {
        return lastSaleDay <= day;
    }

    public void remove(int amount) {
        if (amount < 0 || amount > quantity) {
            throw new OutOfStockException(code);
        }
        quantity -= amount;
    }

    public String getCode() { return code; }
    public int getQuantity() { return quantity; }
    public int getUnitCost() { return unitCost; }
    public int getLastSaleDay() { return lastSaleDay; }
}
