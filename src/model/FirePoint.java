/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package model;

/**
 * Entitas titik api (FirePoint) yang dihasilkan oleh Destroyer atau ArsonBulldozer di hutan.
 */
public class FirePoint extends GameEntity {
    // Tingkat intensitas/ketahanan api terhadap tembakan air
    private int intensity;

    // Konstruktor titik api
    public FirePoint(double x, double y, int hitboxSize, int intensity) {
        super(x, y, 0.0, hitboxSize);
        this.intensity = intensity;
    }

    // Mengambil nilai intensitas api saat ini
    public int getIntensity() {
        return intensity;
    }

    // Mengurangi intensitas api saat terkena air dan menonaktifkannya jika padam
    public void reduceIntensity(int amount) {
        this.intensity -= amount;
        if (this.intensity <= 0) {
            this.intensity = 0;
            this.active = false;
        }
    }
}
