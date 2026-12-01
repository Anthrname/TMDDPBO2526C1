/* ==========================================================================







 * IsometricRenderer - 8-Bit Retro Edition







 * ==========================================================================







 * Ganti mesin rendering 3D isometrik mulus dengan lanskap 8-bit pixel-art







 * yang ceria dan santai, tetap menggunakan proyeksi isometrik 2:1 (diamond







 * tiles) agar mempertahankan kedalaman, tapi digambar dengan blok-blok







 * pixel kasar yang mengenalkan wajah game.







 *







 * - Langit: gradien senja + matahari pixel







 * - Tanah: ubin diamond kasar (rumput toska + garis batas tebal)







 * - Jalan: tanah licin berbatu (brown)







 * - Sungai: blok air biru kuno + pantulan







 * - Pohon: pohon pixel (batang + jajar segitiga hijau) + bibit berry







 * - Bunker: bunker pecah (red brick / eco-dome) pola 8-bit







 * - Api: api pixel (gelombang kertas, kokoh) + ember







 * - Retikel: kaca berlian kasar







 * - Font HUD / teks menu: font pixel 8x8 custom (tanpa anti-aliasing)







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

import java.awt.BasicStroke;

import java.awt.Color;

import java.awt.Font;

import java.awt.FontMetrics;

import java.awt.GradientPaint;

import java.awt.Graphics2D;

import java.awt.Polygon;

import java.awt.RenderingHints;

import java.awt.geom.Point2D;

import java.awt.image.BufferedImage;

import java.util.ArrayList;

import java.util.HashMap;

import java.util.List;

import java.util.Map;

/**
 * Mesin Rendering lanskap 8-bit pixel-art (Isometrik 2.5D tetap, tapi kasar).
 */

public class IsometricRenderer {

    // Rasio standar isometrik 2:1 (tetap)

    public static final double TILE_W = 64.0;

    public static final double TILE_H = 32.0;

    public static final double TILE_HALF_W = TILE_W / 2.0;

    public static final double TILE_HALF_H = TILE_H / 2.0;

    // Titik pusat proyeksi di layar

    public static final double ORIGIN_X = GameConfig.WINDOW_WIDTH / 2.0;

    public static final double ORIGIN_Y = 360.0;

    // Proyeksi flat-top-down (tanpa shear / tilt)

    public static final int GRID_SIZE = 18;

    public static final double FLAT_TILE = 40.0;

    public static final int GRID_CENTER = GRID_SIZE / 2; // 9

    private static BufferedImage cachedFlatTerrain;
    private static int cachedTerrainW = -1;
    private static int cachedTerrainH = -1;

    public static Point2D.Double flatWorldToScreen(double wx, double wy, double wz) {

        double sx = ORIGIN_X + (wx - GRID_CENTER) * FLAT_TILE;

        double sy = ORIGIN_Y + (wy - GRID_CENTER) * FLAT_TILE;

        return new Point2D.Double(sx, sy);

    }

    // Palet 64 warna (gaya blok retro) untuk lantai

    private static final Color[] PALETTE_GREEN_TOP = {

            new Color(90, 200, 110), new Color(70, 180, 95), new Color(46, 155, 85),

            new Color(34, 120, 63), new Color(66, 165, 95), new Color(25, 100, 52)

    };

    private static final Color[] PALETTE_GREEN_SHADOW = {

            new Color(30, 80, 45), new Color(40, 115, 68), new Color(20, 60, 35),

            new Color(15, 45, 28), new Color(25, 70, 40), new Color(12, 35, 22)

    };

    private static final Color[] PALETTE_BROWN = {

            new Color(130, 100, 78), new Color(150, 120, 95), new Color(100, 72, 52),

            new Color(170, 135, 105), new Color(75, 52, 35), new Color(90, 65, 44)

    };

    private static final Color[] PALETTE_BLUE = {

            new Color(60, 140, 195), new Color(35, 105, 165), new Color(90, 170, 220),

            new Color(41, 128, 185), new Color(25, 90, 140), new Color(10, 25, 30)

    };

    private static final Color[] PALETTE_SAND = {

            new Color(210, 195, 170), new Color(185, 170, 145), new Color(235, 215, 175),

            new Color(160, 145, 120), new Color(200, 185, 155)

    };

    // Data pohon statis dekorasi hutan 3D (tetap digunakan)

    public static class IsometricTree {

