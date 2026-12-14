package view;

import model.PlayerAchievement;
import java.util.List;

/**
 * View contract for the initial menu screen.
 */
public interface MenuViewContract {
    void displayAchievements(List<PlayerAchievement> achievements);

    void showWarning(String message);

    void showError(String message);

    void openGame(PlayerAchievement player);
}
