
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    // READ: Get all categories
    public List<Category> getAllCategories() throws SQLException {

        List<Category> categories = new ArrayList<>();

        String sql = """
                SELECT category_id, category_name, description
                FROM categories
                ORDER BY category_id
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                categories.add(new Category(
                        rs.getInt("category_id"),
                        rs.getString("category_name"),
                        rs.getString("description")
                ));
            }
        }

        return categories;
    }

    // CREATE: Add category
    public boolean addCategory(Category category) throws SQLException {

        String sql = """
                INSERT INTO categories (category_name, description)
                VALUES (?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, category.getCategoryName());
            ps.setString(2, category.getDescription());

            return ps.executeUpdate() > 0;
        }
    }

    // UPDATE: Edit category
    public boolean updateCategory(Category category) throws SQLException {

        String sql = """
                UPDATE categories
                SET category_name = ?, description = ?
                WHERE category_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, category.getCategoryName());
            ps.setString(2, category.getDescription());
            ps.setInt(3, category.getCategoryId());

            return ps.executeUpdate() > 0;
        }
    }

    // DELETE: Prevent deleting categories assigned to products
    public boolean deleteCategory(int categoryId) throws SQLException {

        String checkSql = """
                SELECT COUNT(*)
                FROM products
                WHERE category_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkPs = conn.prepareStatement(checkSql)) {

            checkPs.setInt(1, categoryId);

            try (ResultSet rs = checkPs.executeQuery()) {

                if (rs.next() && rs.getInt(1) > 0) {
                    return false;
                }
            }
        }

        String deleteSql = """
                DELETE FROM categories
                WHERE category_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement deletePs = conn.prepareStatement(deleteSql)) {

            deletePs.setInt(1, categoryId);

            return deletePs.executeUpdate() > 0;
        }
    }
}
