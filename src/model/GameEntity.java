/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package model;

/**
 * Kelas induk entitas game yang menyimpan posisi (x, y), kecepatan, status aktif, dan ukuran hitbox.
 */
public abstract class GameEntity {
    // Koordinat posisi dan vektor kecepatan entitas
    protected double x;
    protected double y;
    protected double vx;
    protected double vy;
    // Laju gerak, status aktif di kanvas, dan diameter hitbox lingkaran
    protected double speed;
    protected boolean active;
    protected int hitboxSize;

    // Konstruktor dasar entitas game
    protected GameEntity(double x, double y, double speed, int hitboxSize) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.hitboxSize = hitboxSize;
        this.active = true;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getVx() {
        return vx;
    }

    public void setVx(double vx) {
        this.vx = vx;
    }

    public double getVy() {
        return vy;
    }

    public void setVy(double vy) {
        this.vy = vy;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getHitboxSize() {
        return hitboxSize;
    }

    public void setHitboxSize(int hitboxSize) {
        this.hitboxSize = hitboxSize;
    }

    /**
     * Mengecek apakah titik (px, py) berada di dalam hitbox lingkaran entitas (ditambah toleransi).
     */
    public boolean containsPoint(double px, double py, double extraRadius) {
        double radius = (hitboxSize / 2.0) + extraRadius;
        double dx = px - x;
        double dy = py - y;
        return (dx * dx + dy * dy) <= (radius * radius);
    }

    /**
     * Mengecek tabrakan hitbox lingkaran antara entitas ini dengan entitas lain.
     */
    public boolean intersects(GameEntity other) {
        if (!this.active || !other.active) {
            return false;
        }
        double combinedRadius = (this.hitboxSize + other.hitboxSize) / 2.0;
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return (dx * dx + dy * dy) <= (combinedRadius * combinedRadius);
    }
}
