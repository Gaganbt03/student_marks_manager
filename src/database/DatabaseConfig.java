package database;

/**
 * Centralizes JDBC connection settings.
 * Values can be overridden via JVM system properties or environment variables
 * without recompiling the application.
 */
public final class DatabaseConfig {

  private static final String DEFAULT_URL =
      "jdbc:mysql://localhost:3306/student_result_db"
          + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
  private static final String DEFAULT_USER = "manoj";
  private static final String DEFAULT_PASSWORD = "123";

  private DatabaseConfig() {
  }

  /**
   * @return JDBC URL (env {@code DB_URL} or system property {@code db.url})
   */
  public static String getUrl() {
    return firstNonBlank(
        System.getenv("DB_URL"),
        System.getProperty("db.url"),
        DEFAULT_URL);
  }

  /**
   * @return database username (env {@code DB_USER} or system property {@code db.user})
   */
  public static String getUsername() {
    return firstNonBlank(
        System.getenv("DB_USER"),
        System.getProperty("db.user"),
        DEFAULT_USER);
  }

  /**
   * @return database password (env {@code DB_PASSWORD} or system property {@code db.password})
   */
  public static String getPassword() {
    return firstNonBlank(
        System.getenv("DB_PASSWORD"),
        System.getProperty("db.password"),
        DEFAULT_PASSWORD);
  }

  private static String firstNonBlank(String... values) {
    for (String value : values) {
      if (value != null && !value.isBlank()) {
        return value.trim();
      }
    }
    return "";
  }
}
