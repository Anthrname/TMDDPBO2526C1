/* ==========================================================================
 * WaterProjectile - 8-Bit Pixel Edition
 * ==========================================================================
 * Proyektil air (semprotan/bom) menggunakan pixel air (bentuk tetes
 * / droplet berukuran kecil, dengan efek pantulan di tanah).
 * ==========================================================================
 * @author Najib Nurohman (NIM: 2509653) - Kelas C1 DPBO 2026
 *        (rekompilasi gaya 8-bit)
 * ========================================================================== */

package ecowarrior.entity;

import ecowarrior.config.GameConfig;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

/** Proyektil air yang ditembakkan Eco Warrior ke arah Destroyer atau Api. */
public class WaterProjectile extends GameObject {

    private final double startX;
    private final double startY;
    private final double targetX;
    private final double targetY;
    private final double damage;
    private final boolean splash;
    private final GameObject targetEntity;
    private final int waterPowerLevel;
    private final double splashRadius;
    private double lifeTimer = 0;
    private final double maxLifeTime = 2.0;
    private final double totalDistance;
    private final double maxArcHeight;

    public WaterProjectile(double startX, double startY, double targetX, double targetY,
                           double damage, boolean splash, GameObject targetEntity, int waterPowerLevel) {
        super(startX, startY, 14, 14);
        this.startX = startX;
        this.startY = startY;
        this.targetX = targetX;
        this.targetY = targetY;
        this.damage = damage;
        this.splash = splash;
        this.targetEntity = targetEntity;
        this.waterPowerLevel = waterPowerLevel;

        this.totalDistance = Math.hypot(targetX - startX, targetY - startY);
        this.maxArcHeight = Math.min(120.0, 30.0 + totalDistance * 0.22);
        // Radiasi api naik seiring level nadi air: splash jauh lebih luas
        this.splashRadius = splash ? 100.0 + 40.0 * (waterPowerLevel - 1) : 0.0;
        this.z = 10;

        double angle = Math.atan2(targetY - startY, targetX - startX);
        this.vx = Math.cos(angle) * GameConfig.PROJECTILE_SPEED;
        this.vy = Math.sin(angle) * GameConfig.PROJECTILE_SPEED;
    }

    @Override
    public void update(double dt) {
        x += vx;
        y += vy;
        lifeTimer += dt;

        double distTraveled = Math.hypot(x - startX, y - startY);
        double progress = Math.min(1.0, distTraveled / Math.max(1.0, totalDistance));
        this.z = Math.sin(progress * Math.PI) * maxArcHeight;

        if (lifeTimer >= maxLifeTime) {
            active = false;
        }
        if (distanceTo(targetX, targetY) < 16) {
            active = false;
        }
    }

    public double getDamage() {
        return damage;
    }

    public boolean isSplash() {
        return splash;
    }

    public double getSplashRadius() {
        return splashRadius;
    }

    public GameObject getTargetEntity() {
        return targetEntity;
    }

    @Override
    public void render(Graphics2D g2d) {
        if (!active) return;

        // 1. bayangan proyektil di tanah
        double shadowScale = Math.max(0.4, 1.0 - (z / (maxArcHeight + 1.0)) * 0.5);
        int sw = (int) (width * shadowScale);
        int sh = (int) (height * 0.5 * shadowScale);
        g2d.setColor(new Color(10, 25, 20, 100));
        g2d.fillOval((int) (x + width / 2.0 - sw / 2.0), (int) (y + height / 2.0 - sh / 2.0), sw, sh);

        // 2. droplet air pixel (bentuk tetes kasar)
        int dx = (int) x;
        int dy = (int) y;
        int dw = 6;
        int dh = 8;
        // body tetes
        g2d.setColor(new Color(120, 190, 230));
        g2d.fillOval(dx - dw / 2, dy - dh / 2, dw, dh);
        // highlight tip
        g2d.setColor(new Color(180, 230, 255, 150));
        g2d.fillOval(dx - 1, dy - dh / 2 - 1, 3, 3);
        // shine
        g2d.setColor(new Color(255, 255, 255, 90));
        g2d.fillRect(dx - 1, dy - dh / 2 + 1, 2, 2);

        // 3. jatuh -> geteref (diamond shape) saat dekat tanah
        if (z < 6) {
            g2d.setColor(new Color(70, 140, 190));
            Polygon diamond = new Polygon();
            diamond.addPoint(dx, dy - dh / 2);
            diamond.addPoint(dx + dw / 2, dy);
            diamond.addPoint(dx, dy + dh / 2);
            diamond.addPoint(dx - dw / 2, dy);
            g2d.fill(diamond);
        }
    }
}
