package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages JDBC connections to the MySQL eco_warrior_db database.
 */
public final class DBConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/eco_warrior_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private DBConnection() {
    }

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
            // Driver may still be auto-loaded via SPI if mysql-connector-j.jar is on the classpath.
        }
    }

    public static Connection getConnection() throws SQLException {
        String url = getConfig("ECO_DB_URL", DEFAULT_URL);
        String user = getConfig("ECO_DB_USER", DEFAULT_USER);
        String password = getConfig("ECO_DB_PASS", DEFAULT_PASSWORD);
        return DriverManager.getConnection(url, user, password);
    }

    private static String getConfig(String key, String fallback) {
        String prop = System.getProperty(key);
        if (prop != null && !prop.isEmpty()) {
            return prop;
        }
        String env = System.getenv(key);
        if (env != null && !env.isEmpty()) {
            return env;
        }
        return fallback;
    }
}
