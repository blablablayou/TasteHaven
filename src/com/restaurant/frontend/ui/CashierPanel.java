package com.restaurant.frontend.ui;

import com.restaurant.backend.model.BillBreakdown;
import com.restaurant.backend.model.Cashier;
import com.restaurant.backend.model.Discount;
import com.restaurant.backend.model.Money;
import com.restaurant.backend.model.NoDiscount;
import com.restaurant.backend.model.Order;
import com.restaurant.backend.model.OrderItem;
import com.restaurant.backend.model.OrderStatus;
import com.restaurant.backend.model.Receipt;
import com.restaurant.backend.model.SeniorPwdDiscount;
import com.restaurant.backend.service.BillingService;
import com.restaurant.backend.service.MenuService;
import com.restaurant.backend.service.OrderService;
import com.restaurant.backend.service.ValidationException;
import com.restaurant.frontend.dialog.ReceiptDialog;
import com.restaurant.frontend.theme.Badge;
import com.restaurant.frontend.theme.ChipToggle;
import com.restaurant.frontend.theme.HintTextField;
import com.restaurant.frontend.theme.PillButton;
import com.restaurant.frontend.theme.RoundedPanel;
import com.restaurant.frontend.theme.ScrollableColumn;
import com.restaurant.frontend.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Cashier workspace: pick a pending order (or create a walk-in), bill it, take cash, print a receipt.
 *
 * [MODULE 9 - Polymorphism] buildDiscount() returns a {@code Discount}. The concrete object may be a
 *     NoDiscount, SeniorPwdDiscount or PercentageDiscount, and BillingService treats them all the same.
 */
public class CashierPanel extends JPanel {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private final OrderService orderService;
    private final BillingService billingService;
    private final MenuService menuService;
    private Cashier cashier;

    private OrderStatus filter = OrderStatus.PENDING;
    private ChipToggle pendingChip;
    private final OrdersTableModel tableModel = new OrdersTableModel();
    private final JTable table = new JTable(tableModel);
    private Order selected;
    private OrderStatus shownStatusOf;
    private boolean suppressSelection;

    // ---- billing widgets
    private final CardLayout billCards = new CardLayout();
    private final JPanel billHost = new JPanel(billCards);
    private final JLabel orderTitle = UITheme.label(" ", UITheme.TITLE);
    private final JPanel orderBadgeHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
    private final JLabel orderMeta = UITheme.label(" ", UITheme.SMALL, UITheme.MUTED);
    private final JPanel itemList = new JPanel();
    private final JRadioButton noDiscount = radio("None");
    private final JRadioButton seniorDiscount = radio("Senior / PWD 20%");
    private final JRadioButton customDiscount = radio("Custom %");
    private final JTextField customPercent = new JTextField(4);
    private final HintTextField idField = new HintTextField("SC / PWD ID number", 12);
    private final JCheckBox vatBox = new JCheckBox("Add VAT (12%)");
    private final JCheckBox serviceBox = new JCheckBox("Add service charge (10%)");
    private final JLabel subtotalValue = valueLabel();
    private final JLabel discountCaption = UITheme.label("Discount", UITheme.BODY, UITheme.MUTED);
    private final JLabel discountValue = valueLabel();
    private final JLabel serviceValue = valueLabel();
    private final JLabel vatValue = valueLabel();
    private final JLabel totalValue = UITheme.label(Money.format(0), UITheme.TOTAL, UITheme.INK);
    private final JTextField cashField = new JTextField();
    private final JLabel changeLabel = UITheme.label(" ", UITheme.BODY_BOLD, UITheme.MUTED);
    private final JLabel discountNote = UITheme.label(" ", UITheme.SMALL, UITheme.DANGER);
    private final PillButton chargeButton = new PillButton("Charge", PillButton.Variant.PRIMARY);
    private final PillButton cancelButton = new PillButton("Cancel order", PillButton.Variant.DANGER);
    private final PillButton receiptButton = new PillButton("View receipt", PillButton.Variant.STAFF);
    private final List<JComponent> paymentControls = new ArrayList<>();

