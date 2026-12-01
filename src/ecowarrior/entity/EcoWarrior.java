/* ==========================================================================
 * EcoWarrior - 8-Bit Pixel Edition (cute & relaxed)
 * ==========================================================================
 * Pion pejuang lingkungan menggunakan pixel art kasar (blok-blok 8x8)
 * yang ceria: kepala bundar, topi berdaun, mata dua buttitik, senyum,
 * lengan, dan kaki. Semua digambar lewat blok-blok fillRect, tanpa
 * sprite image maupun anti-aliasing.
 * ==========================================================================
 * @author Najib Nurohman (NIM: 2509653) - Kelas C1 DPBO 2026
 *        (rekompilasi gaya 8-bit)
 * ========================================================================== */

package ecowarrior.entity;

import ecowarrior.config.GameConfig;
import ecowarrior.model.RankTier;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

/** Pion pembela lingkungan yang memadamkan api dan menghentikan Destroyer. */
public class EcoWarrior extends GameObject {

    private GameObject targetEntity = null;
    private double manualTargetX = -1;
    private double manualTargetY = -1;

    private double shootCooldown = 0;
    private double patrolTimer = 0;
    private double patrolTargetX;
    private double patrolTargetY;

    private final RankTier rankTier;
    private double aimingAngle = 0;
    private double speedMultiplier = 0;
    private int waterPowerLevel = 1; // Kontribusi permanent: level nadi air

    public EcoWarrior(double startX, double startY, RankTier rankTier) {
        super(startX, startY, 34, 34);
        this.rankTier = rankTier;
        pickPatrolPoint();
    }

    private void pickPatrolPoint() {
        this.patrolTargetX = 200 + Math.random() * (GameConfig.WINDOW_WIDTH - 300);
        this.patrolTargetY = 120 + Math.random() * (GameConfig.WINDOW_HEIGHT - 280);
        this.patrolTimer = 4.0 + Math.random() * 3.0;
    }

    public void assignTarget(GameObject target) {
        this.targetEntity = target;
        this.manualTargetX = -1;
        this.manualTargetY = -1;
    }

    public void assignMoveTarget(double tx, double ty) {
        this.targetEntity = null;
        this.manualTargetX = tx;
        this.manualTargetY = ty;
    }

    @Override
    public void update(double dt) {
        if (shootCooldown > 0) {
            shootCooldown -= dt;
        }
        if (targetEntity != null && (!targetEntity.isActive())) {
            targetEntity = null;
        }

        double destX, destY;
        boolean hasActiveMission = false;

        if (targetEntity != null) {
            destX = targetEntity.getCenterX();
            destY = targetEntity.getCenterY();
            hasActiveMission = true;
            aimingAngle = Math.atan2(destY - getCenterY(), destX - getCenterX());
        } else if (manualTargetX >= 0 && manualTargetY >= 0) {
            destX = manualTargetX;
            destY = manualTargetY;
            hasActiveMission = true;
            aimingAngle = Math.atan2(destY - getCenterY(), destX - getCenterX());
            if (distanceTo(manualTargetX, manualTargetY) < 15) {
                manualTargetX = -1;
                manualTargetY = -1;
            }
        } else {
            patrolTimer -= dt;
            if (patrolTimer <= 0 || distanceTo(patrolTargetX, patrolTargetY) < 20) {
                pickPatrolPoint();
            }
            destX = patrolTargetX;
            destY = patrolTargetY;
            aimingAngle = Math.atan2(destY - getCenterY(), destX - getCenterX());
        }

        double dist = distanceTo(destX, destY);
        double speed = GameConfig.BASE_WARRIOR_SPEED * rankTier.getSpeedMultiplier() * (1.0 + speedMultiplier);

        if (hasActiveMission && targetEntity != null && dist <= GameConfig.WARRIOR_ATTACK_RANGE * 0.7) {
            speed *= 0.2;
        }

        double angle = Math.atan2(destY - getCenterY(), destX - getCenterX());
        vx = Math.cos(angle) * speed;
        vy = Math.sin(angle) * speed;

        x += vx;
        y += vy;
    }

    public WaterProjectile attemptShootWater() {
        if (targetEntity == null || !targetEntity.isActive()) {
            return null;
        }
        double dist = distanceTo(targetEntity);
        if (dist <= GameConfig.WARRIOR_ATTACK_RANGE && shootCooldown <= 0) {
            shootCooldown = 0.55;
            // Power-up Air Kuat: radiasi air bertambah seiring level permanent
            double damage = 35.0 * rankTier.getExtinguishMultiplier() * (1.0 + 0.35 * (waterPowerLevel - 1));
            boolean splash = rankTier.isSplashUnlocked();
            return new WaterProjectile(
                    getCenterX(), getCenterY(),
                    targetEntity.getCenterX(), targetEntity.getCenterY(),
                    damage, splash, targetEntity, waterPowerLevel
            );
        }
        return null;
    }

