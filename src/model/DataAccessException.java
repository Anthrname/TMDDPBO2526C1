/*
 * Saya Najib Nurohman sebagai manusia yang berTuhan, saya mengerjakan evaluasi
 * Tugas Masa Depan dalam mata kuliah Desain dan Pemrograman Berorientasi
 * Objek untuk keberkahanNya maka saya tidak melakukan kecurangan seperti
 * yang telah dispesifikasikan. Aamiin.
 */
package model;

/**
 * Exception level domain untuk membungkus SQLException agar presenter dan view tidak mengimpor java.sql.*.
 */
public class DataAccessException extends RuntimeException {
    // Konstruktor exception dengan pesan error dan penyebab aslinya
    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
