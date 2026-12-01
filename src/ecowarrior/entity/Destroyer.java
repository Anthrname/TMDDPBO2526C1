/* ==========================================================================
 * Destroyer - 8-Bit Pixel Edition
 * ==========================================================================
 * Pion perusak hutan menggunakan pixel art kasar: wujud kasar (kotor),
 * berbaju merah, berbajah, bertanduk pedang, asap kecil dari cerobong.
 * Cocok dengan suasana "rekreasi" + sedikit nasionalis.
 * ==========================================================================
 * @author Najib Nurohman (NIM: 2509653) - Kelas C1 DPBO 2026
 *        (rekompilasi gaya 8-bit)
 * ========================================================================== */

package ecowarrior.entity;

import ecowarrior.config.GameConfig;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

/** Pion perusak hutan yang membakar lahan dan menyalakan api. */
public class Destroyer extends GameObject {

    private double health = 100.0;
    private final double maxHealth = 100.0;
    private double fireCooldown = 4.0 + Math.random() * 4.0;
    private double targetMoveX;
    private double targetMoveY;
    private double changeTargetTimer = 0;
    private double slowTimer = 0;
    private boolean wantsToPlantFire = false;

    public Destroyer(double startX, double startY) {
        super(startX, startY, 34, 34);
        pickNewDestination();
    }

    private void pickNewDestination() {
        this.targetMoveX = 80 + Math.random() * (GameConfig.WINDOW_WIDTH - 200);
        this.targetMoveY = 100 + Math.random() * (GameConfig.WINDOW_HEIGHT - 260);
        this.changeTargetTimer = 3.0 + Math.random() * 4.0;
    }

    @Override
    public void update(double dt) {
        changeTargetTimer -= dt;
        if (changeTargetTimer <= 0 || distanceTo(targetMoveX, targetMoveY) < 20) {
            pickNewDestination();
        }

        double angle = Math.atan2(targetMoveY - getCenterY(), targetMoveX - getCenterX());
        double currentSpeed = GameConfig.BASE_DESTROYER_SPEED;

        if (slowTimer > 0) {
            slowTimer -= dt;
            currentSpeed *= 0.55;
        }

        vx = Math.cos(angle) * currentSpeed;
        vy = Math.sin(angle) * currentSpeed;

        x += vx;
        y += vy;

        fireCooldown -= dt;
        if (fireCooldown <= 0) {
            wantsToPlantFire = true;
            fireCooldown = 6.0 + Math.random() * 5.0;
        }
    }

    public boolean consumePlantFireRequest() {
        if (wantsToPlantFire) {
            wantsToPlantFire = false;
            return true;
        }
        return false;
    }

    public void takeDamage(double dmg) {
        this.health -= dmg;
        this.slowTimer = 1.2;
        if (this.health <= 0) {
            this.health = 0;
            this.active = false;
        }
    }

    public double getHealth() {
        return health;
    }

    public double getMaxHealth() {
        return maxHealth;
    }

    @Override
    public void render(Graphics2D g2d) {
        if (!active) return;

        // --- pixel art Destroyer (kotor/cute) ---
        drawDestroyerPixel(g2d, (int) getX(), (int) getY(), (int) width, (int) height);

        // bar darah
        if (health < maxHealth) {
            int barW = 16;
            int barH = 4;
            int barY = (int) (getY() - 10);
            g2d.setColor(new Color(40, 40, 40));
            g2d.fillRect((int) getX() - barW / 2, barY, barW, barH);
            g2d.setColor(new Color(231, 76, 60));
            int currW = (int) ((health / maxHealth) * barW);
            g2d.fillRect((int) getX() - barW / 2, barY, currW, barH);
            g2d.setColor(Color.WHITE);
            g2d.drawRect((int) getX() - barW / 2, barY, barW, barH);
        }
    }

    private void drawDestroyerPixel(Graphics2D g2d, int cx, int cy, int w, int h) {
        // cx, cy = anchor tengah (basis)
        // 1. kaki (tebal, kotor)
        g2d.setColor(new Color(120, 60, 40));
        g2d.fillRect(cx - 10, cy - 2, 8, 4);
        g2d.fillRect(cx + 2, cy - 2, 8, 4);

        // 2. tubuh (kotor, berbaju)
        g2d.setColor(new Color(160, 34, 24));
        g2d.fillRect(cx - 12, cy - 22, 15, 18);
        g2d.setColor(new Color(130, 26, 18));
        g2d.fillRect(cx - 9, cy - 26, 12, 10);

        // 3. lengan/pedang
        g2d.setColor(new Color(120, 55, 35));
        g2d.fillRect(cx - 16, cy - 18, 4, 9);
        g2d.fillRect(cx + 12, cy - 18, 4, 9);

        // 4. kepala kasar
        g2d.setColor(new Color(170, 44, 30));
        g2d.fillOval(cx - 10, cy - 34, 20, 16);
        g2d.setColor(new Color(200, 60, 40));
        g2d.fillOval(cx - 7, cy - 38, 14, 12);

        // 5. mata butti
        g2d.setColor(Color.BLACK);
        g2d.fillOval(cx - 5, cy - 30, 4, 4);
        g2d.fillOval(cx + 3, cy - 30, 4, 4);

        // 6. mulut kotor (apos)
        g2d.setColor(new Color(110, 50, 30));
        g2d.fillRect(cx - 4, cy - 22, 8, 3);

        // 7. cerobong + asap
        g2d.setColor(new Color(90, 45, 30));
        g2d.fillRect(cx - 2, cy - 40, 4, 10);
        g2d.setColor(new Color(120, 130, 140, 160));
        int smoke = (int) (Math.sin(System.nanoTime() * 1e-8 * 3) * 3);
        g2d.fillOval(cx - 10 + smoke, cy - 44 + smoke, 8, 8);
    }
}
