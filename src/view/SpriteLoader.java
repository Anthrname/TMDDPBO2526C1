/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package view;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * Pemuat aset sprite dan tile dari folder assets/ dengan pemotongan sub-image aman
 * serta fallback gambar vektor Graphics2D jika file gambar tidak ditemukan.
 */
public class SpriteLoader {
    private static final String DEFAULT_SPRITESHEET_PATH = "assets/spritesheet.png";
    private static final String SPRITES_DIR = "assets/sprites";
    private static final String CHARS_DIR = "assets/sprites/chars";
    private static final String VEHICLES_DIR = "assets/sprites/vehicles";
    private static final String WATER_DIR = "assets/sprites/water";
    private static final String TILES_DIR = "assets/tiles";

    private BufferedImage spriteSheet;

    // Bunkers
    private BufferedImage ecoWarriorBunker;
    private BufferedImage destroyerBunker;

    // Unit sprites
    private BufferedImage ecoWarriorWalk;
    private BufferedImage ecoWarriorWalk2;
    private BufferedImage ecoWarriorWalk3;
    private BufferedImage ecoWarriorWalk4;
    private BufferedImage ecoWarriorShoot;
    private BufferedImage ecoWarriorShoot2;
    private BufferedImage destroyerPion;
    private BufferedImage destroyerPion2;
    private BufferedImage destroyerPion3;
    private BufferedImage destroyerThrow;

    // Fire sprites
    private BufferedImage fireSmall;
    private BufferedImage fireMedium;
    private BufferedImage fireLarge;

    // Water projectile & splash sprites
    private BufferedImage waterDrop;
    private BufferedImage waterProjectile;
    private BufferedImage waterSplash;

    // UI Elements
    private BufferedImage trophyIcon;
    private BufferedImage skullIcon;
    private BufferedImage fireIcon;
    private BufferedImage waterBar;
    private BufferedImage heartFull;
    private BufferedImage heartEmpty;
    private BufferedImage playButton;
    private BufferedImage quitButton;

    // Optional global calibration offset (pixels)
    private int offsetX = 0;
    private int offsetY = 0;

    // Terrain Tiles & Props
    private BufferedImage grassTile;
    private BufferedImage grassTile2;
    private BufferedImage treeCluster;
    private BufferedImage treeOak;
    private BufferedImage treePine;
    private BufferedImage treeBushy;
    private BufferedImage treeBurning1;
    private BufferedImage treeBurning2;
    private BufferedImage treeBurning3;
    private BufferedImage treeBurning4;
    private BufferedImage treeSmoldering;
    private BufferedImage treeCharred;
    private BufferedImage treeAsh;
    private BufferedImage scorchedTile;
    private BufferedImage riverTile;
    private BufferedImage riverTile2;
    private BufferedImage rockProp;
    private BufferedImage bushProp;

    // Dedicated Map Tileset (assets/tiles/)
    private BufferedImage mapGrass1;
    private BufferedImage mapGrass2;
    private BufferedImage mapGrass3;
    private BufferedImage mapGrassClover;
    private BufferedImage mapGrassDark;
    private BufferedImage mapGrassLeaves;
    private BufferedImage mapFloraYellow;
    private BufferedImage mapFloraRedBlue;
    private BufferedImage mapFloraMushroom;
    private BufferedImage mapDirtCenter;
    private BufferedImage mapRiverVert;
    private BufferedImage mapBridgeHoriz;
    private BufferedImage[] ecoWalkSeq;
    private BufferedImage[] ecoShootSeq;
    private BufferedImage[] desWalkSeq;
    private BufferedImage[] desThrowSeq;
    private BufferedImage[] desHitSeq;
    private BufferedImage[] heliFlySeq;
    private BufferedImage[] heliDumpSeq;
    private BufferedImage[] dozerDriveSeq;
    private BufferedImage[] dozerPlowSeq;
    private BufferedImage[] dozerHitSeq;
    private BufferedImage[] waterOrbSeq;
    private BufferedImage[] radialSplashSeq;
    private BufferedImage[] aerialSplashSeq;
    private BufferedImage[] steamPuffSeq;
    private BufferedImage mapRiverLilypad;

