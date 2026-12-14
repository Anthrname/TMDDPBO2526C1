package model;

/**
 * FirePoint hazard created by Destroyer units on the forest/land.
 */
public class FirePoint extends GameEntity {
    private int intensity;

    public FirePoint(double x, double y, int hitboxSize, int intensity) {
        super(x, y, 0.0, hitboxSize);
        this.intensity = intensity;
    }

    public int getIntensity() {
        return intensity;
    }

    public void reduceIntensity(int amount) {
        this.intensity -= amount;
        if (this.intensity <= 0) {
            this.intensity = 0;
            this.active = false;
        }
    }
}
