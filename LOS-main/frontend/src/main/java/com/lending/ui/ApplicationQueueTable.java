package com.lending.ui;

import com.lending.model.ApplicationSummary;
import com.lending.model.LoanApplication;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.util.ArrayList;
import java.util.List;

/** JTable plus the underlying ApplicationSummary rows for queue screens. */
public class ApplicationQueueTable {

    private final ObjectTableModel model = new ObjectTableModel(List.of("Application No", "Customer",
            "Product", "Branch", "Amount", "EMI", "FOIR", "Status", "Submitted"));
    private final JTable table = UiTheme.table(model);
    private List<ApplicationSummary> rows = List.of();

    public JTable getTable() {
        return table;
    }

    public JScrollPane getScrollPane() {
        return UiTheme.scroll(table);
    }

    public void setSummaries(List<ApplicationSummary> summaries) {
        rows = List.copyOf(summaries);
        model.setRows(toRows(summaries));
    }

    public ApplicationSummary selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= rows.size()) {
            UiDialogs.showInfo(table, "Select Application", "Select an application in the table first.");
            return null;
        }
        return rows.get(row);
    }

    private List<List<String>> toRows(List<ApplicationSummary> summaries) {
        List<List<String>> tableRows = new ArrayList<>();
        for (ApplicationSummary summary : summaries) {
            LoanApplication app = summary.getApplication();
            tableRows.add(List.of(app.getApplicationNumber(), summary.getCustomerName(), app.getProduct().name(),
                    app.getBranchCode(), UiTheme.money(app.getRequestedAmount()),
                    UiTheme.money(app.getProposedEmi()), UiTheme.percent(app.getFoirPercentage()),
                    app.getStatus().name(), UiTheme.dateTime(app.getSubmittedAt())));
        }
        return tableRows;
    }
}
