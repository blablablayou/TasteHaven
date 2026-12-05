package com.restaurant.frontend.theme;

import com.restaurant.backend.model.MenuItem;

import javax.swing.JComponent;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/**
 * Shows a dish photo (or its drawn placeholder) with rounded corners.
 * Sold-out dishes are washed out, so guests can tell at a glance.
 *
 * [MODULE 6 / 9] Extends JComponent and overrides paintComponent().
 */
public class DishImageView extends JComponent {

    private MenuItem item;
    private final int arc;

    public DishImageView(MenuItem item, int preferredWidth, int preferredHeight, int arc) {
        this.item = item;
        this.arc = arc;
        setPreferredSize(new Dimension(preferredWidth, preferredHeight));
        setOpaque(false);
    }

    /** [MODULE 4] Default rounding via this(...). */
    public DishImageView(MenuItem item, int preferredWidth, int preferredHeight) {
        this(item, preferredWidth, preferredHeight, 10);
    }

    public void setItem(MenuItem item) {
        this.item = item;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.antialias(g2);
        RoundRectangle2D shape = new RoundRectangle2D.Double(0, 0, w, h, arc, arc);
        if (item == null) {
            g2.setColor(UITheme.LINE);
            g2.fill(shape);
            g2.dispose();
            return;
        }
        // Render at device resolution, so photos stay sharp on 125%/150% Windows scaling.
        double scale = g2.getTransform().getScaleX();
        int pw = (int) Math.ceil(w * scale);
        int ph = (int) Math.ceil(h * scale);
        BufferedImage img = DishImages.render(item, pw, ph);
        g2.clip(shape);
        g2.drawImage(img, 0, 0, w, h, null);
        if (!item.isAvailable()) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.55f));
            g2.setColor(Color.WHITE);
            g2.fill(shape);
        }
        g2.dispose();
    }
}
