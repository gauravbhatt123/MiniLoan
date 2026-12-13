package com.lending.ui;

import com.lending.model.ApplicationStatus;
import com.lending.model.Customer;
import com.lending.model.EligibilityResult;
import com.lending.model.LoanApplication;
import com.lending.model.LoanProduct;
import com.lending.model.ProductRules;
import com.lending.util.AppConfig;
import com.lending.util.BusinessDateUtil;
import com.lending.util.CurrencyFormatter;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSpinner.NumberEditor;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Create or edit a loan application. Editing is allowed only for DRAFT applications. */
public class LoanApplicationDialog extends JDialog {

    private final UiServices services;
    private final LoanApplication existing;
    private final Runnable onSaved;

    private final JLabel customerLabel = new JLabel("No customer selected");
    private final JComboBox<LoanProduct> productCombo = new JComboBox<>(LoanProduct.values());
    private final JComboBox<String> branchCombo = new JComboBox<>();
    private final Map<String, String> branches = AppConfig.getBranches();
    private final JLabel rulesLabel = UiTheme.muted("");
    private final JTextField amountField = new JTextField(14);
    private final JSpinner tenureSpinner = new JSpinner(new SpinnerNumberModel(12, 1, 600, 1));
    private final JTextField incomeField = new JTextField(14);
    private final JTextField obligationsField = new JTextField(14);
    private final JTextField userCodeField = new JTextField(12);
    private Customer selectedCustomer;

