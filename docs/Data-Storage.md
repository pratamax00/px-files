# Data Storage — PX-Files

## 1. Lokasi Penyimpanan Lokal

| Data | Lokasi | Keterangan |
| :--- | :--- | :--- |
| Konfigurasi Utama | `filesDir/pxfiles_config.json` | JSON berversi (`schemaVersion = 1`) dikelola oleh `PxFilesStore`. |
| Cache Update APK | `cacheDir/updates/*.apk` | Diunduh oleh `GitHubUpdater`, dibersihkan otomatis saat `MainActivity.onCreate()`. |
| Cache Thumbnail | In-memory `android.util.LruCache` | Dibatasi persentase RAM aman agar konsumsi memori tetap datar. |
| Recycle Bin (v0.2.0) | `/storage/emulated/0/.pxfiles_trash/` | Menyimpan berkas terhapus sementara + indeks metadata asal path. |

## 2. Skema Konfigurasi (`schemaVersion = 1`)

```json
{
  "schemaVersion": 1,
  "themeMode": "AMOLED",
  "language": "id",
  "viewMode": "LIST",
  "sortBy": "NAME",
  "sortAscending": true,
  "foldersFirst": true,
  "showHiddenFiles": false,
  "rootModeEnabled": false,
  "useRecycleBin": true,
  "bookmarks": [
    {
      "id": "bm_downloads",
      "label": "Download",
      "path": "/storage/emulated/0/Download",
      "tier": "LOCAL"
    }
  ],
  "safTreeUris": []
}
```

Semua pembacaan field wajib menggunakan metode defensif (`optString`, `optBoolean`, `optInt`, `optJSONArray`) agar pembaruan versi tidak pernah menyebabkan crash akibat field baru atau hilang.

## 3. Format Backup & Restore (`.pxfiles`)

- Ekspor konfigurasi menghasilkan berkas JSON dengan ekstensi `.pxfiles`.
- Isi backup mencakup preferensi tampilan, tema, bahasa, dan daftar bookmark lokal.
- Impor `.pxfiles` memvalidasi `schemaVersion` sebelum menerapkan perubahan.

## 4. Data yang Tidak Pernah Disimpan / Diekspor

- **Tidak ada telemetri atau analitik:** PX-Files tidak mengirim data penggunaan atau daftar berkas pengguna ke server mana pun.
- **Kredensial server jaringan (v0.3.0):** Password/private key SMB/SFTP tidak pernah disimpan dalam teks biasa dan tidak disertakan dalam ekspor `.pxfiles` tanpa enkripsi eksplisit dari pengguna.
- **Isi berkas pengguna:** PX-Files hanya membaca metadata dan stream saat diminta pengguna; tidak ada pengindeksan cloud.
