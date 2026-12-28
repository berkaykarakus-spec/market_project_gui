package market.game;

import market.customer.Checkout;
import market.customer.SaleResult;
import market.news.DailyEvent;
import market.news.DayEffects;
import market.news.EventDeck;
import market.news.Newspaper;
import market.news.ReviewGenerator;
import market.staff.StaffManager;
import market.staff.StaffMenu;
import market.stock.Inventory;
import market.stock.Product;
import market.stock.ProductCatalog;
import market.stock.StockMenu;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Runs the seven-day loop and coordinates stock, staff, sales and reports.
public class GameEngine {
    private static final int DAYS = 7;
    private static final int STARTING_CASH = 20000;
    private static final int FIXED_COST = 350;

    private final ProductCatalog catalog = new ProductCatalog();
    private final Inventory stock = new Inventory();
    private final StaffManager staff = new StaffManager();
    private final Ledger ledger = new Ledger(STARTING_CASH);
    private final Checkout checkout = new Checkout();
    private final ReviewGenerator reviews = new ReviewGenerator();
    private final List<DailyReport> reports = new ArrayList<>();

    private final Random random;
    private final ConsoleInput input;
    private final EventDeck deck;
    private final StaffMenu staffMenu;
    private final StockMenu stockMenu;

    public GameEngine(ConsoleInput input, Random random) {
        this.input = input;
        this.random = random;
        deck = new EventDeck(random);
        staffMenu = new StaffMenu(staff, input);
        stockMenu = new StockMenu(stock, catalog, ledger, input);
    }

    public void play() {
        startMarket();

        // Each iteration is one morning of decisions followed by automatic trading.
        for (int day = 1; day <= DAYS; day++) {
            ledger.beginDay();
            DayEffects effects = showNews(day);
            stockMenu.showWarnings(day);
            if (!prepareMarket(day, effects)) return;
            runDay(day, effects);
        }
        showFinal();
    }

    private void startMarket() {
        System.out.println("=======================================================");
        System.out.println("            S E V E N   D A Y S   M A R K E T");
        System.out.println("=======================================================");
        System.out.println("Finish day seven with as much cash as possible.");
        System.out.println("You start with 20,000 TL and 18 units of each product.");
        System.out.println("Read the paper, manage staff and check stock each morning.");
        System.out.println("Once you open, sales run automatically. Daily overhead: 350 TL.");
        System.out.println("Stock menu: 4 fills to a target. 5 adds units to every product.");

        for (Product p : catalog.getProducts()) {
            stock.addBatch(p.getCode(), 18, p.getUnitCost(), p.getShelfLife());
        }
    }

    private DayEffects showNews(int day) {
        DailyEvent event = deck.nextEvent();
        DayEffects effects = new DayEffects();
        // Polymorphism: the event type decides which multiplier to change.
        event.apply(effects);
        print(new Newspaper(day, event));
        return effects;
    }

    private boolean prepareMarket(int day, DayEffects effects) {
        while (true) {
            System.out.printf("%nDAY %d/%d    Cash: %d TL    Daily wages: %d TL%n",
                    day, DAYS, ledger.getCash(), staff.dailyWages());
            System.out.println("1 Staff    2 Stock and prices    3 Open store");
            System.out.println("0 Exit");
            int choice = input.number("Menu", 0, 3);
            if (choice == 0 && input.confirm("Quit without saving?")) return false;
            if (choice == 1) staffMenu.show();
            if (choice == 2) stockMenu.show(day, effects);
            if (choice == 3) return true;
        }
    }

    private void runDay(int day, DayEffects effects) {
        List<SaleResult> visits = checkout.simulateDay(stock, catalog, effects, staff.cashierCount(), random);
        for (SaleResult visit : visits) {
            ledger.recordSale(visit);
        }

        // Customers can buy an item on its last day. Only unsold units become waste.
        int waste = stock.discardExpired(day);
        DailyReport report = ledger.closeDay(FIXED_COST, waste, staff.dailyWages(), staff.cleanerCount());
        report.saveExpiryWarnings(day, stock, catalog);
        reports.add(report);
        catalog.clearDiscounts();

        showReport(day, report);
    }

    private void showReport(int day, DailyReport report) {
        System.out.println("\nDAILY REPORT   /   DAY " + day + " of 7");
        print(report);
        System.out.println("CUSTOMER REVIEWS");
        for (String comment : reviews.generate(report, random)) {
            System.out.println("  " + comment);
        }
    }

    // Newspaper and DailyReport both implement Printable.
    private void print(Printable item) {
        System.out.println(item.format());
    }

    private void showFinal() {
        System.out.println("\n================ WEEKLY SUMMARY ================");
        System.out.println("Day     Sales     Waste    Net profit      Cash");
        int totalProfit = 0;
        for (int i = 0; i < reports.size(); i++) {
            DailyReport report = reports.get(i);
            totalProfit += report.getNetProfit();
            System.out.printf("%3d %9d %9d %13d %9d%n", i + 1, report.getRevenue(),
                    report.getWasteCost(), report.getNetProfit(), report.getClosingCash());
        }
        System.out.println("Weekly net profit: " + totalProfit + " TL");
        System.out.println("Final cash: " + ledger.getCash() + " TL");
        EndingCalculator ending = new EndingCalculator();
        System.out.println("ENDING: " + ending.determineEnding(ledger.getCash()));
    }
}
