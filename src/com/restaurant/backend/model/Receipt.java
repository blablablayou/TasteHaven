package com.restaurant.backend.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The official receipt for a paid order.
 *
 * [MODULE 5 - Encapsulation / Immutable Classes] final class, private final fields, no setters,
 *     and a defensive read-only copy of the item list. A receipt can never change after it is issued.
 */
public final class Receipt {

    public static final int WIDTH = 40;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd  hh:mm a");

    private final String receiptNo;
    private final String orderId;
    private final String customerName;
    private final OrderType orderType;
    private final List<OrderItem> items;
    private final BillBreakdown bill;
    private final String discountReference;
    private final double cashTendered;
    private final double change;
    private final String cashierName;
    private final LocalDateTime issuedAt;

    public Receipt(String receiptNo, Order order, BillBreakdown bill, String discountReference,
                   double cashTendered, String cashierName, LocalDateTime issuedAt) {
        this.receiptNo = receiptNo;
        this.orderId = order.getId();
        this.customerName = order.getCustomerName();
        this.orderType = order.getType();
        this.items = Collections.unmodifiableList(new ArrayList<>(order.getItems()));
        this.bill = bill;
        this.discountReference = discountReference == null ? "" : discountReference.trim();
        this.cashTendered = Money.round(cashTendered);
        this.change = Money.round(cashTendered - bill.getTotal());
        this.cashierName = cashierName;
        this.issuedAt = issuedAt;
    }

    public String getReceiptNo() { return receiptNo; }
    public String getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public OrderType getOrderType() { return orderType; }
    public List<OrderItem> getItems() { return items; }
    public BillBreakdown getBill() { return bill; }
    public String getDiscountReference() { return discountReference; }
    public double getCashTendered() { return cashTendered; }
    public double getChange() { return change; }
    public String getCashierName() { return cashierName; }
    public LocalDateTime getIssuedAt() { return issuedAt; }

    /** Builds the printable 40-column receipt. */
    public String toPlainText() {
        StringBuilder sb = new StringBuilder();
        String rule = "-".repeat(WIDTH);
        center(sb, "TASTEHAVEN");
        center(sb, "Home-style Filipino cooking");
        center(sb, "Quezon City, Philippines");
        sb.append(rule).append('\n');
        pair(sb, "OFFICIAL RECEIPT", receiptNo);
        pair(sb, "Order " + orderId, orderType.getDisplayName());
        sb.append("Guest: ").append(customerName).append('\n');
        sb.append("Date:  ").append(issuedAt.format(DATE)).append('\n');
        sb.append("Cashier: ").append(cashierName).append('\n');
        sb.append(rule).append('\n');
        for (OrderItem i : items) {
            wrap(sb, i.getQuantity() + " x " + i.getName());
            pair(sb, "    @ " + Money.format(i.getUnitPrice()), Money.format(i.getLineTotal()));
        }
        sb.append(rule).append('\n');
        pair(sb, "Subtotal", Money.format(bill.getSubtotal()));
        if (bill.hasDiscount()) {
            pair(sb, "Less: " + bill.getDiscountLabel(), "-" + Money.format(bill.getDiscountAmount()));
            if (!discountReference.isEmpty()) {
                sb.append("  ID no.: ").append(discountReference).append('\n');
            }
        }
        if (bill.getServiceCharge() > 0) {
            pair(sb, "Service charge 10%", Money.format(bill.getServiceCharge()));
        }
        if (bill.getVat() > 0) {
            pair(sb, "VAT 12%", Money.format(bill.getVat()));
        }
        sb.append("=".repeat(WIDTH)).append('\n');
        pair(sb, "TOTAL", Money.format(bill.getTotal()));
        pair(sb, "Cash", Money.format(cashTendered));
        pair(sb, "Change", Money.format(change));
        sb.append(rule).append('\n');
        center(sb, "Salamat po! Balik kayo ulit.");
        center(sb, "Keep this receipt for your records.");
        return sb.toString();
    }

    // ---- formatting helpers (private: an internal detail of this class) ----

    private static void center(StringBuilder sb, String text) {
        int pad = Math.max(0, (WIDTH - text.length()) / 2);
        sb.append(" ".repeat(pad)).append(text).append('\n');
    }

    private static void pair(StringBuilder sb, String left, String right) {
        int space = WIDTH - left.length() - right.length();
        if (space < 1) {
            sb.append(left).append('\n');
            space = WIDTH - right.length();
            left = "";
        }
        sb.append(left).append(" ".repeat(Math.max(1, space))).append(right).append('\n');
    }

    private static void wrap(StringBuilder sb, String text) {
        String line = "";
        for (String word : text.split(" ")) {
            if (!line.isEmpty() && line.length() + 1 + word.length() > WIDTH) {
                sb.append(line).append('\n');
                line = "  " + word;
            } else {
                line = line.isEmpty() ? word : line + " " + word;
            }
        }
        sb.append(line).append('\n');
    }
}
