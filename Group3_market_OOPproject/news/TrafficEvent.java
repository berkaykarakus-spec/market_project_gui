package market.news;

// Changes the number of visitors before checkout starts.
public class TrafficEvent extends DailyEvent {
    public TrafficEvent(String headline, String detail, double factor) {
        super(headline, detail, "Visitor count", factor);
    }

    @Override
    public void apply(DayEffects effects) {
        effects.setVisitors(factor);
    }
}
