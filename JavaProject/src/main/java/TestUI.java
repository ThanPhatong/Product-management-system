import net.miginfocom.swing.MigLayout;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
public class TestUI extends JFrame {

    // Dashboard colors
    private final Color BACKGROUND = new Color(13, 23, 48);
    private final Color SIDEBAR = new Color(24, 36, 63);
    private final Color CARD = new Color(25, 39, 68);
    private final Color BLUE = new Color(25, 145, 225);
    private final Color TEXT = new Color(230, 235, 245);
    private final Color MUTED = new Color(145, 160, 185);

    // Page switching
    private final CardLayout cards = new CardLayout();
    private final JPanel pages = new JPanel(cards);

    // Sidebar state
    private final Map<String, JButton> menuButtons = new LinkedHashMap<>();
    private final Map<String, FontAwesomeSolid> menuIcons = new LinkedHashMap<>();
    private JPanel sidebar;

    private Admin loggedInAdmin;

    public TestUI(Admin loggedInAdmin) {
        this.loggedInAdmin = loggedInAdmin;
        setTitle("Product Management Dashboard");
        setSize(1450, 850);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new MigLayout(
                "fill, insets 0, gap 0",
                "[][grow]",
                "[55!][grow]"
        ));

        sidebar = createSidebar();

        // Sidebar (hidemode 3 lets the hamburger button collapse it)
        add(sidebar, "spany 2, growy, w 220!, hidemode 3");

        // Top navigation
        add(createHeader(), "growx, wrap");

        // Pages
        pages.setBackground(BACKGROUND);
        pages.add(createDashboardContent(), "Dashboard");
        pages.add(new ProductManagementPanel(), "Products");
        pages.add(new CategoryManagementPanel(), "Categories");
        pages.add(new CustomerManagementPanel(), "Customers");
        pages.add(new SalesManagementPanel(), "Sales");
        pages.add(new SalesHistoryPanel(), "Sales History");
        pages.add(new ReportPanel(), "Reports");        pages.add(createPlaceholderPage("Calendar"), "Calendar");
        pages.add(new SettingsPanel(loggedInAdmin, this::applyTheme), "Settings");        add(pages, "grow");

