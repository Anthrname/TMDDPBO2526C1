package model;

/**
 * Transient visual effect (radial water splash, aerial bomb splash, steam puff, or click target ring).
 */
public class WaterEffect extends GameEntity {
    public enum EffectType {
        RADIAL_SPLASH,
        AERIAL_SPLASH,
        STEAM_PUFF,
        TARGET_RING
    }

    private final EffectType type;
    private final long createdAtMs;
    private final long durationMs;

    public WaterEffect(double x, double y, EffectType type, long durationMs) {
        super(x, y, 0.0, 0);
        this.type = type;
        this.createdAtMs = System.currentTimeMillis();
        this.durationMs = durationMs;
    }

    public EffectType getType() {
        return type;
    }

    public double getProgress(long nowMs) {
        if (durationMs <= 0) {
            return 1.0;
        }
        return Math.max(0.0, Math.min(1.0, (double) (nowMs - createdAtMs) / durationMs));
    }

    public void updateLifecycle(long nowMs) {
        if (nowMs - createdAtMs >= durationMs) {
            this.active = false;
        }
    }
}
