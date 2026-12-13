
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalesHistoryDAO {

    // GET ALL SALES
    public List<Sale> getAllSales(String keyword)
            throws SQLException {

        List<Sale> sales = new ArrayList<>();

        String sql = """
                SELECT
                    o.order_id,
                    COALESCE(c.full_name, 'Walk-in Customer') AS customer_name,
                    o.order_date,
                    o.total_amount,
                    o.payment_method,
                    o.order_status
                FROM orders o
                LEFT JOIN customers c
                    ON o.customer_id = c.customer_id
                WHERE CAST(o.order_id AS CHAR) LIKE ?
                   OR c.full_name LIKE ?
                ORDER BY o.order_date DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String search = "%" + keyword + "%";

            ps.setString(1, search);
            ps.setString(2, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Sale sale = new Sale(
                            rs.getInt("order_id"),
                            rs.getString("customer_name"),
                            rs.getTimestamp("order_date"),
                            rs.getBigDecimal("total_amount"),
                            rs.getString("payment_method"),
                            rs.getString("order_status")
                    );

                    sales.add(sale);
                }
            }
        }

        return sales;
    }

    // GET SALE DETAILS
    public List<String[]> getSaleDetails(int orderId)
            throws SQLException {

        List<String[]> details = new ArrayList<>();

        String sql = """
                SELECT
                    p.product_name,
                    oi.quantity,
                    oi.unit_price,
                    oi.subtotal
                FROM order_items oi
                LEFT JOIN products p
                    ON oi.product_id = p.product_id
                WHERE oi.order_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    details.add(new String[]{
                            rs.getString("product_name") == null
                                    ? "Deleted Product"
                                    : rs.getString("product_name"),

                            String.valueOf(rs.getInt("quantity")),

                            rs.getBigDecimal("unit_price").toString(),

                            rs.getBigDecimal("subtotal").toString()
                    });
                }
            }
        }

        return details;
    }
}
