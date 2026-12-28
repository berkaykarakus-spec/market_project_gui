package market.customer;

import market.stock.Product;

// All customers follow the same buying rules, but each has a separate budget.
public class Customer {
    private final int budget;

    public Customer(int budget) {
        this.budget = budget;
    }

    public int getBudget() {
        return budget;
    }

    public int desiredQuantity(Product product, int remainingBudget) {
        // Reject prices more than 25% above the reference price or beyond the remaining budget.
        int price = product.getSellingPrice();
        if (price > product.getReferencePrice() * 1.25 || remainingBudget < price) {
            return 0;
        }
        // Buy a second unit only when the price is lower and both units fit the budget.
        if (price < product.getReferencePrice() && remainingBudget >= 2 * price) {
            return 2;
        }
        return 1;
    }
}
