package market.gui;

import market.customer.Checkout;
import market.customer.SaleResult;
import market.game.DailyReport;
import market.game.EndingCalculator;
import market.game.Ledger;
import market.news.DailyEvent;
import market.news.DayEffects;
import market.news.EventDeck;
import market.news.Newspaper;
import market.news.ReviewGenerator;
import market.staff.Cashier;
import market.staff.Cleaner;
import market.staff.Employee;
import market.staff.StaffManager;
import market.stock.Inventory;
import market.stock.Product;
import market.stock.ProductCatalog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Coordinates the seven-day simulation for the GUI using the exact same rules
 * and domain objects as {@link market.game.GameEngine}.
 */
public class GameSession {
    public static final int TOTAL_DAYS = 7;
    public static final int STARTING_CASH = 20000;
    public static final int STARTING_STOCK_PER_PRODUCT = 18;
    public static final int FIXED_COST = 350;

    private ProductCatalog catalog;
    private Inventory stock;
    private StaffManager staff;
    private Ledger ledger;
    private Checkout checkout;
    private ReviewGenerator reviewGenerator;
    private Random random;
    private EventDeck deck;
    private EndingCalculator endingCalculator;

    private final List<DailyReport> reports = new ArrayList<>();
    private final List<DailyEvent> events = new ArrayList<>();
    private final List<List<String>> dailyReviews = new ArrayList<>();
    private final List<String> formattedNewspapers = new ArrayList<>();

    private int currentDay;
    private DailyEvent currentEvent;
    private DayEffects currentEffects;
    private boolean finished;
    private Long currentSeed;

    public GameSession() {
        startNewGame(null);
    }

    public void startNewGame(Long seed) {
        this.currentSeed = seed;
        random = (seed == null) ? new Random() : new Random(seed);
        catalog = new ProductCatalog();
        stock = new Inventory();
        staff = new StaffManager();
        ledger = new Ledger(STARTING_CASH);
        checkout = new Checkout();
        reviewGenerator = new ReviewGenerator();
        deck = new EventDeck(random);
        endingCalculator = new EndingCalculator();

        reports.clear();
        events.clear();
        dailyReviews.clear();
        formattedNewspapers.clear();

        for (Product p : catalog.getProducts()) {
            stock.addBatch(p.getCode(), STARTING_STOCK_PER_PRODUCT, p.getUnitCost(), p.getShelfLife());
        }

        currentDay = 1;
        finished = false;
        beginMorning();
    }

    private void beginMorning() {
        ledger.beginDay();
        currentEvent = deck.nextEvent();
        currentEffects = new DayEffects();
        currentEvent.apply(currentEffects);
        events.add(currentEvent);
        formattedNewspapers.add(new Newspaper(currentDay, currentEvent).format());
    }

    public DayResult openStoreAndRunDay() {
        if (finished) {
            throw new IllegalStateException("The seven-day simulation has already ended.");
        }

        int dayPlayed = currentDay;
        List<SaleResult> visits = checkout.simulateDay(
                stock, catalog, currentEffects, staff.cashierCount(), random);
        for (SaleResult visit : visits) {
            ledger.recordSale(visit);
        }

        // Customers can buy an item on its last day. Only unsold units become waste.
        int waste = stock.discardExpired(dayPlayed);
        DailyReport report = ledger.closeDay(FIXED_COST, waste, staff.dailyWages(), staff.cleanerCount());
        report.saveExpiryWarnings(dayPlayed, stock, catalog);
        List<String> comments = new ArrayList<>(reviewGenerator.generate(report, random));

        reports.add(report);
        dailyReviews.add(comments);
        catalog.clearDiscounts();

        boolean isFinal = (dayPlayed >= TOTAL_DAYS);
        if (isFinal) {
            finished = true;
        } else {
            currentDay++;
            beginMorning();
        }
        return new DayResult(dayPlayed, report, comments, isFinal);
    }

    public int orderProduct(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        int unitCost = currentEffects.purchasePrice(product.getUnitCost());
        int total = quantity * unitCost;
        ledger.payForStock(total);
        stock.addBatch(product.getCode(), quantity, unitCost, currentDay + product.getShelfLife() - 1);
        return total;
    }

