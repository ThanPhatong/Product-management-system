
import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseTest {

    public static void main(String[] args) {

        System.out.println("Connecting to meki_db...");

        try (Connection conn =
                     DatabaseConnection.getConnection()) {

            if (conn != null && !conn.isClosed()) {

                System.out.println(
                        "SUCCESS! MySQL connected."
                );

                System.out.println(
                        "Database: " +
                                conn.getCatalog()
                );
            }

        } catch (SQLException e) {

            System.out.println(
                    "FAILED! Could not connect to MySQL."
            );

            e.printStackTrace();
        }
    }
}
