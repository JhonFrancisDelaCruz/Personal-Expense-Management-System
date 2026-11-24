package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;


public class DatabaseConnection {

    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());

    // XAMPP MySQL Connection Settings
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DB_NAME = "personal_expense_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // JDBC Connection URL
    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME 
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";

    // Driver class
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private static volatile boolean initialized = false;

    static {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.WARNING, "MySQL JDBC Driver (com.mysql.cj.jdbc.Driver) not found in classpath. "
                    + "Please ensure mysql-connector-j.jar is added to the Libraries in NetBeans.", e);
        }
    }

    private DatabaseConnection() {
        // Prevent instantiation
    }

    /**
     * Gets an active connection to the MySQL database.
     * Automatically ensures the required tables and default categories exist.
     * @return Connection object
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
        if (!initialized) {
            initializeDatabaseTables(conn);
        }
        return conn;
    }

    /**
     * Automatically creates 'categories' and 'transactions' tables if they don't exist yet,
     * and seeds initial default categories.
     */
    private static synchronized void initializeDatabaseTables(Connection conn) {
        if (initialized) {
            return;
        }

        try (Statement stmt = conn.createStatement()) {
            // 1. Create categories table
            stmt.execute("CREATE TABLE IF NOT EXISTS categories ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "category_name VARCHAR(50) NOT NULL, "
                    + "type ENUM('Income','Expense') NOT NULL, "
                    + "UNIQUE KEY uq_category (category_name, type)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // 2. Create transactions table
            stmt.execute("CREATE TABLE IF NOT EXISTS transactions ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "description VARCHAR(100) NOT NULL, "
                    + "amount DECIMAL(12,2) NOT NULL, "
                    + "type ENUM('Income','Expense') NOT NULL, "
                    + "category_id INT NOT NULL, "
                    + "transaction_date DATE NOT NULL, "
                    + "CONSTRAINT fk_transaction_category "
                    + "FOREIGN KEY (category_id) REFERENCES categories(id) "
                    + "ON DELETE RESTRICT"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            // 3. Seed default categories
            stmt.execute("INSERT IGNORE INTO categories (id, category_name, type) VALUES "
                    + "(1, 'Food', 'Expense'), "
                    + "(2, 'Transportation', 'Expense'), "
                    + "(3, 'Education', 'Expense'), "
                    + "(4, 'Shopping', 'Expense'), "
                    + "(5, 'Bills', 'Expense'), "
                    + "(6, 'Entertainment', 'Expense'), "
                    + "(7, 'Other Expense', 'Expense'), "
                    + "(8, 'Salary', 'Income'), "
                    + "(9, 'Allowance', 'Income'), "
                    + "(10, 'Freelance', 'Income'), "
                    + "(11, 'Other Income', 'Income')");

            initialized = true;
            LOGGER.info("Database tables and categories verified/initialized successfully.");
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Auto-initialization notice: " + e.getMessage());
        }
    }

    /**
     * Tests whether the database is accessible.
     * @return true if connected successfully, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Database connection test failed: " + e.getMessage());
            return false;
        }
    }

    public static String getHost() {
        return HOST;
    }

    public static String getPort() {
        return PORT;
    }

    public static String getDbName() {
        return DB_NAME;
    }

    public static String getUser() {
        return USER;
    }

    public static String getUrl() {
        return URL;
    }
}
