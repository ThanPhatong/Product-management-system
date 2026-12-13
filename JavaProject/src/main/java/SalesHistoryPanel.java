
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;

public class SalesHistoryPanel extends JPanel {

    private final Color BACKGROUND = new Color(13, 23, 48);
    private final Color CARD = new Color(25, 39, 68);
    private final Color TEXT = new Color(230, 235, 245);
    private final Color BLUE = new Color(25, 145, 225);

    private JTextField searchField;
    private JTable salesTable;
    private DefaultTableModel tableModel;

    private final SalesHistoryDAO salesDAO =
            new SalesHistoryDAO();

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    public SalesHistoryPanel() {

        setLayout(new MigLayout(
                "fill, insets 25",
                "[grow]",
                "[]20[grow]"
        ));

        setBackground(BACKGROUND);

        add(createHeader(), "growx, wrap");
        add(createContent(), "grow");

        loadSales("");
    }

    // HEADER
    private JPanel createHeader() {

        JPanel panel = new JPanel(
                new MigLayout("fillx, insets 0", "[grow]", "[]")
        );

        panel.setBackground(BACKGROUND);

        JLabel title = new JLabel("Sales History");
        title.setForeground(TEXT);
        title.setFont(new Font("SansSerif", Font.BOLD, 25));

        JLabel subtitle = new JLabel(
                "View and manage all previous transactions"
        );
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
    private JPanel createContent() {

        JPanel panel = new JPanel(
                new MigLayout(
                        "fill, insets 20, wrap 1",
                        "[grow]",
                        "[]15[grow]"
                )
        );

        panel.setBackground(CARD);

        // SEARCH
        JLabel searchLabel = new JLabel("Search Order / Customer");
        searchLabel.setForeground(TEXT);
        searchLabel.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        searchField = new JTextField();
        searchField.setBackground(BACKGROUND);
        searchField.setForeground(TEXT);
        searchField.setCaretColor(Color.WHITE);
        searchField.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        JButton searchButton = createButton("Search");
        JButton refreshButton = createButton("Refresh");
        JButton detailsButton = createButton("View Details");

        searchButton.addActionListener(e ->
                loadSales(searchField.getText().trim())
        );

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadSales("");
        });

        detailsButton.addActionListener(e -> viewDetails());

        JPanel searchPanel = new JPanel(
                new MigLayout(
                        "fillx, insets 0",
                        "[][grow][]20[][]",
                        "[]"
                )
        );

        searchPanel.setBackground(CARD);

        searchPanel.add(searchLabel);
        searchPanel.add(searchField, "growx, h 36!");
        searchPanel.add(searchButton, "h 36!");
        searchPanel.add(refreshButton, "h 36!");
        searchPanel.add(detailsButton, "h 36!");

        // TABLE
        tableModel = new DefaultTableModel(
                new Object[]{
                        "Order ID",
                        "Customer",
                        "Order Date",
                        "Total Amount",
                        "Payment Method",
                        "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(
                    int row, int column
            ) {
                return false;
            }
        };

        salesTable = new JTable(tableModel);

        salesTable.setBackground(CARD);
        salesTable.setForeground(TEXT);
        salesTable.setSelectionBackground(BLUE);
        salesTable.setSelectionForeground(Color.WHITE);
        salesTable.setRowHeight(35);

        salesTable.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        salesTable.getTableHeader().setBackground(BACKGROUND);
        salesTable.getTableHeader().setForeground(TEXT);
        salesTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        salesTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(salesTable);
        scrollPane.getViewport().setBackground(CARD);
        scrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );

        panel.add(searchPanel, "growx");
        panel.add(scrollPane, "grow");

        return panel;
    }

    // LOAD SALES FROM DATABASE
    private void loadSales(String keyword) {

        tableModel.setRowCount(0);

        try {

            List<Sale> sales =
                    salesDAO.getAllSales(keyword);

            for (Sale sale : sales) {

                tableModel.addRow(new Object[]{
                        sale.getOrderId(),
                        sale.getCustomerName(),
                        sale.getOrderDate(),
                        "$" + moneyFormat.format(
                                sale.getTotalAmount()
                        ),
                        sale.getPaymentMethod(),
                        sale.getOrderStatus()
                });
            }

        } catch (SQLException e) {

            showError(
                    "Could not load sales: " + e.getMessage()
            );
        }
    }

    // VIEW PURCHASED PRODUCTS
    private void viewDetails() {

        int selectedRow = salesTable.getSelectedRow();

        if (selectedRow == -1) {
            showError("Please select an order first.");
            return;
        }

        int orderId = (int) tableModel.getValueAt(
                selectedRow, 0
        );

        try {

            List<String[]> details =
                    salesDAO.getSaleDetails(orderId);

            String[] columns = {
                    "Product",
                    "Quantity",
                    "Unit Price",
                    "Subtotal"
            };

            DefaultTableModel detailModel =
                    new DefaultTableModel(columns, 0) {

                        @Override
                        public boolean isCellEditable(
                                int row, int column
                        ) {
                            return false;
                        }
                    };

            for (String[] detail : details) {
                detailModel.addRow(detail);
            }

            JTable detailTable = new JTable(detailModel);

            detailTable.setRowHeight(30);
            detailTable.setBackground(CARD);
            detailTable.setForeground(TEXT);
            detailTable.setSelectionBackground(BLUE);
            detailTable.setSelectionForeground(Color.WHITE);

            detailTable.getTableHeader().setBackground(
                    BACKGROUND
            );

            detailTable.getTableHeader().setForeground(TEXT);

            JScrollPane scrollPane =
                    new JScrollPane(detailTable);

            scrollPane.getViewport().setBackground(CARD);

            JPanel detailPanel = new JPanel(
                    new BorderLayout()
            );

            detailPanel.setBackground(CARD);
            detailPanel.add(scrollPane, BorderLayout.CENTER);

            JOptionPane.showMessageDialog(
                    this,
                    detailPanel,
                    "Order Details - #" + orderId,
                    JOptionPane.PLAIN_MESSAGE
            );

        } catch (SQLException e) {

            showError(
                    "Could not load order details: "
                            + e.getMessage()
            );
        }
    }

    // BUTTON STYLE
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // ERROR MESSAGE
    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Sales History",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
