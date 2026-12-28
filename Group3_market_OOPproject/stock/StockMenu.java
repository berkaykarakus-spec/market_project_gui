package market.stock;

import market.game.ConsoleInput;
import market.game.InsufficientFundsException;
import market.game.Ledger;
import market.news.DayEffects;
import java.util.List;

// Handles price changes, one-day discounts and the three ways to order stock.
public class StockMenu {
    private final Inventory stock;
    private final List<Product> products;
    private final Ledger ledger;
    private final ConsoleInput input;

    public StockMenu(Inventory stock, ProductCatalog catalog, Ledger ledger, ConsoleInput input) {
        this.stock = stock;
        this.products = catalog.getProducts();
        this.ledger = ledger;
        this.input = input;
    }

    public void showWarnings(int day) {
        int empty = 0;
        for (Product product : products) {
            int count = stock.expiringOn(product.getCode(), day);
            if (count > 0) {
                System.out.println("Expiry alert: " + product.getName() + " (" + count + " units) must be sold today.");
            }
            if (stock.available(product.getCode()) == 0) empty++;
        }
        if (empty > 0) {
            System.out.println("Products out of stock: " + empty + "/" + products.size()
                    + ". Choose 2 then 4 to restock.");
        }
    }

    public void show(int day, DayEffects effects) {
        while (true) {
            printProducts(day, effects);
            System.out.println("1 Change price    2 Daily discount    3 Order one product");
            System.out.println("4 Restock to target    5 Bulk order (all products)    0 Back");
            int choice = input.number("Choice", 0, 5);
            if (choice == 0) return;

            try {
                switch (choice) {
                    case 1: changePrice(selectProduct()); break;
                    case 2: discount(selectProduct()); break;
                    case 3: order(selectProduct(), day, effects); break;
                    case 4: orderAll(day, effects, true); break;
                    case 5: orderAll(day, effects, false); break;
                }
            } catch (InvalidPriceException | InsufficientFundsException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void printProducts(int day, DayEffects effects) {
        System.out.println("\nSTOCK  /  DAY " + day + "    Cash: " + ledger.getCash() + " TL");
        System.out.println("No  Product       Cost  Price  Off %   Qty   Exp");
        int number = 1;
        for (Product p : products) {
            String code = p.getCode();
            int expiry = stock.nextExpiry(code);
            System.out.printf("%2d  %-12s  %4d  %5d  %5d  %4d  %4s%n",
                    number++, p.getName(), effects.purchasePrice(p.getUnitCost()),
                    p.getSellingPrice(), p.getDiscount(), stock.available(code), expiry == 0 ? "-" : expiry);
        }
        System.out.println("Exp = earliest last day of sale. Qty = units in stock.");
        System.out.println("Cost = today's wholesale price. Price = what customers pay.");
    }

    private Product selectProduct() {
        int number = input.number("Product number", 1, products.size());
        Product p = products.get(number - 1);
        System.out.println(p.getName() + " / " + p.getCategory() + " / Shelf life: " + p.getShelfLife() + " days");
        return p;
    }

    private void changePrice(Product p) {
        int price = input.number("Price before discount (1-999 TL)", 0, 999);
        p.setPrice(price);
        System.out.println("Selling price: " + p.getSellingPrice() + " TL.");
    }

    private void discount(Product p) {
        int percent = input.number("Discount percentage (0 to cancel, maximum 90)", 0, 90);
        p.setDailyDiscount(percent);
        System.out.println("Today's selling price: " + p.getSellingPrice() + " TL.");
    }

    private void order(Product p, int day, DayEffects effects) {
        int amount = input.number("Units to order (0 to go back)", 0, 500);
        if (amount == 0) return;
        int unitCost = effects.purchasePrice(p.getUnitCost());
        int total = amount * unitCost;
        if (input.confirm("Pay " + total + " TL?")) {
            ledger.payForStock(total);
            stock.addBatch(p.getCode(), amount, unitCost, day + p.getShelfLife() - 1);
            System.out.println("Stock added.");
        }
    }

    private void orderAll(int day, DayEffects effects, boolean fillToTarget) {
        String prompt = fillToTarget ? "Target quantity per product" : "How many units of each product?";
        int amount = input.number(prompt + " (0 to go back)", 0, 100);
        if (amount == 0) return;

        // Calculate the full cost before payment so an unaffordable order changes no stock.
        int units = 0;
        int total = 0;
        for (Product p : products) {
            int quantity = orderQuantity(p, amount, fillToTarget);
            units += quantity;
            total += quantity * effects.purchasePrice(p.getUnitCost());
        }

        if (units == 0) {
            System.out.println("No order needed.");
            return;
        }
        if (!input.confirm("Order " + units + " units for " + total + " TL?")) return;
        ledger.payForStock(total);
        for (Product p : products) {
            int quantity = orderQuantity(p, amount, fillToTarget);
            if (quantity > 0) {
                int unitCost = effects.purchasePrice(p.getUnitCost());
                stock.addBatch(p.getCode(), quantity, unitCost, day + p.getShelfLife() - 1);
            }
        }
        System.out.println(units + " units added to stock.");
    }

    // With 12 units left, a target of 20 adds 8. A bulk order of 20 adds 20.
    private int orderQuantity(Product product, int amount, boolean fillToTarget) {
        if (!fillToTarget) return amount;
        int missing = amount - stock.available(product.getCode());
        return Math.max(0, missing);
    }
}
