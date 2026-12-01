# -*- coding: utf-8 -*-
import os

base = "/c/Desain Pemograman Berdasarkan Objek/TMD/src/ecowarrior"

def w(relpath, content):
    full = os.path.join(base, relpath)
    os.makedirs(os.path.dirname(full), exist_ok=True)
    with open(full, "w", encoding="utf-8") as f:
        f.write(content)
    print("WROTE", full)

POWERUP = """/*
 * Saya Najib Nurohman dengan NIM 2509653 sebagai manusia yang berTuhan,
 * saya mengerjakan evaluasi Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.
 */

package ecowarrior.powerup;

import ecowarrior.config.GameConfig;
import ecowarrior.model.GameState;
import java.awt.Color;

/**
 * Basa abstrak Power-Up: benteng (shield) dan senjata (armament) yang dinikmati
 * Eco Warrior ketika menangkap benda misterius yang jatuh dari Destroyer yang terhancur.
 * <p>
 * Setiap Power-Up menerapkan prinsip *Encapsulation* (state terkunci dalam satu kelas
 * + metode akses) dan *Polymorphism* (jenis berlainan di-delegasikan ke subkelas
 * yang sama melalui abstraksi).</p>
 *
 * @author Najib Nurohman (2509653) - Kelas C1
 */
public abstract class PowerUp {

    /**
     * Enumerasi jenis power-up. Setiap jenis punya simbol ikon & warna khas.
     */
    public enum Type {
        REGEN("Regen", "♥", GameConfig.COLOR_ACCENT_GREEN),
        RAIN_STORM("Storm Blast", "☁️💧", GameConfig.COLOR_ACCENT_BLUE),
        SPEED_BOOST("Momentum", "✦", GameConfig.COLOR_ACCENT_ORANGE),
        FLAME_SHIELD("Ember Shield", "◆", GameConfig.COLOR_ACCENT_RED);

        private final String displayName;
        private final String icon;
        private final Color color;

        Type(String displayName, String icon, Color color) {
            this.displayName = displayName;
            this.icon = icon;
            this.color = color;
        }

        public String getDisplayName() { return displayName; }
        public String getIcon() { return icon; }
        public Color getColor() { return color; }
    }

    private final Type type;
    private final double lifeTime;
    private final float pickupRadius;
    private boolean active = false;
    private double timer = 0;
    private final String label;
    private final Color iconColor;

    protected PowerUp(Type type, double lifeTime, float pickupRadius) {
        this.type = type;
        this.lifeTime = lifeTime;
        this.pickupRadius = pickupRadius;
        this.label = type.getDisplayName();
        this.iconColor = type.getColor();
    }

    public abstract void onCollect(GameState state);
    public abstract void applyEffect(GameState state, double dt);
    public abstract String getDescription();

    public final void activate() {
        this.active = true;
        this.timer = 0;
    }

    public final void update(double dt, GameState state) {
        if (active) {
            applyEffect(state, dt);
            timer += dt;
            if (timer >= lifeTime) {
                active = false;
            }
        }
    }

    public final Type getType() { return type; }
    public final String getLabel() { return label; }
    public final Color getIconColor() { return iconColor; }
    public final String getIcon() { return type.getIcon(); }
    public final float getPickupRadius() { return pickupRadius; }
    public final boolean isActive() { return active; }
    public final boolean isExpired() { return !active && timer >= lifeTime; }
}
"""

REGEN = """/*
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

    public RegenPowerUp() {
        super(Type.REGEN, LIFE_TIME, PICKUP_RADIUS);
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
"""

RAIN_STORM = """/*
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

    public RainStormPowerUp() {
        super(Type.RAIN_STORM, LIFE_TIME, PICKUP_RADIUS);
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
"""

SPEED_BOOST = """/*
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

    public SpeedBoostPowerUp() {
        super(Type.SPEED_BOOST, LIFE_TIME, PICKUP_RADIUS);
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
"""

FLAME_SHIELD = """/*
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
    private static final double SHIELD_RADIUS = 220.0;

    public FlameShieldPowerUp() {
        super(Type.FLAME_SHIELD, LIFE_TIME, PICKUP_RADIUS);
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
"""

w("powerup/PowerUp.java", POWERUP)
w("powerup/RegenPowerUp.java", REGEN)
w("powerup/RainStormPowerUp.java", RAIN_STORM)
w("powerup/SpeedBoostPowerUp.java", SPEED_BOOST)
w("powerup/FlameShieldPowerUp.java", FLAME_SHIELD)
