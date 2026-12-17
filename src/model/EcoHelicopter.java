/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package model;

/**
 * Unit pendukung udara Eco Helicopter yang terbang melintasi peta dan menyiramkan air ke titik api.
 */
public class EcoHelicopter extends GameEntity {
    // Koordinat target terbang, arah hadap, serta timer animasi & jeda siraman air
    private double targetX;
    private double targetY;
    private boolean facingLeft = true;
    private long dumpAnimUntilMs;
    private long lastDumpActionMs;

    // Konstruktor helikopter Eco Warrior
    public EcoHelicopter(double x, double y, double speed, int hitboxSize, double targetX, double targetY) {
        super(x, y, speed, hitboxSize);
        this.targetX = targetX;
        this.targetY = targetY;
        this.lastDumpActionMs = System.currentTimeMillis();
    }

    public double getTargetX() {
        return targetX;
    }

    public double getTargetY() {
        return targetY;
    }

    public void setTargetPosition(double targetX, double targetY) {
        this.targetX = targetX;
        this.targetY = targetY;
    }

    public boolean isFacingLeft() {
        return facingLeft;
    }

    public void setFacingLeft(boolean facingLeft) {
        this.facingLeft = facingLeft;
    }

    // Mengaktifkan animasi menyiram air dari udara selama durasi tertentu
    public void triggerDumpingAnimation(long durationMs) {
        this.dumpAnimUntilMs = System.currentTimeMillis() + durationMs;
    }

    public boolean isDumpingWater() {
        return System.currentTimeMillis() < dumpAnimUntilMs;
    }

    public long getLastDumpActionMs() {
        return lastDumpActionMs;
    }

    public void setLastDumpActionMs(long lastDumpActionMs) {
        this.lastDumpActionMs = lastDumpActionMs;
    }
}
