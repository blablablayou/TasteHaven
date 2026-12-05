package com.restaurant.backend.model;

/**
 * A discount of a fixed percentage of the subtotal (the cashier's "custom %").
 *
 * [MODULE 6 - Inheritance] Extends Discount and is extended by SeniorPwdDiscount.
 * [MODULE 9 - Polymorphism] Overrides computeDeduction() and describe().
 */
public class PercentageDiscount extends Discount {

    private final double percent;

    public PercentageDiscount(String label, double percent) {
        super(label);
        if (percent <= 0 || percent > 100) {
            throw new IllegalArgumentException("Discount must be more than 0% and at most 100%.");
        }
        this.percent = percent;
    }

    /** [MODULE 4] this(...) chaining with a default label. */
    public PercentageDiscount(double percent) {
        this("Custom discount", percent);
    }

    public double getPercent() {
        return percent;
    }

    @Override
    public double computeDeduction(double subtotal) {
        return Money.round(subtotal * percent / 100.0);
    }

    @Override
    public String describe() {
        String pct = (percent == Math.floor(percent)) ? String.valueOf((int) percent) : String.valueOf(percent);
        return getLabel() + " " + pct + "%";
    }
}
