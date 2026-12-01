/* ==========================================================================
 * GameState - 8-Bit Pixel Edition + Coin Shop & Permanent Upgrades
 * ==========================================================================
 * - Ditambah sistem koin sesi (diperoleh dari penghancuran musuh & pemadaman api).
 * - Ditambah permanent upgrades (Air Kuat / Perisai) yang progressif berdasarkan
 *   total achievement (tersimpan di database), jadi tidak hilang saat game baru.
 * - Dibuat agar fire damage hutan bisa dicegah oleh permanent shield.
 * ==========================================================================
 * @author Najib Nurohman (NIM: 2509653) - Kelas C1 DPBO 2026
 * @version 1.1
 * ========================================================================== */

package ecowarrior.model;

import ecowarrior.config.GameConfig;
import ecowarrior.entity.Bunker;
import ecowarrior.entity.BunkerType;
import ecowarrior.entity.Destroyer;
import ecowarrior.entity.EcoWarrior;
import ecowarrior.entity.Fire;
import ecowarrior.entity.Particle;
import ecowarrior.entity.WaterProjectile;
import ecowarrior.powerup.PowerUp;
import ecowarrior.model.RankTier;
import static ecowarrior.model.RankTier.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Kelas GameState menyimpan seluruh keadaan (state) dunia game secara terpusat. */
public class GameState {

    private final String username;
    private final Achievement baseAchievement;
    private final RankTier rankTier;

    // Statistik Sesi Berjalan
    private int sessionDestroyer = 0;
    private int sessionFire = 0;
    private int sessionScore = 0;
    private long coins = 0; // Koin yang dihasilkan selama sesi ini

    private double forestHealth = GameConfig.INITIAL_FOREST_HEALTH;
    private int combo = 0;
    private double comboTimer = 0;

    /** Fraksi kerusakan hutan yang direduksi oleh power-up Ember Shield. */
    private double fireDamageReduction = 0.0;

    // ---- Permanent Upgrades (progressif berdasarkan total achievement) ----
    /**
     * Level kekuatan nadi air.
     * 1 = dasar, makin naik makin berat radiasi air (damage + splash).
     */
    private int waterPowerLevel = 1;
    /**
     * Level perisai pemain.
     * 1 = dasar (tidak ada perisai), 2+ = perisai yang mengurangi kerusakan hutan.
     */
    private int shieldLevel = 1;

    /** Daftar power-up yang aktif di sesi ini. */
    private final List<PowerUp> powerUps = Collections.synchronizedList(new ArrayList<>());

    public double getFireDamageReduction() { return fireDamageReduction; }
    public void setFireDamageReduction(double r) { this.fireDamageReduction = Math.max(0, Math.min(1, r)); }

    public int getWaterPowerLevel() { return waterPowerLevel; }
    public int getShieldLevel() { return shieldLevel; }

    /** Untuk DAO: membaca level upgrade permanen saat game berakhir. */
    public int getUpgradeWaterLevel() { return waterPowerLevel; }
    public int getUpgradeShieldLevel() { return shieldLevel; }
    public long getCoins() { return coins; }

    // Status Game
    private boolean paused = false;
    private boolean gameOver = false;
    private boolean victory = false;

    // Entitas Dunia Game
    private Bunker bunkerDestroyer;
    private Bunker bunkerEcoWarrior;
    private final List<EcoWarrior> ecoWarriors = Collections.synchronizedList(new ArrayList<>());
    private final List<Destroyer> destroyers = Collections.synchronizedList(new ArrayList<>());
    private final List<Fire> fires = Collections.synchronizedList(new ArrayList<>());
    private final List<WaterProjectile> waterProjectiles = Collections.synchronizedList(new ArrayList<>());
    private final List<Particle> particles = Collections.synchronizedList(new ArrayList<>());

    public GameState(String username, Achievement baseAchievement) {
        this(username, baseAchievement, 1, 1);
    }

    /**
     * Konstruktor dengan level permanent yang tersimpan di database.
     * Level yang dikirim digunakan sebagai dasar, lalu "floor" berdasarkan
     * tingkatan achievement (rank) supaya tidak pernah turun di bawah
     * batas rank pemain.
     */
    public GameState(String username, Achievement baseAchievement, int savedWater, int savedShield) {
        this.username = username;
        this.baseAchievement = (baseAchievement != null) ? baseAchievement : new Achievement(username, 0, 0, 0);
        this.rankTier = this.baseAchievement.getRankTier();
        this.waterPowerLevel = savedWater;
        this.shieldLevel = savedShield;
        loadPersistentUpgrades(baseAchievement.getAchievement());
        initWorld();
    }

