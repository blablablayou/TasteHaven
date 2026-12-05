package com.restaurant.frontend.ui;

import com.restaurant.backend.model.Cashier;
import com.restaurant.backend.model.Manager;
import com.restaurant.backend.model.User;
import com.restaurant.backend.service.AuthService;
import com.restaurant.backend.service.BillingService;
import com.restaurant.backend.service.MenuService;
import com.restaurant.backend.service.OrderService;
import com.restaurant.frontend.dialog.HiddenLoginDialog;
import com.restaurant.frontend.theme.Badge;
import com.restaurant.frontend.theme.BrandMark;
import com.restaurant.frontend.theme.PillButton;
import com.restaurant.frontend.theme.UITheme;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * The application window. A CardLayout swaps between the customer screen and the two staff workspaces.
 *
 * Hidden staff entry: Ctrl+Shift+L anywhere in the window, or a double-click on the customer
 * screen's brand title or footer. Neither is labelled on screen.
 *
 * [MODULE 9 - Polymorphism] routeTo(User) checks the real type with instanceof, then downcasts
 *     (Manager) user / (Cashier) user, following the module's casting rules.
 */
public class MainFrame extends JFrame {

    private static final String CUSTOMER = "customer";
    private static final String MANAGER = "manager";
    private static final String CASHIER = "cashier";

    private final AuthService authService;
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final ManagerPanel managerPanel;
    private final CashierPanel cashierPanel;

    private final StaffHeader managerHeader = new StaffHeader();
    private final StaffHeader cashierHeader = new StaffHeader();

    public MainFrame(AuthService authService, MenuService menuService, OrderService orderService,
                     BillingService billingService) {
        super("TasteHaven");
        setIconImages(List.of(BrandMark.iconImage(16), BrandMark.iconImage(32), BrandMark.iconImage(64)));
        this.authService = authService;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1320, 820);
        setLocationRelativeTo(null);

        CustomerOrderPanel customerPanel = new CustomerOrderPanel(menuService, orderService, this::openStaffLogin);
        managerPanel = new ManagerPanel(menuService, orderService, billingService);
        cashierPanel = new CashierPanel(orderService, billingService, menuService);

        root.add(customerPanel, CUSTOMER);
        root.add(staffShell(managerPanel, managerHeader), MANAGER);
        root.add(staffShell(cashierPanel, cashierHeader), CASHIER);
        setContentPane(root);

        installHiddenShortcut();
        cards.show(root, CUSTOMER);
    }

    /** Ctrl+Shift+L works whichever component has focus. */
    private void installHiddenShortcut() {
        KeyStroke stroke = KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK);
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(stroke, "staffLogin");
        root.getActionMap().put("staffLogin", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openStaffLogin();
            }
        });
    }

    private void openStaffLogin() {
        if (authService.isLoggedIn()) {
            return;   // already in a staff workspace
        }
        User user = new HiddenLoginDialog(this, authService).showDialog();
        if (user != null) {
            routeTo(user);
        }
    }

    private void routeTo(User user) {
        if (user instanceof Manager) {
            Manager manager = (Manager) user;                   // [MODULE 9] downcast, after an instanceof check
            managerPanel.setManager(manager);
            managerHeader.showUser(manager);
            cards.show(root, MANAGER);
        } else if (user instanceof Cashier) {
            Cashier cashier = (Cashier) user;                   // [MODULE 9] downcast
            cashierPanel.setCashier(cashier);
            cashierHeader.showUser(cashier);
            cards.show(root, CASHIER);
        }
    }

    private void logout() {
        authService.logout();
        cards.show(root, CUSTOMER);
    }

    /** Wraps a workspace with the charcoal staff header. */
    private JComponent staffShell(JComponent workspace, StaffHeader header) {
        JPanel shell = new JPanel(new BorderLayout());
        shell.add(header, BorderLayout.NORTH);
        shell.add(workspace, BorderLayout.CENTER);
        return shell;
    }

    /**
     * The charcoal bar across the top of a staff workspace: brand, role badge, workspace, name, log out.
     * [MODULE 5] Its labels are private; MainFrame only calls showUser(User).
     */
    private class StaffHeader extends JPanel {
        private final Badge roleBadge = new Badge(" ");
        private final JLabel workspaceLabel = UITheme.label(" ", UITheme.BODY, UITheme.STAFF_SOFT);
        private final JLabel nameLabel = UITheme.label(" ", UITheme.BODY, Color.WHITE);

        StaffHeader() {
            super(new BorderLayout());
            setBackground(UITheme.STAFF);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 3, 0, UITheme.ACCENT), UITheme.padding(12, 24, 12, 18)));

            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
            left.setOpaque(false);
            left.add(new BrandMark(BrandMark.Size.SMALL, true));
            left.add(roleBadge);
            left.add(workspaceLabel);
            add(left, BorderLayout.WEST);

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
            right.setOpaque(false);
            right.add(nameLabel);
            PillButton logout = new PillButton("Log out", PillButton.Variant.GHOST);
            logout.setFont(UITheme.SMALL_BOLD);
            logout.setBorder(UITheme.padding(7, 14, 7, 14));
            logout.addActionListener(e -> logout());
            right.add(logout);
            add(right, BorderLayout.EAST);
        }

        void showUser(User user) {
            roleBadge.setText(user.getRoleTitle());          // [MODULE 9] dynamic binding
            workspaceLabel.setText(user.getWorkspaceName()); // [MODULE 9] dynamic binding
            nameLabel.setText("Signed in as " + user.getRoleTitle());   // [MODULE 9] "Manager" or "Cashier"
            if (user.canManageMenu()) {
                roleBadge.setColors(UITheme.ACCENT, UITheme.INK);
            } else {
                roleBadge.setColors(UITheme.STAFF_SOFT, UITheme.STAFF);
            }
        }
    }
}
