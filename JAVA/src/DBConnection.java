import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/visitor_db";
    private static final String USER = "root";
    private static final String PASS = "Pavithra@05";

    public static Connection getConnection() {
        try {
            // Load MySQL JDBC driver (only inside Java)
            Class.forName("com.mysql.cj.jdbc.Driver"); 

            // Establish connection
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            System.out.println("JDBC Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.out.println("Connection failed!");
            e.printStackTrace();
        }
        return null;
    }
}
