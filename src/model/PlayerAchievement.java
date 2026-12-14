package model;

/**
 * Represents a player's cumulative achievement record from the tachievement table.
 */
public class PlayerAchievement {
    private final String username;
    private final int destroyer;
    private final int fire;
    private final int achievement;

    public PlayerAchievement(String username, int destroyer, int fire, int achievement) {
        this.username = username;
        this.destroyer = destroyer;
        this.fire = fire;
        this.achievement = achievement;
    }

    public String getUsername() {
        return username;
    }

    public int getDestroyer() {
        return destroyer;
    }

    public int getFire() {
        return fire;
    }

    public int getAchievement() {
        return achievement;
    }
}
