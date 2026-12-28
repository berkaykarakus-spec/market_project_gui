package market.stock;

// Holds the regular price and daily discount separately so the discount can expire.
public final class Product {
    private final String code;
    private final String name;
    private final String category;
    private final int unitCost;
    private final int referencePrice;
    private final int shelfLife;

    private int price;
    private int discount;

    public Product(String code, String name, String category, int unitCost,
                   int referencePrice, int shelfLife) {
        this.code = code;
        this.name = name;
        this.category = category;
        this.unitCost = unitCost;
        this.referencePrice = referencePrice;
        this.shelfLife = shelfLife;
        setPrice(referencePrice);
    }

    // Encapsulation: all price changes pass through this validation.
    public void setPrice(int price) {
        if (price < 1 || price > 999) {
            throw new InvalidPriceException();
        }
        this.price = price;
    }

    public void setDailyDiscount(int percent) {
        if (percent < 0 || percent > 90) {
            throw new IllegalArgumentException("Discount must be between 0% and 90%.");
        }
        discount = percent;
    }

    // Round once to whole lira and keep the selling price at least 1 TL.
    public int getSellingPrice() {
        int discounted = (int) Math.round(price * (100 - discount) / 100.0);
        return Math.max(1, discounted);
    }

    public void clearDailyDiscount() {
        discount = 0;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getUnitCost() { return unitCost; }
    public int getReferencePrice() { return referencePrice; }
    public int getShelfLife() { return shelfLife; }
    public int getPrice() { return price; }
    public int getDiscount() { return discount; }
}
