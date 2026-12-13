package com.lending.ui;

import com.lending.model.Customer;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

/** Modal customer picker used by the loan application form. */
public class CustomerPickerDialog extends JDialog {

    private final UiServices services;
    private final JComboBox<String> searchMode = new JComboBox<>(new String[]{"ID", "Name", "Mobile"});
    private final JTextField searchField = new JTextField(18);
    private final ObjectTableModel tableModel = new ObjectTableModel(
            List.of("Customer ID", "Name", "Date of Birth", "Mobile", "Address"));
    private final JTable table = UiTheme.table(tableModel);
    private final List<Customer> customers = new ArrayList<>();
    private Customer selected;

    public CustomerPickerDialog(java.awt.Component parent, UiServices services) {
        super(SwingUtilities.getWindowAncestor(parent), "Select Customer",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        this.services = services;
        setSize(760, 430);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel top = new JPanel(new BorderLayout(10, 8));
        top.setOpaque(false);
        top.add(UiTheme.heading("Find Customer"), BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controls.setOpaque(false);
        controls.add(new JLabel("Search by"));
        controls.add(searchMode);
        controls.add(searchField);
        JButton search = UiTheme.primaryButton("Search");
        search.addActionListener(e -> search());
        JButton choose = UiTheme.primaryButton("Choose Selected");
        choose.addActionListener(e -> chooseSelected());
        JButton cancel = UiTheme.button("Cancel");
        cancel.addActionListener(e -> dispose());
        controls.add(search);
        controls.add(choose);
        controls.add(cancel);
        top.add(controls, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(8, 8));
        content.setOpaque(false);
        content.add(new JScrollPane(table), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);
    }

    private void search() {
        String mode = (String) searchMode.getSelectedItem();
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            UiDialogs.showInfo(this, "Customer Search", "Enter search text first.");
            return;
        }
        new UiWorker<>(() -> switch (mode) {
            case "ID" -> byId(query);
            case "Mobile" -> byMobile(query);
            default -> services.customers.searchByName(query);
        }, result -> {
            customers.clear();
            customers.addAll(result);
            tableModel.setRows(toRows(result));
        }, error -> UiDialogs.showError(this, "Customer search failed", error)).execute();
    }

    private List<Customer> byId(String query) throws Exception {
        Customer customer = services.customers.findById(Long.parseLong(query));
        return customer == null ? List.of() : List.of(customer);
    }

    private List<Customer> byMobile(String query) throws Exception {
        Customer customer = services.customers.findByMobile(query);
        return customer == null ? List.of() : List.of(customer);
    }

    private List<List<String>> toRows(List<Customer> result) {
        List<List<String>> rows = new ArrayList<>();
        for (Customer customer : result) {
            rows.add(List.of(String.valueOf(customer.getCustomerId()), customer.getName(),
                    String.valueOf(customer.getDateOfBirth()), customer.getMobile(), customer.getAddress()));
        }
        return rows;
    }

    private void chooseSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= customers.size()) {
            UiDialogs.showInfo(this, "Select Customer", "Select a customer row first.");
            return;
        }
        selected = customers.get(row);
        dispose();
    }

    public Customer getSelectedCustomer() {
        return selected;
    }
}
