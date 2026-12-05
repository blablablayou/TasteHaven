package com.restaurant.frontend.theme;

import javax.swing.JTextField;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

/** A text field that shows grey hint text while it is empty. */
public class HintTextField extends JTextField {

    private final String hint;

    public HintTextField(String hint, int columns) {
        super(columns);
        this.hint = hint;
        UITheme.styleField(this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            UITheme.antialias(g2);
            g2.setColor(UITheme.MUTED);
            g2.setFont(getFont());
            Insets in = getInsets();
            int y = (getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent();
            g2.drawString(hint, in.left, y);
            g2.dispose();
        }
    }
}
