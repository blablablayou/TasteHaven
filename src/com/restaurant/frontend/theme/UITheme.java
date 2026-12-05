package com.restaurant.frontend.theme;

import com.restaurant.backend.model.OrderStatus;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Arrays;
import java.util.List;

/**
 * The single source of colours, fonts and component styling for the whole UI.
 *
 * Palette: charcoal (primary), mango (call to action), warm off-white surfaces, leaf green (success)
 * and red (warnings).
 *
 * [MODULE 2 - Static Methods and Fields] Every member is static. Panels call UITheme.PRIMARY or
 *     UITheme.styleTable(table) without creating a theme object.
 */
public final class UITheme {

    // ---- palette -------------------------------------------------------------
    // Minimalist local eatery (karinderya / café): warm off-white walls, charcoal ink for text and
    // structure, ONE mango accent for the thing to press next (Add, Place order), and a muted leaf
    // green used only to mean "good" (Available, Paid, change due). Mango buttons use dark text.
    public static final Color PRIMARY = new Color(0x2A2724);       // charcoal: chips, totals, prices, Charge
    public static final Color PRIMARY_DARK = new Color(0x161412);  // hover / pressed
    public static final Color PRIMARY_SOFT = new Color(0xEFEBE3);  // selected rows, chip hover
    public static final Color ACCENT = new Color(0xE9A83B);        // mango: the main call to action
    public static final Color ACCENT_DARK = new Color(0xD4952A);
    public static final Color BACKGROUND = new Color(0xF7F6F3);    // app background: warm off-white
    public static final Color SURFACE = Color.WHITE;               // cards, panels, header
    public static final Color INK = new Color(0x1F1D1A);           // main text
    public static final Color MUTED = new Color(0x6A645B);         // secondary text (5.8:1 on white)
    public static final Color LINE = new Color(0xE7E3DB);          // borders and dividers
    public static final Color STAFF = new Color(0x24211E);         // staff header: charcoal
    public static final Color STAFF_DARK = new Color(0x141210);
    public static final Color STAFF_SOFT = new Color(0xD8D2C8);    // light text on the staff header
    public static final Color SUCCESS = new Color(0x3E6B4B);       // leaf green: Available, Paid, change
    public static final Color SUCCESS_SOFT = new Color(0xE6EFE7);
    public static final Color DANGER = new Color(0xB3261E);        // delete, cancel, short cash
    public static final Color DANGER_SOFT = new Color(0xFBE9E7);
    public static final Color AMBER = new Color(0x8A5A00);         // "Pending" badge
    public static final Color AMBER_SOFT = new Color(0xFBF0D7);
    public static final Color SOLD_OUT_FILL = new Color(0xF2F0EC);  // card fill for sold-out dishes

    // ---- type ------------------------------------------------------------------
    public static final String FAMILY = pickFamily(false, "Segoe UI", "Inter", "Helvetica Neue", "Arial");
    public static final String MONO_FAMILY = pickFamily(true, "Cascadia Mono", "Consolas", "Courier New");

    public static final Font DISPLAY = new Font(FAMILY, Font.BOLD, 28);
    public static final Font TITLE = new Font(FAMILY, Font.BOLD, 20);
    public static final Font HEADING = new Font(FAMILY, Font.BOLD, 15);
    public static final Font BODY = new Font(FAMILY, Font.PLAIN, 14);
    public static final Font BODY_BOLD = new Font(FAMILY, Font.BOLD, 14);
    public static final Font SMALL = new Font(FAMILY, Font.PLAIN, 12);
    public static final Font SMALL_BOLD = new Font(FAMILY, Font.BOLD, 12);
    public static final Font PRICE = new Font(FAMILY, Font.BOLD, 16);
    public static final Font TOTAL = new Font(FAMILY, Font.BOLD, 26);
    public static final Font MONO = new Font(MONO_FAMILY, Font.PLAIN, 13);

    // ---- spacing ---------------------------------------------------------------
    public static final int GAP = 8;
    public static final int PAD = 16;
    public static final int RADIUS = 12;

    private UITheme() { }

