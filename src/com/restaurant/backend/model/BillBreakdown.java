package com.restaurant.backend.model;

/**
 * The computed amounts of a bill, before payment.
 *
 * [MODULE 5 - Immutable Classes] final class with only final fields and getters.
 *     Once computed, a breakdown cannot be tampered with.
 */
public final class BillBreakdown {

    private final double subtotal;
    private final String discountLabel;
    private final double discountAmount;
    private final double serviceCharge;
    private final double vat;
    private final double total;

    public BillBreakdown(double subtotal, String discountLabel, double discountAmount,
                         double serviceCharge, double vat) {
        this.subtotal = Money.round(subtotal);
        this.discountLabel = discountLabel;
        this.discountAmount = Money.round(discountAmount);
        this.serviceCharge = Money.round(serviceCharge);
        this.vat = Money.round(vat);
        this.total = Money.round(this.subtotal - this.discountAmount + this.serviceCharge + this.vat);
    }

    public double getSubtotal() {
        return subtotal;
    }

    public String getDiscountLabel() {
        return discountLabel;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public double getServiceCharge() {
        return serviceCharge;
    }

    public double getVat() {
        return vat;
    }

    public double getTotal() {
        return total;
    }

    public boolean hasDiscount() {
        return discountAmount > 0;
    }
}
