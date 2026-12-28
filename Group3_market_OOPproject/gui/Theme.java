package market.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.function.Consumer;

/**
 * Modern visual system with subtle elevation shadows, smooth hover color transitions,
 * animated KPI counters, animated progress bar, language toggle pill, and fade/slide page transitions.
 */
public final class Theme {
    // Refined modern slate + emerald palette
    public static final Color SIDEBAR_BG = new Color(15, 29, 44);
    public static final Color SIDEBAR_TOP = new Color(19, 38, 57);
    public static final Color SIDEBAR_HOVER = new Color(28, 50, 72);
    public static final Color SIDEBAR_ACTIVE = new Color(16, 163, 114);
    public static final Color SIDEBAR_TEXT = new Color(226, 234, 243);
    public static final Color SIDEBAR_MUTED = new Color(135, 156, 178);

    public static final Color APP_BG = new Color(241, 245, 249);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER = new Color(220, 227, 236);
    public static final Color SUBTLE_BG = new Color(248, 250, 252);

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105);
    public static final Color TEXT_MUTED = new Color(148, 163, 184);

    public static final Color PRIMARY = new Color(16, 148, 104);
    public static final Color PRIMARY_HOVER = new Color(12, 122, 86);
    public static final Color PRIMARY_SOFT = new Color(226, 248, 239);

    public static final Color ACCENT_BLUE = new Color(37, 99, 235);
    public static final Color ACCENT_BLUE_SOFT = new Color(235, 242, 255);

    public static final Color WARNING = new Color(217, 119, 6);
    public static final Color WARNING_SOFT = new Color(254, 243, 199);

    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color DANGER_SOFT = new Color(254, 226, 226);

    public static final Color NEWS_PAPER_BG = new Color(255, 252, 243);
    public static final Color NEWS_BORDER = new Color(232, 214, 172);
    public static final Color NEWS_ACCENT = new Color(180, 120, 24);

    // Typography
    private static final String FONT_FAMILY = chooseFontFamily();

    public static final Font FONT_DISPLAY = new Font(FONT_FAMILY, Font.BOLD, 28);
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 21);
    public static final Font FONT_HEADING = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_KPI = new Font(FONT_FAMILY, Font.BOLD, 23);
    public static final Font FONT_MONO = new Font(Font.MONOSPACED, Font.PLAIN, 12);

    private Theme() {
    }

    private static String chooseFontFamily() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        String[] available = ge.getAvailableFontFamilyNames();
        String[] preferred = {"Segoe UI Variable", "Segoe UI", "Inter", "SF Pro Text", "Arial", "SansSerif"};
        for (String name : preferred) {
            for (String existing : available) {
                if (existing.equalsIgnoreCase(name)) {
                    return existing;
                }
            }
        }
        return Font.SANS_SERIF;
    }

    public static String formatMoney(int value) {
        return String.format("%,d TL", value);
    }

    public static String formatSignedMoney(int value) {
        if (value > 0) return String.format("+%,d TL", value);
        if (value < 0) return String.format("%,d TL", value);
        return "0 TL";
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(32);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(236, 241, 246));
        table.setSelectionBackground(new Color(224, 246, 236));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setBorder(BorderFactory.createEmptyBorder());

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_SMALL_BOLD);
        header.setBackground(SUBTLE_BG);
        header.setForeground(TEXT_SECONDARY);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        if (header.getDefaultRenderer() instanceof DefaultTableCellRenderer r) {
            r.setHorizontalAlignment(SwingConstants.LEFT);
            r.setBorder(new EmptyBorder(0, 10, 0, 10));
        }
    }

    public static JScrollPane wrapTable(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    public static JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_HEADING);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL);
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    /**
     * Elevated card with soft shadow, rounded corners, and optional top accent stripe.
     */
    public static class CardPanel extends JPanel {
        private final Color bgColor;
        private final Color borderColor;
        private final int arc;
        private Color accentBar;
        private final boolean shadow;

        public CardPanel() {
            this(CARD_BG, BORDER, 16, null, true);
        }

        public CardPanel(Color bgColor, Color borderColor, int arc) {
            this(bgColor, borderColor, arc, null, true);
        }

        public CardPanel(Color bgColor, Color borderColor, int arc, Color accentBar, boolean shadow) {
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            this.arc = arc;
            this.accentBar = accentBar;
            this.shadow = shadow;
            setOpaque(false);
            setBorder(new EmptyBorder(16, 18, 18, 18));
        }

        public void setAccentBar(Color color) {
            this.accentBar = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double insetBottom = shadow ? 3.0 : 1.0;
            double insetSide = shadow ? 1.5 : 0.5;
            double cw = getWidth() - insetSide * 2;
            double ch = getHeight() - insetBottom - 0.5;

            if (shadow) {
                g2.setColor(new Color(15, 23, 42, 10));
                g2.fill(new RoundRectangle2D.Double(insetSide, 2.5, cw, ch, arc, arc));
                g2.setColor(new Color(15, 23, 42, 6));
                g2.fill(new RoundRectangle2D.Double(insetSide - 0.5, 3.5, cw + 1, ch, arc + 1, arc + 1));
            }

            Shape shape = new RoundRectangle2D.Double(insetSide, 0.5, cw, ch, arc, arc);
            g2.setColor(bgColor);
            g2.fill(shape);

            if (accentBar != null) {
                Shape oldClip = g2.getClip();
                g2.setClip(shape);
                g2.setColor(accentBar);
                g2.fillRect((int) insetSide, 0, (int) Math.ceil(cw) + 2, 4);
                g2.setClip(oldClip);
            }

            g2.setColor(borderColor);
            g2.draw(shape);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Button with smooth interpolated hover and press color transitions.
     */
    public static class RoundedButton extends JButton {
        private Color baseColor;
        private Color hoverColor;
        private Color strokeColor;
        private final int arc;
        private double hoverProgress = 0.0;
        private Timer anim;

        public RoundedButton(String text, Color baseColor, Color hoverColor, Color fgColor) {
            this(text, baseColor, hoverColor, fgColor, null, 11);
        }

        public RoundedButton(String text, Color baseColor, Color hoverColor, Color fgColor,
                             Color strokeColor, int arc) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            this.strokeColor = strokeColor;
            this.arc = arc;
            setForeground(fgColor);
            setFont(FONT_BODY_BOLD);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 16, 9, 16));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { animateHover(1.0); }
                @Override public void mouseExited(MouseEvent e) { animateHover(0.0); }
                @Override public void mousePressed(MouseEvent e) { repaint(); }
                @Override public void mouseReleased(MouseEvent e) { repaint(); }
            });
        }

        private void animateHover(double target) {
            Animator.stopQuietly(anim);
            double start = hoverProgress;
            anim = Animator.run(130, p -> {
                hoverProgress = start + (target - start) * Animator.easeOutCubic(p);
                repaint();
            });
        }

        public void setPalette(Color base, Color hover, Color fg, Color stroke) {
            this.baseColor = base;
            this.hoverColor = hover;
            this.strokeColor = stroke;
            setForeground(fg);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill;
            if (!isEnabled()) {
                fill = new Color(214, 222, 232);
            } else if (getModel().isPressed()) {
                fill = hoverColor.darker();
            } else {
                fill = Animator.lerpColor(baseColor, hoverColor, hoverProgress);
            }
            Shape shape = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.5, getHeight() - 1.5, arc, arc);
            g2.setColor(fill);
            g2.fill(shape);
            if (strokeColor != null && isEnabled()) {
                g2.setColor(strokeColor);
                g2.draw(shape);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class BadgeLabel extends JLabel {
        private Color bg;

        public BadgeLabel(String text, Color bg, Color fg) {
            super(text);
            this.bg = bg;
            setForeground(fg);
            setFont(FONT_SMALL_BOLD);
            setOpaque(false);
            setBorder(new EmptyBorder(4, 11, 4, 11));
        }

        public void updateStyle(String text, Color bg, Color fg) {
            setText(text);
            this.bg = bg;
            setForeground(fg);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * KPI Card with optional top accent stripe and smooth numeric count-up animation.
     */
    public static class MetricCard extends CardPanel {
        private final JLabel titleLabel;
        private final JLabel valueLabel;
        private final JLabel subLabel;
        private int lastNumericValue;
        private boolean hasNumeric;
        private Timer countAnim;

        public MetricCard(String title, String value, String subtitle) {
            this(title, value, subtitle, null);
        }

        public MetricCard(String title, String value, String subtitle, Color accent) {
            super(CARD_BG, BORDER, 16, accent, true);
            setLayout(new BorderLayout(0, 5));
            titleLabel = new JLabel(title);
            titleLabel.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
            titleLabel.setForeground(TEXT_MUTED);

            valueLabel = new JLabel(value);
            valueLabel.setFont(FONT_KPI);
            valueLabel.setForeground(TEXT_PRIMARY);

            subLabel = new JLabel(subtitle);
            subLabel.setFont(FONT_SMALL);
            subLabel.setForeground(TEXT_SECONDARY);

            add(titleLabel, BorderLayout.NORTH);
            add(valueLabel, BorderLayout.CENTER);
            add(subLabel, BorderLayout.SOUTH);
        }

        public void setTitle(String title) {
            titleLabel.setText(title);
        }

        public void update(String value, String subtitle, Color valueColor) {
            Animator.stopQuietly(countAnim);
            valueLabel.setText(value);
            valueLabel.setForeground(valueColor);
            subLabel.setText(subtitle);
            hasNumeric = false;
        }

        public void updateAnimatedMoney(int targetValue, boolean signed, String subtitle, Color valueColor) {
            valueLabel.setForeground(valueColor);
            subLabel.setText(subtitle);
            if (!hasNumeric) {
                lastNumericValue = targetValue;
                hasNumeric = true;
                valueLabel.setText(signed ? formatSignedMoney(targetValue) : formatMoney(targetValue));
                return;
            }
            if (lastNumericValue == targetValue) {
                valueLabel.setText(signed ? formatSignedMoney(targetValue) : formatMoney(targetValue));
                return;
            }
            Animator.stopQuietly(countAnim);
            int start = lastNumericValue;
            lastNumericValue = targetValue;
            countAnim = Animator.run(420, p -> {
                int current = (int) Math.round(start + (targetValue - start) * Animator.easeOutCubic(p));
                valueLabel.setText(signed ? formatSignedMoney(current) : formatMoney(current));
            });
        }
    }

    /**
     * Smoothly animated gradient progress bar for tracking day 1 -> 7.
     */
    public static class AnimatedProgressBar extends JComponent {
        private double current = 0.0;
        private double target = 0.0;
        private final double max;
        private Timer anim;

        public AnimatedProgressBar(double max) {
            this.max = Math.max(1.0, max);
            setOpaque(false);
            setPreferredSize(new Dimension(180, 9));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 9));
        }

        public void setValueAnimated(double value) {
            double clamped = Math.max(0.0, Math.min(max, value));
            if (Math.abs(clamped - target) < 0.001) return;
            target = clamped;
            Animator.stopQuietly(anim);
            double start = current;
            anim = Animator.run(420, p -> {
                current = start + (target - start) * Animator.easeOutCubic(p);
                repaint();
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(38, 62, 86));
            g2.fillRoundRect(0, 0, w, h, h, h);

            int fillW = (int) Math.round(w * (current / max));
            if (fillW > 2) {
                GradientPaint gp = new GradientPaint(0, 0, new Color(16, 185, 129),
                        fillW, 0, new Color(45, 212, 191));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, fillW, h, h, h);
            }
            g2.dispose();
        }
    }

    /**
     * Animated EN / TR segmented pill toggle with sliding highlight knob.
     */
    public static class LanguageToggle extends JComponent {
        private double slide = 0.0; // 0 = EN, 1 = TR
        private Timer anim;
        private final Consumer<I18n.Lang> onChange;

        public LanguageToggle(Consumer<I18n.Lang> onChange) {
            this.onChange = onChange;
            this.slide = I18n.isTurkish() ? 1.0 : 0.0;
            setOpaque(false);
            setPreferredSize(new Dimension(92, 32));
            setMinimumSize(new Dimension(92, 32));
            setMaximumSize(new Dimension(92, 32));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            I18n.addListener(() -> animateTo(I18n.isTurkish() ? 1.0 : 0.0));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    I18n.Lang target = (e.getX() < getWidth() / 2) ? I18n.Lang.EN : I18n.Lang.TR;
                    if (target == I18n.getLang()) {
                        target = (target == I18n.Lang.EN) ? I18n.Lang.TR : I18n.Lang.EN;
                    }
                    setLanguage(target);
                }
            });
        }

        private void animateTo(double target) {
            Animator.stopQuietly(anim);
            double start = slide;
            anim = Animator.run(180, p -> {
                slide = start + (target - start) * Animator.easeOutCubic(p);
                repaint();
            });
        }

        public void setLanguage(I18n.Lang lang) {
            animateTo(lang == I18n.Lang.TR ? 1.0 : 0.0);
            onChange.accept(lang);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(235, 241, 247));
            g2.fillRoundRect(0, 0, w, h, h, h);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);

            int pad = 3;
            int knobW = (w - pad * 2) / 2;
            int knobX = pad + (int) Math.round(slide * knobW);
            g2.setColor(PRIMARY);
            g2.fillRoundRect(knobX, pad, knobW, h - pad * 2, h - pad * 2, h - pad * 2);

            g2.setFont(FONT_SMALL_BOLD);
            FontMetrics fm = g2.getFontMetrics();
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();

            Color enColor = Animator.lerpColor(Color.WHITE, TEXT_SECONDARY, slide);
            Color trColor = Animator.lerpColor(TEXT_SECONDARY, Color.WHITE, slide);
            g2.setColor(enColor);
            g2.drawString("EN", pad + (knobW - fm.stringWidth("EN")) / 2, ty);
            g2.setColor(trColor);
            g2.drawString("TR", pad + knobW + (knobW - fm.stringWidth("TR")) / 2, ty);
            g2.dispose();
        }
    }

    /**
     * Smooth fade + subtle upward slide transition container for page switches.
     */
    public static class TransitionPanel extends JPanel {
        private JComponent currentView;
        private BufferedImage outgoingSnapshot;
        private float progress = 1.0f;
        private Timer anim;

        public TransitionPanel() {
            setOpaque(false);
            setLayout(new BorderLayout());
        }

        public void setInitial(JComponent view) {
            removeAll();
            currentView = view;
            add(view, BorderLayout.CENTER);
            revalidate();
            repaint();
        }

        public void transitionTo(JComponent next) {
            if (next == currentView) return;
            Animator.stopQuietly(anim);

            int w = getWidth();
            int h = getHeight();
            if (currentView != null && w > 0 && h > 0) {
                outgoingSnapshot = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
                Graphics2D og = outgoingSnapshot.createGraphics();
                currentView.printAll(og);
                og.dispose();
            } else {
                outgoingSnapshot = null;
            }

            removeAll();
            currentView = next;
            add(next, BorderLayout.CENTER);
            validate();

            if (outgoingSnapshot == null) {
                progress = 1.0f;
                repaint();
                return;
            }

            progress = 0.0f;
            anim = Animator.run(230, p -> {
                progress = (float) Animator.easeOutCubic(p);
                repaint();
            }, () -> {
                outgoingSnapshot = null;
                progress = 1.0f;
                repaint();
            });
        }

        @Override
        public void paint(Graphics g) {
            if (outgoingSnapshot == null || progress >= 1.0f) {
                super.paint(g);
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            // Outgoing fade out
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, 1f - progress)));
            g2.drawImage(outgoingSnapshot, 0, (int) Math.round(-8 * progress), null);

            // Incoming fade + gentle upward slide
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1f, progress)));
            g2.translate(0, (int) Math.round(14 * (1f - progress)));
            super.paint(g2);
            g2.dispose();
        }
    }
}
