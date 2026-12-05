package com.restaurant.frontend.ui;

import com.restaurant.backend.model.Category;
import com.restaurant.backend.model.Manager;
import com.restaurant.backend.model.MenuItem;
import com.restaurant.backend.model.Money;
import com.restaurant.backend.model.OrderStatus;
import com.restaurant.backend.service.BillingService;
import com.restaurant.backend.service.MenuService;
import com.restaurant.backend.service.OrderService;
import com.restaurant.backend.service.ValidationException;
import com.restaurant.frontend.theme.DishImages;
import com.restaurant.frontend.theme.PillButton;
import com.restaurant.frontend.theme.ScrollableColumn;
import com.restaurant.frontend.theme.RoundedPanel;
import com.restaurant.frontend.theme.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Manager workspace: add, edit, delete and toggle menu items.
 * Input is checked here first (friendly messages), then again in MenuService (the real rule).
 *
 * [MODULE 5 - Encapsulation] The table model is a private inner class; the panel exposes nothing.
 */
public class ManagerPanel extends JPanel {

    private final MenuService menuService;
    private final OrderService orderService;
    private final BillingService billingService;

    private final MenuTableModel tableModel = new MenuTableModel();
    private final JTable table = new JTable(tableModel);

    private final JLabel formTitle = UITheme.label("New dish", UITheme.TITLE);
    private final JTextField nameField = new JTextField();
    private final JComboBox<Category> categoryBox = new JComboBox<>(Category.values());
    private final JTextField priceField = new JTextField();
    private final JCheckBox availableBox = new JCheckBox("Available to order");
    private final PillButton saveButton = new PillButton("Add dish", PillButton.Variant.STAFF);
    private final PillButton toggleButton = new PillButton("Mark sold out", PillButton.Variant.GHOST);
    private final PillButton deleteButton = new PillButton("Delete", PillButton.Variant.DANGER);
    private final PillButton newButton = new PillButton("New dish", PillButton.Variant.GHOST);

    private final JLabel statDishes = statValue();
    private final JLabel statSoldOut = statValue();
    private final JLabel statPending = statValue();
    private final JLabel statSales = statValue();
    private final JLabel greeting = UITheme.label(" ", UITheme.SMALL, UITheme.MUTED);

    private final PhotoPreview photoPreview = new PhotoPreview();
    private final PillButton choosePhotoButton = new PillButton("Choose photo\u2026", PillButton.Variant.GHOST);
    private final PillButton removePhotoButton = new PillButton("Remove photo", PillButton.Variant.GHOST);
    private final JLabel photoNote = UITheme.label(" ", UITheme.SMALL, UITheme.MUTED);

    private MenuItem editing;           // null = adding a new dish
    private String pendingImagePath;    // the photo the form will save

    public ManagerPanel(MenuService menuService, OrderService orderService, BillingService billingService) {
        super(new BorderLayout(0, 16));
        this.menuService = menuService;
        this.orderService = orderService;
        this.billingService = billingService;
        setBackground(UITheme.BACKGROUND);
        setBorder(UITheme.padding(20, 24, 20, 24));

        add(buildStats(), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(16, 0));
        body.setOpaque(false);
        body.add(buildTableCard(), BorderLayout.CENTER);
        body.add(buildFormCard(), BorderLayout.EAST);
        add(body, BorderLayout.CENTER);

        menuService.addChangeListener(this::refresh);
        orderService.addChangeListener(this::refreshStats);
        billingService.addChangeListener(this::refreshStats);
        refresh();
        startNew();
    }

    /** Called by MainFrame after sign-in. [MODULE 9] Receives the downcast Manager. */
    public void setManager(Manager manager) {
        greeting.setText("Signed in as " + manager.getRoleTitle() + ". Menu changes show on the customer screen right away.");
    }

    // ================================================================ layout

    private JComponent buildStats() {
        JPanel wrap = new JPanel(new BorderLayout(0, 12));
        wrap.setOpaque(false);
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(UITheme.label("Menu management", UITheme.TITLE), BorderLayout.NORTH);
        titleRow.add(greeting, BorderLayout.SOUTH);
        wrap.add(titleRow, BorderLayout.NORTH);

        JPanel row = new JPanel(new GridLayout(1, 4, 12, 0));
        row.setOpaque(false);
        row.add(statTile("Dishes on the menu", statDishes));
        row.add(statTile("Sold out", statSoldOut));
        row.add(statTile("Orders waiting to be paid", statPending));
        row.add(statTile("Sales recorded", statSales));
        wrap.add(row, BorderLayout.CENTER);
        return wrap;
    }

