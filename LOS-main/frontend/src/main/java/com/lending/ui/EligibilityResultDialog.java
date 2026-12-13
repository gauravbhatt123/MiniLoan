package com.lending.ui;

import com.lending.model.EligibilityResult;
import com.lending.util.CurrencyFormatter;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;

/** Shows the EMI/FOIR assessment and every failed eligibility rule. */
public class EligibilityResultDialog extends JDialog {

    public EligibilityResultDialog(java.awt.Component parent, String applicationNumber, EligibilityResult result) {
        super(SwingUtilities.getWindowAncestor(parent), "Eligibility Assessment",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        setSize(620, 420);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout(8, 4));
        top.setOpaque(false);
        top.add(UiTheme.heading("Assessment for " + applicationNumber), BorderLayout.WEST);
        JLabel status = new JLabel(result.isEligible() ? "ELIGIBLE" : "NOT ELIGIBLE");
        status.setFont(UiTheme.HEADING_FONT);
        status.setForeground(result.isEligible() ? UiTheme.SUCCESS : UiTheme.DANGER);
        top.add(status, BorderLayout.EAST);

        JTextArea text = new JTextArea();
        text.setEditable(false);
        text.setFont(UiTheme.MONO_FONT);
        text.setText(buildText(result));
        text.setCaretPosition(0);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        JButton close = UiTheme.button("Close");
        close.addActionListener(e -> dispose());
        buttons.add(close);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(text), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private String buildText(EligibilityResult result) {
        StringBuilder text = new StringBuilder();
        text.append("Annual interest rate : ").append(CurrencyFormatter.formatPercent(result.getAnnualInterestRate())).append('\n');
        text.append("Proposed EMI          : ").append(CurrencyFormatter.formatInr(result.getEmi())).append('\n');
        text.append("FOIR                  : ").append(CurrencyFormatter.formatPercent(result.getFoirPercentage())).append('\n');
        text.append('\n');
        List<String> reasons = result.getFailedReasons();
        if (reasons.isEmpty()) {
            text.append("All eligibility rules passed.\n");
        } else {
            text.append("Failed rules:\n");
            for (int i = 0; i < reasons.size(); i++) {
                text.append(i + 1).append(". ").append(reasons.get(i)).append('\n');
            }
        }
        return text.toString();
    }
}
