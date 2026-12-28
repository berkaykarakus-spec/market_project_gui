package market.gui;

import market.game.DailyReport;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

/**
 * Bilingual animated end-of-week summary dialog.
 */
public class WeeklySummaryDialog extends JDialog {
    public WeeklySummaryDialog(Frame owner, GameSession session, Runnable onPlayAgain, Runnable onViewReports) {
        super(owner, I18n.t("sum.title"), true);
        setSize(860, 690);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Theme.APP_BG);
        root.setBorder(new EmptyBorder(20, 22, 18, 22));

        String endingFull = I18n.ending(session.getEndingText());
        int finalCash = session.getCash();
        Color bannerBg = finalCash >= 30000 ? Theme.PRIMARY
                : (finalCash >= 20000 ? Theme.ACCENT_BLUE : Theme.DANGER);

        Theme.CardPanel banner = new Theme.CardPanel(bannerBg, bannerBg, 16, null, true);
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));
        banner.setBorder(new EmptyBorder(18, 22, 18, 22));
        JLabel kicker = new JLabel(I18n.t("sum.kicker"));
        kicker.setFont(Theme.FONT_SMALL_BOLD);
        kicker.setForeground(new Color(225, 244, 238));
        JLabel endTitle = new JLabel("<html>" + endingFull + "</html>");
        endTitle.setFont(new Font(Theme.FONT_TITLE.getName(), Font.BOLD, 22));
        endTitle.setForeground(Color.WHITE);
        banner.add(kicker);
        banner.add(Box.createVerticalStrut(6));
        banner.add(endTitle);
        root.add(banner, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        JPanel kpis = new JPanel(new GridLayout(1, 4, 12, 0));
        kpis.setOpaque(false);
        kpis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        Theme.MetricCard cashCard = new Theme.MetricCard(I18n.t("sum.cash"),
                Theme.formatMoney(finalCash), I18n.t("sum.cash.sub"),
                finalCash >= 20000 ? Theme.PRIMARY : Theme.DANGER);
        cashCard.update(Theme.formatMoney(finalCash), I18n.t("sum.cash.sub"),
                finalCash >= 20000 ? Theme.PRIMARY : Theme.DANGER);

        int netProfit = session.getWeeklyNetProfit();
        Theme.MetricCard profitCard = new Theme.MetricCard(I18n.t("sum.profit"),
                Theme.formatSignedMoney(netProfit), I18n.t("sum.profit.sub"),
                netProfit >= 0 ? Theme.PRIMARY : Theme.DANGER);
        profitCard.update(Theme.formatSignedMoney(netProfit), I18n.t("sum.profit.sub"),
                netProfit >= 0 ? Theme.PRIMARY : Theme.DANGER);

        kpis.add(cashCard);
        kpis.add(profitCard);
        kpis.add(new Theme.MetricCard(I18n.t("sum.sales"),
                Theme.formatMoney(session.getTotalSalesRevenue()), I18n.t("sum.sales.sub"), Theme.ACCENT_BLUE));
        kpis.add(new Theme.MetricCard(I18n.t("sum.waste"),
                Theme.formatMoney(session.getTotalWasteCost()), I18n.t("sum.waste.sub"), Theme.WARNING));

        body.add(kpis);
        body.add(Box.createVerticalStrut(14));

        // 7-day breakdown table
        Theme.CardPanel tableCard = new Theme.CardPanel();
        tableCard.setLayout(new BorderLayout(0, 8));
        tableCard.add(Theme.sectionLabel(I18n.t("sum.breakdown")), BorderLayout.NORTH);
        List<DailyReport> reports = session.getReports();
        JTable table = new JTable(new SummaryTableModel(reports));
        Theme.styleTable(table);
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(c == 0 ? SwingConstants.CENTER : SwingConstants.RIGHT);
                if (!sel) {
                    comp.setBackground(r % 2 == 0 ? Color.WHITE : new Color(250, 252, 254));
                    if (c == 3) {
                        int p = reports.get(r).getNetProfit();
                        comp.setForeground(p >= 0 ? Theme.PRIMARY : Theme.DANGER);
                    } else {
                        comp.setForeground(Theme.TEXT_PRIMARY);
                    }
                }
                setFont(c == 0 || c == 4 ? Theme.FONT_BODY_BOLD : Theme.FONT_BODY);
                return comp;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        JScrollPane scroll = Theme.wrapTable(table);
        scroll.setPreferredSize(new Dimension(0, 185));
        tableCard.add(scroll, BorderLayout.CENTER);
        tableCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        body.add(tableCard);
        body.add(Box.createVerticalStrut(14));

        // Animated chart
        Theme.CardPanel chartCard = new Theme.CardPanel();
        chartCard.setLayout(new BorderLayout());
        WeeklyChartPanel chart = new WeeklyChartPanel();
        chart.setReports(reports);
        chart.setPreferredSize(new Dimension(0, 178));
        chartCard.add(chart, BorderLayout.CENTER);
        body.add(chartCard);

        root.add(body, BorderLayout.CENTER);

        // Actions
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        Theme.RoundedButton viewReportsBtn = new Theme.RoundedButton(
                I18n.t("sum.btn.reports"), Theme.CARD_BG, Theme.SUBTLE_BG, Theme.TEXT_PRIMARY, Theme.BORDER, 10);
        viewReportsBtn.addActionListener(e -> {
            dispose();
            onViewReports.run();
        });
        Theme.RoundedButton playAgainBtn = new Theme.RoundedButton(
                I18n.t("sum.btn.playagain"), Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.WHITE);
        playAgainBtn.addActionListener(e -> {
            dispose();
            onPlayAgain.run();
        });
        Theme.RoundedButton closeBtn = new Theme.RoundedButton(
                I18n.t("sum.btn.close"), Theme.SUBTLE_BG, new Color(228, 236, 244), Theme.TEXT_PRIMARY, Theme.BORDER, 10);
        closeBtn.addActionListener(e -> dispose());

        footer.add(viewReportsBtn);
        footer.add(closeBtn);
        footer.add(playAgainBtn);
        root.add(footer, BorderLayout.SOUTH);

        add(root, BorderLayout.CENTER);
    }

    private static class SummaryTableModel extends AbstractTableModel {
        private final List<DailyReport> reports;

        SummaryTableModel(List<DailyReport> reports) { this.reports = reports; }

        @Override public int getRowCount() { return reports.size(); }
        @Override public int getColumnCount() { return 5; }

        @Override
        public String getColumnName(int col) {
            return switch (col) {
                case 0 -> I18n.t("sum.col.day");
                case 1 -> I18n.t("sum.col.sales");
                case 2 -> I18n.t("sum.col.waste");
                case 3 -> I18n.t("sum.col.profit");
                case 4 -> I18n.t("sum.col.cash");
                default -> "";
            };
        }

        @Override
        public Object getValueAt(int row, int col) {
            DailyReport r = reports.get(row);
            return switch (col) {
                case 0 -> I18n.tf("ov.day.label", row + 1);
                case 1 -> Theme.formatMoney(r.getRevenue());
                case 2 -> Theme.formatMoney(r.getWasteCost());
                case 3 -> Theme.formatSignedMoney(r.getNetProfit());
                case 4 -> Theme.formatMoney(r.getClosingCash());
                default -> "";
            };
        }
    }
}