        public double wx, wy, wz;

        public int type; // 0 = Pine, 1 = Oak

        public double scale;

        public IsometricTree(double wx, double wy, double wz, int type, double scale) {

            this.wx = wx;
            this.wy = wy;
            this.wz = wz;

            this.type = type;
            this.scale = scale;

        }

    }

    private static final List<IsometricTree> DECORATIVE_TREES = new ArrayList<>();

    static {

        double[][] treeCoords = {

                { 2.0, 3.0, 0 }, { 3.5, 1.5, 0 }, { 5.0, 4.0, 0 }, { 1.5, 7.0, 0 },

                { 14.0, 2.5, 0 }, { 16.0, 4.0, 0 }, { 13.0, 6.0, 0 }, { 15.5, 8.0, 0 },

                { 4.0, 14.0, 0 }, { 2.5, 12.0, 0 }, { 6.0, 15.0, 0 },

                { 12.0, 13.0, 0 }, { 14.5, 15.0, 0 }, { 16.0, 12.0, 0 },

                { 8.0, 2.0, 0 }, { 10.5, 3.0, 0 }, { 7.5, 16.0, 0 }, { 10.0, 15.5, 0 }

        };

        for (int i = 0; i < treeCoords.length; i++) {

            DECORATIVE_TREES.add(new IsometricTree(

                    treeCoords[i][0], treeCoords[i][1], treeCoords[i][2],

                    i % 2, 0.85 + (i % 3) * 0.15

            ));

        }

    }

    // =====================================================================

    // Helper

    // =====================================================================

    public static Point2D.Double isoToScreen(double wx, double wy, double wz) {

        double sx = ORIGIN_X + (wx - wy) * TILE_HALF_W;

        double sy = ORIGIN_Y + (wx + wy) * TILE_HALF_H - wz;

        return new Point2D.Double(sx, sy);

    }

    public static Point2D.Double screenToIso(double sx, double sy) {

        double dx = sx - ORIGIN_X;

        double dy = sy - ORIGIN_Y;

        double wx = (dx / TILE_HALF_W + dy / TILE_HALF_H) / 2.0;

        double wy = (dy / TILE_HALF_H - dx / TILE_HALF_W) / 2.0;

        return new Point2D.Double(wx, wy);

    }

    // =====================================================================

    // 1. LATAR BELAKANG (8-BIT TERRAIN)

    // =====================================================================

    // =====================================================================

    // 1. LATAR BELAKANG (FLAT 64-BIT TERRAIN, 3D SENSE)

    // =====================================================================

    public static void renderFlatTerrain(Graphics2D g2d, int screenW, int screenH) {
        if (screenW <= 0 || screenH <= 0)
            return;
        if (cachedFlatTerrain == null || cachedTerrainW != screenW || cachedTerrainH != screenH) {
            cachedFlatTerrain = new BufferedImage(screenW, screenH, BufferedImage.TYPE_INT_RGB);
            cachedTerrainW = screenW;
            cachedTerrainH = screenH;
            Graphics2D tg = cachedFlatTerrain.createGraphics();
            tg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            tg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
            renderFlatTerrainToBuffer(tg, screenW, screenH);
            tg.dispose();
        }
        g2d.drawImage(cachedFlatTerrain, 0, 0, null);
    }

    private static void renderFlatTerrainToBuffer(Graphics2D g2d, int screenW, int screenH) {

        GradientPaint sky = new GradientPaint(0, 0, new Color(30, 60, 40),

                0, screenH, new Color(15, 32, 25));

        g2d.setPaint(sky);

        g2d.fillRect(0, 0, screenW, screenH);

        int sunX = 90, sunY = 70;

        int sunR = 22;

        g2d.setColor(new Color(255, 215, 100));

        g2d.fillOval(sunX - sunR, sunY - sunR, sunR * 2, sunR * 2);

        for (int r = sunR; r > 6; r -= 6) {

            g2d.setColor(new Color(255, 200, 80, 60 - r));

            g2d.fillOval(sunX - r, sunY - r, r * 2, r * 2);

        }

        int[][] peaks = {

                { 0, 250, 120, 180, 280, 240, 460, 150, 620, 220, 960, 160 },

                { 60, 230, 180, 190, 300, 220, 500, 170, 680, 200, 900, 180 },

                { 120, 210, 240, 170, 360, 200, 560, 160, 740, 190, 960, 150 },

                { 180, 190, 300, 160, 420, 180, 600, 150, 800, 170, 980, 130 }

        };

        for (int layer = 0; layer < peaks.length; layer++) {

            g2d.setColor(new Color(25, 60, 45, 90 + layer * 12));

            Polygon hill = new Polygon();

            for (int i = 0; i < peaks[layer].length; i += 2) {

                hill.addPoint(peaks[layer][i], peaks[layer][i + 1]);

            }

            g2d.fill(hill);

        }

        int gridSize = GRID_SIZE;

        for (int x = 0; x < gridSize; x++) {

            for (int y = 0; y < gridSize; y++) {

                drawFlatTile(g2d, x, y);

            }

        }

        drawFlatBorder(g2d, screenW, screenH);

        for (IsometricTree tree : DECORATIVE_TREES) {

            renderTree(g2d, tree);

        }

    }

