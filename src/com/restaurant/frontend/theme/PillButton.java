package com.restaurant.frontend.theme;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * The app's button. Paints its own rounded background, so it looks the same on every OS.
 *
 * [MODULE 6 - Inheritance] Extends JButton and keeps all of its click and keyboard behaviour.
 * [MODULE 9 - Polymorphism] Overrides paintComponent().
 */
public class PillButton extends JButton {

    /** Visual weight of a button. */
    public enum Variant { PRIMARY, ACCENT, STAFF, GHOST, DANGER }

    private final Variant variant;

    public PillButton(String text, Variant variant) {
        super(text);
        this.variant = variant;
        setFont(UITheme.BODY_BOLD);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(UITheme.padding(9, 18, 9, 18));
        setForeground(textColor());
    }

    /** [MODULE 4] Default variant via this(...). */
    public PillButton(String text) {
        this(text, Variant.PRIMARY);
    }

    private Color textColor() {
        return switch (variant) {
            case PRIMARY, STAFF -> Color.WHITE;
            case ACCENT, GHOST -> UITheme.INK;
            case DANGER -> UITheme.DANGER;
        };
    }

    private Color fillColor(boolean hover, boolean pressed) {
        return switch (variant) {
            case PRIMARY -> pressed || hover ? UITheme.PRIMARY_DARK : UITheme.PRIMARY;
            case STAFF -> pressed || hover ? UITheme.STAFF_DARK : UITheme.STAFF;
            case ACCENT -> pressed || hover ? UITheme.ACCENT_DARK : UITheme.ACCENT;
            case GHOST -> hover ? UITheme.BACKGROUND : UITheme.SURFACE;
            case DANGER -> hover ? UITheme.DANGER_SOFT : UITheme.SURFACE;
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.antialias(g2);
        boolean enabled = isEnabled();
        boolean hover = getModel().isRollover();
        boolean pressed = getModel().isPressed();
        int w = getWidth();
        int h = getHeight();

        g2.setColor(enabled ? fillColor(hover, pressed) : UITheme.LINE);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
        if (variant == Variant.GHOST || variant == Variant.DANGER) {
            g2.setColor(variant == Variant.DANGER && enabled ? UITheme.DANGER : UITheme.LINE);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
        }
        g2.dispose();
        setForeground(enabled ? textColor() : UITheme.MUTED);
        super.paintComponent(g);
    }
}
