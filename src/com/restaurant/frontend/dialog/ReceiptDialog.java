package com.restaurant.frontend.dialog;

import com.restaurant.backend.model.Receipt;
import com.restaurant.backend.service.BillingService;
import com.restaurant.frontend.theme.PillButton;
import com.restaurant.frontend.theme.RoundedPanel;
import com.restaurant.frontend.theme.UITheme;

import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;

/**
 * Shows a receipt on a paper-like card, with buttons to save it as .txt or print it.
 * [MODULE 6 - Inheritance] Extends JDialog.
 */
public class ReceiptDialog extends JDialog {

    private final Receipt receipt;
    private final BillingService billingService;

    public ReceiptDialog(Window owner, Receipt receipt, BillingService billingService) {
        super(owner, "Receipt " + receipt.getReceiptNo(), ModalityType.APPLICATION_MODAL);
        this.receipt = receipt;
        this.billingService = billingService;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setContentPane(buildContent());
        pack();
        setLocationRelativeTo(owner);
    }

    private JComponent buildContent() {
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(UITheme.BACKGROUND);
        root.setBorder(UITheme.padding(20, 20, 16, 20));

        JTextArea paper = new JTextArea(receipt.toPlainText());
        paper.setFont(UITheme.MONO);
        paper.setEditable(false);
        paper.setForeground(UITheme.INK);
        paper.setBackground(UITheme.SURFACE);
        paper.setBorder(UITheme.padding(4, 4, 4, 4));
        paper.setCaretPosition(0);
        paper.setColumns(Receipt.WIDTH + 8);   // generous: the 40-column layout must never clip
        paper.setRows(Math.min(30, paper.getLineCount()));

        RoundedPanel card = new RoundedPanel(new BorderLayout());
        card.setBorder(UITheme.padding(18, 22, 18, 22));
        card.add(UITheme.scroll(paper), BorderLayout.CENTER);
        root.add(card, BorderLayout.CENTER);

        PillButton save = new PillButton("Save as .txt", PillButton.Variant.GHOST);
        PillButton print = new PillButton("Print", PillButton.Variant.GHOST);
        PillButton done = new PillButton("Done", PillButton.Variant.PRIMARY);
        save.addActionListener(e -> saveAsText());
        print.addActionListener(e -> {
            try {
                paper.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Couldn't print: " + ex.getMessage(),
                        "Print receipt", JOptionPane.WARNING_MESSAGE);
            }
        });
        done.addActionListener(e -> dispose());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(save);
        actions.add(print);
        actions.add(done);
        root.add(actions, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(done);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        return root;
    }

    private void saveAsText() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save receipt");
        chooser.setFileFilter(new FileNameExtensionFilter("Text file (*.txt)", "txt"));
        chooser.setSelectedFile(new File(receipt.getReceiptNo() + "_" + receipt.getOrderId() + ".txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".txt")) {
            file = new File(file.getParentFile(), file.getName() + ".txt");
        }
        Object[] choices = {"Replace", "Keep old file"};
        if (file.exists() && JOptionPane.showOptionDialog(this, file.getName() + " already exists. Replace it?",
                "Save receipt", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, choices, choices[1]) != 0) {
            return;
        }
        try {
            billingService.exportReceipt(receipt, file);
            JOptionPane.showMessageDialog(this, "Saved to " + file.getAbsolutePath(),
                    "Receipt saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Couldn't save the receipt: " + ex.getMessage(),
                    "Save receipt", JOptionPane.WARNING_MESSAGE);
        }
    }
}