    private static void drawFlatTile(Graphics2D g2d, int tx, int ty) {

        Point2D.Double pTL = flatWorldToScreen(tx, ty, 0);

        Point2D.Double pTR = flatWorldToScreen(tx + 1, ty, 0);

        Point2D.Double pBR = flatWorldToScreen(tx + 1, ty + 1, 0);

        Point2D.Double pBL = flatWorldToScreen(tx, ty + 1, 0);

        boolean isRiver = Math.abs(tx - ty) <= 1 && tx >= 4 && tx <= 14;

        boolean isPath = (tx == 9 || ty == 9) && !isRiver;

        int leftX = (int) pTL.x;

        int rightX = (int) pTR.x;

        int topY = (int) pTL.y;

        int botY = (int) pBR.y;

        int sideW = rightX - leftX;

        int sideH = botY - topY;

        if (isRiver) {

            g2d.setColor(PALETTE_BLUE[2]);

            g2d.fillRect(leftX, topY, sideW, sideH);

            g2d.setColor(PALETTE_BLUE[3]);

            g2d.fillRect(leftX, topY - 2, sideW, 3);

            g2d.setColor(new Color(91, 198, 245, 110));

            g2d.setStroke(new BasicStroke(1.2f));

            int cx = leftX + sideW / 2;

            for (int r = 0; r < 3; r++) {

                g2d.drawLine(cx - 6 - r * 6, topY + 6 + r * 8, cx + 6 + r * 6, topY + 6 + r * 8);

            }

            return;

        }

        if (isPath) {

            g2d.setColor(PALETTE_BROWN[1]);

            g2d.fillRect(leftX, topY, sideW, sideH);

            return;

        }

        Color topC = ((tx + ty) & 1) == 0 ? PALETTE_GREEN_TOP[2] : PALETTE_GREEN_TOP[1];

        Color shadC = ((tx + ty) & 1) == 0 ? PALETTE_GREEN_SHADOW[2] : PALETTE_GREEN_SHADOW[1];

        for (int yy = 0; yy < sideH; yy++) {

            for (int xx = 0; xx < sideW; xx++) {

                if (((tx + ty + xx + yy) & 1) == 0) {

                    g2d.setColor(topC);

                } else {

                    g2d.setColor(shadC);

                }

                g2d.fillRect(leftX + xx, topY + yy, 1, 1);

            }

        }

    }

    private static void drawFlatBorder(Graphics2D g2d, int screenW, int screenH) {

        int gridSize = GRID_SIZE;

        for (int x = 0; x < gridSize; x++) {

            for (int y = 0; y < gridSize; y++) {

                if (x == 0 || x == gridSize - 1 || y == 0 || y == gridSize - 1) {

                    Point2D.Double p1 = flatWorldToScreen(x, y, 0);

                    Point2D.Double p2 = flatWorldToScreen(x + 1, y, 0);

                    Point2D.Double p3 = flatWorldToScreen(x, y + 1, 0);

                    g2d.setColor(PALETTE_SAND[0]);

                    g2d.fillRect((int) p1.x, (int) p1.y, (int) (p2.x - p1.x), (int) (p3.y - p1.y));

                }

            }

        }

        Point2D.Double tl = flatWorldToScreen(0, 0, 0);

        Point2D.Double br = flatWorldToScreen(gridSize, gridSize, 0);

        g2d.setColor(new Color(110, 88, 55));

        g2d.setStroke(new BasicStroke(3.0f));

        g2d.drawLine((int) tl.x, (int) tl.y, (int) br.x, (int) tl.y);

        g2d.drawLine((int) br.x, (int) tl.y, (int) br.x, (int) br.y);

        g2d.drawLine((int) br.x, (int) br.y, (int) tl.x, (int) br.y);

        g2d.drawLine((int) tl.x, (int) br.y, (int) tl.x, (int) tl.y);

    }