    private BufferedImage mapRiverCattails;
    private BufferedImage roadHoriz;
    private BufferedImage roadHorizDetail;
    private BufferedImage roadVert;
    private BufferedImage roadVertDetail;
    private BufferedImage roadTurnTR;
    private BufferedImage roadTurnTL;
    private BufferedImage roadTurnBR;
    private BufferedImage roadTurnBL;

    // Konstruktor default menggunakan path assets/spritesheet.png
    public SpriteLoader() {
        this(DEFAULT_SPRITESHEET_PATH);
    }

    // Konstruktor dengan path spritesheet kustom lalu memuat override PNG transparan
    public SpriteLoader(String path) {
        loadSpriteSheet(path);
        if (isLoaded()) {
            sliceSprites();
        }
        loadCleanSpritesOverride();
    }

    // Memuat potongan sprite PNG yang sudah dibersihkan background-nya jika tersedia
    private void loadCleanSpritesOverride() {
        ecoWarriorBunker = loadCleanOrKeep("eco_bunker.png", ecoWarriorBunker);
        destroyerBunker = loadCleanOrKeep("destroyer_bunker.png", destroyerBunker);
        ecoWarriorWalk = loadCleanOrKeep("eco_walk.png", ecoWarriorWalk);
        ecoWarriorWalk2 = loadCleanOrKeep("eco_walk_2.png", ecoWarriorWalk2);
        ecoWarriorWalk3 = loadCleanOrKeep("eco_walk_3.png", ecoWarriorWalk3);
        ecoWarriorWalk4 = loadCleanOrKeep("eco_walk_4.png", ecoWarriorWalk4);
        ecoWarriorShoot = loadCleanOrKeep("eco_shoot.png", ecoWarriorShoot);
        ecoWarriorShoot2 = loadCleanOrKeep("eco_shoot_2.png", ecoWarriorShoot2);
        destroyerPion = loadCleanOrKeep("destroyer_pion.png", destroyerPion);
        destroyerPion2 = loadCleanOrKeep("destroyer_pion_2.png", destroyerPion2);
        destroyerPion3 = loadCleanOrKeep("destroyer_pion_3.png", destroyerPion3);
        destroyerThrow = loadCleanOrKeep("destroyer_throw.png", destroyerThrow);

        fireSmall = loadCleanOrKeep("fire_small.png", fireSmall);
        fireMedium = loadCleanOrKeep("fire_medium.png", fireMedium);
        fireLarge = loadCleanOrKeep("fire_large.png", fireLarge);

        waterDrop = loadCleanOrKeep("water_drop.png", waterDrop);
        waterProjectile = loadCleanOrKeep("water_projectile.png", waterProjectile);
        waterSplash = loadCleanOrKeep("water_splash.png", waterSplash);

        trophyIcon = loadCleanOrKeep("trophy_icon.png", trophyIcon);
        skullIcon = loadCleanOrKeep("skull_icon.png", skullIcon);
        fireIcon = loadCleanOrKeep("fire_icon.png", fireIcon);
        waterBar = loadCleanOrKeep("water_bar.png", waterBar);
        heartFull = loadCleanOrKeep("heart_full.png", heartFull);
        heartEmpty = loadCleanOrKeep("heart_empty.png", heartEmpty);
        playButton = loadCleanOrKeep("play_button.png", playButton);
        quitButton = loadCleanOrKeep("quit_button.png", quitButton);

        treeCluster = loadCleanOrKeep("tree_cluster.png", treeCluster);
        treeOak = loadCleanOrKeep("tree_oak.png", treeCluster);
        treePine = loadCleanOrKeep("tree_pine.png", treeCluster);
        treeBushy = loadCleanOrKeep("tree_bushy.png", treeCluster);
        treeBurning1 = loadCleanOrKeep("tree_burning_1.png", fireSmall);
        treeBurning2 = loadCleanOrKeep("tree_burning_2.png", fireMedium);
        treeBurning3 = loadCleanOrKeep("tree_burning_3.png", fireLarge);
        treeBurning4 = loadCleanOrKeep("tree_burning_4.png", fireLarge);
        treeSmoldering = loadCleanOrKeep("tree_smoldering.png", scorchedTile);
        treeCharred = loadCleanOrKeep("tree_charred.png", scorchedTile);
        treeAsh = loadCleanOrKeep("tree_ash.png", scorchedTile);
        grassTile = loadCleanOrKeep("grass_tile.png", grassTile);
        grassTile2 = loadCleanOrKeep("grass_tile_2.png", grassTile2);
        riverTile = loadCleanOrKeep("river_tile.png", riverTile);
        riverTile2 = loadCleanOrKeep("river_tile_2.png", riverTile2);
        scorchedTile = loadCleanOrKeep("scorched_tile.png", scorchedTile);
        rockProp = loadCleanOrKeep("rock_prop.png", rockProp);
        bushProp = loadCleanOrKeep("bush_prop.png", bushProp);

        // Load dedicated map tiles from assets/tiles/
        mapGrass1 = loadTile("grass_1.png");
        mapGrass2 = loadTile("grass_2.png");
        mapGrass3 = loadTile("grass_3.png");
        mapGrassClover = loadTile("grass_clover.png");
        mapGrassDark = loadTile("grass_dark.png");
        mapGrassLeaves = loadTile("grass_leaves.png");
        mapFloraYellow = loadTile("flora_yellow.png");
        mapFloraRedBlue = loadTile("flora_redblue.png");
        mapFloraMushroom = loadTile("flora_mushroom.png");
        mapDirtCenter = loadTile("dirt_center.png");
        mapRiverVert = loadTile("river_vert.png");
        mapBridgeHoriz = loadTile("bridge_horiz.png");
        mapRiverLilypad = loadTile("river_lilypad.png");
        mapRiverCattails = loadTile("river_cattails.png");

        roadHoriz = loadTile("road_horiz.png");
        roadHorizDetail = loadTile("road_horiz_detail.png");
        roadVert = loadTile("road_vert.png");
        roadVertDetail = loadTile("road_vert_detail.png");
        roadTurnTR = loadTile("road_turn_tr.png");
        roadTurnTL = loadTile("road_turn_tl.png");
        roadTurnBR = loadTile("road_turn_br.png");
        roadTurnBL = loadTile("road_turn_bl.png");

        ecoWalkSeq = loadSequence(CHARS_DIR, "eco_walk_", 5);
        ecoShootSeq = loadSequence(CHARS_DIR, "eco_shoot_", 4);
        desWalkSeq = loadSequence(CHARS_DIR, "des_walk_", 6);
        desThrowSeq = loadSequence(CHARS_DIR, "des_throw_", 2);
        desHitSeq = loadSequence(CHARS_DIR, "des_hit_", 2);

        heliFlySeq = loadSequence(VEHICLES_DIR, "heli_fly_", 4);
        heliDumpSeq = loadSequence(VEHICLES_DIR, "heli_dump_", 5);
        dozerDriveSeq = loadSequence(VEHICLES_DIR, "dozer_drive_", 5);
        dozerPlowSeq = loadSequence(VEHICLES_DIR, "dozer_plow_", 5);
        dozerHitSeq = loadSequence(VEHICLES_DIR, "dozer_hit_", 2);

        waterOrbSeq = loadSequence(WATER_DIR, "orb_", 4);
        radialSplashSeq = loadSequence(WATER_DIR, "splash_", 5);
        aerialSplashSeq = loadSequence(WATER_DIR, "aerial_", 5);
        steamPuffSeq = loadSequence(WATER_DIR, "steam_", 4);
    }

