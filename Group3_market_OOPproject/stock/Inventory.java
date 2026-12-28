package market.stock;

import java.util.ArrayList;
import java.util.List;

// Stores separate batches and sells units with the earliest expiry date first.
public class Inventory {
    private final List<StockBatch> batches = new ArrayList<>();

    public void addBatch(String code, int quantity, int unitCost, int lastSaleDay) {
        if (quantity <= 0 || unitCost <= 0 || lastSaleDay < 1) {
            throw new IllegalArgumentException("Invalid stock details.");
        }
        batches.add(new StockBatch(code, quantity, unitCost, lastSaleDay));
    }

    public int available(String code) {
        int count = 0;
        for (StockBatch batch : batches) {
            if (batch.getCode().equals(code)) {
                count += batch.getQuantity();
            }
        }
        return count;
    }

    public int expiringOn(String code, int day) {
        int count = 0;
        for (StockBatch batch : batches) {
            if (batch.getCode().equals(code) && batch.getLastSaleDay() == day) {
                count += batch.getQuantity();
            }
        }
        return count;
    }

    private StockBatch earliest(String code) {
        StockBatch first = null;
        for (StockBatch batch : batches) {
            if (batch.getCode().equals(code) && batch.getQuantity() > 0) {
                if (first == null || batch.getLastSaleDay() < first.getLastSaleDay()) {
                    first = batch;
                }
            }
        }
        return first;
    }

    public int nextExpiry(String code) {
        StockBatch first = earliest(code);
        return first == null ? 0 : first.getLastSaleDay();
    }

    // Check the entire request first so a failed sale cannot remove part of a batch.
    public int sell(String code, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        if (available(code) < quantity) {
            throw new OutOfStockException(code);
        }

        int cost = 0;
        // One purchase can use several batches with different unit costs.
        while (quantity > 0) {
            StockBatch batch = earliest(code);
            int taken = Math.min(quantity, batch.getQuantity());
            batch.remove(taken);
            quantity -= taken;
            cost += taken * batch.getUnitCost();
        }
        return cost;
    }

    // Walk backwards so removing a batch does not skip the next one.
    public int discardExpired(int day) {
        int waste = 0;
        for (int i = batches.size() - 1; i >= 0; i--) {
            StockBatch batch = batches.get(i);
            if (batch.expiresOnOrBefore(day) || batch.getQuantity() == 0) {
                waste += batch.getQuantity() * batch.getUnitCost();
                batches.remove(i);
            }
        }
        return waste;
    }
}
