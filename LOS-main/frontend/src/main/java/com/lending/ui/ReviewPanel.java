package com.lending.ui;

import com.lending.model.ApplicationStatus;
import com.lending.model.ApplicationSummary;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/** Reviewer queue: UNDER_REVIEW applications can be approved to CREDIT_APPROVAL or rejected. */
public class ReviewPanel extends UiPanel {

    private final ApplicationQueueTable queue = new ApplicationQueueTable();
    private final ApplicationUiSupport support;
    private final JLabel resultLabel = UiTheme.muted("Loading review queue...");

    public ReviewPanel(UiServices services) {
        super(services);
        support = new ApplicationUiSupport(services);

        JPanel north = new JPanel(new BorderLayout(10, 8));
        north.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiTheme.title("Credit Review"), BorderLayout.WEST);
        header.add(UiTheme.muted("UNDER_REVIEW applications awaiting a reviewer decision"), BorderLayout.EAST);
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
        addButton(actions, "Approve", this::approve);
        JButton reject = UiTheme.dangerButton("Reject");
        reject.addActionListener(e -> reject());
        actions.add(reject);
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
        runTask("Could not load review queue", () -> services.applications.searchApplications(
                ApplicationStatus.UNDER_REVIEW, null, null, ""), summaries -> {
            queue.setSummaries(summaries);
            resultLabel.setText(summaries.isEmpty() ? "No applications under review." : summaries.size() + " application(s) under review.");
        }, error -> resultLabel.setText("Review queue could not be loaded."));
    }

    private ApplicationSummary selected() {
        ApplicationSummary summary = queue.selected();
        if (summary == null) {
            return null;
        }
        if (summary.getStatus() != ApplicationStatus.UNDER_REVIEW) {
            UiDialogs.showInfo(this, "Review", "This application is no longer UNDER_REVIEW. Refresh the list.");
            return null;
        }
        return summary;
    }

    private void approve() {
        ApplicationSummary summary = selected();
        if (summary == null) {
            return;
        }
        String reviewer = UiDialogs.askRequiredText(this, "Approve Application", "Reviewer code (e.g. REV01):");
        if (reviewer == null) {
            return;
        }
        String remarks = UiDialogs.askText(this, "Approve Application", "Remarks (optional):", "");
        if (remarks == null) {
            return;
        }
        if (!UiDialogs.confirm(this, "Confirm Approval",
                "Approve " + summary.getApplicationNumber() + " and move it to CREDIT_APPROVAL?")) {
            return;
        }
        String number = summary.getApplicationNumber();
        runTask("Approval failed", () -> {
            services.reviews.reviewerApprove(number, reviewer, remarks);
            return null;
        }, result -> {
            UiDialogs.showInfo(this, "Approved", number + " moved to CREDIT_APPROVAL.");
            refresh();
        }, error -> { });
    }

    private void reject() {
        ApplicationSummary summary = selected();
        if (summary == null) {
            return;
        }
        String reviewer = UiDialogs.askRequiredText(this, "Reject Application", "Reviewer code (e.g. REV01):");
        if (reviewer == null) {
            return;
        }
        String reason = UiDialogs.askRequiredText(this, "Reject Application", "Rejection reason (required):");
        if (reason == null) {
            return;
        }
        if (!UiDialogs.confirm(this, "Confirm Rejection", "Reject " + summary.getApplicationNumber() + "?")) {
            return;
        }
        String number = summary.getApplicationNumber();
        runTask("Rejection failed", () -> {
            services.reviews.reviewerReject(number, reviewer, reason);
            return null;
        }, result -> {
            UiDialogs.showInfo(this, "Rejected", number + " moved to REJECTED.");
            refresh();
        }, error -> { });
    }
}
