/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package model;

/**
 * Entitas pohon hutan yang dapat berubah status antara SEHAT (HEALTHY), TERBAKAR (BURNING), dan HANGUS (CHARRED).
 */
public class ForestTree extends GameEntity {
    // Status kondisi pohon di peta
    public enum TreeState {
        HEALTHY,
        BURNING,
        CHARRED
    }

    // Variasi visual pohon, status saat ini, waktu mulai terbakar, dan tahap animasi api
    private final int variant;
    private TreeState state = TreeState.HEALTHY;
    private long burnStartedAtMs = 0L;
    private int burnStage = 0;

    // Konstruktor pohon hutan
    public ForestTree(double x, double y, int hitboxSize, int variant) {
        super(x, y, 0.0, hitboxSize);
        this.variant = variant;
    }

    public int getVariant() {
        return variant;
    }

    public TreeState getState() {
        return state;
    }

    public int getBurnStage() {
        return burnStage;
    }

    // Membakar pohon jika masih dalam kondisi sehat
    public void ignite(long nowMs) {
        if (this.state == TreeState.HEALTHY) {
            this.state = TreeState.BURNING;
            this.burnStartedAtMs = nowMs;
            this.burnStage = 0;
        }
    }

    // Memadamkan api pada pohon dan mengembalikannya ke kondisi sehat
    public void extinguish() {
        if (this.state == TreeState.BURNING) {
            this.state = TreeState.HEALTHY;
            this.burnStartedAtMs = 0L;
            this.burnStage = 0;
        }
    }

    // Memperbarui tahap kebakaran pohon seiring waktu hingga menjadi hangus
    public void updateBurnProgress(long nowMs) {
        if (this.state != TreeState.BURNING) {
            return;
        }
        long elapsed = nowMs - burnStartedAtMs;
        if (elapsed >= 16000L) {
            this.state = TreeState.CHARRED;
            this.burnStage = 3;
        } else if (elapsed >= 10000L) {
            this.burnStage = 3;
        } else if (elapsed >= 6000L) {
            this.burnStage = 2;
        } else if (elapsed >= 2500L) {
            this.burnStage = 1;
        } else {
            this.burnStage = 0;
        }
    }
}
