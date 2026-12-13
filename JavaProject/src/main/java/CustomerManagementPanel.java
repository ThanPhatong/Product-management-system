
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CustomerManagementPanel extends JPanel {

    private final CustomerDAO dao = new CustomerDAO();

    private final Color BACKGROUND = new Color(13, 23, 48);
    private final Color CARD = new Color(25, 39, 68);
    private final Color TEXT = new Color(230, 235, 245);
    private final Color BLUE = new Color(25, 145, 225);

    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    public CustomerManagementPanel() {

        setLayout(new MigLayout(
                "fill, insets 22",
                "[grow]",
                "[]15[]15[grow]"
        ));

        setBackground(BACKGROUND);

        // TITLE
        JLabel title = new JLabel("Customer Management");
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setForeground(TEXT);

        add(title, "wrap");

        // TOOLBAR
        JPanel toolbar = new JPanel(
                new MigLayout(
                        "fillx, insets 0",
                        "[grow][][][][]",
                        "[]"
                )
        );

        toolbar.setOpaque(false);

        searchField = new JTextField();
        searchField.putClientProperty(
                "JTextField.placeholderText",
                "Search customer..."
        );

        JButton clearButton = new JButton("Clear");
        JButton addButton = new JButton("Add Customer");
        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");

        styleButton(clearButton);
        styleButton(addButton);
        styleButton(editButton);
        styleButton(deleteButton);

        toolbar.add(searchField, "growx");
        toolbar.add(clearButton, "h 36!");
        toolbar.add(addButton, "h 36!");
        toolbar.add(editButton, "h 36!");
        toolbar.add(deleteButton, "h 36!");

        add(toolbar, "growx, wrap");

        // TABLE
        String[] columns = {
                "ID", "Full Name", "Phone", "Email", "Address"
        };

        model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);

        table.setRowHeight(38);
        table.setBackground(CARD);
        table.setForeground(TEXT);
        table.setGridColor(new Color(43, 59, 88));
        table.setSelectionBackground(new Color(40, 65, 105));
        table.setSelectionForeground(Color.WHITE);

        table.getTableHeader().setBackground(
                new Color(24, 36, 63)
        );

        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(null);

        add(scroll, "grow");

        // BUTTON EVENTS
        addButton.addActionListener(
                e -> openCustomerDialog(null)
        );

        editButton.addActionListener(
                e -> editSelectedCustomer()
        );

        deleteButton.addActionListener(
                e -> deleteSelectedCustomer()
        );

        clearButton.addActionListener(
                e -> searchField.setText("")
        );

        // LIVE SEARCH
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        loadCustomers();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        loadCustomers();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        loadCustomers();
                    }
                }
        );

        // INITIAL LOADING
        loadCustomers();
    }

    // BUTTON STYLE
    private void styleButton(JButton button) {

        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // READ: LOAD CUSTOMERS
    private void loadCustomers() {

        try {

            model.setRowCount(0);

            List<Customer> customers =
                    dao.getAllCustomers(searchField.getText().trim());

            for (Customer c : customers) {

                model.addRow(new Object[]{
                        c.getCustomerId(),
                        c.getFullName(),
                        c.getPhone(),
                        c.getEmail(),
                        c.getAddress()
                });
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    // CREATE / UPDATE: CUSTOMER DIALOG
    private void openCustomerDialog(Customer customer) {

        boolean editing = customer != null;

        JTextField nameField = new JTextField(
                editing ? customer.getFullName() : ""
        );

        JTextField phoneField = new JTextField(
                editing ? customer.getPhone() : ""
        );

        JTextField emailField = new JTextField(
                editing ? customer.getEmail() : ""
        );

        JTextField addressField = new JTextField(
                editing ? customer.getAddress() : ""
        );

        JPanel form = new JPanel(
                new GridLayout(0, 2, 10, 10)
        );

        form.add(new JLabel("Full Name:"));
        form.add(nameField);

        form.add(new JLabel("Phone:"));
        form.add(phoneField);

        form.add(new JLabel("Email:"));
        form.add(emailField);

        form.add(new JLabel("Address:"));
        form.add(addressField);

        int choice = JOptionPane.showConfirmDialog(
                this,
                form,
                editing ? "Edit Customer" : "Add Customer",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressField.getText().trim();

        if (name.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Customer name cannot be empty.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Customer c = new Customer(
                editing ? customer.getCustomerId() : 0,
                name,
                phone,
                email,
                address
        );

        try {

            boolean success;

            if (editing) {
                success = dao.updateCustomer(c);
            } else {
                success = dao.addCustomer(c);
            }

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        editing
                                ? "Customer updated successfully!"
                                : "Customer added successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Operation could not be completed.",
                        "Operation Failed",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            loadCustomers();

        } catch (SQLException e) {
            showError(e);
        }
    }

    // EDIT SELECTED CUSTOMER
    private void editSelectedCustomer() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a customer first."
            );

            return;
        }

        int id = (int) model.getValueAt(row, 0);

        String name = String.valueOf(model.getValueAt(row, 1));
        String phone = String.valueOf(model.getValueAt(row, 2));
        String email = String.valueOf(model.getValueAt(row, 3));
        String address = String.valueOf(model.getValueAt(row, 4));

        Customer customer = new Customer(
                id, name, phone, email, address
        );

        openCustomerDialog(customer);
    }

    // DELETE SELECTED CUSTOMER
    private void deleteSelectedCustomer() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a customer first."
            );

            return;
        }

        int id = (int) model.getValueAt(row, 0);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this customer?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (dao.deleteCustomer(id)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Customer deleted successfully!"
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "This customer has existing orders and cannot be deleted.",
                        "Delete Restricted",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            loadCustomers();

        } catch (SQLException e) {
            showError(e);
        }
    }

    // DATABASE ERROR
    private void showError(SQLException e) {

        e.printStackTrace();

        JOptionPane.showMessageDialog(
                this,
                "Database error:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