    private void loadPersistentUpgrades(int totalScore) {
        // Tier tetap lanjut berdasarkan total achievement yang tersimpan di DB.
        // Tiap tier = 1 level upgrade (Water Power + Shield).
        if (EARTH_LEGEND.getMinScore() <= totalScore) { waterPowerLevel = 5; shieldLevel = 5; }
        else if (ECO_COMMANDER.getMinScore() <= totalScore) { waterPowerLevel = 4; shieldLevel = 4; }
        else if (HYDRO_SPECIALIST.getMinScore() <= totalScore) { waterPowerLevel = 3; shieldLevel = 3; }
        else if (GUARDIAN.getMinScore() <= totalScore) { waterPowerLevel = 2; shieldLevel = 2; }
        // level 1 = dasar (bukan upgrade)
    }

    // ---------- INISIALISASI DUNIA GAME ----------
    private void initWorld() {
        // Bunker Destroyer diletakkan di sudut kiri bawah
        // Sesuai gambar spesifikasi halaman 7
        bunkerDestroyer = new Bunker(30, GameConfig.WINDOW_HEIGHT - 170, BunkerType.DESTROYER, 4.5);

        // Bunker Eco Warrior diletakkan di sudut kanan bawah
        // Sesuai gambar spesifikasi halaman 7
        bunkerEcoWarrior = new Bunker(GameConfig.WINDOW_WIDTH - 150, GameConfig.WINDOW_HEIGHT - 170, BunkerType.ECO_WARRIOR, 5.5);

        // Inisialisasi awal 2 Eco Warrior pejuang
        ecoWarriors.add(new EcoWarrior(bunkerEcoWarrior.getSpawnPointX() - 40, bunkerEcoWarrior.getSpawnPointY() - 30, rankTier));
        ecoWarriors.add(new EcoWarrior(bunkerEcoWarrior.getSpawnPointX() - 100, bunkerEcoWarrior.getSpawnPointY() - 70, rankTier));

        // Inisialisasi awal 2 Destroyer perusak hutan
        destroyers.add(new Destroyer(bunkerDestroyer.getSpawnPointX() + 40, bunkerDestroyer.getSpawnPointY() - 30));
        destroyers.add(new Destroyer(bunkerDestroyer.getSpawnPointX() + 90, bunkerDestroyer.getSpawnPointY() - 70));

        // Inisialisasi 1 titik api awal
        fires.add(new Fire(GameConfig.WINDOW_WIDTH / 2.0 - 50, GameConfig.WINDOW_HEIGHT / 2.0 - 60));
    }

    // ---------- PENAMBAHAN KOKIN ----------
    public void earnCoins(int amount) {
        if (amount > 0) {
            this.coins += amount;
        }
    }

    /** Beli upgrade Air Kuat (level naik 1). Mengembalikan true jika berhasil. */
    public boolean buyWaterPower(int cost) {
        if (waterPowerLevel >= 5) return false;
        if (coins < cost) return false;
        coins -= cost;
        waterPowerLevel++;
        return true;
    }

    /** Beli upgrade Perisai (level naik 1). Mengembalikan true jika berhasil. */
    public boolean buyShield(int cost) {
        if (shieldLevel >= 5) return false;
        if (coins < cost) return false;
        coins -= cost;
        shieldLevel++;
        return true;
    }

    /** Cek apakah pemain mampu membeli upgrade Air Kuat level berikutnya. */
    public boolean canBuyWaterPower(int cost) { return coins >= cost && waterPowerLevel < 5; }

    /** Cek apakah pemain mampu membeli upgrade Perisai level berikutnya. */
    public boolean canBuyShield(int cost) { return coins >= cost && shieldLevel < 5; }

    // ---------- PENYUSUTAN KERUSAKAN HUTAN (SHIELD) ----------
    /**
     * Reduksi efektif kerusakan hutan = shield permanent + Ember Shield sementara.
     * @return fraksi (0.0 - 0.9) kerusakan yang direduksi
     */
    public double getEffectiveForestDamageReduction() {
        double r = 0.0;
        if (shieldLevel > 1) {
            r += 0.15 * (shieldLevel - 1); // 15% per level di atas 1, maks 60%
            r = Math.min(r, 0.60);
        }
        r += fireDamageReduction;
        return Math.min(r, 0.90);
    }

