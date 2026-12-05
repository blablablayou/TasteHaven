package com.restaurant;

import com.restaurant.backend.data.MockDatabase;
import com.restaurant.backend.model.*;
import com.restaurant.backend.service.*;

/**
 * Plain-Java self test for the backend (no JUnit needed).
 * Run:  java -cp out com.restaurant.BackendSelfTest
 */
public class BackendSelfTest {

    private static int passed = 0;

    public static void main(String[] args) {
        MockDatabase db = MockDatabase.getInstance();
        MenuService menu = new MenuService(db);
        OrderService orders = new OrderService(db);
        BillingService billing = new BillingService(db, orders);
        AuthService auth = new AuthService(db);

        // --- Seed data ---------------------------------------------------
        check("13 seeded menu items", menu.getAllItems().size() == 13);
        MenuItem adobo = find(menu, "Classic Pork Adobo w/ Garlic Rice");
        check("adobo price 165", adobo.getPrice() == 165.00);
        check("sinigang price 320", find(menu, "Sinigang na Baboy").getPrice() == 320.00);
        check("seeded pending orders", orders.getOrders(OrderStatus.PENDING).size() == 3);
        check("first seed order is ORD-1001", orders.findById("ORD-1001") != null);

        // --- Auth ----------------------------------------------------------
        User m = auth.login("manager", "manager123");
        check("manager logs in as Manager", m instanceof Manager && m.getRole() == Role.MANAGER);
        check("manager can manage menu", m.canManageMenu() && !m.canProcessPayments());
        User c = auth.login("cashier", "cashier123".toCharArray());
        check("cashier logs in (char[] overload)", c instanceof Cashier && c.canProcessPayments());
        expectFail("wrong password rejected", () -> auth.login("cashier", "nope"));

        // --- Menu validation ---------------------------------------------------
        expectFail("non-numeric price rejected", () -> MenuService.parsePrice("abc"));
        expectFail("zero price rejected", () -> menu.addItem("Puto", Category.MERIENDA_SIDES, 0));
        expectFail("negative price rejected", () -> menu.addItem("Puto", Category.MERIENDA_SIDES, -5));
        expectFail("blank name rejected", () -> menu.addItem("   ", Category.MERIENDA_SIDES, 50));
        expectFail("null category rejected", () -> menu.addItem("Puto", null, 50));
        expectFail("duplicate name rejected", () -> menu.addItem("longsilog", Category.SILOG, 100));
        check("price parse strips peso sign and commas", MenuService.parsePrice("₱1,250.50") == 1250.50);
        MenuItem puto = menu.addItem("Puto Cheese", Category.MERIENDA_SIDES, 45);
        check("added item appears", menu.findById(puto.getId()) != null);
        menu.updateItem(puto.getId(), "Puto Cheese (3 pcs)", Category.MERIENDA_SIDES, 50, true);
        check("update changes price", menu.findById(puto.getId()).getPrice() == 50);
        check("toggle makes sold out", !menu.toggleAvailability(puto.getId()));
        check("seed dishes point at photos", adobo.getImagePath().equals("images/pork-adobo.jpg"));
        expectFail("non-image file rejected", () -> {
            try {
                java.io.File txt = java.io.File.createTempFile("notaphoto", ".txt");
                txt.deleteOnExit();
                menu.importImage(txt, "Puto");
            } catch (java.io.IOException e) {
                throw new AssertionError(e);
            }
        });
        menu.updateItem(puto.getId(), "Puto Cheese (3 pcs)", Category.MERIENDA_SIDES, 50, false, "images/puto.png");
        check("update can set a photo", "images/puto.png".equals(menu.findById(puto.getId()).getImagePath()));
        menu.updateItem(puto.getId(), "Puto Cheese (3 pcs)", Category.MERIENDA_SIDES, 50, false);
        check("update without photo keeps it", "images/puto.png".equals(menu.findById(puto.getId()).getImagePath()));

        // --- Cart & ordering -----------------------------------------------
        Cart cart = new Cart();
        expectFail("empty cart rejected", () -> orders.placeOrder(cart, "Ana", OrderType.DINE_IN));
        cart.add(adobo, 2);
        check("cart subtotal 330", cart.getSubtotal() == 330.00);
        cart.add(puto); // sold out
        expectFail("sold-out item in cart rejected", () -> orders.placeOrder(cart, "Ana", OrderType.DINE_IN));
        java.util.List<String> pruned = cart.pruneUnavailable(menu.getAllItems());
        check("prune removes sold-out item", pruned.size() == 1 && cart.getItemCount() == 2);
        Order o = orders.placeOrder(cart, "  Ana  ", OrderType.TAKE_OUT);
        check("new order has ORD- reference", o.getId().startsWith("ORD-"));
        check("customer name trimmed", o.getCustomerName().equals("Ana"));
        check("order is pending", o.getStatus() == OrderStatus.PENDING);

        // --- Billing ---------------------------------------------------------
        BillBreakdown plain = billing.calculate(o);
        check("plain total 330", plain.getTotal() == 330.00);
        Discount senior = new SeniorPwdDiscount();
        BillBreakdown b = billing.calculate(o, senior, true, true);
        // 330 - 66 = 264; service 26.40; VAT (264+26.40)*.12 = 34.848 -> 34.85; total 325.25
        check("discount 66", b.getDiscountAmount() == 66.00);
        check("service 26.40", b.getServiceCharge() == 26.40);
        check("vat 34.85", b.getVat() == 34.85);
        check("total 325.25", b.getTotal() == 325.25);
        expectFail("custom discount over 100% rejected", () -> billing.customDiscount("150"));
        check("custom 10% discount", billing.calculate(o, billing.customDiscount("10")).getDiscountAmount() == 33.00);
        expectFail("senior discount needs ID", () -> billing.settle(o, senior, true, true, 400, c, ""));
        expectFail("insufficient cash rejected", () -> billing.settle(o, senior, true, true, 300, c, "SC-123"));
        check("still pending after refused payment", o.getStatus() == OrderStatus.PENDING);
        Receipt r = billing.settle(o, senior, true, true, 500, c, "SC-123");
        check("order paid", o.getStatus() == OrderStatus.PAID);
        check("change 174.75", r.getChange() == 174.75);
        check("receipt text has total", r.toPlainText().contains("325.25"));
        expectFail("paid order cannot be charged again", () -> billing.settle(o, new NoDiscount(), false, false, 500, c, ""));
        check("receipt lookup", billing.findReceiptForOrder(o.getId()) == r);
        try {
            java.io.File tmp = java.io.File.createTempFile("receipt", ".txt");
            billing.exportReceipt(r, tmp);
            String saved = java.nio.file.Files.readString(tmp.toPath(), java.nio.charset.StandardCharsets.UTF_8);
            check("receipt exports as UTF-8 .txt with peso sign", saved.contains("₱325.25"));
            tmp.delete();
        } catch (java.io.IOException e) {
            throw new AssertionError("export failed: " + e);
        }

        // --- Polymorphism sanity ------------------------------------------------
        Billable asBillable = o;                 // upcast
        check("Billable view of order", asBillable.getSubtotal() == 330.00);

        System.out.println("\nALL PASSED (" + passed + " checks)");
    }

    private static MenuItem find(MenuService menu, String name) {
        for (MenuItem i : menu.getAllItems()) {
            if (i.getName().equals(name)) return i;
        }
        throw new AssertionError("missing seed item: " + name);
    }

    private static void check(String label, boolean ok) {
        if (!ok) throw new AssertionError("FAILED: " + label);
        passed++;
        System.out.println("ok   " + label);
    }

    private static void expectFail(String label, Runnable action) {
        try {
            action.run();
        } catch (ValidationException expected) {
            passed++;
            System.out.println("ok   " + label + "  [" + expected.getMessage() + "]");
            return;
        }
        throw new AssertionError("FAILED (no exception): " + label);
    }
}
