/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package presenter;

import model.AchievementRepository;
import model.ArsonBulldozer;
import model.DataAccessException;
import model.Destroyer;
import model.EcoHelicopter;
import model.EcoWarrior;
import model.FirePoint;
import model.ForestTree;
import model.GameEntity;
import model.PlayerAchievement;
import model.WaterEffect;
import model.WaterProjectile;
import view.GameViewContract;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Presenter yang mengelola thread game loop 60 FPS, AI unit, jarak Euclidean, tabrakan, dan progresi bonus.
 */
public class GamePresenter implements Runnable {
    // Konstanta target FPS, batas maksimal api (Game Over), dan poin skor
    private static final int TARGET_FPS = 60;
    private static final long FRAME_TIME_MS = 1000L / TARGET_FPS;
    private static final int MAX_ACTIVE_FIRES = 15;
    private static final int SCORE_PER_FIRE = 10;
    private static final int SCORE_PER_DESTROYER = 25;

    // Referensi view, repository database, data pemain, dan generator acak
    private final GameViewContract view;
    private final AchievementRepository repository;
    private final PlayerAchievement player;
    private final Random random = new Random();

    // Daftar seluruh entitas aktif di dalam permainan
    private final List<EcoWarrior> ecoWarriors = new ArrayList<>();
    private final List<Destroyer> destroyers = new ArrayList<>();
    private final List<FirePoint> firePoints = new ArrayList<>();
    private final List<WaterProjectile> projectiles = new ArrayList<>();
    private final List<ForestTree> forestTrees = new ArrayList<>();
    private final List<EcoHelicopter> helicopters = new ArrayList<>();
    private final List<ArsonBulldozer> bulldozers = new ArrayList<>();
    private final List<WaterEffect> waterEffects = new ArrayList<>();

    // Sinkronisasi state antar thread dan penanda penyimpanan skor satu kali
    private final Object stateLock = new Object();
    private final AtomicBoolean statsSaved = new AtomicBoolean(false);

    // Status dan thread utama game loop
    private volatile boolean running = false;
    private Thread gameThread;

    // Dimensi kanvas permainan saat ini
    private int canvasWidth = 960;
    private int canvasHeight = 640;

    // Perolehan skor sesi berjalan
    private int sessionAchievement = 0;
    private int sessionDestroyer = 0;
    private int sessionFire = 0;

    // Progresi tier bonus berdasarkan total achievement pemain (kelipatan 500)
    private final int bonusLevel;
    private final double projectileSpeed;
    private final long ecoSpawnIntervalMs;
    private final int maxEcoWarriors;

    // Pencatat waktu spawn terakhir masing-masing unit
    private long lastDestroyerSpawnMs = 0;
    private long lastEcoSpawnMs = 0;
    private long lastBulldozerSpawnMs = 0;
    private long lastHeliSpawnMs = 0;

    // Konstruktor GamePresenter: menghitung bonus level dan kemampuan awal sesi
    public GamePresenter(GameViewContract view, AchievementRepository repository, PlayerAchievement player) {
        this.view = view;
        this.repository = repository;
        this.player = player;

        this.bonusLevel = Math.max(0, player.getAchievement() / 500);
        this.projectileSpeed = 7.5 + Math.min(6.0, bonusLevel * 1.2);
        this.ecoSpawnIntervalMs = Math.max(1500L, 3800L - (bonusLevel * 350L));
        this.maxEcoWarriors = Math.min(10, 5 + bonusLevel);
    }

    // Memperbarui ukuran kanvas saat jendela di-resize
    public void setCanvasSize(int width, int height) {
        if (width > 200 && height > 200) {
            this.canvasWidth = width;
            this.canvasHeight = height;
        }
    }

    // Memulai game loop pada Thread terpisah dan memunculkan entitas awal
    public void startGame() {
        if (running) {
            return;
        }
        running = true;
        long now = System.currentTimeMillis();
        lastDestroyerSpawnMs = now - 2500L;
        lastEcoSpawnMs = now - ecoSpawnIntervalMs;
        lastBulldozerSpawnMs = now - 8000L;
        lastHeliSpawnMs = now - 4000L;

        // Spawn one initial EcoWarrior and initialize forest trees
        initForestTrees();
        spawnEcoWarrior();

        gameThread = new Thread(this, "EcoWarrior-GameLoop");
        gameThread.start();
    }

