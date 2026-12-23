# SakuOjol

Aplikasi Android pencatatan pemasukan, pengeluaran tunai/non-tunai, dan tabungan servis rutin khusus driver ojek online (ojol).

**Disusun oleh:** Muhammad Fathoni Ariyadi (`200605110182`)  
**Mata Kuliah:** Pemrograman Mobile — Project UAS  

## Fitur Utama
1. **Beranda (Dashboard):** Ringkasan laba bersih hari ini, total pemasukan, pengeluaran, dan progress tabungan servis rutin.
2. **Catat Transaksi:** Form cepat untuk mencatat pemasukan/pengeluaran (`Tunai`, `E-Wallet`, `E-Banking`) dengan kategori cepat (`Orderan`, `Tips`, `Parkir`, `Bensin`, `Makan`, `Lainnya`).
3. **Pos Servis Rutin:** Atur target dana servis motor (mis. ganti oli/kampas rem), aktifkan alokasi harian otomatis, tambah setoran manual, dan lihat riwayat setoran.
4. **Riwayat & Rekap:** Filter harian, mingguan, dan bulanan lengkap dengan ringkasan laba bersih serta daftar transaksi (`LazyColumn`) yang bisa dihapus.

## Arsitektur & Teknologi
- **Bahasa:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Navigasi:** Multi-screen navigation dengan Bottom Navigation Bar (`Beranda`, `Catat`, `Servis`, `Riwayat`)
- **State Management:** `ViewModel` + `StateFlow` (`SakuOjolViewModel`)
- **Penyimpanan Data Lokal:** `SharedPreferences` + JSON (`LocalRepository`)
- **Unit Test:** JUnit (`SakuOjolLogicTest.kt`)

## Cara Menjalankan
1. Buka project `SakuOjol` di Android Studio.
2. Tunggu Gradle sync selesai.
3. Jalankan aplikasi di perangkat/emulator atau lihat preview di `MainActivity.kt` (mode `Split`).
4. Jalankan unit test dengan `.\gradlew.bat testDebugUnitTest`.