    private static void renderTree(Graphics2D g2d, IsometricTree tree) {

        Point2D.Double pos = flatWorldToScreen(tree.wx, tree.wy, tree.wz);

        int bx = (int) pos.x;

        int by = (int) pos.y;

        double s = tree.scale;

        int sw = (int) (24 * s);

        g2d.setColor(new Color(15, 30, 20, 120));

        g2d.fillOval(bx - sw / 2 - 3, by + 6, sw + 6, 6);

        g2d.setColor(new Color(80, 50, 30));

        g2d.fillRect(bx - 2, by + 2, 4, 10);

        g2d.setColor(new Color(70, 42, 26));

        g2d.fillRect(bx - 1, by + 12, 2, 6);

        int[] fw = { (int) (12 * s), (int) (8 * s), (int) (5 * s) };

        int[] off = { 0, 6, 12 };

        Color[] topC = { new Color(46, 150, 85), new Color(39, 130, 74), new Color(34, 112, 63) };

        Color[] botC = { new Color(34, 112, 63), new Color(29, 98, 56), new Color(25, 85, 48) };

        for (int i = 0; i < 3; i++) {

            g2d.setColor(topC[i]);

            g2d.fillRect(bx - fw[i] / 2, by - 14 - off[i], fw[i], (int) (4 * s));

            g2d.setColor(botC[i]);

            g2d.fillRect(bx - fw[i] / 2 + 2, by - 10 - off[i], fw[i] - 4, (int) (4 * s));

        }

        g2d.setColor(new Color(255, 90, 90, 150));

        g2d.fillOval(bx - 10, by - 18, 4, 4);

        g2d.fillOval(bx + 8, by - 20, 4, 4);

        g2d.setColor(new Color(200, 230, 200));

        g2d.fillOval(bx - 7, by - 20, 3, 3);

        g2d.fillOval(bx + 5, by - 20, 3, 3);

        g2d.setColor(new Color(80, 140, 80));

        g2d.fillOval(bx - 5, by - 17, 2, 2);

        g2d.setColor(new Color(80, 140, 80));

        g2d.fillOval(bx + 7, by - 17, 2, 2);

    }

    // =====================================================================

    // 2. BUNKER 8-BIT

    // =====================================================================

    // =====================================================================

    public static void render3DDestroyerBunker(Graphics2D g2d, double screenX, double screenY) {

        int bx = (int) screenX;

        int by = (int) screenY;

        int s = 46;

        // Body batu merah

        g2d.setColor(new Color(160, 34, 24));

        g2d.fillRect(bx, by, s, s);

        // brick line

        g2d.setColor(new Color(130, 26, 18));

        for (int r = 0; r < 3; r++) {

            int rowY = by + 8 + r * 12;

            g2d.drawLine(bx, rowY, bx + s, rowY);

        }

        // door (rumah)

        g2d.setColor(new Color(70, 18, 10));

        g2d.fillRect(bx + s / 2 - 9, by + s / 2 - 3, 18, 16);

        g2d.setColor(Color.WHITE);

        g2d.fillRect(bx + s / 2 - 2, by + s / 2 - 1, 5, 5);

        g2d.fillRect(bx + s / 2 + 1, by + s / 2 - 1, 3, 5);

        // roof hazard stripes

        g2d.setColor(new Color(241, 196, 15));

        g2d.fillRect(bx + 6 - 2, by - 10 + 6, 6, 6);

        g2d.fillRect(bx + 16 - 2, by - 10 + 6, 6, 6);

        g2d.fillRect(bx + 26 - 2, by - 10 + 6, 6, 6);

        g2d.fillRect(bx + 36 - 2, by - 10 + 6, 6, 6);

        // chimney + asap (pulsing)

        double smoke = Math.sin(System.nanoTime() * 1e-8 * 2.5) * 3;

        g2d.setColor(new Color(80, 80, 85));

        g2d.fillRect(bx - 8, by - 16, 5, 12);

        g2d.fillRect(bx + 28, by - 16, 5, 12);

        g2d.setColor(new Color(245, 245, 245, 130));

        g2d.fillOval(bx - 14 + (int) smoke, by - 30 + (int) smoke, 12, 12);

        g2d.fillOval(bx + 16 + (int) smoke, by - 34 + (int) smoke, 10, 10);

        // label text sederhana
        g2d.setFont(new Font("Monospaced", Font.BOLD, 13));
        g2d.setColor(Color.BLACK);
        g2d.drawString("DESTROYER", bx - 12 + 1, by + s + 18 + 1);
        g2d.setColor(new Color(255, 110, 100));
        g2d.drawString("DESTROYER", bx - 12, by + s + 18);

    }

