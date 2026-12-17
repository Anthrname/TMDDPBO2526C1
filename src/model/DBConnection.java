/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Pengelola koneksi JDBC menuju database MySQL eco_warrior_db.
 */
public final class DBConnection {
    // Konfigurasi default URL, username, dan password database MySQL
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/eco_warrior_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    // Konstruktor private agar kelas utilitas ini tidak dapat diinstansiasi
    private DBConnection() {
    }

    // Memuat driver JDBC MySQL saat kelas pertama kali diakses
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
            // Driver tetap bisa dimuat otomatis lewat SPI jika mysql-connector-j.jar ada di classpath
        }
    }

    // Membuka dan mengembalikan koneksi baru ke database MySQL
    public static Connection getConnection() throws SQLException {
        String url = getConfig("ECO_DB_URL", DEFAULT_URL);
        String user = getConfig("ECO_DB_USER", DEFAULT_USER);
        String password = getConfig("ECO_DB_PASS", DEFAULT_PASSWORD);
        return DriverManager.getConnection(url, user, password);
    }

    // Mengambil konfigurasi dari system property (-D) atau environment variable sebelum memakai nilai default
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
