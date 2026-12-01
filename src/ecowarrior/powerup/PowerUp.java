/*
 * Saya Najib Nurohman dengan NIM 2509653 sebagai manusia yang berTuhan,
 * saya mengerjakan evaluasi Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahaNya maka saya tidak melakukan kecurangan seperti yang telah dispesifikasikan. Aamiin.
 */

package ecowarrior.powerup;

import ecowarrior.config.GameConfig;
import ecowarrior.model.GameState;
import ecowarrior.entity.GameObject;
import java.awt.Color;

/**
 * Basa abstrak Power-Up: benteng (shield) dan senjata (armament) yang dinikmati
 * Eco Warrior ketika menangkap benda misterius yang jatuh dari Destroyer yang terhancur.
 */
public abstract class PowerUp {

    public enum Type {
        REGEN("Regen", "\u2665", GameConfig.COLOR_ACCENT_GREEN),
        RAIN_STORM("Storm Blast", "\u2603\uFE0F\u2761", GameConfig.COLOR_ACCENT_BLUE),
        SPEED_BOOST("Momentum", "\u2726", GameConfig.COLOR_ACCENT_ORANGE),
        FLAME_SHIELD("Ember Shield", "\u25C6", GameConfig.COLOR_ACCENT_RED);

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
    private double x, y;

    /** Status aktif (efek berlaku) / nonaktif (menunggu mundur). */
    private boolean active = false;

    /** Waktu berlalu sejak diaktifkan. */
    private double timer = 0;

    /** Label tampilan untuk HUD badge. */
    private final String label;

    /** Warna ikon untuk badge HUD. */
    private final Color iconColor;

    /**
     * Konstruktor dasar power-up.
     *
     * @param type        jenis power-up
     * @param lifeTime    durasi aktif dalam detik
     * @param pickupRadius radius penangkapan dalam pixel layar
     * @param x           koordinat X posisi di dunia
     * @param y           koordinat Y posisi di dunia
     */
    protected PowerUp(Type type, double lifeTime, float pickupRadius, double x, double y) {
        this.type = type;
        this.lifeTime = lifeTime;
        this.pickupRadius = pickupRadius;
        this.x = x;
        this.y = y;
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
    public final double getX() { return x; }
    public final double getY() { return y; }
    public final boolean isActive() { return active; }
    public final boolean isExpired() { return !active && timer >= lifeTime; }

    /**
     * Menghitung jarak antara power-up ini dan sebuah {@code GameObject} (misalnya Eco Warrior).
     *
     * @param other objek lain untuk dihitung jaraknya
     * @return jarak antara keduanya (pixel)
     */
    public double distanceTo(GameObject other) {
        if (other == null) return Double.MAX_VALUE;
        double dx = x - other.getCenterX();
        double dy = y - other.getCenterY();
        return Math.hypot(dx, dy);
    }
}
