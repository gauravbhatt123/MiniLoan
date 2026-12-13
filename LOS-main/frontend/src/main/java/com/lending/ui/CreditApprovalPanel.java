package com.lending.ui;

import com.lending.model.ApplicationStatus;
import com.lending.model.ApplicationSummary;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Path;

/** Credit approval queue: CREDIT_APPROVAL applications become APPROVED or REJECTED. */
public class CreditApprovalPanel extends UiPanel {

    private final ApplicationQueueTable queue = new ApplicationQueueTable();
    private final ApplicationUiSupport support;
    private final JLabel resultLabel = UiTheme.muted("Loading credit approval queue...");

    public CreditApprovalPanel(UiServices services) {
        super(services);
        support = new ApplicationUiSupport(services);

        JPanel north = new JPanel(new BorderLayout(10, 8));
        north.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiTheme.title("Credit Approval"), BorderLayout.WEST);
        header.add(UiTheme.muted("Final approval generates the Application Form"), BorderLayout.EAST);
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
        addButton(actions, "View Details", () -> {
            ApplicationSummary summary = queue.selected();
            if (summary != null) {
                support.showDetails(this, summary.getApplicationNumber());
            }
        });
        addButton(actions, "Credit Approve", this::approve);
        JButton reject = UiTheme.dangerButton("Credit Reject");
        reject.addActionListener(e -> reject());
        actions.add(reject);
        addButton(actions, "Regenerate Form", this::regenerateForm);
        add(actions, BorderLayout.SOUTH);

        refresh();
    }

    private void addButton(JPanel panel, String text, Runnable action) {
        JButton button = UiTheme.button(text);
        button.addActionListener(e -> action.run());
        panel.add(button);
    }

    @Override
    public void refresh() {
        runTask("Could not load credit approval queue", () -> services.applications.searchApplications(
                ApplicationStatus.CREDIT_APPROVAL, null, null, ""), summaries -> {
            queue.setSummaries(summaries);
            resultLabel.setText(summaries.isEmpty() ? "No applications awaiting credit approval."
                    : summaries.size() + " application(s) awaiting credit approval.");
        }, error -> resultLabel.setText("Credit approval queue could not be loaded."));
    }

    private ApplicationSummary selected() {
        ApplicationSummary summary = queue.selected();
        if (summary == null) {
            return null;
        }
        if (summary.getStatus() != ApplicationStatus.CREDIT_APPROVAL) {
            UiDialogs.showInfo(this, "Credit Approval", "This application is no longer in CREDIT_APPROVAL. Refresh the list.");
            return null;
        }
        return summary;
    }

    private void approve() {
        ApplicationSummary summary = selected();
        if (summary == null) {
            return;
        }
        String approver = UiDialogs.askRequiredText(this, "Credit Approve", "Credit officer code (e.g. CRD01):");
        if (approver == null) {
            return;
        }
        String remarks = UiDialogs.askText(this, "Credit Approve", "Remarks (optional):", "");
        if (remarks == null) {
            return;
        }
        if (!UiDialogs.confirm(this, "Confirm Credit Approval",
                "Approve " + summary.getApplicationNumber() + "? The Application Form will be generated.")) {
            return;
        }
        String number = summary.getApplicationNumber();
        runTask("Credit approval failed", () -> services.reviews.creditApprove(number, approver, remarks),
                form -> {
                    UiDialogs.showInfo(this, "Credit Approved",
                            number + " is APPROVED.\nApplication Form: " + ((Path) form).toAbsolutePath());
                    refresh();
                }, error -> { });
    }

    private void reject() {
        ApplicationSummary summary = selected();
        if (summary == null) {
            return;
        }
        String approver = UiDialogs.askRequiredText(this, "Credit Reject", "Credit officer code (e.g. CRD01):");
        if (approver == null) {
            return;
        }
        String reason = UiDialogs.askRequiredText(this, "Credit Reject", "Rejection reason (required):");
        if (reason == null) {
            return;
        }
        if (!UiDialogs.confirm(this, "Confirm Credit Rejection", "Reject " + summary.getApplicationNumber() + "?")) {
            return;
        }
        String number = summary.getApplicationNumber();
        runTask("Credit rejection failed", () -> {
            services.reviews.creditReject(number, approver, reason);
            return null;
        }, result -> {
            UiDialogs.showInfo(this, "Credit Rejected", number + " moved to REJECTED.");
            refresh();
        }, error -> { });
    }

    private void regenerateForm() {
        ApplicationSummary summary = queue.selected();
        if (summary == null) {
            return;
        }
        String number = summary.getApplicationNumber();
        runTask("Could not regenerate form", () -> services.reviews.regenerateApplicationForm(number),
                form -> UiDialogs.showInfo(this, "Application Form", "Form written to " + ((Path) form).toAbsolutePath()),
                error -> { });
    }
}
