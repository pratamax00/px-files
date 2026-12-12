# Changelog — PX-Files

Semua perubahan penting pada proyek **PX-Files** dicatat pada berkas ini.

## [v0.1.0] — 2026-12-11

- **Multi-Tier Filesystem Engine:** Mendukung akses penuh penyimpanan melalui 4 lapis otomatis (`LocalFileSystem` via All Files Access, `ShizukuFileSystem` untuk `/Android/data` & `/Android/obb` tanpa root, `SafFileSystem` fallback, dan `RootFileSystem` opsional via `su`).
- **Explorer & Operasi Berkas Lengkap:** Multi-tab explorer, breadcrumb interaktif, pencarian lokal, mode `List`/`Grid`, sortir, file tersembunyi, multi-select, resolver konflik (`Overwrite`/`Skip`/`Keep Both`), `FileOpsForegroundService`, kompres/ekstrak `ZIP` (dengan proteksi Zip Slip), kalkulator checksum (`MD5`/`SHA-1`/`SHA-256`), penampil teks/kode ringan, serta *Direct Hand-off* video ke **PX-Player**.
- **Standar Ekosistem PX & Desain:** Logo 1:1 `PX FILES`, 4 tema live (`AMOLED #000000`, `Dark`, `Light`, `System`), 3 bahasa live (`ID`/`EN`/`ZH`), `PxFilesStore` (`schemaVersion = 1`, backup `.pxfiles`), `GitHubUpdater`, serta sinkronisasi desain di `design/px-files.figcraft` dan `design/preview.png`.
- **Unit Tests & CI/CD:** Pengujian unit untuk `AccessTierResolver`, `PathSafety`, `ShellFileSystem.parseLsOutput`, `ChecksumCalculator`, `ArchiveEngine` (termasuk uji Zip Slip), `PxFilesStore`, dan `GitHubUpdater`, beserta workflow otomatis `.github/workflows/build.yml`.
