package com.restaurant;

import com.restaurant.backend.data.MockDatabase;
import com.restaurant.backend.service.AuthService;
import com.restaurant.backend.service.BillingService;
import com.restaurant.backend.service.MenuService;
import com.restaurant.backend.service.OrderService;
import com.restaurant.frontend.theme.UITheme;
import com.restaurant.frontend.ui.MainFrame;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // ---- backend
        MockDatabase db = MockDatabase.getInstance();
        AuthService authService = new AuthService(db);
        MenuService menuService = new MenuService(db);
        OrderService orderService = new OrderService(db);
        BillingService billingService = new BillingService(db, orderService);

        // ---- frontend (Swing must be built on the Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            UITheme.install();
            new MainFrame(authService, menuService, orderService, billingService).setVisible(true);
        });
    }
}
