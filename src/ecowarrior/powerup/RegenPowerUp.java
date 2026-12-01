/*
 * Saya Najib Nurohman dengan NIM 2509653 sebagai manusia yang berTuhan,
 * saya mengerjakan evaluasi Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahaNya maka saya tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.
 */

package ecowarrior.powerup;

import ecowarrior.model.GameState;

/**
 * Power-Up Regen: air hujan yang menumbuhkan kembali kesehatan hutan.
 * <p>
 * *Polymorphism*: metode {@link #applyEffect(GameState, double)} berbeda
 * implementasi dibanding power-up lain, padahal tonggak kelasnya sama.</p>
 *
 * @author Najib Nurohman (2509653) - Kelas C1
 */
public class RegenPowerUp extends PowerUp {

    private static final double LIFE_TIME = 10.0;
    private static final float PICKUP_RADIUS = 34f;
    private static final int SCORE_BONUS = 75;
    private static final double HEAL_RATE = 2.5;

    public RegenPowerUp() { this(0, 0); }

    public RegenPowerUp(double x, double y) {
        super(Type.REGEN, LIFE_TIME, PICKUP_RADIUS, x, y);
    }

    @Override
    public void onCollect(GameState state) {
        state.addScore(SCORE_BONUS);
    }

    @Override
    public void applyEffect(GameState state, double dt) {
        state.setForestHealth(Math.min(100.0, state.getForestHealth() + HEAL_RATE * dt));
    }

    @Override
    public String getDescription() {
        return "Menyemprotkan air hujan: pulihkan kesehatan hutan selama 10 detik.";
    }
}
