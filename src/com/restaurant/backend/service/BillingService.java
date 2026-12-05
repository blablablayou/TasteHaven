package com.restaurant.backend.service;

import com.restaurant.backend.data.MockDatabase;
import com.restaurant.backend.model.BillBreakdown;
import com.restaurant.backend.model.Billable;
import com.restaurant.backend.model.Discount;
import com.restaurant.backend.model.Identifiable;
import com.restaurant.backend.model.Money;
import com.restaurant.backend.model.NoDiscount;
import com.restaurant.backend.model.Order;
import com.restaurant.backend.model.PercentageDiscount;
import com.restaurant.backend.model.Receipt;
import com.restaurant.backend.model.User;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;

/**
 * Computes bills, takes payment and issues receipts.
 *
 * Computation order: subtotal, minus discount, plus service charge (on the discounted amount),
 * plus VAT (on discounted amount + service charge), giving the total.
 *
 * [MODULE 3 - Method Overloading] calculate(...) with 1, 2 or 4 arguments.
 * [MODULE 9 - Polymorphism] calculate() accepts any Billable (a Cart or an Order) and any
 *     Discount subclass. computeDeduction() is resolved at runtime.
 * [MODULE 2 - Static Fields] VAT_RATE, SERVICE_CHARGE_RATE and the receipt counter.
 */
public class BillingService extends ObservableService {

    public static final double VAT_RATE = 0.12;
    public static final double SERVICE_CHARGE_RATE = 0.10;

    private static int nextReceiptNumber = 1;

    private final OrderService orderService;

    public BillingService(MockDatabase db, OrderService orderService) {
        super(db);
        this.orderService = orderService;
    }

    // ---------------------------------------------------------- calculation

    public BillBreakdown calculate(Billable billable) {
        return calculate(billable, new NoDiscount(), false, false);
    }

    public BillBreakdown calculate(Billable billable, Discount discount) {
        return calculate(billable, discount, false, false);
    }

    public BillBreakdown calculate(Billable billable, Discount discount, boolean applyVat, boolean applyServiceCharge) {
        Discount d = (discount == null) ? new NoDiscount() : discount;   // upcast target
        double subtotal = billable.getSubtotal();
        double deduction = Money.round(Math.min(subtotal, d.computeDeduction(subtotal)));  // dynamic binding
        double discounted = subtotal - deduction;
        double service = applyServiceCharge ? Money.round(discounted * SERVICE_CHARGE_RATE) : 0;
        double vat = applyVat ? Money.round((discounted + service) * VAT_RATE) : 0;
        return new BillBreakdown(subtotal, d.describe(), deduction, service, vat);
    }

    /** Builds a custom % discount from what the cashier typed. */
    public Discount customDiscount(String percentText) {
        double pct;
        try {
            pct = Double.parseDouble(percentText == null ? "" : percentText.replace("%", "").trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Custom discount must be a number, like 10 for 10%.");
        }
        try {
            return new PercentageDiscount(pct);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
    }

    public double computeChange(double total, double cashTendered) {
        if (cashTendered < total) {
            throw new ValidationException("Cash is short by " + Money.format(total - cashTendered) + ".");
        }
        return Money.round(cashTendered - total);
    }

    // -------------------------------------------------------------- payment

    public Receipt settle(Order order, Discount discount, boolean applyVat, boolean applyServiceCharge,
                          double cashTendered, User cashier, String discountReference) {
        if (order == null) {
            throw new ValidationException("Select an order to charge.");
        }
        if (!order.isPending()) {
            throw new ValidationException(order.getId() + " is already "
                    + order.getStatus().getDisplayName().toLowerCase() + ".");
        }
        if (cashier == null || !cashier.canProcessPayments()) {
            throw new ValidationException("Only a signed-in cashier can take payment.");
        }
        Discount d = (discount == null) ? new NoDiscount() : discount;
        if (d.requiresIdVerification() && (discountReference == null || discountReference.isBlank())) {
            throw new ValidationException("Enter the Senior Citizen / PWD ID number to apply this discount.");
        }
        BillBreakdown bill = calculate(order, d, applyVat, applyServiceCharge);
        computeChange(bill.getTotal(), cashTendered);  // throws if short

        LocalDateTime now = LocalDateTime.now();
        order.markPaid(now);
        String receiptNo = Identifiable.formatId("OR-", nextReceiptNumber++, 6);
        Receipt receipt = new Receipt(receiptNo, order, bill,
                d.requiresIdVerification() ? discountReference : "", cashTendered, cashier.getFullName(), now);
        db.saveReceipt(receipt);
        fireChanged();
        orderService.notifyOrdersChanged();
        return receipt;
    }

    public Receipt findReceiptForOrder(String orderId) {
        for (Receipt r : db.getReceipts()) {
            if (r.getOrderId().equalsIgnoreCase(orderId)) {
                return r;
            }
        }
        return null;
    }

    public double getTotalSales() {
        double sum = 0;
        for (Receipt r : db.getReceipts()) {
            sum += r.getBill().getTotal();
        }
        return Money.round(sum);
    }

    public int getReceiptCount() {
        return db.getReceipts().size();
    }

    /** Writes the receipt as UTF-8 text so the peso sign survives. */
    public void exportReceipt(Receipt receipt, File file) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            out.write(receipt.toPlainText().replace("\n", System.lineSeparator()));
        }
    }
}
