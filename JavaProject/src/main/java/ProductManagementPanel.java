
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ProductManagementPanel extends JPanel {

    private final ProductDAO dao = new ProductDAO();

    private final Color BACKGROUND = new Color(13, 23, 48);
    private final Color CARD = new Color(25, 39, 68);
    private final Color TEXT = new Color(230, 235, 245);
    private final Color BLUE = new Color(25, 145, 225);

    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    public ProductManagementPanel() {

        setLayout(new MigLayout(
                "fill, insets 22",
                "[grow]",
                "[]15[]15[grow]"
        ));

        setBackground(BACKGROUND);

        // Title
        JLabel title = new JLabel("Product Management");
        title.setFont(new Font("Arial", Font.BOLD, 23));
        title.setForeground(TEXT);

        add(title, "wrap");

        // Toolbar
        JPanel toolbar = new JPanel(
                new MigLayout("fillx, insets 0", "[grow][][][][]", "[]")
        );

        toolbar.setOpaque(false);

        searchField = new JTextField();
        searchField.putClientProperty(
                "JTextField.placeholderText",
                "Search product..."
        );

        JButton clearButton = new JButton("Clear");
        JButton addButton = new JButton("Add Product");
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

        // Table
        String[] columns = {
                "ID", "Product Name", "Category ID", "Price", "Stock"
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

        table.getTableHeader().setBackground(new Color(24, 36, 63));
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(null);

        add(scroll, "grow");

        // Button events
        addButton.addActionListener(e -> openProductDialog(null));

        editButton.addActionListener(e -> editSelectedProduct());

        deleteButton.addActionListener(e -> deleteSelectedProduct());

        clearButton.addActionListener(e -> searchField.setText(""));

        // Live search: reload whenever the text changes
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        loadProducts();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        loadProducts();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        loadProducts();
                    }
                }
        );

        // Initial database loading
        loadProducts();
    }

    // Button styling
    private void styleButton(JButton button) {

        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // READ: Load products
    private void loadProducts() {

        try {

            model.setRowCount(0);

            List<Product> products =
                    dao.getAllProducts(searchField.getText().trim());

            for (Product p : products) {

                model.addRow(new Object[]{
                        p.getProductId(),
                        p.getProductName(),
                        p.getCategoryId(),
                        String.format("%.2f", p.getPrice()),
                        p.getStock()
                });
            }

        } catch (SQLException e) {

            showError(e);
        }
    }

    // CREATE / UPDATE: Open product dialog
    private void openProductDialog(Product product) {

        boolean editing = product != null;

        try {

            // Retrieve categories from MySQL
            List<Category> categories = dao.getAllCategories();

            if (categories.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "No categories found. Please add a category first.",
                        "Category Required",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            JTextField nameField = new JTextField(
                    editing ? product.getProductName() : ""
            );

            JComboBox<Category> categoryCombo =
                    new JComboBox<>();

            for (Category category : categories) {
                categoryCombo.addItem(category);
            }

            // Select the existing category when editing
            if (editing) {

                for (int i = 0; i < categoryCombo.getItemCount(); i++) {

                    Category category = categoryCombo.getItemAt(i);

                    if (category.getCategoryId() == product.getCategoryId()) {
                        categoryCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }

            JTextField priceField = new JTextField(
                    editing ? String.valueOf(product.getPrice()) : ""
            );

            JTextField stockField = new JTextField(
                    editing ? String.valueOf(product.getStock()) : ""
            );

            JPanel form = new JPanel(
                    new GridLayout(0, 2, 10, 10)
            );

            form.add(new JLabel("Product Name:"));
            form.add(nameField);

            form.add(new JLabel("Category:"));
            form.add(categoryCombo);

            form.add(new JLabel("Price:"));
            form.add(priceField);

            form.add(new JLabel("Stock:"));
            form.add(stockField);

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    editing ? "Edit Product" : "Add Product",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (choice != JOptionPane.OK_OPTION) {
                return;
            }

            // Validate product information
            String name = nameField.getText().trim();

            if (name.isEmpty()) {

                throw new IllegalArgumentException(
                        "Product name cannot be empty."
                );
            }

            Category selectedCategory =
                    (Category) categoryCombo.getSelectedItem();

            if (selectedCategory == null) {

                throw new IllegalArgumentException(
                        "Please select a category."
                );
            }

            double price = Double.parseDouble(
                    priceField.getText().trim()
            );

            int stock = Integer.parseInt(
                    stockField.getText().trim()
            );

            if (!Double.isFinite(price) || price < 0) {

                throw new IllegalArgumentException(
                        "Price must be a valid non-negative number."
                );
            }

            if (stock < 0) {

                throw new IllegalArgumentException(
                        "Stock cannot be negative."
                );
            }

            // Create Product object using the selected category ID
            Product p = new Product(
                    name,
                    selectedCategory.getCategoryId(),
                    price,
                    stock
            );

            if (editing) {

                p.setProductId(product.getProductId());

                if (dao.updateProduct(p)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Product updated successfully!"
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "No product was updated.",
                            "Update Failed",
                            JOptionPane.WARNING_MESSAGE
                    );
                }

            } else {

                if (dao.addProduct(p)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Product added successfully!"
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Product could not be added.",
                            "Add Failed",
                            JOptionPane.WARNING_MESSAGE
                    );
                }
            }

            loadProducts();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Price and stock must be valid numbers.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException e) {

            showError(e);
        }
    }

    // EDIT: Select a row and edit
    private void editSelectedProduct() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a product first."
            );

            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        int categoryId = (int) model.getValueAt(row, 2);

        double price = Double.parseDouble(
                model.getValueAt(row, 3).toString()
        );

        int stock = (int) model.getValueAt(row, 4);

        Product p = new Product(name, categoryId, price, stock);
        p.setProductId(id);

        openProductDialog(p);
    }

    // DELETE: Soft-delete selected product
    private void deleteSelectedProduct() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a product first."
            );

            return;
        }

        int id = (int) model.getValueAt(row, 0);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this product?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            try {

                if (dao.deleteProduct(id)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Product deleted successfully!"
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Product could not be deleted.",
                            "Delete Failed",
                            JOptionPane.WARNING_MESSAGE
                    );
                }

                loadProducts();

            } catch (SQLException e) {

                showError(e);
            }
        }
    }

    // Display database errors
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
