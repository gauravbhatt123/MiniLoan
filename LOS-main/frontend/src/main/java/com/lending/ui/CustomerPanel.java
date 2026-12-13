package com.lending.ui;

import com.lending.model.Customer;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Customer registration and search by ID, name or mobile. */
public class CustomerPanel extends UiPanel {

    private final JComboBox<String> searchMode = new JComboBox<>(new String[]{"ID", "Name", "Mobile"});
    private final JTextField searchField = new JTextField(22);
    private final ObjectTableModel tableModel = new ObjectTableModel(
            List.of("Customer ID", "Name", "Date of Birth", "Mobile", "Address", "KYC Details"));
    private final JTable table = UiTheme.table(tableModel);
    private final JLabel resultLabel = UiTheme.muted("Use Search to find customers.");

    public CustomerPanel(UiServices services) {
        super(services);

        JPanel north = new JPanel(new BorderLayout(10, 8));
        north.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiTheme.title("Customer Management"), BorderLayout.WEST);
        header.add(UiTheme.muted("All data is fictional/demo data"), BorderLayout.EAST);
        north.add(header, BorderLayout.NORTH);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controls.setOpaque(false);
        controls.add(UiTheme.muted("Search by"));
        controls.add(searchMode);
        controls.add(searchField);
        JButton search = UiTheme.primaryButton("Search");
        search.addActionListener(e -> searchCustomers());
        JButton register = UiTheme.button("Register Customer");
        register.addActionListener(e -> registerCustomer());
        JButton details = UiTheme.button("View Details");
        details.addActionListener(e -> viewSelectedCustomer());
        controls.add(search);
        controls.add(register);
        controls.add(details);
        north.add(controls, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        center.add(UiTheme.scroll(table), BorderLayout.CENTER);
        center.add(resultLabel, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
    }

    private void searchCustomers() {
        String mode = (String) searchMode.getSelectedItem();
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            UiDialogs.showInfo(this, "Customer Search", "Enter an ID, name or mobile number to search.");
            return;
        }
        runTask("Customer search failed", () -> switch (mode) {
            case "ID" -> searchById(query);
            case "Mobile" -> searchByMobile(query);
            default -> services.customers.searchByName(query);
        }, customers -> {
            tableModel.setRows(toRows(customers));
            resultLabel.setText(customers.isEmpty() ? "No customers found." : customers.size() + " customer(s) found.");
        }, error -> resultLabel.setText("Search failed."));
    }

    private List<Customer> searchById(String query) throws Exception {
        long id;
        try {
            id = Long.parseLong(query);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Customer ID must be a whole number.");
        }
        Customer customer = services.customers.findById(id);
        return customer == null ? List.of() : List.of(customer);
    }

    private List<Customer> searchByMobile(String query) throws Exception {
        Customer customer = services.customers.findByMobile(query);
        return customer == null ? List.of() : List.of(customer);
    }

    private List<List<String>> toRows(List<Customer> customers) {
        List<List<String>> rows = new ArrayList<>();
        for (Customer customer : customers) {
            rows.add(List.of(String.valueOf(customer.getCustomerId()), customer.getName(),
                    String.valueOf(customer.getDateOfBirth()), customer.getMobile(),
                    customer.getAddress(), customer.getKycDetails()));
        }
        return rows;
    }

    private void registerCustomer() {
        CustomerDialog dialog = new CustomerDialog(this, services);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            searchField.setText(String.valueOf(dialog.getSavedCustomer().getCustomerId()));
            searchMode.setSelectedItem("ID");
            searchCustomers();
        }
    }

    private void viewSelectedCustomer() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiDialogs.showInfo(this, "Customer Details", "Select a customer in the table first.");
            return;
        }
        long customerId = Long.parseLong(tableModel.getValueAt(row, 0).toString());
        runTask("Could not load customer", () -> services.customers.findById(customerId), customer -> {
            if (customer == null) {
                UiDialogs.showInfo(this, "Customer Details", "Customer not found.");
                return;
            }
            UiDialogs.showInfo(this, "Customer Details", detailsText(customer));
        }, error -> { });
    }

    private String detailsText(Customer customer) {
        return "Customer ID : " + customer.getCustomerId() + "\n"
                + "Name        : " + customer.getName() + "\n"
                + "Date of Birth: " + customer.getDateOfBirth() + "\n"
                + "Mobile      : " + customer.getMobile() + "\n"
                + "Address     : " + customer.getAddress() + "\n"
                + "KYC Details : " + customer.getKycDetails();
    }
}
