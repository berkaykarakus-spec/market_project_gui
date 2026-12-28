package market.news;

import market.game.DailyReport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// Selects comments from actual visit outcomes, including shortages and queue losses.
public class ReviewGenerator {
    public List<String> generate(DailyReport report, Random random) {
        List<String> reviews = new ArrayList<>();
        if (report.getVisitors() == 0) return reviews;

        if (report.getStockComplaints() > 0) {
            reviews.add("[2/5] Some items on my list were out of stock.");
        }
        if (report.getPriceComplaints() > 0) {
            reviews.add("[2/5] I put a few things back after seeing the prices.");
        }
        if (report.getDiscountedSales() > 0) {
            reviews.add("[5/5] Glad I caught today's sale!");
        }
        if (report.getBuyers() > 0 && report.getStockComplaints() == 0) {
            reviews.add("[5/5] I found everything on my list.");
        }
        Collections.shuffle(reviews, random);
        // Keep the checkout review first so the effect of staffing is always visible.
        reviews.add(0, checkoutReview(report));
        int count = Math.min(4, Math.min(report.getVisitors(), reviews.size()));
        return reviews.subList(0, count);
    }

    private String checkoutReview(DailyReport report) {
        double lostPercent = 100.0 * report.getQueueComplaints() / report.getVisitors();
        if (lostPercent == 0) return "[5/5] No wait at checkout. Great service!";
        if (lostPercent <= 15) return "[4/5] There was a short line, but it moved quickly.";
        if (lostPercent <= 25) return "[3/5] I had to wait a while at checkout.";
        return "[1/5] The line was too long. I left without buying anything.";
    }
}
