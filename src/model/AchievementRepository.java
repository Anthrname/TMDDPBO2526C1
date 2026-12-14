package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for reading and updating player records in the tachievement table.
 */
public class AchievementRepository {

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
     * Fetches an existing player by username or inserts a new row initialized to 0.
     * Should only be invoked when the Play action is triggered.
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
     * Accumulates session gains onto the player's existing totals in tachievement.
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

    private PlayerAchievement mapRow(ResultSet rs) throws SQLException {
        return new PlayerAchievement(
                rs.getString("username"),
                rs.getInt("destroyer"),
                rs.getInt("fire"),
                rs.getInt("achievement")
        );
    }
}
