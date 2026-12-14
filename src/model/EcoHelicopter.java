package model;

/**
 * Aerial Eco Helicopter support unit that flies over terrain and dumps water on fires.
 */
public class EcoHelicopter extends GameEntity {
    private double targetX;
    private double targetY;
    private boolean facingLeft = true;
    private long dumpAnimUntilMs;
    private long lastDumpActionMs;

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
