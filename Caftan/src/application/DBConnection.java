package application;
import java.sql.*;
public class DBConnection {
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/caftan_royal", "root", "");
    }
}
