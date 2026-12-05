package com.restaurant.frontend.dialog;

import com.restaurant.backend.model.User;
import com.restaurant.backend.service.AuthService;
import com.restaurant.backend.service.ValidationException;
import com.restaurant.frontend.theme.BrandMark;
import com.restaurant.frontend.theme.PillButton;
import com.restaurant.frontend.theme.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;

/**
 * Staff sign-in. Never shown on the customer screen. It opens only with Ctrl+Shift+L or a
 * double-click on the customer footer (see MainFrame).
 *
 * [MODULE 6 - Inheritance] Extends JDialog, so it inherits modality, packing and positioning.
 * [MODULE 5 - Encapsulation] The signed-in user is private; callers read it through
 *     getAuthenticatedUser() after the dialog closes.
 */
public class HiddenLoginDialog extends JDialog {

    private final AuthService authService;
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel errorLabel = UITheme.label(" ", UITheme.SMALL, UITheme.DANGER);
    private User authenticatedUser;

    public HiddenLoginDialog(Window owner, AuthService authService) {
        super(owner, "Staff sign-in", ModalityType.APPLICATION_MODAL);
        this.authService = authService;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        setContentPane(buildContent());
        pack();
        setLocationRelativeTo(owner);
    }

    private JComponent buildContent() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.SURFACE);

        // Charcoal strip so staff can tell at a glance that this is not a customer screen.
        JPanel strip = new JPanel();
        strip.setLayout(new BoxLayout(strip, BoxLayout.Y_AXIS));
        strip.setBackground(UITheme.STAFF);
        strip.setBorder(UITheme.padding(18, 24, 18, 24));
        BrandMark mark = new BrandMark(BrandMark.Size.SMALL, true);
        mark.setAlignmentX(Component.LEFT_ALIGNMENT);
        strip.add(mark);
        strip.add(Box.createVerticalStrut(12));
        JLabel heading = UITheme.label("Staff sign-in", UITheme.TITLE, java.awt.Color.WHITE);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        strip.add(heading);
        strip.add(Box.createVerticalStrut(4));
        strip.add(UITheme.label("For TasteHaven managers and cashiers.", UITheme.SMALL, UITheme.STAFF_SOFT));
        root.add(strip, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setBorder(UITheme.padding(20, 24, 8, 24));
        UITheme.styleField(usernameField);
        UITheme.styleField(passwordField);
        form.add(fieldBlock("Username", usernameField));
        form.add(Box.createVerticalStrut(12));
        form.add(fieldBlock("Password", passwordField));
        form.add(Box.createVerticalStrut(8));
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(errorLabel);
        root.add(form, BorderLayout.CENTER);

        PillButton cancel = new PillButton("Cancel", PillButton.Variant.GHOST);
        PillButton signIn = new PillButton("Sign in", PillButton.Variant.STAFF);
        cancel.addActionListener(e -> dispose());
        signIn.addActionListener(e -> attemptLogin());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.setBorder(UITheme.padding(4, 24, 20, 20));
        actions.add(cancel);
        actions.add(signIn);
        root.add(actions, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(signIn);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        return root;
    }

    private JPanel fieldBlock(String caption, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(UITheme.label(caption, UITheme.SMALL_BOLD, UITheme.MUTED), BorderLayout.NORTH);
        field.setPreferredSize(new Dimension(300, 38));
        p.add(field, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return p;
    }

    private void attemptLogin() {
        try {
            // [MODULE 3] Calls the char[] overload of AuthService.login.
            authenticatedUser = authService.login(usernameField.getText(), passwordField.getPassword());
            dispose();
        } catch (ValidationException ex) {
            errorLabel.setText(ex.getMessage());
            passwordField.setText("");
            passwordField.requestFocusInWindow();
        }
    }

    /** Shows the dialog and blocks until it closes. @return the user, or null if cancelled */
    public User showDialog() {
        setVisible(true);
        return authenticatedUser;
    }

    public User getAuthenticatedUser() {
        return authenticatedUser;
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            usernameField.requestFocusInWindow();
        }
        super.setVisible(visible);
    }
}
