package model;

/**
 * Destroyer unit spawned from the bottom-left Destroyer Bunker that moves into the forest and ignites fires.
 */
public class Destroyer extends GameEntity {
    private int health;
    private long lastFireSpawnMs;
    private double targetX;
    private double targetY;
    private boolean facingLeft;
    private long throwAnimUntilMs;
    private long hitAnimUntilMs;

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

    public void triggerThrowAnimation(long durationMs) {
        this.throwAnimUntilMs = System.currentTimeMillis() + durationMs;
    }

    public boolean isThrowingFire() {
        return System.currentTimeMillis() < throwAnimUntilMs;
    }

    public void triggerHitAnimation(long durationMs) {
        this.hitAnimUntilMs = System.currentTimeMillis() + durationMs;
    }

    public boolean isHit() {
        return System.currentTimeMillis() < hitAnimUntilMs;
    }

    public int getHealth() {
        return health;
    }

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