    public static void render3DEcoWarriorBunker(Graphics2D g2d, double screenX, double screenY) {

        int bx = (int) screenX;

        int by = (int) screenY;

        int s = 46;

        // body eco (hijau pudar)

        g2d.setColor(new Color(110, 190, 110));

        g2d.fillRect(bx, by, s, s);

        g2d.setColor(new Color(80, 160, 80));

        for (int r = 0; r < 3; r++) {

            int rowY = by + 6 + r * 13;

            g2d.drawLine(bx, rowY, bx + s, rowY);

        }

        // dome

        g2d.setColor(new Color(140, 220, 140));

        g2d.fillOval(bx - 6, by - 10, s + 12, s + 14);

        // windows (air)

        g2d.setColor(new Color(52, 152, 219, 220));

        g2d.fillOval(bx + 8, by + 8, 10, 10);

        g2d.fillOval(bx + 24, by + 8, 10, 10);

        // solar panels

        g2d.setColor(new Color(26, 188, 156));

        g2d.fillRect(bx + 6, by + 20, 6, 14);

        g2d.fillRect(bx + 20, by + 24, 6, 10);

        // door (daun)

        g2d.setColor(new Color(46, 204, 113));

        g2d.fillRect(bx + 14, by + s / 2 - 2, 8, 8);

        // pulse ring

        double pulse = Math.sin(System.nanoTime() * 1e-9 * 3) * 2;

        g2d.setColor(new Color(255, 255, 255, 110));

        g2d.fillOval(bx - 12 + (int) pulse, by - 16 + (int) pulse, 24, 24);

        g2d.setFont(new Font("Monospaced", Font.BOLD, 13));
        g2d.setColor(Color.BLACK);
        g2d.drawString("ECO WARRIOR", bx - 16 + 1, by + s + 18 + 1);
        g2d.setColor(new Color(80, 235, 140));
        g2d.drawString("ECO WARRIOR", bx - 16, by + s + 18);

    }

    // =====================================================================

    // 3. FIRE 8-BIT (pixel flame)

    // =====================================================================

    public static void render3DFire(Graphics2D g2d, Fire fire) {

        int bx = (int) fire.getCenterX();

        int by = (int) fire.getCenterY();

        double flicker = Math.sin(System.nanoTime() * 1e-9 * 9) * 2;

        // Ember particles already handled by GamePanel; draw flame here

        int[] widths = { 12, 9, 6, 4 };

        Color[] colors = { new Color(255, 120, 0), new Color(255, 170, 0),

                new Color(255, 220, 80), new Color(120, 255, 80) };

        for (int i = 0; i < widths.length; i++) {

            g2d.setColor(colors[i]);

            Polygon tri = new Polygon();

            tri.addPoint(bx - widths[i], by - i * 7);

            tri.addPoint(bx + widths[i], by - i * 7);

            tri.addPoint(bx, by - i * 7 - 7 + (int) (flicker * (i + 1)));

            g2d.fill(tri);

        }

        // blue core

        g2d.setColor(new Color(0, 190, 255, 150));

        g2d.fillOval(bx - 3, by - 18 + (int) flicker, 6, 6);

        // health bar (jika terluka)

        if (fire.getHealth() < fire.getMaxHealth()) {

            int barW = 14;

            int barH = 4;

            int barY = by - 12;

            g2d.setColor(new Color(40, 40, 40));

            g2d.fillRect(bx - barW / 2, barY, barW, barH);

            g2d.setColor(new Color(231, 76, 60));

            int currW = (int) ((fire.getHealth() / fire.getMaxHealth()) * barW);

            g2d.fillRect(bx - barW / 2, barY, currW, barH);

            g2d.setColor(Color.WHITE);

            g2d.drawRect(bx - barW / 2, barY, barW, barH);

        }

    }

