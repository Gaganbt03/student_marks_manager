package util;

import java.sql.SQLException;

/**
 * Converts low-level {@link SQLException} instances into user-friendly messages
 * suitable for display in the Swing UI.
 */
public final class SqlErrorMessages {

  private static final int MYSQL_DUPLICATE_ENTRY = 1062;
  private static final int MYSQL_UNKNOWN_DATABASE = 1049;
  private static final int MYSQL_ACCESS_DENIED = 1045;
  private static final int MYSQL_CANNOT_CONNECT = 2003;

  private SqlErrorMessages() {
  }

  /**
   * @param ex     caught SQL exception
   * @param action short description of the operation (e.g. "saving", "searching")
   * @return readable error message for JOptionPane
   */
  public static String toUserMessage(SQLException ex, String action) {
    if (ex == null) {
      return "An unknown database error occurred while " + action + ".";
    }

    int errorCode = ex.getErrorCode();
    String sqlState = ex.getSQLState();

    if (errorCode == MYSQL_DUPLICATE_ENTRY || "23000".equals(sqlState)) {
      return "A student with this USN already exists. Use Update to modify the record.";
    }
    if (errorCode == MYSQL_UNKNOWN_DATABASE) {
      return "Database 'student_result_db' was not found. Run sql/schema.sql to create it.";
    }
    if (errorCode == MYSQL_ACCESS_DENIED) {
      return "Database access denied. Check DB_USER and DB_PASSWORD in DatabaseConfig or environment variables.";
    }
    if (errorCode == MYSQL_CANNOT_CONNECT) {
      return "Cannot connect to MySQL. Ensure the MySQL server is running on localhost:3306.";
    }

    String message = ex.getMessage();
    if (message != null && !message.isBlank()) {
      return "Database error while " + action + ": " + message;
    }
    return "Database error while " + action + ".";
  }
}
