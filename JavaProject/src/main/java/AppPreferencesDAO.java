
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AppPreferencesDAO {

    // READ: Load application preferences from MySQL
    public AppPreferences getPreferences() throws SQLException {

        String sql = """
                SELECT preference_id, currency, theme,
                       notifications_enabled
                FROM app_preferences
                WHERE preference_id = 1
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {

                return new AppPreferences(
                        rs.getInt("preference_id"),
                        rs.getString("currency"),
                        rs.getString("theme"),
                        rs.getBoolean("notifications_enabled")
                );
            }
        }

        return null;
    }

    // UPDATE: Save application preferences to MySQL
    public boolean updatePreferences(AppPreferences preferences)
            throws SQLException {

        String sql = """
                UPDATE app_preferences
                SET currency = ?,
                    theme = ?,
                    notifications_enabled = ?
                WHERE preference_id = 1
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, preferences.getCurrency());
            stmt.setString(2, preferences.getTheme());
            stmt.setBoolean(3, preferences.isNotificationsEnabled());

            return stmt.executeUpdate() > 0;
        }
    }
}
