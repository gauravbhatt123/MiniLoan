package com.lending.ui;

import com.lending.model.CoreBankingEntry;
import com.lending.model.PendingReview;
import com.lending.model.SystemAlert;
import com.lending.model.UtilityRun;
import com.lending.service.OverdueReviewUtility;
import com.lending.util.AppConfig;
import com.lending.util.BusinessDateUtil;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Utilities screen: manual runs, pending reviews, alerts and utility_runs history. */
public class UtilitiesPanel extends UiPanel {

    private final ObjectTableModel pendingModel = new ObjectTableModel(List.of("Application No", "Customer",
            "Product", "Branch", "Amount", "Submitted", "Days Waiting", "Overdue"));
    private final ObjectTableModel alertModel = new ObjectTableModel(List.of("Alert ID", "Application No",
            "Customer", "Type", "Created At"));
    private final ObjectTableModel runModel = new ObjectTableModel(List.of("Run ID", "Utility", "Trigger",
            "Business Date", "Started", "Completed", "Result", "Processed", "Alerts", "Output", "Error"));
    private final ObjectTableModel coreModel = new ObjectTableModel(List.of("Core ID", "Application No",
            "Customer", "Approved", "Disbursed", "Disbursed Date", "Pushed At"));
    private final JLabel resultLabel = UiTheme.muted("Utilities are scheduled in the background; use these buttons for manual runs.");

