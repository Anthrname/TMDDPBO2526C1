/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package view;

import model.AchievementRepository;
import model.ArsonBulldozer;
import model.Destroyer;
import model.EcoHelicopter;
import model.EcoWarrior;
import model.FirePoint;
import model.ForestTree;
import model.PlayerAchievement;
import model.WaterEffect;
import model.WaterProjectile;
import presenter.GamePresenter;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.KeyStroke;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.List;

/**
 * Kanvas permainan JPanel yang merender peta, bunker, unit, efek air, dan HUD tanpa logika pergerakan game.
 */
public class GamePanel extends JPanel implements GameViewContract {
    // Ukuran kanvas default
    private static final int DEFAULT_WIDTH = 960;
    private static final int DEFAULT_HEIGHT = 640;

    // Presenter, callback kembali ke menu, pengelola audio, dan pemuat sprite
    private final GamePresenter presenter;
    private final Runnable onReturnToMenu;
    private final AudioManager audioManager = AudioManager.getInstance();
    private final SpriteLoader spriteLoader = new SpriteLoader();

    // Snapshot daftar entitas yang diterima dari GamePresenter untuk dirender
    private List<EcoWarrior> ecoWarriors = Collections.emptyList();
    private List<Destroyer> destroyers = Collections.emptyList();
    private List<FirePoint> firePoints = Collections.emptyList();
    private List<WaterProjectile> projectiles = Collections.emptyList();
    private List<ForestTree> forestTrees = Collections.emptyList();
    private List<EcoHelicopter> helicopters = Collections.emptyList();
    private List<ArsonBulldozer> bulldozers = Collections.emptyList();
    private List<WaterEffect> waterEffects = Collections.emptyList();

    // Nilai status HUD sesi berjalan
    private int sessionAchievement = 0;
    private int sessionDestroyer = 0;
    private int sessionFire = 0;
    private int totalAchievement = 0;
    private int bonusLevel = 0;
    private int forestHealthPercent = 100;
    private boolean calibrationMode = false;

    // Konstruktor GamePanel: menyiapkan kontrol audio, listener input, dan presenter
    public GamePanel(PlayerAchievement player, Runnable onReturnToMenu) {
        this.onReturnToMenu = onReturnToMenu;
        this.totalAchievement = player.getAchievement();
        this.presenter = new GamePresenter(this, new AchievementRepository(), player);

        setPreferredSize(new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT));
        setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        setFocusable(true);
        setBackground(new Color(34, 85, 48));

        setupAudioControls();
        setupInput();
        presenter.setCanvasSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    // Menambahkan panel slider volume dan checkbox Mute di sudut kanan atas kanvas
    private void setupAudioControls() {
        JPanel audioBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        audioBox.setBackground(new Color(18, 32, 24, 210));
        audioBox.setBorder(BorderFactory.createLineBorder(new Color(120, 210, 145)));

        JLabel volLabel = new JLabel("Vol:");
        volLabel.setForeground(Color.WHITE);
        volLabel.setFont(new Font("SansSerif", Font.BOLD, 11));

        JSlider volumeSlider = new JSlider(0, 100, (int) (audioManager.getVolume() * 100));
        volumeSlider.setPreferredSize(new Dimension(95, 20));
        volumeSlider.setOpaque(false);
        volumeSlider.setFocusable(false);
        volumeSlider.addChangeListener(e -> audioManager.setVolume(volumeSlider.getValue() / 100.0f));

        JCheckBox muteBox = new JCheckBox("Mute", audioManager.isMuted());
        muteBox.setForeground(Color.WHITE);
        muteBox.setFont(new Font("SansSerif", Font.BOLD, 11));
        muteBox.setOpaque(false);
        muteBox.setFocusable(false);
        muteBox.addActionListener(e -> audioManager.setMuted(muteBox.isSelected()));

        audioBox.add(volLabel);
        audioBox.add(volumeSlider);
        audioBox.add(muteBox);
        add(audioBox);
    }

    // Meminta fokus keyboard lalu memulai thread game loop di presenter
    public void startGameLoop() {
        requestFocusInWindow();
        presenter.startGame();
    }

