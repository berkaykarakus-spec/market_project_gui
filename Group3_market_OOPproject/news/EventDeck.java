package market.news;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// Shuffles ten events once and draws them in order so headlines do not repeat.
public class EventDeck {
    private final List<DailyEvent> events = new ArrayList<>();
    private int nextIndex;

    public EventDeck(Random random) {
        events.add(new DemandEvent("Heatwave hits town",
                "It is 40 degrees outside. Shoppers are looking for cold drinks.", "Drinks", 1.8));
        events.add(new DemandEvent("Derby night",
                "Fans are stocking up on chips and chocolate for the match.", "Snacks", 1.75));
        events.add(new DemandEvent("Seafront fun run",
                "The fruit stand near the finish line closed early.", "Fruit", 1.9));
        events.add(new DemandEvent("Neighborhood breakfast",
                "Neighbors are setting a long table. Milk and cheese are in demand.", "Dairy", 1.6));
        events.add(new TrafficEvent("Street festival opens",
                "The route to the concert passes right by the store.", 1.45));
        events.add(new TrafficEvent("Heavy rain warning",
                "The bus stops are empty. Most residents are staying home.", 0.7));
        events.add(new BudgetEvent("Payday arrives",
                "Shoppers have more money to spend this morning.", 1.4));
        events.add(new BudgetEvent("End-of-month savings",
                "Households are trimming their shopping lists.", 0.75));
        events.add(new SupplyEvent("Wholesale clearance sale",
                "The supplier is clearing space. New orders cost less today.", 0.75));
        events.add(new SupplyEvent("Delivery fees rise",
                "The higher rates apply only to orders placed today.", 1.25));

        // The same seed and player decisions produce a repeatable sequence.
        Collections.shuffle(events, random);
    }

    public DailyEvent nextEvent() {
        return events.get(nextIndex++);
    }
}