    /** Applies global defaults. Call once, before any window is created. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Falls back to the default look and feel; the custom components still paint themselves.
        }
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("OptionPane.buttonFont", BODY);
        UIManager.put("Label.font", BODY);
        UIManager.put("TextField.font", BODY);
        UIManager.put("PasswordField.font", BODY);
        UIManager.put("ComboBox.font", BODY);
        UIManager.put("CheckBox.font", BODY);
        UIManager.put("RadioButton.font", BODY);
        UIManager.put("Table.font", BODY);
        UIManager.put("TableHeader.font", SMALL_BOLD);
        UIManager.put("TabbedPane.font", BODY_BOLD);
        UIManager.put("ToolTip.font", SMALL);
    }

    private static String pickFamily(boolean mustShowPeso, String... preferred) {
        List<String> installed = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String name : preferred) {
            if (installed.contains(name)) {
                Font probe = new Font(name, Font.PLAIN, 12);
                if (!mustShowPeso || probe.canDisplay('₱')) {
                    return name;
                }
            }
        }
        return mustShowPeso ? Font.MONOSPACED : Font.SANS_SERIF;
    }

    // ---- helpers -------------------------------------------------------------

    public static void antialias(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    /** [MODULE 3 - Method Overloading] label(text, font) and label(text, font, color). */
    public static JLabel label(String text, Font font) {
        return label(text, font, INK);
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        // room for the last glyph: Segoe UI measures text a pixel or two short, which clips "." and "e"
        l.setBorder(padding(0, 0, 0, font.getSize() >= 20 ? 4 : 2));
        return l;
    }

    public static Border padding(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }

    /** A rounded border that turns charcoal while the field has focus. */
    public static void styleField(JTextComponent field) {
        field.setFont(BODY);
        field.setForeground(INK);
        field.setCaretColor(INK);
        field.setBackground(SURFACE);
        field.setBorder(new FieldBorder());
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { field.repaint(); }
            @Override public void focusLost(FocusEvent e) { field.repaint(); }
        });
    }

    public static void styleCombo(JComboBox<?> combo) {
        combo.setFont(BODY);
        combo.setBackground(SURFACE);
        combo.setForeground(INK);
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 36));
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(view.getBackground());
        sp.getVerticalScrollBar().setUnitIncrement(18);
        slim(sp.getVerticalScrollBar());
        slim(sp.getHorizontalScrollBar());
        return sp;
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(PRIMARY_SOFT);
        table.setSelectionForeground(INK);
        table.setBackground(SURFACE);
        table.setForeground(INK);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new PaddedRenderer(SwingConstants.LEFT));

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 34));
        header.setDefaultRenderer((t, value, sel, focus, row, col) -> {
            JLabel l = label(value == null ? "" : value.toString(), SMALL_BOLD, MUTED);
            l.setOpaque(true);
            l.setBackground(BACKGROUND);
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, LINE), padding(0, 12, 0, 12)));
            return l;
        });
    }

    /** Right-aligned renderer for money columns. */
    public static DefaultTableCellRenderer rightRenderer() {
        return new PaddedRenderer(SwingConstants.RIGHT);
    }

    public static Badge statusBadge(OrderStatus status) {
        Badge b = new Badge(status.getDisplayName());
        switch (status) {
            case PENDING -> b.setColors(AMBER_SOFT, AMBER);
            case PAID -> b.setColors(SUCCESS_SOFT, SUCCESS);
            default -> b.setColors(new Color(0xEEEBE6), MUTED);
        }
        return b;
    }

    public static Badge availabilityBadge(boolean available) {
        Badge b = new Badge(available ? "Available" : "Sold out");
        if (available) {
            b.setColors(SUCCESS_SOFT, SUCCESS);
        } else {
            b.setColors(DANGER_SOFT, DANGER);
        }
        return b;
    }

    public static void slim(JScrollBar bar) {
        bar.setPreferredSize(new Dimension(10, 10));
        bar.setOpaque(false);
        bar.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(0, 0, 0, 60);
                trackColor = new Color(0, 0, 0, 0);
            }
            @Override protected javax.swing.JButton createDecreaseButton(int o) { return zero(); }
            @Override protected javax.swing.JButton createIncreaseButton(int o) { return zero(); }
            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                if (r.isEmpty()) return;
                Graphics2D g2 = (Graphics2D) g.create();
                antialias(g2);
                g2.setColor(thumbColor);
                g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
                g2.dispose();
            }
            private javax.swing.JButton zero() {
                javax.swing.JButton b = new javax.swing.JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
        });
    }

    // ---- small private classes ---------------------------------------------------

    /** Table cell renderer with comfortable horizontal padding. */
    private static class PaddedRenderer extends DefaultTableCellRenderer {
        PaddedRenderer(int align) {
            setHorizontalAlignment(align);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, false, r, c);
            setBorder(padding(0, 12, 0, 12));
            return this;
        }
    }

    /** Rounded field outline, charcoal while focused. */
    private static class FieldBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            antialias(g2);
            boolean focused = c.hasFocus();
            g2.setColor(focused ? PRIMARY : LINE);
            g2.setStroke(new BasicStroke(focused ? 2f : 1f));
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, 10, 10);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(8, 12, 8, 12);
        }
    }
}
