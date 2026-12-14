package model;

/**
 * Represents a forest tree on the map that can transition between HEALTHY, BURNING, and CHARRED.
 */
public class ForestTree extends GameEntity {
    public enum TreeState {
        HEALTHY,
        BURNING,
        CHARRED
    }

    private final int variant;
    private TreeState state = TreeState.HEALTHY;
    private long burnStartedAtMs = 0L;
    private int burnStage = 0;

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

    public void ignite(long nowMs) {
        if (this.state == TreeState.HEALTHY) {
            this.state = TreeState.BURNING;
            this.burnStartedAtMs = nowMs;
            this.burnStage = 0;
        }
    }

    public void extinguish() {
        if (this.state == TreeState.BURNING) {
            this.state = TreeState.HEALTHY;
            this.burnStartedAtMs = 0L;
            this.burnStage = 0;
        }
    }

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
