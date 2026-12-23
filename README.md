# SakuOjol

## Deskripsi
**SakuOjol** adalah aplikasi Android untuk membantu pengemudi ojek online (ojol) mencatat pemasukan dan pengeluaran harian lintas metode pembayaran (Tunai, E-Wallet, dan E-Banking), memantau laba bersih harian, serta menyiapkan dana servis rutin kendaraan.

## Fitur
- **Beranda Dashboard Laba Bersih:** ringkasan laba bersih hari ini, total pemasukan, total pengeluaran, progres tabungan servis, dan tombol aksi cepat.
- **Catat Transaksi Cepat:** input pemasukan/pengeluaran dengan pilihan metode pembayaran (Tunai, E-Wallet, E-Banking), kategori cepat (Orderan, Tips, Parkir, Bensin, Makan, Lainnya), dan catatan opsional.
- **Pos Tabungan Servis Rutin:** target dana servis, progress bar persentase terkumpul, toggle alokasi otomatis harian, form setor dan ubah target, serta riwayat setoran.
- **Riwayat & Rekap Transaksi:** daftar transaksi scrollable dengan filter periode (Harian, Mingguan, Bulanan), ringkasan nominal, dan tombol hapus item.

## Teknologi
- Kotlin
- Jetpack Compose & Material 3
- ViewModel & StateFlow
- SharedPreferences + JSON (penyimpanan lokal)
- JUnit (unit testing)
- Git & GitHub

## Cara Menjalankan
1. Clone repository ini: `git clone https://github.com/200605110182-maker/SakuOjol.git`
2. Buka folder `SakuOjol` di **Android Studio**, tunggu **Gradle Sync** selesai.
3. Hubungkan HP Android (aktifkan **USB debugging**) atau emulator, lalu klik **Run**.
4. Unit test: `.\gradlew.bat testDebugUnitTest`
5. Build APK debug: `.\gradlew.bat assembleDebug`

## Anggota Tim & Kontribusi
- **Muhammad Fathoni Ariyadi (200605110182)** — Dikerjakan secara mandiri: perancangan wireframe/UI, implementasi Jetpack Compose & Material 3, navigasi 4 layar, arsitektur `ViewModel`/`StateFlow`, penyimpanan lokal, unit testing, build APK, pengelolaan repository GitHub, dan dokumentasi.

## Tautan Penting
- **Folder Google Drive (Laporan, Video Demo, & APK):** https://drive.google.com/drive/folders/1BlPm20f6NjzZtRZYggQ49ZS_WchWWkdb?usp=sharing
