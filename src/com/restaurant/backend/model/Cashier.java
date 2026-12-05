package com.restaurant.backend.model;

/**
 * [MODULE 6 - Inheritance] Concrete subclass: Cashier → User → Person → Object.
 * [MODULE 9 - Polymorphism] Same method signatures as Manager, different behaviour.
 */
public class Cashier extends User {

    public Cashier(String username, String password, String fullName) {
        super(username, password, fullName, Role.CASHIER);
    }

    /** [MODULE 4] this(...) constructor chaining. */
    public Cashier(String username, String password) {
        this(username, password, "Front Cashier");
    }

    @Override
    public boolean canManageMenu() {
        return false;
    }

    @Override
    public boolean canProcessPayments() {
        return true;
    }

    @Override
    public String getWorkspaceName() {
        return "Orders & billing";
    }
}
