/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package presenter;

import model.AchievementRepository;
import model.DataAccessException;
import model.PlayerAchievement;
import view.MenuViewContract;

import java.util.List;

/**
 * Presenter untuk mengatur logika menu awal, validasi input, dan pemuatan data achievement tanpa dependensi java.sql.
 */
public class MenuPresenter {
    // Referensi kontrak view menu dan repository database
    private final MenuViewContract view;
    private final AchievementRepository repository;

    // Konstruktor MenuPresenter
    public MenuPresenter(MenuViewContract view, AchievementRepository repository) {
        this.view = view;
        this.repository = repository;
    }

    // Memuat seluruh daftar achievement dari repository untuk ditampilkan di tabel menu
    public void loadAchievements() {
        try {
            List<PlayerAchievement> list = repository.getAllAchievements();
            view.displayAchievements(list);
        } catch (DataAccessException e) {
            view.showError("Gagal memuat data dari database: " + e.getMessage());
        }
    }

    // Memvalidasi username saat tombol Play diklik, mencari/membuat user di DB, lalu membuka permainan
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
