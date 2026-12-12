package com.pratamax.pxfiles.core.ops

import android.content.Context
import android.content.Intent
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.pratamax.pxfiles.core.fs.FileCategory
import com.pratamax.pxfiles.core.fs.PxFileEntry
import java.io.File

object FileIntentHelper {

    private const val PX_PLAYER_PACKAGE = "com.pratamax.pxplayer"

    fun isPxPlayerInstalled(context: Context): Boolean {
        return runCatching {
            context.packageManager.getPackageInfo(PX_PLAYER_PACKAGE, 0)
            true
        }.getOrDefault(false)
    }

    fun openFile(context: Context, entry: PxFileEntry, preferPxPlayer: Boolean = true): Result<Unit> = runCatching {
        val file = File(entry.path)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val mime = guessMimeType(entry)

        if (preferPxPlayer && entry.category == FileCategory.VIDEO && isPxPlayerInstalled(context)) {
            val pxIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                setPackage(PX_PLAYER_PACKAGE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (runCatching { context.startActivity(pxIntent) }.isSuccess) return@runCatching
        }

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, entry.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun shareFile(context: Context, entry: PxFileEntry): Result<Unit> = runCatching {
        val file = File(entry.path)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = guessMimeType(entry)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, entry.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    fun guessMimeType(entry: PxFileEntry): String {
        val ext = entry.extension
        if (ext == "apk") return "application/vnd.android.package-archive"
        val fromMap = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
        if (!fromMap.isNullOrBlank()) return fromMap
        return when (entry.category) {
            FileCategory.VIDEO -> "video/*"
            FileCategory.AUDIO -> "audio/*"
            FileCategory.IMAGE -> "image/*"
            FileCategory.CODE, FileCategory.DOCUMENT -> "text/plain"
            FileCategory.ARCHIVE -> "application/zip"
            else -> "*/*"
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return "%.1f KB".format(kb)
        val mb = kb / 1024.0
        if (mb < 1024.0) return "%.1f MB".format(mb)
        val gb = mb / 1024.0
        return "%.2f GB".format(gb)
    }
}
