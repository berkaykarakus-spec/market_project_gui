package market.customer;

import market.stock.Product;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

// Stores a quantity for each product and keeps a running total for the budget check.
public class ShoppingCart {
    private final Map<Product, Integer> items = new LinkedHashMap<>();
    private int total;
    private int units;

    // Overloading: the one-argument version calls the quantity version with one unit.
    public void add(Product product) {
        add(product, 1);
    }

    public void add(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Add at least one unit to the cart.");
        }
        items.put(product, quantityOf(product) + quantity);
        total += product.getSellingPrice() * quantity;
        units += quantity;
    }

    public int quantityOf(Product product) { return items.getOrDefault(product, 0); }
    public Set<Product> products() { return Set.copyOf(items.keySet()); }
    public int getTotal() { return total; }
    public int getUnits() { return units; }
}
