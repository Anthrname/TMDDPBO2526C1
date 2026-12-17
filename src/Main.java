/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */

import view.MenuFrame;

import javax.swing.SwingUtilities;

/**
 * Kelas utama (entry point) yang hanya bertugas menginisialisasi tampilan awal (MenuFrame) pada Swing EDT.
 */
public class Main {
    // Titik masuk program Java
    public static void main(String[] args) {
        // Menjalankan pembuatan GUI di Event Dispatch Thread agar thread-safe
        SwingUtilities.invokeLater(() -> {
            MenuFrame menuFrame = new MenuFrame();
            menuFrame.setVisible(true);
        });
    }
}
