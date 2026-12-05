package com.restaurant.backend.model;

/**
 * [MODULE 8 - Interfaces] Something that can be billed: a customer's Cart and a placed Order.
 * BillingService works with this type, so it can price either one (see MODULE 9).
 */
public interface Billable {

    /** Interface constant: implicitly public, static and final. */
    String CURRENCY_SYMBOL = "₱";

    double getSubtotal();

    int getItemCount();

    /** Default method shared by all implementers. */
    default boolean isEmpty() {
        return getItemCount() == 0;
    }

    /** Default method that relies on the abstract one above. */
    default String getFormattedSubtotal() {
        return Money.format(getSubtotal());
    }
}
