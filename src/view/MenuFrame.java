/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package view;

import model.AchievementRepository;
import model.PlayerAchievement;
import presenter.MenuPresenter;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * JFrame tampilan menu awal yang menampilkan judul, input username, tabel tachievement, cerita, dan kontrol audio.
 */
public class MenuFrame extends JFrame implements MenuViewContract {
    // Urutan kolom tabel tachievement sesuai spesifikasi tampilan
    private static final String[] TABLE_COLUMNS = {"Username", "Achievement", "Destroyer", "Fire"};

    // Presenter, model tabel, komponen input/audio, serta pemuat ikon 64-bit
    private final MenuPresenter presenter;
    private final DefaultTableModel tableModel;
    private final JTextField usernameField;
    private final JSlider volumeSlider;
    private final JCheckBox muteBox;
    private final AudioManager audioManager = AudioManager.getInstance();
    private final SpriteLoader spriteLoader = new SpriteLoader();

    // Konstruktor MenuFrame: menyusun tata letak GUI, memuat data tabel, dan menyalakan BGM
    public MenuFrame() {
        this.presenter = new MenuPresenter(this, new AchievementRepository());

        setTitle("ECO WARRIOR");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 580);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        root.setBackground(new Color(240, 248, 242));

        // Header + Username input
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setOpaque(false);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        titleRow.setOpaque(false);

        ImageIcon treeIcon = toScaledIcon(spriteLoader.getHealthyTrees()[1], 32, 34);
        ImageIcon trophyIcon = toScaledIcon(spriteLoader.getTrophyIcon(), 32, 28);
        if (treeIcon != null) {
            titleRow.add(new JLabel(treeIcon));
        }

        JLabel titleLabel = new JLabel("ECO WARRIOR", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        titleLabel.setForeground(new Color(26, 94, 48));
        titleRow.add(titleLabel);

        if (trophyIcon != null) {
            titleRow.add(new JLabel(trophyIcon));
        }
        topPanel.add(titleRow, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        inputPanel.setOpaque(false);
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        usernameField = new JTextField(18);
        usernameField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        inputPanel.add(userLabel);
        inputPanel.add(usernameField);
        topPanel.add(inputPanel, BorderLayout.CENTER);

        JTextArea storyArea = new JTextArea(
                "Cerita: Bunker Destroyer terus mengirim perusak untuk membakar hutan! "
                        + "Klik Destroyer atau Titik Api agar Eco Warrior terdekat menembakkan air.\n"
                        + "Tier Bonus: Setiap kelipatan 500 total Achievement menaikkan Bonus Lv "
                        + "(+kecepatan tembakan air, +kecepatan spawn, & +kapasitas Eco Warrior)."
        );
        storyArea.setEditable(false);
        storyArea.setLineWrap(true);
        storyArea.setWrapStyleWord(true);
        storyArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        storyArea.setBackground(new Color(224, 240, 228));
        storyArea.setForeground(new Color(24, 68, 38));
        storyArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(145, 195, 155)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        topPanel.add(storyArea, BorderLayout.SOUTH);

        root.add(topPanel, BorderLayout.NORTH);

        // Scrollable tachievement table
        tableModel = new DefaultTableModel(TABLE_COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(
                table,
                JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );
        scrollPane.setPreferredSize(new Dimension(600, 240));
        root.add(scrollPane, BorderLayout.CENTER);

        // Bottom controls: Play / Quit + Volume
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setOpaque(false);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 6));
        buttonPanel.setOpaque(false);

        JButton playButton = new JButton("Play");
        playButton.setPreferredSize(new Dimension(132, 38));
        playButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        playButton.setBackground(new Color(42, 135, 68));
        playButton.setForeground(Color.WHITE);
        ImageIcon playIcon = toScaledIcon(spriteLoader.getWaterDrop(), 20, 22);
        if (playIcon != null) {
            playButton.setIcon(playIcon);
            playButton.setIconTextGap(8);
        }
        playButton.addActionListener(e -> presenter.onPlayClicked(usernameField.getText()));

        JButton quitButton = new JButton("Quit");
        quitButton.setPreferredSize(new Dimension(132, 38));
        quitButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        quitButton.setBackground(new Color(185, 58, 58));
        quitButton.setForeground(Color.WHITE);
        ImageIcon quitIcon = toScaledIcon(spriteLoader.getFireIcon(), 18, 22);
        if (quitIcon != null) {
            quitButton.setIcon(quitIcon);
            quitButton.setIconTextGap(8);
        }
        quitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(playButton);
        buttonPanel.add(quitButton);
        bottomPanel.add(buttonPanel, BorderLayout.NORTH);

        JPanel audioPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 2));
        audioPanel.setOpaque(false);
        JLabel volLabel = new JLabel("Volume:");
        volumeSlider = new JSlider(0, 100, (int) (audioManager.getVolume() * 100));
        volumeSlider.setOpaque(false);
        volumeSlider.setPreferredSize(new Dimension(150, 24));
        volumeSlider.addChangeListener(e -> audioManager.setVolume(volumeSlider.getValue() / 100.0f));

        muteBox = new JCheckBox("Mute", audioManager.isMuted());
        muteBox.setOpaque(false);
        muteBox.addActionListener(e -> audioManager.setMuted(muteBox.isSelected()));

        audioPanel.add(volLabel);
        audioPanel.add(volumeSlider);
        audioPanel.add(muteBox);
        bottomPanel.add(audioPanel, BorderLayout.SOUTH);

        root.add(bottomPanel, BorderLayout.SOUTH);
        setContentPane(root);

        audioManager.startMenuBgm();
        presenter.loadAchievements();
    }

    // Mengisi ulang baris JTable dengan daftar achievement terbaru dari database
    @Override
    public void displayAchievements(List<PlayerAchievement> achievements) {
        tableModel.setRowCount(0);
        for (PlayerAchievement item : achievements) {
            tableModel.addRow(new Object[]{
                    item.getUsername(),
                    item.getAchievement(),
                    item.getDestroyer(),
                    item.getFire()
            });
        }
    }

    // Menampilkan dialog peringatan jika input tidak valid
    @Override
    public void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    // Menampilkan dialog error jika terjadi kegagalan koneksi/query database
    @Override
    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
    }

    // Menyembunyikan menu, membuka JFrame kanvas permainan, dan me-refresh tabel saat kembali
    @Override
    public void openGame(PlayerAchievement player) {
        setVisible(false);

        JFrame gameFrame = new JFrame("ECO WARRIOR - Player: " + player.getUsername());
        gameFrame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        GamePanel gamePanel = new GamePanel(player, () -> {
            gameFrame.dispose();
            volumeSlider.setValue((int) (audioManager.getVolume() * 100));
            muteBox.setSelected(audioManager.isMuted());
            presenter.loadAchievements();
            setVisible(true);
            toFront();
        });

        gameFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                gamePanel.requestStop();
            }
        });

        gameFrame.setContentPane(gamePanel);
        gameFrame.pack();
        gameFrame.setLocationRelativeTo(null);
        gameFrame.setVisible(true);

        gamePanel.startGameLoop();
    }

    // Mengubah ukuran BufferedImage menjadi ImageIcon untuk komponen tombol/label Swing
    private ImageIcon toScaledIcon(BufferedImage img, int w, int h) {
        if (img == null) {
            return null;
        }
        return new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH));
    }
}
