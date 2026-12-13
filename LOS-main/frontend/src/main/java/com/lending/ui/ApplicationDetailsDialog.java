package com.lending.ui;

import com.lending.model.Customer;
import com.lending.model.Disbursement;
import com.lending.model.LoanApplication;
import com.lending.util.CurrencyFormatter;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Read-only full details for one application and its customer. */
public class ApplicationDetailsDialog extends JDialog {

    public ApplicationDetailsDialog(java.awt.Component parent, Customer customer,
                                    LoanApplication application, Disbursement disbursement) {
        super(SwingUtilities.getWindowAncestor(parent), "Application Details",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        setSize(720, 560);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JTextArea text = new JTextArea();
        text.setEditable(false);
        text.setFont(UiTheme.MONO_FONT);
        text.setText(buildText(customer, application, disbursement));
        text.setCaretPosition(0);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        JButton close = UiTheme.button("Close");
        close.addActionListener(e -> dispose());
        buttons.add(close);

        add(UiTheme.heading("Application " + application.getApplicationNumber()), BorderLayout.NORTH);
        add(new JScrollPane(text), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private String buildText(Customer customer, LoanApplication app, Disbursement disbursement) {
        StringBuilder text = new StringBuilder();
        text.append("CUSTOMER\n");
        text.append("  ID         : ").append(customer.getCustomerId()).append('\n');
        text.append("  Name       : ").append(customer.getName()).append('\n');
        text.append("  DOB        : ").append(customer.getDateOfBirth()).append('\n');
        text.append("  Mobile     : ").append(customer.getMobile()).append('\n');
        text.append("  Address    : ").append(customer.getAddress()).append('\n');
        text.append("  KYC        : ").append(customer.getKycDetails()).append('\n');
        text.append('\n');
        text.append("APPLICATION\n");
        text.append("  Number     : ").append(app.getApplicationNumber()).append('\n');
        text.append("  Status     : ").append(app.getStatus()).append('\n');
        text.append("  Product    : ").append(app.getProduct()).append('\n');
        text.append("  Branch     : ").append(app.getBranchCode()).append(" - ").append(app.getBranchName()).append('\n');
        text.append("  Amount     : ").append(CurrencyFormatter.formatInr(app.getRequestedAmount())).append('\n');
        text.append("  Tenure     : ").append(app.getTenureMonths()).append(" months\n");
        text.append("  Income     : ").append(CurrencyFormatter.formatInr(app.getMonthlyIncome())).append('\n');
        text.append("  Obligations: ").append(CurrencyFormatter.formatInr(app.getExistingMonthlyObligations())).append('\n');
        text.append('\n');
        text.append("ASSESSMENT\n");
        text.append("  Rate       : ").append(CurrencyFormatter.formatPercent(app.getAnnualInterestRate())).append('\n');
        text.append("  EMI        : ").append(CurrencyFormatter.formatInr(app.getProposedEmi())).append('\n');
        text.append("  FOIR       : ").append(CurrencyFormatter.formatPercent(app.getFoirPercentage())).append('\n');
        text.append("  Eligible   : ").append(app.getEligible()).append('\n');
        text.append("  Reasons    : ").append(app.getEligibilityReasons() == null ? "-" : app.getEligibilityReasons()).append('\n');
        text.append('\n');
        text.append("DECISIONS\n");
        text.append("  Reviewer   : ").append(app.getReviewerCode()).append(" at ").append(app.getDecidedAt()).append('\n');
        text.append("  Reason     : ").append(app.getDecisionReason()).append('\n');
        text.append("  Credit by  : ").append(app.getCreditDecidedBy()).append(" at ").append(app.getCreditDecidedAt()).append('\n');
        text.append("  Approved   : ").append(CurrencyFormatter.formatInr(app.getApprovedAmount())).append('\n');
        text.append("  Form       : ").append(app.getApplicationFormPath()).append('\n');
        if (disbursement != null) {
            text.append('\n');
            text.append("DISBURSEMENT\n");
            text.append("  Reference  : ").append(disbursement.getReference()).append('\n');
            text.append("  Amount     : ").append(CurrencyFormatter.formatInr(disbursement.getAmount())).append('\n');
            text.append("  Date       : ").append(disbursement.getDisbursedAt()).append('\n');
        }
        return text.toString();
    }
}
