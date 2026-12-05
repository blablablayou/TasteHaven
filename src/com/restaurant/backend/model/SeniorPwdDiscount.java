package com.restaurant.backend.model;

/**
 * The 20% discount for Senior Citizens and Persons with Disability.
 *
 * [MODULE 6 - Inheritance] Three levels: SeniorPwdDiscount → PercentageDiscount → Discount.
 * [MODULE 9 - Polymorphism] Overrides requiresIdVerification() and extends describe()
 *     with super.describe() + "...", the same pattern as the module's
 *     {@code return super.message() + " Overriding";} example.
 */
public class SeniorPwdDiscount extends PercentageDiscount {

    public static final double RATE_PERCENT = 20;

    public SeniorPwdDiscount() {
        super("Senior/PWD", RATE_PERCENT);
    }

    @Override
    public boolean requiresIdVerification() {
        return true;
    }

    /** Calls the parent version with super.describe(), then adds to it. */
    @Override
    public String describe() {
        return super.describe() + " (ID)";
    }
}
