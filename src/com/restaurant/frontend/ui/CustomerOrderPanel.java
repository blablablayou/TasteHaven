package com.restaurant.frontend.ui;

import com.restaurant.backend.model.Cart;
import com.restaurant.backend.model.Category;
import com.restaurant.backend.model.MenuItem;
import com.restaurant.backend.model.Money;
import com.restaurant.backend.model.Order;
import com.restaurant.backend.model.OrderType;
import com.restaurant.backend.service.MenuService;
import com.restaurant.backend.service.OrderService;
import com.restaurant.backend.service.ValidationException;
import com.restaurant.frontend.dialog.OrderPlacedDialog;
import com.restaurant.frontend.theme.Badge;
import com.restaurant.frontend.theme.BrandMark;
import com.restaurant.frontend.theme.ChipToggle;
import com.restaurant.frontend.theme.DishImageView;
import com.restaurant.frontend.theme.HintTextField;
import com.restaurant.frontend.theme.PillButton;
import com.restaurant.frontend.theme.RoundedPanel;
import com.restaurant.frontend.theme.ScrollableColumn;
import com.restaurant.frontend.theme.WrapLayout;
import com.restaurant.frontend.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The guest-facing ordering screen: menu on the left, live order on the right.
 * The cashier's walk-in dialog reuses it in WALK_IN mode.
 *
 * [MODULE 4 - Constructors] Overloaded constructors: the customer version chains to the full one with this(...).
 * [MODULE 1 - Designing Methods] Small private methods, each with one verb-named job
 *     (buildHeader, refreshMenu, placeOrder, ...).
 */
public class CustomerOrderPanel extends JPanel {

    /** Where the panel is being used. */
    public enum Mode { CUSTOMER, WALK_IN }

    private static final int CARD_MIN_WIDTH = 230;
    private static final int CARD_HEIGHT = 276;
    private static final int PHOTO_HEIGHT = 140;

    private final MenuService menuService;
    private final OrderService orderService;
    private final Mode mode;
    private final Consumer<Order> onOrderPlaced;
    private final Runnable onSecretTrigger;
    private final Runnable menuListener = this::refreshMenu;

    private final Cart cart = new Cart();
    private Category selectedCategory;      // null = all
    private int columns = 3;

    private final JPanel menuContent = new ScrollableColumn();
    private final HintTextField searchField = new HintTextField("Search dishes", 16);
    private final JPanel cartRows = new ScrollableColumn();
    private final JLabel cartCountLabel = UITheme.label(" ", UITheme.SMALL, UITheme.MUTED);
    private final JLabel subtotalLabel = UITheme.label(Money.format(0), UITheme.TOTAL, UITheme.INK);
    private final JLabel noticeLabel = UITheme.label(" ", UITheme.SMALL, UITheme.DANGER);
    private final HintTextField nameField = new HintTextField("Name for the order (optional)", 16);
    private final ChipToggle dineInChip = new ChipToggle(OrderType.DINE_IN.getDisplayName());
    private final ChipToggle takeOutChip = new ChipToggle(OrderType.TAKE_OUT.getDisplayName());
    private final PillButton placeButton;
    private final PillButton clearButton = new PillButton("Clear", PillButton.Variant.GHOST);

    public CustomerOrderPanel(MenuService menuService, OrderService orderService, Mode mode,
                              Consumer<Order> onOrderPlaced, Runnable onSecretTrigger) {
        super(new BorderLayout());
        this.menuService = menuService;
        this.orderService = orderService;
        this.mode = mode;
        this.onOrderPlaced = onOrderPlaced;
        this.onSecretTrigger = onSecretTrigger;
        this.placeButton = new PillButton(mode == Mode.CUSTOMER ? "Place order" : "Create order",
                mode == Mode.CUSTOMER ? PillButton.Variant.ACCENT : PillButton.Variant.STAFF);
        setBackground(UITheme.BACKGROUND);

        if (mode == Mode.CUSTOMER) {
            add(buildHeader(), BorderLayout.NORTH);
            add(buildFooter(), BorderLayout.SOUTH);
        }
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildMenuSection(), buildCartSection());
        split.setResizeWeight(1.0);
        split.setDividerSize(1);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setContinuousLayout(true);
        add(split, BorderLayout.CENTER);

