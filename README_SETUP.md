# Leleku — Project Android Kotlin

Project ini berisi source code aplikasi Leleku dengan package `com.example.lelesmart`.

## Fitur yang tersedia

- Splash screen dan login lokal.
- Home: ringkasan jumlah kolam aktif dan daftar kartu kolam yang dapat dibuka untuk melihat detail.
- Kolam: tambah, edit, dan hapus kolam; field FCR ditampilkan read-only dari hasil kalkulasi.
- Kalkulasi FCR: pilih kolam, masukkan total pakan, berat bibit awal, dan berat panen; hasil dihitung otomatis dan ditampilkan dengan indikator status.
- Laporan finansial: biaya pakan, biaya bibit, biaya lain, pendapatan, laba bersih, serta ekspor PDF dan XLSX.
- Profil: nama, lokasi, foto profil yang dapat dipilih dari perangkat, dan logout.
- Bottom Navigation: Home, Kolam, FCR, Laporan, Profil.
- Chat AI merupakan fitur tambahan dan memerlukan konfigurasi API sendiri.

## Cara membuka di Android Studio

1. Ekstrak ZIP ke folder biasa, misalnya `D:\AndroidProjects\Leleku`.
2. Buka Android Studio, pilih **Open**.
3. Pilih folder utama `Leleku` — folder yang berisi `settings.gradle.kts`, `build.gradle.kts`, dan `app`.
4. Jika ditanya apakah project dipercaya, pilih **Trust Project**.
5. Tunggu Gradle Sync selesai. Pastikan koneksi internet aktif agar Gradle dan dependency dapat diunduh.
6. Jika Android Studio meminta SDK, buka SDK Manager dan pasang **Android SDK Platform 36** serta Android SDK Build-Tools yang direkomendasikan.
7. Setelah Sync berhasil, pilih perangkat/emulator lalu tekan **Run**.

## Versi build

- Android Gradle Plugin: 8.13.2
- Kotlin Android Plugin: 2.3.20
- Gradle Wrapper: 9.3.0
- compileSdk / targetSdk: 36
- minSdk: 23
- Java target: 17

## Login demo

Login masih bersifat lokal untuk demo/praktikum, bukan autentikasi server. Masukkan nama pengguna, lokasi (opsional), dan kata sandi minimal 4 karakter.

## Catatan data

Repository kolam saat ini menggunakan `LiveData` di memori. Data kolam dan FCR akan kembali kosong jika aplikasi ditutup paksa atau proses aplikasi dimulai ulang. Untuk penggunaan produksi, sambungkan repository ke Room/database.

## Konfigurasi Chat AI (opsional)

Fitur Chat AI tidak diperlukan untuk menjalankan fitur Home, Kolam, FCR, Laporan, atau Profil. Jika ingin mengaktifkan AI:

1. Buat file `local.properties` di folder utama project (sejajar dengan `settings.gradle.kts`).
2. Isi `AI_API_KEY=API_KEY_MILIKMU` dan, bila perlu, `AI_BASE_URL=https://api.anthropic.com/v1/messages`.
3. Sync/build ulang.

Jangan membagikan API key atau mengunggah `local.properties`. Untuk aplikasi produksi, simpan API key di backend/proxy, bukan di APK.
