package com.restaurant.frontend.theme;

import javax.swing.JToggleButton;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** A pill-shaped filter chip (the category filters on the customer screen). */
public class ChipToggle extends JToggleButton {

    public ChipToggle(String text) {
        super(text);
        setFont(UITheme.SMALL_BOLD);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(UITheme.padding(7, 14, 7, 14));
    }

    /** A little extra width so bold text never gets cut to "Take-o...". */
    @Override
    public java.awt.Dimension getPreferredSize() {
        java.awt.Dimension d = super.getPreferredSize();
        return new java.awt.Dimension(d.width + 8, d.height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.antialias(g2);
        int w = getWidth();
        int h = getHeight();
        if (isSelected()) {
            g2.setColor(UITheme.PRIMARY);
            g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            setForeground(java.awt.Color.WHITE);
        } else {
            g2.setColor(getModel().isRollover() ? UITheme.PRIMARY_SOFT : UITheme.SURFACE);
            g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            g2.setColor(UITheme.LINE);
            g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
            setForeground(UITheme.INK);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