        menuService.addChangeListener(menuListener);
        refreshMenu();
    }

    /** [MODULE 4] Customer-screen constructor: no callback after placing. */
    public CustomerOrderPanel(MenuService menuService, OrderService orderService, Runnable onSecretTrigger) {
        this(menuService, orderService, Mode.CUSTOMER, null, onSecretTrigger);
    }

    /** Stops listening for menu changes. Call when a walk-in dialog closes. */
    public void detach() {
        menuService.removeChangeListener(menuListener);
    }

    // ================================================================ layout

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.LINE), UITheme.padding(16, 28, 16, 28)));

        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setOpaque(false);
        BrandMark title = new BrandMark(BrandMark.Size.LARGE);
        title.setAlignmentX(LEFT_ALIGNMENT);
        attachSecretTrigger(title);
        brand.add(title);
        brand.add(Box.createVerticalStrut(4));
        JLabel tagline = UITheme.label("Home-style Filipino cooking. Order here, then pay at the counter.",
                UITheme.BODY, UITheme.MUTED);
        tagline.setAlignmentX(LEFT_ALIGNMENT);
        brand.add(tagline);
        header.add(brand, BorderLayout.WEST);

        Badge hours = new Badge("Open daily, 10 AM to 10 PM");
        hours.setColors(UITheme.PRIMARY_SOFT, UITheme.PRIMARY);
        JPanel hoursWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 10));
        hoursWrap.setOpaque(false);
        hoursWrap.add(hours);
        header.add(hoursWrap, BorderLayout.EAST);
        return header;
    }

    private JComponent buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(UITheme.SURFACE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.LINE), UITheme.padding(8, 28, 8, 28)));
        JLabel left = UITheme.label("TasteHaven, Quezon City. Prices in Philippine pesos.", UITheme.SMALL, UITheme.MUTED);
        attachSecretTrigger(footer);
        attachSecretTrigger(left);
        footer.add(left, BorderLayout.WEST);
        return footer;
    }

    /** The unmarked staff entry point: a double-click on the brand or footer. */
    private void attachSecretTrigger(JComponent target) {
        if (onSecretTrigger == null) {
            return;
        }
        target.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    onSecretTrigger.run();
                }
            }
        });
    }

    private JComponent buildMenuSection() {
        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setBackground(UITheme.BACKGROUND);
        section.setBorder(UITheme.padding(20, 28, 0, 20));

        JPanel filters = new JPanel(new WrapLayout(FlowLayout.LEFT, 6, 4));
        filters.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        ChipToggle all = new ChipToggle("All dishes");
        all.setSelected(true);
        all.addActionListener(e -> selectCategory(null));
        group.add(all);
        filters.add(all);
        for (Category c : Category.values()) {
            ChipToggle chip = new ChipToggle(c.getDisplayName());
            chip.addActionListener(e -> selectCategory(c));
            group.add(chip);
            filters.add(chip);
        }

        searchField.setPreferredSize(new Dimension(220, 36));
        searchField.getDocument().addDocumentListener(onChange(this::refreshMenu));

        JPanel searchRow = new JPanel(new BorderLayout(12, 0));
        searchRow.setOpaque(false);
        searchRow.add(UITheme.label("What are you craving today?", UITheme.TITLE), BorderLayout.WEST);
        searchRow.add(searchField, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(searchRow, BorderLayout.NORTH);
        top.add(filters, BorderLayout.CENTER);
        section.add(top, BorderLayout.NORTH);

        menuContent.setLayout(new BoxLayout(menuContent, BoxLayout.Y_AXIS));
        menuContent.setBackground(UITheme.BACKGROUND);
        menuContent.setBorder(UITheme.padding(0, 0, 24, 8));
        JScrollPane scroll = UITheme.scroll(menuContent);
        scroll.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int fit = Math.max(1, Math.min(4, (scroll.getWidth() - 16) / CARD_MIN_WIDTH));
                if (fit != columns) {
                    columns = fit;
                    refreshMenu();
                }
            }
        });
        section.add(scroll, BorderLayout.CENTER);
        section.setMinimumSize(new Dimension(360, 200));
        return section;
    }

    private JComponent buildCartSection() {
        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setBackground(UITheme.SURFACE);
        section.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, UITheme.LINE), UITheme.padding(22, 22, 20, 22)));
        section.setPreferredSize(new Dimension(390, 0));
        section.setMinimumSize(new Dimension(340, 200));

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(UITheme.label(mode == Mode.CUSTOMER ? "Your order" : "Walk-in order", UITheme.TITLE), BorderLayout.WEST);
        heading.add(cartCountLabel, BorderLayout.EAST);
        section.add(heading, BorderLayout.NORTH);

        cartRows.setLayout(new BoxLayout(cartRows, BoxLayout.Y_AXIS));
        cartRows.setBackground(UITheme.SURFACE);
        section.add(UITheme.scroll(cartRows), BorderLayout.CENTER);

        // ---- checkout block
        JPanel checkout = new JPanel();
        checkout.setLayout(new BoxLayout(checkout, BoxLayout.Y_AXIS));
        checkout.setOpaque(false);

        noticeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        checkout.add(noticeLabel);
        checkout.add(Box.createVerticalStrut(6));

        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        checkout.add(nameField);
        checkout.add(Box.createVerticalStrut(10));

        JPanel typeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        typeRow.setOpaque(false);
        typeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        ButtonGroup typeGroup = new ButtonGroup();
        typeGroup.add(dineInChip);
        typeGroup.add(takeOutChip);
        dineInChip.setSelected(true);
        typeRow.add(dineInChip);
        typeRow.add(takeOutChip);
        checkout.add(typeRow);
        checkout.add(Box.createVerticalStrut(14));

        JPanel totals = new JPanel(new BorderLayout());
        totals.setOpaque(false);
        totals.setAlignmentX(Component.LEFT_ALIGNMENT);
        totals.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.LINE), UITheme.padding(12, 0, 0, 0)));
        totals.add(UITheme.label("Subtotal", UITheme.BODY_BOLD), BorderLayout.WEST);
        subtotalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        totals.add(subtotalLabel, BorderLayout.EAST);
        totals.add(UITheme.label("Discounts and VAT are applied at the counter.", UITheme.SMALL, UITheme.MUTED),
                BorderLayout.SOUTH);
        totals.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        checkout.add(totals);
        checkout.add(Box.createVerticalStrut(14));

        JPanel actions = new JPanel(new BorderLayout(8, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        placeButton.setFont(UITheme.HEADING);
        placeButton.setPreferredSize(new Dimension(0, 46));
        clearButton.setPreferredSize(new Dimension(96, 46));
        placeButton.addActionListener(e -> placeOrder());
        clearButton.addActionListener(e -> {
            cart.clear();
            noticeLabel.setText(" ");
            refreshMenu();
        });
        actions.add(clearButton, BorderLayout.WEST);
        actions.add(placeButton, BorderLayout.CENTER);
        checkout.add(actions);

        section.add(checkout, BorderLayout.SOUTH);
        return section;
    }

    // ============================================================== behaviour

    private void selectCategory(Category category) {
        selectedCategory = category;
        refreshMenu();
    }

    /** Rebuilds the dish cards and the cart. Also runs whenever the manager edits the menu. */
    private void refreshMenu() {
        List<MenuItem> current = menuService.getAllItems();
        List<String> removed = cart.pruneUnavailable(current);
        if (!removed.isEmpty()) {
            noticeLabel.setText("Removed (no longer available): " + String.join(", ", removed));
        }

        String query = searchField.getText().trim().toLowerCase();
        menuContent.removeAll();
        boolean anyShown = false;
        for (Category c : Category.values()) {
            if (selectedCategory != null && selectedCategory != c) {
                continue;
            }
            List<MenuItem> items = new ArrayList<>();
            for (MenuItem item : menuService.getItems(c)) {
                if (query.isEmpty() || item.getName().toLowerCase().contains(query)) {
                    items.add(item);
                }
            }
            if (items.isEmpty()) {
                continue;
            }
            anyShown = true;
            JLabel heading = UITheme.label(c.getDisplayName(), UITheme.HEADING, UITheme.PRIMARY);
            heading.setBorder(UITheme.padding(18, 2, 10, 0));
            heading.setAlignmentX(Component.LEFT_ALIGNMENT);
            menuContent.add(heading);

            JPanel grid = new JPanel(new GridLayout(0, columns, 12, 12));
            grid.setOpaque(false);
            grid.setAlignmentX(Component.LEFT_ALIGNMENT);
            for (MenuItem item : items) {
                grid.add(buildDishCard(item));
            }
            int rows = (items.size() + columns - 1) / columns;
            grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, rows * CARD_HEIGHT + (rows - 1) * 12));
            menuContent.add(grid);
        }
        if (!anyShown) {
            String text = query.isEmpty()
                    ? "No dishes in this category yet. Pick another one."
                    : "No dishes match \"" + searchField.getText().trim() + "\". Try another name.";
            JLabel empty = UITheme.label(text, UITheme.BODY, UITheme.MUTED);
            empty.setBorder(UITheme.padding(24, 2, 0, 0));
            menuContent.add(empty);
        }
        menuContent.revalidate();
        menuContent.repaint();
        refreshCart();
    }

    private JComponent buildDishCard(MenuItem item) {
        boolean available = item.isAvailable();
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 8));
        card.setBorder(UITheme.padding(8, 8, 12, 12));
        card.setPreferredSize(new Dimension(CARD_MIN_WIDTH, CARD_HEIGHT));
        DishImageView photo = new DishImageView(item, CARD_MIN_WIDTH, PHOTO_HEIGHT);
        photo.setToolTipText(item.getName());
        card.add(photo, BorderLayout.NORTH);
        if (!available) {
            card.setFill(UITheme.SOLD_OUT_FILL);
        }

        JTextArea name = new JTextArea();
        // never let the text area scroll the menu when its text is set (that jumped to the bottom)
        ((javax.swing.text.DefaultCaret) name.getCaret()).setUpdatePolicy(javax.swing.text.DefaultCaret.NEVER_UPDATE);
        name.setText(item.getName());
        name.setFont(UITheme.HEADING);
        name.setForeground(available ? UITheme.INK : UITheme.MUTED);
        name.setLineWrap(true);
        name.setWrapStyleWord(true);
        name.setEditable(false);
        name.setFocusable(false);
        name.setOpaque(false);
        name.setBorder(UITheme.padding(0, 6, 0, 0));
        card.add(name, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(8, 0));
        bottom.setOpaque(false);
        bottom.setBorder(UITheme.padding(0, 6, 0, 0));
        JLabel price = UITheme.label(Money.format(item.getPrice()), UITheme.PRICE, available ? UITheme.PRIMARY : UITheme.MUTED);
        bottom.add(price, BorderLayout.WEST);

        if (available) {
            int inCart = cart.getQuantity(item);
            PillButton add = new PillButton(inCart > 0 ? "Add another" : "Add", PillButton.Variant.ACCENT);
            add.setFont(UITheme.SMALL_BOLD);
            add.setBorder(UITheme.padding(7, 14, 7, 14));
            add.getAccessibleContext().setAccessibleName("Add " + item.getName());
            add.addActionListener(e -> {
                cart.add(item);
                noticeLabel.setText(" ");
                refreshMenu();
            });
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            right.setOpaque(false);
            if (inCart > 0) {
                right.add(UITheme.label(inCart + " in order", UITheme.SMALL_BOLD, UITheme.MUTED));
            }
            right.add(add);
            bottom.add(right, BorderLayout.EAST);
        } else {
            Badge soldOut = UITheme.availabilityBadge(false);
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
            right.setOpaque(false);
            right.add(soldOut);
            bottom.add(right, BorderLayout.EAST);
        }
        card.add(bottom, BorderLayout.SOUTH);
        return card;
    }

    private void refreshCart() {
        cartRows.removeAll();
        if (cart.isEmpty()) {
            JTextArea empty = new JTextArea("Your order is empty.\nPick a dish from the menu to start.");
            empty.setFont(UITheme.BODY);
            empty.setForeground(UITheme.MUTED);
            empty.setEditable(false);
            empty.setFocusable(false);
            empty.setOpaque(false);
            empty.setBorder(UITheme.padding(24, 0, 0, 0));
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            cartRows.add(empty);
        } else {
            for (MenuItem item : cart.getMenuItems()) {
                cartRows.add(buildCartRow(item));
            }
        }
        cartRows.add(Box.createVerticalGlue());
        int count = cart.getItemCount();
        cartCountLabel.setText(count == 0 ? "" : count + (count == 1 ? " item" : " items"));
        subtotalLabel.setText(cart.getFormattedSubtotal());
        placeButton.setEnabled(!cart.isEmpty());
        clearButton.setEnabled(!cart.isEmpty());
        cartRows.revalidate();
        cartRows.repaint();
    }

    private JComponent buildCartRow(MenuItem item) {
        int qty = cart.getQuantity(item);
        JPanel row = new JPanel(new BorderLayout(10, 4));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.LINE), UITheme.padding(10, 0, 10, 0)));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(UITheme.label(item.getName(), UITheme.BODY_BOLD));
        text.add(UITheme.label(Money.format(item.getPrice()) + " each, " + Money.format(item.getPrice() * qty),
                UITheme.SMALL, UITheme.MUTED));
        text.setToolTipText(item.getName());
        row.add(text, BorderLayout.CENTER);
        row.add(new DishImageView(item, 42, 42, 8), BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        controls.setOpaque(false);
        PillButton minus = stepper("−", "Remove one " + item.getName());
        PillButton plus = stepper("+", "Add one " + item.getName());
        minus.addActionListener(e -> {
            cart.setQuantity(item, qty - 1);
            refreshMenu();
        });
        plus.addActionListener(e -> {
            cart.setQuantity(item, qty + 1);
            refreshMenu();
        });
        plus.setEnabled(qty < Cart.MAX_QUANTITY_PER_LINE);
        JLabel qtyLabel = UITheme.label(String.valueOf(qty), UITheme.BODY_BOLD);
        qtyLabel.setHorizontalAlignment(SwingConstants.CENTER);
        qtyLabel.setPreferredSize(new Dimension(26, 30));
        controls.add(minus);
        controls.add(qtyLabel);
        controls.add(plus);
        row.add(controls, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        return row;
    }

    private PillButton stepper(String symbol, String accessibleName) {
        PillButton b = new PillButton(symbol, PillButton.Variant.GHOST);
        b.setFont(UITheme.BODY_BOLD);
        b.setBorder(UITheme.padding(3, 10, 3, 10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.getAccessibleContext().setAccessibleName(accessibleName);
        b.setToolTipText(accessibleName);
        return b;
    }

    private void placeOrder() {
        OrderType type = takeOutChip.isSelected() ? OrderType.TAKE_OUT : OrderType.DINE_IN;
        Order order;
        try {
            order = orderService.placeOrder(cart, nameField.getText(), type);
        } catch (ValidationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Can't place the order", JOptionPane.WARNING_MESSAGE);
            refreshMenu();
            return;
        }
        cart.clear();
        nameField.setText("");
        dineInChip.setSelected(true);
        noticeLabel.setText(" ");
        refreshMenu();

        if (mode == Mode.CUSTOMER) {
            new OrderPlacedDialog(SwingUtilities.getWindowAncestor(this), order).setVisible(true);
        }
        if (onOrderPlaced != null) {
            onOrderPlaced.accept(order);
        }
    }

    private static DocumentListener onChange(Runnable r) {
        return new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { r.run(); }
            @Override public void removeUpdate(DocumentEvent e) { r.run(); }
            @Override public void changedUpdate(DocumentEvent e) { r.run(); }
        };
    }
}
