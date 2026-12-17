/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package view;

import model.ArsonBulldozer;
import model.Destroyer;
import model.EcoHelicopter;
import model.EcoWarrior;
import model.FirePoint;
import model.ForestTree;
import model.WaterEffect;
import model.WaterProjectile;

import java.util.List;

/**
 * Kontrak antarmuka MVP untuk kanvas permainan (GamePanel).
 */
public interface GameViewContract {
    // Memperbarui snapshot seluruh entitas dan HUD lalu memicu repaint kanvas
    void renderGameState(
            List<EcoWarrior> ecoWarriors,
            List<Destroyer> destroyers,
            List<FirePoint> firePoints,
            List<WaterProjectile> projectiles,
            List<ForestTree> forestTrees,
            List<EcoHelicopter> helicopters,
            List<ArsonBulldozer> bulldozers,
            List<WaterEffect> waterEffects,
            int sessionAchievement,
            int sessionDestroyer,
            int sessionFire,
            int totalAchievement,
            int bonusLevel,
            int forestHealthPercent
    );

    // Memutar efek suara tembakan air
    void playWaterShotSfx();

    // Memutar efek suara api berhasil padam
    void playExtinguishSfx();

    // Memutar efek suara saat destroyer atau bulldozer dilumpuhkan
    void playNeutralizeSfx();

    // Menangani transisi akhir permainan (Game Over atau tombol Space) kembali ke menu
    void onGameEnded(boolean isGameOver, int sessionAchievement, int sessionDestroyer, int sessionFire);
}
