package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * JDBC utility for establishing and closing MySQL database connections.
 * Connection parameters are read from {@link DatabaseConfig} so credentials
 * can be changed without modifying this class.
 */
public final class DatabaseConnection {

  /** MySQL JDBC driver class (Connector/J 8.x). */
  private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";

  /** Prevent instantiation of this utility class. */
  private DatabaseConnection() {
  }

  /**
   * Loads the JDBC driver and returns a new connection to the database.
   *
   * @return active {@link Connection}; caller must close it (try-with-resources recommended)
   * @throws SQLException if the driver cannot be loaded or the connection fails
   */
  public static Connection getConnection() throws SQLException {
    try {
      Class.forName(JDBC_DRIVER);
    } catch (ClassNotFoundException ex) {
      throw new SQLException(
          "MySQL JDBC Driver not found. Add mysql-connector-j to the classpath.", ex);
    }

    return DriverManager.getConnection(
        DatabaseConfig.getUrl(),
        DatabaseConfig.getUsername(),
        DatabaseConfig.getPassword());
  }

  /**
   * Verifies that the application can reach the database.
   *
   * @throws SQLException when the connection cannot be established
   */
  public static void testConnection() throws SQLException {
    try (Connection connection = getConnection()) {
      if (!connection.isValid(3)) {
        throw new SQLException("Database connection is not valid.");
      }
    }
  }

  /**
   * Safely closes a connection, logging secondary errors during cleanup.
   *
   * @param connection connection to close; no-op if null
   */
  public static void closeConnection(Connection connection) {
    if (connection != null) {
      try {
        connection.close();
      } catch (SQLException ex) {
        System.err.println("Warning: failed to close database connection — " + ex.getMessage());
      }
    }
  }
}
