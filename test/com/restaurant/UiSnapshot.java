package com.restaurant;

import com.restaurant.backend.data.MockDatabase;
import com.restaurant.backend.model.*;
import com.restaurant.backend.service.*;
import com.restaurant.frontend.dialog.HiddenLoginDialog;
import com.restaurant.frontend.dialog.ReceiptDialog;
import com.restaurant.frontend.theme.UITheme;
import com.restaurant.frontend.ui.MainFrame;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Dev tool: drives the real UI and saves PNG snapshots of each screen.
 * Usage: java -cp out com.restaurant.UiSnapshot <output-dir>
 */
public class UiSnapshot {

    public static void main(String[] args) throws Exception {
        File dir = new File(args.length > 0 ? args[0] : "snapshots");
        dir.mkdirs();
        MockDatabase db = MockDatabase.getInstance();
        AuthService auth = new AuthService(db);
        MenuService menu = new MenuService(db);
        OrderService orders = new OrderService(db);
        BillingService billing = new BillingService(db, orders);

        SwingUtilities.invokeAndWait(UITheme::install);
        MainFrame[] f = new MainFrame[1];
        SwingUtilities.invokeAndWait(() -> {
            f[0] = new MainFrame(auth, menu, orders, billing);
            f[0].setVisible(true);
        });
        MainFrame frame = f[0];
        settle();
        snap(frame.getContentPane(), new File(dir, "1-customer.png"));

        // customer adds a few dishes
        SwingUtilities.invokeAndWait(() -> {
            Cart cart = (Cart) get(findPanel(frame, "CustomerOrderPanel"), "cart");
            cart.add(menu.getAllItems().get(0), 2);
            cart.add(menu.getItems(Category.DRINKS_DESSERTS).get(0), 1);
            call(findPanel(frame, "CustomerOrderPanel"), "refreshMenu");
        });
        settle();
        snap(frame.getContentPane(), new File(dir, "2-customer-cart.png"));

        // login dialog
        SwingUtilities.invokeAndWait(() -> {
            HiddenLoginDialog d = new HiddenLoginDialog(frame, auth);
            d.pack();
            snap(d.getContentPane(), new File(dir, "3-login.png"));
            d.dispose();
        });

        // manager
        SwingUtilities.invokeAndWait(() -> invoke(frame, "routeTo", User.class, auth.login("manager", "manager123")));
        settle();
        snap(frame.getContentPane(), new File(dir, "4-manager.png"));
        SwingUtilities.invokeAndWait(() -> invoke(frame, "logout", null, null));

        // cashier with an order selected, senior discount, VAT, cash
        SwingUtilities.invokeAndWait(() -> invoke(frame, "routeTo", User.class, auth.login("cashier", "cashier123")));
        settle();
        SwingUtilities.invokeAndWait(() -> {
            Object cp = findPanel(frame, "CashierPanel");
            JTable table = (JTable) get(cp, "table");
            table.setRowSelectionInterval(0, 0);
            ((JRadioButton) get(cp, "seniorDiscount")).doClick();
            ((JTextField) get(cp, "idField")).setText("SC-0042-QC");
            ((JCheckBox) get(cp, "vatBox")).doClick();
            ((JTextField) get(cp, "cashField")).setText("1000");
        });
        settle();
        snap(frame.getContentPane(), new File(dir, "5-cashier.png"));

        // receipt
        SwingUtilities.invokeAndWait(() -> {
            Order o = orders.getOrders(OrderStatus.PENDING).get(1);
            Receipt r = billing.settle(o, new SeniorPwdDiscount(), true, true, 1000, auth.getCurrentUser(), "SC-0042-QC");
            ReceiptDialog d = new ReceiptDialog(frame, r, billing);
            d.pack();
            snap(d.getContentPane(), new File(dir, "6-receipt.png"));
            d.dispose();
            System.out.println(r.toPlainText());
        });
        // order-placed confirmation for a guest
        SwingUtilities.invokeAndWait(() -> {
            Cart cart = new Cart();
            cart.add(menu.getAllItems().get(0), 2);
            cart.add(menu.getItems(Category.DRINKS_DESSERTS).get(0), 1);
            Order placed = orders.placeOrder(cart, "Ana", OrderType.TAKE_OUT);
            com.restaurant.frontend.dialog.OrderPlacedDialog d =
                    new com.restaurant.frontend.dialog.OrderPlacedDialog(frame, placed);
            d.pack();
            snap(d.getContentPane(), new File(dir, "7-order-placed.png"));
            d.dispose();
        });
        System.out.println("snapshots written to " + dir.getAbsolutePath());
        System.exit(0);
    }

    private static void settle() throws Exception {
        Thread.sleep(700);
        SwingUtilities.invokeAndWait(() -> { });
    }

    private static void snap(Container c, File file) {
        try {
            c.doLayout();
            c.validate();
            BufferedImage img = new BufferedImage(c.getWidth(), c.getHeight(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            c.printAll(g);
            g.dispose();
            ImageIO.write(img, "png", file);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Object findPanel(Container root, String simpleName) {
        for (Component c : root.getComponents()) {
            if (c.getClass().getSimpleName().equals(simpleName)) return c;
            if (c instanceof Container) {
                Object found = findPanel((Container) c, simpleName);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static Object get(Object target, String field) {
        try {
            Field f = target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void call(Object target, String method) {
        invoke(target, method, null, null);
    }

    private static void invoke(Object target, String method, Class<?> type, Object arg) {
        try {
            Method m = type == null ? target.getClass().getDeclaredMethod(method)
                    : target.getClass().getDeclaredMethod(method, type);
            m.setAccessible(true);
            if (type == null) m.invoke(target); else m.invoke(target, arg);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
