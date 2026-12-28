package market.news;

import java.util.HashMap;
import java.util.Map;

// A new instance every morning resets all multipliers to their default values.
public class DayEffects {
    private final Map<String, Double> demand = new HashMap<>();
    private double visitors = 1;
    private double budget = 1;
    private double supply = 1;

    public void setDemand(String category, double factor) { demand.put(category, factor); }
    public void setVisitors(double factor) { visitors = factor; }
    public void setBudget(double factor) { budget = factor; }
    public void setSupply(double factor) { supply = factor; }

    public double demandFor(String category) {
        return demand.getOrDefault(category, 1.0);
    }

    public int visitorCount(int base) { return (int) Math.round(base * visitors); }
    public int customerBudget(int base) { return (int) Math.round(base * budget); }
    public int purchasePrice(int base) { return (int) Math.round(base * supply); }
}
