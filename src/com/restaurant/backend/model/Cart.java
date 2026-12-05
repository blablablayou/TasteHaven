package com.restaurant.backend.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A guest's order in progress. It holds live MenuItem references, so a price change
 * made by the manager shows up immediately. It becomes an immutable Order when placed.
 *
 * [MODULE 8 - Interfaces] Implements Billable, like Order, so the same billing code prices both.
 * [MODULE 3 - Method Overloading] add(MenuItem) and add(MenuItem, int).
 */
public class Cart implements Billable {

    public static final int MAX_QUANTITY_PER_LINE = 99;

    private final Map<MenuItem, Integer> lines = new LinkedHashMap<>();

    public void add(MenuItem item) {
        add(item, 1);
    }

    public void add(MenuItem item, int quantity) {
        if (item == null || quantity <= 0) {
            return;
        }
        int current = lines.getOrDefault(item, 0);
        lines.put(item, Math.min(MAX_QUANTITY_PER_LINE, current + quantity));
    }

    /** Sets the quantity. Zero or less removes the line. */
    public void setQuantity(MenuItem item, int quantity) {
        if (quantity <= 0) {
            lines.remove(item);
        } else if (lines.containsKey(item)) {
            lines.put(item, Math.min(MAX_QUANTITY_PER_LINE, quantity));
        }
    }

    public void remove(MenuItem item) {
        lines.remove(item);
    }

    public void clear() {
        lines.clear();
    }

    public int getQuantity(MenuItem item) {
        return lines.getOrDefault(item, 0);
    }

    /** [MODULE 5] Returns a read-only view, so callers cannot change the map directly. */
    public List<MenuItem> getMenuItems() {
        return Collections.unmodifiableList(new ArrayList<>(lines.keySet()));
    }

    /**
     * Removes lines whose dish was deleted or marked sold out.
     * @return the names of the removed dishes, so the UI can tell the guest
     */
    public List<String> pruneUnavailable(Collection<MenuItem> currentMenu) {
        List<String> removed = new ArrayList<>();
        for (MenuItem item : new ArrayList<>(lines.keySet())) {
            if (!item.isAvailable() || !currentMenu.contains(item)) {
                removed.add(item.getName());
                lines.remove(item);
            }
        }
        return removed;
    }

    /** Snapshot of the cart as immutable order lines. */
    public List<OrderItem> toOrderItems() {
        List<OrderItem> result = new ArrayList<>();
        for (Map.Entry<MenuItem, Integer> e : lines.entrySet()) {
            result.add(new OrderItem(e.getKey(), e.getValue()));
        }
        return result;
    }

    @Override
    public double getSubtotal() {
        double sum = 0;
        for (Map.Entry<MenuItem, Integer> e : lines.entrySet()) {
            sum += e.getKey().getPrice() * e.getValue();
        }
        return Money.round(sum);
    }

    @Override
    public int getItemCount() {
        int count = 0;
        for (int q : lines.values()) {
            count += q;
        }
        return count;
    }
}
