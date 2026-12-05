package com.restaurant.frontend.theme;

import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.Dimension;
import java.awt.Rectangle;

/**
 * A vertical panel for use inside a JScrollPane. It always matches the viewport's width,
 * so it scrolls only up and down and never sideways.
 *
 * [MODULE 8 - Interfaces] Implements Swing's Scrollable interface.
 */
public class ScrollableColumn extends JPanel implements Scrollable {

    public ScrollableColumn() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 18; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return Math.max(18, r.height - 40); }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
}
