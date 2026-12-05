package com.restaurant.backend.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A placed customer order.
 *
 * [MODULE 2 - Static Fields] {@code nextOrderNumber} is shared by all orders and produces
 *     ORD-1001, ORD-1002, and so on.
 * [MODULE 4 - Constructors] Three overloaded constructors chained with this(...).
 * [MODULE 5 - Encapsulation] The items list is copied in and exposed read-only. Status can
 *     only change through markPaid()/cancel(), which enforce the rules.
 * [MODULE 8 - Interfaces] Implements both Billable and Identifiable.
 */
public class Order implements Billable, Identifiable {

    private static int nextOrderNumber = 1001;

    private final String id;
    private final LocalDateTime createdAt;
    private final String customerName;
    private final OrderType type;
    private final List<OrderItem> items;
    private OrderStatus status;
    private LocalDateTime paidAt;

    public Order(List<OrderItem> items, String customerName, OrderType type, LocalDateTime createdAt) {
        this.id = "ORD-" + nextOrderNumber++;
        this.items = Collections.unmodifiableList(new ArrayList<>(items));
        this.customerName = customerName;
        this.type = type;
        this.createdAt = createdAt;
        this.status = OrderStatus.PENDING;
    }

    /** [MODULE 4] Timestamp defaults to now. */
    public Order(List<OrderItem> items, String customerName, OrderType type) {
        this(items, customerName, type, LocalDateTime.now());
    }

    /** [MODULE 4] Walk-in default: an unnamed dine-in guest. */
    public Order(List<OrderItem> items) {
        this(items, "Walk-in guest", OrderType.DINE_IN);
    }

    /** [MODULE 2] Static accessor for the shared counter. */
    public static int getTotalOrdersCreated() {
        return nextOrderNumber - 1001;
    }

    public void markPaid(LocalDateTime when) {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException(id + " is already " + status.getDisplayName().toLowerCase() + ".");
        }
        status = OrderStatus.PAID;
        paidAt = when;
    }

    public void cancel() {
        if (status != OrderStatus.PENDING) {
            throw new IllegalStateException("Only pending orders can be cancelled.");
        }
        status = OrderStatus.CANCELLED;
    }

    @Override
    public String getId() {
        return id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public String getCustomerName() {
        return customerName;
    }

    public OrderType getType() {
        return type;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public boolean isPending() {
        return status == OrderStatus.PENDING;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    @Override
    public double getSubtotal() {
        double sum = 0;
        for (OrderItem i : items) {
            sum += i.getLineTotal();
        }
        return Money.round(sum);
    }

    @Override
    public int getItemCount() {
        int count = 0;
        for (OrderItem i : items) {
            count += i.getQuantity();
        }
        return count;
    }

    @Override
    public String toString() {
        return id + " " + customerName + " " + status;
    }
}
