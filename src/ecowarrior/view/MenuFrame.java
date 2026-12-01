/* ==========================================================================
 * MenuFrame - 8-Bit Retro Menu
 * ==========================================================================
 * - Latar belakang: pepohonan & matahari pixel (teras 8-bit).
 * - Judul: pixel font 8x8 (karakter kasar, tanpa anti-aliasing) + frame
 *   retro ganda, pakai "Monospaced" biar rapi.
 * - Tombol/Box: kasar, border tipis, palet 8-bit (hijau, kuning, merah).
 * ==========================================================================
 * @author Najib Nurohman (NIM: 2509653) - Kelas C1 DPBO 2026
 *        (rekompilasi gaya 8-bit)
 * ========================================================================== */

package ecowarrior.view;

import ecowarrior.audio.SoundManager;
import ecowarrior.config.GameConfig;
import ecowarrior.model.Achievement;
import ecowarrior.model.RankTier;
import ecowarrior.view.components.ModernButton;
import ecowarrior.view.components.ModernTable;
import ecowarrior.view.components.SoundControlPanel;
import ecowarrior.view.dialogs.AboutDialog;
import ecowarrior.view.dialogs.HowToPlayDialog;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/** Tampilan layar menu utama ECO WARRIOR - mode 8-bit. */
public class MenuFrame extends JFrame implements IMenuView {

    private JTextField tfUsername;
    private ModernTable achievementTable;
    private DefaultTableModel tableModel;
    private JLabel dbStatusLabel;
    private JLabel rankPreviewLabel;
    private ModernButton btnPlay;
    private ModernButton btnRefresh;
    private ModernButton btnHowToPlay;
    private ModernButton btnAbout;

    private ActionListener playListener;
    private ActionListener refreshListener;

