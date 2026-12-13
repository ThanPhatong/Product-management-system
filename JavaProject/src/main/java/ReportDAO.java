
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportDAO {

    // 1. Get total revenue from completed sales
    public BigDecimal getTotalRevenue() throws SQLException {

        String sql = """
            SELECT COALESCE(SUM(total_amount), 0)
            FROM orders
            WHERE order_status = 'Completed'
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }

        return BigDecimal.ZERO;
    }

    // 2. Get total completed sales
    public int getTotalSales() throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM orders
            WHERE order_status = 'Completed'
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // 3. Get total active products
    public int getTotalProducts() throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM products
            WHERE is_active = TRUE
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // 4. Get total customers
    public int getTotalCustomers() throws SQLException {

        String sql = "SELECT COUNT(*) FROM customers";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // 5. Get best-selling products
    public List<Object[]> getBestSellingProducts() throws SQLException {

        List<Object[]> products = new ArrayList<>();

        String sql = """
            SELECT
                p.product_name,
                SUM(oi.quantity) AS total_quantity,
                SUM(oi.subtotal) AS total_revenue
            FROM order_items oi
            JOIN orders o ON oi.order_id = o.order_id
            JOIN products p ON oi.product_id = p.product_id
            WHERE o.order_status = 'Completed'
            GROUP BY p.product_id, p.product_name
            ORDER BY total_quantity DESC
            LIMIT 5
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(new Object[]{
                        rs.getString("product_name"),
                        rs.getInt("total_quantity"),
                        rs.getBigDecimal("total_revenue")
                });
            }
        }

        return products;
    }

    // 6. Get monthly revenue for the last 6 months
    public Map<String, BigDecimal> getMonthlySales() throws SQLException {

        Map<String, BigDecimal> monthlySales = new LinkedHashMap<>();

        String sql = """
            SELECT
                DATE_FORMAT(order_date, '%b %Y') AS sale_month,
                SUM(total_amount) AS monthly_revenue
            FROM orders
            WHERE order_status = 'Completed'
              AND order_date >= DATE_SUB(
                  CURDATE(), INTERVAL 5 MONTH
              )
            GROUP BY YEAR(order_date), MONTH(order_date), sale_month
            ORDER BY YEAR(order_date), MONTH(order_date)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                monthlySales.put(
                        rs.getString("sale_month"),
                        rs.getBigDecimal("monthly_revenue")
                );
            }
        }

        return monthlySales;
    }
}
