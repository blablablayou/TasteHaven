package com.restaurant.frontend.theme;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.image.BufferedImage;

/**
 * The TasteHaven logo: a mango-coloured round badge holding a bowl of rice, followed by the
 * wordmark "Taste" (bold) + "Haven" (regular). Used in every header so the brand looks the same
 * on the customer screen, the staff screens and the sign-in dialog.
 *
 * [MODULE 4 - Constructors] BrandMark(size) chains to BrandMark(size, onDark) with this(...).
 * [MODULE 6 - Inheritance] Extends JComponent and paints itself.
 * [MODULE 9 - Polymorphism] Overrides paintComponent() and getPreferredSize().
 */
public class BrandMark extends JComponent {

    public enum Size { LARGE, SMALL }

    private final int iconSize;
    private final Font boldFont;
    private final Font lightFont;
    private final Color firstColor;
    private final Color secondColor;

    public BrandMark(Size size) {
        this(size, false);
    }

    /** @param onDark true for the charcoal staff headers (white text) */
    public BrandMark(Size size, boolean onDark) {
        boolean large = size == Size.LARGE;
        iconSize = large ? 42 : 30;
        float points = large ? 27f : 19f;
        boldFont = new Font(UITheme.FAMILY, Font.BOLD, Math.round(points));
        lightFont = new Font(UITheme.FAMILY, Font.PLAIN, Math.round(points));
        firstColor = onDark ? Color.WHITE : UITheme.INK;
        secondColor = onDark ? UITheme.STAFF_SOFT : UITheme.MUTED;
        setOpaque(false);
        setToolTipText(null);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics bold = getFontMetrics(boldFont);
        FontMetrics light = getFontMetrics(lightFont);
        int textWidth = bold.stringWidth("Taste") + light.stringWidth("Haven");
        int height = Math.max(iconSize, bold.getHeight()) + 2;
        return new Dimension(iconSize + gap() + textWidth + 4, height);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    private int gap() {
        return Math.round(iconSize * 0.32f);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.antialias(g2);
        int y = (getHeight() - iconSize) / 2;
        paintIcon(g2, 0, y, iconSize);

        FontMetrics bold = g2.getFontMetrics(boldFont);
        int baseline = (getHeight() - bold.getHeight()) / 2 + bold.getAscent();
        int x = iconSize + gap();
        g2.setFont(boldFont);
        g2.setColor(firstColor);
        g2.drawString("Taste", x, baseline);
        x += bold.stringWidth("Taste");
        g2.setFont(lightFont);
        g2.setColor(secondColor);
        g2.drawString("Haven", x, baseline);
        g2.dispose();
    }

    /** Draws the round logo badge. [MODULE 2] static: also used for the window icon. */
    public static void paintIcon(Graphics2D g, double x, double y, double s) {
        g.setColor(UITheme.ACCENT);
        g.fill(new Ellipse2D.Double(x, y, s, s));

        double cx = x + s / 2;
        // rice dome
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(cx - s * 0.25, y + s * 0.30, s * 0.50, s * 0.34));
        // bowl
        g.setColor(UITheme.INK);
        g.fill(new Arc2D.Double(cx - s * 0.31, y + s * 0.22, s * 0.62, s * 0.56, 180, 180, Arc2D.CHORD));
        // rim
        g.setStroke(new BasicStroke((float) Math.max(1.5, s * 0.05), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine((int) Math.round(cx - s * 0.33), (int) Math.round(y + s * 0.50),
                (int) Math.round(cx + s * 0.33), (int) Math.round(y + s * 0.50));
        // one curl of steam
        GeneralPath steam = new GeneralPath();
        steam.moveTo(cx, y + s * 0.27);
        steam.curveTo(cx - s * 0.07, y + s * 0.22, cx + s * 0.07, y + s * 0.17, cx, y + s * 0.12);
        g.setColor(UITheme.INK);
        g.draw(steam);
    }

    /** The logo badge as an image, for the window and taskbar icon. */
    public static Image iconImage(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        UITheme.antialias(g);
        paintIcon(g, 0, 0, size);
        g.dispose();
        return img;
    }
}
