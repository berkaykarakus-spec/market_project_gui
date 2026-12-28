package market.customer;

import market.news.DayEffects;
import market.staff.Cashier;
import market.stock.Inventory;
import market.stock.OutOfStockException;
import market.stock.Product;
import market.stock.ProductCatalog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// Processes visits in order so later shoppers see the stock left by earlier ones.
public class Checkout {

    public List<SaleResult> simulateDay(Inventory stock, ProductCatalog catalog,
                                        DayEffects effects, int cashiers, Random random) {
        int visitors = effects.visitorCount(62 + random.nextInt(13));
        // For example, with one cashier, 21 out of 70 visitors leave the queue.
        int served = visitors - Cashier.customersLost(visitors, cashiers);
        List<SaleResult> results = new ArrayList<>();
        List<Product> products = new ArrayList<>(catalog.getProducts());

        for (int i = 0; i < visitors; i++) {
            int budget = 150 + random.nextInt(201);
            SaleResult result = new SaleResult();
            results.add(result);

            if (i >= served) {
                result.leaveQueue();
                continue;
            }

            Customer customer = new Customer(effects.customerBudget(budget));
            ShoppingCart cart = new ShoppingCart();
            // Change the shopping order so the same products do not always come first.
            Collections.shuffle(products, random);
            for (Product product : products) {
                if (isInterested(product, effects, random)) {
                    consider(customer, product, cart, stock, result);
                }
            }
            pay(cart, stock, result);
        }
        return results;
    }

    private boolean isInterested(Product p, DayEffects effects, Random random) {
        // News scales the base probability of 23%. The selling price then adjusts it.
        double chance = 0.23 * effects.demandFor(p.getCategory());
        if (p.getSellingPrice() < p.getReferencePrice()) chance *= 1.25;
        if (p.getSellingPrice() > p.getReferencePrice()) chance *= 0.85;
        return random.nextDouble() < chance;
    }

    private void consider(Customer customer, Product product, ShoppingCart cart,
                          Inventory stock, SaleResult result) {
        int remaining = customer.getBudget() - cart.getTotal();
        int wanted = customer.desiredQuantity(product, remaining);
        if (wanted == 0) {
            if (product.getSellingPrice() > product.getReferencePrice()) result.rejectPrice();
            return;
        }

        int available = stock.available(product.getCode());
        // Offer only the units that are still in stock.
        int quantity = Math.min(wanted, available);
        if (quantity < wanted) result.missStock();
        if (quantity == 1) cart.add(product);
        if (quantity > 1) cart.add(product, quantity);
    }

    private void pay(ShoppingCart cart, Inventory stock, SaleResult result) {
        for (Product product : cart.products()) {
            int quantity = cart.quantityOf(product);
            try {
                // The batch determines the cost. The discounted selling price determines revenue.
                int cost = stock.sell(product.getCode(), quantity);
                int revenue = product.getSellingPrice() * quantity;
                result.addSale(revenue, cost, quantity, product.getDiscount() > 0);
            } catch (OutOfStockException e) {
                result.missStock();
            }
        }
    }
}
