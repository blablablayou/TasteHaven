package com.restaurant.backend.model;

/**
 * A staff account that can sign in.
 *
 * [MODULE 6 - Inheritance] Extends Person (gets getFullName/toString) and is itself
 *     extended by Manager and Cashier.
 * [MODULE 7 - Abstract Classes] Still abstract: it adds permission methods that each concrete role must implement.
 * [MODULE 8 - Interfaces] Implements Identifiable (the username is the ID).
 * [MODULE 5 - Encapsulation] The password is private, with no getter. Callers can only ask
 *     checkPassword(), so the secret never leaves the object.
 */
public abstract class User extends Person implements Identifiable {

    private final String username;
    private final String password;
    private final Role role;

    /** [MODULE 6] super(fullName) must be the first statement. */
    protected User(String username, String password, String fullName, Role role) {
        super(fullName);
        this.username = username;
        this.password = password;
        this.role = role;
    }

    @Override
    public String getId() {
        return username;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    /** [MODULE 1] A boolean-returning method named as a verb phrase. */
    public boolean checkPassword(String attempt) {
        return attempt != null && password.equals(attempt);
    }

    /** [MODULE 9] Implemented by Person's abstract method, using the role. */
    @Override
    public String getRoleTitle() {
        return role.getDisplayName();
    }

    // [MODULE 7] Abstract methods each role must define.
    public abstract boolean canManageMenu();

    public abstract boolean canProcessPayments();

    public abstract String getWorkspaceName();
}
