package com.restaurant.backend.model;

/**
 * One line of a placed order: a snapshot of the dish at the moment it was ordered.
 *
 * [MODULE 5 - Encapsulation / Immutable Classes] final class, private final fields and
 *     no setters. Editing the menu later never changes an order already placed.
 */
public final class OrderItem {

    private final String menuItemId;
    private final String name;
    private final double unitPrice;
    private final int quantity;

    public OrderItem(String menuItemId, String name, double unitPrice, int quantity) {
        this.menuItemId = menuItemId;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    /** [MODULE 4] Convenience constructor that copies from a live MenuItem. */
    public OrderItem(MenuItem item, int quantity) {
        this(item.getId(), item.getName(), item.getPrice(), quantity);
    }

    public String getMenuItemId() {
        return menuItemId;
    }

    public String getName() {
        return name;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getLineTotal() {
        return Money.round(unitPrice * quantity);
    }
}
