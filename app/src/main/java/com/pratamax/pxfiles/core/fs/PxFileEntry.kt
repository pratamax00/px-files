package com.pratamax.pxfiles.core.fs

import androidx.compose.runtime.Immutable

enum class AccessTier {
    LOCAL,
    SHIZUKU,
    SAF,
    ROOT
}

enum class FileCategory {
    FOLDER,
    VIDEO,
    AUDIO,
    IMAGE,
    DOCUMENT,
    ARCHIVE,
    APK,
    CODE,
    OTHER
}

@Immutable
data class PxFileEntry(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModifiedMs: Long,
    val permissions: String = "",
    val isHidden: Boolean = name.startsWith("."),
    val isSymlink: Boolean = false,
    val tier: AccessTier = AccessTier.LOCAL,
    val safUri: String? = null
) {
    val extension: String
        get() = if (isDirectory) "" else name.substringAfterLast('.', "").lowercase()

    val category: FileCategory
        get() = when {
            isDirectory -> FileCategory.FOLDER
            extension in VIDEO_EXT -> FileCategory.VIDEO
            extension in AUDIO_EXT -> FileCategory.AUDIO
            extension in IMAGE_EXT -> FileCategory.IMAGE
            extension in ARCHIVE_EXT -> FileCategory.ARCHIVE
            extension in APK_EXT -> FileCategory.APK
            extension in CODE_EXT -> FileCategory.CODE
            extension in DOC_EXT -> FileCategory.DOCUMENT
            else -> FileCategory.OTHER
        }

    val isTextViewable: Boolean
        get() = !isDirectory && (extension in CODE_EXT || extension in TEXT_EXT)

    companion object {
        private val VIDEO_EXT = setOf("mp4", "mkv", "webm", "avi", "mov", "flv", "ts", "m4v", "3gp")
        private val AUDIO_EXT = setOf("mp3", "flac", "wav", "ogg", "opus", "m4a", "aac", "alac")
        private val IMAGE_EXT = setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "avif", "svg")
        private val ARCHIVE_EXT = setOf("zip", "tar", "gz", "tgz", "7z", "rar", "bz2", "xz")
        private val APK_EXT = setOf("apk", "apks", "xapk", "apkm")
        private val CODE_EXT = setOf(
            "kt", "kts", "java", "xml", "json", "yml", "yaml", "toml",
            "sh", "py", "js", "ts", "html", "css", "md", "gradle", "properties", "conf", "ini", "cfg"
        )
        private val TEXT_EXT = setOf("txt", "log", "csv", "srt", "vtt", "lrc", "pxfiles", "pxnet")
        private val DOC_EXT = setOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "rtf", "epub")
    }
}

@Immutable
data class StorageVolumeInfo(
    val id: String,
    val label: String,
    val path: String,
    val totalBytes: Long,
    val availableBytes: Long,
    val tier: AccessTier,
    val isAvailable: Boolean = true
) {
    val usedBytes: Long get() = (totalBytes - availableBytes).coerceAtLeast(0L)
    val usedFraction: Float
        get() = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}
