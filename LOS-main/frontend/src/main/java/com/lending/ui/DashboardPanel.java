package com.lending.ui;

import com.lending.model.DashboardSummary;
import com.lending.util.BusinessDateUtil;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/** Dashboard with summary cards for the main lending metrics. */
public class DashboardPanel extends UiPanel {

    private final JPanel cardsPanel = new JPanel(new GridLayout(2, 3, 14, 14));
    private final JLabel updatedLabel = UiTheme.muted("Loading summary...");

    public DashboardPanel(UiServices services) {
        super(services);
        JPanel content = new JPanel(new BorderLayout(10, 14));
        content.setOpaque(false);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(UiTheme.title("Dashboard"), BorderLayout.WEST);
        heading.add(UiTheme.muted("Business date: " + BusinessDateUtil.today()), BorderLayout.EAST);
        content.add(heading, BorderLayout.NORTH);

        cardsPanel.setOpaque(false);
        content.add(cardsPanel, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(updatedLabel, BorderLayout.WEST);
        content.add(footer, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        runTask("Could not load dashboard", services.dashboard::getSummary, summary -> {
            render(summary);
            updatedLabel.setText("Summary loaded for business date " + BusinessDateUtil.today());
        }, error -> updatedLabel.setText("Dashboard could not be loaded."));
    }

    private void render(DashboardSummary summary) {
        cardsPanel.removeAll();
        List<Metric> metrics = new ArrayList<>();
        metrics.add(new Metric("Total Customers", summary.getTotalCustomers(), UiTheme.PRIMARY));
        metrics.add(new Metric("Total Applications", summary.getTotalApplications(), UiTheme.PRIMARY_LIGHT));
        metrics.add(new Metric("Pending", summary.getPendingApplications(), UiTheme.WARNING));
        metrics.add(new Metric("Approved", summary.getApprovedApplications(), UiTheme.SUCCESS));
        metrics.add(new Metric("Rejected", summary.getRejectedApplications(), UiTheme.DANGER));
        metrics.add(new Metric("Disbursed / Exit", summary.getDisbursedApplications(), new Color(37, 99, 235)));
        for (Metric metric : metrics) {
            cardsPanel.add(metricCard(metric));
        }
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel metricCard(Metric metric) {
        JPanel card = UiTheme.card();
        card.setLayout(new BorderLayout());
        JLabel value = new JLabel(String.valueOf(metric.value));
        value.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 30));
        value.setForeground(metric.color);
        JLabel label = UiTheme.muted(metric.label);
        card.add(value, BorderLayout.CENTER);
        card.add(label, BorderLayout.SOUTH);
        card.setPreferredSize(new Dimension(180, 110));
        return card;
    }

    private record Metric(String label, int value, Color color) {
    }
}
