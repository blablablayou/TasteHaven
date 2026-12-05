package com.restaurant.frontend.theme;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;

/**
 * A white surface with rounded corners and a hairline outline.
 * [MODULE 4 - Constructors] Overloaded constructors chained with this(...).
 */
public class RoundedPanel extends JPanel {

    private Color fill;
    private Color outline;
    private final int radius;

    public RoundedPanel(LayoutManager layout, Color fill, Color outline, int radius) {
        super(layout);
        this.fill = fill;
        this.outline = outline;
        this.radius = radius;
        setOpaque(false);
    }

    public RoundedPanel(LayoutManager layout) {
        this(layout, UITheme.SURFACE, UITheme.LINE, UITheme.RADIUS);
    }

    public void setFill(Color fill) {
        this.fill = fill;
        repaint();
    }

    public void setOutline(Color outline) {
        this.outline = outline;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.antialias(g2);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        if (outline != null) {
            g2.setColor(outline);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
