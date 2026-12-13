
import java.sql.*;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;

public class AdminDAO {

    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    // Create the first admin account if the table is empty
    public void createDefaultAdminIfEmpty() throws SQLException {

        String checkSQL = "SELECT COUNT(*) FROM admins";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement check = conn.prepareStatement(checkSQL);
             ResultSet rs = check.executeQuery()) {

            if (rs.next() && rs.getInt(1) == 0) {

                String sql = """
                    INSERT INTO admins
                    (username, password_hash, full_name)
                    VALUES (?, ?, ?)
                    """;

                String hashedPassword = hashPassword(
                        "admin123".toCharArray()
                );

                try (PreparedStatement ps =
                             conn.prepareStatement(sql)) {

                    ps.setString(1, "admin");
                    ps.setString(2, hashedPassword);
                    ps.setString(3, "Administrator");

                    ps.executeUpdate();
                }
            }
        }
    }

    // Securely hash a password
    private String hashPassword(char[] password) {

        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password,
                salt,
                ITERATIONS,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256"
                    );

            byte[] hash = factory.generateSecret(spec).getEncoded();

            return "pbkdf2$" + ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(salt)
                    + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new RuntimeException(
                    "Password hashing failed.", e
            );

        } finally {
            spec.clearPassword();
            java.util.Arrays.fill(password, '\0');
        }
    }

    // Verify a password against its stored hash
    private boolean verifyPassword(
            char[] password,
            String storedHash
    ) {

        try {
            String[] parts = storedHash.split("\\$");

            if (parts.length != 4 ||
                    !parts[0].equals("pbkdf2")) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash =
                    Base64.getDecoder().decode(parts[3]);

            PBEKeySpec spec = new PBEKeySpec(
                    password,
                    salt,
                    iterations,
                    expectedHash.length * 8
            );

            try {
                SecretKeyFactory factory =
                        SecretKeyFactory.getInstance(
                                "PBKDF2WithHmacSHA256"
                        );

                byte[] actualHash =
                        factory.generateSecret(spec).getEncoded();

                return java.security.MessageDigest.isEqual(
                        expectedHash,
                        actualHash
                );

            } finally {
                spec.clearPassword();
            }

        } catch (Exception e) {
            return false;

        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }


    public Admin getAdminByUsername(String username) throws SQLException {

        String sql = """
        SELECT admin_id, username, full_name
        FROM admins
        WHERE username = ?
        """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Admin(
                            rs.getInt("admin_id"),
                            rs.getString("username"),
                            rs.getString("full_name")
                    );
                }
            }
        }

        return null;
    }


    // Authenticate admin using MySQL
    public boolean authenticate(
            String username,
            char[] password
    ) throws SQLException {

        String sql = """
            SELECT password_hash
            FROM admins
            WHERE username = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return verifyPassword(
                            password,
                            rs.getString("password_hash")
                    );
                }
            }

        } finally {
            java.util.Arrays.fill(password, '\0');
        }

        return false;
    }

    // Update admin username and full name
    public boolean updateProfile(
            int adminId,
            String username,
            String fullName
    ) throws SQLException {

        String sql = """
            UPDATE admins
            SET username = ?, full_name = ?
            WHERE admin_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, fullName);
            ps.setInt(3, adminId);

            return ps.executeUpdate() > 0;
        }
    }

    // Change admin password after verifying current password
    public boolean changePassword(
            int adminId,
            char[] currentPassword,
            char[] newPassword
    ) throws SQLException {

        String selectSQL = """
            SELECT password_hash
            FROM admins
            WHERE admin_id = ?
            """;

        String storedHash;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(selectSQL)) {

            ps.setInt(1, adminId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    java.util.Arrays.fill(currentPassword, '\0');
                    java.util.Arrays.fill(newPassword, '\0');
                    return false;
                }

                storedHash = rs.getString("password_hash");
            }
        }

        if (!verifyPassword(currentPassword, storedHash)) {
            java.util.Arrays.fill(newPassword, '\0');
            return false;
        }

        if (newPassword.length < 8) {
            java.util.Arrays.fill(newPassword, '\0');
            return false;
        }

        String newHash = hashPassword(newPassword);

        String updateSQL = """
            UPDATE admins
            SET password_hash = ?
            WHERE admin_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(updateSQL)) {

            ps.setString(1, newHash);
            ps.setInt(2, adminId);

            return ps.executeUpdate() > 0;
        }
    }
}
