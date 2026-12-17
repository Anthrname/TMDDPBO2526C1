/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository JDBC untuk membaca dan memperbarui data pemain pada tabel tachievement.
 */
public class AchievementRepository {

    // Mengambil seluruh data achievement pemain diurutkan dari skor tertinggi
    public List<PlayerAchievement> getAllAchievements() {
        String sql = "SELECT username, destroyer, fire, achievement FROM tachievement ORDER BY achievement DESC, username ASC";
        List<PlayerAchievement> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                results.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load achievements from database.", e);
        }
        return results;
    }

    /**
     * Mencari pemain berdasarkan username atau membuat baris baru bernilai 0 jika belum terdaftar.
     * Hanya dipanggil saat tombol Play diklik.
     */
    public PlayerAchievement findOrCreateUser(String username) {
        String trimmed = username.trim();
        try {
            PlayerAchievement existing = findByUsername(trimmed);
            if (existing != null) {
                return existing;
            }

            String insertSql = "INSERT INTO tachievement (username, destroyer, fire, achievement) VALUES (?, 0, 0, 0)";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(insertSql)) {
                stmt.setString(1, trimmed);
                stmt.executeUpdate();
            }
            return new PlayerAchievement(trimmed, 0, 0, 0);
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find or create user: " + trimmed, e);
        }
    }

    /**
     * Menambahkan (akumulasi) perolehan sesi baru ke total statistik lama di tabel tachievement.
     */
    public void updateAccumulatedStats(String username, int addedDestroyer, int addedFire, int addedAchievement) {
        String sql = "UPDATE tachievement "
                + "SET destroyer = destroyer + ?, fire = fire + ?, achievement = achievement + ? "
                + "WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, addedDestroyer);
            stmt.setInt(2, addedFire);
            stmt.setInt(3, addedAchievement);
            stmt.setString(4, username.trim());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update stats for user: " + username, e);
        }
    }

    // Mencari satu baris pemain berdasarkan username secara persis
    private PlayerAchievement findByUsername(String username) throws SQLException {
        String selectSql = "SELECT username, destroyer, fire, achievement FROM tachievement WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(selectSql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    // Memetakan satu baris ResultSet menjadi objek PlayerAchievement
    private PlayerAchievement mapRow(ResultSet rs) throws SQLException {
        return new PlayerAchievement(
                rs.getString("username"),
                rs.getInt("destroyer"),
                rs.getInt("fire"),
                rs.getInt("achievement")
        );
    }
}
