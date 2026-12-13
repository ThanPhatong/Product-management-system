
import net.miginfocom.swing.MigLayout;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;

import java.sql.SQLException;

public class ReportPanel extends JPanel {

    // Theme colors
    private final Color BACKGROUND = new Color(13, 23, 48);
    private final Color CARD = new Color(25, 39, 68);
    private final Color BLUE = new Color(25, 145, 225);
    private final Color TEXT = new Color(230, 235, 245);
    private final Color MUTED = new Color(145, 160, 185);

    private final ReportDAO reportDAO = new ReportDAO();

    private final DecimalFormat moneyFormat =
            new DecimalFormat("#,##0.00");

    // Dashboard statistic labels
    private JLabel revenueValue;
    private JLabel salesValue;
    private JLabel productsValue;
    private JLabel customersValue;

    // Chart and table
    private JPanel chartContainer;
    private JTable bestSellingTable;
    private DefaultTableModel tableModel;

    public ReportPanel() {

        setLayout(new MigLayout(
                "fill, insets 25, gap 15",
                "[grow]",
                "[]10[]20[]"
        ));

        setBackground(BACKGROUND);

        // Header
        add(createHeader(), "growx, wrap");

        // Statistics cards
        add(createStatisticsPanel(), "growx, wrap");

        // Chart and best-selling products
        add(createContentPanel(), "grow, push");

        // Load database information
        loadReportData();
    }

    // ================= HEADER =================

    private JPanel createHeader() {

        JPanel panel = new JPanel(
                new MigLayout("fillx, insets 0", "[grow][]", "[]")
        );

        panel.setOpaque(false);

        JLabel title = new JLabel("Business Reports");
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Monitor your business performance"
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        JPanel titlePanel = new JPanel(
                new MigLayout("insets 0, gap 2", "[grow]", "[] []")
        );
        titlePanel.setOpaque(false);
        titlePanel.add(title, "wrap");
        titlePanel.add(subtitle);

        JButton refreshButton = new JButton("Refresh Reports");
        refreshButton.setFont(new Font("Arial", Font.BOLD, 13));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setBackground(BLUE);
        refreshButton.setFocusPainted(false);
        refreshButton.setBorder(
                new EmptyBorder(10, 18, 10, 18)
        );
        refreshButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        refreshButton.addActionListener(e -> loadReportData());

        panel.add(titlePanel, "growx");
        panel.add(refreshButton, "right");

        return panel;
    }

    // ================= STATISTICS =================

    private JPanel createStatisticsPanel() {

        JPanel panel = new JPanel(
                new MigLayout(
                        "fillx, insets 0, gap 15",
                        "[grow][grow][grow][grow]",
                        "[100!]"
                )
        );

        panel.setOpaque(false);

        revenueValue = new JLabel("$0.00");
        salesValue = new JLabel("0");
        productsValue = new JLabel("0");
        customersValue = new JLabel("0");

        panel.add(createStatCard(
                "TOTAL REVENUE", revenueValue
        ), "grow");

        panel.add(createStatCard(
                "TOTAL SALES", salesValue
        ), "grow");

        panel.add(createStatCard(
                "TOTAL PRODUCTS", productsValue
        ), "grow");

        panel.add(createStatCard(
                "TOTAL CUSTOMERS", customersValue
        ), "grow");

        return panel;
    }

    private JPanel createStatCard(
            String title,
            JLabel valueLabel
    ) {

        JPanel card = new JPanel(
                new MigLayout(
                        "fill, insets 18",
                        "[grow]",
                        "[]15[]"
                )
        );

        card.setBackground(CARD);
        card.setBorder(
                BorderFactory.createLineBorder(
                        new Color(45, 60, 90)
                )
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 12)
        );
        titleLabel.setForeground(MUTED);

        valueLabel.setFont(
                new Font("Arial", Font.BOLD, 24)
        );
        valueLabel.setForeground(TEXT);

        card.add(titleLabel, "wrap");
        card.add(valueLabel);

