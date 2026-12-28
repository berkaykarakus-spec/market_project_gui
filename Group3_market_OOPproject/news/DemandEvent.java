package market.news;

// Changes interest in one category without changing its prices.
public class DemandEvent extends DailyEvent {
    private final String category;

    public DemandEvent(String headline, String detail, String category, double factor) {
        super(headline, detail, "Demand for " + category, factor);
        this.category = category;
    }

    @Override
    public void apply(DayEffects effects) {
        effects.setDemand(category, factor);
    }
}
