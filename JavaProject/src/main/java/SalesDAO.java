
import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

public class SalesDAO {

    // COMPLETE SALE: Save order, save items, and reduce stock
    public int completeSale(
            int customerId,
            String paymentMethod,
            List<CartItem> cart
    ) throws SQLException {

        if (cart == null || cart.isEmpty()) {
            throw new SQLException("Shopping cart is empty.");
        }

        if (paymentMethod == null || paymentMethod.isBlank()) {
            throw new SQLException("Please select a payment method.");
        }

        String productSql = """
                SELECT price, stock_quantity
                FROM products
                WHERE product_id = ?
                  AND is_active = TRUE
                FOR UPDATE
                """;

        String orderSql = """
                INSERT INTO orders
                (customer_id, order_date, total_amount,
                 payment_method, order_status)
                VALUES (?, CURRENT_TIMESTAMP, ?, ?, ?)
                """;

        String itemSql = """
                INSERT INTO order_items
                (order_id, product_id, quantity, unit_price, subtotal)
                VALUES (?, ?, ?, ?, ?)
                """;

        String stockSql = """
                UPDATE products
                SET stock_quantity = stock_quantity - ?
                WHERE product_id = ?
                  AND stock_quantity >= ?
                  AND is_active = TRUE
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                BigDecimal total = BigDecimal.ZERO;

                // Calculate total using current database prices
                for (CartItem item : cart) {

                    if (item.getQuantity() <= 0) {
                        throw new SQLException("Invalid product quantity.");
                    }

                    try (PreparedStatement ps =
                                 conn.prepareStatement(productSql)) {

                        ps.setInt(1, item.getProduct().getProductId());

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                        "Product is unavailable."
                                );
                            }

                            int stock = rs.getInt("stock_quantity");

                            if (stock < item.getQuantity()) {
                                throw new SQLException(
                                        "Insufficient stock for: "
                                                + item.getProduct().getProductName()
                                );
                            }

                            BigDecimal price =
                                    rs.getBigDecimal("price");

                            BigDecimal subtotal = price.multiply(
                                    BigDecimal.valueOf(item.getQuantity())
                            );

                            total = total.add(subtotal);
                        }
                    }
                }

                // Create order
                int orderId;

                try (PreparedStatement ps = conn.prepareStatement(
                        orderSql,
                        Statement.RETURN_GENERATED_KEYS
                )) {

                    ps.setInt(1, customerId);
                    ps.setBigDecimal(2, total);
                    ps.setString(3, paymentMethod);
                    ps.setString(4, "Completed");

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Could not generate order ID."
                            );
                        }

                        orderId = keys.getInt(1);
                    }
                }

                // Save order items and reduce stock
                for (CartItem item : cart) {

                    int productId =
                            item.getProduct().getProductId();

                    int quantity = item.getQuantity();

                    BigDecimal price;
                    BigDecimal subtotal;

                    try (PreparedStatement ps =
                                 conn.prepareStatement(productSql)) {

                        ps.setInt(1, productId);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                        "Product is unavailable."
                                );
                            }

                            price = rs.getBigDecimal("price");

                            subtotal = price.multiply(
                                    BigDecimal.valueOf(quantity)
                            );
                        }
                    }

                    // Insert order item
                    try (PreparedStatement ps =
                                 conn.prepareStatement(itemSql)) {

                        ps.setInt(1, orderId);
                        ps.setInt(2, productId);
                        ps.setInt(3, quantity);
                        ps.setBigDecimal(4, price);
                        ps.setBigDecimal(5, subtotal);

                        ps.executeUpdate();
                    }

                    // Reduce stock
                    try (PreparedStatement ps =
                                 conn.prepareStatement(stockSql)) {

                        ps.setInt(1, quantity);
                        ps.setInt(2, productId);
                        ps.setInt(3, quantity);

                        if (ps.executeUpdate() == 0) {
                            throw new SQLException(
                                    "Could not update stock for product ID "
                                            + productId
                            );
                        }
                    }
                }

                // Save everything together
                conn.commit();

                return orderId;

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;

            } finally {

                conn.setAutoCommit(true);
            }
        }
    }
}
