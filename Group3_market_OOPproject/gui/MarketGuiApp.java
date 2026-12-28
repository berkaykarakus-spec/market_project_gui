package market.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main Swing desktop application for Seven Days Market.
 * Features modern elevation cards, smooth 60 FPS animations, fade/slide transitions,
 * interactive charts, and live English / Turkish language switching.
 */
public class MarketGuiApp extends JFrame {
    private static final String PAGE_OVERVIEW = "overview";
    private static final String PAGE_STOCK = "stock";
    private static final String PAGE_STAFF = "staff";
    private static final String PAGE_REPORTS = "reports";

    private final GameSession session = new GameSession();

    private final Theme.TransitionPanel pageContainer = new Theme.TransitionPanel();
    private final Map<String, JComponent> pages = new LinkedHashMap<>();
    private final Map<String, NavButton> navButtons = new LinkedHashMap<>();
    private final DaySimulationOverlay simOverlay = new DaySimulationOverlay();

    // Localized sidebar & header labels
    private final JLabel brandLabel = new JLabel();
    private final JLabel brandSubLabel = new JLabel();
    private final JLabel menuHeadingLabel = new JLabel();
    private final JLabel sidebarDayLabel = new JLabel();
    private final JLabel creditLabel = new JLabel();
    private final Theme.AnimatedProgressBar dayProgress = new Theme.AnimatedProgressBar(GameSession.TOTAL_DAYS);

    private Theme.RoundedButton summaryBtn;
    private Theme.RoundedButton newGameBtn;
    private Theme.RoundedButton exitBtn;

    private final JLabel headerTitle = new JLabel();
    private final JLabel headerSubtitle = new JLabel();
    private final JLabel headerCashLbl = new JLabel();
    private final JLabel headerCash = new JLabel();
    private final JLabel headerWagesLbl = new JLabel();
    private final JLabel headerWages = new JLabel();
    private final Theme.RoundedButton headerOpenBtn = new Theme.RoundedButton(
            "", Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.WHITE);
    private final Theme.LanguageToggle langToggle;

    private final OverviewPanel overviewPanel;
    private final StockPanel stockPanel;
    private final StaffPanel staffPanel;
    private final ReportsPanel reportsPanel;

    private String currentPage = PAGE_OVERVIEW;

    public MarketGuiApp() {
        super(I18n.t("app.title"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1290, 810);
        setMinimumSize(new Dimension(1080, 690));
        setLocationRelativeTo(null);

        langToggle = new Theme.LanguageToggle(I18n::setLang);
        I18n.addListener(this::refreshAll);

        overviewPanel = new OverviewPanel(
                session,
                () -> navigateTo(PAGE_STOCK),
                () -> navigateTo(PAGE_STAFF),
                this::openStore);
        stockPanel = new StockPanel(session, this::refreshAll);
        staffPanel = new StaffPanel(session, this::refreshAll);
        reportsPanel = new ReportsPanel(session);

        pages.put(PAGE_OVERVIEW, overviewPanel);
        pages.put(PAGE_STOCK, stockPanel);
        pages.put(PAGE_STAFF, staffPanel);
        pages.put(PAGE_REPORTS, reportsPanel);
        pageContainer.setInitial(overviewPanel);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.APP_BG);
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMainArea(), BorderLayout.CENTER);
        setContentPane(root);
        setGlassPane(simOverlay);