    public OrderPreview previewBulkOrder(int amount, boolean fillToTarget) {
        int totalUnits = 0;
        int totalCost = 0;
        for (Product p : catalog.getProducts()) {
            int qty = orderQuantityFor(p, amount, fillToTarget);
            totalUnits += qty;
            totalCost += qty * currentEffects.purchasePrice(p.getUnitCost());
        }
        return new OrderPreview(totalUnits, totalCost);
    }

    public OrderPreview placeBulkOrder(int amount, boolean fillToTarget) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        OrderPreview preview = previewBulkOrder(amount, fillToTarget);
        if (preview.totalUnits == 0) {
            return preview;
        }
        ledger.payForStock(preview.totalCost);
        for (Product p : catalog.getProducts()) {
            int qty = orderQuantityFor(p, amount, fillToTarget);
            if (qty > 0) {
                int unitCost = currentEffects.purchasePrice(p.getUnitCost());
                stock.addBatch(p.getCode(), qty, unitCost, currentDay + p.getShelfLife() - 1);
            }
        }
        return preview;
    }

    private int orderQuantityFor(Product product, int amount, boolean fillToTarget) {
        if (!fillToTarget) return amount;
        return Math.max(0, amount - stock.available(product.getCode()));
    }

    public void hireCashier(String name) {
        staff.hire(new Cashier(validateName(name)));
    }

    public void hireCleaner(String name) {
        staff.hire(new Cleaner(validateName(name)));
    }

    private String validateName(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty() || trimmed.length() > 12) {
            throw new IllegalArgumentException("Name must be between 1 and 12 characters.");
        }
        return trimmed;
    }

    public void dismissEmployee(Employee employee) {
        staff.fire(employee);
    }

    public List<String> getExpiringTodayWarnings() {
        List<String> warnings = new ArrayList<>();
        for (Product p : catalog.getProducts()) {
            int count = stock.expiringOn(p.getCode(), currentDay);
            if (count > 0) {
                warnings.add(p.getName() + " (" + count + " units) must be sold today.");
            }
        }
        return warnings;
    }

    public int getOutOfStockCount() {
        int empty = 0;
        for (Product p : catalog.getProducts()) {
            if (stock.available(p.getCode()) == 0) empty++;
        }
        return empty;
    }

    public int getTotalInventoryUnits() {
        int total = 0;
        for (Product p : catalog.getProducts()) {
            total += stock.available(p.getCode());
        }
        return total;
    }

    public int getWeeklyNetProfit() {
        int sum = 0;
        for (DailyReport r : reports) sum += r.getNetProfit();
        return sum;
    }

    public int getTotalSalesRevenue() {
        int sum = 0;
        for (DailyReport r : reports) sum += r.getRevenue();
        return sum;
    }

    public int getTotalWasteCost() {
        int sum = 0;
        for (DailyReport r : reports) sum += r.getWasteCost();
        return sum;
    }

    public String getEndingText() {
        return endingCalculator.determineEnding(ledger.getCash());
    }

    public List<Product> getProducts() { return catalog.getProducts(); }
    public Inventory getStock() { return stock; }
    public StaffManager getStaff() { return staff; }
    public int getCash() { return ledger.getCash(); }
    public int getCurrentDay() { return currentDay; }
    public DailyEvent getCurrentEvent() { return currentEvent; }
    public DayEffects getCurrentEffects() { return currentEffects; }
    public boolean isFinished() { return finished; }
    public Long getCurrentSeed() { return currentSeed; }
    public List<DailyReport> getReports() { return Collections.unmodifiableList(reports); }
    public List<DailyEvent> getEvents() { return Collections.unmodifiableList(events); }
    public List<List<String>> getDailyReviews() { return Collections.unmodifiableList(dailyReviews); }
    public String getNewspaperText(int dayIndex) { return formattedNewspapers.get(dayIndex); }

    public record OrderPreview(int totalUnits, int totalCost) { }

    public record DayResult(int day, DailyReport report, List<String> reviews, boolean finalDay) { }
}
