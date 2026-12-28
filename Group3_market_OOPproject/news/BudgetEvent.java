package market.news;

// Changes how much money each visitor can spend today.
public class BudgetEvent extends DailyEvent {
    public BudgetEvent(String headline, String detail, double factor) {
        super(headline, detail, "Customer budgets", factor);
    }

    @Override
    public void apply(DayEffects effects) {
        effects.setBudget(factor);
    }
}
