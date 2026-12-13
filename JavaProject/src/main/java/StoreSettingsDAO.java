
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StoreSettingsDAO {

    // READ: Get store information from MySQL
    public StoreSettings getStoreSettings() throws SQLException {

        String sql = """
                SELECT setting_id, store_name, phone, email, address
                FROM store_settings
                WHERE setting_id = 1
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return new StoreSettings(
                        rs.getInt("setting_id"),
                        rs.getString("store_name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address")
                );
            }
        }

        return null;
    }

    // UPDATE: Save store information to MySQL
    public boolean updateStoreSettings(StoreSettings settings)
            throws SQLException {

        String sql = """
                UPDATE store_settings
                SET store_name = ?,
                    phone = ?,
                    email = ?,
                    address = ?
                WHERE setting_id = 1
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, settings.getStoreName());
            stmt.setString(2, settings.getPhone());
            stmt.setString(3, settings.getEmail());
            stmt.setString(4, settings.getAddress());

            return stmt.executeUpdate() > 0;
        }
    }
}
