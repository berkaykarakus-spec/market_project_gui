package market.staff;

// Every two visitors cost one cleanliness point. Each cleaner adds twenty points.
public class Cleaner extends Employee {
    public Cleaner(String name) {
        super(name, "Cleaner");
    }

    public static int cleanliness(int visitors, int cleaners) {
        int score = 100 - visitors / 2 + cleaners * 20;
        if (score > 100) return 100;
        if (score < 0) return 0;
        return score;
    }

    @Override
    public int calculatePay() {
        return 400;
    }
}