    public GameObject getTargetEntity() {
        return targetEntity;
    }

    public RankTier getRankTier() {
        return rankTier;
    }

    public void setWaterPowerLevel(int waterPowerLevel) {
        this.waterPowerLevel = waterPowerLevel;
    }

    public void setSpeedMultiplier(double m) {
        this.speedMultiplier = m;
    }

    @Override
    public void render(Graphics2D g2d) {
        if (!active) return;

        // --- pixel art Eco Warrior (cute) ---
        drawEcoWarriorPixel(g2d, (int) getX(), (int) getY(), (int) width, (int) height);

        // garis laser penargetan
        if (targetEntity != null && targetEntity.isActive()) {
            g2d.setColor(new Color(52, 152, 219, 130));
            g2d.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{6f, 6f}, 0f));
            g2d.drawLine((int) getCenterX(), (int) getCenterY(),
                    (int) targetEntity.getCenterX(), (int) targetEntity.getCenterY());
        }

        // badge daun rank di atas kepala
        if (rankTier != null) {
            g2d.setColor(rankTier.getBadgeColor());
            g2d.fillOval((int) (getX() + width / 2.0 - 4), (int) (getY() - 6), 8, 8);
        }

        // badge power-up
        if (speedMultiplier > 0) {
            g2d.setColor(new Color(255, 170, 0, 150));
            g2d.fillOval((int) (getX() + width / 2.0 - 8), (int) (getY() - 14), 16, 16);
            g2d.setColor(Color.WHITE);
            g2d.setFont(new java.awt.Font("Monospaced", java.awt.Font.BOLD, 10));
            g2d.drawString("+", (int) (getX() + width / 2.0 - 4), (int) (getY() - 4));
        }
    }

    // ---------- pixel art helpers (cute 8-bit) ----------
    private void drawEcoWarriorPixel(Graphics2D g2d, int cx, int cy, int w, int h) {
        // cx, cy = anchor tengah (basis/tungkai karakter)
        // 1. kaki (blok kecil)
        g2d.setColor(new Color(76, 170, 88));
        g2d.fillRect(cx - 9, cy - 2, 7, 4);
        g2d.fillRect(cx + 2, cy - 2, 7, 4);

        // 2. tubuh (blob hijau yang gemuk)
        g2d.setColor(new Color(86, 200, 100));
        g2d.fillRect(cx - 11, cy - 20, 12, 16);
        g2d.fillRect(cx - 5, cy - 26, 10, 10);
        g2d.setColor(new Color(70, 170, 80));
        g2d.fillRect(cx - 3, cy - 28, 6, 8);

        // 3. lengan
        g2d.setColor(new Color(86, 200, 100));
        g2d.fillRect(cx - 15, cy - 16, 5, 7);
        g2d.fillRect(cx + 11, cy - 16, 5, 7);

        // 4. kepal (kepala bundar)
        g2d.setColor(new Color(110, 210, 120));
        g2d.fillOval(cx - 11, cy - 32, 22, 18);
        g2d.setColor(new Color(130, 220, 140));
        g2d.fillOval(cx - 8, cy - 36, 16, 14);

        // 5. mata (dua buttitik ceria)
        g2d.setColor(Color.BLACK);
        g2d.fillOval(cx - 5, cy - 30, 3, 3);
        g2d.fillOval(cx + 4, cy - 30, 3, 3);

        // 6. senyum
        g2d.drawArc(cx - 7, cy - 24, 14, 5, 20, 20);

        // 7. anteni (daun) untuk kebaikan
        g2d.setColor(new Color(46, 204, 113));
        g2d.fillRect(cx - 1, cy - 38, 2, 7);
        g2d.fillRect(cx + 1, cy - 38, 2, 7);
        g2d.setColor(new Color(130, 220, 140));
        g2d.fillOval(cx - 1, cy - 40, 4, 4);
        g2d.fillOval(cx + 2, cy - 40, 4, 4);

        // 8. daun kecil tajuk
        g2d.setColor(new Color(46, 204, 113));
        g2d.fillOval(cx - 3, cy - 40, 5, 5);
    }
}