    // =====================================================================

    // 4. RETIKEL 8-BIT

    // =====================================================================

    public static void render3DTargetReticle(Graphics2D g2d, int mx, int my, GameObject hoveredTarget) {

        if (mx < 0 || my < 0)
            return;

        int rx = mx;

        int ry = my;

        if (hoveredTarget != null) {

            rx = (int) hoveredTarget.getCenterX();

            ry = (int) hoveredTarget.getCenterY();

        }

        Color col = (hoveredTarget != null) ? new Color(231, 76, 60, 220)

                : new Color(52, 152, 219, 200);

        g2d.setColor(col);

        g2d.setStroke(new BasicStroke(4.0f));

        Polygon diamond = new Polygon();

        diamond.addPoint(rx, ry - 12);

        diamond.addPoint(rx + 12, ry);

        diamond.addPoint(rx, ry + 12);

        diamond.addPoint(rx - 12, ry);

        g2d.draw(diamond);

        g2d.setColor(new Color(255, 255, 255, 220));

        g2d.setStroke(new BasicStroke(4.0f));

        g2d.drawLine(rx - 20, ry, rx - 4, ry);

        g2d.drawLine(rx + 4, ry, rx + 20, ry);

        g2d.drawLine(rx, ry - 20, rx, ry - 4);

        g2d.drawLine(rx, ry + 4, rx, ry + 20);

    }

    // =====================================================================

    // 5. PIXEL FONT HELPERS (HUD / menu)

    // =====================================================================

    /**
     * Font bitmap 8x8 custom yang digambar sebagai grid pixel (tanpa anti-alias).
     */

    public static class PixelFont {

        static final int CW = 8;

        static final int CH = 8;

        private static final Map<Character, byte[]> BITMAPS = new HashMap<>();

        static {

            // charset yang dibutuhkan HUD + judul

            char[] chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 |.,:;!?/\\()+-*=%&$@#'\"~^*"
                    .toCharArray();

            Font f = new Font("Monospaced", Font.PLAIN, 32);

            FontMetrics fm = null;

            BufferedImage dummy = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);

            Graphics2D gDummy = dummy.createGraphics();

            fm = gDummy.getFontMetrics(f);

            gDummy.dispose();

            int W = 64;

            for (char c : chars) {

                BufferedImage img = new BufferedImage(W, W, BufferedImage.TYPE_INT_ARGB);

                Graphics2D g = img.createGraphics();

                g.setFont(f);

                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

                String s = String.valueOf(c);

                int x = (W - fm.stringWidth(s)) / 2;

                int y = (W - fm.getHeight()) / 2;

                g.drawString(s, x, y + fm.getAscent());

                g.dispose();

                // downsampled 64x64 -> 8x8: blok mana pun punya piksel terang => bit 1

                byte[] mask = new byte[8];

                for (int py = 0; py < 8; py++) {

                    int row = 0;

                    for (int px = 0; px < 8; px++) {

                        boolean any = false;

                        for (int by = 0; by < 8 && !any; by++) {

                            for (int bx = 0; bx < 8 && !any; bx++) {

                                int a = (img.getRGB(px * 8 + bx, py * 8 + by) >>> 24) & 0xFF;

                                if (a > 64)
                                    any = true;

                            }

                        }

                        if (any)
                            row |= (1 << (7 - px));

                    }

                    mask[py] = (byte) row;

                }

                BITMAPS.put(c, mask);

            }

        }

        /** Gambar teks retro (x, y = pojok kiri atas) dengan ukuran jelas & shadow. */
        public static void drawString(Graphics2D g2d, int x, int y, String text, Color fg) {
            drawString(g2d, x, y, text, fg, 14);
        }

        public static void drawString(Graphics2D g2d, int x, int y, String text, Color fg, int fontSize) {
            if (text == null || text.isEmpty()) return;
            Font prevFont = g2d.getFont();
            Font f = new Font("Monospaced", Font.BOLD, fontSize);
            g2d.setFont(f);
            FontMetrics fm = g2d.getFontMetrics(f);
            int baseY = y + fm.getAscent();
            g2d.setColor(new Color(0, 0, 0, 190));
            g2d.drawString(text, x + 2, baseY + 2);
            g2d.setColor(fg);
            g2d.drawString(text, x, baseY);
            g2d.setFont(prevFont);
        }

    }

}
