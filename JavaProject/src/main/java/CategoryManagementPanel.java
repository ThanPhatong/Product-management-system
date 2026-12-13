
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CategoryManagementPanel extends JPanel {

    private final CategoryDAO dao = new CategoryDAO();

    private final Color BACKGROUND = new Color(13, 23, 48);
    private final Color CARD = new Color(25, 39, 68);
    private final Color TEXT = new Color(230, 235, 245);
    private final Color BLUE = new Color(25, 145, 225);

    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;

    public CategoryManagementPanel() {

        setLayout(new MigLayout(
                "fill, insets 22",
                "[grow]",
                "[]15[]15[grow]"
        ));

        setBackground(BACKGROUND);

        // Title
        JLabel title = new JLabel("Category Management");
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
                "Search category..."
        );

        JButton clearButton = new JButton("Clear");
        JButton addButton = new JButton("Add Category");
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
                "Category ID", "Category Name", "Description"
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
        addButton.addActionListener(e -> openCategoryDialog(null));
        editButton.addActionListener(e -> editSelectedCategory());
        deleteButton.addActionListener(e -> deleteSelectedCategory());

        clearButton.addActionListener(e -> searchField.setText(""));

        // Live search
        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        loadCategories();
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        loadCategories();
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        loadCategories();
                    }
                }
        );

        loadCategories();
    }

    // Button styling
    private void styleButton(JButton button) {

        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // READ: Display categories
    private void loadCategories() {

        try {

            model.setRowCount(0);

            List<Category> categories = dao.getAllCategories();

            String keyword = searchField.getText()
                    .trim()
                    .toLowerCase();

            for (Category category : categories) {

                String name = category.getCategoryName() == null
                        ? ""
                        : category.getCategoryName();

                String description = category.getDescription() == null
                        ? ""
                        : category.getDescription();

                if (name.toLowerCase().contains(keyword)
                        || description.toLowerCase().contains(keyword)) {

                    model.addRow(new Object[]{
                            category.getCategoryId(),
                            name,
                            description
                    });
                }
            }

        } catch (SQLException e) {

            showError(e);
        }
    }

    // CREATE / UPDATE
    private void openCategoryDialog(Category category) {

        boolean editing = category != null;

        JTextField nameField = new JTextField(
                editing ? category.getCategoryName() : ""
        );

        JTextArea descriptionArea = new JTextArea(
                editing ? category.getDescription() : "",
                4,
                20
        );

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JScrollPane descriptionScroll = new JScrollPane(
                descriptionArea
        );

        JPanel form = new JPanel(
                new GridLayout(0, 2, 10, 10)
        );

        form.add(new JLabel("Category Name:"));
        form.add(nameField);

        form.add(new JLabel("Description:"));
        form.add(descriptionScroll);

        int choice = JOptionPane.showConfirmDialog(
                this,
                form,
                editing ? "Edit Category" : "Add Category",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        String name = nameField.getText().trim();
        String description = descriptionArea.getText().trim();

        if (name.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Category name cannot be empty.",
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        Category newCategory = new Category(
                editing ? category.getCategoryId() : 0,
                name,
                description
        );

        try {

            if (editing) {

                if (dao.updateCategory(newCategory)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Category updated successfully!"
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Category was not updated."
                    );
                }

            } else {

                if (dao.addCategory(newCategory)) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Category added successfully!"
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Category could not be added."
                    );
                }
            }

            loadCategories();

        } catch (SQLException e) {

            showError(e);
        }
    }

    // EDIT
    private void editSelectedCategory() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a category first."
            );

            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        String description = (String) model.getValueAt(row, 2);

        Category category = new Category(id, name, description);

        openCategoryDialog(category);
    }

    // DELETE
    private void deleteSelectedCategory() {

        int row = table.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a category first."
            );

            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete category \"" + name + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            try {

                boolean deleted = dao.deleteCategory(id);

                if (deleted) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Category deleted successfully!"
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "This category is currently assigned to products.\n"
                                    + "Please reassign or remove those products first.",
                            "Cannot Delete Category",
                            JOptionPane.WARNING_MESSAGE
                    );
                }

                loadCategories();

            } catch (SQLException e) {

                showError(e);
            }
        }
    }

    // Database error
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
