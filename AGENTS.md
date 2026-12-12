# AGENTS.md — Aturan Kerja PX-Files

Dokumen ini menjadi panduan wajib bagi manusia maupun AI agent saat mengembangkan repositori **PX-Files** (`pratamax00/px-files`).

## 1. Invarian Wajib

1. **Identitas Visual 1:1 PX Product:** Logo wajib memakai kotak 1:1 latar `#000000`, border `#262626`, monogram geometris `PX` (`#FFFFFF` + `#D4D4D8`), dan wordmark `FILES` di bawah sesuai `px-standards/BRAND-GUIDELINES.md`.
2. **4 Tema Live & 3 Bahasa Live:** Default wajib `AMOLED #000000` via `LocalPxColors`; seluruh teks UI wajib melalui `LocalPxStrings` (`id`, `en`, `zh`) tanpa restart.
3. **Tanpa `material-icons-extended`:** Gunakan `material-icons-core` dan tambahkan vektor ringan inline di `ui/components/PxIcons.kt`.
4. **Hemat RAM & APK Ringan:** Fokus ABI `arm64-v8a`, R8 aktif (`isMinifyEnabled = true`, `isShrinkResources = true`), thumbnail gambar/APK memakai `android.util.LruCache`, dan pemindaian direktori besar dilakukan secara lazy pada `Dispatchers.IO`.
5. **Keamanan Path & Akses Multi-Lapis:**
   - Setiap operasi berkas wajib melalui abstraksi `PxFileSystem` (`LocalFs`, `ShizukuFs`, `SafFs`, `RootFs`, `RemoteFs`) agar UI tidak bergantung langsung pada `java.io.File`.
   - Cegah *path traversal* (`..` di luar root target saat ekstraksi arsip / Zip Slip).
   - Operasi destruktif pada partisi root (`/system`, `/data`, `/vendor`) wajib menampilkan konfirmasi eksplisit.
6. **Keystore Permanen:** Dilarang mem-commit atau menghapus file `.jks`/`.keystore`. Build rilis menggunakan secret `KEYSTORE_BASE64` di GitHub Actions.
7. **Snackbar Instan & Anti-Overlap:** Panggil `currentSnackbarData?.dismiss()` sebelum `showSnackbar()`. Kartu `FloatingUpdateBanner` diletakkan di dalam alur layout di bawah header.

## 2. Struktur Kode Target

- `app/src/main/java/com/pratamax/pxfiles/core/fs/` — Abstraksi `PxFileSystem`, `LocalFileSystem`, `ShizukuFileSystem`, `SafFileSystem`, `RootFileSystem`, `AccessTierResolver`.
- `app/src/main/java/com/pratamax/pxfiles/core/ops/` — `FileOpsEngine`, `FileOpsForegroundService`, `ConflictPolicy`, `ChecksumCalculator`, `BatchRenameEngine`.
- `app/src/main/java/com/pratamax/pxfiles/core/analyzer/` — `StorageAnalyzer`, `DuplicateFinder`.
- `app/src/main/java/com/pratamax/pxfiles/core/archive/` — `ArchiveEngine` (`ZIP`, `TAR`, `GZIP`, proteksi Zip Slip).
- `app/src/main/java/com/pratamax/pxfiles/core/network/` — Klien `SMB`, `SFTP`, `FTP`, `WebDAV` serta `RemoteConnectionStore`.
- `app/src/main/java/com/pratamax/pxfiles/core/storage/` — `PxFilesStore` (`schemaVersion = 1`, backup `.pxfiles`).
- `app/src/main/java/com/pratamax/pxfiles/core/updater/` — `GitHubUpdater`.
- `app/src/main/java/com/pratamax/pxfiles/ui/` — `PxFilesApp`, `screens/*`, `components/*`, `theme/*`.

## 3. Alur Rilis & Dokumentasi

- Setiap perubahan fitur/bug wajib memperbarui `CHANGELOG.md` dan `docs/Tasks.md`.
- Gunakan Conventional Commits (`feat(vX.Y.Z):`, `fix(vX.Y.Z):`, `docs:`, `perf(vX.Y.Z):`, `design:`).
- Sinkronkan desain UI ke `design/px-files.figcraft` dan ekspor `design/preview.png` setiap ada perubahan tampilan signifikan.
