package com.lending.ui;

import com.lending.model.ApplicationHistory;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Audit trail for one application. */
public class ApplicationHistoryDialog extends JDialog {

    public ApplicationHistoryDialog(java.awt.Component parent, String applicationNumber,
                                    List<ApplicationHistory> history) {
        super(SwingUtilities.getWindowAncestor(parent), "History - " + applicationNumber,
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        setSize(900, 430);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        ObjectTableModel model = new ObjectTableModel(List.of("Performed At", "Action", "Old Status",
                "New Status", "Performed By", "Remarks"));
        model.setRows(toRows(history));
        JTable table = UiTheme.table(model);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        JButton close = UiTheme.button("Close");
        close.addActionListener(e -> dispose());
        buttons.add(close);

        add(UiTheme.heading("Application history"), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private List<List<String>> toRows(List<ApplicationHistory> history) {
        List<List<String>> rows = new ArrayList<>();
        for (ApplicationHistory entry : history) {
            rows.add(List.of(UiTheme.dateTime(entry.getPerformedAt()), entry.getAction(),
                    entry.getOldStatus() == null ? "-" : entry.getOldStatus().name(),
                    entry.getNewStatus().name(), entry.getPerformedBy(),
                    entry.getRemarks() == null ? "-" : entry.getRemarks()));
        }
        return rows;
    }
}