    // ---------- STATISTIK SESI ----------
    public void addScore(int points) {
        int comboBonus = (combo > 1) ? (combo * 5) : 0;
        this.sessionScore += (points + comboBonus);
    }

    public void registerExtinguishedFire() {
        this.sessionFire++;
        this.combo++;
        this.comboTimer = 3.5;
        addScore(GameConfig.SCORE_PER_FIRE);
        earnCoins(GameConfig.SCORE_PER_FIRE / 2);
    }

    public void registerNeutralizedDestroyer() {
        this.sessionDestroyer++;
        this.combo++;
        this.comboTimer = 3.5;
        addScore(GameConfig.SCORE_PER_DESTROYER);
        earnCoins(GameConfig.SCORE_PER_DESTROYER / 2);
    }

    public void updateCombo(double dt) {
        if (comboTimer > 0) {
            comboTimer -= dt;
            if (comboTimer <= 0) {
                combo = 0;
            }
        }
    }

    // ---------- GETTER / SETTER LAIN ----------
    public String getUsername() { return username; }
    public Achievement getBaseAchievement() { return baseAchievement; }
    public RankTier getRankTier() { return rankTier; }

    public int getSessionDestroyer() { return sessionDestroyer; }
    public int getSessionFire() { return sessionFire; }
    public int getSessionScore() { return sessionScore; }
    public int getTotalAchievementScore() {
        return baseAchievement.getAchievement() + sessionScore;
    }

    public double getForestHealth() { return forestHealth; }

    public void setForestHealth(double forestHealth) {
        this.forestHealth = Math.max(0.0, Math.min(100.0, forestHealth));
        if (this.forestHealth <= 0) {
            this.gameOver = true;
            this.victory = false;
        }
    }

    public int getCombo() { return combo; }
    public boolean isPaused() { return paused; }
    public void setPaused(boolean paused) { this.paused = paused; }
    public boolean isGameOver() { return gameOver; }
    public void setGameOver(boolean gameOver) { this.gameOver = gameOver; }
    public boolean isVictory() { return victory; }
    public void setVictory(boolean victory) { this.victory = victory; }

    // ---- Waktu permainan ----
    private static long gameTime = 0;

    public static synchronized void tick() {
        gameTime = System.currentTimeMillis();
    }

    public static synchronized long getGameTime() {
        return gameTime;
    }

    public Bunker getBunkerDestroyer() { return bunkerDestroyer; }
    public Bunker getBunkerEcoWarrior() { return bunkerEcoWarrior; }

    public List<EcoWarrior> getEcoWarriors() { return ecoWarriors; }
    public List<Destroyer> getDestroyers() { return destroyers; }
    public List<Fire> getFires() { return fires; }
    public List<WaterProjectile> getWaterProjectiles() { return waterProjectiles; }
    public List<Particle> getParticles() { return particles; }

    // ---------------------------------------------------------------
    // Power-Up Management
    // ---------------------------------------------------------------
    public List<PowerUp> getPowerUps() { return powerUps; }

    public void addPowerUp(PowerUp p) {
        this.powerUps.add(p);
    }

    public void removePowerUp(PowerUp p) {
        this.powerUps.remove(p);
    }

    public List<PowerUp> getActivePowerUps() {
        List<PowerUp> active = new ArrayList<>();
        synchronized (powerUps) {
            for (PowerUp p : powerUps) {
                if (p.isActive()) active.add(p);
            }
        }
        return active;
    }

    public void updatePowerUps(double dt) {
        List<PowerUp> toRemove = new ArrayList<>();
        synchronized (powerUps) {
            for (PowerUp p : powerUps) {
                p.update(dt, this);
                if (p.isExpired()) {
                    toRemove.add(p);
                }
            }
            powerUps.removeAll(toRemove);
        }
    }

    private static final int[] WATER_POWER_COSTS = {100, 220, 400, 600}; // 1->2,2->3,3->4,4->5
    private static final int[] SHIELD_COSTS = {100, 220, 400, 600};      // sama

    public int getWaterPowerCost(int fromLevel) {
        if (fromLevel < 1 || fromLevel > 4) return 0;
        return WATER_POWER_COSTS[fromLevel - 1];
    }

    public int getShieldCost(int fromLevel) {
        if (fromLevel < 1 || fromLevel > 4) return 0;
        return SHIELD_COSTS[fromLevel - 1];
    }
}
