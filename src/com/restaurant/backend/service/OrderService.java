package com.restaurant.backend.service;

import com.restaurant.backend.data.MockDatabase;
import com.restaurant.backend.model.Cart;
import com.restaurant.backend.model.MenuItem;
import com.restaurant.backend.model.Order;
import com.restaurant.backend.model.OrderStatus;
import com.restaurant.backend.model.OrderType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OrderService extends ObservableService {

    public static final int MAX_NAME_LENGTH = 40;

    public OrderService(MockDatabase db) {
        super(db);
    }

    public Order placeOrder(Cart cart, String customerName, OrderType type) {
        if (cart == null || cart.isEmpty()) {
            throw new ValidationException("Your order is empty. Add at least one dish first.");
        }
        List<String> soldOut = new ArrayList<>();
        for (MenuItem item : cart.getMenuItems()) {
            MenuItem current = db.findMenuItem(item.getId());
            if (current == null || !current.isAvailable()) {
                soldOut.add(item.getName());
            }
        }
        if (!soldOut.isEmpty()) {
            throw new ValidationException("No longer available: " + String.join(", ", soldOut)
                    + ". Remove it from your order to continue.");
        }
        String name = customerName == null ? "" : customerName.trim().replaceAll("\\s+", " ");
        if (name.isEmpty()) {
            name = "Guest";
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("Keep the name under " + MAX_NAME_LENGTH + " characters.");
        }
        Order order = new Order(cart.toOrderItems(), name, type == null ? OrderType.DINE_IN : type);
        db.saveOrder(order);
        fireChanged();
        return order;
    }

    /** All orders, newest first. */
    public List<Order> getOrders() {
        List<Order> list = db.getOrders();
        list.sort(Comparator.comparing(Order::getCreatedAt).reversed());
        return list;
    }

    /** @param status null means every status */
    public List<Order> getOrders(OrderStatus status) {
        List<Order> result = new ArrayList<>();
        for (Order o : getOrders()) {
            if (status == null || o.getStatus() == status) {
                result.add(o);
            }
        }
        return result;
    }

    public Order findById(String id) {
        for (Order o : db.getOrders()) {
            if (o.hasId(id)) {
                return o;
            }
        }
        return null;
    }

    public void cancelOrder(String id) {
        Order order = findById(id);
        if (order == null) {
            throw new ValidationException("Select an order first.");
        }
        try {
            order.cancel();
        } catch (IllegalStateException e) {
            throw new ValidationException(e.getMessage());
        }
        fireChanged();
    }

    /** Lets BillingService tell order watchers that a status changed. */
    public void notifyOrdersChanged() {
        fireChanged();
    }
}
