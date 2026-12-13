package com.lending.ui;

import com.lending.model.ApplicationStatus;
import com.lending.model.DashboardSummary;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/** Lightweight donut chart for application status distribution. No chart library needed. */
public class StatusDistributionChart extends JPanel {

    private List<Slice> slices = List.of();
    private int total;

    public StatusDistributionChart() {
        setOpaque(false);
    }

    public void setSummary(DashboardSummary summary) {
        List<Slice> next = new ArrayList<>();
        int sum = 0;
        for (ApplicationStatus status : ApplicationStatus.values()) {
            int count = summary.getApplicationCount(status);
            if (count > 0) {
                next.add(new Slice(status, UiTheme.statusColor(status), count));
                sum += count;
            }
        }
        slices = next;
        total = sum;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int donutSize = Math.min(height - 30, Math.max(120, width / 2 - 24));
        int radius = donutSize / 2;
        int cx = 24 + radius;
        int cy = height / 2;

        if (total <= 0) {
            g.setColor(new Color(226, 232, 240));
            g.setStroke(new BasicStroke(10f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawOval(cx - radius + 5, cy - radius + 5, donutSize - 10, donutSize - 10);
            g.setColor(UiTheme.MUTED);
            g.setFont(UiTheme.titleFont(14));
            String empty = "No applications yet";
            FontMetrics fm = g.getFontMetrics();
            g.drawString(empty, cx - fm.stringWidth(empty) / 2, cy + 5);
            g.dispose();
            return;
        }

        int startAngle = -90;
        for (Slice slice : slices) {
            int angle = (int) Math.round(slice.count * 360.0 / total);
            if (angle <= 0) {
                continue;
            }
            g.setColor(slice.color);
            g.fillArc(cx - radius, cy - radius, donutSize, donutSize, startAngle, angle);
            startAngle += angle;
        }

        int inner = (int) (radius * 1.16);
        g.setColor(Color.WHITE);
        g.fillOval(cx - inner, cy - inner, inner * 2, inner * 2);
        g.setColor(UiTheme.TEXT);
        g.setFont(UiTheme.titleFont(22));
        String totalText = String.valueOf(total);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(totalText, cx - fm.stringWidth(totalText) / 2, cy + 7);
        g.setFont(UiTheme.FONT);
        String totalLabel = "applications";
        fm = g.getFontMetrics();
        g.setColor(UiTheme.MUTED);
        g.drawString(totalLabel, cx - fm.stringWidth(totalLabel) / 2, cy + 24);

        int legendX = cx + radius + 30;
        int legendY = cy - (slices.size() * 22) / 2 + 4;
        for (Slice slice : slices) {
            g.setColor(slice.color);
            g.fillRect(legendX, legendY - 9, 12, 12);
            g.setColor(UiTheme.TEXT);
            g.setFont(UiTheme.FONT);
            int percent = (int) Math.round(slice.count * 100.0 / total);
            String text = slice.status.name().replace('_', ' ') + "  " + slice.count + " (" + percent + "%)";
            g.drawString(text, legendX + 18, legendY);
            legendY += 22;
        }
        g.dispose();
    }

    private record Slice(ApplicationStatus status, Color color, int count) {
    }
}
