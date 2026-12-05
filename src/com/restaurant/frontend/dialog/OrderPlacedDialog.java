package com.restaurant.frontend.dialog;

import com.restaurant.backend.model.Order;
import com.restaurant.frontend.theme.BrandMark;
import com.restaurant.frontend.theme.PillButton;
import com.restaurant.frontend.theme.RoundedPanel;
import com.restaurant.frontend.theme.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Confirmation shown to the guest after placing an order: the big order reference to show at the
 * counter, when it was placed, and what it costs before discounts and VAT.
 * [MODULE 6 - Inheritance] Extends JDialog.
 */
public class OrderPlacedDialog extends JDialog {

    private static final DateTimeFormatter PLACED_AT =
            DateTimeFormatter.ofPattern("h:mm a, MMM d, yyyy", Locale.ENGLISH);
    private static final Font REFERENCE = new Font(UITheme.FAMILY, Font.BOLD, 40);

    public OrderPlacedDialog(Window owner, Order order) {
        super(owner, "Order placed", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        setContentPane(buildContent(order));
        pack();
        setLocationRelativeTo(owner);
    }

    private JComponent buildContent(Order order) {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(UITheme.BACKGROUND);
        root.setBorder(UITheme.padding(20, 20, 16, 20));

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);

        BrandMark mark = new BrandMark(BrandMark.Size.SMALL);
        body.add(left(mark));
        body.add(Box.createVerticalStrut(18));
        body.add(left(UITheme.label("Your order reference", UITheme.SMALL_BOLD, UITheme.MUTED)));
        body.add(Box.createVerticalStrut(2));
        JLabel ref = UITheme.label(order.getId(), REFERENCE, UITheme.INK);
        ref.getAccessibleContext().setAccessibleName("Order reference " + order.getId());
        body.add(left(ref));
        body.add(Box.createVerticalStrut(10));

        int count = order.getItemCount();
        JPanel facts = new JPanel(new BorderLayout(0, 4));
        facts.setOpaque(false);
        facts.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.LINE), UITheme.padding(12, 0, 0, 0)));
        facts.add(UITheme.label(order.getType().getDisplayName() + "  ·  Placed "
                + order.getCreatedAt().format(PLACED_AT), UITheme.BODY, UITheme.INK), BorderLayout.NORTH);
        facts.add(UITheme.label(count + (count == 1 ? " item, " : " items, ") + order.getFormattedSubtotal()
                + " before discounts and VAT", UITheme.BODY, UITheme.MUTED), BorderLayout.SOUTH);
        body.add(left(facts));
        body.add(Box.createVerticalStrut(14));
        body.add(left(UITheme.label("Show this reference at the counter to pay.",
                UITheme.BODY_BOLD, UITheme.SUCCESS)));
        body.add(left(UITheme.label("Salamat po!", UITheme.BODY, UITheme.SUCCESS)));
        body.add(left((JComponent) Box.createHorizontalStrut(380)));

        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.setBorder(UITheme.padding(22, 26, 22, 26));
        card.add(body, BorderLayout.CENTER);
        root.add(card, BorderLayout.CENTER);

        PillButton done = new PillButton("Done", PillButton.Variant.ACCENT);
        done.setFont(UITheme.HEADING);
        done.setPreferredSize(new Dimension(0, 44));
        done.addActionListener(e -> dispose());
        root.add(done, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(done);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        return root;
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (c instanceof JLabel) {
            // a little room after the last glyph: bold Segoe UI is measured a few pixels short
            ((JLabel) c).setBorder(UITheme.padding(0, 0, 0, 8));
        }
        return c;
    }
}
