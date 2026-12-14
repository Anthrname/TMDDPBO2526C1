package model;

/**
 * Heavy Arson Bulldozer mini-boss unit from the Destroyer Bunker that plows fire into the forest.
 */
public class ArsonBulldozer extends GameEntity {
    private int health;
    private final int maxHealth;
    private double targetX;
    private double targetY;
    private boolean facingLeft = false;
    private long lastFireSpawnMs;
    private long plowAnimUntilMs;
    private long hitAnimUntilMs;

    public ArsonBulldozer(double x, double y, double speed, int hitboxSize, int health) {
        super(x, y, speed, hitboxSize);
        this.health = health;
        this.maxHealth = health;
        this.lastFireSpawnMs = System.currentTimeMillis();
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void damage(int amount) {
        this.health -= amount;
        if (this.health <= 0) {
            this.health = 0;
            this.active = false;
        }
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

    public long getLastFireSpawnMs() {
        return lastFireSpawnMs;
    }

    public void setLastFireSpawnMs(long lastFireSpawnMs) {
        this.lastFireSpawnMs = lastFireSpawnMs;
    }

    public void triggerPlowAnimation(long durationMs) {
        this.plowAnimUntilMs = System.currentTimeMillis() + durationMs;
    }

    public boolean isPlowingFire() {
        return System.currentTimeMillis() < plowAnimUntilMs;
    }

    public void triggerHitAnimation(long durationMs) {
        this.hitAnimUntilMs = System.currentTimeMillis() + durationMs;
    }

    public boolean isHit() {
        return System.currentTimeMillis() < hitAnimUntilMs;
    }
}
