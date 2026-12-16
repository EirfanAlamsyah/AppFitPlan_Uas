# FitPlan (upgrade)

Project Android native berbasis Java + XML.

## Peningkatan pada versi ini
- Memulihkan komponen dasar `BaseActivity` yang digunakan semua halaman.
- Menambahkan `RingView` untuk indikator target mingguan pada beranda.
- Menambahkan `Ui.screen()` sebagai kerangka halaman bersama dengan navigasi bawah.
- Membuat ulang layout `activity_jadwal.xml` karena file layout yang dirujuk `JadwalActivity` tidak tersedia pada arsip awal.
- Menyatukan warna utama menjadi hijau-teal, latar lembut, kartu bersudut lebih halus, dan jarak antarkomponen yang lebih konsisten.
- Mengubah nama aplikasi menjadi **FitPlan**.

## Cara membuka
1. Ekstrak ZIP.
2. Buka folder project `fitplan` melalui Android Studio.
3. Tunggu Gradle Sync selesai.
4. Jalankan aplikasi pada emulator atau perangkat Android.

## Catatan validasi
XML telah diperiksa dan seluruh file XML pada `app/src/main` dapat diparse. Build Gradle belum dapat dijalankan di lingkungan pengerjaan karena Gradle Wrapper perlu mengunduh Gradle 9.6.0, sementara koneksi jaringan tidak tersedia. Karena itu, lakukan Gradle Sync dan Build Project di Android Studio sebelum memasang APK.

## Pembaruan terbaru
- **Dihapus:** layar Komunitas beserta Tantangan dan Smartwatch (`CommunityActivity`, tile beranda, tombol di Profil, entri manifest, `KEY_TANTANGAN`).
- **Mode tampilan:** pilihan Terang / Gelap di Profil berfungsi dan tersimpan. Warna dipindah ke `res/values/colors.xml` (terang) dan `res/values-night/colors.xml` (gelap); `Ui.init()` memuat warna sesuai mode aktif.
- **Foto profil:** tambah, ganti, dan hapus di halaman Profil (pemilih foto bawaan Android, tanpa izin tambahan). Foto dipotong persegi, diperkecil 512 px, disimpan di penyimpanan internal aplikasi.
- **Nama aplikasi:** diubah menjadi **FitPlan** (nama di launcher, halaman Profil).
- **Profil:** tombol Ganti/Hapus Foto digabung menjadi **Edit Foto** (menu Ganti / Hapus). Nama yang tersimpan tampil sebagai teks dengan tombol **Edit Nama**.
- **Tampilan:** opsi "Sistem" dihapus; tersisa Terang (bawaan) dan Gelap.

- **Penyelarasan akhir:** sisa kode smartwatch (`WearableExtender`) dihapus dari notifikasi pengingat; tombol Komunitas pada layout lama `activity_main.xml` dihapus; teks versi di Profil menjadi v1.1 (sesuai `versionName`).
