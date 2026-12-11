import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class DatabaseConnection {

    private static final Properties properties = new Properties();

    static {
        try (FileInputStream input = new FileInputStream("db.properties")) {
            properties.load(input);

        } catch (IOException e) {
            throw new ExceptionInInitializerError(
                    "Unable to load database configuration: " + e.getMessage()
            );
        }
    }

    public static Connection getConnection() {

        String url = properties.getProperty("db.url");
        String user = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");

        try {
            Connection connection = DriverManager.getConnection(
                    url, user, password
            );

            System.out.println("Database connected successfully!");
            return connection;

        } catch (SQLException e) {

            System.out.println("Database connection failed!");
            e.printStackTrace();
            return null;
        }
    }
}