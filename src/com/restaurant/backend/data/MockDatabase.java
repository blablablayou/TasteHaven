package com.restaurant.backend.data;

import com.restaurant.backend.model.Cashier;
import com.restaurant.backend.model.Category;
import com.restaurant.backend.model.Manager;
import com.restaurant.backend.model.MenuItem;
import com.restaurant.backend.model.Order;
import com.restaurant.backend.model.OrderItem;
import com.restaurant.backend.model.OrderType;
import com.restaurant.backend.model.Receipt;
import com.restaurant.backend.model.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory stand-in for a real database. Data lives only while the app runs.
 *
 * [MODULE 2 - Static Methods and Fields] One shared instance (a static field), reached through
 *     the static getInstance() method. Every service sees the same data.
 * [MODULE 5 - Encapsulation] The collections are private. Outside code only gets read-only
 *     copies or goes through the save/remove methods.
 * [MODULE 9 - Polymorphism] {@code List<User>} holds Manager and Cashier objects (upcasting).
 */
public class MockDatabase {

    private static MockDatabase instance;

    private final List<User> users = new ArrayList<>();
    private final Map<String, MenuItem> menu = new LinkedHashMap<>();
    private final List<Order> orders = new ArrayList<>();
    private final List<Receipt> receipts = new ArrayList<>();

    /** [MODULE 4] Private constructor: use getInstance(). */
    private MockDatabase() {
        seedUsers();
        seedMenu();
        seedOrders();
    }

    public static MockDatabase getInstance() {
        if (instance == null) {
            instance = new MockDatabase();
        }
        return instance;
    }

    // ------------------------------------------------------------------ seeds

    private void seedUsers() {
        // [MODULE 9] Upcasting: a Manager and a Cashier stored as User.
        users.add(new Manager("manager", "manager123", "Ana Dizon"));
        users.add(new Cashier("cashier", "cashier123", "Carlo Reyes"));
    }

    /** Photos live in the images/ folder next to src/. A missing file just shows a drawn placeholder. */
    private void seedMenu() {
        add(new MenuItem("Classic Pork Adobo w/ Garlic Rice", Category.RICE_MEALS, 165.00, true, "images/pork-adobo.jpg"));
        add(new MenuItem("Chicken Inasal (Paa) w/ Java Rice", Category.RICE_MEALS, 185.00, true, "images/chicken-inasal.jpg"));
        add(new MenuItem("Crispy Liempo w/ Atchara & Rice", Category.RICE_MEALS, 210.00, true, "images/crispy-liempo.jpg"));
        add(new MenuItem("Beef Tapa w/ Sinangag & Egg", Category.RICE_MEALS, 175.00, true, "images/beef-tapa.jpg"));
        add(new MenuItem("Longsilog", Category.SILOG, 135.00, true, "images/longsilog.jpg"));
        add(new MenuItem("Bangsilog", Category.SILOG, 145.00, true, "images/bangsilog.jpg"));
        add(new MenuItem("Pancit Palabok", Category.NOODLES_MAINS, 155.00, true, "images/pancit-palabok.jpg"));
        add(new MenuItem("Sinigang na Baboy", Category.NOODLES_MAINS, 320.00, true, "images/sinigang-na-baboy.jpg"));
        add(new MenuItem("Lumpiang Shanghai (8 pcs)", Category.MERIENDA_SIDES, 120.00, true, "images/lumpiang-shanghai.jpg"));
        add(new MenuItem("Tokwa't Baboy", Category.MERIENDA_SIDES, 130.00, true, "images/tokwat-baboy.jpg"));
        add(new MenuItem("Bottomless Iced Tea", Category.DRINKS_DESSERTS, 65.00, true, "images/iced-tea.jpg"));
        add(new MenuItem("Calamansi Juice", Category.DRINKS_DESSERTS, 55.00, true, "images/calamansi-juice.jpg"));
        add(new MenuItem("Halo-Halo Special", Category.DRINKS_DESSERTS, 125.00, true, "images/halo-halo.jpg"));
    }

    private void seedOrders() {
        LocalDateTime now = LocalDateTime.now();
        orders.add(new Order(List.of(
                new OrderItem(byName("Classic Pork Adobo w/ Garlic Rice"), 2),
                new OrderItem(byName("Bottomless Iced Tea"), 2)),
                "Juan dela Cruz", OrderType.DINE_IN, now.minusMinutes(25)));
        orders.add(new Order(List.of(
                new OrderItem(byName("Pancit Palabok"), 1),
                new OrderItem(byName("Lumpiang Shanghai (8 pcs)"), 1),
                new OrderItem(byName("Halo-Halo Special"), 2)),
                "Maria Santos", OrderType.TAKE_OUT, now.minusMinutes(12)));
        orders.add(new Order(List.of(
                new OrderItem(byName("Sinigang na Baboy"), 1),
                new OrderItem(byName("Crispy Liempo w/ Atchara & Rice"), 1),
                new OrderItem(byName("Calamansi Juice"), 3)),
                "Lola Nena", OrderType.DINE_IN, now.minusMinutes(4)));
    }

    private void add(MenuItem item) {
        menu.put(item.getId(), item);
    }

    private MenuItem byName(String name) {
        for (MenuItem item : menu.values()) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        throw new IllegalStateException("Seed item missing: " + name);
    }

    // ------------------------------------------------------------- users

    public List<User> getUsers() {
        return Collections.unmodifiableList(users);
    }

    // -------------------------------------------------------------- menu

    public List<MenuItem> getMenuItems() {
        return new ArrayList<>(menu.values());
    }

    public MenuItem findMenuItem(String id) {
        return id == null ? null : menu.get(id.trim());
    }

    public void saveMenuItem(MenuItem item) {
        menu.put(item.getId(), item);
    }

    public boolean removeMenuItem(String id) {
        return menu.remove(id) != null;
    }

    // ------------------------------------------------------------ orders

    public List<Order> getOrders() {
        return new ArrayList<>(orders);
    }

    public void saveOrder(Order order) {
        if (!orders.contains(order)) {
            orders.add(order);
        }
    }

    // ---------------------------------------------------------- receipts

    public List<Receipt> getReceipts() {
        return new ArrayList<>(receipts);
    }

    public void saveReceipt(Receipt receipt) {
        receipts.add(receipt);
    }
}
