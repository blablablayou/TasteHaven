package com.restaurant.backend.model;

/**
 * Base type for every discount the cashier can apply.
 *
 * [MODULE 7 - Abstract Classes] computeDeduction() is abstract, while getLabel() and describe() are concrete.
 *     The class is not final, because an abstract class must be extendable.
 * [MODULE 9 - Polymorphism] BillingService holds a {@code Discount} reference and calls
 *     computeDeduction(); the JVM picks NoDiscount, PercentageDiscount or SeniorPwdDiscount at runtime.
 */
public abstract class Discount {

    private final String label;

    protected Discount(String label) {
        this.label = label;
    }

    /** @return the peso amount to subtract from the given subtotal */
    public abstract double computeDeduction(double subtotal);

    /** [MODULE 1] final: the label is fixed for every subclass. */
    public final String getLabel() {
        return label;
    }

    /** Subclasses override this to require an ID (for example, a Senior/PWD card). */
    public boolean requiresIdVerification() {
        return false;
    }

    /** Text printed on the receipt. Subclasses may extend it. */
    public String describe() {
        return label;
    }

    @Override
    public String toString() {
        return describe();
    }
}
