/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package model;

/**
 * Efek visual sementara (cipratan air radial, siraman helikopter, uap pemadaman, atau lingkaran klik).
 */
public class WaterEffect extends GameEntity {
    // Jenis efek visual yang ditampilkan di kanvas
    public enum EffectType {
        RADIAL_SPLASH,
        AERIAL_SPLASH,
        STEAM_PUFF,
        TARGET_RING
    }

    // Tipe efek, waktu pembuatan, dan durasi tampil (ms)
    private final EffectType type;
    private final long createdAtMs;
    private final long durationMs;

    // Konstruktor efek visual air
    public WaterEffect(double x, double y, EffectType type, long durationMs) {
        super(x, y, 0.0, 0);
        this.type = type;
        this.createdAtMs = System.currentTimeMillis();
        this.durationMs = durationMs;
    }

    public EffectType getType() {
        return type;
    }

    // Menghitung progres animasi (0.0 sampai 1.0) berdasarkan waktu berjalan
    public double getProgress(long nowMs) {
        if (durationMs <= 0) {
            return 1.0;
        }
        return Math.max(0.0, Math.min(1.0, (double) (nowMs - createdAtMs) / durationMs));
    }

    // Menonaktifkan efek jika durasinya sudah berakhir
    public void updateLifecycle(long nowMs) {
        if (nowMs - createdAtMs >= durationMs) {
            this.active = false;
        }
    }
}
