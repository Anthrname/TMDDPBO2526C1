/* ==========================================================================
 * GamePanel - 8-Bit Pixel Edition (HUD + chunky rendering)
 * ==========================================================================
 * - Anti-aliasing dimatikan biar bentuknya kasar (crunchy/blok 8-bit).
 * - HUD sekarang pakai PixelFont 8x8 custom (teks mono spacer, tanpa
 *   anti-alias, warna solid) yang khas retro.
 * ==========================================================================
 * @author Najib Nurohman (NIM: 2509653) - Kelas C1 DPBO 2026
 *        (rekompilasi gaya 8-bit)
 * ========================================================================== */

package ecowarrior.view;

import ecowarrior.config.GameConfig;
import ecowarrior.entity.Bunker;
import ecowarrior.entity.Destroyer;
import ecowarrior.entity.EcoWarrior;
import ecowarrior.entity.Fire;
import ecowarrior.entity.GameObject;
import ecowarrior.entity.Particle;
import ecowarrior.entity.WaterProjectile;
import ecowarrior.model.GameState;
import ecowarrior.presenter.GamePresenter;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import javax.swing.JPanel;

/** Kanvas Visual Utama Permainan (GamePanel) - gaya 8-bit. */
public class GamePanel extends JPanel {

    private GameState gameState;
    private int mouseX = -1;
    private int mouseY = -1;
    private BiConsumer<Integer, Integer> mouseClickHandler;
    /** Presenter toko daya (dihubungkan dari GameFrame). */
    private GamePresenter shopPresenter;
    private boolean shopOpen = true;
    private static final int SHOP_W = 344;
    private static final int SHOP_H = 172;
    private static final int SHOP_Y = 106; // Di bawah HUD (y = 8..100) agar tidak tumpang tindih