    // Loop utama animasi dan pembaruan logika game (~60 FPS)
    @Override
    public void run() {
        boolean triggeredGameOver = false;

        while (running) {
            long frameStart = System.currentTimeMillis();

            synchronized (stateLock) {
                updateSpawns(frameStart);
                updateEcoWarriors();
                updateDestroyers(frameStart);
                updateBulldozers(frameStart);
                updateHelicopters(frameStart);
                updateTrees(frameStart);
                updateProjectiles();
                updateEffects(frameStart);
                cleanupInactive();

                if (firePoints.size() >= MAX_ACTIVE_FIRES) {
                    triggeredGameOver = true;
                    running = false;
                }
            }

            dispatchRender();

            if (triggeredGameOver) {
                break;
            }

            long elapsed = System.currentTimeMillis() - frameStart;
            long sleepMs = FRAME_TIME_MS - elapsed;
            if (sleepMs > 0) {
                try {
                    Thread.sleep(sleepMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        if (triggeredGameOver) {
            saveProgressOnce();
            final int finalAch = sessionAchievement;
            final int finalDes = sessionDestroyer;
            final int finalFire = sessionFire;
            SwingUtilities.invokeLater(() -> view.onGameEnded(true, finalAch, finalDes, finalFire));
        }
    }

    /**
     * Menghentikan thread game loop secara bersih, menyimpan akumulasi skor, dan kembali ke menu.
     */
    public void stopGameSafely() {
        running = false;
        if (gameThread != null && gameThread != Thread.currentThread()) {
            gameThread.interrupt();
            try {
                gameThread.join(500L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        saveProgressOnce();
        final int finalAch = sessionAchievement;
        final int finalDes = sessionDestroyer;
        final int finalFire = sessionFire;
        SwingUtilities.invokeLater(() -> view.onGameEnded(false, finalAch, finalDes, finalFire));
    }

    /**
     * Mencari Destroyer, Bulldozer, FirePoint, atau pohon terbakar di sekitar klik mouse
     * lalu memerintahkan EcoWarrior terdekat (jarak Euclidean) untuk menembakkan air.
     */
    public void onCanvasClicked(int mouseX, int mouseY) {
        if (!running) {
            return;
        }
        synchronized (stateLock) {
            GameEntity target = findTargetNear(mouseX, mouseY);
            if (target == null || ecoWarriors.isEmpty()) {
                return;
            }

            EcoWarrior nearest = findNearestEcoWarrior(target.getX(), target.getY());
            if (nearest == null) {
                return;
            }

            double dx = target.getX() - nearest.getX();
            double dy = target.getY() - nearest.getY();
            double dist = Math.hypot(dx, dy);
            if (dist < 1.0) {
                dist = 1.0;
            }

            double vx = (dx / dist) * projectileSpeed;
            double vy = (dy / dist) * projectileSpeed;

            projectiles.add(new WaterProjectile(nearest.getX(), nearest.getY(), vx, vy, projectileSpeed, 14));
            waterEffects.add(new WaterEffect(target.getX(), target.getY(), WaterEffect.EffectType.TARGET_RING, 360L));
            nearest.setFacingLeft(dx < 0);
            nearest.triggerShootAnimation(280L);
        }
        view.playWaterShotSfx();
    }

    // Mengatur jadwal auto-spawn untuk Destroyer, EcoWarrior, ArsonBulldozer, dan EcoHelicopter
    private void updateSpawns(long now) {
        if (now - lastDestroyerSpawnMs >= 3200L && destroyers.size() < 8) {
            spawnDestroyer();
            lastDestroyerSpawnMs = now;
        }
        if (now - lastEcoSpawnMs >= ecoSpawnIntervalMs && ecoWarriors.size() < maxEcoWarriors) {
            spawnEcoWarrior();
            lastEcoSpawnMs = now;
        }
        if (now - lastBulldozerSpawnMs >= 16000L && bulldozers.isEmpty()) {
            spawnBulldozer();
            lastBulldozerSpawnMs = now;
        }
        int maxHelis = bonusLevel >= 1 ? 2 : 1;
        if (now - lastHeliSpawnMs >= 11000L && helicopters.size() < maxHelis) {
            spawnHelicopter();
            lastHeliSpawnMs = now;
        }
    }

    // Memunculkan unit mini-boss ArsonBulldozer dari Bunker Destroyer (kiri bawah)
    private void spawnBulldozer() {
        double startX = 75.0;
        double startY = canvasHeight - 75.0;
        ArsonBulldozer b = new ArsonBulldozer(startX, startY, 1.15, 48, 5);
        b.setTargetPosition(pickSafeX(150.0, canvasWidth - 150.0), 110.0 + random.nextDouble() * Math.max(60.0, canvasHeight - 270.0));
        bulldozers.add(b);
    }

    // Memunculkan unit udara EcoHelicopter dari Bunker Eco Warrior (kanan bawah)
    private void spawnHelicopter() {
        double startX = canvasWidth - 70.0;
        double startY = canvasHeight - 80.0;
        double tx = 160.0 + random.nextDouble() * Math.max(80.0, canvasWidth - 300.0);
        double ty = 100.0 + random.nextDouble() * Math.max(80.0, canvasHeight - 260.0);
        helicopters.add(new EcoHelicopter(startX, startY, 2.35, 46, tx, ty));
    }

    // Memunculkan unit Destroyer dari Bunker Destroyer (kiri bawah)
    private void spawnDestroyer() {
        double startX = 75.0;
        double startY = canvasHeight - 75.0;
        Destroyer d = new Destroyer(startX, startY, 1.55, 34, 2);
        assignRandomForestTarget(d);
        destroyers.add(d);
    }

    // Memunculkan unit EcoWarrior dari Bunker Eco Warrior (kanan bawah)
    private void spawnEcoWarrior() {
        double startX = canvasWidth - 65.0;
        double startY = canvasHeight - 65.0;
        EcoWarrior ew = new EcoWarrior(startX, startY, 1.8, 34, startX, startY);
        assignRandomEcoTarget(ew);
        ecoWarriors.add(ew);
    }

    // Menentukan koordinat tujuan patroli acak yang aman bagi EcoWarrior
    private void assignRandomEcoTarget(EcoWarrior ew) {
        double destX = pickSafeX(canvasWidth * 0.35, canvasWidth - 110.0);
        double destY = 110.0 + random.nextDouble() * Math.max(60.0, canvasHeight - 250.0);
        ew.setTargetPosition(destX, destY);
    }

    // Menentukan koordinat tujuan hutan acak yang aman bagi Destroyer
    private void assignRandomForestTarget(Destroyer d) {
        double destX = pickSafeX(130.0, canvasWidth - 150.0);
        double destY = 95.0 + random.nextDouble() * Math.max(60.0, canvasHeight - 265.0);
        d.setTargetPosition(destX, destY);
    }

    // Memilih koordinat X acak yang tidak berada di dalam jalur sungai
    private double pickSafeX(double minX, double maxX) {
        int tileSize = 48;
        int cols = (canvasWidth + tileSize - 1) / tileSize;
        int riverCol = Math.max(8, (int) Math.round(cols * 0.62));
        double riverLeft = riverCol * tileSize - 16.0;
        double riverRight = (riverCol + 1) * tileSize + 16.0;

        for (int attempt = 0; attempt < 8; attempt++) {
            double candidate = minX + random.nextDouble() * Math.max(40.0, maxX - minX);
            if (candidate < riverLeft || candidate > riverRight) {
                return candidate;
            }
        }
        return minX;
    }

    // Memperbarui pergerakan seluruh unit EcoWarrior aktif
    private void updateEcoWarriors() {
        for (EcoWarrior ew : ecoWarriors) {
            if (!ew.isActive()) {
                continue;
            }
            boolean reached = moveUnitRespectingRiver(ew, ew.getTargetX(), ew.getTargetY(), true);
            if (reached) {
                assignRandomEcoTarget(ew);
            }
        }
    }

    // Memperbarui pergerakan Destroyer dan memunculkan titik api di area hutan
    private void updateDestroyers(long now) {
        for (Destroyer d : destroyers) {
            if (!d.isActive()) {
                continue;
            }
            boolean reached = moveUnitRespectingRiver(d, d.getTargetX(), d.getTargetY(), false);
            if (reached) {
                assignRandomForestTarget(d);
            }

            // Only ignite fires once the Destroyer has left the bunker area and is not on a bridge
            boolean outsideBunker = d.getX() > 140.0 || d.getY() < canvasHeight - 130.0;
            if (outsideBunker && !isInsideRiverBand(d.getX())
                    && now - d.getLastFireSpawnMs() >= 4200L && firePoints.size() < MAX_ACTIVE_FIRES) {
                firePoints.add(new FirePoint(d.getX(), d.getY(), 30, 1));
                igniteNearbyTree(d.getX(), d.getY(), now);
                d.triggerThrowAnimation(380L);
                d.setLastFireSpawnMs(now);
                if (random.nextBoolean()) {
                    assignRandomForestTarget(d);
                }
            }
        }
    }

    // Mengecek apakah koordinat X berada di dalam lebar jalur sungai
    private boolean isInsideRiverBand(double x) {
        int tileSize = 48;
        int cols = (canvasWidth + tileSize - 1) / tileSize;
        int riverCol = Math.max(8, (int) Math.round(cols * 0.62));
        double riverLeft = riverCol * tileSize - 8.0;
        double riverRight = (riverCol + 1) * tileSize + 8.0;
        return x >= riverLeft && x <= riverRight;
    }

    /**
     * Menggerakkan unit darat menuju (destX, destY) sambil memastikan unit hanya menyeberang
     * melalui salah satu dari 3 jembatan kayu (tidak menembus air sungai).
     */
    private boolean moveUnitRespectingRiver(GameEntity unit, double destX, double destY, boolean isEcoWarrior) {
        int tileSize = 48;
        int cols = (canvasWidth + tileSize - 1) / tileSize;
        int rows = (canvasHeight + tileSize - 1) / tileSize;
        int riverCol = Math.max(8, (int) Math.round(cols * 0.62));

        double riverLeft = riverCol * tileSize;
        double riverRight = (riverCol + 1) * tileSize;
        double margin = 12.0;

        int[] bridgeRows = {3, Math.max(5, rows / 2 - 1), Math.max(8, rows - 4)};
        double nearestBridgeY = bridgeRows[0] * tileSize + (tileSize / 2.0);
        double bestBridgeDist = Double.MAX_VALUE;
        for (int br : bridgeRows) {
            double by = br * tileSize + (tileSize / 2.0);
            double d = Math.abs(unit.getY() - by) + 0.35 * Math.abs(destY - by);
            if (d < bestBridgeDist) {
                bestBridgeDist = d;
                nearestBridgeY = by;
            }
        }

        double ux = unit.getX();
        double uy = unit.getY();
        boolean unitLeft = ux < riverLeft - margin;
        boolean unitRight = ux > riverRight + margin;
        boolean destLeft = destX < riverLeft - margin;
        boolean destRight = destX > riverRight + margin;
        boolean onBridgeCorridor = Math.abs(uy - nearestBridgeY) <= 14.0;

        double steerX = destX;
        double steerY = destY;

        // If crossing the river is required or unit is currently on/near the river X-band
        if ((unitLeft && !destLeft) || (unitRight && !destRight) || (!unitLeft && !unitRight)) {
            if (!onBridgeCorridor && (unitLeft || unitRight)) {
                steerX = unitLeft ? (riverLeft - margin - 4.0) : (riverRight + margin + 4.0);
                steerY = nearestBridgeY;
            } else {
                // Aligned with bridge Y: cross straight over the bridge to the destination side
                if (destLeft) {
                    steerX = Math.min(destX, riverLeft - margin - 8.0);
                } else {
                    steerX = Math.max(destX, riverRight + margin + 8.0);
                }
                steerY = nearestBridgeY;
            }
        }

        double dx = steerX - ux;
        double dy = steerY - uy;
        double dist = Math.hypot(dx, dy);

        if (dist > unit.getSpeed()) {
            double nx = ux + (dx / dist) * unit.getSpeed();
            double ny = uy + (dy / dist) * unit.getSpeed();

            // Hard guard: never step into non-bridge river water
            boolean inRiverX = nx >= riverLeft - 6.0 && nx <= riverRight + 6.0;
            boolean inAnyBridgeY = false;
            for (int br : bridgeRows) {
                double by = br * tileSize + (tileSize / 2.0);
                if (Math.abs(ny - by) <= 18.0) {
                    inAnyBridgeY = true;
                    break;
                }
            }
            if (inRiverX && !inAnyBridgeY) {
                nx = ux; // Slide vertically toward the bridge instead of entering water
            }

            if (isEcoWarrior) {
                ((EcoWarrior) unit).setFacingLeft(dx < 0);
            } else if (unit instanceof Destroyer) {
                ((Destroyer) unit).setFacingLeft(dx < 0);
            } else if (unit instanceof ArsonBulldozer) {
                ((ArsonBulldozer) unit).setFacingLeft(dx < 0);
            }
            unit.setX(nx);
            unit.setY(ny);
        }

        return Math.hypot(destX - unit.getX(), destY - unit.getY()) <= unit.getSpeed() + 2.0;
    }

    // Memperbarui pergerakan ArsonBulldozer dan pembakaran jalur hutan
    private void updateBulldozers(long now) {
        for (ArsonBulldozer b : bulldozers) {
            if (!b.isActive()) {
                continue;
            }
            boolean reached = moveUnitRespectingRiver(b, b.getTargetX(), b.getTargetY(), false);
            if (reached) {
                b.setTargetPosition(
                        pickSafeX(150.0, canvasWidth - 150.0),
                        110.0 + random.nextDouble() * Math.max(60.0, canvasHeight - 270.0)
                );
            }

            boolean outsideBunker = b.getX() > 140.0 || b.getY() < canvasHeight - 130.0;
            if (outsideBunker && !isInsideRiverBand(b.getX())
                    && now - b.getLastFireSpawnMs() >= 3400L && firePoints.size() < MAX_ACTIVE_FIRES) {
                firePoints.add(new FirePoint(b.getX(), b.getY(), 30, 1));
                igniteNearbyTree(b.getX(), b.getY(), now);
                b.triggerPlowAnimation(520L);
                b.setLastFireSpawnMs(now);
            }
        }
    }

    // Memperbarui pergerakan terbang EcoHelicopter dan penyiraman air ke api terdekat
    private void updateHelicopters(long now) {
        boolean extinguishedAny = false;
        for (EcoHelicopter heli : helicopters) {
            if (!heli.isActive()) {
                continue;
            }

            // Pick closest active fire or burning tree as aerial target
            GameEntity aerialTarget = findClosestFireOrBurningTree(heli.getX(), heli.getY());
            if (aerialTarget != null) {
                heli.setTargetPosition(aerialTarget.getX(), aerialTarget.getY());
            }

            double dx = heli.getTargetX() - heli.getX();
            double dy = heli.getTargetY() - heli.getY();
            double dist = Math.hypot(dx, dy);

            if (dist > 14.0) {
                heli.setFacingLeft(dx < 0);
                heli.setX(heli.getX() + (dx / dist) * heli.getSpeed());
                heli.setY(heli.getY() + (dy / dist) * heli.getSpeed());
            } else if (aerialTarget != null && now - heli.getLastDumpActionMs() >= 1800L) {
                heli.triggerDumpingAnimation(700L);
                heli.setLastDumpActionMs(now);
                waterEffects.add(new WaterEffect(aerialTarget.getX(), aerialTarget.getY(), WaterEffect.EffectType.AERIAL_SPLASH, 480L));
                if (aerialTarget instanceof FirePoint) {
                    FirePoint fp = (FirePoint) aerialTarget;
                    fp.reduceIntensity(1);
                    if (!fp.isActive()) {
                        waterEffects.add(new WaterEffect(fp.getX(), fp.getY(), WaterEffect.EffectType.STEAM_PUFF, 450L));
                        sessionFire++;
                        sessionAchievement += SCORE_PER_FIRE;
                        extinguishedAny = true;
                    }
                } else if (aerialTarget instanceof ForestTree) {
                    ForestTree tree = (ForestTree) aerialTarget;
                    tree.extinguish();
                    waterEffects.add(new WaterEffect(tree.getX(), tree.getY(), WaterEffect.EffectType.STEAM_PUFF, 450L));
                    sessionFire++;
                    sessionAchievement += SCORE_PER_FIRE;
                    extinguishedAny = true;
                }
            } else if (aerialTarget == null && dist <= 14.0) {
                heli.setTargetPosition(
                        160.0 + random.nextDouble() * Math.max(80.0, canvasWidth - 300.0),
                        100.0 + random.nextDouble() * Math.max(80.0, canvasHeight - 260.0)
                );
            }
        }
        if (extinguishedAny) {
            view.playExtinguishSfx();
        }
    }

    // Mencari titik api atau pohon terbakar terdekat sebagai target helikopter
    private GameEntity findClosestFireOrBurningTree(double hx, double hy) {
        GameEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (FirePoint f : firePoints) {
            if (f.isActive()) {
                double d = Math.hypot(f.getX() - hx, f.getY() - hy);
                if (d < bestDist) {
                    bestDist = d;
                    best = f;
                }
            }
        }
        for (ForestTree t : forestTrees) {
            if (t.getState() == ForestTree.TreeState.BURNING) {
                double d = Math.hypot(t.getX() - hx, t.getY() - hy);
                if (d < bestDist) {
                    bestDist = d;
                    best = t;
                }
            }
        }
        return best;
    }

    // Menginisialisasi posisi pohon hutan di awal permainan
    private void initForestTrees() {
        forestTrees.clear();
        int[][] treeCoords = {
                {330, 95}, {455, 88}, {740, 115}, {865, 165},
                {155, 225}, {285, 210}, {465, 195}, {765, 275},
                {235, 395}, {445, 425}, {845, 395}, {495, 515}
        };
        for (int i = 0; i < treeCoords.length; i++) {
            forestTrees.add(new ForestTree(treeCoords[i][0], treeCoords[i][1], 48, i % 4));
        }
    }

    // Membakar pohon sehat yang berada di dekat titik api baru
    private void igniteNearbyTree(double fx, double fy, long now) {
        for (ForestTree tree : forestTrees) {
            if (tree.getState() == ForestTree.TreeState.HEALTHY) {
                double dist = Math.hypot(tree.getX() - fx, tree.getY() - fy);
                if (dist <= 95.0) {
                    tree.ignite(now);
                    break;
                }
            }
        }
    }

    // Memperbarui status pembakaran seluruh pohon hutan setiap frame
    private void updateTrees(long now) {
        for (ForestTree tree : forestTrees) {
            if (tree.getState() == ForestTree.TreeState.HEALTHY) {
                for (FirePoint f : firePoints) {
                    if (f.isActive() && Math.hypot(tree.getX() - f.getX(), tree.getY() - f.getY()) <= 70.0) {
                        tree.ignite(now);
                        break;
                    }
                }
            }
            tree.updateBurnProgress(now);
        }
    }

    // Memperbarui posisi proyektil air dan mendeteksi tabrakan dengan api, pohon, Destroyer, & Bulldozer
    private void updateProjectiles() {
        boolean extinguished = false;
        boolean neutralized = false;

        for (WaterProjectile p : projectiles) {
            if (!p.isActive()) {
                continue;
            }
            p.setX(p.getX() + p.getVx());
            p.setY(p.getY() + p.getVy());

            if (p.getX() < -20 || p.getX() > canvasWidth + 20 || p.getY() < -20 || p.getY() > canvasHeight + 20) {
                p.setActive(false);
                continue;
            }

            for (FirePoint f : firePoints) {
                if (f.isActive() && p.intersects(f)) {
                    p.setActive(false);
                    f.reduceIntensity(1);
                    waterEffects.add(new WaterEffect(f.getX(), f.getY(), WaterEffect.EffectType.RADIAL_SPLASH, 360L));
                    if (!f.isActive()) {
                        waterEffects.add(new WaterEffect(f.getX(), f.getY(), WaterEffect.EffectType.STEAM_PUFF, 420L));
                        sessionFire++;
                        sessionAchievement += SCORE_PER_FIRE;
                        extinguished = true;
                    }
                    break;
                }
            }

            if (!p.isActive()) {
                continue;
            }

            for (ForestTree tree : forestTrees) {
                if (tree.getState() == ForestTree.TreeState.BURNING && p.intersects(tree)) {
                    p.setActive(false);
                    tree.extinguish();
                    waterEffects.add(new WaterEffect(tree.getX(), tree.getY(), WaterEffect.EffectType.RADIAL_SPLASH, 360L));
                    waterEffects.add(new WaterEffect(tree.getX(), tree.getY(), WaterEffect.EffectType.STEAM_PUFF, 420L));
                    sessionFire++;
                    sessionAchievement += SCORE_PER_FIRE;
                    extinguished = true;
                    break;
                }
            }

            if (!p.isActive()) {
                continue;
            }

            for (Destroyer d : destroyers) {
                if (d.isActive() && p.intersects(d)) {
                    p.setActive(false);
                    d.triggerHitAnimation(260L);
                    d.damage(1);
                    waterEffects.add(new WaterEffect(d.getX(), d.getY(), WaterEffect.EffectType.RADIAL_SPLASH, 340L));
                    if (!d.isActive()) {
                        sessionDestroyer++;
                        sessionAchievement += SCORE_PER_DESTROYER;
                        neutralized = true;
                    }
                    break;
                }
            }

            if (!p.isActive()) {
                continue;
            }

            for (ArsonBulldozer b : bulldozers) {
                if (b.isActive() && p.intersects(b)) {
                    p.setActive(false);
                    b.triggerHitAnimation(300L);
                    b.damage(1);
                    waterEffects.add(new WaterEffect(b.getX(), b.getY(), WaterEffect.EffectType.RADIAL_SPLASH, 360L));
                    if (!b.isActive()) {
                        sessionDestroyer += 2;
                        sessionAchievement += 50;
                        neutralized = true;
                    }
                    break;
                }
            }
        }

        if (extinguished) {
            view.playExtinguishSfx();
        }
        if (neutralized) {
            view.playNeutralizeSfx();
        }
    }

    // Memperbarui masa aktif efek percikan air dan uap
    private void updateEffects(long now) {
        for (WaterEffect effect : waterEffects) {
            effect.updateLifecycle(now);
        }
    }

    // Menghapus entitas yang sudah tidak aktif dari memori list
    private void cleanupInactive() {
        removeInactive(ecoWarriors);
        removeInactive(destroyers);
        removeInactive(firePoints);
        removeInactive(projectiles);
        removeInactive(bulldozers);
        removeInactive(helicopters);
        removeInactive(waterEffects);
    }

    // Helper generik untuk menghapus entitas tidak aktif menggunakan Iterator yang aman
    private <T extends GameEntity> void removeInactive(List<T> list) {
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            if (!it.next().isActive()) {
                it.remove();
            }
        }
    }

    // Mencari target terdekat di sekitar koordinat klik mouse
    private GameEntity findTargetNear(int mouseX, int mouseY) {
        GameEntity best = null;
        double bestDist = Double.MAX_VALUE;
        double clickTolerance = 22.0;

        for (Destroyer d : destroyers) {
            if (d.isActive() && d.containsPoint(mouseX, mouseY, clickTolerance)) {
                double dist = Math.hypot(d.getX() - mouseX, d.getY() - mouseY);
                if (dist < bestDist) {
                    bestDist = dist;
                    best = d;
                }
            }
        }

        for (ArsonBulldozer b : bulldozers) {
            if (b.isActive() && b.containsPoint(mouseX, mouseY, clickTolerance)) {
                double dist = Math.hypot(b.getX() - mouseX, b.getY() - mouseY);
                if (dist < bestDist) {
                    bestDist = dist;
                    best = b;
                }
            }
        }

        for (FirePoint f : firePoints) {
            if (f.isActive() && f.containsPoint(mouseX, mouseY, clickTolerance)) {
                double dist = Math.hypot(f.getX() - mouseX, f.getY() - mouseY);
                if (dist < bestDist) {
                    bestDist = dist;
                    best = f;
                }
            }
        }

        for (ForestTree tree : forestTrees) {
            if (tree.getState() == ForestTree.TreeState.BURNING && tree.containsPoint(mouseX, mouseY, clickTolerance)) {
                double dist = Math.hypot(tree.getX() - mouseX, tree.getY() - mouseY);
                if (dist < bestDist) {
                    bestDist = dist;
                    best = tree;
                }
            }
        }
        return best;
    }

    // Menghitung jarak Euclidean untuk menemukan EcoWarrior terdekat ke target
    private EcoWarrior findNearestEcoWarrior(double targetX, double targetY) {
        EcoWarrior nearest = null;
        double minDist = Double.MAX_VALUE;
        for (EcoWarrior ew : ecoWarriors) {
            if (!ew.isActive()) {
                continue;
            }
            double dist = Math.hypot(ew.getX() - targetX, ew.getY() - targetY);
            if (dist < minDist) {
                minDist = dist;
                nearest = ew;
            }
        }
        return nearest;
    }

    // Mengirim salinan snapshot state ke View melalui SwingUtilities.invokeLater agar aman di EDT
    private void dispatchRender() {
        final List<EcoWarrior> ecoCopy;
        final List<Destroyer> desCopy;
        final List<FirePoint> fireCopy;
        final List<WaterProjectile> projCopy;
        final List<ForestTree> treeCopy;
        final List<EcoHelicopter> heliCopy;
        final List<ArsonBulldozer> dozerCopy;
        final List<WaterEffect> effectCopy;
        final int curAch;
        final int curDes;
        final int curFire;
        final int forestHealth;

        synchronized (stateLock) {
            ecoCopy = new ArrayList<>(ecoWarriors);
            desCopy = new ArrayList<>(destroyers);
            fireCopy = new ArrayList<>(firePoints);
            projCopy = new ArrayList<>(projectiles);
            treeCopy = new ArrayList<>(forestTrees);
            heliCopy = new ArrayList<>(helicopters);
            dozerCopy = new ArrayList<>(bulldozers);
            effectCopy = new ArrayList<>(waterEffects);
            curAch = sessionAchievement;
            curDes = sessionDestroyer;
            curFire = sessionFire;
            forestHealth = Math.max(0, 100 - (firePoints.size() * 100 / MAX_ACTIVE_FIRES));
        }

        final int totalAch = player.getAchievement() + curAch;
        SwingUtilities.invokeLater(() -> view.renderGameState(
                ecoCopy,
                desCopy,
                fireCopy,
                projCopy,
                treeCopy,
                heliCopy,
                dozerCopy,
                effectCopy,
                curAch,
                curDes,
                curFire,
                totalAch,
                bonusLevel,
                forestHealth
        ));
    }

    // Menyimpan akumulasi skor sesi ke database tepat satu kali
    private void saveProgressOnce() {
        if (!statsSaved.compareAndSet(false, true)) {
            return;
        }
        if (sessionDestroyer == 0 && sessionFire == 0 && sessionAchievement == 0) {
            return;
        }
        try {
            repository.updateAccumulatedStats(
                    player.getUsername(),
                    sessionDestroyer,
                    sessionFire,
                    sessionAchievement
            );
        } catch (DataAccessException e) {
            System.err.println("Gagal menyimpan progres ke database: " + e.getMessage());
        }
    }
}
