package com.lending.ui;

import com.lending.model.ApplicationStatus;
import com.lending.model.ApplicationSummary;
import com.lending.model.Disbursement;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Disbursement queue: APPROVED applications can be disbursed exactly once. */
public class DisbursementPanel extends UiPanel {

    private final ApplicationQueueTable queue = new ApplicationQueueTable();
    private final ApplicationUiSupport support;
    private final JLabel resultLabel = UiTheme.muted("Loading approved applications...");

    public DisbursementPanel(UiServices services) {
        super(services);
        support = new ApplicationUiSupport(services);

        JPanel north = new JPanel(new BorderLayout(10, 8));
        north.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiTheme.title("Disbursement"), BorderLayout.WEST);
        header.add(UiTheme.muted("APPROVED applications ready for one-time disbursement"), BorderLayout.EAST);
        north.add(header, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controls.setOpaque(false);
        JButton refresh = UiTheme.button("Refresh");
        refresh.addActionListener(e -> refresh());
        controls.add(refresh);
        controls.add(resultLabel);
        north.add(controls, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        center.add(queue.getScrollPane(), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        actions.setOpaque(false);
        JButton details = UiTheme.button("View Details");
        details.addActionListener(e -> {
            ApplicationSummary summary = queue.selected();
            if (summary != null) {
                support.showDetails(this, summary.getApplicationNumber());
            }
        });
        actions.add(details);
        JButton disburse = UiTheme.primaryButton("Disburse");
        disburse.addActionListener(e -> disburse(false));
        actions.add(disburse);
        JButton simulate = UiTheme.button("Simulate Failure");
        simulate.setToolTipText("Runs the disbursement transaction and forces a rollback for testing");
        simulate.addActionListener(e -> disburse(true));
        actions.add(simulate);
        add(actions, BorderLayout.SOUTH);

        refresh();
    }

    @Override
    public void refresh() {
        runTask("Could not load approved applications", () -> services.applications.searchApplications(
                ApplicationStatus.APPROVED, null, null, ""), summaries -> {
            queue.setSummaries(summaries);
            resultLabel.setText(summaries.isEmpty() ? "No approved applications pending disbursement."
                    : summaries.size() + " approved application(s) pending disbursement.");
        }, error -> resultLabel.setText("Approved applications could not be loaded."));
    }

    private ApplicationSummary selected() {
        ApplicationSummary summary = queue.selected();
        if (summary == null) {
            return null;
        }
        if (summary.getStatus() != ApplicationStatus.APPROVED) {
            UiDialogs.showInfo(this, "Disbursement", "Only APPROVED applications can be disbursed. Refresh the list.");
            return null;
        }
        return summary;
    }

    private void disburse(boolean simulateFailure) {
        ApplicationSummary summary = selected();
        if (summary == null) {
            return;
        }
        String title = simulateFailure ? "Simulate Failure" : "Disburse Application";
        String user = UiDialogs.askRequiredText(this, title, "Disbursement user code (e.g. OPS01):");
        if (user == null) {
            return;
        }
        String reference = UiDialogs.askText(this, title,
                "Disbursement reference (optional; blank generates DISB-yyyyMMdd-NNNN):", "");
        if (reference == null) {
            return;
        }
        String message = simulateFailure
                ? "This is a controlled failure test. The transaction will be rolled back.\nContinue?"
                : "Disburse " + summary.getApplicationNumber() + " for "
                        + UiTheme.money(summary.getApplication().getRequestedAmount()) + "?";
        if (!UiDialogs.confirm(this, simulateFailure ? "Confirm Failure Simulation" : "Confirm Disbursement", message)) {
            return;
        }
        String number = summary.getApplicationNumber();
        if (simulateFailure) {
            runTask("Failure simulation failed", () -> {
                try {
                    services.disbursements.disburse(number, reference, user, true);
                    return Boolean.FALSE;
                } catch (IllegalStateException expected) {
                    return Boolean.TRUE;
                }
            }, rolledBack -> {
                if (Boolean.TRUE.equals(rolledBack)) {
                    UiDialogs.showInfo(this, "Rollback Demonstrated",
                            "The transaction failed after inserting the disbursement row and was rolled back. No status change or disbursement record remains.");
                } else {
                    UiDialogs.showWarning(this, "Unexpected Result", "The simulated disbursement unexpectedly succeeded.");
                }
                refresh();
            }, error -> { });
            return;
        }
        runTask("Disbursement failed", () -> services.disbursements.disburse(number, reference, user, false),
                confirmation -> {
                    Disbursement disbursement = confirmation.getDisbursement();
                    UiDialogs.showInfo(this, "Disbursed", "Application: " + confirmation.getApplicationNumber()
                            + "\nCustomer: " + confirmation.getCustomerName()
                            + "\nAmount: " + UiTheme.money(disbursement.getAmount())
                            + "\nReference: " + disbursement.getReference()
                            + "\nDate: " + UiTheme.dateTime(disbursement.getDisbursedAt()));
                    refresh();
                }, error -> { });
    }
}
