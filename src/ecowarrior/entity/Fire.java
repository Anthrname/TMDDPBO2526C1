/* ==========================================================================
 * Fire - 8-Bit Pixel Edition
 * ==========================================================================
 * Titik api menggunakan pixel flame (gelombang kertas kuning-oranye)
 * yang berkilau (flicker), plus ember partikel dan bar ketahanan.
 * ==========================================================================
 * @author Najib Nurohman (NIM: 2509653) - Kelas C1 DPBO 2026
 *        (rekompilasi gaya 8-bit)
 * ========================================================================== */

package ecowarrior.entity;

import ecowarrior.model.GameState;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

/** Titik api yang dihasilkan Destroyer; dapat dipadamkan oleh Eco Warrior. */
public class Fire extends GameObject {
    private double health = 100.0;
    private final double maxHealth = 100.0;
    private double animTime = Math.random() * 10.0;
    private double emberTimer = 0.0;

    public Fire(double x, double y) {
        super(x, y, 38, 46);
    }

    @Override
    public void update(double dt) {
        animTime += dt * 8.0;
        emberTimer += dt;
    }

    public boolean shouldSpawnEmber() {
        if (emberTimer > 0.15) {
            emberTimer = 0;
            return true;
        }
        return false;
    }

    public void extinguish(double damage) {
        this.health -= damage;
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

        // flicker api
        double flicker = Math.sin(animTime) * 3.0;
        int bx = (int) x;
        int by = (int) y;

        // ---- flame pixel (tumpukan segitiga kuning-oranye) ----
        int[] widths = {14, 11, 8, 6, 3};
        Color[] colors = {
            new Color(255, 120, 0),
            new Color(255, 190, 0),
            new Color(255, 230, 90),
            new Color(180, 255, 80),
            new Color(80, 255, 120)
        };
        for (int i = 0; i < widths.length; i++) {
            g2d.setColor(colors[i]);
            int topY = by - i * 7;
            Polygon tri = new Polygon();
            tri.addPoint(bx - widths[i], topY);
            tri.addPoint(bx + widths[i], topY);
            tri.addPoint(bx, topY - 7 - (int) flicker);
            g2d.fill(tri);
        }

        // core biru (inti api)
        g2d.setColor(new Color(0, 200, 255, 170));
        g2d.fillOval(bx - 4, by - 22 + (int) flicker, 8, 8);

        // bayangan + ember
        g2d.setColor(new Color(60, 20, 10, 140));
        g2d.fillOval(bx - 6, by + 4, 12, 6);

        // bar ketahanan api (jika terluka)
        if (health < maxHealth) {
            int barW = 16;
            int barH = 5;
            int barY = by - 14;
            g2d.setColor(new Color(40, 40, 40));
            g2d.fillRect(bx - barW / 2, barY, barW, barH);
            g2d.setColor(new Color(231, 76, 60));
            int currW = (int) ((health / maxHealth) * barW);
            g2d.fillRect(bx - barW / 2, barY, currW, barH);
            g2d.setColor(Color.WHITE);
            g2d.drawRect(bx - barW / 2, barY, barW, barH);
        }
    }
}
