
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // READ: Get all active products or search by product name
    public List<Product> getAllProducts(String keyword)
            throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = """
                SELECT p.product_id, p.product_name,
                       p.category_id, c.category_name,
                       p.price, p.stock_quantity
                FROM products p
                LEFT JOIN categories c
                    ON p.category_id = c.category_id
                WHERE p.is_active = TRUE
                  AND p.product_name LIKE ?
                ORDER BY p.product_id DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String search = keyword == null ? "" : keyword.trim();
            ps.setString(1, "%" + search + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Product p = new Product();

                    p.setProductId(rs.getInt("product_id"));
                    p.setProductName(rs.getString("product_name"));
                    p.setCategoryId(rs.getInt("category_id"));
                    p.setCategoryName(rs.getString("category_name"));
                    p.setPrice(rs.getDouble("price"));
                    p.setStock(rs.getInt("stock_quantity"));

                    products.add(p);
                }
            }
        }

        return products;
    }

    // READ: Get all categories for the category dropdown
    public List<Category> getAllCategories() throws SQLException {

        List<Category> categories = new ArrayList<>();

        String sql = """
                SELECT category_id, category_name
                FROM categories
                ORDER BY category_name
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Category category = new Category(
                        rs.getInt("category_id"),
                        rs.getString("category_name")
                );

                categories.add(category);
            }
        }

        return categories;
    }

    // CREATE: Add a new product
    public boolean addProduct(Product p) throws SQLException {

        String sql = """
                INSERT INTO products
                (product_name, category_id, price, stock_quantity)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getProductName());
            ps.setInt(2, p.getCategoryId());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getStock());

            return ps.executeUpdate() > 0;
        }
    }

    // UPDATE: Edit an existing product
    public boolean updateProduct(Product p) throws SQLException {

        String sql = """
                UPDATE products
                SET product_name = ?,
                    category_id = ?,
                    price = ?,
                    stock_quantity = ?
                WHERE product_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getProductName());
            ps.setInt(2, p.getCategoryId());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getStock());
            ps.setInt(5, p.getProductId());

            return ps.executeUpdate() > 0;
        }
    }

    // DELETE: Soft-delete a product
    public boolean deleteProduct(int productId) throws SQLException {

        String sql = """
                UPDATE products
                SET is_active = FALSE
                WHERE product_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);

            return ps.executeUpdate() > 0;
        }
    }
}
