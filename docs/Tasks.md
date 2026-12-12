# Tasks & Roadmap — PX-Files

## Fase 0 — Fondasi, Dokumentasi & Infrastruktur (Selesai)
- [x] Inisialisasi repositori Git lokal & remote `https://github.com/pratamax00/px-files.git`.
- [x] Setup Gradle (`AGP 8.7.3`, Kotlin `2.0.21`, JDK 21, `arm64-v8a`, R8, Compose BOM, Shizuku API).
- [x] Setup workflow CI/CD `.github/workflows/build.yml` & aturan `proguard-rules.pro`.
- [x] Penyusunan dokumen lengkap standar PX Suite (`README`, `CHANGELOG`, `AGENTS`, `docs/*`).

## Fase 1 — Desain UI & Sistem Token (Selesai)
- [x] Review & finalisasi PRD fitur v0.1.0 bersama pemilik proyek.
- [x] Buat sistem desain & mockup layar utama di `design/px-files.figcraft` + ekspor `design/preview.png`.
- [x] Implementasi `PxTheme` (4 tema live: `AMOLED`, `Dark`, `Light`, `System`), `LocalPxStrings` (`ID`/`EN`/`ZH`), dan `PxIcons` inline.
- [x] Implementasi logo 1:1 `PX FILES` (Adaptive Icon, Splash Screen, Compact Header).

## Fase 2 — Multi-Tier Filesystem Engine & Explorer (`v0.1.0` — Selesai)
- [x] Implementasi `PxFileSystem` + `AccessTierResolver`.
- [x] Implementasi `LocalFileSystem` (`MANAGE_EXTERNAL_STORAGE` + SD Card/OTG).
- [x] Implementasi `ShizukuFileSystem` (`ShizukuBridge` untuk `/Android/data` & `/Android/obb`).
- [x] Implementasi `SafFileSystem` fallback dan `RootFileSystem` opsional (`su`).
- [x] UI Dashboard Storage, Explorer (List/Grid, Breadcrumb, Multi-Tab, Search, Sort, Hidden Files).
- [x] `FileOpsForegroundService` (Copy, Move, Rename, Delete, Conflict Resolver) + `ArchiveEngine` (ZIP) + `TextViewer` + `ChecksumCalculator`.
- [x] `PxFilesStore` (`schemaVersion = 1`, backup `.pxfiles`) + `GitHubUpdater`.
- [x] Unit test inti (`:app:testReleaseUnitTest`) & rilis `v0.1.0`.

## Fase 3 — Storage Analyzer & Recycle Bin (`v0.2.0`)
- [ ] `StorageAnalyzer` (ukuran per folder secara paralel & lazy).
- [ ] Detektor file besar, folder kosong, dan duplikat berbasis SHA-256.
- [ ] Recycle Bin (Trash) lokal dengan fitur restore & auto-purge.

## Fase 4 — Network Storage & Sinergi PX (`v0.3.0`)
- [ ] Klien `SMB (v2/v3)`, `SFTP`, `FTP/FTPS`, dan `WebDAV`.
- [ ] Penyimpanan kredensial server terenkripsi.
- [ ] Direct Hand-off stream/file ke `PX-Player`.

## Fase 5 — Power-User Tools (`v0.4.0`)
- [ ] `BatchRenameEngine` (prefix, suffix, counter, regex).
- [ ] Local HTTP Web Share Server (transfer cepat HP ↔ PC lewat browser).
- [ ] Dukungan arsip tambahan (`TAR`, `GZIP`, `7z`) dan APK Inspector.
