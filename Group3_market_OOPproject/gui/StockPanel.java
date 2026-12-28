package market.gui;

import market.game.InsufficientFundsException;
import market.stock.InvalidPriceException;
import market.stock.Product;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Interactive bilingual stock management, pricing, daily discounts, and bulk ordering panel.
 */
public class StockPanel extends JPanel {
    private final GameSession session;
    private final Runnable onStateChanged;

    private final ProductTableModel tableModel = new ProductTableModel();
    private final JTable table = new JTable(tableModel);
    private final JComboBox<String> categoryFilter = new JComboBox<>();
    private final List<String> categoryKeys = new ArrayList<>(); // English keys or "" for all
    private boolean rebuildingFilter;

    private final JLabel filterLabel = new JLabel();
    private final JLabel hintLabel = new JLabel();
    private final JLabel statusBanner = new JLabel(" ");
    private final JPanel statusContainer = new JPanel(new BorderLayout());

    // Selected product inspector
    private Product selectedProduct;
    private final JLabel selNameLabel = new JLabel();
    private final JLabel selMetaLabel = new JLabel();
    private final JLabel selPricePreview = new JLabel("-");
    private final JLabel lblRegularPrice = new JLabel();
    private final JLabel lblDiscount = new JLabel();
    private final JLabel lblOrderUnits = new JLabel();
    private final JSpinner priceSpinner = new JSpinner(new SpinnerNumberModel(20, 0, 999, 1));
    private final JSpinner discountSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 90, 5));
    private final JSpinner orderQtySpinner = new JSpinner(new SpinnerNumberModel(10, 1, 500, 1));
    private final JLabel orderCostPreview = new JLabel("-");

    private final Theme.RoundedButton applyPriceBtn = new Theme.RoundedButton(
            "", Theme.ACCENT_BLUE, Theme.ACCENT_BLUE.darker(), Color.WHITE);
    private final Theme.RoundedButton applyDiscountBtn = new Theme.RoundedButton(
            "", Theme.WARNING, Theme.WARNING.darker(), Color.WHITE);
    private final Theme.RoundedButton placeOrderBtn = new Theme.RoundedButton(
            "", Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.WHITE);
    private final Theme.RoundedButton restockTargetBtn = new Theme.RoundedButton(
            "", Theme.PRIMARY, Theme.PRIMARY_HOVER, Color.WHITE);
    private final Theme.RoundedButton bulkOrderBtn = new Theme.RoundedButton(
            "", Theme.CARD_BG, new Color(235, 241, 247), Theme.TEXT_PRIMARY, Theme.BORDER, 10);

    public StockPanel(GameSession session, Runnable onStateChanged) {
        this.session = session;
        this.onStateChanged = onStateChanged;

        setOpaque(false);
        setLayout(new BorderLayout(0, 12));

        // Top toolbar
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        JPanel leftTools = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftTools.setOpaque(false);
        filterLabel.setFont(Theme.FONT_BODY_BOLD);
        filterLabel.setForeground(Theme.TEXT_SECONDARY);
        categoryFilter.setFont(Theme.FONT_BODY);
        categoryFilter.setPreferredSize(new Dimension(176, 34));
        categoryFilter.addActionListener(e -> {
            if (!rebuildingFilter) applyFilter();
        });
        leftTools.add(filterLabel);
        leftTools.add(categoryFilter);

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightTools.setOpaque(false);
        restockTargetBtn.addActionListener(e -> openBulkDialog(true));
        bulkOrderBtn.addActionListener(e -> openBulkDialog(false));
        rightTools.add(bulkOrderBtn);
        rightTools.add(restockTargetBtn);

        toolbar.add(leftTools, BorderLayout.WEST);
        toolbar.add(rightTools, BorderLayout.EAST);

        // Status banner
        statusContainer.setVisible(false);
        statusContainer.setBorder(new EmptyBorder(8, 14, 8, 14));
        statusBanner.setFont(Theme.FONT_BODY_BOLD);
        statusContainer.add(statusBanner, BorderLayout.CENTER);

        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.add(toolbar);
        topStack.add(Box.createVerticalStrut(8));
        topStack.add(statusContainer);
        add(topStack, BorderLayout.NORTH);

        // Center: table + inspector
        JPanel center = new JPanel(new BorderLayout(14, 0));
        center.setOpaque(false);

        Theme.CardPanel tableCard = new Theme.CardPanel();
        tableCard.setLayout(new BorderLayout(0, 8));
        tableCard.add(Theme.wrapTable(table), BorderLayout.CENTER);
        hintLabel.setFont(Theme.FONT_SMALL);
        hintLabel.setForeground(Theme.TEXT_SECONDARY);
        tableCard.add(hintLabel, BorderLayout.SOUTH);

        configureTable();

        center.add(tableCard, BorderLayout.CENTER);
        center.add(buildInspector(), BorderLayout.EAST);
        add(center, BorderLayout.CENTER);

        populateCategories();
        refresh();
    }

    private void configureTable() {
        Theme.styleTable(table);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        applyColumnWidths();

        StockCellRenderer renderer = new StockCellRenderer();
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && row < tableModel.visibleProducts.size()) {
                    selectProduct(tableModel.visibleProducts.get(row));
                }
            }
        });
    }

    private void applyColumnWidths() {
        int[] widths = {46, 116, 112, 64, 64, 64, 54, 50, 74};
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private JPanel buildInspector() {
        Theme.CardPanel card = new Theme.CardPanel(Theme.CARD_BG, Theme.BORDER, 16, Theme.PRIMARY, true);
        card.setPreferredSize(new Dimension(296, 0));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        selNameLabel.setFont(Theme.FONT_TITLE);
        selNameLabel.setForeground(Theme.TEXT_PRIMARY);
        selNameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        selMetaLabel.setFont(Theme.FONT_SMALL);
        selMetaLabel.setForeground(Theme.TEXT_SECONDARY);
        selMetaLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        selPricePreview.setFont(Theme.FONT_BODY_BOLD);
        selPricePreview.setForeground(Theme.PRIMARY);
        selPricePreview.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(selNameLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(selMetaLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(selPricePreview);
        card.add(Box.createVerticalStrut(14));
        card.add(divider());
        card.add(Box.createVerticalStrut(14));

        styleFieldHeader(lblRegularPrice);
        card.add(lblRegularPrice);
        card.add(Box.createVerticalStrut(6));
        priceSpinner.setFont(Theme.FONT_BODY);
        priceSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        priceSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(priceSpinner);
        card.add(Box.createVerticalStrut(8));
        applyPriceBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        applyPriceBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        applyPriceBtn.addActionListener(e -> handlePriceChange());
        card.add(applyPriceBtn);

        card.add(Box.createVerticalStrut(16));
        card.add(divider());
        card.add(Box.createVerticalStrut(14));

        styleFieldHeader(lblDiscount);
        card.add(lblDiscount);
        card.add(Box.createVerticalStrut(6));
        discountSpinner.setFont(Theme.FONT_BODY);
        discountSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        discountSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(discountSpinner);
        card.add(Box.createVerticalStrut(8));
        applyDiscountBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        applyDiscountBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        applyDiscountBtn.addActionListener(e -> handleDiscountChange());
        card.add(applyDiscountBtn);

        card.add(Box.createVerticalStrut(16));
        card.add(divider());
        card.add(Box.createVerticalStrut(14));

        styleFieldHeader(lblOrderUnits);
        card.add(lblOrderUnits);
        card.add(Box.createVerticalStrut(6));
        orderQtySpinner.setFont(Theme.FONT_BODY);
        orderQtySpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        orderQtySpinner.setAlignmentX(Component.LEFT_ALIGNMENT);
        orderQtySpinner.addChangeListener(e -> updateOrderPreview());
        card.add(orderQtySpinner);
        card.add(Box.createVerticalStrut(6));
        orderCostPreview.setFont(Theme.FONT_SMALL_BOLD);
        orderCostPreview.setForeground(Theme.TEXT_SECONDARY);
        orderCostPreview.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(orderCostPreview);
        card.add(Box.createVerticalStrut(8));
        placeOrderBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        placeOrderBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        placeOrderBtn.addActionListener(e -> handleSingleOrder());
        card.add(placeOrderBtn);

        card.add(Box.createVerticalGlue());
        return card;
    }

    private void styleFieldHeader(JLabel l) {
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.TEXT_SECONDARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private JSeparator divider() {
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        return sep;
    }

    private void populateCategories() {
        int prevIdx = Math.max(0, categoryFilter.getSelectedIndex());
        rebuildingFilter = true;
        categoryKeys.clear();
        categoryFilter.removeAllItems();

        categoryKeys.add("");
        categoryFilter.addItem(I18n.t("stock.allcat"));

        Set<String> cats = new LinkedHashSet<>();
        for (Product p : session.getProducts()) cats.add(p.getCategory());
        for (String c : cats) {
            categoryKeys.add(c);
            categoryFilter.addItem(I18n.category(c));
        }
        categoryFilter.setSelectedIndex(Math.min(prevIdx, categoryKeys.size() - 1));
        rebuildingFilter = false;
    }

    private void applyFilter() {
        int idx = categoryFilter.getSelectedIndex();
        String key = (idx >= 0 && idx < categoryKeys.size()) ? categoryKeys.get(idx) : "";
        List<Product> filtered = new ArrayList<>();
        for (Product p : session.getProducts()) {
            if (key.isEmpty() || p.getCategory().equals(key)) {
                filtered.add(p);
            }
        }
        String previousCode = selectedProduct == null ? null : selectedProduct.getCode();
        tableModel.setProducts(filtered);

        int restoreRow = 0;
        if (previousCode != null) {
            for (int i = 0; i < filtered.size(); i++) {
                if (filtered.get(i).getCode().equals(previousCode)) {
                    restoreRow = i;
                    break;
                }
            }
        }
        if (!filtered.isEmpty()) {
            table.setRowSelectionInterval(restoreRow, restoreRow);
            selectProduct(filtered.get(restoreRow));
        } else {
            selectedProduct = null;
            selNameLabel.setText(I18n.t("stock.select"));
            selMetaLabel.setText(I18n.t("stock.select.sub"));
        }
    }

    private void selectProduct(Product p) {
        selectedProduct = p;
        selNameLabel.setText(I18n.product(p.getName()));
        selMetaLabel.setText(I18n.tf("stock.meta",
                I18n.category(p.getCategory()), p.getShelfLife(), p.getReferencePrice()));
        selPricePreview.setText(p.getDiscount() > 0
                ? I18n.tf("stock.pays.off", p.getSellingPrice(), p.getDiscount())
                : I18n.tf("stock.pays", p.getSellingPrice()));
        priceSpinner.setValue(p.getPrice());
        discountSpinner.setValue(p.getDiscount());
        updateOrderPreview();
    }

    private void updateOrderPreview() {
        if (selectedProduct == null) {
            orderCostPreview.setText("-");
            return;
        }
        int qty = (int) orderQtySpinner.getValue();
        int unitCost = session.getCurrentEffects().purchasePrice(selectedProduct.getUnitCost());
        int total = qty * unitCost;
        boolean canAfford = total <= session.getCash();
        orderCostPreview.setText(I18n.tf("stock.total", Theme.formatMoney(total), unitCost)
                + (canAfford ? "" : I18n.t("stock.overbudget")));
        orderCostPreview.setForeground(canAfford ? Theme.TEXT_SECONDARY : Theme.DANGER);
    }

    private void handlePriceChange() {
        if (selectedProduct == null || session.isFinished()) return;
        int price = (int) priceSpinner.getValue();
        try {
            selectedProduct.setPrice(price);
            showStatus(I18n.tf("stock.msg.price",
                    I18n.product(selectedProduct.getName()), selectedProduct.getSellingPrice()), false);
            refreshAndNotify();
        } catch (InvalidPriceException e) {
            showStatus(I18n.t("stock.err.price"), true);
        }
    }

    private void handleDiscountChange() {
        if (selectedProduct == null || session.isFinished()) return;
        int percent = (int) discountSpinner.getValue();
        try {
            selectedProduct.setDailyDiscount(percent);
            showStatus(I18n.tf("stock.msg.disc",
                    I18n.product(selectedProduct.getName()), percent, selectedProduct.getSellingPrice()), false);
            refreshAndNotify();
        } catch (IllegalArgumentException e) {
            showStatus(e.getMessage(), true);
        }
    }

    private void handleSingleOrder() {
        if (selectedProduct == null || session.isFinished()) return;
        int qty = (int) orderQtySpinner.getValue();
        int unitCost = session.getCurrentEffects().purchasePrice(selectedProduct.getUnitCost());
        int total = qty * unitCost;

        int confirm = JOptionPane.showConfirmDialog(this,
                I18n.tf("stock.dlg.confirm.body", qty, I18n.product(selectedProduct.getName()),
                        unitCost, Theme.formatMoney(total)),
                I18n.t("stock.dlg.confirm.title"),
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            session.orderProduct(selectedProduct, qty);
            showStatus(I18n.tf("stock.msg.ordered", qty, I18n.product(selectedProduct.getName()),
                    Theme.formatMoney(total)), false);
            refreshAndNotify();
        } catch (InsufficientFundsException e) {
            showStatus(I18n.t("stock.err.funds"), true);
        }
    }

    private void openBulkDialog(boolean fillToTarget) {
        if (session.isFinished()) return;
        String title = I18n.t(fillToTarget ? "stock.dlg.target.title" : "stock.dlg.bulk.title");
        String label = I18n.t(fillToTarget ? "stock.dlg.target.lbl" : "stock.dlg.bulk.lbl");

        JSpinner amountSpinner = new JSpinner(new SpinnerNumberModel(fillToTarget ? 20 : 10, 1, 100, 1));
        amountSpinner.setFont(Theme.FONT_BODY);
        JLabel summaryLabel = new JLabel();
        summaryLabel.setFont(Theme.FONT_BODY_BOLD);

        Runnable updateSummary = () -> {
            int val = (int) amountSpinner.getValue();
            GameSession.OrderPreview preview = session.previewBulkOrder(val, fillToTarget);
            if (preview.totalUnits() == 0) {
                summaryLabel.setText(I18n.tf("stock.dlg.meet", val));
                summaryLabel.setForeground(Theme.TEXT_SECONDARY);
            } else {
                boolean affordable = preview.totalCost() <= session.getCash();
                summaryLabel.setText(I18n.tf("stock.dlg.preview",
                        preview.totalUnits(), Theme.formatMoney(preview.totalCost()))
                        + (affordable ? "" : I18n.t("stock.dlg.insufficient")));
                summaryLabel.setForeground(affordable ? Theme.PRIMARY : Theme.DANGER);
            }
        };
        amountSpinner.addChangeListener(e -> updateSummary.run());
        updateSummary.run();

        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 8));
        panel.add(new JLabel(label));
        panel.add(amountSpinner);
        panel.add(summaryLabel);
        panel.add(Theme.mutedLabel(I18n.tf("stock.dlg.avail", Theme.formatMoney(session.getCash()))));

        int res = JOptionPane.showConfirmDialog(this, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        int amount = (int) amountSpinner.getValue();
        try {
            GameSession.OrderPreview placed = session.placeBulkOrder(amount, fillToTarget);
            if (placed.totalUnits() == 0) {
                showStatus(I18n.t("stock.msg.noneed"), false);
            } else {
                showStatus(I18n.tf("stock.msg.bulk", placed.totalUnits(),
                        Theme.formatMoney(placed.totalCost())), false);
            }
            refreshAndNotify();
        } catch (InsufficientFundsException e) {
            showStatus(I18n.t("stock.err.funds"), true);
        }
    }

    private void showStatus(String message, boolean error) {
        statusBanner.setText(message);
        statusBanner.setForeground(error ? Theme.DANGER : Theme.PRIMARY);
        statusContainer.setBackground(error ? Theme.DANGER_SOFT : Theme.PRIMARY_SOFT);
        statusContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, error ? Theme.DANGER : Theme.PRIMARY),
                new EmptyBorder(8, 12, 8, 12)));
        statusContainer.setVisible(true);
    }

    public void clearStatus() {
        statusContainer.setVisible(false);
    }

    private void refreshAndNotify() {
        refresh();
        onStateChanged.run();
    }

    public void refresh() {
        filterLabel.setText(I18n.t("stock.category"));
        hintLabel.setText(I18n.t("stock.hint"));
        bulkOrderBtn.setText(I18n.t("stock.bulk"));
        restockTargetBtn.setText(I18n.t("stock.target"));
        lblRegularPrice.setText(I18n.t("stock.regular"));
        applyPriceBtn.setText(I18n.t("stock.saveprice"));
        lblDiscount.setText(I18n.t("stock.discount"));
        applyDiscountBtn.setText(I18n.t("stock.applydisc"));
        lblOrderUnits.setText(I18n.t("stock.orderunits"));
        placeOrderBtn.setText(I18n.t("stock.orderbtn"));

        populateCategories();
        tableModel.fireTableStructureChanged();
        StockCellRenderer renderer = new StockCellRenderer();
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        applyColumnWidths();
        applyFilter();

        boolean active = !session.isFinished();
        applyPriceBtn.setEnabled(active);
        applyDiscountBtn.setEnabled(active);
        placeOrderBtn.setEnabled(active);
        restockTargetBtn.setEnabled(active);
        bulkOrderBtn.setEnabled(active);
    }

    private class ProductTableModel extends AbstractTableModel {
        List<Product> visibleProducts = new ArrayList<>();

        void setProducts(List<Product> products) {
            this.visibleProducts = products;
            fireTableDataChanged();
        }

        @Override public int getRowCount() { return visibleProducts.size(); }
        @Override public int getColumnCount() { return 9; }

        @Override
        public String getColumnName(int col) {
            return switch (col) {
                case 0 -> I18n.t("stock.col.code");
                case 1 -> I18n.t("stock.col.product");
                case 2 -> I18n.t("stock.col.category");
                case 3 -> I18n.t("stock.col.cost");
                case 4 -> I18n.t("stock.col.ref");
                case 5 -> I18n.t("stock.col.price");
                case 6 -> I18n.t("stock.col.off");
                case 7 -> I18n.t("stock.col.qty");
                case 8 -> I18n.t("stock.col.exp");
                default -> "";
            };
        }

        @Override
        public Object getValueAt(int row, int col) {
            Product p = visibleProducts.get(row);
            int exp = session.getStock().nextExpiry(p.getCode());
            return switch (col) {
                case 0 -> p.getCode();
                case 1 -> I18n.product(p.getName());
                case 2 -> I18n.category(p.getCategory());
                case 3 -> session.getCurrentEffects().purchasePrice(p.getUnitCost()) + " TL";
                case 4 -> p.getReferencePrice() + " TL";
                case 5 -> p.getSellingPrice() + " TL";
                case 6 -> p.getDiscount() + "%";
                case 7 -> session.getStock().available(p.getCode());
                case 8 -> exp == 0 ? "-" : I18n.tf("ov.day.label", exp);
                default -> "";
            };
        }
    }

    private class StockCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int col) {
            Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            setHorizontalAlignment(col >= 3 ? SwingConstants.RIGHT : SwingConstants.LEFT);

            Product p = tableModel.visibleProducts.get(row);
            int qty = session.getStock().available(p.getCode());
            int exp = session.getStock().nextExpiry(p.getCode());

            if (!isSelected) {
                c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 252, 254));
                c.setForeground(Theme.TEXT_PRIMARY);
                if (col == 7 && qty == 0) {
                    c.setForeground(Theme.DANGER);
                    c.setBackground(Theme.DANGER_SOFT);
                } else if (col == 7 && qty <= 6) {
                    c.setForeground(Theme.WARNING);
                } else if (col == 8 && exp > 0 && exp <= session.getCurrentDay() && !session.isFinished()) {
                    c.setForeground(Theme.DANGER);
                    c.setBackground(Theme.DANGER_SOFT);
                } else if (col == 6 && p.getDiscount() > 0) {
                    c.setForeground(Theme.PRIMARY);
                }
            }
            setFont(col == 1 || (col == 7 && qty == 0) ? Theme.FONT_BODY_BOLD : Theme.FONT_BODY);
            return c;
        }
    }
}
