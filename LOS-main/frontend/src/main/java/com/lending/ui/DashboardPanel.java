package com.lending.ui;

import com.lending.model.ApplicationSummary;
import com.lending.model.DashboardSummary;
import com.lending.model.LoanApplication;
import com.lending.util.BusinessDateUtil;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/** Fintech dashboard: KPI strip, status distribution chart and recent applications. */
public class DashboardPanel extends UiPanel {

    private static final int RECENT_LIMIT = 8;

    private final JPanel kpiPanel = new JPanel(new GridLayout(1, 6, 10, 10));
    private final StatusDistributionChart statusChart = new StatusDistributionChart();
    private final ObjectTableModel recentModel = new ObjectTableModel(List.of("Application", "Customer",
            "Product", "Amount", "EMI", "Status", "Submitted"));
    private final JTable recentTable = UiTheme.table(recentModel);
    private final JLabel updatedLabel = UiTheme.muted("Loading dashboard...");

    public DashboardPanel(UiServices services) {
        super(services);
        kpiPanel.setOpaque(false);

        JPanel content = new JPanel(new BorderLayout(10, 12));
        content.setOpaque(false);
        content.add(UiTheme.pageHeader("Dashboard", "Portfolio overview and recent activity"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 12));
        center.setOpaque(false);
        center.add(kpiPanel, BorderLayout.NORTH);

        JPanel lower = new JPanel(new GridLayout(1, 2, 12, 0));
        lower.setOpaque(false);

        JPanel chartCard = UiTheme.card(12);
        chartCard.setLayout(new BorderLayout(8, 8));
        chartCard.add(UiTheme.heading("Application Status Distribution"), BorderLayout.NORTH);
        chartCard.add(statusChart, BorderLayout.CENTER);

        JPanel recentCard = UiTheme.card(12);
        recentCard.setLayout(new BorderLayout(8, 8));
        recentCard.add(UiTheme.heading("Recent Applications"), BorderLayout.NORTH);
        recentCard.add(UiTheme.scroll(recentTable), BorderLayout.CENTER);

        lower.add(chartCard);
        lower.add(recentCard);
        center.add(lower, BorderLayout.CENTER);
        content.add(center, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(updatedLabel, BorderLayout.WEST);
        content.add(footer, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        runTask("Could not load dashboard", services.dashboard::getSummary, this::renderSummary,
                error -> updatedLabel.setText("Dashboard could not be loaded."));
        runTask("Could not load recent applications", () -> services.applications.searchApplications(
                null, null, null, null), this::renderRecent, error -> recentModel.setRows(List.of()));
    }

    private void renderSummary(DashboardSummary summary) {
        kpiPanel.removeAll();
        List<Metric> metrics = List.of(
                new Metric("●", "Total Customers", summary.getTotalCustomers(), UiTheme.PRIMARY),
                new Metric("◆", "Total Applications", summary.getTotalApplications(), UiTheme.PRIMARY_LIGHT),
                new Metric("▲", "Pending", summary.getPendingApplications(), UiTheme.WARNING),
                new Metric("■", "Approved", summary.getApprovedApplications(), UiTheme.SUCCESS),
                new Metric("✚", "Rejected", summary.getRejectedApplications(), UiTheme.DANGER),
                new Metric("➜", "Disbursed / Exit", summary.getDisbursedApplications(), new Color(37, 99, 235)));
        for (Metric metric : metrics) {
            kpiPanel.add(metricCard(metric));
        }
        statusChart.setSummary(summary);
        kpiPanel.revalidate();
        kpiPanel.repaint();
        updatedLabel.setText("Updated " + UiTheme.dateTime(BusinessDateUtil.now())
                + "  •  Business date " + BusinessDateUtil.today());
    }

    private void renderRecent(List<ApplicationSummary> summaries) {
        List<List<String>> rows = new ArrayList<>();
        int count = 0;
        for (ApplicationSummary summary : summaries) {
            if (count++ >= RECENT_LIMIT) {
                break;
            }
            LoanApplication app = summary.getApplication();
            rows.add(List.of(app.getApplicationNumber(), summary.getCustomerName(), app.getProduct().name(),
                    UiTheme.money(app.getRequestedAmount()), UiTheme.money(app.getProposedEmi()),
                    app.getStatus().name(), UiTheme.dateTime(app.getSubmittedAt())));
        }
        recentModel.setRows(rows);
    }

    private JPanel metricCard(Metric metric) {
        JPanel card = UiTheme.card(10);
        card.setLayout(new BorderLayout(6, 4));
        card.setPreferredSize(new Dimension(0, 92));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        top.setOpaque(false);
        JLabel icon = new JLabel(metric.icon);
        icon.setForeground(metric.color);
        icon.setFont(UiTheme.titleFont(16));
        top.add(icon);
        top.add(UiTheme.muted(metric.label));
        card.add(top, BorderLayout.NORTH);

        JLabel value = new JLabel(String.valueOf(metric.value));
        value.setFont(UiTheme.titleFont(26));
        value.setForeground(UiTheme.TEXT);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private record Metric(String icon, String label, int value, Color color) {
    }
}
