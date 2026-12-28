package market.news;

// Changes the cost of new orders. Previous deliveries keep their original costs.
public class SupplyEvent extends DailyEvent {
    public SupplyEvent(String headline, String detail, double factor) {
        super(headline, detail, "Wholesale prices", factor);
    }

    @Override
    public void apply(DayEffects effects) {
        effects.setSupply(factor);
    }
}
