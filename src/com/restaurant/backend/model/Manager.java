package com.restaurant.backend.model;

/**
 * [MODULE 6 - Inheritance] Concrete subclass: Manager → User → Person → Object.
 * [MODULE 9 - Polymorphism] Overrides the abstract permission methods (dynamic binding).
 * [MODULE 4 - Constructors] Overloaded constructors chained with this(...) and super(...).
 */
public class Manager extends User {

    public Manager(String username, String password, String fullName) {
        super(username, password, fullName, Role.MANAGER);
    }

    /** [MODULE 4] Delegates to the 3-arg constructor using this(...). */
    public Manager(String username, String password) {
        this(username, password, "Restaurant Manager");
    }

    @Override
    public boolean canManageMenu() {
        return true;
    }

    @Override
    public boolean canProcessPayments() {
        return false;
    }

    @Override
    public String getWorkspaceName() {
        return "Menu management";
    }
}
