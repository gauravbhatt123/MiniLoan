package com.lending.ui;

import com.lending.model.Customer;
import com.lending.service.BusinessException;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Modal dialog used to register a new customer. */
public class CustomerDialog extends JDialog {

    private final UiServices services;
    private final JTextField nameField = new JTextField(24);
    private final JTextField dobField = new JTextField(12);
    private final JTextField mobileField = new JTextField(14);
    private final JTextField addressField = new JTextField(30);
    private final JTextField kycField = new JTextField(24);
    private Customer savedCustomer;

    public CustomerDialog(java.awt.Component parent, UiServices services) {
        super(SwingUtilities.getWindowAncestor(parent), "Register Customer",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        this.services = services;
        setSize(520, 360);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(UiTheme.BACKGROUND);
        setContentPane(content);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Full name", nameField);
        addRow(form, gbc, 1, "Date of birth (yyyy-MM-dd)", dobField);
        addRow(form, gbc, 2, "Mobile (10 digits)", mobileField);
        addRow(form, gbc, 3, "Address", addressField);
        addRow(form, gbc, 4, "KYC details", kycField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.setOpaque(false);
        JButton save = UiTheme.primaryButton("Save Customer");
        save.addActionListener(e -> save());
        JButton cancel = UiTheme.button("Cancel");
        cancel.addActionListener(e -> dispose());
        buttons.add(cancel);
        buttons.add(save);

        add(UiTheme.heading("New Customer"), BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        form.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(field, gbc);
    }

    private void save() {
        LocalDate dob;
        try {
            dob = LocalDate.parse(dobField.getText().trim());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Date of birth must be in yyyy-MM-dd format.",
                    "Invalid Date", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Customer customer = new Customer(nameField.getText(), dob, mobileField.getText(),
                addressField.getText(), kycField.getText());
        new UiWorker<>(() -> services.customers.createCustomer(customer), saved -> {
            savedCustomer = saved;
            JOptionPane.showMessageDialog(this, "Customer created with ID " + saved.getCustomerId() + ".",
                    "Customer Saved", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }, error -> UiDialogs.showError(this, "Could not save customer", error)).execute();
    }

    public boolean isSaved() {
        return savedCustomer != null;
    }

    public Customer getSavedCustomer() {
        return savedCustomer;
    }
}
