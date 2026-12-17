/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package model;

/**
 * Entitas unit EcoWarrior yang muncul dari Bunker Eco Warrior (kanan bawah).
 */
public class EcoWarrior extends GameEntity {
    // Koordinat tujuan patroli, timer animasi menembak, dan arah hadap sprite
    private double targetX;
    private double targetY;
    private long shootAnimUntilMs;
    private boolean facingLeft = true;

    // Konstruktor unit EcoWarrior
    public EcoWarrior(double x, double y, double speed, int hitboxSize, double targetX, double targetY) {
        super(x, y, speed, hitboxSize);
        this.targetX = targetX;
        this.targetY = targetY;
    }

    public double getTargetX() {
        return targetX;
    }

    // Mengatur koordinat tujuan patroli berikutnya
    public void setTargetPosition(double targetX, double targetY) {
        this.targetX = targetX;
        this.targetY = targetY;
    }

    public double getTargetY() {
        return targetY;
    }

    public long getShootAnimUntilMs() {
        return shootAnimUntilMs;
    }

    // Mengaktifkan animasi menembak air selama durasi tertentu
    public void triggerShootAnimation(long durationMs) {
        this.shootAnimUntilMs = System.currentTimeMillis() + durationMs;
    }

    // Mengembalikan true jika unit sedang dalam animasi menembak
    public boolean isShooting() {
        return System.currentTimeMillis() < shootAnimUntilMs;
    }

    public boolean isFacingLeft() {
        return facingLeft;
    }

    public void setFacingLeft(boolean facingLeft) {
        this.facingLeft = facingLeft;
    }
}