    // Memuat urutan frame animasi berawalan prefix_1..count.png dari folder tertentu
    private BufferedImage[] loadSequence(String dir, String prefix, int count) {
        BufferedImage[] arr = new BufferedImage[count];
        for (int i = 0; i < count; i++) {
            File f = new File(dir, prefix + (i + 1) + ".png");
            if (!f.exists()) {
                return null;
            }
            try {
                arr[i] = ImageIO.read(f);
            } catch (IOException e) {
                return null;
            }
        }
        return arr;
    }

    // Memuat satu tile peta dari folder assets/tiles/
    private BufferedImage loadTile(String fileName) {
        File f = new File(TILES_DIR, fileName);
        if (f.exists() && f.isFile()) {
            try {
                return ImageIO.read(f);
            } catch (IOException ignored) {
            }
        }
        return null;
    }

    // Memuat gambar dari assets/sprites/ atau mempertahankan gambar fallback dari spritesheet
    private BufferedImage loadCleanOrKeep(String fileName, BufferedImage fallback) {
        File f = new File(SPRITES_DIR, fileName);
        if (f.exists() && f.isFile()) {
            try {
                BufferedImage img = ImageIO.read(f);
                if (img != null) {
                    return img;
                }
            } catch (IOException ignored) {
            }
        }
        return fallback;
    }