        return card;
    }

    // ================= CONTENT =================

    private JPanel createContentPanel() {

        JPanel panel = new JPanel(
                new MigLayout(
                        "fill, insets 0, gap 15",
                        "[grow 60][grow 40]",
                        "[grow]"
                )
        );

        panel.setOpaque(false);

        // Monthly sales chart
        JPanel chartCard = new JPanel(
                new MigLayout(
                        "fill, insets 15",
                        "[grow]",
                        "[]10[grow]"
                )
        );

        chartCard.setBackground(CARD);
        chartCard.setBorder(
                BorderFactory.createLineBorder(
                        new Color(45, 60, 90)
                )
        );

        JLabel chartTitle = new JLabel(
                "Monthly Revenue Performance"
        );
        chartTitle.setFont(
                new Font("Arial", Font.BOLD, 16)
        );
        chartTitle.setForeground(TEXT);

        chartContainer = new JPanel(
                new BorderLayout()
        );
        chartContainer.setBackground(CARD);

        chartCard.add(chartTitle, "wrap");
        chartCard.add(chartContainer, "grow");

        // Best-selling products
        JPanel tableCard = new JPanel(
                new MigLayout(
                        "fill, insets 15",
                        "[grow]",
                        "[]10[grow]"
                )
        );

        tableCard.setBackground(CARD);
        tableCard.setBorder(
                BorderFactory.createLineBorder(
                        new Color(45, 60, 90)
                )
        );

        JLabel tableTitle = new JLabel(
                "Best-Selling Products"
        );
        tableTitle.setFont(
                new Font("Arial", Font.BOLD, 16)
        );
        tableTitle.setForeground(TEXT);

        tableModel = new DefaultTableModel(
                new String[]{
                        "Product",
                        "Quantity",
                        "Revenue"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(
                    int row, int column
            ) {
                return false;
            }
        };

        bestSellingTable = new JTable(tableModel);
        bestSellingTable.setRowHeight(35);
        bestSellingTable.setBackground(CARD);
        bestSellingTable.setForeground(TEXT);
        bestSellingTable.setGridColor(
                new Color(45, 60, 90)
        );
        bestSellingTable.setSelectionBackground(BLUE);
        bestSellingTable.setSelectionForeground(Color.WHITE);
        bestSellingTable.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        JTableHeader header = bestSellingTable.getTableHeader();
        header.setBackground(
                new Color(35, 52, 82)
        );
        header.setForeground(TEXT);
        header.setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        JScrollPane scrollPane =
                new JScrollPane(bestSellingTable);

        scrollPane.getViewport().setBackground(CARD);
        scrollPane.setBorder(null);

        tableCard.add(tableTitle, "wrap");
        tableCard.add(scrollPane, "grow");

        panel.add(chartCard, "grow");
        panel.add(tableCard, "grow");

        return panel;
    }

    // ================= LOAD REPORT DATA =================

    private void loadReportData() {

        try {

            // 1. Total revenue
            BigDecimal revenue =
                    reportDAO.getTotalRevenue();

            revenueValue.setText(
                    "$" + moneyFormat.format(revenue)
            );

            // 2. Total sales
            salesValue.setText(
                    String.valueOf(
                            reportDAO.getTotalSales()
                    )
            );

            // 3. Total products
            productsValue.setText(
                    String.valueOf(
                            reportDAO.getTotalProducts()
                    )
            );

            // 4. Total customers
            customersValue.setText(
                    String.valueOf(
                            reportDAO.getTotalCustomers()
                    )
            );

            // 5. Monthly chart
            loadMonthlyChart();

            // 6. Best-selling products
            loadBestSellingProducts();

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load reports:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= MONTHLY CHART =================

    private void loadMonthlyChart() throws SQLException {

        Map<String, BigDecimal> monthlySales =
                reportDAO.getMonthlySales();

        DefaultCategoryDataset dataset =
                new DefaultCategoryDataset();

        for (Map.Entry<String, BigDecimal> entry
                : monthlySales.entrySet()) {

            dataset.addValue(
                    entry.getValue(),
                    "Revenue",
                    entry.getKey()
            );
        }

        JFreeChart chart = ChartFactory.createBarChart(
                null,
                "Month",
                "Revenue ($)",
                dataset,
                PlotOrientation.VERTICAL,
                false,
                true,
                false
        );

        chart.setBackgroundPaint(CARD);

        chart.getTitle();

        chart.getCategoryPlot().setBackgroundPaint(
                new Color(20, 33, 58)
        );

        chart.getCategoryPlot().setDomainGridlinePaint(
                new Color(55, 70, 100)
        );

        chart.getCategoryPlot().setRangeGridlinePaint(
                new Color(55, 70, 100)
        );

        chart.getCategoryPlot().getRenderer()
                .setSeriesPaint(0, BLUE);

        chart.getCategoryPlot().getDomainAxis()
                .setTickLabelPaint(TEXT);

        chart.getCategoryPlot().getDomainAxis()
                .setLabelPaint(TEXT);

        chart.getCategoryPlot().getRangeAxis()
                .setTickLabelPaint(TEXT);

        chart.getCategoryPlot().getRangeAxis()
                .setLabelPaint(TEXT);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setBackground(CARD);

        chartContainer.removeAll();
        chartContainer.add(chartPanel, BorderLayout.CENTER);
        chartContainer.revalidate();
        chartContainer.repaint();
    }

    // ================= BEST-SELLING PRODUCTS =================

    private void loadBestSellingProducts() throws SQLException {

        List<Object[]> products =
                reportDAO.getBestSellingProducts();

        tableModel.setRowCount(0);

        for (Object[] product : products) {

            BigDecimal productRevenue =
                    (BigDecimal) product[2];

            tableModel.addRow(new Object[]{
                    product[0],
                    product[1],
                    "$" + moneyFormat.format(productRevenue)
            });
        }
    }
}
