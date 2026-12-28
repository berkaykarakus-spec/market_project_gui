package market.gui;

import market.game.DailyReport;
import market.news.DailyEvent;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Bilingual historical report browser.
 */
public class ReportsPanel extends JPanel {
    private final GameSession session;
    private final JLabel selectLabel = new JLabel();
    private final JComboBox<String> daySelector = new JComboBox<>();
    private final JPanel contentHolder = new JPanel(new BorderLayout());
    private boolean updatingSelector;

    public ReportsPanel(GameSession session) {
        this.session = session;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        selectLabel.setFont(Theme.FONT_BODY_BOLD);
        selectLabel.setForeground(Theme.TEXT_SECONDARY);
        daySelector.setFont(Theme.FONT_BODY);
        daySelector.setPreferredSize(new Dimension(235, 34));
        daySelector.addActionListener(e -> {
            if (!updatingSelector) showSelectedDay();
        });
        left.add(selectLabel);
        left.add(daySelector);
        top.add(left, BorderLayout.WEST);

        add(top, BorderLayout.NORTH);

        contentHolder.setOpaque(false);
        JScrollPane scroll = new JScrollPane(contentHolder);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        selectLabel.setText(I18n.t("rep.select"));
        List<DailyReport> reports = session.getReports();
        updatingSelector = true;
        int prev = daySelector.getSelectedIndex();
        daySelector.removeAllItems();
        for (int i = 0; i < reports.size(); i++) {
            DailyReport r = reports.get(i);
            daySelector.addItem(I18n.tf("ov.day.label", i + 1)
                    + "  (" + Theme.formatSignedMoney(r.getNetProfit()) + ")");
        }
        if (!reports.isEmpty()) {
            int idx = (prev >= 0 && prev < reports.size()) ? prev : reports.size() - 1;
            daySelector.setSelectedIndex(idx);
        }
        updatingSelector = false;
        showSelectedDay();
    }

    public void selectDay(int dayNumber) {
        int idx = dayNumber - 1;
        if (idx >= 0 && idx < daySelector.getItemCount()) {
            daySelector.setSelectedIndex(idx);
        }
    }

    private void showSelectedDay() {
        contentHolder.removeAll();
        List<DailyReport> reports = session.getReports();
        int idx = daySelector.getSelectedIndex();
        if (reports.isEmpty() || idx < 0 || idx >= reports.size()) {
            Theme.CardPanel empty = new Theme.CardPanel();
            empty.setLayout(new GridBagLayout());
            JLabel msg = new JLabel(I18n.t("rep.empty"));
            msg.setFont(Theme.FONT_BODY);
            msg.setForeground(Theme.TEXT_MUTED);
            empty.add(msg);
            contentHolder.add(empty, BorderLayout.NORTH);
        } else {
            DailyEvent event = session.getEvents().get(idx);
            List<String> reviews = session.getDailyReviews().get(idx);
            String newspaper = session.getNewspaperText(idx);
            JComponent view = ReportViewBuilder.build(idx + 1, reports.get(idx), event, reviews, newspaper);
            JPanel padded = new JPanel(new BorderLayout());
            padded.setOpaque(false);
            padded.setBorder(new EmptyBorder(0, 0, 12, 8));
            padded.add(view, BorderLayout.NORTH);
            contentHolder.add(padded, BorderLayout.NORTH);
        }
        contentHolder.revalidate();
        contentHolder.repaint();
    }
}
