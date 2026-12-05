package com.restaurant.backend.model;

/**
 * [MODULE 8 - Interfaces] Anything in the system that has a unique reference ID.
 * Shows an abstract method, a default method and a static method in one interface.
 */
public interface Identifiable {

    /** Implicitly public and abstract. */
    String getId();

    /** Default method: inherited by every implementing class (MenuItem, Order, User). */
    default boolean hasId(String otherId) {
        return otherId != null && getId().equalsIgnoreCase(otherId.trim());
    }

    /** Static interface method: called as Identifiable.formatId(...). */
    static String formatId(String prefix, int number, int width) {
        return prefix + String.format("%0" + width + "d", number);
    }
}
