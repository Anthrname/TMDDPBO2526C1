import re

path = 'src/ecowarrior/view/IsometricRenderer.java'
with open(path, 'r', encoding='utf-8', newline='') as f:
    src = f.read()

start_marker = "    public static void renderIsometricTerrain("
i = src.find(start_marker)
if i == -1:
    print("START NOT FOUND")
    raise SystemExit(1)

k = src.find("    private static void renderTree", i)
if k == -1:
    print("RENDER_TREE NOT FOUND")
    raise SystemExit(1)

seg = src[k:]
m = re.search(r"    \}\s*$", seg, re.M)
end = k + m.start() + len("    }")

new_block = r'''    // =====================================================================
    //  1. LATAR BELAKANG (FLAT 64-BIT TERRAIN, 3D SENSE)
    // =====================================================================
    public static void renderFlatTerrain(Graphics2D g2d, int screenW, int screenH) {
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
            {0, 250, 120, 180, 280, 240, 460, 150, 620, 220, 960, 160},
            {60, 230, 180, 190, 300, 220, 500, 170, 680, 200, 900, 180},
            {120, 210, 240, 170, 360, 200, 560, 160, 740, 190, 960, 150},
            {180, 190, 300, 160, 420, 180, 600, 150, 800, 170, 980, 130}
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

        int[] fw = {(int) (12 * s), (int) (8 * s), (int) (5 * s)};
        int[] off = {0, 6, 12};
        Color[] topC = {new Color(46, 150, 85), new Color(39, 130, 74), new Color(34, 112, 63)};
        Color[] botC = {new Color(34, 112, 63), new Color(29, 98, 56), new Color(25, 85, 48)};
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
        g2d.fillOval(bx + 7, by - 17, 2, 2);
    }
'''

src = src[:i] + new_block + src[end:]

with open(path, 'w', encoding='utf-8', newline='\r\n') as f:
    f.write(src)
print("DONE")
