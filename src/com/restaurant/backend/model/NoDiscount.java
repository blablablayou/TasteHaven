package com.restaurant.backend.model;

/** [MODULE 9] The "no discount" case, as an object instead of a null check. */
public class NoDiscount extends Discount {

    public NoDiscount() {
        super("No discount");
    }

    @Override
    public double computeDeduction(double subtotal) {
        return 0;
    }
}