    public GamePanel() {
        setPreferredSize(new Dimension(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT));
        setBackground(new Color(24, 44, 30));
        setDoubleBuffered(true);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (gameState != null && !gameState.isPaused() && !gameState.isGameOver()) {
                    // Cek klik tombol toggle TOKO [T] di HUD kanan atas
                    int toggleX = getWidth() - 120;
                    int toggleY = 14;
                    if (e.getX() >= toggleX && e.getX() <= toggleX + 98 &&
                            e.getY() >= toggleY && e.getY() <= toggleY + 26) {
                        toggleShop();
                        return;
                    }

                    // Cek klik di dalam panel TOKO DAYA jika sedang terbuka
                    if (shopOpen && shopPresenter != null) {
                        int sx = getWidth() - SHOP_W - 10;
                        int sy = SHOP_Y;

                        // Tutup toko (X)
                        int closeX = sx + SHOP_W - 28;
                        int closeY = sy + 8;
                        if (e.getX() >= closeX && e.getX() <= closeX + 20 &&
                                e.getY() >= closeY && e.getY() <= closeY + 20) {
                            shopOpen = false;
                            return;
                        }
                        // Tombol 1: Nadi Air Kuat
                        int item1Y = sy + 68;
                        if (e.getX() >= sx + 12 && e.getX() <= sx + SHOP_W - 12 &&
                                e.getY() >= item1Y && e.getY() <= item1Y + 32) {
                            shopPresenter.purchaseWaterPower();
                            return;
                        }
                        // Tombol 2: Perisai
                        int item2Y = sy + 112;
                        if (e.getX() >= sx + 12 && e.getX() <= sx + SHOP_W - 12 &&
                                e.getY() >= item2Y && e.getY() <= item2Y + 32) {
                            shopPresenter.purchaseShield();
                            return;
                        }
                    }
                }

                if (mouseClickHandler != null) {
                    mouseClickHandler.accept(e.getX(), e.getY());
                }
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mouseX = e.getX();
                mouseY = e.getY();
            }
        });
    }

    public void setGameState(GameState state) {
        this.gameState = state;
    }

    public void setMouseClickHandler(BiConsumer<Integer, Integer> handler) {
        this.mouseClickHandler = handler;
    }

    /** Setter penyambung untuk presenter toko daya (dipanggil dari GameFrame). */
    public void setShopPresenter(GamePresenter presenter) {
        this.shopPresenter = presenter;
    }

    /** Buka/tutup panel Toko Daya. */
    public void toggleShop() {
        this.shopOpen = !this.shopOpen;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();

        // --- 8-bit: anti-alias MATI (karikatur blok) ---
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
        g2d.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int width = getWidth();
        int height = getHeight();

        // 1. Latar belakang lanskap 8-bit isometrik
        IsometricRenderer.renderFlatTerrain(g2d, width, height);

        if (gameState != null) {
            // 2. Bunker 8-bit (dari IsometricRenderer)
            Bunker bDestroyer = gameState.getBunkerDestroyer();
            if (bDestroyer != null) {
                IsometricRenderer.render3DDestroyerBunker(g2d, bDestroyer.getX(), bDestroyer.getY());
            }
            Bunker bEco = gameState.getBunkerEcoWarrior();
            if (bEco != null) {
                IsometricRenderer.render3DEcoWarriorBunker(g2d, bEco.getX(), bEco.getY());
            }

            // 3. Pencahayaan tanah dari api (dasar pixel)
            List<Fire> fires = gameState.getFires();
            synchronized (fires) {
                for (Fire f : fires) {
                    if (f.isActive()) {
                        g2d.setColor(new Color(255, 120, 0, 45));
                        g2d.fillOval((int) (f.getCenterX() - 22), (int) (f.getCenterY() - 8), 44, 16);
                    }
                }
            }

            // 4. Y-sort + render entitas pixel
            List<GameObject> depthSortedEntities = new ArrayList<>();
            synchronized (fires) {
                for (Fire f : fires) if (f.isActive()) depthSortedEntities.add(f);
            }
            List<Destroyer> destroyers = gameState.getDestroyers();
            synchronized (destroyers) {
                for (Destroyer d : destroyers) if (d.isActive()) depthSortedEntities.add(d);
            }
            List<EcoWarrior> warriors = gameState.getEcoWarriors();
            synchronized (warriors) {
                for (EcoWarrior w : warriors) if (w.isActive()) depthSortedEntities.add(w);
            }
            depthSortedEntities.sort((a, b) -> Double.compare(a.getIsometricDepth(), b.getIsometricDepth()));

            for (GameObject entity : depthSortedEntities) {
                entity.render(g2d);
            }

            // 5. Proyektil air pixel
            List<WaterProjectile> projectiles = gameState.getWaterProjectiles();
            synchronized (projectiles) {
                for (WaterProjectile p : projectiles) {
                    if (p.isActive()) p.render(g2d);
                }
            }

            // 6. Partikel pixel
            List<Particle> particles = gameState.getParticles();
            synchronized (particles) {
                for (Particle pt : particles) {
                    if (pt.isActive()) pt.render(g2d);
                }
            }

            // 7. Retikel bidik 8-bit
            GameObject hoveredTarget = findHoveredTarget();
            IsometricRenderer.render3DTargetReticle(g2d, mouseX, mouseY, hoveredTarget);

            // 8. HUD (pixel font + blok kasar)
            drawHUD(g2d, width);

            // 9. Overlay jeda
            if (gameState.isPaused()) {
                drawPauseOverlay(g2d, width, height);
            }

            // 10. Toko daya (hanya aktif saat main)
            drawShop(g2d, width, height);

        }

        g2d.dispose();
    }

    private GameObject findHoveredTarget() {
        if (gameState == null || mouseX < 0 || mouseY < 0) return null;
        List<Destroyer> destroyers = gameState.getDestroyers();
        synchronized (destroyers) {
            for (Destroyer d : destroyers) {
                if (d.isActive() && d.distanceTo(mouseX, mouseY) < 50) {
                    return d;
                }
            }
        }
        List<Fire> fires = gameState.getFires();
        synchronized (fires) {
            for (Fire f : fires) {
                if (f.isActive() && f.distanceTo(mouseX, mouseY) < 50) {
                    return f;
                }
            }
        }
        return null;
    }

    // ---------- HUD ---
    private void drawHUD(Graphics2D g2d, int w) {
        int hudH = 92;
        // panel HUD kasar (tanpa anti-alias, sudut datar)
        g2d.setColor(new Color(12, 22, 16, 235));
        g2d.fillRect(10, 8, w - 20, hudH);
        g2d.setColor(new Color(46, 204, 113, 170));
        g2d.setStroke(new BasicStroke(3.0f));
        g2d.drawRect(10, 8, w - 20, hudH);

        // kiri: nama pemain + rank
        IsometricRenderer.PixelFont.drawString(g2d, 24, 14, "PEJUANG: " + gameState.getUsername(), Color.WHITE, 15);
        var rank = gameState.getRankTier();
        IsometricRenderer.PixelFont.drawString(g2d, 24, 36, "Rank: " + rank.getDisplayName() + " (x" + rank.getSpeedMultiplier() + ")", rank.getBadgeColor(), 14);

        // tengah: statistik sesi
        int cx = w / 2 - 175;
        IsometricRenderer.PixelFont.drawString(g2d, cx, 14, "Achievement: " + gameState.getTotalAchievementScore(), new Color(241, 196, 15), 15);
        IsometricRenderer.PixelFont.drawString(g2d, cx, 36, "Destroyer: " + gameState.getSessionDestroyer() + "   Fire: " + gameState.getSessionFire(), new Color(255, 110, 100), 14);
        if (gameState.getCombo() > 1) {
            IsometricRenderer.PixelFont.drawString(g2d, cx, 56, "COMBO x" + gameState.getCombo() + "!", new Color(255, 140, 0), 14);
        }

        // kanan: health bar hutan (blok 8-bit)
        int rx = w - 245;
        IsometricRenderer.PixelFont.drawString(g2d, rx, 14, "Hutan: " + (int) gameState.getForestHealth() + "%", Color.WHITE, 15);
        IsometricRenderer.PixelFont.drawString(g2d, rx, 34, "Koin : " + gameState.getCoins(), new Color(241, 196, 15), 14);
        int barW = 190;
        int barH = 14;
        int barX = rx;
        int barY = 58;
        g2d.setColor(new Color(40, 40, 40));
        g2d.fillRect(barX, barY, barW, barH);
        double healthRatio = gameState.getForestHealth() / 100.0;
        Color barColor = (healthRatio > 0.5) ? GameConfig.COLOR_ACCENT_GREEN
                     : (healthRatio > 0.25) ? Color.ORANGE : GameConfig.COLOR_ACCENT_RED;
        g2d.setColor(barColor);
        g2d.fillRect(barX, barY, (int) (barW * healthRatio), barH);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2.0f));
        g2d.drawRect(barX, barY, barW, barH);
        // tolak ukur blok
        g2d.setColor(new Color(70, 70, 70));
        for (int t = 0; t <= barW; t += 20) {
            g2d.fillRect(barX + t, barY, 8, 3);
        }

        // tombol toggle TOKO [T] di kanan atas HUD
        int toggleX = w - 120;
        int toggleY = 14;
        g2d.setColor(shopOpen ? new Color(39, 174, 96) : new Color(45, 70, 55));
        g2d.fillRect(toggleX, toggleY, 98, 26);
        g2d.setColor(new Color(241, 196, 15));
        g2d.setStroke(new BasicStroke(2.0f));
        g2d.drawRect(toggleX, toggleY, 98, 26);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 12));
        g2d.drawString(shopOpen ? "TOKO [T]" : "BUKA [T]", toggleX + 12, toggleY + 17);

        // bawah: panduan bermain (pixel font)
        IsometricRenderer.PixelFont.drawString(g2d, 24, hudH - 16,
                "[SPACE] Save+Menu | [CLICK] Target | [P] Pause | [M] Mute | [T] Toko", new Color(170, 225, 200), 13);
    }

    // ---------- Overlay jeda (8-bit) ----------
    private void drawPauseOverlay(Graphics2D g2d, int w, int h) {
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, 0, w, h);

        // frame kasar pixel
        g2d.setColor(new Color(231, 76, 60));
        g2d.setStroke(new BasicStroke(4.0f));
        g2d.drawRect(340, 220, 420, 200);

        g2d.setColor(new Color(255, 255, 255, 240));
        g2d.setFont(new Font("Monospaced", Font.BOLD, 24));
        String text = "PERMAINAN DIJEDA";
        int tw = g2d.getFontMetrics().stringWidth(text);
        g2d.drawString(text, 550 - tw / 2, 300);

        g2d.setFont(new Font("Monospaced", Font.PLAIN, 16));
        String sub = "Tekan [P] untuk lanjut | [SPACE] ke menu";
        int sw = g2d.getFontMetrics().stringWidth(sub);
        g2d.drawString(sub, 550 - sw / 2, 335);

        // pixel art "||" animasi kecil
        long now = System.nanoTime();
        int blink = (int) ((now / 300_000_000) % 2);
        g2d.setColor(new Color(46, 204, 113, blink * 255));
        g2d.fillRect(560, 280, 40, 4);
    }

    // ---------- Toko daya ----------
    private void drawShop(Graphics2D g2d, int w, int h) {
        if (gameState == null || gameState.isPaused() || gameState.isGameOver() || shopPresenter == null || !shopOpen) return;

        int sx = w - SHOP_W - 10;
        int sy = SHOP_Y;
        int sw = SHOP_W;
        int sh = SHOP_H;

        // latar toko
        g2d.setColor(new Color(18, 28, 22, 225));
        g2d.fillRect(sx, sy, sw, sh);
        g2d.setColor(new Color(46, 204, 113, 170));
        g2d.setStroke(new BasicStroke(2.0f));
        g2d.drawRect(sx, sy, sw, sh);

        // tombol tutup (X)
        int cx = sx + sw - 28;
        int cy = sy + 8;
        g2d.setColor(new Color(231, 76, 60));
        g2d.fillRect(cx, cy, 20, 20);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 13));
        g2d.drawString("X", cx + 6, cy + 15);

        // judul toko
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 15));
        g2d.drawString("TOKO DAYA", sx + 12, sy + 24);

        // saldo koin
        g2d.setColor(new Color(241, 196, 15));
        g2d.setFont(new Font("Monospaced", Font.BOLD, 13));
        g2d.drawString("Koin: " + gameState.getCoins(), sx + 12, sy + 44);

        // pembatas daftar item
        g2d.setColor(new Color(46, 204, 113, 90));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawLine(sx + 12, sy + 54, sx + sw - 12, sy + 54);

        // 1. Nadi Air Kuat
        int item1Y = sy + 68;
        g2d.setColor(new Color(32, 85, 52));
        g2d.fillRect(sx + 12, item1Y, 200, 32);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 12));
        g2d.drawString("1. Nadi Air Kuat (Lv " + gameState.getWaterPowerLevel() + ")", sx + 18, item1Y + 20);
        int buy1X = sx + sw - 120;
        g2d.setColor(new Color(39, 174, 96));
        g2d.fillRect(buy1X, item1Y, 108, 32);
        g2d.setColor(Color.WHITE);
        int cost1 = gameState.getWaterPowerCost(gameState.getWaterPowerLevel());
        if (gameState.getWaterPowerLevel() >= 5) {
            g2d.drawString("Maksimum", buy1X + 18, item1Y + 20);
        } else {
            g2d.drawString("Beli " + cost1 + " koin", buy1X + 8, item1Y + 20);
        }

        // 2. Perisai
        int item2Y = sy + 112;
        g2d.setColor(new Color(30, 72, 105));
        g2d.fillRect(sx + 12, item2Y, 200, 32);
        g2d.setColor(Color.WHITE);
        g2d.drawString("2. Perisai (Lv " + gameState.getShieldLevel() + ")", sx + 18, item2Y + 20);
        int buy2X = sx + sw - 120;
        g2d.setColor(new Color(52, 152, 219));
        g2d.fillRect(buy2X, item2Y, 108, 32);
        g2d.setColor(Color.WHITE);
        int cost2 = gameState.getShieldCost(gameState.getShieldLevel());
        if (gameState.getShieldLevel() >= 5) {
            g2d.drawString("Maksimum", buy2X + 18, item2Y + 20);
        } else {
            g2d.drawString("Beli " + cost2 + " koin", buy2X + 8, item2Y + 20);
        }
    }
}