    private static JLabel statValue() {
        return UITheme.label("0", UITheme.TITLE, UITheme.STAFF);
    }

    private JComponent statTile(String caption, JLabel value) {
        RoundedPanel tile = new RoundedPanel(new BorderLayout(0, 2));
        tile.setBorder(UITheme.padding(12, 16, 12, 16));
        tile.add(UITheme.label(caption, UITheme.SMALL, UITheme.MUTED), BorderLayout.NORTH);
        tile.add(value, BorderLayout.CENTER);
        return tile;
    }

    private JComponent buildTableCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 10));
        card.setBorder(UITheme.padding(16, 16, 16, 16));
        card.add(UITheme.label("All dishes", UITheme.HEADING), BorderLayout.NORTH);

        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(52);
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(0).setCellRenderer((t, value, sel, focus, row, col) -> {
            ThumbCell cell = new ThumbCell((MenuItem) value);
            cell.setBackground(sel ? UITheme.PRIMARY_SOFT : UITheme.SURFACE);
            return cell;
        });
        table.getColumnModel().getColumn(1).setPreferredWidth(70);
        table.getColumnModel().getColumn(2).setPreferredWidth(280);
        table.getColumnModel().getColumn(3).setPreferredWidth(150);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setCellRenderer(UITheme.rightRenderer());
        table.getColumnModel().getColumn(5).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setCellRenderer((t, value, sel, focus, row, col) -> {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
            cell.setBackground(sel ? UITheme.PRIMARY_SOFT : UITheme.SURFACE);
            cell.add(UITheme.availabilityBadge((Boolean) value));
            return cell;
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    loadForEdit(tableModel.itemAt(table.convertRowIndexToModel(row)));
                }
            }
        });
        card.add(UITheme.scroll(table), BorderLayout.CENTER);
        return card;
    }

    private JComponent buildFormCard() {
        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.setBorder(UITheme.padding(18, 20, 18, 20));
        card.setPreferredSize(new Dimension(340, 0));

        JPanel form = new ScrollableColumn();
        form.setBackground(UITheme.SURFACE);

        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(formTitle);
        form.add(Box.createVerticalStrut(12));

        // ---- photo
        photoPreview.setAlignmentX(Component.LEFT_ALIGNMENT);
        photoPreview.setPreferredSize(new Dimension(290, 120));
        photoPreview.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        form.add(photoPreview);
        form.add(Box.createVerticalStrut(8));
        JPanel photoButtons = new JPanel(new GridLayout(1, 2, 8, 0));
        photoButtons.setOpaque(false);
        for (PillButton b : new PillButton[]{choosePhotoButton, removePhotoButton}) {
            b.setFont(UITheme.SMALL_BOLD);
            b.setBorder(UITheme.padding(7, 10, 7, 10));
            photoButtons.add(b);
        }
        choosePhotoButton.addActionListener(e -> choosePhoto());
        removePhotoButton.addActionListener(e -> {
            pendingImagePath = null;
            refreshPhoto();
        });
        form.add(fullWidth(photoButtons));
        photoNote.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(photoNote);
        form.add(Box.createVerticalStrut(10));

        UITheme.styleField(nameField);
        UITheme.styleField(priceField);
        UITheme.styleCombo(categoryBox);
        availableBox.setOpaque(false);
        availableBox.setFont(UITheme.BODY);
        availableBox.setForeground(UITheme.INK);

        form.add(field("Dish name", nameField));
        form.add(Box.createVerticalStrut(12));
        form.add(field("Category", categoryBox));
        form.add(Box.createVerticalStrut(12));
        form.add(field("Price (₱)", priceField));
        form.add(Box.createVerticalStrut(10));
        availableBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(availableBox);
        form.add(Box.createVerticalStrut(18));

        saveButton.addActionListener(e -> save());
        toggleButton.addActionListener(e -> toggleSelected());
        deleteButton.addActionListener(e -> deleteSelected());
        newButton.addActionListener(e -> startNew());

        form.add(fullWidth(saveButton));
        form.add(Box.createVerticalStrut(8));
        JPanel secondary = new JPanel(new GridLayout(1, 2, 8, 0));
        secondary.setOpaque(false);
        secondary.add(toggleButton);
        secondary.add(newButton);
        form.add(fullWidth(secondary));
        form.add(Box.createVerticalStrut(8));
        form.add(fullWidth(deleteButton));

        // the preview follows what the manager types, so the placeholder art matches the dish
        nameField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { photoPreview.repaint(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { photoPreview.repaint(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { photoPreview.repaint(); }
        });
        categoryBox.addActionListener(e -> photoPreview.repaint());

        card.add(UITheme.scroll(form), BorderLayout.CENTER);
        return card;
    }

    private JComponent field(String caption, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(UITheme.label(caption, UITheme.SMALL_BOLD, UITheme.MUTED), BorderLayout.NORTH);
        input.setPreferredSize(new Dimension(200, 38));
        p.add(input, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return p;
    }

    private JComponent fullWidth(JComponent c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(c, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        return p;
    }

    // ============================================================== behaviour

    private void startNew() {
        editing = null;
        table.clearSelection();
        formTitle.setText("New dish");
        nameField.setText("");
        categoryBox.setSelectedIndex(0);
        priceField.setText("");
        availableBox.setSelected(true);
        pendingImagePath = null;
        refreshPhoto();
        saveButton.setText("Add dish");
        toggleButton.setEnabled(false);
        deleteButton.setEnabled(false);
        nameField.requestFocusInWindow();
    }

    private void loadForEdit(MenuItem item) {
        editing = item;
        formTitle.setText("Edit " + item.getId());
        nameField.setText(item.getName());
        categoryBox.setSelectedItem(item.getCategory());
        priceField.setText(Money.format(item.getPrice(), false).replace(",", ""));
        availableBox.setSelected(item.isAvailable());
        pendingImagePath = item.getImagePath();
        refreshPhoto();
        saveButton.setText("Save changes");
        toggleButton.setText(item.isAvailable() ? "Mark sold out" : "Mark available");
        toggleButton.setEnabled(true);
        deleteButton.setEnabled(true);
    }

    private void save() {
        // ---- UI-level validation, so the message points at the exact field
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            warn("Enter a name for the dish.");
            nameField.requestFocusInWindow();
            return;
        }
        Category category = (Category) categoryBox.getSelectedItem();
        if (category == null) {
            warn("Choose a category.");
            return;
        }
        double price;
        try {
            price = MenuService.parsePrice(priceField.getText());   // [MODULE 2] static call
        } catch (ValidationException ex) {
            warn(ex.getMessage());
            priceField.requestFocusInWindow();
            return;
        }

        // ---- service-level validation and save
        try {
            if (editing == null) {
                MenuItem added = menuService.addItem(name, category, price, availableBox.isSelected(), pendingImagePath);
                selectItem(added);
            } else {
                menuService.updateItem(editing.getId(), name, category, price, availableBox.isSelected(),
                        pendingImagePath);
                selectItem(editing);
            }
        } catch (ValidationException ex) {
            warn(ex.getMessage());
        }
    }

    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a dish photo");
        chooser.setFileFilter(new FileNameExtensionFilter("Photos (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            String name = nameField.getText().isBlank() ? "dish" : nameField.getText();
            pendingImagePath = menuService.importImage(chooser.getSelectedFile(), name);
            DishImages.clearCache();
            refreshPhoto();
        } catch (ValidationException ex) {
            warn(ex.getMessage());
        }
    }

    private void refreshPhoto() {
        boolean hasFile = pendingImagePath != null && new java.io.File(pendingImagePath).isFile();
        removePhotoButton.setEnabled(pendingImagePath != null);
        if (pendingImagePath == null) {
            photoNote.setText("No photo yet. A drawn picture is shown instead.");
        } else if (hasFile) {
            photoNote.setText("Photo: " + pendingImagePath + (editing == null ? "" : "  (press Save changes)"));
        } else {
            photoNote.setText("Photo file not found: " + pendingImagePath);
        }
        photoPreview.repaint();
    }

    private void toggleSelected() {
        if (editing == null) {
            return;
        }
        menuService.toggleAvailability(editing.getId());
        selectItem(editing);
    }

    private void deleteSelected() {
        if (editing == null) {
            return;
        }
        Object[] choices = {"Delete dish", "Keep it"};
        int answer = JOptionPane.showOptionDialog(this,
                "Delete \"" + editing.getName() + "\" from the menu?\nPlaced orders keep their copy, but this can't be undone.",
                "Delete dish", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, choices, choices[1]);
        if (answer != 0) {
            return;
        }
        try {
            menuService.deleteItem(editing.getId());
            startNew();
        } catch (ValidationException ex) {
            warn(ex.getMessage());
        }
    }

    private void selectItem(MenuItem item) {
        int row = tableModel.indexOf(item);
        if (row >= 0) {
            table.getSelectionModel().setSelectionInterval(row, row);
            table.scrollRectToVisible(table.getCellRect(row, 0, true));
            loadForEdit(item);
        }
    }

    private void refresh() {
        String selectedId = editing == null ? null : editing.getId();
        tableModel.setItems(menuService.getAllItems());
        if (selectedId != null) {
            MenuItem still = menuService.findById(selectedId);
            if (still != null) {
                selectItem(still);
            } else {
                startNew();
            }
        }
        refreshStats();
    }

    private void refreshStats() {
        List<MenuItem> all = menuService.getAllItems();
        int soldOut = 0;
        for (MenuItem i : all) {
            if (!i.isAvailable()) soldOut++;
        }
        statDishes.setText(String.valueOf(all.size()));
        statSoldOut.setText(String.valueOf(soldOut));
        statPending.setText(String.valueOf(orderService.getOrders(OrderStatus.PENDING).size()));
        statSales.setText(Money.format(billingService.getTotalSales()));
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Check the dish details", JOptionPane.WARNING_MESSAGE);
    }

    // ============================================================ photo widgets

    /** Live preview of the photo the form will save (or the drawn placeholder). */
    private class PhotoPreview extends JComponent {
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.antialias(g2);
            double scale = g2.getTransform().getScaleX();
            Category c = categoryBox.getSelectedItem() == null ? Category.RICE_MEALS : (Category) categoryBox.getSelectedItem();
            java.awt.image.BufferedImage img = DishImages.render(pendingImagePath, c, nameField.getText(),
                    (int) Math.ceil(getWidth() * scale), (int) Math.ceil(getHeight() * scale));
            g2.clip(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
            g2.drawImage(img, 0, 0, getWidth(), getHeight(), null);
            g2.dispose();
        }
    }

    /** Table cell with a small rounded thumbnail. */
    private static class ThumbCell extends JPanel {
        private final MenuItem item;

        ThumbCell(MenuItem item) {
            this.item = item;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.antialias(g2);
            double scale = g2.getTransform().getScaleX();
            int size = 40;
            int x = 14;
            int y = (getHeight() - size) / 2;
            java.awt.image.BufferedImage img = DishImages.render(item, (int) Math.ceil(size * scale), (int) Math.ceil(size * scale));
            g2.clip(new RoundRectangle2D.Double(x, y, size, size, 10, 10));
            g2.drawImage(img, x, y, size, size, null);
            g2.dispose();
        }
    }

    // ============================================================ table model

    /** [MODULE 6 / 9] Extends AbstractTableModel and overrides the methods JTable calls. */
    private static class MenuTableModel extends AbstractTableModel {
        private static final String[] COLUMNS = {"Photo", "ID", "Dish", "Category", "Price", "Status"};
        private List<MenuItem> items = new ArrayList<>();

        void setItems(List<MenuItem> items) {
            this.items = items;
            fireTableDataChanged();
        }

        MenuItem itemAt(int row) {
            return items.get(row);
        }

        int indexOf(MenuItem item) {
            return items.indexOf(item);
        }

        @Override public int getRowCount() { return items.size(); }
        @Override public int getColumnCount() { return COLUMNS.length; }
        @Override public String getColumnName(int c) { return COLUMNS[c]; }

        @Override
        public Object getValueAt(int row, int col) {
            MenuItem i = items.get(row);
            return switch (col) {
                case 0 -> i;
                case 1 -> i.getId();
                case 2 -> i.getName();
                case 3 -> i.getCategory().getDisplayName();
                case 4 -> Money.format(i.getPrice());
                default -> i.isAvailable();
            };
        }
    }
}
