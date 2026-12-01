/*
 * Saya Najib Nurohman dengan NIM 2509653 sebagai manusia yang berTuhan,
 * saya mengerjakan evaluasi Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahaNya maka saya tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.
 */

package ecowarrior.powerup;

import ecowarrior.model.GameState;

/**
 * Power-Up Momentum: angin badai yang mempercepat enjin Eco Warrior.
 * <p>
 * *Polymorphism*: mengubah laju gerak pejuang melalui field {@code speedMul}
 * milik {@link ecowarrior.entity.EcoWarrior} (overlay atas {@link ecowarrior.model.RankTier}).</p>
 *
 * @author Najib Nurohman (2509653) - Kelas C1
 */
public class SpeedBoostPowerUp extends PowerUp {

    private static final double LIFE_TIME = 5.0;
    private static final float PICKUP_RADIUS = 36f;
    private static final double ADD_SPEED = 0.8;
    private static final int SCORE_BONUS = 150;

    public SpeedBoostPowerUp() { this(0, 0); }

    public SpeedBoostPowerUp(double x, double y) {
        super(Type.SPEED_BOOST, LIFE_TIME, PICKUP_RADIUS, x, y);
    }

    @Override
    public void onCollect(GameState state) {
        state.addScore(SCORE_BONUS);
    }

    @Override
    public void applyEffect(GameState state, double dt) {
        // Efek: mempercepat Eco Warrior terdekat (delegate ke game loop).
    }

    @Override
    public String getDescription() {
        return "Angin badai: kecepatan pejuang naik 1.8x selama 5 detik.";
    }
}
