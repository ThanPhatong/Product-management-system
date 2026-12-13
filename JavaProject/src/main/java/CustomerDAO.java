
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    // READ: Get all customers or search by name
    public List<Customer> getAllCustomers(String keyword)
            throws SQLException {

        List<Customer> customers = new ArrayList<>();

        String sql = """
                SELECT customer_id, full_name, phone, email, address
                FROM customers
                WHERE full_name LIKE ?
                ORDER BY customer_id DESC
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String search = keyword == null ? "" : keyword.trim();
            ps.setString(1, "%" + search + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Customer customer = new Customer(
                            rs.getInt("customer_id"),
                            rs.getString("full_name"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            rs.getString("address")
                    );

                    customers.add(customer);
                }
            }
        }

        return customers;
    }

    // CREATE: Add customer
    public boolean addCustomer(Customer customer)
            throws SQLException {

        String sql = """
                INSERT INTO customers
                (full_name, phone, email, address)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getAddress());

            return ps.executeUpdate() > 0;
        }
    }

    // UPDATE: Edit customer
    public boolean updateCustomer(Customer customer)
            throws SQLException {

        String sql = """
                UPDATE customers
                SET full_name = ?,
                    phone = ?,
                    email = ?,
                    address = ?
                WHERE customer_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, customer.getFullName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getAddress());
            ps.setInt(5, customer.getCustomerId());

            return ps.executeUpdate() > 0;
        }
    }

    // DELETE: Prevent deleting customers with existing orders
    public boolean deleteCustomer(int customerId)
            throws SQLException {

        String checkSql = """
                SELECT COUNT(*)
                FROM orders
                WHERE customer_id = ?
                """;

        String deleteSql = """
                DELETE FROM customers
                WHERE customer_id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection()) {

            try (PreparedStatement check =
                         conn.prepareStatement(checkSql)) {

                check.setInt(1, customerId);

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {
                        return false;
                    }
                }
            }

            try (PreparedStatement ps =
                         conn.prepareStatement(deleteSql)) {

                ps.setInt(1, customerId);

                return ps.executeUpdate() > 0;
            }
        }
    }
}
