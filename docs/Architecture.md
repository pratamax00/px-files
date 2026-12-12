# Architecture — PX-Files

## 1. Diagram Lapisan

```text
+-----------------------------------------------------------------------+
|                       UI Layer (Jetpack Compose)                      |
|  DashboardScreen | ExplorerScreen | AnalyzerScreen | SettingsScreen   |
|  PxTheme (4 Tema) | LocalPxStrings (ID/EN/ZH) | PxIcons | Banners     |
+-----------------------------------+-----------------------------------+
                                    | StateFlow / Intent / Coroutines
+-----------------------------------v-----------------------------------+
|                        Domain & Operations Layer                      |
|  FileOpsEngine | FileOpsForegroundService | ConflictPolicy            |
|  StorageAnalyzer | ArchiveEngine | ChecksumCalculator | GitHubUpdater |
+-----------------------------------+-----------------------------------+
                                    | PxFileSystem (Unified Contract)
+-----------------------------------v-----------------------------------+
|                   Multi-Tier Filesystem Engine (`core/fs`)            |
|                         AccessTierResolver                            |
|   +------------+  +--------------+  +----------+  +---------------+   |
|   |  LocalFs   |  |  ShizukuFs   |  |  SafFs   |  | RootFs / Net  |   |
|   | (Java NIO) |  | (UserService)|  | (DocFile)|  | (su / SMB/..) |   |
|   +------------+  +--------------+  +----------+  +---------------+   |
+-----------------------------------+-----------------------------------+
                                    |
+-----------------------------------v-----------------------------------+
|                       Storage & Config Layer                          |
|         PxFilesStore (JSON schemaVersion = 1, backup .pxfiles)        |
|                   ThumbnailCache (android.util.LruCache)              |
+-----------------------------------------------------------------------+
```

## 2. Alur Inti Multi-Tier Filesystem Engine

1. Pengguna membuka path (misalnya `/storage/emulated/0/Android/data/com.example.app`).
2. `AccessTierResolver` mengevaluasi path dan status izin aktif:
   - Path sistem di luar `/storage/*` → diarahkan ke `RootFileSystem` (jika Mode Root aktif & `su` tersedia).
   - Path `/Android/data*` atau `/Android/obb*` pada Android 11+ → diarahkan ke `ShizukuFileSystem` (jika Shizuku aktif), atau `SafFileSystem` (jika URI `DocumentTree` sudah diotorisasi), atau tampilkan kartu panduan aktivasi Shizuku.
   - Path penyimpanan internal / SD Card / OTG normal → diarahkan ke `LocalFileSystem` (Java NIO / `File`) untuk performa maksimal.
   - Path berkode skema `smb://`, `sftp://`, `ftp://`, `webdav://` → diarahkan ke `RemoteFileSystem` (Fase v0.3.0).
3. Seluruh operasi I/O berjalan di `Dispatchers.IO`; operasi berat (copy/move/extract/delete massal) didelegasikan ke `FileOpsForegroundService` agar tidak terhenti saat layar mati atau aplikasi berpindah ke latar belakang.

## 3. Peta Paket & Berkas Target

| Paket | Tanggung Jawab |
| :--- | :--- |
| `com.pratamax.pxfiles` | `MainActivity` (120Hz lock, edge-to-edge, pembersihan cache APK update), `PxFilesApplication`. |
| `com.pratamax.pxfiles.core.fs` | `PxFileSystem`, `PxFileEntry`, `AccessTier`, `AccessTierResolver`, `LocalFileSystem`, `ShizukuFileSystem`, `ShizukuFileService`, `SafFileSystem`, `RootFileSystem`, `PathSafety`. |
| `com.pratamax.pxfiles.core.ops` | `FileOpsEngine`, `FileOpsForegroundService`, `ConflictPolicy`, `ChecksumCalculator`, `BatchRenameEngine`. |
| `com.pratamax.pxfiles.core.archive` | `ArchiveEngine` (ZIP extract/compress + proteksi Zip Slip). |
| `com.pratamax.pxfiles.core.analyzer` | `StorageAnalyzer`, `DuplicateFinder` (v0.2.0). |
| `com.pratamax.pxfiles.core.network` | Klien SMB/SFTP/FTP/WebDAV (v0.3.0). |
| `com.pratamax.pxfiles.core.storage` | `PxFilesStore` (`schemaVersion = 1`), ekspor/impor `.pxfiles`. |
| `com.pratamax.pxfiles.core.updater` | `GitHubUpdater` (`pratamax00/px-files`). |
| `com.pratamax.pxfiles.ui.*` | `PxFilesApp`, `screens/*`, `components/*`, `theme/*`. |
