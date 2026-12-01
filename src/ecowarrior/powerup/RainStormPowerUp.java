/*
 * Saya Najib Nurohman dengan NIM 2509653 sebagai manusia yang berTuhan,
 * saya mengerjakan evaluasi Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahaNya maka saya tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.
 */

package ecowarrior.powerup;

import ecowarrior.config.GameConfig;
import ecowarrior.model.GameState;
import ecowarrior.entity.Fire;
import java.util.List;

/**
 * Power-Up Storm Blast: badai air kotorak yang memadamkan seluruh api di radius jangkauan.
 * <p>
 * *Polymorphism*: mencerna setiap API dalam koleksi {@code fires} menggunakan
 * pola *Strategy* - algoritma dampak di-delegasikan ke masing-masing objek {@code Fire}.</p>
 *
 * @author Najib Nurohman (2509653) - Kelas C1
 */
public class RainStormPowerUp extends PowerUp {

    private static final double LIFE_TIME = 3.0;
    private static final float PICKUP_RADIUS = 40f;
    private static final double AREA_RADIUS = 300.0;
    private static final int SCORE_BONUS = 320;

    public RainStormPowerUp() { this(0, 0); }

    public RainStormPowerUp(double x, double y) {
        super(Type.RAIN_STORM, LIFE_TIME, PICKUP_RADIUS, x, y);
    }

    @Override
    public void onCollect(GameState state) {
        state.addScore(SCORE_BONUS);
    }

    @Override
    public void applyEffect(GameState state, double dt) {
        List<Fire> fires = state.getFires();
        double heroX = state.getBunkerEcoWarrior().getCenterX();
        double heroY = state.getBunkerEcoWarrior().getCenterY();
        synchronized (fires) {
            for (Fire f : fires) {
                if (!f.isActive()) continue;
                double dist = Math.hypot(heroX - f.getCenterX(), heroY - f.getCenterY());
                if (dist < AREA_RADIUS) {
                    f.extinguish(100.0);
                }
            }
        }
    }

    @Override
    public String getDescription() {
        return "Badai air kocak: padamkan seluruh titik api dalam jangkauan 300px selama 3 detik.";
    }
}
