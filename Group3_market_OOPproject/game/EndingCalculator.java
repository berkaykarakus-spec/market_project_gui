package market.game;

public class EndingCalculator {
    public String determineEnding(int finalCash) {
        if (finalCash <= 0) return "BANKRUPTCY - The store has closed.";
        if (finalCash < 20000) return "TOUGH WEEK - You finished below your starting balance.";
        if (finalCash < 30000) return "LOCAL SHOPKEEPER - You kept your starting capital intact.";
        if (finalCash < 40000) return "SUCCESSFUL ENTREPRENEUR - A second store is within reach.";
        if (finalCash < 45000) return "MARKET LEADER - Your store is a neighborhood favorite.";
        return "RETAIL TYCOON - You are ready to open a chain of stores.";
    }
}
