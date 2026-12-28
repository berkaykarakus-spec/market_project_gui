package market.gui;

import market.game.DailyReport;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.List;

/**
 * Animated Java 2D chart with grow-in transitions and interactive hover tooltips.
 */
public class WeeklyChartPanel extends JPanel {
    private List<DailyReport> reports = List.of();
    private boolean showCashLine = true;
    private double growProgress = 1.0;
    private int hoverIndex = -1;
    private Timer anim;

    private int padLeft = 60;
    private int padRight = 20;
    private int padTop = 30;
    private int padBottom = 34;

    public WeeklyChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(520, 210));

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int chartW = Math.max(40, getWidth() - padLeft - padRight);
                if (reports.isEmpty() || e.getX() < padLeft || e.getX() > padLeft + chartW) {
                    setHover(-1);
                    return;
                }
                double slotW = chartW / 7.0;
                int idx = (int) ((e.getX() - padLeft) / slotW);
                setHover(idx >= 0 && idx < reports.size() ? idx : -1);
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mouseExited(MouseEvent e) { setHover(-1); }
        });
    }

    private void setHover(int idx) {
        if (hoverIndex != idx) {
            hoverIndex = idx;
            repaint();
        }
    }

    public void setReports(List<DailyReport> reports) {
        boolean animate = reports.size() != this.reports.size() && !reports.isEmpty();
        this.reports = reports;
        if (animate) {
            replayAnimation();
        } else {
            repaint();
        }
    }

    public void replayAnimation() {
        Animator.stopQuietly(anim);
        growProgress = 0.0;
        anim = Animator.run(520, p -> {
            growProgress = Animator.easeOutCubic(p);
            repaint();
        });
    }

    public void setShowCashLine(boolean showCashLine) {
        this.showCashLine = showCashLine;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int chartW = Math.max(40, w - padLeft - padRight);
        int chartH = Math.max(40, h - padTop - padBottom);

        // Legend
        int lx = padLeft;
        lx = drawLegendItem(g2, lx, 8, Theme.PRIMARY, I18n.t("ov.chart.sales"));
        lx = drawLegendItem(g2, lx + 18, 8, Theme.ACCENT_BLUE, I18n.t("ov.chart.profit"));
        if (showCashLine) {
            drawLegendItem(g2, lx + 18, 8, Theme.WARNING, I18n.t("ov.chart.cash"));
        }

        if (reports.isEmpty()) {
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(padLeft, padTop, chartW, chartH, 10, 10);
            g2.setFont(Theme.FONT_BODY);
            g2.setColor(Theme.TEXT_MUTED);
            String msg = I18n.t("ov.chart.empty");
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, padLeft + (chartW - fm.stringWidth(msg)) / 2, padTop + chartH / 2 + 5);
            g2.dispose();
            return;
        }

        int minVal = 0;
        int maxVal = 5000;
        for (DailyReport r : reports) {
            maxVal = Math.max(maxVal, r.getRevenue());
            maxVal = Math.max(maxVal, r.getNetProfit());
            minVal = Math.min(minVal, r.getNetProfit());
            if (showCashLine) {
                maxVal = Math.max(maxVal, r.getClosingCash());
                minVal = Math.min(minVal, r.getClosingCash());
            }
        }
        maxVal = (int) Math.ceil(maxVal * 1.15 / 1000.0) * 1000;
        if (minVal < 0) {
            minVal = (int) Math.floor(minVal * 1.15 / 1000.0) * 1000;
        }
        int range = Math.max(1000, maxVal - minVal);

        // Horizontal grid lines
        int ticks = 4;
        g2.setFont(new Font(Theme.FONT_SMALL.getName(), Font.PLAIN, 11));
        for (int i = 0; i <= ticks; i++) {
            int val = minVal + (range * i) / ticks;
            int y = padTop + chartH - (int) Math.round((val - minVal) * (double) chartH / range);
            g2.setColor(val == 0 ? new Color(180, 192, 206) : new Color(236, 241, 246));
            g2.drawLine(padLeft, y, padLeft + chartW, y);
            g2.setColor(Theme.TEXT_MUTED);
            String label = String.format("%,d", val);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, padLeft - fm.stringWidth(label) - 8, y + 4);
        }

        int zeroY = padTop + chartH - (int) Math.round((0 - minVal) * (double) chartH / range);
        int slots = 7;
        double slotW = chartW / (double) slots;
        int barW = Math.max(10, Math.min(24, (int) (slotW * 0.28)));

        int[] cashX = new int[reports.size()];
        int[] cashY = new int[reports.size()];

        for (int i = 0; i < slots; i++) {
            int cx = padLeft + (int) Math.round(i * slotW + slotW / 2.0);
            if (i == hoverIndex) {
                g2.setColor(new Color(16, 148, 104, 18));
                g2.fillRoundRect(padLeft + (int) Math.round(i * slotW) + 4, padTop,
                        (int) Math.round(slotW) - 8, chartH, 8, 8);
            }

            g2.setColor(i == hoverIndex ? Theme.TEXT_PRIMARY : Theme.TEXT_SECONDARY);
            g2.setFont(i == hoverIndex ? Theme.FONT_SMALL_BOLD : Theme.FONT_SMALL);
            String dayLabel = I18n.tf("ov.day.short", i + 1);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(dayLabel, cx - fm.stringWidth(dayLabel) / 2, padTop + chartH + 20);

            if (i >= reports.size()) continue;
            DailyReport r = reports.get(i);

            // Sales bar (animated growth from zero baseline)
            int salesFullY = padTop + chartH - (int) Math.round((r.getRevenue() - minVal) * (double) chartH / range);
            int salesY = zeroY + (int) Math.round((salesFullY - zeroY) * growProgress);
            GradientPaint salesGrad = new GradientPaint(0, Math.min(salesY, zeroY), new Color(16, 185, 129),
                    0, Math.max(salesY, zeroY), Theme.PRIMARY);
            g2.setPaint(salesGrad);
            g2.fillRoundRect(cx - barW - 2, Math.min(salesY, zeroY), barW, Math.max(2, Math.abs(zeroY - salesY)), 5, 5);

            // Profit bar
            int profitFullY = padTop + chartH - (int) Math.round((r.getNetProfit() - minVal) * (double) chartH / range);
            int profitY = zeroY + (int) Math.round((profitFullY - zeroY) * growProgress);
            g2.setColor(r.getNetProfit() >= 0 ? Theme.ACCENT_BLUE : Theme.DANGER);
            g2.fillRoundRect(cx + 2, Math.min(profitY, zeroY), barW, Math.max(2, Math.abs(zeroY - profitY)), 5, 5);

            int fullCashY = padTop + chartH - (int) Math.round((r.getClosingCash() - minVal) * (double) chartH / range);
            cashX[i] = cx;
            cashY[i] = zeroY + (int) Math.round((fullCashY - zeroY) * growProgress);
        }

        if (showCashLine && !reports.isEmpty()) {
            g2.setColor(Theme.WARNING);
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 1; i < reports.size(); i++) {
                g2.drawLine(cashX[i - 1], cashY[i - 1], cashX[i], cashY[i]);
            }
            for (int i = 0; i < reports.size(); i++) {
                int rOuter = (i == hoverIndex) ? 7 : 5;
                int rInner = (i == hoverIndex) ? 4 : 3;
                g2.setColor(Color.WHITE);
                g2.fillOval(cashX[i] - rOuter, cashY[i] - rOuter, rOuter * 2, rOuter * 2);
                g2.setColor(Theme.WARNING);
                g2.fillOval(cashX[i] - rInner, cashY[i] - rInner, rInner * 2, rInner * 2);
            }
        }

        // Hover tooltip
        if (hoverIndex >= 0 && hoverIndex < reports.size()) {
            DailyReport r = reports.get(hoverIndex);
            drawTooltip(g2, cashX[hoverIndex], padTop + 10, w,
                    I18n.tf("ov.day.label", hoverIndex + 1),
                    I18n.t("ov.chart.sales") + ": " + Theme.formatMoney(r.getRevenue()),
                    I18n.t("ov.chart.profit") + ": " + Theme.formatSignedMoney(r.getNetProfit()),
                    I18n.t("ov.chart.cash") + ": " + Theme.formatMoney(r.getClosingCash()));
        }

        g2.dispose();
    }

    private void drawTooltip(Graphics2D g2, int anchorX, int y, int width,
                             String title, String l1, String l2, String l3) {
        int tw = 178;
        int th = 82;
        int tx = Math.min(width - tw - 8, Math.max(8, anchorX - tw / 2));
        g2.setColor(new Color(15, 23, 42, 235));
        g2.fillRoundRect(tx, y, tw, th, 10, 10);
        g2.setFont(Theme.FONT_SMALL_BOLD);
        g2.setColor(Color.WHITE);
        g2.drawString(title, tx + 12, y + 18);
        g2.setFont(new Font(Theme.FONT_SMALL.getName(), Font.PLAIN, 11));
        g2.setColor(new Color(167, 243, 208));
        g2.drawString(l1, tx + 12, y + 37);
        g2.setColor(new Color(191, 219, 254));
        g2.drawString(l2, tx + 12, y + 54);
        g2.setColor(new Color(253, 230, 138));
        g2.drawString(l3, tx + 12, y + 71);
    }

    private int drawLegendItem(Graphics2D g2, int x, int y, Color color, String text) {
        g2.setColor(color);
        g2.fillRoundRect(x, y, 10, 10, 3, 3);
        g2.setFont(Theme.FONT_SMALL);
        g2.setColor(Theme.TEXT_SECONDARY);
        g2.drawString(text, x + 15, y + 9);
        return x + 15 + g2.getFontMetrics().stringWidth(text);
    }
}
