package com.restaurant.backend.model;

/** Menu categories, in the order they appear on the customer screen. */
public enum Category {
    RICE_MEALS("Rice Meals"),
    SILOG("Silog & Breakfast"),
    NOODLES_MAINS("Noodles & Mains"),
    MERIENDA_SIDES("Meryenda & Sides"),
    DRINKS_DESSERTS("Drinks & Desserts");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Combo boxes and tables show the friendly name. */
    @Override
    public String toString() {
        return displayName;
    }
}