    // Menghentikan permainan secara bersih melalui presenter
    public void requestStop() {
        presenter.stopGameSafely();
    }

    // Memasang MouseListener (tembak target), ComponentListener (resize), dan KeyBindings (SPACE & C)
    private void setupInput() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (calibrationMode) {
                    spriteLoader.logClickCoordinate(e.getX(), e.getY());
                }
                presenter.onCanvasClicked(e.getX(), e.getY());
            }
        });

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                presenter.setCanvasSize(getWidth(), getHeight());
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "stopGame");
        getActionMap().put("stopGame", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                presenter.stopGameSafely();
            }
        });

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_C, 0), "toggleCalibration");
        getActionMap().put("toggleCalibration", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calibrationMode = !calibrationMode;
                if (calibrationMode) {
                    spriteLoader.printCalibrationGuide();
                }
            }
        });
    }

    @Override
    public void renderGameState(
            List<EcoWarrior> ecoWarriors,
            List<Destroyer> destroyers,
            List<FirePoint> firePoints,
            List<WaterProjectile> projectiles,
            List<ForestTree> forestTrees,
            List<EcoHelicopter> helicopters,
            List<ArsonBulldozer> bulldozers,
            List<WaterEffect> waterEffects,
            int sessionAchievement,
            int sessionDestroyer,
            int sessionFire,
            int totalAchievement,
            int bonusLevel,
            int forestHealthPercent
    ) {
        this.ecoWarriors = ecoWarriors;
        this.destroyers = destroyers;
        this.firePoints = firePoints;
        this.projectiles = projectiles;
        this.forestTrees = forestTrees;
        this.helicopters = helicopters;
        this.bulldozers = bulldozers;
        this.waterEffects = waterEffects;
        this.sessionAchievement = sessionAchievement;
        this.sessionDestroyer = sessionDestroyer;
        this.sessionFire = sessionFire;
        this.totalAchievement = totalAchievement;
        this.bonusLevel = bonusLevel;
        this.forestHealthPercent = forestHealthPercent;
        repaint();
    }

    @Override
    public void playWaterShotSfx() {
        audioManager.playWaterShot();
    }

    @Override
    public void playExtinguishSfx() {
        audioManager.playExtinguish();
    }

    @Override
    public void playNeutralizeSfx() {
        audioManager.playNeutralize();
    }

    @Override
    public void onGameEnded(boolean isGameOver, int finalAch, int finalDes, int finalFire) {
        if (isGameOver) {
            JOptionPane.showMessageDialog(
                    this,
                    "GAME OVER! Hutan terbakar terlalu banyak.\n"
                            + "Skor Sesi -> Achievement: " + finalAch
                            + " | Destroyer: " + finalDes
                            + " | Fire: " + finalFire,
                    "Eco Warrior - Game Over",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
        if (onReturnToMenu != null) {
            onReturnToMenu.run();
        }
    }

    // Menggambar seluruh lapisan kanvas dari latar belakang hingga HUD
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawBackground(g2);
        drawForestTrees(g2);
        drawBunkers(g2);
        drawFirePoints(g2);
        drawDestroyers(g2);
        drawBulldozers(g2);
        drawEcoWarriors(g2);
        drawProjectiles(g2);
        drawWaterEffects(g2);
        drawHelicopters(g2);
        drawHud(g2);

        g2.dispose();
    }

    // Menggambar peta tile rumput, flora, jaringan jalan berbelok, sungai, dan 3 jembatan kayu
    private void drawBackground(Graphics2D g2) {
        int w = getWidth();
        int h = getHeight();
        final int tileSize = 48;
        int cols = (w + tileSize - 1) / tileSize;
        int rows = (h + tileSize - 1) / tileSize;

        BufferedImage[] grassTiles = spriteLoader.getMapGrassTiles();
        BufferedImage[] floraTiles = spriteLoader.getMapFloraTiles();
        BufferedImage riverVert = spriteLoader.getMapRiverVert();
        BufferedImage bridgeHoriz = spriteLoader.getMapBridgeHoriz();
        BufferedImage lilypad = spriteLoader.getMapRiverLilypad();
        BufferedImage cattails = spriteLoader.getMapRiverCattails();

        if (grassTiles[0] != null) {
            int riverCol = Math.max(8, (int) Math.round(cols * 0.62));
            int bridgeRowTop = 3;
            int bridgeRowMid = Math.max(5, rows / 2 - 1);
            int bridgeRowBot = Math.max(8, rows - 4);

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    int x = c * tileSize;
                    int y = r * tileSize;

                    // Base seamless grass variation
                    int hash = Math.abs(c * 31 + r * 17 + (c * r * 7));
                    BufferedImage baseTile = grassTiles[hash % grassTiles.length];
                    if (baseTile == null) {
                        baseTile = grassTiles[0];
                    }
                    g2.drawImage(baseTile, x, y, tileSize, tileSize, null);

                    // Road network with exact straight & corner tiles connecting bunkers and middle bridge
                    int bunkerRow = rows - 2;
                    int ecoTurnCol = Math.min(cols - 3, riverCol + 3);
                    BufferedImage roadImg = null;
                    boolean detailed = (hash % 3 == 0);

                    if (r == bunkerRow && c == 1) {
                        roadImg = spriteLoader.getRoadHoriz(false);
                    } else if (r == bunkerRow && c == 2) {
                        roadImg = spriteLoader.getRoadTurnTL();
                    } else if (c == 2 && r > bridgeRowMid && r < bunkerRow) {
                        roadImg = spriteLoader.getRoadVert(detailed);
                    } else if (c == 2 && r == bridgeRowMid) {
                        roadImg = spriteLoader.getRoadTurnBR();
                    } else if (r == bridgeRowMid && c > 2 && c < riverCol) {
                        roadImg = spriteLoader.getRoadHoriz(detailed);
                    } else if (r == bridgeRowMid && c > riverCol && c < ecoTurnCol) {
                        roadImg = spriteLoader.getRoadHoriz(detailed);
                    } else if (r == bridgeRowMid && c == ecoTurnCol) {
                        roadImg = spriteLoader.getRoadTurnBL();
                    } else if (c == ecoTurnCol && r > bridgeRowMid && r < bunkerRow) {
                        roadImg = spriteLoader.getRoadVert(detailed);
                    } else if (c == ecoTurnCol && r == bunkerRow) {
                        roadImg = spriteLoader.getRoadTurnTR();
                    } else if (r == bunkerRow && c > ecoTurnCol && c <= cols - 2) {
                        roadImg = spriteLoader.getRoadHoriz(false);
                    }

                    if (roadImg != null) {
                        g2.drawImage(roadImg, x, y, tileSize, tileSize, null);
                    } else if (c != riverCol && hash % 19 == 0 && r > 3 && r < rows - 2) {
                        // Sparse flora details on grass
                        BufferedImage flora = floraTiles[hash % floraTiles.length];
                        if (flora != null) {
                            g2.drawImage(flora, x, y, tileSize, tileSize, null);
                        }
                    }

                    // Vertical river column + 3 wooden bridges + shoreline props
                    if (c == riverCol && riverVert != null) {
                        boolean isBridge = (r == bridgeRowTop || r == bridgeRowMid || r == bridgeRowBot);
                        if (isBridge && bridgeHoriz != null) {
                            g2.drawImage(bridgeHoriz, x, y, tileSize, tileSize, null);
                        } else if (r == 1 && lilypad != null) {
                            g2.drawImage(lilypad, x, y, tileSize, tileSize, null);
                        } else if (r == rows - 2 && cattails != null) {
                            g2.drawImage(cattails, x, y, tileSize, tileSize, null);
                        } else {
                            g2.drawImage(riverVert, x, y, tileSize, tileSize, null);
                        }
                    }
                }
            }
        } else {
            GradientPaint gp = new GradientPaint(0, 0, new Color(41, 102, 57), 0, h, new Color(29, 71, 41));
            g2.setPaint(gp);
            g2.fillRect(0, 0, w, h);
        }
    }

    // Menggambar pohon hutan dengan animasi status sehat, terbakar, atau hangus
    private void drawForestTrees(Graphics2D g2) {
        BufferedImage[] healthyTrees = spriteLoader.getHealthyTrees();
        BufferedImage[] burningTrees = spriteLoader.getBurningTrees();
        BufferedImage smoldering = spriteLoader.getTreeSmoldering();
        BufferedImage charred = spriteLoader.getTreeCharred();
        long tick = System.currentTimeMillis() / 220L;

        for (int i = 0; i < forestTrees.size(); i++) {
            ForestTree tree = forestTrees.get(i);
            int x = (int) tree.getX();
            int y = (int) tree.getY();
            BufferedImage img = null;

            switch (tree.getState()) {
                case HEALTHY:
                    img = healthyTrees[tree.getVariant() % healthyTrees.length];
                    break;
                case BURNING:
                    int baseStage = tree.getBurnStage();
                    int flicker = (int) ((tick + i) % 2);
                    int frameIdx = Math.min(burningTrees.length - 1, baseStage + flicker);
                    img = burningTrees[frameIdx];
                    break;
                case CHARRED:
                    img = (((tick + i) % 2) == 0 && smoldering != null) ? smoldering : charred;
                    break;
            }

            if (img != null) {
                g2.drawImage(img, x - 36, y - 38, 72, 76, null);
            } else {
                g2.setColor(tree.getState() == ForestTree.TreeState.BURNING
                        ? new Color(235, 95, 25, 200)
                        : new Color(22, 62, 32, 160));
                g2.fillOval(x - 24, y - 24, 48, 48);
            }
        }
    }

    // Menggambar Bunker Destroyer (kiri bawah) dan Bunker Eco Warrior (kanan bawah)
    private void drawBunkers(Graphics2D g2) {
        int h = getHeight();
        int w = getWidth();

        // Bottom-left: Bunker Destroyer
        BufferedImage desBunker = spriteLoader.getDestroyerBunker();
        if (desBunker != null) {
            g2.drawImage(desBunker, 10, h - 104, 112, 94, null);
        } else {
            spriteLoader.drawDestroyerBunkerFallback(g2, 14, h - 96, 104, 82);
        }

        // Bottom-right: Bunker Eco Warrior
        BufferedImage ecoBunker = spriteLoader.getEcoWarriorBunker();
        if (ecoBunker != null) {
            g2.drawImage(ecoBunker, w - 122, h - 104, 112, 94, null);
        } else {
            spriteLoader.drawEcoBunkerFallback(g2, w - 118, h - 96, 104, 82);
        }
    }

    // Menggambar animasi titik api dan petak tanah hangus di bawahnya
    private void drawFirePoints(Graphics2D g2) {
        BufferedImage[] fireFrames = spriteLoader.getFireFrames();
        BufferedImage scorched = spriteLoader.getScorchedTile();
        long tick = System.currentTimeMillis() / 160L;

        for (int i = 0; i < firePoints.size(); i++) {
            FirePoint f = firePoints.get(i);
            if (!f.isActive()) {
                continue;
            }
            int x = (int) f.getX();
            int y = (int) f.getY();
            int s = f.getHitboxSize();

            // Scorched ground patch under fire
            if (scorched != null) {
                g2.drawImage(scorched, x - 18, y + 2, 36, 20, null);
            } else {
                g2.setColor(new Color(42, 30, 22, 165));
                g2.fillOval(x - s / 2 - 4, y + s / 4 - 4, s + 8, s / 2 + 4);
            }

            BufferedImage fireSprite = fireFrames[(int) ((tick + i) % fireFrames.length)];
            if (fireSprite != null) {
                int drawSize = s + 14;
                g2.drawImage(fireSprite, x - drawSize / 2, y - drawSize / 2, drawSize, drawSize, null);
            } else {
                spriteLoader.drawFireFallback(g2, x, y, s);
            }
        }
    }

    // Menggambar animasi unit Destroyer beserta arah hadap dan indikator HP
    private void drawDestroyers(Graphics2D g2) {
        BufferedImage[] walkFrames = spriteLoader.getDestroyerWalkFrames();
        BufferedImage[] throwFrames = spriteLoader.getDestroyerThrowFrames();
        BufferedImage[] hitFrames = spriteLoader.getDestroyerHitFrames();
        long tick = System.currentTimeMillis() / 125L;

        for (int i = 0; i < destroyers.size(); i++) {
            Destroyer d = destroyers.get(i);
            if (!d.isActive()) {
                continue;
            }
            int x = (int) d.getX();
            int y = (int) d.getY();
            int s = d.getHitboxSize();

            BufferedImage sprite;
            if (d.isHit()) {
                sprite = hitFrames[(int) (tick % hitFrames.length)];
            } else if (d.isThrowingFire()) {
                sprite = throwFrames[(int) (tick % throwFrames.length)];
            } else {
                sprite = walkFrames[(int) ((tick + i) % walkFrames.length)];
            }

            if (sprite != null) {
                int drawW = s + 12;
                int drawH = s + 14;
                if (d.isFacingLeft()) {
                    g2.drawImage(sprite, x + drawW / 2, y - drawH / 2, -drawW, drawH, null);
                } else {
                    g2.drawImage(sprite, x - drawW / 2, y - drawH / 2, drawW, drawH, null);
                }
            } else {
                spriteLoader.drawDestroyerFallback(g2, x, y, s);
            }

            // Health indicator
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 10));
            g2.drawString("HP:" + d.getHealth(), x - 12, y - s / 2 - 6);
        }
    }

    // Menggambar animasi berjalan atau menembak air untuk setiap unit EcoWarrior
    private void drawEcoWarriors(Graphics2D g2) {
        BufferedImage[] walkFrames = spriteLoader.getEcoWalkFrames();
        BufferedImage[] shootFrames = spriteLoader.getEcoShootFrames();
        long tick = System.currentTimeMillis() / 115L;

        for (int i = 0; i < ecoWarriors.size(); i++) {
            EcoWarrior ew = ecoWarriors.get(i);
            if (!ew.isActive()) {
                continue;
            }
            int x = (int) ew.getX();
            int y = (int) ew.getY();
            int s = ew.getHitboxSize();

            BufferedImage sprite = ew.isShooting()
                    ? shootFrames[(int) (tick % shootFrames.length)]
                    : walkFrames[(int) ((tick + i) % walkFrames.length)];
            if (sprite != null) {
                int drawW = ew.isShooting() ? s + 30 : s + 10;
                int drawH = s + 14;
                if (ew.isFacingLeft()) {
                    g2.drawImage(sprite, x + drawW / 2, y - drawH / 2, -drawW, drawH, null);
                } else {
                    g2.drawImage(sprite, x - drawW / 2, y - drawH / 2, drawW, drawH, null);
                }
            } else {
                spriteLoader.drawEcoWarriorFallback(g2, x, y, s, ew.isShooting());
            }
        }
    }

    // Menggambar proyektil orb air yang bergerak menuju target
    private void drawProjectiles(Graphics2D g2) {
        BufferedImage[] waterFrames = spriteLoader.getWaterFrames();
        long tick = System.currentTimeMillis() / 55L;

        for (int i = 0; i < projectiles.size(); i++) {
            WaterProjectile p = projectiles.get(i);
            if (!p.isActive()) {
                continue;
            }
            int x = (int) p.getX();
            int y = (int) p.getY();
            int s = p.getHitboxSize();

            BufferedImage sprite = waterFrames[(int) ((tick + i) % waterFrames.length)];
            if (sprite != null) {
                int drawSize = s + 12;
                g2.drawImage(sprite, x - drawSize / 2, y - drawSize / 2, drawSize, drawSize, null);
            } else {
                spriteLoader.drawProjectileFallback(g2, x, y, s);
            }
        }
    }

    // Menggambar efek sementara (lingkaran klik, cipratan radial, siraman udara, dan uap)
    private void drawWaterEffects(Graphics2D g2) {
        long now = System.currentTimeMillis();
        BufferedImage[] radialFrames = spriteLoader.getRadialSplashFrames();
        BufferedImage[] aerialFrames = spriteLoader.getAerialSplashFrames();
        BufferedImage[] steamFrames = spriteLoader.getSteamPuffFrames();

        for (WaterEffect effect : waterEffects) {
            if (!effect.isActive()) {
                continue;
            }
            double progress = effect.getProgress(now);
            int x = (int) effect.getX();
            int y = (int) effect.getY();

            if (effect.getType() == WaterEffect.EffectType.TARGET_RING) {
                float alpha = (float) Math.max(0.0, 1.0 - progress);
                int radius = (int) (14 + progress * 16);
                Graphics2D eg = (Graphics2D) g2.create();
                eg.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
                eg.setColor(new Color(80, 220, 255));
                eg.setStroke(new BasicStroke(2.5f));
                eg.drawOval(x - radius, y - radius, radius * 2, radius * 2);
                eg.dispose();
                continue;
            }

            BufferedImage[] seq = null;
            int drawW = 72;
            int drawH = 50;
            switch (effect.getType()) {
                case RADIAL_SPLASH:
                    seq = radialFrames;
                    drawW = 88;
                    drawH = 56;
                    break;
                case AERIAL_SPLASH:
                    seq = aerialFrames;
                    drawW = 128;
                    drawH = 50;
                    break;
                case STEAM_PUFF:
                    seq = steamFrames;
                    drawW = 54;
                    drawH = 52;
                    break;
                default:
                    break;
            }

            if (seq != null && seq.length > 0) {
                int idx = Math.min(seq.length - 1, (int) (progress * seq.length));
                BufferedImage img = seq[idx];
                if (img != null) {
                    float alpha = progress > 0.75 ? (float) ((1.0 - progress) / 0.25) : 1.0f;
                    Graphics2D eg = (Graphics2D) g2.create();
                    eg.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0.0f, Math.min(1.0f, alpha))));
                    eg.drawImage(img, x - drawW / 2, y - drawH + 14, drawW, drawH, null);
                    eg.dispose();
                }
            }
        }
    }

    // Menggambar animasi ArsonBulldozer beserta HP bar mini-boss di atasnya
    private void drawBulldozers(Graphics2D g2) {
        BufferedImage[] driveFrames = spriteLoader.getDozerDriveFrames();
        BufferedImage[] plowFrames = spriteLoader.getDozerPlowFrames();
        BufferedImage[] hitFrames = spriteLoader.getDozerHitFrames();
        long tick = System.currentTimeMillis() / 110L;

        for (int i = 0; i < bulldozers.size(); i++) {
            ArsonBulldozer b = bulldozers.get(i);
            if (!b.isActive()) {
                continue;
            }
            int x = (int) b.getX();
            int y = (int) b.getY();

            BufferedImage[] seq = b.isHit() && hitFrames != null ? hitFrames
                    : (b.isPlowingFire() && plowFrames != null ? plowFrames : driveFrames);
            BufferedImage sprite = seq != null ? seq[(int) ((tick + i) % seq.length)] : null;

            int drawW = b.isPlowingFire() ? 86 : 68;
            int drawH = 50;
            if (sprite != null) {
                if (b.isFacingLeft()) {
                    g2.drawImage(sprite, x + drawW / 2, y - drawH / 2, -drawW, drawH, null);
                } else {
                    g2.drawImage(sprite, x - drawW / 2, y - drawH / 2, drawW, drawH, null);
                }
            } else {
                g2.setColor(new Color(165, 65, 30));
                g2.fillRoundRect(x - 28, y - 18, 56, 36, 8, 8);
            }

            // Mini-boss HP bar
            int barW = 48;
            int barX = x - barW / 2;
            int barY = y - drawH / 2 - 10;
            g2.setColor(new Color(30, 30, 30, 200));
            g2.fillRect(barX, barY, barW, 6);
            g2.setColor(new Color(235, 65, 50));
            int fillW = (int) ((b.getHealth() / (double) b.getMaxHealth()) * barW);
            g2.fillRect(barX, barY, fillW, 6);
            g2.setColor(Color.WHITE);
            g2.drawRect(barX, barY, barW, 6);
        }
    }

    // Menggambar animasi terbang/siraman air EcoHelicopter beserta bayangannya
    private void drawHelicopters(Graphics2D g2) {
        BufferedImage[] flyFrames = spriteLoader.getHeliFlyFrames();
        BufferedImage[] dumpFrames = spriteLoader.getHeliDumpFrames();
        long tick = System.currentTimeMillis() / 90L;

        for (int i = 0; i < helicopters.size(); i++) {
            EcoHelicopter heli = helicopters.get(i);
            if (!heli.isActive()) {
                continue;
            }
            int x = (int) heli.getX();
            int y = (int) heli.getY();

            // Ground shadow below flying helicopter
            g2.setColor(new Color(15, 28, 18, 95));
            g2.fillOval(x - 26, y + 26, 52, 14);

            boolean dumping = heli.isDumpingWater() && dumpFrames != null;
            BufferedImage[] seq = dumping ? dumpFrames : flyFrames;
            BufferedImage sprite = seq != null ? seq[(int) ((tick + i) % seq.length)] : null;

            int drawW = 82;
            int drawH = dumping ? 68 : 54;
            int drawY = y - 22;
            if (sprite != null) {
                if (!heli.isFacingLeft()) {
                    g2.drawImage(sprite, x + drawW / 2, drawY - drawH / 2, -drawW, drawH, null);
                } else {
                    g2.drawImage(sprite, x - drawW / 2, drawY - drawH / 2, drawW, drawH, null);
                }
            } else {
                g2.setColor(new Color(70, 175, 95));
                g2.fillOval(x - 28, drawY - 14, 56, 28);
            }
        }
    }

    // Menggambar panel HUD di sudut kiri atas (0,0) beserta ikon skor dan hati Kesehatan Hutan
    private void drawHud(Graphics2D g2) {
        // Top-left (0,0) status panel with 64-bit UI icons
        g2.setColor(new Color(18, 32, 24, 215));
        g2.fillRoundRect(0, 0, 295, 166, 0, 14);
        g2.setColor(new Color(120, 210, 145));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(0, 0, 295, 166, 0, 14);

        BufferedImage trophy = spriteLoader.getTrophyIcon();
        BufferedImage skull = spriteLoader.getSkullIcon();
        BufferedImage fireIcon = spriteLoader.getFireIcon();
        BufferedImage waterBar = spriteLoader.getWaterBar();

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));

        if (trophy != null) g2.drawImage(trophy, 10, 8, 22, 20, null);
        g2.drawString("achievement: " + sessionAchievement, 38, 24);

        if (skull != null) g2.drawImage(skull, 11, 31, 20, 20, null);
        g2.drawString("destroyer: " + sessionDestroyer, 38, 46);

        if (fireIcon != null) g2.drawImage(fireIcon, 12, 54, 18, 22, null);
        g2.drawString("fire: " + sessionFire, 38, 69);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.setColor(new Color(175, 240, 195));
        g2.drawString("Total Ach: " + totalAchievement + " (Bonus Lv." + bonusLevel + ")", 14, 92);

        if (waterBar != null) {
            g2.drawImage(waterBar, 14, 98, 92, 22, null);
        }

        // Forest Health Hearts (4 hearts = 100%, pulses when <= 25%)
        int filledHearts = (int) Math.ceil(forestHealthPercent / 25.0);
        BufferedImage heartFull = spriteLoader.getHeartFull();
        BufferedImage heartEmpty = spriteLoader.getHeartEmpty();
        boolean lowHealthPulse = forestHealthPercent <= 25 && (System.currentTimeMillis() / 250L) % 2 == 0;
        int heartSize = lowHealthPulse ? 20 : 18;

        for (int i = 0; i < 4; i++) {
            int hx = 114 + (i * 22);
            int hy = 100;
            boolean filled = i < filledHearts;
            BufferedImage heartImg = filled ? heartFull : heartEmpty;
            if (heartImg != null) {
                g2.drawImage(heartImg, hx, hy, heartSize, heartSize, null);
            } else {
                spriteLoader.drawHeartFallback(g2, hx, hy, 16, filled);
            }
        }

        g2.setColor(forestHealthPercent > 40 ? new Color(130, 235, 150) : new Color(255, 110, 95));
        g2.drawString("Forest Health: " + forestHealthPercent + "%", 14, 138);
        g2.setColor(new Color(210, 225, 215));
        g2.drawString("[SPACE] Stop & Save  |  [C] Calibrate", 14, 156);
    }
}
