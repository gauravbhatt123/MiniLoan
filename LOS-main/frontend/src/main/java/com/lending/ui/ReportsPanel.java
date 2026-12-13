package com.lending.ui;

import com.lending.model.ApplicationStatus;
import com.lending.model.LoanProduct;
import com.lending.model.ReportTable;
import com.lending.service.ReportService.DisbursementGrouping;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Runs the six SQL reports through ReportService and displays the result grid. */
public class ReportsPanel extends UiPanel {

    private enum ReportChoice {
        APPLICATION_REGISTER("1. Application Register"),
        PIPELINE_PRODUCT_STATUS("2a. Pipeline by Product & Status"),
        PIPELINE_BRANCH_PRODUCT("2b. Pipeline by Branch & Product"),
        DISBURSEMENT("3. Disbursements"),
        OVERDUE_REVIEWS("4. Overdue Reviews"),
        CUSTOMERS_WITHOUT_DISBURSEMENT("5. Customers Without Disbursement"),
        REPEAT_APPLICANTS("6. Repeat Applicants");

        private final String label;

        ReportChoice(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final JComboBox<ReportChoice> reportChoice = new JComboBox<>(ReportChoice.values());
    private final JComboBox<DisbursementGrouping> grouping = new JComboBox<>(DisbursementGrouping.values());
    private final JComboBox<Object> product = new JComboBox<>(new Object[]{"ALL", LoanProduct.PERSONAL, LoanProduct.EDUCATION});
    private final JComboBox<Object> status = new JComboBox<>(new Object[]{"ALL", ApplicationStatus.DRAFT,
            ApplicationStatus.UNDER_REVIEW, ApplicationStatus.CREDIT_APPROVAL, ApplicationStatus.APPROVED,
            ApplicationStatus.DISBURSED, ApplicationStatus.CORE_BANKING_PUSH, ApplicationStatus.EXIT,
            ApplicationStatus.REJECTED});
    private final JTextField fromDate = dateField(LocalDate.now().withDayOfMonth(1));
    private final JTextField toDate = dateField(LocalDate.now());
    private final ObjectTableModel resultModel = new ObjectTableModel(List.of("Result"));
    private final JLabel resultLabel = UiTheme.muted("Choose a report and press Run.");
    private ReportTable lastReport;

    public ReportsPanel(UiServices services) {
        super(services);

        JPanel north = new JPanel(new BorderLayout(10, 8));
        north.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiTheme.title("Reports"), BorderLayout.WEST);
        header.add(UiTheme.muted("Parameterized SQL reports from reports.sql"), BorderLayout.EAST);
        north.add(header, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controls.setOpaque(false);
        controls.add(new JLabel("Report:"));
        controls.add(reportChoice);
        controls.add(new JLabel("Product:"));
        controls.add(product);
        controls.add(new JLabel("Status:"));
        controls.add(status);
        controls.add(new JLabel("Grouping:"));
        controls.add(grouping);
        controls.add(new JLabel("From:"));
        controls.add(fromDate);
        controls.add(new JLabel("To:"));
        controls.add(toDate);
        JButton run = UiTheme.primaryButton("Run Report");
        run.addActionListener(e -> runReport());
        controls.add(run);
        JButton export = UiTheme.button("Export CSV");
        export.addActionListener(e -> exportCsv());
        controls.add(export);
        controls.add(resultLabel);
        north.add(controls, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        center.add(UiTheme.scroll(UiTheme.table(resultModel)), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        updateFilterState();
        reportChoice.addActionListener(e -> updateFilterState());
    }

    private void updateFilterState() {
        ReportChoice choice = (ReportChoice) reportChoice.getSelectedItem();
        boolean register = choice == ReportChoice.APPLICATION_REGISTER;
        boolean disbursement = choice == ReportChoice.DISBURSEMENT;
        product.setEnabled(register);
        status.setEnabled(register);
        grouping.setEnabled(disbursement);
        fromDate.setEnabled(disbursement);
        toDate.setEnabled(disbursement);
    }

    @Override
    public void refresh() {
        runReport();
    }

    private void runReport() {
        ReportChoice choice = (ReportChoice) reportChoice.getSelectedItem();
        UiWorker.ThrowingSupplier<ReportTable> supplier = switch (choice) {
            case APPLICATION_REGISTER -> () -> services.reports.applicationRegister(
                    product.getSelectedItem() instanceof LoanProduct p ? p : null,
                    status.getSelectedItem() instanceof ApplicationStatus s ? s : null);
            case PIPELINE_PRODUCT_STATUS -> services.reports::pipelineByProductAndStatus;
            case PIPELINE_BRANCH_PRODUCT -> services.reports::pipelineByBranchAndProduct;
            case DISBURSEMENT -> () -> services.reports.disbursements(parseDate(fromDate), parseDate(toDate),
                    (DisbursementGrouping) grouping.getSelectedItem());
            case OVERDUE_REVIEWS -> services.reports::overdueReviews;
            case CUSTOMERS_WITHOUT_DISBURSEMENT -> services.reports::customersWithoutDisbursement;
            case REPEAT_APPLICANTS -> services.reports::repeatApplicants;
        };
        runTask("Report failed", supplier, table -> {
            lastReport = table;
            resultModel.setColumns(table.getColumns());
            resultModel.setRows(toStringRows(table));
            resultLabel.setText(table.getRows().size() + " row(s)");
        }, error -> resultLabel.setText("Report could not be generated."));
    }

    private List<List<String>> toStringRows(ReportTable table) {
        List<List<String>> rows = new ArrayList<>();
        for (List<Object> row : table.getRows()) {
            List<String> strings = new ArrayList<>();
            for (Object value : row) {
                strings.add(value == null ? "" : value.toString());
            }
            rows.add(strings);
        }
        return rows;
    }

    private LocalDate parseDate(JTextField field) {
        String text = field.getText();
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Date is required.");
        }
        return LocalDate.parse(text.trim());
    }

    private static JTextField dateField(LocalDate date) {
        JTextField field = new JTextField(date.toString(), 10);
        return field;
    }

    private void exportCsv() {
        if (lastReport == null || lastReport.isEmpty()) {
            UiDialogs.showInfo(this, "Export", "Run a report first.");
            return;
        }
        Path file = Path.of("reports", lastReport.getTitle().replaceAll("[^A-Za-z0-9]+", "_") + ".csv");
        runTask("CSV export failed", () -> {
            Files.createDirectories(file.toAbsolutePath().getParent());
            List<String> lines = new ArrayList<>();
            lines.add(String.join(",", quoteAll(lastReport.getColumns())));
            for (List<Object> row : lastReport.getRows()) {
                List<String> values = new ArrayList<>();
                for (Object value : row) {
                    values.add(value == null ? "" : value.toString());
                }
                lines.add(String.join(",", quoteAll(values)));
            }
            Files.write(file, lines, StandardCharsets.UTF_8);
            return file.toAbsolutePath();
        }, path -> UiDialogs.showInfo(this, "Exported", "CSV written to " + path), error -> { });
    }

    private List<String> quoteAll(List<String> values) {
        List<String> quoted = new ArrayList<>();
        for (String value : values) {
            String safe = value == null ? "" : value;
            quoted.add('"' + safe.replace("\"", "\"\"") + '"');
        }
        return quoted;
    }
}
