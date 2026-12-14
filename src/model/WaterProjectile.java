package model;

/**
 * WaterProjectile fired by an EcoWarrior toward a targeted Destroyer or FirePoint.
 */
public class WaterProjectile extends GameEntity {
    public WaterProjectile(double x, double y, double vx, double vy, double speed, int hitboxSize) {
        super(x, y, speed, hitboxSize);
        this.vx = vx;
        this.vy = vy;
    }
}
