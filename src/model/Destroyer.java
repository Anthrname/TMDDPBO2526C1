/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package model;

/**
 * Entitas unit Destroyer yang muncul dari Bunker Destroyer (kiri bawah) untuk membakar hutan.
 */
public class Destroyer extends GameEntity {
    // Nyawa unit, waktu terakhir menyalakan api, koordinat tujuan, arah hadap, dan timer animasi
    private int health;
    private long lastFireSpawnMs;
    private double targetX;
    private double targetY;
    private boolean facingLeft;
    private long throwAnimUntilMs;
    private long hitAnimUntilMs;

    // Konstruktor unit Destroyer
    public Destroyer(double x, double y, double speed, int hitboxSize, int health) {
        super(x, y, speed, hitboxSize);
        this.health = health;
        this.lastFireSpawnMs = System.currentTimeMillis();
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

    // Mengaktifkan animasi melempar obor / menyalakan api
    public void triggerThrowAnimation(long durationMs) {
        this.throwAnimUntilMs = System.currentTimeMillis() + durationMs;
    }

    public boolean isThrowingFire() {
        return System.currentTimeMillis() < throwAnimUntilMs;
    }

    // Mengaktifkan animasi terkena semprotan air
    public void triggerHitAnimation(long durationMs) {
        this.hitAnimUntilMs = System.currentTimeMillis() + durationMs;
    }

    public boolean isHit() {
        return System.currentTimeMillis() < hitAnimUntilMs;
    }

    public int getHealth() {
        return health;
    }

    // Mengurangi HP Destroyer dan menonaktifkannya jika HP habis
    public void damage(int amount) {
        this.health -= amount;
        if (this.health <= 0) {
            this.health = 0;
            this.active = false;
        }
    }

    public long getLastFireSpawnMs() {
        return lastFireSpawnMs;
    }

    public void setLastFireSpawnMs(long lastFireSpawnMs) {
        this.lastFireSpawnMs = lastFireSpawnMs;
    }
}
