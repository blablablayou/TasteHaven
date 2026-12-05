package com.restaurant.backend.model;

/** Staff roles. Each one routes to its own workspace in the UI. */
public enum Role {
    MANAGER("Manager"),
    CASHIER("Cashier");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
