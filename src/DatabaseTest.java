import java.sql.Connection;

public class DatabaseTest {
    public static void main(String[] args) {

        Connection connection =
                DatabaseConnection.getConnection();

        if (connection != null) {
            try {
                System.out.println("JDBC connection test passed!");

                System.out.println(
                        "Connected database: " + connection.getCatalog()
                );

            } catch (Exception e) {
                e.printStackTrace();

            } finally {
                try {
                    connection.close();
                    System.out.println("Connection closed.");
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
