/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package model;

/**
 * Entitas data pemain yang merepresentasikan satu baris pada tabel tachievement.
 */
public class PlayerAchievement {
    // Nama unik pemain (PRIMARY KEY)
    private final String username;
    // Total destroyer yang berhasil dilumpuhkan
    private final int destroyer;
    // Total titik api yang berhasil dipadamkan
    private final int fire;
    // Total skor achievement akumulatif pemain
    private final int achievement;

    // Konstruktor untuk menginisialisasi data achievement pemain
    public PlayerAchievement(String username, int destroyer, int fire, int achievement) {
        this.username = username;
        this.destroyer = destroyer;
        this.fire = fire;
        this.achievement = achievement;
    }

    // Mengambil username pemain
    public String getUsername() {
        return username;
    }

    // Mengambil jumlah destroyer yang dilumpuhkan
    public int getDestroyer() {
        return destroyer;
    }

    // Mengambil jumlah api yang dipadamkan
    public int getFire() {
        return fire;
    }

    // Mengambil total skor achievement
    public int getAchievement() {
        return achievement;
    }
}
