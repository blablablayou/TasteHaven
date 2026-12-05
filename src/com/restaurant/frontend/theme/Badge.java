package com.restaurant.frontend.theme;

import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

/**
 * A small rounded status label ("Pending", "Paid", "Sold out").
 * [MODULE 6 - Inheritance] Extends JLabel and only changes how the background is painted.
 * [MODULE 9 - Polymorphism] Overrides paintComponent(), which Swing calls on our behalf.
 */
public class Badge extends JLabel {

    private Color fill = UITheme.PRIMARY_SOFT;

    public Badge(String text) {
        super(text, SwingConstants.CENTER);
        setFont(UITheme.SMALL_BOLD);
        setForeground(UITheme.PRIMARY);
        setBorder(UITheme.padding(3, 10, 3, 10));
        setOpaque(false);
    }

    public void setColors(Color background, Color foreground) {
        this.fill = background;
        setForeground(foreground);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.antialias(g2);
        g2.setColor(fill);
        int h = getHeight();
        g2.fillRoundRect(0, 0, getWidth(), h, h, h);
        g2.dispose();
        super.paintComponent(g);
    }
}
