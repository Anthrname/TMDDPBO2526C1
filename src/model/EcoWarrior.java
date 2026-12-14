package model;

/**
 * EcoWarrior unit spawned from the bottom-right Eco Warrior Bunker.
 */
public class EcoWarrior extends GameEntity {
    private double targetX;
    private double targetY;
    private long shootAnimUntilMs;
    private boolean facingLeft = true;

    public EcoWarrior(double x, double y, double speed, int hitboxSize, double targetX, double targetY) {
        super(x, y, speed, hitboxSize);
        this.targetX = targetX;
        this.targetY = targetY;
    }

    public double getTargetX() {
        return targetX;
    }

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

    public void triggerShootAnimation(long durationMs) {
        this.shootAnimUntilMs = System.currentTimeMillis() + durationMs;
    }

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
