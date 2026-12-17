/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package model;

/**
 * Entitas proyektil air yang ditembakkan oleh EcoWarrior ke arah target.
 */
public class WaterProjectile extends GameEntity {
    // Konstruktor proyektil dengan posisi awal, vektor kecepatan (vx, vy), laju, dan ukuran hitbox
    public WaterProjectile(double x, double y, double vx, double vy, double speed, int hitboxSize) {
        super(x, y, speed, hitboxSize);
        this.vx = vx;
        this.vy = vy;
    }
}
