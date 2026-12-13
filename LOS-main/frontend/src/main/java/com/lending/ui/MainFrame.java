package com.lending.ui;

import com.lending.util.BusinessDateUtil;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

/** Main desktop window: left navigation, card content area and status bar. */
public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, Refreshable> panels = new LinkedHashMap<>();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String currentKey;

    public MainFrame(UiServices services) {
        super("Mini Loan Origination System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1240, 760));
        setSize(1440, 860);
        setLocationRelativeTo(null);
        content.setBackground(UiTheme.BACKGROUND);

        add(buildNavigation(services), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        addPanel("dashboard", "Dashboard", new DashboardPanel(services));
        addPanel("customers", "Customers", new CustomerPanel(services));
        addPanel("applications", "Applications", new ApplicationPanel(services));
        addPanel("review", "Credit Review", new ReviewPanel(services));
        addPanel("credit", "Credit Approval", new CreditApprovalPanel(services));
        addPanel("disbursement", "Disbursement", new DisbursementPanel(services));
        addPanel("reports", "Reports", new ReportsPanel(services));
        addPanel("utilities", "Utilities", new UtilitiesPanel(services));

        showPanel("dashboard");
    }

    private JPanel buildNavigation(UiServices services) {
        JPanel nav = new JPanel(new BorderLayout());
        nav.setBackground(UiTheme.NAV_BACKGROUND);
        nav.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 14, 18, 14));
        nav.setPreferredSize(new Dimension(210, 0));

        JPanel header = new JPanel();
        header.setLayout(new javax.swing.BoxLayout(header, javax.swing.BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 16, 0));
        JLabel brand = new JLabel("LOAN ORIGINATION");
        brand.setForeground(Color.WHITE);
        brand.setFont(UiTheme.titleFont(16));
        brand.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        header.add(brand);
        JLabel subtitle = UiTheme.mutedOnDark("Internal credit desk");
        subtitle.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        header.add(subtitle);
        nav.add(header, BorderLayout.NORTH);

        JPanel buttons = new JPanel();
        buttons.setLayout(new javax.swing.BoxLayout(buttons, javax.swing.BoxLayout.Y_AXIS));
        buttons.setOpaque(false);
        addNavButton(buttons, "dashboard", "Dashboard");
        addNavButton(buttons, "customers", "Customers");
        addNavButton(buttons, "applications", "Applications");
        addNavButton(buttons, "review", "Credit Review");
        addNavButton(buttons, "credit", "Credit Approval");
        addNavButton(buttons, "disbursement", "Disbursement");
        addNavButton(buttons, "reports", "Reports");
        addNavButton(buttons, "utilities", "Utilities");
        buttons.add(javax.swing.Box.createVerticalGlue());
        nav.add(buttons, BorderLayout.CENTER);

        JLabel version = UiTheme.mutedOnDark("Mini LOS v1.0");
        version.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        version.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 0, 0));
        nav.add(version, BorderLayout.SOUTH);
        return nav;
    }

    private void addNavButton(JPanel nav, String key, String label) {
        JButton button = new JButton(label);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(UiTheme.NAV_BACKGROUND);
        button.setContentAreaFilled(true);
        button.setOpaque(true);
        button.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 3, 0, 0, UiTheme.NAV_ACCENT),
                javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        button.setFocusPainted(false);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        button.addActionListener(e -> showPanel(key));
        navButtons.put(key, button);
        nav.add(button);
        nav.add(javax.swing.Box.createVerticalStrut(4));
    }

    private void addPanel(String key, String title, UiPanel panel) {
        panels.put(key, panel);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        wrapper.add(panel, BorderLayout.CENTER);
        content.add(wrapper, key);
    }

    private void showPanel(String key) {
        currentKey = key;
        cards.show(content, key);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            entry.getValue().setBackground(active ? UiTheme.NAV_ACTIVE : UiTheme.NAV_BACKGROUND);
        }
        Refreshable panel = panels.get(key);
        if (panel != null) {
            panel.refresh();
        }
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UiTheme.CARD_BACKGROUND);
        bar.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER));
        JLabel left = UiTheme.muted("Business date: " + BusinessDateUtil.today()
                + "   |   Utilities: daily overdue review, periodic CoreDataPush");
        left.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 14, 6, 14));
        bar.add(left, BorderLayout.WEST);
        JLabel right = UiTheme.muted("Ready");
        right.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 14, 6, 14));
        bar.add(right, BorderLayout.EAST);
        return bar;
    }
}
