/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package view;

import model.PlayerAchievement;
import java.util.List;

/**
 * Kontrak antarmuka MVP untuk tampilan menu awal (MenuFrame).
 */
public interface MenuViewContract {
    // Menampilkan seluruh data achievement ke tabel menu
    void displayAchievements(List<PlayerAchievement> achievements);

    // Menampilkan dialog peringatan validasi (misal username kosong)
    void showWarning(String message);

    // Menampilkan dialog error jika terjadi kegagalan akses database
    void showError(String message);

    // Membuka layar permainan untuk pemain yang dipilih
    void openGame(PlayerAchievement player);
}
