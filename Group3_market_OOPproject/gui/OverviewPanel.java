package market.gui;

import market.news.DailyEvent;
import market.staff.Cashier;
import market.staff.Cleaner;
import market.stock.Product;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Modern animated morning dashboard showing KPIs, today's newspaper, alerts, and weekly trend.
 */
public class OverviewPanel extends JPanel {
    private final GameSession session;
    private final Runnable goToStock;
    private final Runnable goToStaff;
    private final Runnable openStoreAction;

    private final JLabel newsTitleLabel = new JLabel();
    private final JLabel issueLabel = new JLabel();
    private final JLabel headlineLabel = new JLabel();
    private final JLabel detailLabel = new JLabel();
    private final JLabel todayTagLabel = new JLabel();
    private final Theme.BadgeLabel effectBadge = new Theme.BadgeLabel("", Theme.PRIMARY_SOFT, Theme.PRIMARY);

    private final JLabel alertsTitleLabel = new JLabel();
    private final Theme.RoundedButton fixBtn = new Theme.RoundedButton(
            "", Theme.SUBTLE_BG, new Color(230, 238, 246), Theme.TEXT_PRIMARY, Theme.BORDER, 8);

    private final JLabel chartTitleLabel = new JLabel();
    private final JLabel chartSubLabel = new JLabel();
    private final Theme.RoundedButton staffBtn = new Theme.RoundedButton(
            "", Theme.SUBTLE_BG, new Color(230, 238, 246), Theme.TEXT_PRIMARY, Theme.BORDER, 10);
    private final Theme.RoundedButton stockBtn = new Theme.RoundedButton(
            "", Theme.SUBTLE_BG, new Color(230, 238, 246), Theme.TEXT_PRIMARY, Theme.BORDER, 10);
    private final Theme.RoundedButton openStoreBtn = new Theme.RoundedButton(
            "", Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.WHITE);

    private final Theme.MetricCard cashCard = new Theme.MetricCard("", "20,000 TL", "", Theme.PRIMARY);
    private final Theme.MetricCard profitCard = new Theme.MetricCard("", "0 TL", "", Theme.ACCENT_BLUE);
    private final Theme.MetricCard staffCard = new Theme.MetricCard("", "1 cashier", "", Theme.WARNING);
    private final Theme.MetricCard stockCard = new Theme.MetricCard("", "288 units", "", new Color(99, 102, 241));

    private final JPanel warningsBody = new JPanel();
    private final WeeklyChartPanel chartPanel = new WeeklyChartPanel();

    public OverviewPanel(GameSession session, Runnable goToStock, Runnable goToStaff, Runnable openStoreAction) {
        this.session = session;
        this.goToStock = goToStock;
        this.goToStaff = goToStaff;
        this.openStoreAction = openStoreAction;

        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        setBorder(new EmptyBorder(2, 0, 0, 0));

        JPanel topContent = new JPanel();
        topContent.setOpaque(false);
        topContent.setLayout(new BoxLayout(topContent, BoxLayout.Y_AXIS));

        // KPI Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(cashCard);
        kpiRow.add(profitCard);
        kpiRow.add(staffCard);
        kpiRow.add(stockCard);
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        topContent.add(kpiRow);
        topContent.add(Box.createVerticalStrut(16));

        // Newspaper + Alerts
        JPanel midRow = new JPanel(new GridBagLayout());
        midRow.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        gbc.gridx = 0;
        gbc.weightx = 0.62;
        gbc.insets = new Insets(0, 0, 0, 14);
        midRow.add(buildNewspaperCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.38;
        gbc.insets = new Insets(0, 0, 0, 0);
        midRow.add(buildAlertsCard(), gbc);
        midRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 218));
        topContent.add(midRow);

        add(topContent, BorderLayout.NORTH);

        // Chart + Quick actions
        Theme.CardPanel chartCard = new Theme.CardPanel();
        chartCard.setLayout(new BorderLayout(0, 10));

