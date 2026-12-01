package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Central place for JDBC configuration. Credentials are never embedded in source. */
public final class DBConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/smart_canteen?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8&serverTimezone=UTC";

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = getEnvOrDefault("CANTEEN_DB_URL", DEFAULT_URL);
        String user = System.getenv("CANTEEN_DB_USER");
        String password = System.getenv("CANTEEN_DB_PASSWORD");

        if (user == null || user.trim().length() == 0 || password == null || password.length() == 0) {
            throw new SQLException("Database credentials are missing. Launch with scripts\\run.bat or set CANTEEN_DB_USER and CANTEEN_DB_PASSWORD.");
        }

        loadDriver();
        return DriverManager.getConnection(url, user, password);
    }

    /** Supports modern Connector/J and the older 5.1.x driver class. */
    private static void loadDriver() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return;
        } catch (ClassNotFoundException modernDriverMissing) {
            try {
                Class.forName("com.mysql.jdbc.Driver");
                return;
            } catch (ClassNotFoundException legacyDriverMissing) {
                legacyDriverMissing.addSuppressed(modernDriverMissing);
                throw new SQLException(
                        "MySQL Connector/J driver not found. Copy mysql-connector-j-*.jar into JAVA\\lib, then run scripts\\run.bat.",
                        legacyDriverMissing);
            }
        }
    }

    private static String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.trim().length() == 0 ? defaultValue : value.trim();
    }
}