    // Memuat gambar spritesheet utama menggunakan ImageIO.read() dari file atau classpath
    private void loadSpriteSheet(String path) {
        File file = new File(path);
        if (file.exists() && file.isFile()) {
            try {
                spriteSheet = ImageIO.read(file);
                return;
            } catch (IOException e) {
                System.err.println("Gagal membaca spritesheet dari file: " + e.getMessage());
            }
        }

        // Fallback: try classpath resource
        try (InputStream is = getClass().getResourceAsStream("/" + path)) {
            if (is != null) {
                spriteSheet = ImageIO.read(is);
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca spritesheet dari resource: " + e.getMessage());
        }
    }

    public boolean isLoaded() {
        return spriteSheet != null;
    }

    // Memotong sub-image dari spritesheet secara aman dengan batas koordinat yang dijaga
    public BufferedImage getSubimage(int x, int y, int width, int height) {
        if (!isLoaded()) {
            return null;
        }
        int safeX = Math.max(0, Math.min(x + offsetX, spriteSheet.getWidth() - 1));
        int safeY = Math.max(0, Math.min(y + offsetY, spriteSheet.getHeight() - 1));
        int safeW = Math.max(1, Math.min(width, spriteSheet.getWidth() - safeX));
        int safeH = Math.max(1, Math.min(height, spriteSheet.getHeight() - safeY));
        return spriteSheet.getSubimage(safeX, safeY, safeW, safeH);
    }

    // Memisahkan seluruh aset dari spritesheet utama berdasarkan koordinat masing-masing
    private void sliceSprites() {
        // Bunkers
        ecoWarriorBunker = getSubimage(28, 108, 207, 160);
        destroyerBunker = getSubimage(520, 85, 190, 173);

        // Eco Warrior Pions (walk & shoot)
        ecoWarriorWalk = getSubimage(262, 132, 42, 62);
        ecoWarriorWalk2 = getSubimage(310, 132, 42, 62);
        ecoWarriorWalk3 = getSubimage(356, 132, 46, 62);
        ecoWarriorWalk4 = getSubimage(262, 200, 44, 62);
        ecoWarriorShoot = getSubimage(405, 132, 82, 62);
        ecoWarriorShoot2 = getSubimage(405, 200, 82, 62);

        // Destroyer Pions (torch & throwing fire)
        destroyerPion = getSubimage(730, 118, 46, 66);
        destroyerPion2 = getSubimage(775, 118, 48, 66);
        destroyerPion3 = getSubimage(825, 118, 46, 66);
        destroyerThrow = getSubimage(775, 188, 56, 64);

        // Fire Animation Frames (small, medium, large)
        fireSmall = getSubimage(526, 378, 36, 48);
        fireMedium = getSubimage(574, 365, 50, 62);
        fireLarge = getSubimage(628, 355, 62, 72);

        // Water Effects & Projectiles
        waterDrop = getSubimage(268, 328, 36, 42);
        waterProjectile = getSubimage(430, 328, 52, 44);
        waterSplash = getSubimage(430, 378, 52, 48);

        // UI & HUD Elements
        trophyIcon = getSubimage(38, 474, 54, 44);
        skullIcon = getSubimage(104, 474, 38, 40);
        fireIcon = getSubimage(184, 474, 32, 40);
        waterBar = getSubimage(262, 476, 114, 36);
        heartFull = getSubimage(390, 480, 22, 22);
        heartEmpty = getSubimage(468, 480, 22, 22);
        playButton = getSubimage(34, 522, 56, 26);
        quitButton = getSubimage(100, 522, 56, 26);

        // Terrain Tiles
        treeCluster = getSubimage(522, 474, 66, 70);
        grassTile = getSubimage(647, 477, 24, 24);
        grassTile2 = getSubimage(647, 513, 24, 24);
        riverTile = getSubimage(791, 477, 24, 24);
        riverTile2 = getSubimage(791, 513, 24, 24);
        scorchedTile = getSubimage(863, 477, 24, 24);
        rockProp = getSubimage(902, 476, 30, 30);
        bushProp = getSubimage(936, 476, 30, 30);
    }

    public BufferedImage getEcoWarriorBunker() {
        return ecoWarriorBunker;
    }

    public BufferedImage getDestroyerBunker() {
        return destroyerBunker;
    }

    public BufferedImage getEcoWarriorWalk() {
        return ecoWarriorWalk;
    }

    public BufferedImage getEcoWarriorShoot() {
        return ecoWarriorShoot;
    }

    public BufferedImage getDestroyerPion() {
        return destroyerPion;
    }

    public BufferedImage getDestroyerThrow() {
        return destroyerThrow;
    }

    public BufferedImage getFireSmall() {
        return fireSmall;
    }

    public BufferedImage getFireMedium() {
        return fireMedium;
    }

    public BufferedImage getFireLarge() {
        return fireLarge;
    }

    public BufferedImage getWaterDrop() {
        return waterDrop;
    }

    public BufferedImage getWaterProjectile() {
        return waterProjectile;
    }

    public BufferedImage getWaterSplash() {
        return waterSplash;
    }

    public BufferedImage getTrophyIcon() {
        return trophyIcon;
    }

    public BufferedImage getSkullIcon() {
        return skullIcon;
    }

    public BufferedImage getFireIcon() {
        return fireIcon;
    }

    public BufferedImage getWaterBar() {
        return waterBar;
    }

    public BufferedImage getHeartFull() {
        return heartFull;
    }

    public BufferedImage getHeartEmpty() {
        return heartEmpty;
    }

    // Mengatur offset kalibrasi global (piksel) untuk menggeser seluruh hasil pemotongan
    public void setGlobalOffset(int offsetX, int offsetY) {
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        if (isLoaded()) {
            sliceSprites();
        }
    }

    // Mencetak panduan koordinat pemotongan sprite ke console untuk membantu kalibrasi
    public void printCalibrationGuide() {
        System.out.println("=== SpriteLoader Calibration Guide (offsetX=" + offsetX + ", offsetY=" + offsetY + ") ===");
        System.out.println("EcoWarriorBunker : (28, 108, 207, 160)");
        System.out.println("DestroyerBunker  : (520, 85, 190, 173)");
        System.out.println("EcoWarriorWalk   : (262, 132, 42, 62)");
        System.out.println("EcoWarriorShoot  : (405, 132, 82, 62)");
        System.out.println("DestroyerPion    : (730, 118, 46, 66)");
        System.out.println("FireSmall/Med/Lg : (526,378,36,48) | (574,365,50,62) | (628,355,62,72)");
        System.out.println("WaterProjectile  : (430, 328, 52, 44)");
        System.out.println("HeartFull/Empty  : (390, 480, 22, 22) | (468, 480, 22, 22)");
    }

    // Mencatat koordinat klik mouse di kanvas saat mode kalibrasi [C] aktif
    public void logClickCoordinate(int x, int y) {
        System.out.println("[Calibration] Clicked canvas at (x=" + x + ", y=" + y + ")");
    }

    // Menggambar ikon hati fallback menggunakan Graphics2D jika sprite hati tidak tersedia
    public void drawHeartFallback(Graphics2D g2, int x, int y, int size, boolean filled) {
        g2.setColor(filled ? new Color(225, 55, 65) : new Color(90, 95, 100));
        int r = size / 2;
        g2.fillOval(x, y, r, r);
        g2.fillOval(x + r - 1, y, r, r);
        int[] px = {x, x + size - 1, x + r};
        int[] py = {y + r / 2 + 1, y + r / 2 + 1, y + size};
        g2.fillPolygon(px, py, 3);
    }

    public BufferedImage getPlayButton() {
        return playButton;
    }

    public BufferedImage getQuitButton() {
        return quitButton;
    }

    public BufferedImage getGrassTile() {
        return grassTile;
    }

    public BufferedImage getTreeCluster() {
        return treeCluster;
    }

    public BufferedImage[] getHealthyTrees() {
        return new BufferedImage[]{treeCluster, treeOak, treePine, treeBushy};
    }

    public BufferedImage[] getBurningTrees() {
        return new BufferedImage[]{treeBurning1, treeBurning2, treeBurning3, treeBurning4};
    }

    public BufferedImage getTreeSmoldering() {
        return treeSmoldering;
    }

    public BufferedImage getTreeCharred() {
        return treeCharred;
    }

    public BufferedImage getTreeAsh() {
        return treeAsh;
    }

    public BufferedImage getScorchedTile() {
        return scorchedTile;
    }

    public BufferedImage getRiverTile() {
        return riverTile;
    }

    public BufferedImage getRockProp() {
        return rockProp;
    }

    public BufferedImage getBushProp() {
        return bushProp;
    }

    public BufferedImage[] getEcoWalkFrames() {
        if (ecoWalkSeq != null) {
            return ecoWalkSeq;
        }
        return new BufferedImage[]{ecoWarriorWalk, ecoWarriorWalk2, ecoWarriorWalk3, ecoWarriorWalk4};
    }

    public BufferedImage[] getEcoShootFrames() {
        if (ecoShootSeq != null) {
            return ecoShootSeq;
        }
        return new BufferedImage[]{ecoWarriorShoot, ecoWarriorShoot2};
    }

    public BufferedImage[] getDestroyerWalkFrames() {
        if (desWalkSeq != null) {
            return desWalkSeq;
        }
        return new BufferedImage[]{destroyerPion, destroyerPion2, destroyerPion3};
    }

    public BufferedImage[] getDestroyerThrowFrames() {
        if (desThrowSeq != null) {
            return desThrowSeq;
        }
        return new BufferedImage[]{destroyerThrow};
    }

    public BufferedImage[] getDestroyerHitFrames() {
        if (desHitSeq != null) {
            return desHitSeq;
        }
        return new BufferedImage[]{destroyerPion};
    }

    public BufferedImage[] getHeliFlyFrames() {
        return heliFlySeq;
    }

    public BufferedImage[] getHeliDumpFrames() {
        return heliDumpSeq;
    }

    public BufferedImage[] getDozerDriveFrames() {
        return dozerDriveSeq;
    }

    public BufferedImage[] getDozerPlowFrames() {
        return dozerPlowSeq;
    }

    public BufferedImage[] getDozerHitFrames() {
        return dozerHitSeq;
    }

    public BufferedImage[] getFireFrames() {
        return new BufferedImage[]{fireSmall, fireMedium, fireLarge, fireMedium};
    }

    public BufferedImage[] getWaterFrames() {
        if (waterOrbSeq != null) {
            return waterOrbSeq;
        }
        return new BufferedImage[]{waterDrop, waterProjectile, waterSplash};
    }

    public BufferedImage[] getRadialSplashFrames() {
        return radialSplashSeq;
    }

    public BufferedImage[] getAerialSplashFrames() {
        return aerialSplashSeq;
    }

    public BufferedImage[] getSteamPuffFrames() {
        return steamPuffSeq;
    }

    public BufferedImage[] getGrassTiles() {
        return new BufferedImage[]{grassTile, grassTile2};
    }

    public BufferedImage[] getRiverTiles() {
        return new BufferedImage[]{riverTile, riverTile2};
    }

    public BufferedImage[] getMapGrassTiles() {
        return new BufferedImage[]{mapGrass1, mapGrass2, mapGrass3, mapGrassClover, mapGrassDark, mapGrassLeaves};
    }

    public BufferedImage[] getMapFloraTiles() {
        return new BufferedImage[]{mapFloraYellow, mapFloraRedBlue, mapFloraMushroom};
    }

    public BufferedImage getMapDirtTile() {
        return mapDirtCenter;
    }

    public BufferedImage getMapRiverVert() {
        return mapRiverVert;
    }

    public BufferedImage getMapBridgeHoriz() {
        return mapBridgeHoriz;
    }

    public BufferedImage getMapRiverLilypad() {
        return mapRiverLilypad;
    }

    public BufferedImage getMapRiverCattails() {
        return mapRiverCattails;
    }

    public BufferedImage getRoadHoriz(boolean detailed) {
        return detailed && roadHorizDetail != null ? roadHorizDetail : roadHoriz;
    }

    public BufferedImage getRoadVert(boolean detailed) {
        return detailed && roadVertDetail != null ? roadVertDetail : roadVert;
    }

    public BufferedImage getRoadTurnTR() {
        return roadTurnTR;
    }

    public BufferedImage getRoadTurnTL() {
        return roadTurnTL;
    }

    public BufferedImage getRoadTurnBR() {
        return roadTurnBR;
    }

    public BufferedImage getRoadTurnBL() {
        return roadTurnBL;
    }

    // --- Fallback Graphics2D Drawing Helpers ---

    public void drawDestroyerBunkerFallback(Graphics2D g2, int x, int y, int width, int height) {
        g2.setColor(new Color(45, 48, 54));
        g2.fillRoundRect(x, y, width, height, 16, 16);
        g2.setColor(new Color(185, 45, 45));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(x, y, width, height, 16, 16);
        g2.fillRect(x + 14, y - 12, 18, 16);
        g2.fillRect(x + 40, y - 8, 14, 12);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString("DESTROYER", x + 15, y + 40);
        g2.drawString("BUNKER", x + 26, y + 55);
    }

    public void drawEcoBunkerFallback(Graphics2D g2, int x, int y, int width, int height) {
        g2.setColor(new Color(42, 118, 72));
        g2.fillRoundRect(x, y, width, height, 16, 16);
        g2.setColor(new Color(165, 235, 130));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(x, y, width, height, 16, 16);
        g2.setColor(new Color(70, 185, 240));
        g2.fillOval(x + 13, y - 12, 26, 20);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2.drawString("ECO WARRIOR", x + 11, y + 40);
        g2.drawString("BUNKER", x + 26, y + 55);
    }

    public void drawFireFallback(Graphics2D g2, int x, int y, int size) {
        g2.setColor(new Color(255, 94, 19, 220));
        g2.fillOval(x - size / 2, y - size / 2, size, size);
        g2.setColor(new Color(255, 214, 48));
        g2.fillOval(x - size / 3, y - size / 3 + 2, (size * 2) / 3, (size * 2) / 3);
        int[] px = {x - size / 3, x, x + size / 3};
        int[] py = {y - 2, y - size / 2 - 8, y - 2};
        g2.setColor(new Color(255, 140, 0));
        g2.fillPolygon(px, py, 3);
    }

    public void drawDestroyerFallback(Graphics2D g2, int x, int y, int size) {
        g2.setColor(new Color(200, 38, 38));
        g2.fillOval(x - size / 2, y - size / 2, size, size);
        g2.setColor(new Color(40, 15, 15));
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(x - size / 2, y - size / 2, size, size);
        g2.setColor(new Color(255, 220, 80));
        g2.fillOval(x - 7, y - 5, 5, 5);
        g2.fillOval(x + 2, y - 5, 5, 5);
    }

    public void drawEcoWarriorFallback(Graphics2D g2, int x, int y, int size, boolean shooting) {
        g2.setColor(shooting ? new Color(110, 235, 255) : new Color(245, 220, 55));
        g2.fillOval(x - size / 2, y - size / 2, size, size);
        g2.setColor(new Color(20, 75, 45));
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(x - size / 2, y - size / 2, size, size);
        g2.setColor(new Color(20, 50, 30));
        g2.fillOval(x - 6, y - 5, 4, 4);
        g2.fillOval(x + 2, y - 5, 4, 4);
        g2.drawArc(x - 6, y - 1, 12, 8, 190, 160);
    }

    public void drawProjectileFallback(Graphics2D g2, int x, int y, int size) {
        g2.setColor(new Color(55, 190, 255));
        g2.fillOval(x - size / 2, y - size / 2, size, size);
        g2.setColor(new Color(225, 248, 255));
        g2.fillOval(x - size / 4, y - size / 4, size / 2, size / 2);
    }
}
