# PRD — PX-Files

## 1. Latar Belakang

File manager bawaan Android dan sebagian besar file manager populer di Play Store memiliki keterbatasan yang mengganggu pengguna *power-user*: penuh iklan dan tracker, ukuran APK membengkak, lambat saat memindai folder besar, atau terblokir saat membuka direktori penting seperti `/Android/data` dan `/Android/obb` pada Android 11–16. Selain itu, pengguna yang memiliki *homeserver* atau NAS membutuhkan cara cepat untuk mengakses berkas lokal maupun jaringan (SMB/SFTP/WebDAV) serta meneruskannya langsung ke pemutar media seperti **PX-Player**.

**PX-Files** hadir sebagai file manager Android open-source yang ringan (`arm64-v8a` + R8), bebas iklan, bertema AMOLED `#000000`, mulus di 120Hz/144Hz, dan dirancang dengan **Multi-Tier Filesystem Engine** agar dapat mengakses seluruh penyimpanan perangkat (Internal, SD Card, USB OTG, `/Android/data`, `/Android/obb`, hingga Root `/`) maupun server jaringan lokal dalam satu antarmuka yang bersih.

## 2. Target Pengguna

- Pengguna Android (Android 8–16, non-root maupun root) yang membutuhkan akses penuh ke seluruh berkas perangkat termasuk `/Android/data` dan `/Android/obb`.
- Pengguna *power-user* yang rutin mengelola arsip, membersihkan penyimpanan besar, memeriksa hash berkas, atau melakukan *batch rename*.
- Pemilik *homeserver* / NAS yang ingin mengakses folder SMB/SFTP/WebDAV dan memutar berkas langsung di **PX-Player**.

## 3. Strategi Akses Penuh (Multi-Tier Filesystem Engine)

Agar PX-Files benar-benar dapat mengakses semua lokasi di Android 8–16, mesin akses dibagi menjadi 4 lapis yang otomatis dipilih oleh `AccessTierResolver`:

| Lapis Akses | Target Direktori | Persyaratan | Perilaku |
| :--- | :--- | :--- | :--- |
| **Tier 1: Local Direct (`File` / `Files`)** | `/storage/emulated/0/*`, SD Card, USB OTG | `MANAGE_EXTERNAL_STORAGE` (Android 11+) / `WRITE_EXTERNAL_STORAGE` (Android 8–10) | Akses tercepat langsung lewat POSIX/Java NIO untuk 95% kebutuhan harian. |
| **Tier 2: Shizuku Privileged (No-Root)** | `/Android/data/*`, `/Android/obb/*`, folder terbatas lain | Aplikasi **Shizuku** aktif & izin diberikan | Menjalankan operasi baca/tulis/salin/hapus melalui `Shizuku.UserService` (UID shell `2000`) tanpa root. |
| **Tier 3: SAF (`DocumentFile`) Fallback** | SD Card eksternal, USB OTG, folder khusus jika Shizuku tidak aktif | Izin `ACTION_OPEN_DOCUMENT_TREE` | Fallback standar Android agar berkas tetap bisa diakses tanpa Shizuku maupun root. |
| **Tier 4: Root (`su`) Opsional** | `/`, `/data`, `/system`, `/vendor`, partisi sistem | Perangkat sudah di-root & toggle Mode Root aktif | Akses penuh sistem berkas Linux, lihat/ubah izin (`chmod`), dan indikator mount `RO`/`RW`. |

## 4. Ruang Lingkup MVP (`v0.1.0`)

| Area | Fitur Wajib |
| :--- | :--- |
| **Dashboard & Storage Overview** | Kartu ringkasan penyimpanan (Internal, SD Card, USB OTG, Root jika aktif), shortcut kategori (Unduhan, Gambar, Video, Audio, Dokumen, APK, Arsip), bookmark/pinned folder, dan status **Mesin Akses** (All Files / Shizuku / Root). |
| **File Explorer Inti** | Navigasi *breadcrumb*, *multi-tab* (minimal 2 tab cepat untuk pindah/salin), tampilan `List` & `Grid`, sortir (Nama, Ukuran, Tanggal, Tipe, A–Z/Z–A), toggle file tersembunyi (`.dotfile`), dan pencarian cepat lokal. |
| **Operasi Berkas Lengkap** | Buat folder/file baru, `Copy`, `Move`, `Rename`, `Delete`, multi-select, resolusi konflik (`Overwrite`, `Skip`, `Keep Both`, `Apply to All`), serta eksekusi latar belakang lewat `FileOpsForegroundService` dengan progres real-time. |
| **Akses Penuh (`/Android/data` & Root)** | Onboarding izin `MANAGE_EXTERNAL_STORAGE`, integrasi **Shizuku** untuk `/Android/data` & `/Android/obb`, SAF fallback untuk SD Card/USB OTG, dan Mode Root opsional (`su`). |
| **Arsip & Inspektor Dasar** | Ekstrak dan kompres `ZIP` (termasuk proteksi Zip Slip), lihat properti lengkap berkas + hitung checksum (`MD5`, `SHA-1`, `SHA-256`), dan penampil teks/kode ringan (`JSON`, `XML`, `TXT`, `LOG`, `MD`). |
| **Ekosistem PX** | Logo 1:1 `PX FILES`, 4 tema live (`AMOLED`, `Dark`, `Light`, `System`), 3 bahasa live (`ID`, `EN`, `ZH`), backup/restore konfigurasi `.pxfiles`, `GitHubUpdater`, dan *Open With / Direct Hand-off* ke **PX-Player**. |

