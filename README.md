# ECO WARRIOR (TMD DPBO)

Aplikasi desktop game **Eco Warrior** berbasis **Java Swing** dan **MySQL** dengan pola arsitektur **MVP (Model-View-Presenter)** murni tanpa Maven/Gradle.

## Struktur Proyek
- `src/Main.java`: Entry point aplikasi (menginisialisasi `MenuFrame` pada Swing EDT).
- `src/model/`: Entitas domain (`PlayerAchievement`, `GameEntity`, `EcoWarrior`, `Destroyer`, `FirePoint`, `WaterProjectile`), koneksi JDBC (`DBConnection`), `DataAccessException`, dan `AchievementRepository`.
- `src/presenter/`: Logika bisnis, kalkulasi jarak Euclidean, deteksi tabrakan, game loop `Thread`/`Runnable` (`GamePresenter`), serta validasi & manajemen menu (`MenuPresenter`).
- `src/view/`: Kontrak MVP (`MenuViewContract`, `GameViewContract`), GUI Swing (`MenuFrame`, `GamePanel`), pemuat sprite (`SpriteLoader`), dan pengelola audio (`AudioManager`).
- `schema.sql`: Skrip SQL pembuatan database `eco_warrior_db`, tabel `tachievement`, dan 3 data dummy awal.
- `lib/`: Tempat meletakkan library eksternal `mysql-connector-j.jar`.
- `assets/`: Berisi `spritesheet.png` dan `audio/*.wav`.

## Kredit Aset
1. **Aset Gambar (`assets/spritesheet.png`)**:
   - Paket sprite 64-bit *Eco Warrior* yang disiapkan oleh pembuat proyek untuk keperluan Tugas Masa Depan (TMD) DPBO (mencakup Bunker Eco Warrior, Bunker Destroyer, pion Eco Warrior, pion Destroyer, animasi api, proyektil air, elemen UI/HUD, dan tile lingkungan).
   - Dilengkapi mekanisme *fallback* vektor `Graphics2D` di `SpriteLoader.java` apabila file gambar tidak tersedia.
2. **Aset Audio (`assets/audio/*.wav`)**:
   - Musik latar instrumental (`bgm.wav`) dan efek suara (`water_shot.wav`, `fire_extinguish.wav`, `destroyer_down.wav`) disintesis secara prosedural menggunakan API standar Java (`javax.sound.sampled`) oleh `AudioManager.java`, sehingga 100% legal dan bebas hak cipta pihak ketiga.

## Asumsi-Asumsi Permainan
1. **Database & Akun**:
   - Tabel `tachievement` memiliki kolom `username` (PRIMARY KEY), `destroyer`, `fire`, dan `achievement`.
   - `Username` wajib diisi saat menekan tombol `Play`. Jika belum terdaftar, sistem membuat baris baru dengan nilai awal `0`; jika sudah ada, sistem mengambil total `achievement` sebelumnya tanpa duplikasi.
   - Akumulasi skor sesi disimpan ke database saat tombol `SPACE` ditekan, jendela permainan ditutup, atau kondisi *Game Over* tercapai.
2. **Mekanik & Skor**:
   - `Destroyer` muncul otomatis dari Bunker Destroyer (kiri bawah) dan bergerak menuju area hutan untuk menyalakan `FirePoint`.
   - `EcoWarrior` muncul otomatis dari Bunker Eco Warrior (kanan bawah).
   - Klik mouse pada `Destroyer` atau `FirePoint` akan memilih `EcoWarrior` aktif terdekat berdasarkan jarak Euclidean untuk menembakkan `WaterProjectile`.
   - Memadamkan 1 `FirePoint` menambah `fire` (+1) dan `achievement` (+10); melumpuhkan 1 `Destroyer` (2 hit) menambah `destroyer` (+1) dan `achievement` (+25).
3. **Tier Bonus (Progresi)**:
   - Setiap kelipatan `500` total `achievement` akumulatif menaikkan `Bonus Lv` (+1) pada sesi berikutnya: meningkatkan kecepatan `WaterProjectile`, mempercepat interval spawn `EcoWarrior`, dan menambah kapasitas maksimal `EcoWarrior` aktif.
4. **Kondisi Game Over**:
   - Kesehatan Hutan (*Forest Health*) diukur dari jumlah titik api aktif (4 ikon hati di HUD kiri atas). Jika titik api aktif mencapai batas maksimal (`15`), hutan habis terbakar (`Forest Health: 0%`) dan memicu layar *Game Over* sebelum kembali ke `MenuFrame`.

## Kompilasi & Eksekusi Manual
1. Jalankan `schema.sql` di MySQL Server Anda.
2. Pastikan `mysql-connector-j.jar` berada di folder `lib/`.
3. Kompilasi dan jalankan dari root folder `TMD`:
   ```powershell
   mkdir out
   javac -d out -cp "lib/*" -sourcepath src src/Main.java src/model/*.java src/presenter/*.java src/view/*.java
   java -cp "out;lib/*" Main
   ```
   *(Hapus folder `out/` sebelum mengompres proyek menjadi `.zip` untuk pengumpulan agar tidak ada file `.class`.)*