    public CashierPanel(OrderService orderService, BillingService billingService, MenuService menuService) {
        super(new BorderLayout(16, 0));
        this.orderService = orderService;
        this.billingService = billingService;
        this.menuService = menuService;
        setBackground(UITheme.BACKGROUND);
        setBorder(UITheme.padding(20, 24, 20, 24));

        add(buildOrdersCard(), BorderLayout.CENTER);
        add(buildBillingCard(), BorderLayout.EAST);

        orderService.addChangeListener(this::refreshOrders);
        refreshOrders();
    }

    /** Called by MainFrame after sign-in. [MODULE 9] Receives the downcast Cashier. */
    public void setCashier(Cashier cashier) {
        this.cashier = cashier;
    }

    // ================================================================ orders list

    private JComponent buildOrdersCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12));
        card.setBorder(UITheme.padding(16, 16, 16, 16));

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.add(UITheme.label("Orders", UITheme.TITLE), BorderLayout.WEST);

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        chips.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        addFilterChip(chips, group, "Waiting to pay", OrderStatus.PENDING, true);
        addFilterChip(chips, group, "Paid", OrderStatus.PAID, false);
        addFilterChip(chips, group, "Cancelled", OrderStatus.CANCELLED, false);
        addFilterChip(chips, group, "All", null, false);
        top.add(chips, BorderLayout.CENTER);

        PillButton walkIn = new PillButton("New walk-in order", PillButton.Variant.ACCENT);
        walkIn.addActionListener(e -> openWalkIn());
        top.add(walkIn, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] widths = {90, 80, 170, 80, 60, 100, 110};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getColumnModel().getColumn(4).setCellRenderer(UITheme.rightRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(UITheme.rightRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer((t, value, sel, focus, row, col) -> {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 7));
            cell.setBackground(sel ? UITheme.PRIMARY_SOFT : UITheme.SURFACE);
            cell.add(UITheme.statusBadge((OrderStatus) value));
            return cell;
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !suppressSelection) {
                int row = table.getSelectedRow();
                showOrder(row < 0 ? null : tableModel.orderAt(table.convertRowIndexToModel(row)));
            }
        });
        card.add(UITheme.scroll(table), BorderLayout.CENTER);
        return card;
    }

    private void addFilterChip(JPanel row, ButtonGroup group, String text, OrderStatus status, boolean selected) {
        ChipToggle chip = new ChipToggle(text);
        chip.setSelected(selected);
        chip.addActionListener(e -> {
            filter = status;
            refreshOrders();
        });
        group.add(chip);
        row.add(chip);
        if (status == OrderStatus.PENDING) {
            pendingChip = chip;
        }
    }

    /**
     * Reloads the list. If the order being billed is still listed and unchanged, the cashier's
     * half-entered discount and cash are kept (a new customer order must not wipe them).
     */
    private void refreshOrders() {
        Order keep = selected;
        OrderStatus shownStatus = shownStatusOf;
        suppressSelection = true;
        tableModel.setOrders(orderService.getOrders(filter));
        int row = keep == null ? -1 : tableModel.indexOf(keep);
        if (row >= 0) {
            table.getSelectionModel().setSelectionInterval(row, row);
        }
        suppressSelection = false;
        if (row < 0) {
            showOrder(null);
        } else if (keep.getStatus() != shownStatus) {
            showOrder(keep);
        }
    }

    private void selectOrder(String id) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (tableModel.orderAt(i).hasId(id)) {
                table.getSelectionModel().setSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                showOrder(tableModel.orderAt(i));
                return;
            }
        }
    }

    // ================================================================ billing card

    private JComponent buildBillingCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.setPreferredSize(new Dimension(430, 0));
        card.setBorder(UITheme.padding(4, 4, 4, 4));

        JPanel empty = new JPanel(new BorderLayout());
        empty.setOpaque(false);
        JLabel hint = UITheme.label("<html><div style='text-align:center'>Select an order on the left to bill it,<br>"
                + "or start a walk-in order.</div></html>", UITheme.BODY, UITheme.MUTED);
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        empty.add(hint, BorderLayout.CENTER);

        billHost.setOpaque(false);
        billHost.add(empty, "empty");
        JPanel detail = new JPanel(new BorderLayout());
        detail.setOpaque(false);
        detail.add(UITheme.scroll(buildBillDetail()), BorderLayout.CENTER);
        detail.add(buildBillActions(), BorderLayout.SOUTH);
        billHost.add(detail, "detail");
        card.add(billHost, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildBillDetail() {
        JPanel p = new ScrollableColumn();
        p.setBackground(UITheme.SURFACE);
        p.setBorder(UITheme.padding(14, 18, 8, 18));

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(orderTitle, BorderLayout.WEST);
        orderBadgeHolder.setOpaque(false);
        head.add(orderBadgeHolder, BorderLayout.EAST);
        p.add(left(head));
        p.add(left(orderMeta));
        p.add(Box.createVerticalStrut(12));

        itemList.setLayout(new BoxLayout(itemList, BoxLayout.Y_AXIS));
        itemList.setOpaque(false);
        itemList.setAlignmentX(Component.LEFT_ALIGNMENT);   // no height cap: it grows with the order
        p.add(itemList);
        p.add(Box.createVerticalStrut(14));

        // ---- discount
        p.add(left(section("Discount")));
        ButtonGroup dg = new ButtonGroup();
        dg.add(noDiscount);
        dg.add(seniorDiscount);
        dg.add(customDiscount);
        noDiscount.setSelected(true);
        JPanel radios = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        radios.setOpaque(false);
        radios.add(noDiscount);
        radios.add(seniorDiscount);
        radios.add(customDiscount);
        UITheme.styleField(customPercent);
        customPercent.setPreferredSize(new Dimension(64, 34));
        radios.add(customPercent);
        p.add(left(radios));
        idField.setPreferredSize(new Dimension(220, 34));
        JPanel idRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        idRow.setOpaque(false);
        idRow.add(idField);
        p.add(left(idRow));
        p.add(left(discountNote));
        p.add(Box.createVerticalStrut(8));

        // ---- charges
        p.add(left(section("Charges")));
        JPanel chargeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        chargeRow.setOpaque(false);
        for (JCheckBox box : new JCheckBox[]{vatBox, serviceBox}) {
            box.setOpaque(false);
            box.setFont(UITheme.BODY);
            box.setForeground(UITheme.INK);
            box.addActionListener(e -> recompute());
            chargeRow.add(box);
        }
        p.add(left(chargeRow));
        p.add(Box.createVerticalStrut(10));

        // ---- breakdown
        JPanel lines = new JPanel(new GridLayout(0, 2, 0, 6));
        lines.setOpaque(false);
        lines.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.LINE), UITheme.padding(12, 0, 4, 0)));
        lines.add(UITheme.label("Subtotal", UITheme.BODY, UITheme.MUTED));
        lines.add(subtotalValue);
        lines.add(discountCaption);
        lines.add(discountValue);
        lines.add(UITheme.label("Service charge", UITheme.BODY, UITheme.MUTED));
        lines.add(serviceValue);
        lines.add(UITheme.label("VAT", UITheme.BODY, UITheme.MUTED));
        lines.add(vatValue);
        p.add(left(lines));
        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.add(UITheme.label("Total due", UITheme.HEADING), BorderLayout.WEST);
        totalValue.setHorizontalAlignment(SwingConstants.RIGHT);
        totalRow.add(totalValue, BorderLayout.EAST);
        p.add(left(totalRow));
        p.add(Box.createVerticalStrut(12));


        // ---- live recalculation
        DocumentListener live = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { recompute(); }
            @Override public void removeUpdate(DocumentEvent e) { recompute(); }
            @Override public void changedUpdate(DocumentEvent e) { recompute(); }
        };
        customPercent.getDocument().addDocumentListener(live);
        cashField.getDocument().addDocumentListener(live);
        for (JRadioButton r : new JRadioButton[]{noDiscount, seniorDiscount, customDiscount}) {
            r.addActionListener(e -> recompute());
        }
        customPercent.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                customDiscount.setSelected(true);
                recompute();
            }
        });

        paymentControls.addAll(List.of(noDiscount, seniorDiscount, customDiscount, customPercent, idField,
                vatBox, serviceBox, cashField));
        return p;
    }

    /** Fixed footer under the scrolling bill, so Charge is always on screen. */
    private JComponent buildBillActions() {
        chargeButton.setFont(UITheme.HEADING);
        chargeButton.setPreferredSize(new Dimension(0, 46));
        chargeButton.addActionListener(e -> charge());
        cancelButton.addActionListener(e -> cancelSelected());
        receiptButton.addActionListener(e -> showReceiptForSelected());
        JPanel actions = new JPanel(new BorderLayout(8, 8));
        actions.setBackground(UITheme.SURFACE);
        actions.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.LINE), UITheme.padding(12, 18, 14, 18)));
        UITheme.styleField(cashField);
        cashField.setFont(UITheme.HEADING);
        cashField.setPreferredSize(new Dimension(140, 40));
        JPanel cashRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        cashRow.setOpaque(false);
        cashRow.add(cashField);
        cashRow.add(quickCash("Exact", -1));
        cashRow.add(quickCash("₱500", 500));
        cashRow.add(quickCash("₱1,000", 1000));
        JPanel pay = new JPanel(new BorderLayout(0, 6));
        pay.setOpaque(false);
        pay.add(section("Cash received"), BorderLayout.NORTH);
        pay.add(cashRow, BorderLayout.CENTER);
        pay.add(changeLabel, BorderLayout.SOUTH);
        actions.add(pay, BorderLayout.NORTH);
        actions.add(cancelButton, BorderLayout.WEST);
        actions.add(chargeButton, BorderLayout.CENTER);
        actions.add(receiptButton, BorderLayout.SOUTH);
        return actions;
    }

    private PillButton quickCash(String text, double amount) {
        PillButton b = new PillButton(text, PillButton.Variant.GHOST);
        b.setFont(UITheme.SMALL_BOLD);
        b.setBorder(UITheme.padding(8, 10, 8, 10));
        b.addActionListener(e -> {
            if (selected == null) return;
            double value = amount < 0 ? currentBill().getTotal() : amount;
            cashField.setText(Money.format(value, false).replace(",", ""));
        });
        paymentControls.add(b);
        return b;
    }

    private void showOrder(Order order) {
        selected = order;
        shownStatusOf = order == null ? null : order.getStatus();
        if (order == null) {
            table.clearSelection();
            billCards.show(billHost, "empty");
            return;
        }
        orderTitle.setText(order.getId());
        orderTitle.revalidate();
        orderBadgeHolder.removeAll();
        Badge badge = UITheme.statusBadge(order.getStatus());
        orderBadgeHolder.add(badge);
        orderMeta.setText(order.getCustomerName() + ", " + order.getType().getDisplayName()
                + ", placed " + order.getCreatedAt().format(TIME));

        itemList.removeAll();
        for (OrderItem i : order.getItems()) {
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            row.setBorder(UITheme.padding(3, 0, 3, 0));
            row.add(UITheme.label(i.getQuantity() + " × " + i.getName(), UITheme.BODY), BorderLayout.CENTER);
            row.add(UITheme.label(Money.format(i.getLineTotal()), UITheme.BODY), BorderLayout.EAST);
            itemList.add(row);
        }

        // reset the payment inputs for a fresh order
        noDiscount.setSelected(true);
        customPercent.setText("");
        idField.setText("");
        vatBox.setSelected(false);
        serviceBox.setSelected(false);
        cashField.setText("");

        boolean pending = order.isPending();
        for (JComponent c : paymentControls) {
            c.setEnabled(pending);
        }
        chargeButton.setVisible(pending);
        cancelButton.setVisible(pending);
        receiptButton.setVisible(order.getStatus() == OrderStatus.PAID);

        if (order.getStatus() == OrderStatus.PAID) {
            Receipt r = billingService.findReceiptForOrder(order.getId());
            if (r != null) {
                showBreakdown(r.getBill());
                changeLabel.setForeground(UITheme.MUTED);
                changeLabel.setText("Paid " + Money.format(r.getCashTendered()) + ", change "
                        + Money.format(r.getChange()) + " (" + r.getReceiptNo() + ")");
            }
        } else {
            recompute();
        }
        billCards.show(billHost, "detail");
        billHost.revalidate();
        billHost.repaint();
    }

    /** [MODULE 9] Returns the base type Discount; the object is one of three subclasses. */
    private Discount buildDiscount() {
        if (seniorDiscount.isSelected()) {
            return new SeniorPwdDiscount();
        }
        if (customDiscount.isSelected()) {
            return billingService.customDiscount(customPercent.getText());   // may throw
        }
        return new NoDiscount();
    }

    private BillBreakdown currentBill() {
        Discount d;
        try {
            d = buildDiscount();
        } catch (ValidationException ex) {
            d = new NoDiscount();
        }
        return billingService.calculate(selected, d, vatBox.isSelected(), serviceBox.isSelected());
    }

    private void recompute() {
        if (selected == null || !selected.isPending()) {
            return;
        }
        idField.setEnabled(seniorDiscount.isSelected());
        customPercent.setEnabled(true);
        discountNote.setText(" ");
        if (customDiscount.isSelected()) {
            try {
                buildDiscount();
            } catch (ValidationException ex) {
                discountNote.setText(customPercent.getText().isBlank() ? "Type a percentage, like 10." : ex.getMessage());
            }
        }
        BillBreakdown bill = currentBill();
        showBreakdown(bill);

        String cashText = cashField.getText().trim();
        if (cashText.isEmpty()) {
            changeLabel.setForeground(UITheme.MUTED);
            changeLabel.setText("Enter the cash received to see the change.");
            chargeButton.setText("Charge " + Money.format(bill.getTotal()));
            return;
        }
        try {
            double cash = parseCash(cashText);
            if (cash < bill.getTotal()) {
                changeLabel.setForeground(UITheme.DANGER);
                changeLabel.setText("Short by " + Money.format(bill.getTotal() - cash));
            } else {
                changeLabel.setForeground(UITheme.SUCCESS);
                changeLabel.setText("Change " + Money.format(cash - bill.getTotal()));
            }
        } catch (NumberFormatException ex) {
            changeLabel.setForeground(UITheme.DANGER);
            changeLabel.setText("Cash must be a number, like 500.");
        }
        chargeButton.setText("Charge " + Money.format(bill.getTotal()));
    }

    private void showBreakdown(BillBreakdown bill) {
        subtotalValue.setText(Money.format(bill.getSubtotal()));
        discountCaption.setText(bill.hasDiscount() ? "Less " + bill.getDiscountLabel() : "Discount");
        discountValue.setText(bill.hasDiscount() ? "−" + Money.format(bill.getDiscountAmount()) : Money.format(0));
        serviceValue.setText(Money.format(bill.getServiceCharge()));
        vatValue.setText(Money.format(bill.getVat()));
        totalValue.setText(Money.format(bill.getTotal()));
    }

    private static double parseCash(String text) {
        return Double.parseDouble(text.replace("₱", "").replace(",", "").trim());
    }

    // ================================================================ actions

    private void charge() {
        if (selected == null) {
            return;
        }
        String cashText = cashField.getText().trim();
        if (cashText.isEmpty()) {
            warn("Enter the cash received from the guest.");
            cashField.requestFocusInWindow();
            return;
        }
        double cash;
        try {
            cash = parseCash(cashText);
        } catch (NumberFormatException ex) {
            warn("Cash must be a number, like 500 or 1000.");
            cashField.requestFocusInWindow();
            return;
        }
        try {
            Receipt receipt = billingService.settle(selected, buildDiscount(), vatBox.isSelected(),
                    serviceBox.isSelected(), cash, cashier, idField.getText());
            openReceipt(receipt);
        } catch (ValidationException ex) {
            warn(ex.getMessage());
        }
    }

    private void cancelSelected() {
        if (selected == null) {
            return;
        }
        Object[] choices = {"Cancel order", "Keep order"};
        int answer = JOptionPane.showOptionDialog(this,
                "Cancel " + selected.getId() + " for " + selected.getCustomerName() + "?\nThe guest will need to order again.",
                "Cancel order", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, choices, choices[1]);
        if (answer == 0) {
            try {
                orderService.cancelOrder(selected.getId());
            } catch (ValidationException ex) {
                warn(ex.getMessage());
            }
        }
    }

    private void showReceiptForSelected() {
        if (selected == null) return;
        Receipt r = billingService.findReceiptForOrder(selected.getId());
        if (r != null) {
            openReceipt(r);
        }
    }

    private void openReceipt(Receipt receipt) {
        new ReceiptDialog(SwingUtilities.getWindowAncestor(this), receipt, billingService).setVisible(true);
    }

    /** Opens the customer ordering screen in a dialog, for guests ordering at the counter. */
    private void openWalkIn() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "New walk-in order", JDialog.ModalityType.APPLICATION_MODAL);
        CustomerOrderPanel[] holder = new CustomerOrderPanel[1];
        holder[0] = new CustomerOrderPanel(menuService, orderService, CustomerOrderPanel.Mode.WALK_IN, order -> {
            dialog.dispose();
            filter = OrderStatus.PENDING;
            pendingChip.setSelected(true);
            refreshOrders();
            selectOrder(order.getId());
        }, null);
        dialog.setContentPane(holder[0]);
        dialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) { holder[0].detach(); }
        });
        dialog.setSize(1100, 700);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Can't complete payment", JOptionPane.WARNING_MESSAGE);
    }

    // ================================================================ helpers

    private static JRadioButton radio(String text) {
        JRadioButton r = new JRadioButton(text);
        r.setOpaque(false);
        r.setFont(UITheme.BODY);
        r.setForeground(UITheme.INK);
        return r;
    }

    private static JLabel valueLabel() {
        JLabel l = UITheme.label(Money.format(0), UITheme.BODY, UITheme.INK);
        l.setHorizontalAlignment(SwingConstants.RIGHT);
        return l;
    }

    private static JLabel section(String text) {
        JLabel l = UITheme.label(text, UITheme.SMALL_BOLD, UITheme.STAFF);
        l.setBorder(UITheme.padding(4, 0, 4, 0));
        return l;
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height + 4));
        return c;
    }

    // ================================================================ table model

    private static class OrdersTableModel extends AbstractTableModel {
        private static final String[] COLUMNS = {"Order", "Placed", "Guest", "Type", "Items", "Subtotal", "Status"};
        private List<Order> orders = new ArrayList<>();

        void setOrders(List<Order> orders) {
            this.orders = orders;
            fireTableDataChanged();
        }

        Order orderAt(int row) {
            return orders.get(row);
        }

        int indexOf(Order order) {
            return orders.indexOf(order);
        }

        @Override public int getRowCount() { return orders.size(); }
        @Override public int getColumnCount() { return COLUMNS.length; }
        @Override public String getColumnName(int c) { return COLUMNS[c]; }

        @Override
        public Object getValueAt(int row, int col) {
            Order o = orders.get(row);
            return switch (col) {
                case 0 -> o.getId();
                case 1 -> o.getCreatedAt().format(TIME);
                case 2 -> o.getCustomerName();
                case 3 -> o.getType().getDisplayName();
                case 4 -> o.getItemCount();
                case 5 -> o.getFormattedSubtotal();
                default -> o.getStatus();
            };
        }
    }
}
