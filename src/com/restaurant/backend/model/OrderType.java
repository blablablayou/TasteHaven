package com.restaurant.backend.model;

/** Where the guest will eat. */
public enum OrderType {
    DINE_IN("Dine-in"),
    TAKE_OUT("Take-out");

    private final String displayName;

    OrderType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