    public LoanApplicationDialog(java.awt.Component parent, UiServices services,
                                 LoanApplication existing, Runnable onSaved) {
        super(SwingUtilities.getWindowAncestor(parent), existing == null ? "New Loan Application" : "Edit Draft",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        this.services = services;
        this.existing = existing;
        this.onSaved = onSaved;
        setSize(680, 560);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        for (Map.Entry<String, String> branch : branches.entrySet()) {
            branchCombo.addItem(branch.getKey() + " - " + branch.getValue());
        }
        ((NumberEditor) tenureSpinner.getEditor()).getTextField().setColumns(6);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        if (existing == null) {
            gbc.gridx = 0;
            gbc.gridy = row;
            form.add(new JLabel("Customer"), gbc);
            JPanel customerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            customerPanel.setOpaque(false);
            customerPanel.add(customerLabel);
            JButton choose = UiTheme.button("Choose Customer");
            choose.addActionListener(e -> chooseCustomer());
            customerPanel.add(choose);
            gbc.gridx = 1;
            form.add(customerPanel, gbc);
            row++;
        } else {
            customerLabel.setText("Customer ID " + existing.getCustomerId());
        }

        addRow(form, gbc, row++, "Product", productCombo);
        addRow(form, gbc, row++, "Branch", branchCombo);
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(rulesLabel, gbc);
        gbc.gridx = 1;
        gbc.gridy = row++;
        form.add(new JLabel(" "), gbc);
        addRow(form, gbc, row++, "Requested amount (INR)", amountField);
        addRow(form, gbc, row++, "Tenure (months)", tenureSpinner);
        addRow(form, gbc, row++, "Monthly net income (INR)", incomeField);
        addRow(form, gbc, row++, "Existing monthly obligations (INR)", obligationsField);
        addRow(form, gbc, row++, "User code", userCodeField);

        productCombo.addActionListener(e -> updateProductRules());
        updateProductRules();
        if (existing != null) {
            productCombo.setSelectedItem(existing.getProduct());
            productCombo.setEnabled(false);
            selectBranch(existing.getBranchCode());
            amountField.setText(existing.getRequestedAmount() == null ? "" : existing.getRequestedAmount().toPlainString());
            tenureSpinner.setValue(existing.getTenureMonths() == null ? 12 : existing.getTenureMonths());
            incomeField.setText(existing.getMonthlyIncome() == null ? "" : existing.getMonthlyIncome().toPlainString());
            obligationsField.setText(existing.getExistingMonthlyObligations() == null ? ""
                    : existing.getExistingMonthlyObligations().toPlainString());
        }

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.setOpaque(false);
        JButton cancel = UiTheme.button("Cancel");
        cancel.addActionListener(e -> dispose());
        buttons.add(cancel);
        if (existing == null) {
            JButton check = UiTheme.button("Check Eligibility");
            check.addActionListener(e -> checkEligibility());
            JButton saveDraft = UiTheme.button("Save Draft");
            saveDraft.addActionListener(e -> saveDraft());
            JButton saveSubmit = UiTheme.primaryButton("Save & Submit");
            saveSubmit.addActionListener(e -> saveAndSubmit());
            buttons.add(check);
            buttons.add(saveDraft);
            buttons.add(saveSubmit);
        } else {
            JButton save = UiTheme.primaryButton("Save Changes");
            save.addActionListener(e -> saveChanges());
            buttons.add(save);
        }

        JPanel scroll = new JPanel(new BorderLayout());
        scroll.setOpaque(false);
        scroll.add(new JScrollPane(form), BorderLayout.CENTER);
        add(UiTheme.heading(existing == null ? "New Loan Application" : "Edit Draft " + existing.getApplicationNumber()),
                BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        form.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(field, gbc);
    }

    private void chooseCustomer() {
        CustomerPickerDialog picker = new CustomerPickerDialog(this, services);
        picker.setVisible(true);
        if (picker.getSelectedCustomer() != null) {
            selectedCustomer = picker.getSelectedCustomer();
            customerLabel.setText(selectedCustomer.getCustomerId() + " - " + selectedCustomer.getName());
        }
    }

    private void updateProductRules() {
        LoanProduct product = (LoanProduct) productCombo.getSelectedItem();
        if (product == null) {
            rulesLabel.setText("");
            return;
        }
        ProductRules rules = AppConfig.getProductRules(product);
        rulesLabel.setText("Rules: " + CurrencyFormatter.formatInr(rules.getMinAmount()) + " to "
                + CurrencyFormatter.formatInr(rules.getMaxAmount()) + ", tenure " + rules.getMinTenureMonths()
                + "-" + rules.getMaxTenureMonths() + " months, min income "
                + CurrencyFormatter.formatInr(rules.getMinMonthlyIncome()) + ", rate "
                + CurrencyFormatter.formatPercent(rules.getAnnualInterestRate()));
        tenureSpinner.setModel(new SpinnerNumberModel(
                Math.min(Math.max(rules.getMinTenureMonths(), (Integer) tenureSpinner.getValue()), rules.getMaxTenureMonths()),
                rules.getMinTenureMonths(), rules.getMaxTenureMonths(), 1));
    }

    private void selectBranch(String branchCode) {
        for (int i = 0; i < branchCombo.getItemCount(); i++) {
            if (branchCombo.getItemAt(i).startsWith(branchCode + " -")) {
                branchCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private LoanApplication buildApplication() throws IllegalArgumentException {
        LoanApplication application = new LoanApplication();
        if (existing == null) {
            if (selectedCustomer == null) {
                throw new IllegalArgumentException("Choose a customer first.");
            }
            application.setCustomerId(selectedCustomer.getCustomerId());
            application.setProduct((LoanProduct) productCombo.getSelectedItem());
            application.setCreatedBy(userCodeField.getText().trim());
        } else {
            application.setApplicationNumber(existing.getApplicationNumber());
            application.setCustomerId(existing.getCustomerId());
            application.setProduct(existing.getProduct());
        }
        String branch = (String) branchCombo.getSelectedItem();
        application.setBranchCode(branch.substring(0, branch.indexOf(" -")));
        application.setRequestedAmount(parseDecimal(amountField.getText()));
        application.setTenureMonths((Integer) tenureSpinner.getValue());
        application.setMonthlyIncome(parseDecimal(incomeField.getText()));
        application.setExistingMonthlyObligations(parseDecimal(obligationsField.getText()));
        return application;
    }

    private BigDecimal parseDecimal(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(text.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Amount must be a number (example: 100000 or 1,00,000).");
        }
    }

    private void saveDraft() {
        LoanApplication draft;
        try {
            draft = buildApplication();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Check Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (existing == null && draft.getCreatedBy().isBlank()) {
            JOptionPane.showMessageDialog(this, "User code is required.", "Check Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        runSave(draft, false);
    }

    private void saveAndSubmit() {
        LoanApplication draft;
        try {
            draft = buildApplication();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Check Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (draft.getCreatedBy().isBlank()) {
            JOptionPane.showMessageDialog(this, "User code is required.", "Check Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        runSave(draft, true);
    }

    private void saveChanges() {
        LoanApplication changes;
        try {
            changes = buildApplication();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Check Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String userCode = userCodeField.getText().trim();
        if (userCode.isBlank()) {
            JOptionPane.showMessageDialog(this, "User code is required.", "Check Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new UiWorker<>(() -> services.applications.editDraft(changes, userCode), updated -> {
            JOptionPane.showMessageDialog(this, "Draft " + updated.getApplicationNumber() + " updated.",
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
            saved();
        }, error -> UiDialogs.showError(this, "Could not update draft", error)).execute();
    }

    private void runSave(LoanApplication draft, boolean submit) {
        new UiWorker<>(() -> {
            LoanApplication saved = existing == null ? services.applications.createDraft(draft) : draft;
            if (submit) {
                return services.applications.submit(saved.getApplicationNumber(), draft.getCreatedBy());
            }
            return null;
        }, result -> {
            if (submit) {
                EligibilityResult eligibility = (EligibilityResult) result;
                new EligibilityResultDialog(this,
                        draft.getApplicationNumber() == null ? "new application" : draft.getApplicationNumber(), eligibility).setVisible(true);
                JOptionPane.showMessageDialog(this,
                        eligibility.isEligible() ? "Application submitted and moved to UNDER_REVIEW."
                                : "Application submitted; automatic eligibility failed and it was REJECTED.",
                        "Submission Complete", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Draft application created.",
                        "Saved", JOptionPane.INFORMATION_MESSAGE);
            }
            saved();
        }, error -> UiDialogs.showError(this, "Could not save application", error)).execute();
    }

    private void checkEligibility() {
        LoanApplication draft;
        try {
            draft = buildApplication();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Check Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (selectedCustomer == null) {
            JOptionPane.showMessageDialog(this, "Choose a customer first.", "Check Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new UiWorker<>(() -> services.eligibility.assess(selectedCustomer, draft, BusinessDateUtil.today()),
                result -> new EligibilityResultDialog(this, "preview", result).setVisible(true),
                error -> UiDialogs.showError(this, "Eligibility check failed", error)).execute();
    }

    private void saved() {
        if (onSaved != null) {
            onSaved.run();
        }
        dispose();
    }
}
