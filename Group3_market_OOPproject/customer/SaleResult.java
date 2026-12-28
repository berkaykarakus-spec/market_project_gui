package market.customer;

// Records one visit, even if the visitor leaves without making a purchase.
public class SaleResult {
    private int revenue;
    private int cost;
    private int units;
    private boolean priceRejected;
    private boolean outOfStock;
    private boolean leftQueue;
    private boolean usedDiscount;

    public void addSale(int income, int purchaseCost, int quantity, boolean discounted) {
        revenue += income;
        cost += purchaseCost;
        units += quantity;
        if (discounted) usedDiscount = true;
    }

    // A customer who leaves the queue receives a low score even without a sale.
    public int satisfaction() {
        if (leftQueue) return 10;
        int score = 95;
        if (priceRejected) score -= 15;
        if (outOfStock) score -= 25;
        if (revenue == 0) score -= 20;
        if (usedDiscount) score += 5;
        return Math.min(100, score);
    }

    public void rejectPrice() { priceRejected = true; }
    public void missStock() { outOfStock = true; }
    public void leaveQueue() { leftQueue = true; }
    public int getRevenue() { return revenue; }
    public int getCost() { return cost; }
    public int getUnits() { return units; }
    public boolean rejectedPrice() { return priceRejected; }
    public boolean missedStock() { return outOfStock; }
    public boolean leftQueue() { return leftQueue; }
    public boolean usedDiscount() { return usedDiscount; }
}
