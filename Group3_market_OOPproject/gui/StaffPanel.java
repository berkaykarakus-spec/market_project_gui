package market.gui;

import market.staff.Cashier;
import market.staff.Cleaner;
import market.staff.Employee;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

/**
 * Bilingual modern team management panel for hiring and dismissing Cashiers and Cleaners.
 */
public class StaffPanel extends JPanel {
    private final GameSession session;
    private final Runnable onStateChanged;

    private final StaffTableModel tableModel = new StaffTableModel();
    private final JTable table = new JTable(tableModel);

    private final Theme.MetricCard countCard = new Theme.MetricCard("", "2", "", new Color(99, 102, 241));
    private final Theme.MetricCard wagesCard = new Theme.MetricCard("", "1,000 TL", "", Theme.ACCENT_BLUE);
    private final Theme.MetricCard cashierCard = new Theme.MetricCard("", "1", "", Theme.WARNING);
    private final Theme.MetricCard cleanerCard = new Theme.MetricCard("", "1", "", Theme.PRIMARY);

    private final JLabel rosterTitle = new JLabel();
    private final JLabel tipLabel = new JLabel();
    private final JLabel hireTitle = new JLabel();
    private final JLabel hireSub = new JLabel();
    private final JLabel roleLabel = new JLabel();
    private final JLabel nameLabel = new JLabel();
    private final JLabel guideTitle = new JLabel();
    private final JLabel guideCashier = new JLabel();
    private final JLabel guideCleaner = new JLabel();

    private final JComboBox<String> roleCombo = new JComboBox<>();
    private final JTextField nameField = new JTextField();
    private final Theme.RoundedButton hireBtn = new Theme.RoundedButton(
            "", Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.WHITE);
    private final Theme.RoundedButton dismissBtn = new Theme.RoundedButton(
            "", Theme.DANGER_SOFT, new Color(252, 210, 210), Theme.DANGER, new Color(242, 184, 184), 10);
    private final JLabel feedbackLabel = new JLabel(" ");

    public StaffPanel(GameSession session, Runnable onStateChanged) {
        this.session = session;
        this.onStateChanged = onStateChanged;

        setOpaque(false);
        setLayout(new BorderLayout(0, 16));

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(countCard);
        kpiRow.add(wagesCard);
        kpiRow.add(cashierCard);
        kpiRow.add(cleanerCard);
        add(kpiRow, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(14, 0));
        center.setOpaque(false);

        Theme.CardPanel tableCard = new Theme.CardPanel();
        tableCard.setLayout(new BorderLayout(0, 10));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        rosterTitle.setFont(Theme.FONT_HEADING);
        rosterTitle.setForeground(Theme.TEXT_PRIMARY);
        tableHeader.add(rosterTitle, BorderLayout.WEST);
        dismissBtn.addActionListener(e -> handleDismiss());
        tableHeader.add(dismissBtn, BorderLayout.EAST);

        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        applyRendererAndWidths();

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(Theme.wrapTable(table), BorderLayout.CENTER);
        tipLabel.setFont(Theme.FONT_SMALL);
        tipLabel.setForeground(Theme.TEXT_SECONDARY);
        tableCard.add(tipLabel, BorderLayout.SOUTH);

        center.add(tableCard, BorderLayout.CENTER);
        center.add(buildHireCard(), BorderLayout.EAST);

        add(center, BorderLayout.CENTER);
        refresh();
    }

