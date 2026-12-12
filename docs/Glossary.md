# Glossary — PX-Files

| Istilah | Arti | Muncul di mana |
| :--- | :--- | :--- |
| **AccessTier** | Tingkatan mesin akses penyimpanan (`LOCAL`, `SHIZUKU`, `SAF`, `ROOT`, `REMOTE`) yang dipilih otomatis berdasarkan path dan izin. | `core/fs/`, `docs/Architecture.md`, `docs/PRD.md` |
| **All Files Access** | Izin `MANAGE_EXTERNAL_STORAGE` pada Android 11+ yang memberikan akses baca/tulis langsung ke seluruh penyimpanan bersama. | `AndroidManifest.xml`, `docs/PRD.md`, `docs/Domain-Rules.md` |
| **ConflictPolicy** | Aturan penyelesaian saat berkas tujuan sudah ada (`OVERWRITE`, `SKIP`, `KEEP_BOTH`). | `core/ops/`, `docs/Domain-Rules.md` |
| **Direct Hand-off** | Mekanisme mengirim berkas video atau URL stream dari PX-Files langsung ke **PX-Player** lewat Android `Intent` / `FileProvider`. | `README.md`, `docs/PRD.md` |
| **FileOpsForegroundService** | Layanan latar belakang berprioritas tinggi yang menjalankan antrean salin, pindah, hapus, dan ekstrak dengan notifikasi progres. | `core/ops/`, `app/proguard-rules.pro` |
| **PxFileSystem** | Antarmuka seragam untuk operasi direktori dan berkas agar UI tidak terikat ke satu jenis storage backend. | `core/fs/`, `docs/Architecture.md`, `AGENTS.md` |
| **SAF (Storage Access Framework)** | Mekanisme izin folder resmi Android melalui `ACTION_OPEN_DOCUMENT_TREE` dan `DocumentFile`. | `core/fs/`, `docs/PRD.md`, `docs/Decisions.md` |
| **Shizuku** | Layanan pihak ketiga tanpa root yang menyediakan akses API sistem dan shell `UID 2000` untuk membuka `/Android/data` dan `/Android/obb`. | `app/build.gradle.kts`, `core/fs/`, `docs/PRD.md` |
| **Zip Slip** | Kerentanan keamanan saat arsip mengandung path relatif `../` yang mencoba menulis berkas di luar direktori tujuan ekstraksi. | `core/archive/`, `docs/Decisions.md`, `docs/Domain-Rules.md` |
