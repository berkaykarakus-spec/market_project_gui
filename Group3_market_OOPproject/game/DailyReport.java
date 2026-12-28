package market.game;

import market.customer.SaleResult;
import market.staff.Cleaner;
import market.stock.Inventory;
import market.stock.Product;
import market.stock.ProductCatalog;
import java.util.List;

public class DailyReport implements Printable {
    private final int openingCash;
    private final int purchases;
    private final int fixedCosts;
    private final int wages;
    private final int wasteCost;
    private final int visitors;
    private final int cleanliness;
    private int buyers;
    private int units;
    private int revenue;
    private int costOfGoods;
    private int satisfactionSum;
    private int priceComplaints;
    private int stockComplaints;
    private int queueComplaints;
    private int discountedSales;
    private String expiryWarnings = "";

    public DailyReport(int openingCash, int purchases, int fixedCosts, int wasteCost,
                       int wages, int cleaners, List<SaleResult> visits) {
        this.openingCash = openingCash;
        this.purchases = purchases;
        this.fixedCosts = fixedCosts;
        this.wasteCost = wasteCost;
        this.wages = wages;
        visitors = visits.size();
        cleanliness = Cleaner.cleanliness(visitors, cleaners);
        summarizeVisits(visits);
    }

    private void summarizeVisits(List<SaleResult> visits) {
        for (SaleResult visit : visits) {
            revenue += visit.getRevenue();
            costOfGoods += visit.getCost();
            units += visit.getUnits();
            satisfactionSum += visit.satisfaction();
            if (visit.getRevenue() > 0) buyers++;
            if (visit.rejectedPrice()) priceComplaints++;
            if (visit.missedStock()) stockComplaints++;
            if (visit.leftQueue()) queueComplaints++;
            if (visit.usedDiscount()) discountedSales++;
        }
    }

    public int getNetProfit() {
        return revenue - costOfGoods - wasteCost - wages - fixedCosts;
    }

    public int getClosingCash() {
        return openingCash + revenue - purchases - wages - fixedCosts;
    }

    public int getSatisfaction() {
        if (visitors == 0) return 0;
        int average = satisfactionSum / visitors;
        // A day without queue losses earns five extra points, up to 100.
        if (queueComplaints == 0) average += 5;
        return Math.min(100, average);
    }

    // Save the next two days of expiry information while today's quantities are known.
    public void saveExpiryWarnings(int day, Inventory stock, ProductCatalog catalog) {
        StringBuilder rows = new StringBuilder();
        for (int expiry = day + 1; expiry <= day + 2; expiry++) {
            for (Product product : catalog.getProducts()) {
                int units = stock.expiringOn(product.getCode(), expiry);
                if (units > 0) {
                    rows.append(String.format("  Day %d   %-14s %4d units%n",
                            expiry, product.getName(), units));
                }
            }
        }
        if (rows.length() == 0) {
            rows.append("  No stock expires in the next two days.\n");
        }
        expiryWarnings = "EXPIRY ALERTS  /  Next two days\n" + rows;
    }

    private String money(String label, int value) {
        return String.format("  %-28s %9d TL%n", label, value);
    }

    @Override
    public String format() {
        String queueLine = "";
        if (queueComplaints > 0) {
            queueLine = "  Left the queue: " + queueComplaints + "\n";
        }
        return "--------------------------------------------\n"
                + "  Visitors: " + visitors + "   Buyers: " + buyers + "   Units sold: " + units + "\n"
                + "  Satisfaction: " + getSatisfaction() + "%    Cleanliness: " + cleanliness + "%\n"
                + queueLine
                + "  Stock issues: " + stockComplaints + "     Price complaints: " + priceComplaints + "\n"
                + "--------------------------------------------\n"
                + money("Sales revenue", revenue)
                + money("Cost of goods sold", -costOfGoods)
                + money("Expired stock", -wasteCost)
                + money("Staff wages", -wages)
                + money("Rent and electricity", -fixedCosts)
                + money("NET PROFIT / LOSS", getNetProfit())
                + "--------------------------------------------\n"
                + money("Opening cash", openingCash)
                + money("Stock purchases today", -purchases)
                + money("Sales revenue", revenue)
                + money("Wages and fixed costs", -wages - fixedCosts)
                + money("CLOSING CASH", getClosingCash())
                + "--------------------------------------------\n"
                + expiryWarnings;
    }

    public int getVisitors() { return visitors; }
    public int getBuyers() { return buyers; }
    public int getUnits() { return units; }
    public int getRevenue() { return revenue; }
    public int getCostOfGoods() { return costOfGoods; }
    public int getWasteCost() { return wasteCost; }
    public int getOpeningCash() { return openingCash; }
    public int getPurchases() { return purchases; }
    public int getFixedCosts() { return fixedCosts; }
    public int getWages() { return wages; }
    public int getCleanliness() { return cleanliness; }
    public String getExpiryWarnings() { return expiryWarnings; }
    public int getPriceComplaints() { return priceComplaints; }
    public int getStockComplaints() { return stockComplaints; }
    public int getQueueComplaints() { return queueComplaints; }
    public int getDiscountedSales() { return discountedSales; }
}