## 5. Saran Fitur Lanjutan (Fase v0.2.0 – v1.0.0)

| Fase | Fitur yang Disarankan | Nilai Tambah |
| :--- | :--- | :--- |
| **v0.2.0 — Storage Analyzer & Cleanup** | Pemindai ruang penyimpanan cepat per folder (gaya WizTree), detektor file besar (>100 MB), detektor folder kosong, detektor file duplikat berbasis ukuran + SHA-256, dan **Recycle Bin (Trash)** lokal. | Membantu pengguna mengosongkan memori secara akurat tanpa "cleaner" palsu. |
| **v0.3.0 — Network & Homeserver** | Klien **SMB (v2/v3)**, **SFTP**, **FTP/FTPS**, dan **WebDAV**, manajemen bookmark server terenkripsi, serta integrasi IP dari **PX-Net** LAN Scanner dan streaming langsung ke **PX-Player**. | Menyatukan PX-Files dengan ekosistem homeserver (`PX-Player` & `PX-Net`). |
| **v0.4.0 — Power-User Tools** | **Batch Rename** (prefix/suffix, penomoran, regex), dukungan ekstrak `TAR`/`GZIP`/`7z`, **HTTP Local File Server** (buka/unduh file HP dari browser PC lewat Wi-Fi tanpa kabel), dan *APK Info Inspector*. | Menjadikan PX-Files satu-satunya utilitas berkas yang dibutuhkan power-user. |
| **v0.5.0 — Media & Preview Polish** | Thumbnail video/gambar/APK berbasis `LruCache`, penampil gambar ringan (*pinch-to-zoom* + EXIF), dan dukungan *Split View* untuk tablet/layar lipat. | Pengalaman browsing visual yang cepat di 120Hz tanpa boros RAM. |

## 6. Batasan Teknis

- **Akses `/Android/data` pada Android 13–16:** Google memblokir akses langsung `MANAGE_EXTERNAL_STORAGE` ke `/Android/data` dan `/Android/obb`. Oleh karena itu, akses penuh tanpa root **wajib** bergantung pada **Shizuku** yang aktif di perangkat pengguna.
- **Root Mode:** Tidak mengimplementasikan exploit root; hanya memanfaatkan biner `su` yang sudah tersedia (Magisk/KernelSU/APatch) ketika pengguna mengaktifkan Mode Root secara sadar.
- **ABI & Target:** Fokus `arm64-v8a`, `minSdk = 26` (Android 8.0), `targetSdk = 35` (Android 15), `compileSdk = 36`.
- **Ukuran APK:** Target awal rilis v0.1.0 di bawah `6 MB` (dengan R8 + `arm64-v8a` + tanpa `material-icons-extended`).

## 7. Kriteria Rilis v1.0

1. Seluruh tier akses (`Local`, `Shizuku`, `SAF`, `Root`) teruji stabil pada Android 11–16 tanpa crash maupun kebocoran memori.
2. Operasi salin/pindah ribuan berkas berjalan stabil di latar belakang dengan progres akurat dan dapat dibatalkan dengan aman.
3. Storage Analyzer, Recycle Bin, Arsip (`ZIP`/`TAR`/`GZIP`), dan minimal 2 protokol jaringan (`SMB` & `WebDAV`/`SFTP`) berfungsi penuh.
4. Sinkronisasi desain lengkap di `design/px-files.figcraft` beserta `design/preview.png`.
5. Cakupan unit test inti untuk `AccessTierResolver`, `PathSafety` (Zip Slip), `ConflictPolicy`, `ChecksumCalculator`, `PxFilesStore`, dan `GitHubUpdater`.
