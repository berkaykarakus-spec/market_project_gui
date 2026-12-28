package market.news;

import market.game.Printable;

// Formats the headline and its effect without applying that effect a second time.
public class Newspaper implements Printable {
    private final int day;
    private final DailyEvent event;

    public Newspaper(int day, DailyEvent event) {
        this.day = day;
        this.event = event;
    }

    @Override
    public String format() {
        return "\n====================================================================\n"
                + "  THE NEIGHBORHOOD POST                               ISSUE 0" + day + " / 07\n"
                + "--------------------------------------------------------------------\n"
                + "  " + event.getHeadline() + "\n"
                + "  " + event.getDetail() + "\n\n"
                + "  TODAY   " + event.effectText() + "\n"
                + "====================================================================";
    }
}
