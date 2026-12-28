package market.stock;

import java.util.ArrayList;
import java.util.List;

// Lists the 16 products. Each entry has a code, name, category, cost, price and shelf life.
public class ProductCatalog {
    private final List<Product> products = new ArrayList<>();

    public ProductCatalog() {
        products.add(new Product("SU", "Water", "Drinks", 5, 12, 30));
        products.add(new Product("KO", "Cola", "Drinks", 24, 42, 20));
        products.add(new Product("MS", "Fruit juice", "Drinks", 17, 32, 8));
        products.add(new Product("ST", "Milk", "Dairy", 20, 35, 3));
        products.add(new Product("YG", "Yogurt", "Dairy", 30, 52, 4));
        products.add(new Product("PY", "Cheese", "Dairy", 55, 90, 6));
        products.add(new Product("EK", "Bread", "Staples", 8, 15, 1));
        products.add(new Product("YM", "Eggs", "Staples", 46, 75, 7));
        products.add(new Product("MK", "Pasta", "Staples", 16, 29, 30));
        products.add(new Product("PR", "Rice", "Staples", 44, 76, 30));
        products.add(new Product("CP", "Chips", "Snacks", 19, 36, 15));
        products.add(new Product("CK", "Chocolate", "Snacks", 15, 30, 12));
        products.add(new Product("BS", "Biscuits", "Snacks", 10, 22, 10));
        products.add(new Product("EL", "Apple", "Fruit", 12, 24, 3));
        products.add(new Product("MZ", "Banana", "Fruit", 18, 32, 2));
        products.add(new Product("DN", "Ice cream", "Frozen food", 21, 40, 10));
    }

    public List<Product> getProducts() {
        return List.copyOf(products);
    }

    public void clearDiscounts() {
        for (Product product : products) {
            product.clearDailyDiscount();
        }
    }
}