        selectPage("Dashboard");
    }

    // =========================================
    // PAGE SWITCHING
    // =========================================

    private void selectPage(String name) {

        cards.show(pages, name);

        for (Map.Entry<String, JButton> entry : menuButtons.entrySet()) {

            boolean selected = entry.getKey().equals(name);
            JButton button = entry.getValue();

            button.setForeground(selected ? BLUE : TEXT);
            button.setBackground(selected ? CARD : SIDEBAR);
            button.setIcon(FontIcon.of(
                    menuIcons.get(entry.getKey()),
                    17,
                    selected ? BLUE : MUTED
            ));
        }
    }

    private JPanel createPlaceholderPage(String name) {

        JPanel page = new JPanel(new MigLayout("fill, insets 22"));
        page.setBackground(BACKGROUND);

        JLabel label = new JLabel(name + " page (put your content here)");
        label.setForeground(TEXT);
        label.setFont(new Font("Arial", Font.BOLD, 22));

        page.add(label, "center");

        return page;
    }

    // =========================================
    // LOGOUT
    // =========================================

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Do you want to log out?",
                "Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            new RoleSelectionFrame().setVisible(true);
            dispose();
        }
    }

    // =========================================
    // SIDEBAR
    // =========================================

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel(
                new MigLayout(
                        "fillx, insets 18 12 18 12",
                        "[grow]",
                        "[]25[]10[]10[]10[]10[]10[]25[]10[]10[]10[]"
                )
        );

        sidebar.setBackground(SIDEBAR);

        JLabel logo = new JLabel("  meki");
        logo.setFont(new Font("Arial", Font.BOLD, 27));
        logo.setForeground(Color.WHITE);

        sidebar.add(logo, "growx, h 45!, wrap");

        addSection(sidebar, "DASHBOARDS");

        sidebar.add(menuButton("Dashboard", FontAwesomeSolid.HOME), "growx, wrap");
        sidebar.add(menuButton("Products", FontAwesomeSolid.CUBE), "growx, wrap");
        sidebar.add(menuButton("Categories", FontAwesomeSolid.TAGS), "growx, wrap");
        sidebar.add(menuButton("Sales", FontAwesomeSolid.SHOPPING_CART), "growx, wrap");

        sidebar.add(menuButton("Sales History", FontAwesomeSolid.HISTORY), "growx, wrap");

        sidebar.add(menuButton("Reports", FontAwesomeSolid.CHART_BAR), "growx, wrap");
        addSection(sidebar, "APPLICATION");

        sidebar.add(menuButton("Calendar", FontAwesomeSolid.CALENDAR), "growx, wrap");
        sidebar.add(menuButton("Customers", FontAwesomeSolid.USERS), "growx, wrap");
        sidebar.add(menuButton("Settings", FontAwesomeSolid.COG), "growx, wrap");

        return sidebar;
    }

    private void addSection(JPanel panel, String name) {

        JLabel label = new JLabel(name);
        label.setForeground(BLUE);
        label.setFont(new Font("Arial", Font.BOLD, 12));

        panel.add(label, "gapbottom 8, wrap");
    }

    private JButton menuButton(String name, FontAwesomeSolid icon) {

        JButton button = new JButton(name);

        button.setIcon(FontIcon.of(icon, 17, MUTED));
        button.setIconTextGap(14);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Arial", Font.PLAIN, 14));

        button.setForeground(TEXT);
        button.setBackground(SIDEBAR);

        button.setBorder(new EmptyBorder(12, 12, 12, 12));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Click: switch page
        button.addActionListener(e -> selectPage(name));

        menuButtons.put(name, button);
        menuIcons.put(name, icon);

        return button;
    }

    // =========================================
    // HEADER
    // =========================================

    private JPanel createHeader() {

        JPanel header = new JPanel(
                new MigLayout(
                        "fill, insets 12 22",
                        "[][grow][]",
                        "[]"
                )
        );

        header.setBackground(SIDEBAR);

        // Hamburger: show / hide sidebar
        JButton menu = new JButton(
                FontIcon.of(FontAwesomeSolid.BARS, 17, BLUE)
        );

        menu.setBackground(CARD);
        menu.setBorder(new EmptyBorder(8, 12, 8, 12));
        menu.setFocusPainted(false);
        menu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        menu.addActionListener(e -> {
            sidebar.setVisible(!sidebar.isVisible());
            getContentPane().revalidate();
            getContentPane().repaint();
        });

        // Search with a real placeholder
        JTextField search = new JTextField();
        search.putClientProperty("JTextField.placeholderText", "Search Here...");
        search.setPreferredSize(new Dimension(260, 34));
        search.addActionListener(e ->
                JOptionPane.showMessageDialog(
                        this,
                        "Searching for: " + search.getText()
                )
        );

        // Bell: now a button so it can be clicked
        JButton notification = new JButton(
                FontIcon.of(FontAwesomeSolid.BELL, 20, BLUE)
        );

        notification.setContentAreaFilled(false);
        notification.setBorder(new EmptyBorder(4, 8, 4, 8));
        notification.setFocusPainted(false);
        notification.setCursor(new Cursor(Cursor.HAND_CURSOR));
        notification.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "No new notifications")
        );

        // Profile: also clickable
        String adminName = loggedInAdmin != null
                ? loggedInAdmin.getFullName()
                : "Admin";

        JButton profile = new JButton(adminName);        profile.setContentAreaFilled(false);
        profile.setBorder(new EmptyBorder(4, 8, 4, 8));
        profile.setFocusPainted(false);
        profile.setForeground(TEXT);
        profile.setFont(new Font("Arial", Font.BOLD, 13));
        profile.setCursor(new Cursor(Cursor.HAND_CURSOR));

        profile.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                    this,
                    "Signed in as: " + adminName,
                    "Admin Profile",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        // Logout
        JButton logout = new JButton(
                "Logout",
                FontIcon.of(FontAwesomeSolid.SIGN_OUT_ALT, 15, Color.WHITE)
        );

        logout.setBackground(new Color(200, 70, 70));
        logout.setForeground(Color.WHITE);
        logout.setFont(new Font("Arial", Font.BOLD, 13));
        logout.setFocusPainted(false);
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> logout());

        header.add(menu);
        header.add(search, "w 260!");
        header.add(notification, "gapright 20");
        header.add(profile);
        header.add(logout, "gapleft 16");

        return header;
    }

    // =========================================
    // MAIN DASHBOARD
    // =========================================

    private JPanel createDashboardContent() {

        JPanel main = new JPanel(
                new MigLayout(
                        "fill, insets 22",
                        "[grow]",
                        "[]20[]20[grow]"
                )
        );

        main.setBackground(BACKGROUND);

        // Breadcrumb
        JLabel title = new JLabel("Dashboard / Ecommerce");
        title.setForeground(TEXT);
        title.setFont(new Font("Arial", Font.BOLD, 18));

        main.add(title, "wrap");

        // Statistic cards
        JPanel statistics = new JPanel(
                new MigLayout(
                        "fillx, insets 0",
                        "[grow][grow][grow][grow]",
                        "[grow]"
                )
        );

        statistics.setOpaque(false);

        statistics.add(
                createStatCard("Total Earnings", "$284,772", "25.7%", BLUE),
                "grow"
        );

        statistics.add(
                createStatCard("Total Sale", "$19,120", "25.7%", new Color(245, 125, 35)),
                "grow"
        );

        statistics.add(
                createStatCard("Total Profit", "$150,041", "20.5%", new Color(65, 190, 105)),
                "grow"
        );

        statistics.add(
                createStatCard("Total Order", "635", "30.00%", BLUE),
                "grow"
        );

        main.add(statistics, "growx, wrap");

        // Chart and product table
        JPanel content = new JPanel(
                new MigLayout(
                        "fill, insets 0",
                        "[grow 2.2][grow 1]",
                        "[grow]"
                )
        );

        content.setOpaque(false);

        content.add(createRevenuePanel(), "grow");
        content.add(createProductPanel(), "grow");

        main.add(content, "grow");

        return main;
    }

    // =========================================
    // STATISTIC CARDS
    // =========================================

    private JPanel createStatCard(
            String title,
            String value,
            String percentage,
            Color progressColor
    ) {

        JPanel card = new JPanel(
                new MigLayout(
                        "fillx, insets 18",
                        "[grow]",
                        "[]12[]12[]5[]"
                )
        );

        card.setBackground(CARD);
        card.setBorder(new EmptyBorder(5, 5, 5, 5));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setForeground(TEXT);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel lblValue = new JLabel(value);
        lblValue.setForeground(Color.WHITE);
        lblValue.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel lblPercentage = new JLabel(percentage + "  ↑");
        lblPercentage.setForeground(progressColor);
        lblPercentage.setFont(new Font("Arial", Font.BOLD, 12));

        JProgressBar progress = new JProgressBar(0, 100);
        progress.setValue(65);
        progress.setForeground(progressColor);
        progress.setBackground(new Color(55, 68, 92));
        progress.setBorderPainted(false);
        progress.setPreferredSize(new Dimension(100, 7));

        JLabel description = new JLabel("This Week Extra " + title);
        description.setForeground(MUTED);
        description.setFont(new Font("Arial", Font.PLAIN, 11));

        card.add(lblTitle, "wrap");
        card.add(lblValue, "split 2");
        card.add(lblPercentage, "gapleft 10, wrap");
        card.add(progress, "growx, h 7!, wrap");
        card.add(description);

        return card;
    }

    // =========================================
    // REVENUE BAR CHART
    // =========================================

    private JPanel createRevenuePanel() {

        JPanel panel = new JPanel(
                new MigLayout(
                        "fill, insets 18",
                        "[grow]",
                        "[]15[grow]"
                )
        );

        panel.setBackground(CARD);

        JLabel title = new JLabel("Overall Revenue");
        title.setForeground(TEXT);
        title.setFont(new Font("Arial", Font.BOLD, 19));

        panel.add(title, "wrap");

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        String[] months = {
                "Jan", "Feb", "Mar", "Apr",
                "May", "Jun", "Jul", "Aug",
                "Sep", "Oct", "Nov", "Dec"
        };

        int[] revenue = {
                40, 50, 70, 80, 65, 50,
                40, 80, 55, 72, 63, 43
        };

        for (int i = 0; i < months.length; i++) {
            dataset.addValue(revenue[i], "Revenue", months[i]);
        }

        JFreeChart chart = ChartFactory.createBarChart(
                null,
                null,
                "Revenue ($)",
                dataset
        );

        chart.setBackgroundPaint(CARD);
        chart.removeLegend();

        CategoryPlot plot = chart.getCategoryPlot();

        plot.setBackgroundPaint(CARD);
        plot.setOutlineVisible(false);

        plot.setDomainGridlinePaint(new Color(45, 60, 88));
        plot.setRangeGridlinePaint(new Color(45, 60, 88));

        plot.getDomainAxis().setLabelPaint(TEXT);
        plot.getDomainAxis().setTickLabelPaint(TEXT);

        plot.getRangeAxis().setLabelPaint(TEXT);
        plot.getRangeAxis().setTickLabelPaint(TEXT);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();

        renderer.setSeriesPaint(0, BLUE);
        renderer.setDrawBarOutline(false);
        renderer.setMaximumBarWidth(0.08);
        renderer.setShadowVisible(false);

        ChartPanel chartPanel = new ChartPanel(chart);

        chartPanel.setBackground(CARD);
        chartPanel.setBorder(null);
        chartPanel.setMouseWheelEnabled(true);

        panel.add(chartPanel, "grow");

        return panel;
    }

    // =========================================
    // TOP SELLING PRODUCTS TABLE
    // =========================================

    private JPanel createProductPanel() {

        JPanel panel = new JPanel(
                new MigLayout(
                        "fill, insets 18",
                        "[grow]",
                        "[]15[grow]"
                )
        );

        panel.setBackground(CARD);

        JLabel title = new JLabel("Top Selling Products");
        title.setForeground(TEXT);
        title.setFont(new Font("Arial", Font.BOLD, 19));

        panel.add(title, "wrap");

        String[] columns = {"Product", "Price", "Stock"};

        Object[][] data = {
                {"Headphones JBL", "$703", "5 sold"},
                {"Smart watch", "$837", "2 sold"},
                {"Sun glasses", "$459", "6 sold"},
                {"Eye shadows", "$423", "5 sold"},
                {"Eyelash", "$902", "10 sold"},
                {"Gold side table", "$390", "2 sold"},
                {"Lawson sofa", "$902", "5 sold"}
        };

        DefaultTableModel model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);

        table.setRowHeight(49);
        table.setBackground(CARD);
        table.setForeground(TEXT);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setGridColor(new Color(43, 59, 88));
        table.setSelectionBackground(new Color(40, 65, 105));
        table.setSelectionForeground(Color.WHITE);
        table.setShowVerticalLines(false);

        JTableHeader tableHeader = table.getTableHeader();

        tableHeader.setBackground(SIDEBAR);
        tableHeader.setForeground(TEXT);
        tableHeader.setFont(new Font("Arial", Font.BOLD, 13));
        tableHeader.setPreferredSize(new Dimension(100, 38));

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(CARD);

        panel.add(scrollPane, "grow");

        return panel;
    }
    private void applyTheme(String theme) {

        try {

            if ("Light".equalsIgnoreCase(theme)) {
                FlatLightLaf.setup();
            } else {
                FlatDarkLaf.setup();
            }

            SwingUtilities.updateComponentTreeUI(this);

            revalidate();
            repaint();

            System.out.println("Theme changed to: " + theme);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to change application theme: " + e.getMessage(),
                    "Theme Error",
                    JOptionPane.ERROR_MESSAGE
            );

        }
    }
}
