package backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "easykhata";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static Connection connection = null;

    private DatabaseConnection() {}

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                // First connect without DB to create it if it doesn't exist
                Connection tempConn = DriverManager.getConnection(URL, USER, PASSWORD);
                Statement stmt = tempConn.createStatement();
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
                tempConn.close();

                // Now connect to the database
                connection = DriverManager.getConnection(URL + DB_NAME, USER, PASSWORD);
                createTables();
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found! Please add the 'mysql-connector-j' jar to your project libraries.", e);
            }
        }
        return connection;
    }

    private static void createTables() {
        try (Statement stmt = connection.createStatement()) {
            // Customers table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS customers (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "name VARCHAR(100) NOT NULL," +
                    "mobile VARCHAR(20) NOT NULL," +
                    "balance DOUBLE DEFAULT 0" +
                    ")");

            // Users table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "full_name VARCHAR(100) NOT NULL," +
                    "username VARCHAR(50) UNIQUE NOT NULL," +
                    "password VARCHAR(100) NOT NULL" +
                    ")");

            // Transactions table
            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS transactions (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "customer_id INT," +
                    "date VARCHAR(50)," +
                    "note VARCHAR(255)," +
                    "amount DOUBLE," +
                    "balance_after DOUBLE," +
                    "FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE" +
                    ")");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
