# PX-Files

Aplikasi **Android Power-User File Manager, Full-Access Explorer (`/Android/data` via Shizuku & Root), Storage Analyzer, dan Network Storage Client (SMB/SFTP/FTP/WebDAV)** open-source yang ringan (`arm64-v8a` + R8), mendukung **4 tema live** (`AMOLED #000000`, `Dark`, `Light`, `System`), **3 bahasa live** (`Indonesia`, `English`, `中文`), dan berjalan mulus di layar **120Hz/144Hz**. Dibangun dengan **Kotlin** + **Jetpack Compose** dengan **Multi-Tier Filesystem Engine** agar seluruh direktori perangkat maupun server lokal dapat diakses tanpa hambatan.

![PX-Files UI Preview](./design/preview.png)

## Dokumentasi

| Dokumen | Isi |
| :--- | :--- |
| [docs/PRD.md](./docs/PRD.md) | Latar belakang, target pengguna, ruang lingkup MVP, saran fitur lanjutan, dan kriteria v1.0 |
| [docs/Tasks.md](./docs/Tasks.md) | Riwayat fase pengerjaan, tonggak rilis, dan rencana berikutnya |
| [docs/Architecture.md](./docs/Architecture.md) | Diagram lapisan, arsitektur Multi-Tier Filesystem Engine, dan peta file `.kt` |
| [docs/Decisions.md](./docs/Decisions.md) | Architecture Decision Records (`ADR-001` s.d. `ADR-006`) |
| [docs/Domain-Rules.md](./docs/Domain-Rules.md) | Aturan akses berkas, resolusi konflik salin/pindah, Recycle Bin, dan keamanan path |
| [docs/Data-Storage.md](./docs/Data-Storage.md) | Lokasi penyimpanan `PxFilesStore`, skema `schemaVersion = 1`, dan backup `.pxfiles` |
| [docs/Glossary.md](./docs/Glossary.md) | Daftar istilah teknis dan domain PX-Files |
| [AGENTS.md](./AGENTS.md) | Aturan kerja, invarian wajib, standar logo 1:1 PX Product, dan alur rilis |

---

## Fitur Utama

- **Akses Penuh Multi-Lapis (Bisa Akses Semua)**
  - **All Files Access** (`MANAGE_EXTERNAL_STORAGE` untuk Android 11–16; `READ/WRITE_EXTERNAL_STORAGE` untuk Android 8–10) untuk penyimpanan internal, kartu SD, dan USB OTG.
  - **Shizuku Bridge (No-Root)** untuk membaca, menyalin, memindah, dan menghapus isi direktori terproteksi `/Android/data` dan `/Android/obb` pada Android 11–16 tanpa akses root.
  - **SAF Fallback (`DocumentFile`)** untuk perangkat tanpa Shizuku yang tetap membutuhkan akses SD Card / USB OTG / folder terotorisasi.
  - **Root Mode Opsional (`su`)** untuk akses penuh partisi sistem (`/`, `/data`, `/system`, `/vendor`) bagi perangkat yang sudah di-root, lengkap dengan kontrol `chmod` dan status mount.
- **Explorer Cepat & Operasi Berkas Latar Belakang**
  - Dual-mode tampilan (`List` / `Grid`), *breadcrumb* interaktif, *multi-tab*, filter tipe berkas, *hidden files* (`.dotfile`), dan pencarian instan.
  - Operasi `Copy`, `Move`, `Rename`, `Batch Rename`, `Delete`, `Symlink`, dan verifikasi hash (`MD5`, `SHA-1`, `SHA-256`) berjalan pada `ForegroundService` dengan antrean dan progres real-time.
  - **Recycle Bin (Trash) Lokal Opsional** sebelum penghapusan permanen.
- **Storage Analyzer & Pembersih Cerdas**
  - Pemindaian cepat penggunaan ruang penyimpanan per folder dan kategori (Video, Audio, Gambar, APK, Arsip, Dokumen, File Besar >100 MB, Folder Kosong, dan Duplikat berbasis hash).
- **Arsip & Utilitas Bawaan**
  - Buka, ekstrak, dan kompres arsip (`ZIP`, `TAR`, `GZIP`, `7z` pada fase lanjutan) langsung di dalam explorer.
  - Penampil teks/kode ringan (JSON, XML, log, Markdown, `.conf`) dan *APK Inspector* cepat.
- **Network Storage & Sinergi Ekosistem PX**
  - Koneksi ke **SMB (v2/v3)**, **SFTP**, **FTP/FTPS**, dan **WebDAV** untuk akses NAS / homeserver lokal.
  - **Direct Hand-off ke PX-Player** untuk memutar berkas video lokal atau stream LAN langsung di PX-Player.
  - **Standar Ekosistem PX**: **4 Tema Live** (`AMOLED #000000`, `Dark`, `Light`, `System`), **3 Bahasa Live** (`ID`/`EN`/`ZH`), backup/restore `.pxfiles`, serta **In-App Updater GitHub Releases**.

---

## Cara Unduh & Pasang

1. Buka halaman [**Releases**](https://github.com/pratamax00/px-files/releases) terbaru.
2. Unduh **`PX-Files-vX.Y.Z.apk`** (Signed Release APK `arm64-v8a`, Android 8–16).
3. Pasang di HP Android, lalu berikan izin **Akses Semua File** (`All Files Access`).
4. Untuk membuka `/Android/data` dan `/Android/obb` tanpa root, aktifkan **Shizuku** lalu izinkan PX-Files di menu **Setelan → Mesin Akses**.

---

## Dokumentasi Terkait
- [CHANGELOG.md](./CHANGELOG.md) — Riwayat perubahan tiap versi.
- [docs/Tasks.md](./docs/Tasks.md) — Roadmap dan fase pengembangan bertahap.
- [LICENSE](./LICENSE) — Lisensi MIT Open Source.
