package com.lending.ui;

import com.lending.model.ApplicationStatus;
import com.lending.util.CurrencyFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Shared Swing styling so every screen looks like one application. */
public final class UiTheme {

    public static final Color PRIMARY = new Color(15, 43, 70);
    public static final Color PRIMARY_LIGHT = new Color(31, 78, 121);
    public static final Color ACCENT = new Color(31, 111, 235);
    public static final Color BACKGROUND = new Color(244, 247, 251);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(31, 41, 55);
    public static final Color MUTED = new Color(107, 114, 128);
    public static final Color SUCCESS = new Color(22, 128, 72);
    public static final Color WARNING = new Color(180, 83, 9);
    public static final Color DANGER = new Color(185, 28, 28);
    public static final Color NAV_BACKGROUND = new Color(15, 43, 70);
    public static final Color NAV_ACTIVE = new Color(31, 78, 121);
    public static final Color NAV_TEXT_MUTED = new Color(191, 205, 222);
    public static final Color CARD_BACKGROUND = Color.WHITE;
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color NAV_ACCENT = new Color(96, 165, 250);

    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font MONO_FONT = new Font("Consolas", Font.PLAIN, 12);

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private UiTheme() {
    }

    public static JPanel card() {
        return card(14);
    }

    public static JPanel card(int padding) {
        JPanel panel = new JPanel(new java.awt.BorderLayout());
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding)));
        return panel;
    }

    public static JPanel pageHeader(String titleText, String subtitleText) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title(titleText), BorderLayout.WEST);
        if (subtitleText != null && !subtitleText.isBlank()) {
            header.add(muted(subtitleText), BorderLayout.EAST);
        }
        return header;
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(PRIMARY);
        return label;
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(HEADING_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT);
        label.setForeground(MUTED);
        return label;
    }

    public static JLabel mutedOnDark(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT);
        label.setForeground(NAV_TEXT_MUTED);
        return label;
    }

    public static Font titleFont(int size) {
        return new Font("Segoe UI", Font.BOLD, size);
    }

    public static JButton button(String text) {
        JButton button = new JButton(text);
        button.setFont(FONT);
        button.setForeground(TEXT);
        button.setBackground(CARD);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        button.setMargin(new java.awt.Insets(0, 0, 0, 0));
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return button;
    }

    public static JButton primaryButton(String text) {
        JButton button = button(text);
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        return button;
    }

    public static JButton dangerButton(String text) {
        JButton button = button(text);
        button.setForeground(DANGER);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(254, 202, 202)),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        return button;
    }

    public static Color statusColor(ApplicationStatus status) {
        return switch (status) {
            case DRAFT -> new Color(107, 114, 128);
            case UNDER_REVIEW -> WARNING;
            case CREDIT_APPROVAL -> new Color(37, 99, 235);
            case APPROVED -> SUCCESS;
            case REJECTED -> DANGER;
            case DISBURSED -> new Color(8, 145, 178);
            case CORE_BANKING_PUSH -> new Color(124, 58, 237);
            case EXIT -> new Color(22, 101, 52);
        };
    }

    public static JTable table(ObjectTableModel model) {
        JTable table = new JTable(model);
        table.setFont(FONT);
        table.setRowHeight(26);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setBackground(Color.WHITE);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setForeground(TEXT);
        table.setDefaultRenderer(Object.class, new StatusAwareRenderer());
        return table;
    }

    public static JScrollPane scroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        return scroll;
    }

    public static String money(BigDecimal amount) {
        return amount == null ? "-" : CurrencyFormatter.formatIndian(amount);
    }

    public static String percent(BigDecimal amount) {
        return amount == null ? "-" : CurrencyFormatter.formatPercent(amount);
    }

    public static String date(LocalDate date) {
        return date == null ? "-" : date.toString();
    }

    public static String dateTime(LocalDateTime dateTime) {
        return dateTime == null ? "-" : dateTime.format(DATE_TIME);
    }

    private static class StatusAwareRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                String text = value == null ? "" : value.toString();
                if (text.contains("REJECTED") || text.contains("FAILED")) {
                    component.setForeground(DANGER);
                } else if (text.contains("APPROVED") || text.contains("EXIT") || text.contains("SUCCESS")) {
                    component.setForeground(SUCCESS);
                } else if (text.contains("REVIEW") || text.contains("DISBURS") || text.contains("PARTIAL")) {
                    component.setForeground(WARNING);
                } else {
                    component.setForeground(TEXT);
                }
            }
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return component;
        }
    }
}