    public MenuFrame() {
        setTitle(GameConfig.APP_TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(1050, 720);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel root = new RetroMenuPanel();
        root.setLayout(new BorderLayout(0, 0));

        JPanel leftPanel = buildLeftPanel();
        leftPanel.setPreferredSize(new Dimension(380, 720));

        JPanel rightPanel = buildRightPanel();

        root.add(leftPanel, BorderLayout.WEST);
        root.add(rightPanel, BorderLayout.CENTER);

        setContentPane(root);
    }

    // ---------- panel latar belakang pixel ----------
    private class RetroMenuPanel extends JPanel {
        RetroMenuPanel() {
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            int w = getWidth();
            int h = getHeight();

            // langit senja
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            g2d.setColor(new Color(30, 70, 48));
            g2d.fillRect(0, 0, w, h);

            // bintik pemandangan
            g2d.setColor(new Color(25, 55, 40, 170));
            g2d.fillRect(0, 360, w, 360);

            // matahari pixel
            int sx = w - 130;
            int sy = 50;
            g2d.setColor(new Color(255, 215, 100));
            g2d.fillOval(sx - 34, sy - 34, 68, 68);
            g2d.setColor(new Color(255, 200, 80, 90));
            g2d.fillOval(sx - 58, sy - 58, 116, 116);
            g2d.setColor(new Color(255, 235, 150, 70));
            g2d.fillOval(sx - 20, sy - 20, 40, 40);

            // hamparan rumput di bawah
            g2d.setColor(new Color(90, 200, 110));
            g2d.fillRect(0, h - 64, w, 64);
            g2d.setColor(new Color(55, 160, 80));
            g2d.fillRect(0, h - 70, w, 10);

            // pohon pixel kecil
            drawPixelTree(g2d, 120, h - 160, 1.0);
            drawPixelTree(g2d, 190, h - 210, 0.8);
            drawPixelTree(g2d, 250, h - 130, 0.7);

            // bintang (blink)
            long now = System.nanoTime();
            int[] starX = {40, 120, 210, 300, 380, 460, 540, 620, 700, 820};
            int[] starY = {40, 90, 55, 120, 80, 150, 70, 160, 100, 130};
            for (int i = 0; i < starX.length; i++) {
                if (((now / 600_000_000 + i) % 2) == 0) {
                    g2d.setColor(new Color(255, 255, 255, 200));
                    g2d.fillRect(starX[i], starY[i], 2, 2);
                }
            }
        }

        private void drawPixelTree(Graphics2D g2d, int bx, int by, double s) {
            int sw = (int) (16 * s);
            // batang
            g2d.setColor(new Color(80, 50, 30));
            g2d.fillRect(bx - 2 * (int)s, by + 2, 4 * (int)s, 8 * (int)s);
            // buah pinus pixel: 3 jajar segitiga
            int[] fw = {(int)(12*s), (int)(8*s), (int)(5*s)};
            int[] off = {0, 5, 10};
            Color[] t = {new Color(46, 150, 85), new Color(39, 130, 74), new Color(34, 112, 63)};
            Color[] b = {new Color(29, 98, 56), new Color(25, 85, 48), new Color(20, 70, 40)};
            for (int i = 0; i < 3; i++) {
                g2d.setColor(t[i]);
                g2d.fillRect(bx - fw[i]/2, by - 12 - off[i], fw[i], (int)(3*s));
                g2d.setColor(b[i]);
                g2d.fillRect(bx - fw[i]/2 + 2, by - 8 - off[i], fw[i] - 4, (int)(3*s));
            }
        }
    }

    // ---------- kartu judul 8-bit ----------

    private void drawPixelTree(Graphics2D g2d, int bx, int by, double s) {
        int sw = (int) (16 * s);
        // batang
        g2d.setColor(new Color(80, 50, 30));
        g2d.fillRect(bx - 2 * (int)s, by + 2, 4 * (int)s, 8 * (int)s);
        // buah pinus pixel: 3 jajar segitiga
        int[] fw = {(int)(12*s), (int)(8*s), (int)(5*s)};
        int[] off = {0, 5, 10};
        Color[] t = {new Color(46, 150, 85), new Color(39, 130, 74), new Color(34, 112, 63)};
        Color[] b = {new Color(29, 98, 56), new Color(25, 85, 48), new Color(20, 70, 40)};
        for (int i = 0; i < 3; i++) {
            g2d.setColor(t[i]);
            g2d.fillRect(bx - fw[i]/2, by - 12 - off[i], fw[i], (int)(3*s));
            g2d.setColor(b[i]);
            g2d.fillRect(bx - fw[i]/2 + 2, by - 8 - off[i], fw[i] - 4, (int)(3*s));
        }
    }
    private class RetroTitleCard extends JPanel {
        RetroTitleCard() {
            setOpaque(false);
            setAlignmentX(CENTER_ALIGNMENT);
        }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            int w = getWidth();
            int h = getHeight();

            // frame retro ganda (kasar)
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            g2d.setColor(new Color(46, 204, 113));
            g2d.setStroke(new BasicStroke(3));
            g2d.drawRect(0, 0, w - 1, h - 1);
            g2d.setColor(new Color(18, 30, 22));
            g2d.setStroke(new BasicStroke(1));
            g2d.drawRect(6, 6, w - 13, h - 13);

            // pixel art kecil (pohon vs bom)
            int ax = (w - 90) / 2;
            drawRetroArt(g2d, ax + 20, 18);

            // judul pixel font
            g2d.setFont(new Font("Monospaced", Font.BOLD, 22));
            g2d.setColor(new Color(46, 204, 113));
            int tw = g2d.getFontMetrics().stringWidth("ECO WARRIOR");
            IsometricRenderer.PixelFont.drawString(g2d, 110 + (w - 310) / 2 - tw / 2, 20, "ECO WARRIOR", new Color(46, 204, 113));
            g2d.setColor(new Color(160, 185, 170));
            IsometricRenderer.PixelFont.drawString(g2d, 110 + (w - 310) / 2 - tw / 2, 44, "Forest Protection Simulator", new Color(160, 185, 170));
        }

        /** Komposisi pixel kecil: pohon + bom + daun. */
        private void drawRetroArt(Graphics2D g2d, int cx, int cy) {
            // pohon pixel kiri
            int tx = cx - 22;
            drawPixelTree(g2d, tx, cy + 20, 1.1);
            // bom pixel kanan
            int bx = cx + 22;
            g2d.setColor(new Color(160, 34, 24));
            g2d.fillRect(bx - 8, cy - 2, 8, 12);
            g2d.setColor(new Color(241, 196, 15));
            g2d.fillRect(bx - 4, cy - 12, 4, 4);
            g2d.fillRect(bx + 2, cy - 14, 4, 4);
            g2d.setColor(new Color(80, 255, 80));
            g2d.fillOval(bx - 1, cy - 12, 4, 4);
        }
    }

    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
                g2d.setColor(new Color(18, 28, 22, 240));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                // garis tanah pixel
                g2d.setColor(new Color(55, 170, 90));
                g2d.fillRect(0, getHeight() - 4, getWidth(), 4);
            }
        };
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(28, 24, 24, 24));

        // Judul card (pixel font + frame retro)
        RetroTitleCard titleCard = new RetroTitleCard();
        titleCard.setPreferredSize(new Dimension(340, 120));
        panel.add(titleCard);
        panel.add(Box.createRigidArea(new Dimension(0, 18)));

        // Input username
        JLabel lblUsername = new JLabel("Masukkan Username Pemain:");
        lblUsername.setFont(new Font("Monospaced", Font.BOLD, 13));
        lblUsername.setForeground(GameConfig.COLOR_TEXT_LIGHT);
        lblUsername.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(lblUsername);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));

        tfUsername = new JTextField();
        tfUsername.setFont(new Font("Monospaced", Font.PLAIN, 15));
        tfUsername.setBackground(new Color(30, 42, 36));
        tfUsername.setForeground(Color.WHITE);
        tfUsername.setCaretColor(GameConfig.COLOR_ACCENT_GREEN);
        tfUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113, 100), 2),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        tfUsername.setMaximumSize(new Dimension(330, 42));
        panel.add(tfUsername);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));

        rankPreviewLabel = new JLabel("🌱 Rank: Ranger Recruit (Achievement: 0 pts)");
        rankPreviewLabel.setFont(new Font("Monospaced", Font.ITALIC, 12));
        rankPreviewLabel.setForeground(GameConfig.COLOR_TEXT_MUTED);
        rankPreviewLabel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(rankPreviewLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 14)));

        btnPlay = new ModernButton("▶  MULAI BERMAIN", GameConfig.COLOR_ACCENT_GREEN, GameConfig.COLOR_ACCENT_HOVER);
        btnPlay.setPreferredSize(new Dimension(330, 46));
        btnPlay.setMaximumSize(new Dimension(330, 46));
        btnPlay.setFont(new Font("Monospaced", Font.BOLD, 15));
        btnPlay.addActionListener(e -> { if (playListener != null) playListener.actionPerformed(e); });
        panel.add(btnPlay);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));

        btnRefresh = new ModernButton("⟳  Refresh Leaderboard", new Color(44, 62, 80), new Color(52, 73, 94));
        btnRefresh.setMaximumSize(new Dimension(330, 36));
        btnRefresh.addActionListener(e -> { if (refreshListener != null) refreshListener.actionPerformed(e); });
        panel.add(btnRefresh);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));

        btnHowToPlay = new ModernButton("❓  Cara Bermain & Buff", new Color(39, 55, 70), new Color(52, 73, 94));
        btnHowToPlay.setMaximumSize(new Dimension(330, 36));
        btnHowToPlay.addActionListener(e -> new HowToPlayDialog(this).setVisible(true));
        panel.add(btnHowToPlay);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));

        btnAbout = new ModernButton("ℹ  Tentang Program", new Color(39, 55, 70), new Color(52, 73, 94));
        btnAbout.setMaximumSize(new Dimension(330, 36));
        btnAbout.addActionListener(e -> new AboutDialog(this).setVisible(true));
        panel.add(btnAbout);
        panel.add(Box.createVerticalGlue());

        SoundControlPanel soundPanel = new SoundControlPanel();
        soundPanel.setMaximumSize(new Dimension(330, 52));
        panel.add(soundPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        dbStatusLabel = new JLabel("● Memeriksa koneksi database...");
        dbStatusLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));
        dbStatusLabel.setForeground(Color.ORANGE);
        dbStatusLabel.setAlignmentX(CENTER_ALIGNMENT);
        panel.add(dbStatusLabel);

        return panel;
    }

    private JPanel buildRightPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));

        // header pixel font
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        JLabel tblTitle = new JLabel("🏆  PAPAN PERINGKAT  ACHIEVEMENT");
        tblTitle.setFont(new Font("Monospaced", Font.BOLD, 16));
        tblTitle.setForeground(new Color(241, 196, 15));
        headerPanel.add(tblTitle, BorderLayout.NORTH);

        JLabel tblSubtitle = new JLabel("Skor bertambah tiap sesi, nilai ngumpulnya!" );
        tblSubtitle.setFont(new Font("Monospaced", Font.PLAIN, 11));
        tblSubtitle.setForeground(GameConfig.COLOR_TEXT_MUTED);
        headerPanel.add(tblSubtitle, BorderLayout.SOUTH);

        String[] columns = {"#", "Username", "Achievement (Skor)", "Destroyer", "Fire", "Rank"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        achievementTable = new ModernTable(tableModel);
        achievementTable.getColumnModel().getColumn(0).setPreferredWidth(36);
        achievementTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        achievementTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        achievementTable.getColumnModel().getColumn(3).setPreferredWidth(110);
        achievementTable.getColumnModel().getColumn(4).setPreferredWidth(90);
        achievementTable.getColumnModel().getColumn(5).setPreferredWidth(150);

        JScrollPane scrollPane = new JScrollPane(achievementTable);
        scrollPane.setBackground(new Color(24, 34, 28));
        scrollPane.getViewport().setBackground(new Color(24, 34, 28));
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 204, 113, 80), 1),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));

        JPanel legendPanel = buildRankLegend();

        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(legendPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildRankLegend() {
        JPanel panel = new JPanel(new java.awt.GridBagLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        java.awt.GridBagConstraints gbc = new java.awt.GridBagConstraints();
        gbc.insets = new java.awt.Insets(2, 8, 2, 8);
        gbc.gridy = 0;
        JLabel legendTitle = new JLabel("Buff Rank Sistem (berdasarkan Total Achievement):");
        legendTitle.setFont(new Font("Monospaced", Font.BOLD, 12));
        legendTitle.setForeground(GameConfig.COLOR_TEXT_LIGHT);
        gbc.gridx = 0; gbc.gridwidth = 5;
        panel.add(legendTitle, gbc);
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        for (RankTier tier : RankTier.values()) {
            JLabel lbl = new JLabel("● " + tier.getDisplayName() + " (" + tier.getMinScore() + "+)");
            lbl.setFont(new Font("Monospaced", Font.PLAIN, 11));
            lbl.setForeground(tier.getBadgeColor());
            panel.add(lbl, gbc);
            gbc.gridx++;
        }
        return panel;
    }

    private void addInfoLabel(JPanel panel, String text, Color color, int style) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Monospaced", style, 12));
        lbl.setForeground(color);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(lbl);
    }

    private void updateRankPreview() {
        rankPreviewLabel.setText("🌱 Rank: (tekan Play untuk memuat data achievement)");
    }

    public void updateRankPreviewForUser(Achievement ach) {
        if (ach == null) {
            rankPreviewLabel.setText("🌱 Pemain baru — Rank: Ranger Recruit");
            rankPreviewLabel.setForeground(GameConfig.COLOR_TEXT_MUTED);
        } else {
            RankTier tier = ach.getRankTier();
            rankPreviewLabel.setText("🏆 " + tier.getDisplayName() + " — Achievement: " + ach.getAchievement() + " pts (Speed ×" + tier.getSpeedMultiplier() + ")");
            rankPreviewLabel.setForeground(tier.getBadgeColor());
        }
    }

    @Override
    public void displayAchievements(List<Achievement> list) {
        tableModel.setRowCount(0);
        int rank = 1;
        for (Achievement ach : list) {
            tableModel.addRow(new Object[]{
                rank++,
                ach.getUsername(),
                ach.getAchievement(),
                ach.getDestroyer(),
                ach.getFire(),
                ach.getRankTier().getDisplayName()
            });
        }
    }

    @Override
    public String getUsernameInput() {
        return tfUsername.getText().trim();
    }

    @Override
    public void setUsernameInput(String username) {
        tfUsername.setText(username);
    }

    @Override
    public void showMessage(String message, String title, int messageType) {
        JOptionPane.showMessageDialog(this, message, title, messageType);
    }

    @Override
    public void setDatabaseStatus(String text, boolean isConnected) {
        dbStatusLabel.setText("● " + text);
        dbStatusLabel.setForeground(isConnected ? new Color(46, 204, 113) : Color.ORANGE);
    }

    public void setPlayListener(ActionListener listener) {
        this.playListener = listener;
    }

    public void setRefreshListener(ActionListener listener) {
        this.refreshListener = listener;
    }

    public void triggerRankPreviewUpdate(Achievement ach) {
        updateRankPreviewForUser(ach);
    }
}
