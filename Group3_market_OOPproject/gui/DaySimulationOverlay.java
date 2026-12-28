package market.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Translucent glass overlay displayed briefly while simulating a trading day.
 */
public class DaySimulationOverlay extends JComponent {
    private double progress = 0.0;
    private double angle = 0.0;
    private int dayNumber = 1;
    private Timer anim;

    public DaySimulationOverlay() {
        setOpaque(false);
        setVisible(false);
    }

    public void play(int day, Runnable onComplete) {
        this.dayNumber = day;
        this.progress = 0.0;
        this.angle = 0.0;
        setVisible(true);
        Animator.stopQuietly(anim);
        anim = Animator.run(680, p -> {
            progress = Animator.easeInOutQuad(p);
            angle = p * 540.0;
            repaint();
        }, () -> {
            setVisible(false);
            if (onComplete != null) onComplete.run();
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Backdrop fade
        float alpha = (float) Math.min(1.0, progress * 3.0);
        g2.setColor(new Color(15, 23, 42, Math.round(135 * alpha)));
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Center card
        int cw = 360;
        int ch = 178;
        int cx = (getWidth() - cw) / 2;
        int cy = (getHeight() - ch) / 2;

        g2.setColor(new Color(15, 23, 42, 45));
        g2.fill(new RoundRectangle2D.Double(cx, cy + 8, cw, ch, 20, 20));
        g2.setColor(Color.WHITE);
        g2.fill(new RoundRectangle2D.Double(cx, cy, cw, ch, 20, 20));

        // Animated ring spinner
        int rx = cx + (cw - 44) / 2;
        int ry = cy + 24;
        g2.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(226, 232, 240));
        g2.drawOval(rx, ry, 44, 44);
        g2.setColor(Theme.PRIMARY);
        g2.draw(new Arc2D.Double(rx, ry, 44, 44, -angle, 110, Arc2D.OPEN));

        // Title
        g2.setFont(Theme.FONT_HEADING);
        g2.setColor(Theme.TEXT_PRIMARY);
        String title = I18n.tf("sim.title", dayNumber);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(title, cx + (cw - fm.stringWidth(title)) / 2, cy + 94);

        // Stage message
        String stage = progress < 0.34 ? I18n.t("sim.step1")
                : (progress < 0.72 ? I18n.t("sim.step2") : I18n.t("sim.step3"));
        g2.setFont(Theme.FONT_SMALL);
        g2.setColor(Theme.TEXT_SECONDARY);
        fm = g2.getFontMetrics();
        g2.drawString(stage, cx + (cw - fm.stringWidth(stage)) / 2, cy + 118);

        // Progress bar
        int bx = cx + 38;
        int by = cy + 136;
        int bw = cw - 76;
        g2.setColor(new Color(226, 232, 240));
        g2.fillRoundRect(bx, by, bw, 8, 8, 8);
        int fill = (int) Math.round(bw * progress);
        if (fill > 2) {
            GradientPaint gp = new GradientPaint(bx, by, Theme.PRIMARY, bx + fill, by, new Color(45, 212, 191));
            g2.setPaint(gp);
            g2.fillRoundRect(bx, by, fill, 8, 8, 8);
        }

        g2.dispose();
    }
}
