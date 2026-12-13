package com.lending.ui;

import com.lending.model.ApplicationStatus;
import com.lending.model.ApplicationSummary;
import com.lending.model.Customer;
import com.lending.model.Disbursement;
import com.lending.model.EligibilityResult;
import com.lending.model.LoanApplication;
import com.lending.model.LoanProduct;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Application register/search, draft editing, submission, details and history. */
public class ApplicationPanel extends UiPanel {

    private final JComboBox<String> statusFilter = new JComboBox<>();
    private final JComboBox<String> productFilter = new JComboBox<>(new String[]{"ALL", "PERSONAL", "EDUCATION"});
    private final JTextField customerIdFilter = new JTextField(8);
    private final JTextField searchField = new JTextField(18);
    private final ObjectTableModel tableModel = new ObjectTableModel(List.of("Application No", "Customer",
            "Product", "Branch", "Amount", "EMI", "FOIR", "Status", "Submitted"));
    private final JTable table = UiTheme.table(tableModel);
    private final JLabel resultLabel = UiTheme.muted("Loading applications...");

    public ApplicationPanel(UiServices services) {
        super(services);
        statusFilter.addItem("ALL");
        for (ApplicationStatus status : ApplicationStatus.values()) {
            statusFilter.addItem(status.name());
        }

        JPanel north = new JPanel(new BorderLayout(10, 8));
        north.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiTheme.title("Loan Applications"), BorderLayout.WEST);
        header.add(UiTheme.muted("Search, edit DRAFT applications and submit them"), BorderLayout.EAST);
        north.add(header, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controls.setOpaque(false);
        controls.add(UiTheme.muted("Status"));
        controls.add(statusFilter);
        controls.add(UiTheme.muted("Product"));
        controls.add(productFilter);
        controls.add(UiTheme.muted("Customer ID"));
        controls.add(customerIdFilter);
        controls.add(UiTheme.muted("Search"));
        controls.add(searchField);
        JButton refresh = UiTheme.button("Refresh");
        refresh.addActionListener(e -> refresh());
        controls.add(refresh);
        north.add(controls, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        center.add(UiTheme.scroll(table), BorderLayout.CENTER);
        center.add(resultLabel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        actions.setOpaque(false);
        addButton(actions, "New Application", this::newApplication);
        addButton(actions, "Edit Draft", this::editSelected);
        addButton(actions, "Submit", this::submitSelected);
        addButton(actions, "View Details", this::viewDetails);
        addButton(actions, "History", this::viewHistory);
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
        ApplicationStatus status = "ALL".equals(statusFilter.getSelectedItem()) ? null
                : ApplicationStatus.valueOf((String) statusFilter.getSelectedItem());
        LoanProduct product = "ALL".equals(productFilter.getSelectedItem()) ? null
                : LoanProduct.valueOf((String) productFilter.getSelectedItem());
        Long customerId = parseCustomerId();
        if (customerId == Long.MIN_VALUE) {
            resultLabel.setText("Customer ID filter must be a whole number.");
            return;
        }
        runTask("Could not load applications", () -> services.applications.searchApplications(
                status, product, customerId, searchField.getText()), summaries -> {
            cacheAndRender(summaries);
            resultLabel.setText(summaries.isEmpty() ? "No applications found." : summaries.size() + " application(s) found.");
        }, error -> resultLabel.setText("Applications could not be loaded."));
    }

    private Long parseCustomerId() {
        String text = customerIdFilter.getText().trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            return Long.MIN_VALUE;
        }
    }

    private List<List<String>> toRows(List<ApplicationSummary> summaries) {
        List<List<String>> rows = new ArrayList<>();
        for (ApplicationSummary summary : summaries) {
            LoanApplication app = summary.getApplication();
            rows.add(List.of(app.getApplicationNumber(), summary.getCustomerName(), app.getProduct().name(),
                    app.getBranchCode(), UiTheme.money(app.getRequestedAmount()),
                    UiTheme.money(app.getProposedEmi()), UiTheme.percent(app.getFoirPercentage()),
                    app.getStatus().name(), UiTheme.dateTime(app.getSubmittedAt())));
        }
        return rows;
    }

    private ApplicationSummary selectedSummary() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiDialogs.showInfo(this, "Select Application", "Select an application in the table first.");
            return null;
        }
        // Rebuild a lightweight lookup from the last loaded rows is awkward; use the visible row's number.
        Object number = tableModel.getValueAt(row, 0);
        return selectedCache == null ? null : selectedCache.stream()
                .filter(summary -> summary.getApplicationNumber().equals(number))
                .findFirst().orElse(null);
    }

    private List<ApplicationSummary> selectedCache = List.of();

    private void cacheAndRender(List<ApplicationSummary> summaries) {
        selectedCache = summaries;
        tableModel.setRows(toRows(summaries));
    }

    private void newApplication() {
        new LoanApplicationDialog(this, services, null, this::refresh).setVisible(true);
    }

    private void editSelected() {
        ApplicationSummary summary = selectedSummary();
        if (summary == null) {
            return;
        }
        if (summary.getStatus() != ApplicationStatus.DRAFT) {
            UiDialogs.showInfo(this, "Edit Draft", "Only DRAFT applications can be edited.");
            return;
        }
        runTask("Could not load application", () -> services.applications.getByNumber(summary.getApplicationNumber()),
                application -> new LoanApplicationDialog(this, services, application, this::refresh).setVisible(true),
                error -> { });
    }

    private void submitSelected() {
        ApplicationSummary summary = selectedSummary();
        if (summary == null) {
            return;
        }
        String userCode = UiDialogs.askRequiredText(this, "Submit Application", "Your user code (e.g. USR01):");
        if (userCode == null) {
            return;
        }
        String number = summary.getApplicationNumber();
        runTask("Submission failed", () -> services.applications.submit(number, userCode), result -> {
            EligibilityResult eligibility = (EligibilityResult) result;
            new EligibilityResultDialog(this, number, eligibility).setVisible(true);
            refresh();
        }, error -> { });
    }

    private void viewDetails() {
        ApplicationSummary summary = selectedSummary();
        if (summary == null) {
            return;
        }
        String number = summary.getApplicationNumber();
        runTask("Could not load details", () -> {
            LoanApplication application = services.applications.getByNumber(number);
            Customer customer = services.customers.findById(application.getCustomerId());
            Disbursement disbursement = services.disbursements.findByApplicationId(application.getApplicationId());
            return new DetailBundle(application, customer, disbursement);
        }, bundle -> new ApplicationDetailsDialog(this, bundle.customer(), bundle.application(),
                bundle.disbursement()).setVisible(true), error -> { });
    }

    private void viewHistory() {
        ApplicationSummary summary = selectedSummary();
        if (summary == null) {
            return;
        }
        String number = summary.getApplicationNumber();
        runTask("Could not load history", () -> services.applications.getHistory(number),
                history -> new ApplicationHistoryDialog(this, number, history).setVisible(true),
                error -> { });
    }

    private record DetailBundle(LoanApplication application, Customer customer, Disbursement disbursement) {
    }
}
