/*
 * Saya Najib Nurohman dengan NIM 2509653 sebagai manusia yang berTuhan,
 * saya mengerjakan evaluasi Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahaNya maka saya tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.
 */

package ecowarrior.powerup;

import ecowarrior.model.GameState;

/**
 * Power-Up Ember Shield: perisai kristal yang melindungi hutan dari api di sekitar.
 * <p>
 * *Polymorphism*: mengurangi besaran kerusakan hutan ({@code FIRE_HEALTH_DECAY_RATE})
 * dalam {@link ecowarrior.presenter.GamePresenter} melalui field {@code fireDamageReduction}
 * milik {@link GameState}.</p>
 *
 * @author Najib Nurohman (2509653) - Kelas C1
 */
public class FlameShieldPowerUp extends PowerUp {

    private static final double LIFE_TIME = 6.0;
    private static final float PICKUP_RADIUS = 38f;
    private static final double DAMAGE_REDUCTION = 0.85;
    private static final int SCORE_BONUS = 200;

    public FlameShieldPowerUp() { this(0, 0); }

    public FlameShieldPowerUp(double x, double y) {
        super(Type.FLAME_SHIELD, LIFE_TIME, PICKUP_RADIUS, x, y);
    }

    @Override
    public void onCollect(GameState state) {
        state.addScore(SCORE_BONUS);
        state.setFireDamageReduction(DAMAGE_REDUCTION);
    }

    @Override
    public void applyEffect(GameState state, double dt) {
        // Efek berjalan: selama aktif, kerusakan api di sekitar berkurang.
    }

    @Override
    public String getDescription() {
        return "Kristal emas: bersihkan api dalam radius 220px dari pejuang selama 6 detik.";
    }
}
