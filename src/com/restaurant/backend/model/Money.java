package com.restaurant.backend.model;

import java.text.DecimalFormat;

/**
 * Peso formatting and rounding helpers.
 *
 * [MODULE 2 - Static Methods and Fields] A utility class: every member is static, so callers
 *     never create an object (Money.format(165) rather than new Money().format(165)).
 * [MODULE 1 - Designing Methods] The class is final and the constructor private, so
 *     it can be neither extended nor instantiated.
 */
public final class Money {

    private static final DecimalFormat FORMAT = new DecimalFormat("#,##0.00");

    private Money() { }

    /** Rounds to centavos (2 decimal places). */
    public static double round(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    /** [MODULE 3 - Method Overloading] format(double) and format(double, boolean). */
    public static String format(double amount) {
        return format(amount, true);
    }

    public static String format(double amount, boolean withSymbol) {
        String digits = FORMAT.format(round(amount));
        return withSymbol ? Billable.CURRENCY_SYMBOL + digits : digits;
    }
}
