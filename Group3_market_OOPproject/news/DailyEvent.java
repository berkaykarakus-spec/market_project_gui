package market.news;

// Stores common news details and leaves the effect of the headline to each subclass.
public abstract class DailyEvent {
    private final String headline;
    private final String detail;
    private final String target;
    protected final double factor;

    protected DailyEvent(String headline, String detail, String target, double factor) {
        this.headline = headline;
        this.detail = detail;
        this.target = target;
        this.factor = factor;
    }

    public abstract void apply(DayEffects effects);

    public String getHeadline() { return headline; }
    public String getDetail() { return detail; }
    public String getTarget() { return target; }
    public double getFactor() { return factor; }

    public String effectText() {
        long percent = Math.round((factor - 1) * 100);
        return target + " " + (percent > 0 ? "+" : "") + percent + "%";
    }
}