        JPanel chartHeader = new JPanel(new BorderLayout());
        chartHeader.setOpaque(false);
        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);
        chartTitleLabel.setFont(Theme.FONT_HEADING);
        chartTitleLabel.setForeground(Theme.TEXT_PRIMARY);
        chartSubLabel.setFont(Theme.FONT_SMALL);
        chartSubLabel.setForeground(Theme.TEXT_SECONDARY);
        titleStack.add(chartTitleLabel);
        titleStack.add(chartSubLabel);
        chartHeader.add(titleStack, BorderLayout.WEST);

        JPanel quickActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        quickActions.setOpaque(false);
        staffBtn.addActionListener(e -> this.goToStaff.run());
        stockBtn.addActionListener(e -> this.goToStock.run());
        openStoreBtn.addActionListener(e -> this.openStoreAction.run());
        quickActions.add(staffBtn);
        quickActions.add(stockBtn);
        quickActions.add(openStoreBtn);
        chartHeader.add(quickActions, BorderLayout.EAST);

        chartCard.add(chartHeader, BorderLayout.NORTH);
        chartCard.add(chartPanel, BorderLayout.CENTER);
        add(chartCard, BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildNewspaperCard() {
        Theme.CardPanel paper = new Theme.CardPanel(Theme.NEWS_PAPER_BG, Theme.NEWS_BORDER, 16, Theme.NEWS_ACCENT, true);
        paper.setLayout(new BorderLayout(0, 10));

        JPanel masthead = new JPanel(new BorderLayout());
        masthead.setOpaque(false);
        masthead.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.NEWS_BORDER),
                new EmptyBorder(0, 0, 8, 0)));

        newsTitleLabel.setFont(new Font("Georgia", Font.BOLD, 15));
        newsTitleLabel.setForeground(new Color(68, 52, 26));
        issueLabel.setFont(Theme.FONT_SMALL_BOLD);
        issueLabel.setForeground(new Color(128, 106, 68));
        masthead.add(newsTitleLabel, BorderLayout.WEST);
        masthead.add(issueLabel, BorderLayout.EAST);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        headlineLabel.setFont(new Font("Georgia", Font.BOLD, 22));
        headlineLabel.setForeground(new Color(38, 30, 18));
        headlineLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        detailLabel.setFont(Theme.FONT_BODY);
        detailLabel.setForeground(new Color(86, 72, 48));
        detailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        todayTagLabel.setFont(Theme.FONT_SMALL_BOLD);
        todayTagLabel.setForeground(new Color(110, 92, 60));
        badgeRow.add(todayTagLabel);
        badgeRow.add(Box.createHorizontalStrut(8));
        badgeRow.add(effectBadge);

        body.add(Box.createVerticalStrut(4));
        body.add(headlineLabel);
        body.add(Box.createVerticalStrut(8));
        body.add(detailLabel);
        body.add(Box.createVerticalGlue());
        body.add(Box.createVerticalStrut(12));
        body.add(badgeRow);

        paper.add(masthead, BorderLayout.NORTH);
        paper.add(body, BorderLayout.CENTER);
        return paper;
    }

    private JPanel buildAlertsCard() {
        Theme.CardPanel card = new Theme.CardPanel();
        card.setLayout(new BorderLayout(0, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        alertsTitleLabel.setFont(Theme.FONT_HEADING);
        alertsTitleLabel.setForeground(Theme.TEXT_PRIMARY);
        header.add(alertsTitleLabel, BorderLayout.WEST);

        fixBtn.setFont(Theme.FONT_SMALL_BOLD);
        fixBtn.setBorder(new EmptyBorder(5, 11, 5, 11));
        fixBtn.addActionListener(e -> goToStock.run());
        header.add(fixBtn, BorderLayout.EAST);

        warningsBody.setOpaque(false);
        warningsBody.setLayout(new BoxLayout(warningsBody, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(warningsBody);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    public void replayChart() {
        chartPanel.replayAnimation();
    }

    public void refresh() {
        int day = session.getCurrentDay();
        boolean finished = session.isFinished();

        // Localized headers
        newsTitleLabel.setText(I18n.t("ov.news.title"));
        todayTagLabel.setText(I18n.t("ov.news.effect"));
        alertsTitleLabel.setText(I18n.t("ov.alerts.title"));
        fixBtn.setText(I18n.t("ov.alerts.btn"));
        chartTitleLabel.setText(I18n.t("ov.chart.title"));
        chartSubLabel.setText(I18n.t("ov.chart.sub"));
        staffBtn.setText(I18n.t("ov.quick.staff"));
        stockBtn.setText(I18n.t("ov.quick.stock"));

        // KPIs (animated money counters!)
        cashCard.setTitle(I18n.t("ov.kpi.cash"));
        int cash = session.getCash();
        cashCard.updateAnimatedMoney(cash, false,
                I18n.tf("ov.kpi.cash.sub", GameSession.FIXED_COST),
                cash < 5000 ? Theme.DANGER : Theme.TEXT_PRIMARY);
        cashCard.setAccentBar(cash < 5000 ? Theme.DANGER : Theme.PRIMARY);

        profitCard.setTitle(I18n.t("ov.kpi.profit"));
        int profit = session.getWeeklyNetProfit();
        int done = session.getReports().size();
        profitCard.updateAnimatedMoney(profit, true,
                I18n.tf("ov.kpi.profit.sub", done, GameSession.TOTAL_DAYS),
                profit > 0 ? Theme.PRIMARY : (profit < 0 ? Theme.DANGER : Theme.TEXT_PRIMARY));
        profitCard.setAccentBar(profit >= 0 ? Theme.ACCENT_BLUE : Theme.DANGER);

        staffCard.setTitle(I18n.t("ov.kpi.queue"));
        int cashiers = session.getStaff().cashierCount();
        int sampleLost = Cashier.customersLost(70, cashiers);
        int cleaners = session.getStaff().cleanerCount();
        int sampleClean = Cleaner.cleanliness(70, cleaners);
        String cLabel = cashiers == 1 ? I18n.t("ov.kpi.cashier.one") : I18n.tf("ov.kpi.cashier.many", cashiers);
        String cSub = sampleLost == 0 ? I18n.tf("ov.kpi.queue.nowait", sampleClean)
                : I18n.tf("ov.kpi.queue.wait", sampleLost, sampleClean);
        staffCard.update(cLabel, cSub, sampleLost == 0 ? Theme.PRIMARY : Theme.WARNING);
        staffCard.setAccentBar(sampleLost == 0 ? Theme.PRIMARY : Theme.WARNING);

        stockCard.setTitle(I18n.t("ov.kpi.inv"));
        int outCount = session.getOutOfStockCount();
        int totalUnits = session.getTotalInventoryUnits();
        int totalProd = session.getProducts().size();
        stockCard.update(I18n.tf("ov.kpi.units", totalUnits),
                outCount == 0 ? I18n.tf("ov.kpi.inv.all", totalProd)
                        : I18n.tf("ov.kpi.inv.out", outCount, totalProd),
                outCount > 0 ? Theme.DANGER : Theme.TEXT_PRIMARY);
        stockCard.setAccentBar(outCount > 0 ? Theme.DANGER : new Color(99, 102, 241));

        // Newspaper
        DailyEvent event = session.getCurrentEvent();
        int issueDay = finished ? GameSession.TOTAL_DAYS : day;
        issueLabel.setText(I18n.tf("ov.news.issue", issueDay, GameSession.TOTAL_DAYS));
        headlineLabel.setText("<html>" + escapeHtml(I18n.headline(event.getHeadline())) + "</html>");
        detailLabel.setText("<html>" + escapeHtml(I18n.detail(event.getDetail())) + "</html>");

        boolean good = isPositiveEffect(event);
        effectBadge.updateStyle(I18n.effectText(event),
                good ? Theme.PRIMARY_SOFT : Theme.WARNING_SOFT,
                good ? Theme.PRIMARY : Theme.WARNING);

        // Alerts
        warningsBody.removeAll();
        if (finished) {
            addAlertRow(I18n.t("ov.alerts.done.t"), I18n.t("ov.alerts.done.d"),
                    Theme.PRIMARY_SOFT, Theme.PRIMARY);
        } else {
            int empty = session.getOutOfStockCount();
            if (empty > 0) {
                addAlertRow(I18n.tf("ov.alerts.out.t", empty, totalProd),
                        I18n.t("ov.alerts.out.d"), Theme.DANGER_SOFT, Theme.DANGER);
            }
            boolean hasExp = false;
            for (Product p : session.getProducts()) {
                int count = session.getStock().expiringOn(p.getCode(), day);
                if (count > 0) {
                    hasExp = true;
                    addAlertRow(I18n.t("ov.alerts.exp.t"),
                            I18n.tf("ov.alerts.exp.d", I18n.product(p.getName()), count),
                            Theme.WARNING_SOFT, Theme.WARNING);
                }
            }
            if (empty == 0 && !hasExp) {
                addAlertRow(I18n.t("ov.alerts.ok.t"), I18n.t("ov.alerts.ok.d"),
                        Theme.PRIMARY_SOFT, Theme.PRIMARY);
            }
        }
        warningsBody.revalidate();
        warningsBody.repaint();

        chartPanel.setReports(session.getReports());
        openStoreBtn.setEnabled(!finished);
        openStoreBtn.setText(finished ? I18n.t("header.open.done") : I18n.tf("header.open", day));
    }

    private void addAlertRow(String title, String text, Color bg, Color accent) {
        JPanel row = new JPanel(new BorderLayout(0, 2));
        row.setBackground(bg);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                new EmptyBorder(7, 11, 7, 10)));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JLabel t = new JLabel(title);
        t.setFont(Theme.FONT_SMALL_BOLD);
        t.setForeground(accent);
        JLabel d = new JLabel("<html>" + escapeHtml(text) + "</html>");
        d.setFont(Theme.FONT_SMALL);
        d.setForeground(Theme.TEXT_PRIMARY);
        row.add(t, BorderLayout.NORTH);
        row.add(d, BorderLayout.CENTER);

        warningsBody.add(row);
        warningsBody.add(Box.createVerticalStrut(7));
    }

    private boolean isPositiveEffect(DailyEvent event) {
        String target = event.getTarget().toLowerCase();
        if (target.contains("wholesale")) {
            return event.getFactor() <= 1.0;
        }
        return event.getFactor() >= 1.0;
    }

    private String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