        refreshAll();
        updateActiveNav();
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, Theme.SIDEBAR_TOP, 0, getHeight(), Theme.SIDEBAR_BG);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        side.setPreferredSize(new Dimension(246, 0));
        side.setBorder(new EmptyBorder(22, 15, 16, 15));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        // Brand mark + title
        JPanel brandRow = new JPanel(new BorderLayout(10, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JComponent logo = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(16, 185, 129), 38, 38, new Color(13, 148, 136));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 2, 38, 38, 11, 11);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font(Theme.FONT_TITLE.getName(), Font.BOLD, 17));
                FontMetrics fm = g2.getFontMetrics();
                String s = "7D";
                g2.drawString(s, (38 - fm.stringWidth(s)) / 2, 2 + (38 - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        logo.setPreferredSize(new Dimension(38, 42));

        JPanel brandText = new JPanel(new GridLayout(2, 1, 0, 1));
        brandText.setOpaque(false);
        brandLabel.setFont(new Font(Theme.FONT_TITLE.getName(), Font.BOLD, 17));
        brandLabel.setForeground(Color.WHITE);
        brandSubLabel.setFont(new Font(Theme.FONT_SMALL_BOLD.getName(), Font.BOLD, 10));
        brandSubLabel.setForeground(new Color(94, 234, 212));
        brandText.add(brandLabel);
        brandText.add(brandSubLabel);

        brandRow.add(logo, BorderLayout.WEST);
        brandRow.add(brandText, BorderLayout.CENTER);
        top.add(brandRow);
        top.add(Box.createVerticalStrut(22));

        // Progress box
        JPanel progressBox = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(26, 46, 68));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(44, 70, 96));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
            }
        };
        progressBox.setOpaque(false);
        progressBox.setLayout(new BoxLayout(progressBox, BoxLayout.Y_AXIS));
        progressBox.setBorder(new EmptyBorder(12, 12, 12, 12));
        progressBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        progressBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));

        sidebarDayLabel.setFont(Theme.FONT_SMALL_BOLD);
        sidebarDayLabel.setForeground(Theme.SIDEBAR_TEXT);
        sidebarDayLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        dayProgress.setAlignmentX(Component.LEFT_ALIGNMENT);

        progressBox.add(sidebarDayLabel);
        progressBox.add(Box.createVerticalStrut(9));
        progressBox.add(dayProgress);
        top.add(progressBox);
        top.add(Box.createVerticalStrut(20));

        // Menu items
        menuHeadingLabel.setFont(new Font(Theme.FONT_SMALL_BOLD.getName(), Font.BOLD, 10));
        menuHeadingLabel.setForeground(Theme.SIDEBAR_MUTED);
        menuHeadingLabel.setBorder(new EmptyBorder(0, 12, 7, 0));
        menuHeadingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(menuHeadingLabel);

        addNavButton(top, PAGE_OVERVIEW);
        addNavButton(top, PAGE_STOCK);
        addNavButton(top, PAGE_STAFF);
        addNavButton(top, PAGE_REPORTS);

        side.add(top, BorderLayout.NORTH);

        // Footer actions
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        summaryBtn = new Theme.RoundedButton(
                "", new Color(26, 48, 70), Theme.SIDEBAR_HOVER, Theme.SIDEBAR_TEXT, null, 9);
        summaryBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        summaryBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        summaryBtn.addActionListener(e -> {
            if (session.getReports().isEmpty()) {
                JOptionPane.showMessageDialog(this, I18n.t("sum.needone"),
                        I18n.t("nav.summary"), JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            new WeeklySummaryDialog(this, session, this::promptNewGame, () -> navigateTo(PAGE_REPORTS)).setVisible(true);
        });

        newGameBtn = new Theme.RoundedButton(
                "", new Color(26, 48, 70), Theme.SIDEBAR_HOVER, Theme.SIDEBAR_TEXT, null, 9);
        newGameBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        newGameBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        newGameBtn.addActionListener(e -> promptNewGame());

        exitBtn = new Theme.RoundedButton(
                "", new Color(26, 48, 70), new Color(120, 38, 38), new Color(248, 196, 196), null, 9);
        exitBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        exitBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        exitBtn.addActionListener(e -> {
            int ans = JOptionPane.showConfirmDialog(this, I18n.t("dlg.exit.body"),
                    I18n.t("dlg.exit.title"), JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (ans == JOptionPane.YES_OPTION) {
                dispose();
                System.exit(0);
            }
        });

        bottom.add(summaryBtn);
        bottom.add(Box.createVerticalStrut(6));
        bottom.add(newGameBtn);
        bottom.add(Box.createVerticalStrut(6));
        bottom.add(exitBtn);

        creditLabel.setFont(new Font(Theme.FONT_SMALL.getName(), Font.PLAIN, 11));
        creditLabel.setForeground(Theme.SIDEBAR_MUTED);
        creditLabel.setBorder(new EmptyBorder(12, 6, 0, 0));
        creditLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(creditLabel);

        side.add(bottom, BorderLayout.SOUTH);
        return side;
    }

    private void addNavButton(JPanel container, String key) {
        NavButton btn = new NavButton();
        btn.addActionListener(e -> navigateTo(key));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        navButtons.put(key, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(5));
    }

    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout(0, 16));
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(18, 22, 18, 22));

        // Elevated header bar with EN/TR toggle
        Theme.CardPanel header = new Theme.CardPanel();
        header.setLayout(new BorderLayout(16, 0));
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        headerTitle.setFont(Theme.FONT_TITLE);
        headerTitle.setForeground(Theme.TEXT_PRIMARY);
        headerSubtitle.setFont(Theme.FONT_SMALL);
        headerSubtitle.setForeground(Theme.TEXT_SECONDARY);
        titles.add(headerTitle);
        titles.add(headerSubtitle);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 2));
        right.setOpaque(false);

        right.add(langToggle);
        right.add(chip(headerCashLbl, headerCash));
        right.add(chip(headerWagesLbl, headerWages));
        headerOpenBtn.addActionListener(e -> openStore());
        right.add(headerOpenBtn);

        header.add(titles, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);
        main.add(pageContainer, BorderLayout.CENTER);
        return main;
    }

    private JPanel chip(JLabel caption, JLabel valueLabel) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 1));
        p.setOpaque(false);
        caption.setFont(new Font(Theme.FONT_SMALL_BOLD.getName(), Font.BOLD, 10));
        caption.setForeground(Theme.TEXT_MUTED);
        valueLabel.setFont(Theme.FONT_BODY_BOLD);
        valueLabel.setForeground(Theme.TEXT_PRIMARY);
        p.add(caption);
        p.add(valueLabel);
        return p;
    }

    private void navigateTo(String page) {
        if (currentPage.equals(page)) return;
        currentPage = page;
        JComponent next = pages.get(page);
        if (next != null) {
            pageContainer.transitionTo(next);
        }
        updateActiveNav();
        updateHeaderText();
    }

    private void updateActiveNav() {
        for (Map.Entry<String, NavButton> e : navButtons.entrySet()) {
            e.getValue().setActive(e.getKey().equals(currentPage));
        }
    }

    private void updateHeaderText() {
        headerSubtitle.setText(session.isFinished()
                ? I18n.t("header.sub.done")
                : I18n.tf("header.sub", session.getCurrentDay(), GameSession.TOTAL_DAYS, GameSession.FIXED_COST));
        headerTitle.setText(switch (currentPage) {
            case PAGE_STOCK -> I18n.t("header.stock");
            case PAGE_STAFF -> I18n.t("header.staff");
            case PAGE_REPORTS -> I18n.t("header.reports");
            default -> I18n.t("header.overview");
        });
    }

    public void refreshAll() {
        setTitle(I18n.t("app.title"));
        brandLabel.setText(I18n.t("brand.line1"));
        brandSubLabel.setText(I18n.t("brand.line2"));
        menuHeadingLabel.setText(I18n.t("nav.menu"));
        navButtons.get(PAGE_OVERVIEW).setText(I18n.t("nav.overview"));
        navButtons.get(PAGE_STOCK).setText(I18n.t("nav.stock"));
        navButtons.get(PAGE_STAFF).setText(I18n.t("nav.staff"));
        navButtons.get(PAGE_REPORTS).setText(I18n.t("nav.reports"));
        summaryBtn.setText(I18n.t("nav.summary"));
        newGameBtn.setText(I18n.t("nav.newgame"));
        exitBtn.setText(I18n.t("nav.exit"));
        creditLabel.setText(I18n.t("nav.credit"));

        int day = session.getCurrentDay();
        int done = session.getReports().size();
        sidebarDayLabel.setText(session.isFinished()
                ? I18n.t("sidebar.done")
                : I18n.tf("sidebar.day", day, GameSession.TOTAL_DAYS, done));
        dayProgress.setValueAnimated(done);

        headerCashLbl.setText(I18n.t("header.cash"));
        headerWagesLbl.setText(I18n.t("header.wages"));
        headerCash.setText(Theme.formatMoney(session.getCash()));
        headerCash.setForeground(session.getCash() < 5000 ? Theme.DANGER : Theme.PRIMARY);
        headerWages.setText(Theme.formatMoney(session.getStaff().dailyWages()) + I18n.t("header.perday"));

        headerOpenBtn.setEnabled(!session.isFinished());
        headerOpenBtn.setText(session.isFinished()
                ? I18n.t("header.open.done")
                : I18n.tf("header.open", day));

        updateHeaderText();
        overviewPanel.refresh();
        stockPanel.refresh();
        staffPanel.refresh();
        reportsPanel.refresh();
    }

    private void openStore() {
        if (session.isFinished()) return;
        int dayToRun = session.getCurrentDay();
        simOverlay.play(dayToRun, () -> {
            GameSession.DayResult result = session.openStoreAndRunDay();
            refreshAll();
            stockPanel.clearStatus();
            showDailyReportDialog(result);

            if (result.finalDay()) {
                new WeeklySummaryDialog(this, session, this::promptNewGame, () -> {
                    reportsPanel.selectDay(GameSession.TOTAL_DAYS);
                    navigateTo(PAGE_REPORTS);
                }).setVisible(true);
            } else {
                navigateTo(PAGE_OVERVIEW);
                overviewPanel.replayChart();
            }
        });
    }

    private void showDailyReportDialog(GameSession.DayResult result) {
        JDialog dialog = new JDialog(this,
                I18n.tf("rep.title", result.day(), GameSession.TOTAL_DAYS), true);
        dialog.setSize(870, 680);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Theme.APP_BG);
        root.setBorder(new EmptyBorder(16, 18, 14, 18));

        JLabel title = new JLabel(I18n.tf("rep.title", result.day(), GameSession.TOTAL_DAYS));
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        root.add(title, BorderLayout.NORTH);

        JComponent view = ReportViewBuilder.build(
                result.day(),
                result.report(),
                session.getEvents().get(result.day() - 1),
                result.reviews(),
                session.getNewspaperText(result.day() - 1));
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        Theme.RoundedButton nextBtn = new Theme.RoundedButton(
                result.finalDay() ? I18n.t("rep.viewsum") : I18n.tf("rep.next", session.getCurrentDay()),
                Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.WHITE);
        nextBtn.addActionListener(e -> dialog.dispose());
        footer.add(nextBtn);
        root.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(root);
        dialog.setVisible(true);
    }

    private void promptNewGame() {
        JTextField seedField = new JTextField();
        seedField.setFont(Theme.FONT_BODY);
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 6));
        panel.add(new JLabel(I18n.t("dlg.new.body")));
        panel.add(Theme.mutedLabel(I18n.t("dlg.new.sub")));
        panel.add(Box.createVerticalStrut(4));
        panel.add(new JLabel(I18n.t("dlg.new.seed")));
        panel.add(seedField);

        int res = JOptionPane.showConfirmDialog(this, panel, I18n.t("dlg.new.title"),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        Long seed = null;
        String text = seedField.getText().trim();
        if (!text.isEmpty()) {
            try {
                seed = Long.parseLong(text);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, I18n.t("dlg.new.badseed"),
                        I18n.t("dlg.new.badseed.t"), JOptionPane.WARNING_MESSAGE);
            }
        }
        session.startNewGame(seed);
        stockPanel.clearStatus();
        refreshAll();
        navigateTo(PAGE_OVERVIEW);
    }

    /**
     * Sidebar navigation button with smooth hover & active pill animation.
     */
    private static class NavButton extends JButton {
        private boolean active;
        private double hoverT = 0.0;
        private Timer anim;

        NavButton() {
            setFont(Theme.FONT_BODY_BOLD);
            setForeground(Theme.SIDEBAR_TEXT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 16, 10, 14));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { animateHover(1.0); }
                @Override public void mouseExited(MouseEvent e) { animateHover(0.0); }
            });
        }

        private void animateHover(double target) {
            Animator.stopQuietly(anim);
            double start = hoverT;
            anim = Animator.run(140, p -> {
                hoverT = start + (target - start) * Animator.easeOutCubic(p);
                repaint();
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : Theme.SIDEBAR_TEXT);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                GradientPaint gp = new GradientPaint(0, 0, Theme.SIDEBAR_ACTIVE,
                        getWidth(), 0, new Color(13, 148, 136));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(167, 243, 208));
                g2.fillRoundRect(0, 9, 4, getHeight() - 18, 4, 4);
            } else if (hoverT > 0.01) {
                Color c = new Color(Theme.SIDEBAR_HOVER.getRed(), Theme.SIDEBAR_HOVER.getGreen(),
                        Theme.SIDEBAR_HOVER.getBlue(), (int) Math.round(255 * hoverT));
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            MarketGuiApp app = new MarketGuiApp();
            app.setVisible(true);
        });
    }
}
