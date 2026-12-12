# Architecture Decision Records — PX-Files

## ADR-001: Kotlin + Jetpack Compose Native (Bukan Flutter)
- **Konteks:** PX-Files membutuhkan akses langsung ke `MANAGE_EXTERNAL_STORAGE`, Binder IPC `Shizuku.UserService`, `DocumentFile` (SAF), proses `su`, `ForegroundService`, serta ukuran APK seminimal mungkin (`arm64-v8a` + R8).
- **Keputusan:** Menggunakan Kotlin + Jetpack Compose + Material 3 + Coroutines sesuai standar `px-standards/ANDROID-ENGINEERING.md`.
- **Konsekuensi:** Akses API sistem Android bersifat langsung tanpa lapisan *MethodChannel*, ukuran APK tetap kecil (<6 MB target MVP), dan konsisten penuh dengan `PX-Clone`, `PX-Player`, dan `PX-Net`.

## ADR-002: Abstraksi Tunggal `PxFileSystem` dengan `AccessTierResolver`
- **Konteks:** Android 11–16 membatasi akses langsung ke `/Android/data` dan `/Android/obb`, sementara SD Card eksternal dan partisi root membutuhkan mekanisme berbeda.
- **Keputusan:** Semua layar UI dan operasi berkas hanya berbicara dengan antarmuka `PxFileSystem`. `AccessTierResolver` memilih backend (`Local`, `Shizuku`, `SAF`, `Root`, atau `Remote`) secara transparan berdasarkan path dan izin aktif.
- **Konsekuensi:** UI Explorer, Copy/Move lintas sumber (misalnya dari `/Android/data` ke `/Download`), dan pengujian unit menjadi jauh lebih bersih.

## ADR-003: Shizuku sebagai Jalur Utama Akses `/Android/data` Tanpa Root
- **Konteks:** Pada Android 13–16, celah SAF standar untuk membuka root `/Android/data` semakin diperketat oleh Google.
- **Keputusan:** Mengintegrasikan `dev.rikka.shizuku:api` dan `provider` (`13.1.5`) untuk menjalankan `ShizukuFileService` pada hak akses shell (`UID 2000`), sambil tetap menyediakan SAF sebagai fallback.
- **Konsekuensi:** Pengguna non-root tetap dapat membaca, menyalin, memindah, dan menghapus isi `/Android/data` dan `/Android/obb` selama Shizuku aktif.

## ADR-004: Operasi Berkas Berat Melalui `FileOpsForegroundService`
- **Konteks:** Penyalinan file video berukuran bergiga-giga atau ribuan file kecil bisa terputus jika hanya dijalankan di `ViewModelScope` saat pengguna berpindah aplikasi.
- **Keputusan:** Menjalankan antrean operasi berkas (`Copy`, `Move`, `Delete`, `Extract`, `Compress`) melalui `ForegroundService` dengan notifikasi progres dan tombol batal.
- **Konsekuensi:** Operasi besar tetap aman berjalan di latar belakang, membutuhkan izin `POST_NOTIFICATIONS` (Android 13+) untuk menampilkan status progres.

## ADR-005: Penyimpanan Konfigurasi JSON Berversi (`.pxfiles`)
- **Konteks:** Konfigurasi bookmark, preferensi tampilan, tema, bahasa, dan profil server perlu mudah dicadangkan dan dimigrasi lintas versi.
- **Keputusan:** Menyimpan metadata dalam JSON lokal dengan `schemaVersion = 1` dan pembacaan defensif (`opt*`), sesuai standar PX Suite.
- **Konsekuensi:** Tidak membutuhkan dependensi database Room yang menambah ukuran APK untuk kebutuhan konfigurasi ringan; kredensial server jaringan pada v0.3.0 akan dienkripsi menggunakan Android Keystore sebelum disimpan.

## ADR-006: Proteksi Keamanan Path & Zip Slip Wajib
- **Konteks:** Ekstraksi arsip dari sumber tidak dikenal berpotensi menimpa file di luar direktori tujuan melalui segmen `../`.
- **Keputusan:** Setiap target path ekstraksi arsip wajib dinormalisasi (`canonicalPath`) dan diverifikasi berada di dalam direktori tujuan melalui utilitas `PathSafety`.
- **Konsekuensi:** Mencegah kerentanan Zip Slip sejak rilis pertama dan mudah diuji lewat unit test.
