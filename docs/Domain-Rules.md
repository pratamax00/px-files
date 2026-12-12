# Domain Rules — PX-Files

Aturan bisnis dan operasional yang berlaku pada seluruh mesin berkas **PX-Files**.

## 1. Resolusi Lapis Akses (`AccessTierResolver`)
1. Path yang dimulai dengan `/storage/emulated/0/Android/data` atau `/storage/emulated/0/Android/obb` pada Android 11+ (`API >= 30`):
   - Jika **Shizuku** terhubung dan izin diberikan → gunakan `ShizukuFileSystem`.
   - Jika **Root Mode** aktif dan `su` tersedia → gunakan `RootFileSystem`.
   - Jika URI SAF untuk folder tersebut tersedia → gunakan `SafFileSystem`.
   - Jika tidak ada yang aktif → tampilkan state terproteksi dengan tombol cepat menuju panduan aktivasi Shizuku atau pemilih SAF.
2. Path sistem di luar `/storage/` dan `/sdcard/` (misalnya `/`, `/data`, `/system`, `/vendor`) hanya dapat dibuka jika **Mode Root** diaktifkan secara eksplisit oleh pengguna di Setelan.
3. Path penyimpanan internal biasa (`/storage/emulated/0/*` selain `Android/data` dan `Android/obb`) selalu memakai `LocalFileSystem` jika `MANAGE_EXTERNAL_STORAGE` (Android 11+) atau izin penyimpanan (Android 8–10) aktif.

## 2. Resolusi Konflik Operasi (`Copy` / `Move`)
Saat berkas tujuan sudah ada, pengguna memilih salah satu kebijakan (`ConflictPolicy`):
- `OVERWRITE`: Menimpa berkas lama secara atomik bila memungkinkan.
- `SKIP`: Melewati berkas yang bentrok dan melanjutkan antrean.
- `KEEP_BOTH`: Menyimpan berkas baru dengan akhiran numerik berurutan, misalnya `video (1).mp4`, `video (2).mp4`.
- Opsi **Terapkan ke semua (`applyToAll`)** hanya berlaku untuk satu sesi antrean operasi yang sedang berjalan.

## 3. Aturan Keamanan & Operasi Destruktif
1. **Proteksi Zip Slip:** Entri arsip yang menargetkan path di luar folder ekstraksi wajib ditolak dengan pesan error eksplisit.
2. **Penghapusan di Partisi Root:** Menghapus atau mengubah izin (`chmod`) pada `/system`, `/vendor`, atau `/data` wajib menampilkan dialog konfirmasi ganda yang mencantumkan path lengkap.
3. **Recycle Bin (Fase v0.2.0):** Penghapusan berkas di penyimpanan internal secara default memindahkan berkas ke `.pxfiles_trash` (kecuali pengguna memilih *Hapus Permanen* atau berkas berasal dari partisi Root/Remote).

## 4. Aturan Sortir & Tampilan
1. Folder selalu ditampilkan sebelum berkas (*Folders First*) secara default, dapat diubah di opsi sortir.
2. Berkas dan folder berawalan titik (`.`) disembunyikan secara default sampai toggle **Tampilkan File Tersembunyi** diaktifkan.
3. Operasi `Move` pada volume yang sama wajib mencoba rename/move metadata (`renameTo` / `Files.move`) terlebih dahulu sebelum fallback ke *copy-then-delete* agar instan dan tidak menggandakan pemakaian ruang.
