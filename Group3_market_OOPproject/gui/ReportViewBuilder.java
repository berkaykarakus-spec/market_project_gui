package market.gui;

import market.game.DailyReport;
import market.news.DailyEvent;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Reusable bilingual rich view of a single day's report.
 */
public final class ReportViewBuilder {
    private ReportViewBuilder() {
    }

    public static JComponent build(int day, DailyReport report, DailyEvent event,
                                   List<String> reviews, String newspaperText) {
        JPanel root = new JPanel();
        root.setOpaque(false);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));

        if (event != null) {
            Theme.CardPanel newsStrip = new Theme.CardPanel(Theme.NEWS_PAPER_BG, Theme.NEWS_BORDER, 12, Theme.NEWS_ACCENT, true);
            newsStrip.setLayout(new BorderLayout(12, 0));
            newsStrip.setAlignmentX(Component.LEFT_ALIGNMENT);
            newsStrip.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
            JLabel h = new JLabel(I18n.tf("rep.headline", day, I18n.headline(event.getHeadline())));
            h.setFont(Theme.FONT_BODY_BOLD);
            h.setForeground(new Color(68, 52, 26));
            Theme.BadgeLabel eff = new Theme.BadgeLabel(I18n.effectText(event), Theme.WARNING_SOFT, Theme.WARNING);
            newsStrip.add(h, BorderLayout.CENTER);
            newsStrip.add(eff, BorderLayout.EAST);
            root.add(newsStrip);
            root.add(Box.createVerticalStrut(12));
        }

        // KPI Row
        JPanel metrics = new JPanel(new GridLayout(1, 5, 10, 0));
        metrics.setOpaque(false);
        metrics.setAlignmentX(Component.LEFT_ALIGNMENT);
        metrics.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        metrics.add(miniCard(I18n.t("rep.visitors"), String.valueOf(report.getVisitors()),
                I18n.tf("rep.buyers", report.getBuyers()), Theme.TEXT_PRIMARY));
        metrics.add(miniCard(I18n.t("rep.units"), String.valueOf(report.getUnits()),
                I18n.tf("rep.disc", report.getDiscountedSales()), Theme.TEXT_PRIMARY));
        metrics.add(miniCard(I18n.t("rep.sat"), report.getSatisfaction() + "%",
                report.getQueueComplaints() == 0 ? I18n.t("rep.qbonus") : I18n.tf("rep.qleft", report.getQueueComplaints()),
                report.getSatisfaction() >= 80 ? Theme.PRIMARY : (report.getSatisfaction() >= 60 ? Theme.WARNING : Theme.DANGER)));
        metrics.add(miniCard(I18n.t("rep.clean"), report.getCleanliness() + "%",
                I18n.t("rep.clean.sub"), report.getCleanliness() >= 80 ? Theme.PRIMARY : Theme.WARNING));
        int compTotal = report.getStockComplaints() + report.getPriceComplaints();
        metrics.add(miniCard(I18n.t("rep.comp"), String.valueOf(compTotal),
                I18n.tf("rep.comp.sub", report.getStockComplaints(), report.getPriceComplaints()),
                compTotal > 0 ? Theme.WARNING : Theme.PRIMARY));

        root.add(metrics);
        root.add(Box.createVerticalStrut(12));

        // Financial breakdown
        JPanel financeRow = new JPanel(new GridLayout(1, 2, 12, 0));
        financeRow.setOpaque(false);
        financeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        financeRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));

        financeRow.add(buildLedgerCard(I18n.t("rep.pnl"),
                new String[]{I18n.t("rep.l.rev"), I18n.t("rep.l.cogs"), I18n.t("rep.l.waste"),
                        I18n.t("rep.l.wages"), I18n.t("rep.l.fixed")},
                new int[]{report.getRevenue(), -report.getCostOfGoods(), -report.getWasteCost(),
                        -report.getWages(), -report.getFixedCosts()},
                I18n.t("rep.l.net"), report.getNetProfit()));

        financeRow.add(buildLedgerCard(I18n.t("rep.cf"),
                new String[]{I18n.t("rep.l.open"), I18n.t("rep.l.purch"), I18n.t("rep.l.rev"),
                        I18n.t("rep.l.wf")},
                new int[]{report.getOpeningCash(), -report.getPurchases(), report.getRevenue(),
                        -report.getWages() - report.getFixedCosts()},
                I18n.t("rep.l.close"), report.getClosingCash()));

        root.add(financeRow);
        root.add(Box.createVerticalStrut(12));

        // Reviews + Expiry alerts
        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 12, 0));
        bottomRow.setOpaque(false);
        bottomRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottomRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 198));

        bottomRow.add(buildReviewsCard(reviews));
        bottomRow.add(buildExpiryCard(report.getExpiryWarnings()));

        root.add(bottomRow);
        root.add(Box.createVerticalStrut(10));

        // Optional Printable.format() collapsible text
        JPanel rawWrapper = new JPanel(new BorderLayout(0, 6));
        rawWrapper.setOpaque(false);
        rawWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        JToggleButton toggle = new JToggleButton(I18n.t("rep.raw"));
        toggle.setFont(Theme.FONT_SMALL_BOLD);
        toggle.setForeground(Theme.TEXT_SECONDARY);
        toggle.setFocusPainted(false);
        toggle.setHorizontalAlignment(SwingConstants.LEFT);

        JTextArea rawArea = new JTextArea();
        rawArea.setEditable(false);
        rawArea.setFont(Theme.FONT_MONO);
        rawArea.setBackground(Theme.SUBTLE_BG);
        rawArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        rawArea.setText((newspaperText != null ? newspaperText.trim() + "\n\n" : "")
                + "DAILY REPORT / DAY " + day + " of " + GameSession.TOTAL_DAYS + "\n"
                + report.format());
        JScrollPane rawScroll = new JScrollPane(rawArea);
        rawScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        rawScroll.setPreferredSize(new Dimension(0, 220));
        rawScroll.setVisible(false);

        toggle.addActionListener(e -> {
            rawScroll.setVisible(toggle.isSelected());
            rawWrapper.revalidate();
            root.revalidate();
        });
        rawWrapper.add(toggle, BorderLayout.NORTH);
        rawWrapper.add(rawScroll, BorderLayout.CENTER);
        root.add(rawWrapper);

        return root;
    }

    private static JPanel miniCard(String title, String value, String sub, Color valueColor) {
        Theme.CardPanel card = new Theme.CardPanel(Color.WHITE, Theme.BORDER, 13, valueColor, true);
        card.setBorder(new EmptyBorder(12, 12, 10, 12));
        card.setLayout(new BorderLayout(0, 3));

        JLabel t = new JLabel(title);
        t.setFont(new Font(Theme.FONT_SMALL_BOLD.getName(), Font.BOLD, 10));
        t.setForeground(Theme.TEXT_MUTED);

        JLabel v = new JLabel(value);
        v.setFont(new Font(Theme.FONT_KPI.getName(), Font.BOLD, 19));
        v.setForeground(valueColor);

        JLabel s = new JLabel(sub);
        s.setFont(new Font(Theme.FONT_SMALL.getName(), Font.PLAIN, 11));
        s.setForeground(Theme.TEXT_SECONDARY);

        card.add(t, BorderLayout.NORTH);
        card.add(v, BorderLayout.CENTER);
        card.add(s, BorderLayout.SOUTH);
        return card;
    }

    private static JPanel buildLedgerCard(String title, String[] labels, int[] values,
                                          String totalLabel, int totalValue) {
        Theme.CardPanel card = new Theme.CardPanel();
        card.setLayout(new BorderLayout(0, 10));
        card.add(Theme.sectionLabel(title), BorderLayout.NORTH);

        JPanel rows = new JPanel();
        rows.setOpaque(false);
        rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));

        for (int i = 0; i < labels.length; i++) {
            JPanel r = new JPanel(new BorderLayout());
            r.setOpaque(false);
            r.setBorder(new EmptyBorder(3, 0, 3, 0));
            JLabel l = new JLabel(labels[i]);
            l.setFont(Theme.FONT_BODY);
            l.setForeground(Theme.TEXT_SECONDARY);
            JLabel v = new JLabel(Theme.formatMoney(values[i]));
            v.setFont(Theme.FONT_BODY_BOLD);
            v.setForeground(values[i] < 0 ? Theme.DANGER : Theme.TEXT_PRIMARY);
            r.add(l, BorderLayout.WEST);
            r.add(v, BorderLayout.EAST);
            rows.add(r);
        }

        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER);
        rows.add(Box.createVerticalStrut(6));
        rows.add(sep);
        rows.add(Box.createVerticalStrut(6));

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        JLabel tl = new JLabel(totalLabel);
        tl.setFont(Theme.FONT_BODY_BOLD);
        tl.setForeground(Theme.TEXT_PRIMARY);
        JLabel tv = new JLabel(Theme.formatMoney(totalValue));
        tv.setFont(new Font(Theme.FONT_HEADING.getName(), Font.BOLD, 16));
        tv.setForeground(totalValue >= 0 ? Theme.PRIMARY : Theme.DANGER);
        totalRow.add(tl, BorderLayout.WEST);
        totalRow.add(tv, BorderLayout.EAST);
        rows.add(totalRow);

        card.add(rows, BorderLayout.CENTER);
        return card;
    }

    private static JPanel buildReviewsCard(List<String> reviews) {
        Theme.CardPanel card = new Theme.CardPanel();
        card.setLayout(new BorderLayout(0, 8));
        card.add(Theme.sectionLabel(I18n.t("rep.reviews")), BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        if (reviews == null || reviews.isEmpty()) {
            list.add(Theme.mutedLabel(I18n.t("rep.reviews.none")));
        } else {
            for (String comment : reviews) {
                String rating = "";
                String text = comment;
                if (comment.startsWith("[") && comment.contains("] ")) {
                    int idx = comment.indexOf("] ");
                    rating = comment.substring(1, idx);
                    text = comment.substring(idx + 2);
                }
                text = I18n.reviewMessage(text);
                Color bg = rating.startsWith("5") || rating.startsWith("4") ? Theme.PRIMARY_SOFT
                        : (rating.startsWith("3") ? Theme.WARNING_SOFT : Theme.DANGER_SOFT);
                Color fg = rating.startsWith("5") || rating.startsWith("4") ? Theme.PRIMARY
                        : (rating.startsWith("3") ? Theme.WARNING : Theme.DANGER);

                JPanel item = new JPanel(new BorderLayout(8, 0));
                item.setOpaque(false);
                item.setBorder(new EmptyBorder(3, 0, 3, 0));
                item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
                if (!rating.isEmpty()) {
                    item.add(new Theme.BadgeLabel(rating, bg, fg), BorderLayout.WEST);
                }
                JLabel msg = new JLabel("<html>" + text + "</html>");
                msg.setFont(Theme.FONT_SMALL);
                msg.setForeground(Theme.TEXT_PRIMARY);
                item.add(msg, BorderLayout.CENTER);
                list.add(item);
            }
        }

        card.add(list, BorderLayout.CENTER);
        return card;
    }

    private static JPanel buildExpiryCard(String expiryWarnings) {
        Theme.CardPanel card = new Theme.CardPanel();
        card.setLayout(new BorderLayout(0, 8));
        card.add(Theme.sectionLabel(I18n.t("rep.expiry")), BorderLayout.NORTH);

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(Theme.FONT_MONO);
        area.setForeground(Theme.TEXT_PRIMARY);
        area.setBackground(Theme.SUBTLE_BG);
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
        area.setText(I18n.formatExpiryWarnings(expiryWarnings));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }
}
