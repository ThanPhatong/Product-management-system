
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SalesManagementPanel extends JPanel {

    private final Color BACKGROUND = new Color(13, 23, 48);
    private final Color CARD = new Color(25, 39, 68);
    private final Color TEXT = new Color(230, 235, 245);
    private final Color BLUE = new Color(25, 145, 225);

    private JComboBox<Customer> customerCombo;
    private JComboBox<Product> productCombo;
    private JSpinner quantitySpinner;
    private JComboBox<String> paymentCombo;

    private JTable cartTable;
    private DefaultTableModel tableModel;

    private JLabel totalLabel;

    private final List<CartItem> cart = new ArrayList<>();

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final SalesDAO salesDAO = new SalesDAO();

    public SalesManagementPanel() {

        setLayout(new MigLayout(
                "fill, insets 25",
                "[grow]",
                "[]20[]"
        ));

        setBackground(BACKGROUND);

        add(createHeader(), "growx, wrap");
        add(createSalesContent(), "grow");

        loadCustomers();
        loadProducts();
    }

    // HEADER
    private JPanel createHeader() {

        JPanel panel = new JPanel(
                new MigLayout("fillx, insets 0", "[grow][]", "[]")
        );

        panel.setBackground(BACKGROUND);

        JLabel title = new JLabel("Sales Management");
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));

        JLabel subtitle = new JLabel("Create and manage customer orders");
        subtitle.setForeground(new Color(160, 175, 200));
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JPanel textPanel = new JPanel(
                new MigLayout("insets 0, wrap 1")
        );
        textPanel.setBackground(BACKGROUND);
        textPanel.add(title);
        textPanel.add(subtitle);

        panel.add(textPanel);

        return panel;
    }

    // MAIN CONTENT
    private JPanel createSalesContent() {

        JPanel main = new JPanel(
                new MigLayout(
                        "fill, insets 0",
                        "[grow 45][grow 55]",
                        "[grow]"
                )
        );

        main.setBackground(BACKGROUND);

        main.add(createSelectionPanel(), "grow");
        main.add(createCartPanel(), "grow");

        return main;
    }

    // LEFT: CUSTOMER AND PRODUCT SELECTION
    private JPanel createSelectionPanel() {

        JPanel panel = new JPanel(
                new MigLayout(
                        "fillx, wrap 1, insets 20",
                        "[grow]",
                        "[]15[]10[]15[]10[]15[]"
                )
        );

        panel.setBackground(CARD);

        JLabel heading = new JLabel("Create New Sale");
        heading.setForeground(TEXT);
        heading.setFont(new Font("SansSerif", Font.BOLD, 19));

        customerCombo = new JComboBox<>();
        productCombo = new JComboBox<>();

        styleCombo(customerCombo);
        styleCombo(productCombo);

        quantitySpinner = new JSpinner(
                new SpinnerNumberModel(1, 1, 1000, 1)
        );

        styleSpinner(quantitySpinner);

        JLabel customerLabel = createLabel("Select Customer");
        JLabel productLabel = createLabel("Select Product");
        JLabel quantityLabel = createLabel("Quantity");

        JButton addButton = createButton("Add to Cart");

        addButton.addActionListener(e -> addToCart());

        panel.add(heading, "growx");
        panel.add(customerLabel);
        panel.add(customerCombo, "growx, h 38!");

        panel.add(productLabel);
        panel.add(productCombo, "growx, h 38!");

        panel.add(quantityLabel);
        panel.add(quantitySpinner, "growx, h 38!");

        panel.add(addButton, "growx, h 42!");

        return panel;
    }

    // RIGHT: SHOPPING CART
    private JPanel createCartPanel() {

        JPanel panel = new JPanel(
                new MigLayout(
                        "fill, insets 20, wrap 1",
                        "[grow]",
                        "[]15[grow]15[]10[]15[]10[]"
                )
        );

        panel.setBackground(CARD);

        JLabel heading = new JLabel("Shopping Cart");
        heading.setForeground(TEXT);
        heading.setFont(new Font("SansSerif", Font.BOLD, 19));

        tableModel = new DefaultTableModel(
                new Object[]{
                        "Product ID",
                        "Product",
                        "Price",
                        "Qty",
                        "Subtotal"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        cartTable = new JTable(tableModel);
        cartTable.setBackground(CARD);
        cartTable.setForeground(TEXT);
        cartTable.setRowHeight(32);
        cartTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cartTable.setSelectionBackground(BLUE);
        cartTable.setSelectionForeground(Color.WHITE);
        cartTable.getTableHeader().setBackground(BACKGROUND);
        cartTable.getTableHeader().setForeground(TEXT);
        cartTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        JScrollPane scrollPane = new JScrollPane(cartTable);
        scrollPane.getViewport().setBackground(CARD);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JButton removeButton = createButton("Remove Selected");
        JButton clearButton = createButton("Clear Cart");

        removeButton.addActionListener(e -> removeSelectedItem());
        clearButton.addActionListener(e -> clearCart());

        JPanel cartButtons = new JPanel(
                new MigLayout("insets 0", "[grow][grow]", "[]")
        );
        cartButtons.setBackground(CARD);
        cartButtons.add(removeButton, "growx");
        cartButtons.add(clearButton, "growx");

        JLabel paymentLabel = createLabel("Payment Method");

        paymentCombo = new JComboBox<>(
                new String[]{
                        "Cash",
                        "Bank Transfer",
                        "Card"
                }
        );
        styleCombo(paymentCombo);

        totalLabel = new JLabel("Total: $0.00");
        totalLabel.setForeground(new Color(255, 195, 50));
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

        JButton completeButton = createButton("Complete Sale");
        completeButton.addActionListener(e -> completeSale());

        panel.add(heading);
        panel.add(scrollPane, "grow");
        panel.add(cartButtons, "growx");
        panel.add(paymentLabel);
        panel.add(paymentCombo, "growx, h 38!");
        panel.add(totalLabel, "align right");
        panel.add(completeButton, "growx, h 45!");

        return panel;
    }

    // LOAD CUSTOMERS
    private void loadCustomers() {

        customerCombo.removeAllItems();

        try {
            List<Customer> customers =
                    customerDAO.getAllCustomers("");

            for (Customer customer : customers) {
                customerCombo.addItem(customer);
            }

        } catch (SQLException e) {
            showError("Could not load customers: " + e.getMessage());
        }
    }

    // LOAD PRODUCTS
    private void loadProducts() {

        productCombo.removeAllItems();

        try {
            List<Product> products =
                    productDAO.getAllProducts("");

            for (Product product : products) {
                productCombo.addItem(product);
            }

            productCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                        JList<?> list,
                        Object value,
                        int index,
                        boolean isSelected,
                        boolean cellHasFocus
                ) {
                    super.getListCellRendererComponent(
                            list, value, index,
                            isSelected, cellHasFocus
                    );

                    if (value instanceof Product product) {
                        setText(
                                product.getProductName()
                                        + " | $" + product.getPrice()
                                        + " | Stock: " + product.getStock()
                        );
                    }

                    return this;
                }
            });

        } catch (SQLException e) {
            showError("Could not load products: " + e.getMessage());
        }
    }

    // ADD PRODUCT TO CART
    private void addToCart() {

        Product selectedProduct =
                (Product) productCombo.getSelectedItem();

        if (selectedProduct == null) {
            showError("Please select a product.");
            return;
        }

        int quantity = (Integer) quantitySpinner.getValue();

        if (selectedProduct.getStock() < quantity) {
            showError("Not enough stock available.");
            return;
        }

        for (CartItem item : cart) {

            if (item.getProduct().getProductId()
                    == selectedProduct.getProductId()) {

                int newQuantity = item.getQuantity() + quantity;

                if (newQuantity > selectedProduct.getStock()) {
                    showError("Not enough stock available.");
                    return;
                }

                item.setQuantity(newQuantity);
                refreshCartTable();
                return;
            }
        }

        cart.add(new CartItem(selectedProduct, quantity));

        refreshCartTable();
    }

    // REFRESH CART TABLE
    private void refreshCartTable() {

        tableModel.setRowCount(0);

        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart) {

            Product product = item.getProduct();

            BigDecimal subtotal = item.getSubtotal();

            total = total.add(subtotal);

            tableModel.addRow(new Object[]{
                    product.getProductId(),
                    product.getProductName(),
                    "$" + product.getPrice(),
                    item.getQuantity(),
                    "$" + subtotal
            });
        }

        totalLabel.setText("Total: $" + total);
    }

    // REMOVE SELECTED PRODUCT
    private void removeSelectedItem() {

        int selectedRow = cartTable.getSelectedRow();

        if (selectedRow == -1) {
            showError("Please select an item to remove.");
            return;
        }

        cart.remove(selectedRow);

        refreshCartTable();
    }

    // CLEAR CART
    private void clearCart() {

        cart.clear();

        refreshCartTable();
    }

    // COMPLETE SALE
    private void completeSale() {

        Customer customer =
                (Customer) customerCombo.getSelectedItem();

        if (customer == null) {
            showError("Please select a customer.");
            return;
        }

        if (cart.isEmpty()) {
            showError("Your shopping cart is empty.");
            return;
        }

        String paymentMethod =
                (String) paymentCombo.getSelectedItem();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to complete this sale?",
                "Confirm Sale",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            int orderId = salesDAO.completeSale(
                    customer.getCustomerId(),
                    paymentMethod,
                    cart
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Sale completed successfully!\nOrder ID: " + orderId,
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            clearCart();
            loadProducts();

        } catch (SQLException e) {

            showError("Sale failed: " + e.getMessage());
        }
    }

    // UI HELPERS
    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));

        return label;
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);
        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void styleCombo(JComboBox<?> combo) {

        combo.setBackground(BACKGROUND);
        combo.setForeground(TEXT);
        combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
    }

    private void styleSpinner(JSpinner spinner) {

        spinner.setFont(new Font("SansSerif", Font.PLAIN, 14));
        spinner.setBackground(BACKGROUND);
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Sales Management",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