    private void applyRendererAndWidths() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(col == 3 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 252, 254));
                    c.setForeground(Theme.TEXT_PRIMARY);
                }
                setFont(col == 1 ? Theme.FONT_BODY_BOLD : Theme.FONT_BODY);
                return c;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(180);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
    }

    private JPanel buildHireCard() {
        Theme.CardPanel card = new Theme.CardPanel(Theme.CARD_BG, Theme.BORDER, 16, Theme.PRIMARY, true);
        card.setPreferredSize(new Dimension(296, 0));
        card.setLayout(new BorderLayout(0, 14));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        hireTitle.setFont(Theme.FONT_HEADING);
        hireTitle.setForeground(Theme.TEXT_PRIMARY);
        hireTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        hireSub.setFont(Theme.FONT_SMALL);
        hireSub.setForeground(Theme.TEXT_SECONDARY);
        hireSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        roleLabel.setFont(Theme.FONT_SMALL_BOLD);
        roleLabel.setForeground(Theme.TEXT_SECONDARY);
        roleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        roleCombo.setFont(Theme.FONT_BODY);
        roleCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        roleCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameLabel.setFont(Theme.FONT_SMALL_BOLD);
        nameLabel.setForeground(Theme.TEXT_SECONDARY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameField.setFont(Theme.FONT_BODY);
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameField.addActionListener(e -> handleHire());

        hireBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        hireBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        hireBtn.addActionListener(e -> handleHire());

        feedbackLabel.setFont(Theme.FONT_SMALL_BOLD);
        feedbackLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(hireTitle);
        form.add(Box.createVerticalStrut(4));
        form.add(hireSub);
        form.add(Box.createVerticalStrut(18));
        form.add(roleLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(roleCombo);
        form.add(Box.createVerticalStrut(14));
        form.add(nameLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(nameField);
        form.add(Box.createVerticalStrut(14));
        form.add(hireBtn);
        form.add(Box.createVerticalStrut(10));
        form.add(feedbackLabel);

        // Role guide
        JPanel guide = new JPanel();
        guide.setLayout(new BoxLayout(guide, BoxLayout.Y_AXIS));
        guide.setBackground(Theme.SUBTLE_BG);
        guide.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                new EmptyBorder(12, 12, 12, 12)));

        guideTitle.setFont(Theme.FONT_SMALL_BOLD);
        guideTitle.setForeground(Theme.TEXT_PRIMARY);
        guideTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        guideCashier.setFont(Theme.FONT_SMALL);
        guideCashier.setForeground(Theme.TEXT_SECONDARY);
        guideCashier.setAlignmentX(Component.LEFT_ALIGNMENT);

        guideCleaner.setFont(Theme.FONT_SMALL);
        guideCleaner.setForeground(Theme.TEXT_SECONDARY);
        guideCleaner.setAlignmentX(Component.LEFT_ALIGNMENT);

        guide.add(guideTitle);
        guide.add(Box.createVerticalStrut(8));
        guide.add(guideCashier);
        guide.add(Box.createVerticalStrut(8));
        guide.add(guideCleaner);

        card.add(form, BorderLayout.NORTH);
        card.add(guide, BorderLayout.SOUTH);
        return card;
    }

    private void handleHire() {
        if (session.isFinished()) return;
        String name = nameField.getText();
        boolean isCashier = roleCombo.getSelectedIndex() == 0;
        try {
            if (isCashier) {
                session.hireCashier(name);
            } else {
                session.hireCleaner(name);
            }
            nameField.setText("");
            feedbackLabel.setForeground(Theme.PRIMARY);
            feedbackLabel.setText(I18n.tf("staff.msg.hired", name.trim(),
                    I18n.role(isCashier ? "Cashier" : "Cleaner")));
            refresh();
            onStateChanged.run();
        } catch (IllegalArgumentException e) {
            feedbackLabel.setForeground(Theme.DANGER);
            feedbackLabel.setText(I18n.t("staff.err.name"));
        }
    }

    private void handleDismiss() {
        if (session.isFinished()) return;
        int row = table.getSelectedRow();
        List<Employee> list = session.getStaff().getEmployees();
        if (row < 0 || row >= list.size()) {
            feedbackLabel.setForeground(Theme.WARNING);
            feedbackLabel.setText(I18n.t("staff.msg.select"));
            return;
        }
        Employee emp = list.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                I18n.tf("staff.dlg.dismiss.body", emp.getName(), I18n.role(emp.getRole())),
                I18n.t("staff.dlg.dismiss.title"),
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        session.dismissEmployee(emp);
        feedbackLabel.setForeground(Theme.TEXT_SECONDARY);
        feedbackLabel.setText(I18n.tf("staff.msg.dismissed", emp.getName()));
        refresh();
        onStateChanged.run();
    }

    public void refresh() {
        rosterTitle.setText(I18n.t("staff.roster"));
        dismissBtn.setText(I18n.t("staff.dismiss"));
        tipLabel.setText(I18n.t("staff.tip"));
        hireTitle.setText(I18n.t("staff.hire.title"));
        hireSub.setText("<html><body style='width:205px'>" + I18n.t("staff.hire.sub") + "</body></html>");
        roleLabel.setText(I18n.t("staff.hire.role"));
        nameLabel.setText(I18n.t("staff.hire.name"));
        hireBtn.setText(I18n.t("staff.hire.btn"));
        guideTitle.setText(I18n.t("staff.guide.title"));
        guideCashier.setText("<html><body style='width:185px'>" + I18n.t("staff.guide.cashier") + "</body></html>");
        guideCleaner.setText("<html><body style='width:185px'>" + I18n.t("staff.guide.cleaner") + "</body></html>");

        int selectedRole = Math.max(0, roleCombo.getSelectedIndex());
        roleCombo.removeAllItems();
        roleCombo.addItem(I18n.t("staff.role.cashier.opt"));
        roleCombo.addItem(I18n.t("staff.role.cleaner.opt"));
        roleCombo.setSelectedIndex(selectedRole);

        List<Employee> list = session.getStaff().getEmployees();
        int cashiers = session.getStaff().cashierCount();
        int cleaners = session.getStaff().cleanerCount();
        int lost = Cashier.customersLost(70, cashiers);
        int clean = Cleaner.cleanliness(70, cleaners);

        countCard.setTitle(I18n.t("staff.kpi.size"));
        countCard.update(String.valueOf(list.size()), I18n.t("staff.kpi.size.sub"), Theme.TEXT_PRIMARY);

        wagesCard.setTitle(I18n.t("staff.kpi.wages"));
        wagesCard.updateAnimatedMoney(session.getStaff().dailyWages(), false,
                I18n.t("staff.kpi.wages.sub"), Theme.TEXT_PRIMARY);

        cashierCard.setTitle(I18n.t("staff.kpi.cashiers"));
        cashierCard.update(String.valueOf(cashiers),
                cashiers >= 4 ? I18n.t("staff.kpi.cashiers.ok") : I18n.tf("staff.kpi.cashiers.wait", lost),
                cashiers >= 4 ? Theme.PRIMARY : Theme.WARNING);
        cashierCard.setAccentBar(cashiers >= 4 ? Theme.PRIMARY : Theme.WARNING);

        cleanerCard.setTitle(I18n.t("staff.kpi.cleaners"));
        cleanerCard.update(String.valueOf(cleaners), I18n.tf("staff.kpi.cleaners.sub", clean),
                clean >= 80 ? Theme.PRIMARY : Theme.WARNING);

        tableModel.fireTableStructureChanged();
        applyRendererAndWidths();

        boolean active = !session.isFinished();
        hireBtn.setEnabled(active);
        dismissBtn.setEnabled(active && !list.isEmpty());
    }

    private class StaffTableModel extends AbstractTableModel {
        @Override public int getRowCount() { return session.getStaff().getEmployees().size(); }
        @Override public int getColumnCount() { return 4; }

        @Override
        public String getColumnName(int col) {
            return switch (col) {
                case 0 -> I18n.t("staff.col.no");
                case 1 -> I18n.t("staff.col.name");
                case 2 -> I18n.t("staff.col.role");
                case 3 -> I18n.t("staff.col.pay");
                default -> "";
            };
        }

        @Override
        public Object getValueAt(int row, int col) {
            Employee e = session.getStaff().getEmployees().get(row);
            return switch (col) {
                case 0 -> row + 1;
                case 1 -> e.getName();
                case 2 -> I18n.role(e.getRole());
                case 3 -> Theme.formatMoney(e.calculatePay());
                default -> "";
            };
        }
    }
}
