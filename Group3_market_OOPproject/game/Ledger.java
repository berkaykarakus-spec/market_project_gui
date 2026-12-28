package market.game;

import market.customer.SaleResult;
import java.util.ArrayList;
import java.util.List;

public class Ledger {
    private int cash;
    private int openingCash;
    private int purchases;
    private final List<SaleResult> visits = new ArrayList<>();

    public Ledger(int initialCash) {
        cash = initialCash;
    }

    // Reset today's totals while keeping the cash left from yesterday.
    public void beginDay() {
        openingCash = cash;
        purchases = 0;
        visits.clear();
    }

    public void payForStock(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Payment must be positive.");
        if (amount > cash) throw new InsufficientFundsException();
        cash -= amount;
        purchases += amount;
    }

    public void recordSale(SaleResult result) {
        cash += result.getRevenue();
        visits.add(result);
    }

    public DailyReport closeDay(int fixedCosts, int wasteCost, int wages, int cleaners) {
        cash -= wages + fixedCosts;
        return new DailyReport(openingCash, purchases, fixedCosts, wasteCost, wages, cleaners, visits);
    }

    public int getCash() { return cash; }
}
