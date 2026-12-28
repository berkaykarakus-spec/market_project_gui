package market.staff;

// Each cashier reduces the share of visitors who leave by ten percentage points.
public class Cashier extends Employee {
    public Cashier(String name) {
        super(name, "Cashier");
    }

    public static int customersLost(int visitors, int cashiers) {
        // Four cashiers serve everyone. A fifth still costs money but cannot reduce waiting further.
        if (cashiers >= 4) return 0;

        int lostPercent = 40 - 10 * cashiers;
        return (int) Math.round(visitors * lostPercent / 100.0);
    }

    @Override
    public int calculatePay() {
        return 600;
    }
}
