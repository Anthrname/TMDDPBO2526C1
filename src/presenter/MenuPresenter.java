package presenter;

import model.AchievementRepository;
import model.DataAccessException;
import model.PlayerAchievement;
import view.MenuViewContract;

import java.util.List;

/**
 * Presenter handling menu logic, validation, and achievement loading without any java.sql dependency.
 */
public class MenuPresenter {
    private final MenuViewContract view;
    private final AchievementRepository repository;

    public MenuPresenter(MenuViewContract view, AchievementRepository repository) {
        this.view = view;
        this.repository = repository;
    }

    public void loadAchievements() {
        try {
            List<PlayerAchievement> list = repository.getAllAchievements();
            view.displayAchievements(list);
        } catch (DataAccessException e) {
            view.showError("Gagal memuat data dari database: " + e.getMessage());
        }
    }

    public void onPlayClicked(String username) {
        if (username == null || username.trim().isEmpty()) {
            view.showWarning("Username tidak boleh kosong!");
            return;
        }
        try {
            PlayerAchievement player = repository.findOrCreateUser(username.trim());
            view.openGame(player);
        } catch (DataAccessException e) {
            view.showError("Gagal memproses user di database: " + e.getMessage());
        }
    }
}