    public UtilitiesPanel(UiServices services) {
        super(services);

        JPanel north = new JPanel(new BorderLayout(10, 8));
        north.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiTheme.title("Utilities"), BorderLayout.WEST);
        header.add(UiTheme.muted("Overdue review, CoreDataPush and execution log"), BorderLayout.EAST);
        north.add(header, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controls.setOpaque(false);
        JButton refresh = UiTheme.button("Refresh");
        refresh.addActionListener(e -> refresh());
        controls.add(refresh);
        JButton overdue = UiTheme.primaryButton("Run Overdue Utility Now");
        overdue.addActionListener(e -> runOverdue());
        controls.add(overdue);
        JButton push = UiTheme.button("Run CoreDataPush Now");
        push.addActionListener(e -> runCorePush());
        controls.add(push);
        JButton export = UiTheme.button("Export Pending Reviews CSV");
        export.addActionListener(e -> exportPendingCsv());
        controls.add(export);
        controls.add(resultLabel);
        north.add(controls, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setOpaque(false);
        tabs.addTab("Pending Reviews", UiTheme.scroll(UiTheme.table(pendingModel)));
        tabs.addTab("Alerts", UiTheme.scroll(UiTheme.table(alertModel)));
        tabs.addTab("Utility Runs", UiTheme.scroll(UiTheme.table(runModel)));
        tabs.addTab("Core Banking", UiTheme.scroll(UiTheme.table(coreModel)));
        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        center.add(tabs, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        refresh();
    }

    @Override
    public void refresh() {
        LocalDate businessDate = BusinessDateUtil.today();
        int overdueDays = AppConfig.getInt("utility.review.overdue.days");
        runTask("Could not load pending reviews", services.overdueReviews::findPendingReviews, reviews -> {
            pendingModel.setRows(toPendingRows(reviews, businessDate, overdueDays));
        }, error -> resultLabel.setText("Pending reviews could not be loaded."));
        runTask("Could not load alerts", services.alerts::findAll, alerts -> {
            alertModel.setRows(toAlertRows(alerts));
        }, error -> resultLabel.setText("Alerts could not be loaded."));
        runTask("Could not load utility runs", () -> services.utilityRuns.findRecentRuns(30), runs -> {
            runModel.setRows(toRunRows(runs));
        }, error -> resultLabel.setText("Utility runs could not be loaded."));
        runTask("Could not load core banking entries", () -> services.coreBanking.findRecentEntries(50), entries -> {
            coreModel.setRows(toCoreRows(entries));
        }, error -> resultLabel.setText("Core banking entries could not be loaded."));
    }

    private List<List<String>> toPendingRows(List<PendingReview> reviews, LocalDate businessDate, int overdueDays) {
        List<List<String>> rows = new ArrayList<>();
        for (PendingReview review : reviews) {
            long days = BusinessDateUtil.calendarDaysBetween(review.getSubmittedDate(), businessDate);
            boolean overdue = OverdueReviewUtility.isOverdue(review.getSubmittedDate(), businessDate, overdueDays);
            rows.add(List.of(review.getApplicationNumber(), review.getCustomerName(), review.getProduct().name(),
                    review.getBranchCode(), UiTheme.money(review.getRequestedAmount()),
                    UiTheme.date(review.getSubmittedDate()), String.valueOf(days), overdue ? "Yes" : "No"));
        }
        return rows;
    }

    private List<List<String>> toAlertRows(List<SystemAlert> alerts) {
        List<List<String>> rows = new ArrayList<>();
        for (SystemAlert alert : alerts) {
            rows.add(List.of(String.valueOf(alert.getAlertId()), alert.getApplicationNumber(),
                    alert.getCustomerName(), alert.getAlertType(), UiTheme.dateTime(alert.getCreatedAt())));
        }
        return rows;
    }

    private List<List<String>> toRunRows(List<UtilityRun> runs) {
        List<List<String>> rows = new ArrayList<>();
        for (UtilityRun run : runs) {
            rows.add(List.of(String.valueOf(run.getRunId()), run.getUtilityName(), run.getTriggeredBy(),
                    String.valueOf(run.getBusinessDate()), UiTheme.dateTime(run.getStartedAt()),
                    UiTheme.dateTime(run.getCompletedAt()), run.getResult(),
                    String.valueOf(run.getApplicationsProcessed()), String.valueOf(run.getAlertsCreated()),
                    run.getOutputFile() == null ? "" : run.getOutputFile(),
                    run.getErrorMessage() == null ? "" : run.getErrorMessage()));
        }
        return rows;
    }

    private List<List<String>> toCoreRows(List<CoreBankingEntry> entries) {
        List<List<String>> rows = new ArrayList<>();
        for (CoreBankingEntry entry : entries) {
            rows.add(List.of(String.valueOf(entry.getCoreBankingId()), entry.getApplicationNumber(),
                    entry.getCustomerName(), UiTheme.money(entry.getApprovedAmount()),
                    UiTheme.money(entry.getDisbursedAmount()), UiTheme.date(entry.getDisbursedDate()),
                    UiTheme.dateTime(entry.getPushedAt())));
        }
        return rows;
    }

    private void runOverdue() {
        runTask("Overdue utility failed", () -> services.overdueReviews.run(UtilityRun.TRIGGER_MANUAL), run -> {
            resultLabel.setText("Overdue utility " + run.getResult() + ": processed "
                    + run.getApplicationsProcessed() + ", alerts " + run.getAlertsCreated()
                    + (run.getOutputFile() == null ? "" : ", CSV " + run.getOutputFile()));
            refresh();
        }, error -> resultLabel.setText("Overdue utility could not be run."));
    }

    private void runCorePush() {
        runTask("CoreDataPush failed", () -> services.corePush.run(UtilityRun.TRIGGER_MANUAL), run -> {
            resultLabel.setText(run == null ? "CoreDataPush had nothing to do."
                    : "CoreDataPush " + run.getResult() + ": pushed " + run.getApplicationsProcessed()
                            + (run.getErrorMessage() == null ? "" : ", error " + run.getErrorMessage()));
            refresh();
        }, error -> resultLabel.setText("CoreDataPush could not be run."));
    }

    private void exportPendingCsv() {
        runTask("CSV export failed", services.overdueReviews::exportPendingReviewsCsv, path -> {
            resultLabel.setText("Pending reviews exported to " + path);
            UiDialogs.showInfo(this, "Exported", "Pending reviews written to " + path);
        }, error -> resultLabel.setText("CSV export failed."));
    }
}
