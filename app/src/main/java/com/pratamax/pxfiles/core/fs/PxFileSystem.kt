package com.pratamax.pxfiles.core.fs

import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.documentfile.provider.DocumentFile
import com.pratamax.pxfiles.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

interface PxFileSystem {
    suspend fun listChildren(path: String): Result<List<PxFileEntry>>
    suspend fun createDirectory(parentPath: String, name: String): Result<Unit>
    suspend fun createFile(parentPath: String, name: String): Result<Unit>
    suspend fun rename(path: String, newName: String): Result<Unit>
    suspend fun delete(path: String): Result<Unit>
    suspend fun copy(sourcePath: String, destDirPath: String, destName: String): Result<Unit>
    suspend fun move(sourcePath: String, destDirPath: String, destName: String): Result<Unit>
    suspend fun readTextPreview(path: String, maxBytes: Int = 256 * 1024): Result<String>
    suspend fun exists(path: String): Boolean
}

class LocalFileSystem : PxFileSystem {
    override suspend fun listChildren(path: String): Result<List<PxFileEntry>> = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(PathSafety.normalizePath(path))
            val files = dir.listFiles() ?: throw IllegalStateException("Direktori tidak dapat dibaca: $path")
            files.map { f ->
                PxFileEntry(
                    name = f.name,
                    path = f.absolutePath,
                    isDirectory = f.isDirectory,
                    sizeBytes = if (f.isDirectory) 0L else f.length(),
                    lastModifiedMs = f.lastModified(),
                    permissions = buildString {
                        append(if (f.isDirectory) 'd' else '-')
                        append(if (f.canRead()) 'r' else '-')
                        append(if (f.canWrite()) 'w' else '-')
                        append(if (f.canExecute()) 'x' else '-')
                    },
                    isHidden = f.name.startsWith("."),
                    tier = AccessTier.LOCAL
                )
            }
        }
    }

    override suspend fun createDirectory(parentPath: String, name: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val target = File(PathSafety.childPath(parentPath, name))
            if (!target.mkdirs() && !target.isDirectory) {
                throw IllegalStateException("Gagal membuat folder: ${target.name}")
            }
        }
    }

    override suspend fun createFile(parentPath: String, name: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val target = File(PathSafety.childPath(parentPath, name))
            if (!target.createNewFile() && !target.exists()) {
                throw IllegalStateException("Gagal membuat berkas: ${target.name}")
            }
        }
    }

    override suspend fun rename(path: String, newName: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val src = File(PathSafety.normalizePath(path))
            val dst = File(src.parentFile, newName)
            if (!src.renameTo(dst)) {
                throw IllegalStateException("Gagal mengganti nama menjadi $newName")
            }
        }
    }

    override suspend fun delete(path: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val target = File(PathSafety.normalizePath(path))
            if (!target.deleteRecursively()) {
                throw IllegalStateException("Gagal menghapus: ${target.name}")
            }
        }
    }

    override suspend fun copy(sourcePath: String, destDirPath: String, destName: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val src = File(PathSafety.normalizePath(sourcePath))
            val dst = File(PathSafety.childPath(destDirPath, destName))
            if (src.isDirectory) {
                if (!src.copyRecursively(dst, overwrite = true)) {
                    throw IllegalStateException("Gagal menyalin folder: ${src.name}")
                }
            } else {
                src.copyTo(dst, overwrite = true)
            }
            Unit
        }
    }

    override suspend fun move(sourcePath: String, destDirPath: String, destName: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val src = File(PathSafety.normalizePath(sourcePath))
            val dst = File(PathSafety.childPath(destDirPath, destName))
            if (src.renameTo(dst)) return@runCatching
            copy(sourcePath, destDirPath, destName).getOrThrow()
            delete(sourcePath).getOrThrow()
        }
    }

    override suspend fun readTextPreview(path: String, maxBytes: Int): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(PathSafety.normalizePath(path))
            file.inputStream().use { input ->
                val buf = ByteArray(maxBytes)
                val read = input.read(buf)
                if (read <= 0) "" else String(buf, 0, read, Charsets.UTF_8)
            }
        }
    }

    override suspend fun exists(path: String): Boolean = withContext(Dispatchers.IO) {
        File(PathSafety.normalizePath(path)).exists()
    }
}

class ShellFileSystem(
    private val tier: AccessTier,
    private val executor: (String) -> ShellResult
) : PxFileSystem {

    override suspend fun listChildren(path: String): Result<List<PxFileEntry>> = withContext(Dispatchers.IO) {
        runCatching {
            val norm = PathSafety.normalizePath(path)
            val q = PathSafety.shellQuote(norm)
            val res = executor("ls -la $q")
            if (res.exitCode != 0 && res.stdout.isBlank()) {
                throw IllegalStateException(res.stderr.ifBlank { "Gagal membaca direktori ($tier): $norm" })
            }
            parseLsOutput(norm, res.stdout, tier)
        }
    }

    override suspend fun createDirectory(parentPath: String, name: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val target = PathSafety.shellQuote(PathSafety.childPath(parentPath, name))
            val res = executor("mkdir -p $target")
            if (res.exitCode != 0) throw IllegalStateException(res.stderr.ifBlank { "mkdir gagal" })
        }
    }

    override suspend fun createFile(parentPath: String, name: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val target = PathSafety.shellQuote(PathSafety.childPath(parentPath, name))
            val res = executor("touch $target")
            if (res.exitCode != 0) throw IllegalStateException(res.stderr.ifBlank { "touch gagal" })
        }
    }

    override suspend fun rename(path: String, newName: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val src = PathSafety.normalizePath(path)
            val dst = PathSafety.childPath(PathSafety.parentPath(src), newName)
            val res = executor("mv ${PathSafety.shellQuote(src)} ${PathSafety.shellQuote(dst)}")
            if (res.exitCode != 0) throw IllegalStateException(res.stderr.ifBlank { "rename gagal" })
        }
    }

    override suspend fun delete(path: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val q = PathSafety.shellQuote(PathSafety.normalizePath(path))
            val res = executor("rm -rf $q")
            if (res.exitCode != 0) throw IllegalStateException(res.stderr.ifBlank { "delete gagal" })
        }
    }

    override suspend fun copy(sourcePath: String, destDirPath: String, destName: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val src = PathSafety.shellQuote(PathSafety.normalizePath(sourcePath))
            val dst = PathSafety.shellQuote(PathSafety.childPath(destDirPath, destName))
            val res = executor("cp -r $src $dst")
            if (res.exitCode != 0) throw IllegalStateException(res.stderr.ifBlank { "copy gagal" })
        }
    }

    override suspend fun move(sourcePath: String, destDirPath: String, destName: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val src = PathSafety.shellQuote(PathSafety.normalizePath(sourcePath))
            val dst = PathSafety.shellQuote(PathSafety.childPath(destDirPath, destName))
            val res = executor("mv $src $dst")
            if (res.exitCode != 0) throw IllegalStateException(res.stderr.ifBlank { "move gagal" })
        }
    }

    override suspend fun readTextPreview(path: String, maxBytes: Int): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val q = PathSafety.shellQuote(PathSafety.normalizePath(path))
            val res = executor("head -c $maxBytes $q")
            if (res.exitCode != 0 && res.stdout.isBlank()) {
                throw IllegalStateException(res.stderr.ifBlank { "Gagal membaca isi berkas" })
            }
            res.stdout
        }
    }

    override suspend fun exists(path: String): Boolean = withContext(Dispatchers.IO) {
        val q = PathSafety.shellQuote(PathSafety.normalizePath(path))
        executor("test -e $q").exitCode == 0
    }

    companion object {
        private val LS_LINE_REGEX = Regex(
            """^([dlcbsp\-][rwxstST\-]{9}[.+@]?)\s+\d+\s+\S+\s+\S+\s+(\d+)\s+(\d{4}-\d{2}-\d{2}\s+\d{2}:\d{2}|\S+\s+\d+\s+[\d:]+)\s+(.+)$"""
        )

        fun parseLsOutput(parentPath: String, stdout: String, tier: AccessTier): List<PxFileEntry> {
            val entries = mutableListOf<PxFileEntry>()
            val now = System.currentTimeMillis()
            for (rawLine in stdout.lineSequence()) {
                val line = rawLine.trim()
                if (line.isEmpty() || line.startsWith("total ")) continue
                val match = LS_LINE_REGEX.matchEntire(line) ?: continue
                val perms = match.groupValues[1]
                val size = match.groupValues[2].toLongOrNull() ?: 0L
                val rawName = match.groupValues[4]
                val isSymlink = perms.startsWith("l")
                val name = if (isSymlink && rawName.contains(" -> ")) {
                    rawName.substringBefore(" -> ")
                } else {
                    rawName
                }
                if (name == "." || name == "..") continue
                val isDir = perms.startsWith("d")
                entries.add(
                    PxFileEntry(
                        name = name,
                        path = PathSafety.childPath(parentPath, name),
                        isDirectory = isDir,
                        sizeBytes = if (isDir) 0L else size,
                        lastModifiedMs = now,
                        permissions = perms,
                        isHidden = name.startsWith("."),
                        isSymlink = isSymlink,
                        tier = tier
                    )
                )
            }
            return entries
        }
    }
}

class SafFileSystem(
    private val context: Context,
    private val safTreeUrisProvider: () -> List<String>
) {
    fun listFromSafUri(treeUriString: String): Result<List<PxFileEntry>> = runCatching {
        val rootDoc = DocumentFile.fromTreeUri(context, Uri.parse(treeUriString))
            ?: throw IllegalStateException("URI SAF tidak valid.")
        rootDoc.listFiles().mapNotNull { doc ->
            val name = doc.name ?: return@mapNotNull null
            PxFileEntry(
                name = name,
                path = doc.uri.toString(),
                isDirectory = doc.isDirectory,
                sizeBytes = if (doc.isDirectory) 0L else doc.length(),
                lastModifiedMs = doc.lastModified(),
                isHidden = name.startsWith("."),
                tier = AccessTier.SAF,
                safUri = doc.uri.toString()
            )
        }
    }

    fun hasAnyGrant(): Boolean = safTreeUrisProvider().isNotEmpty()
}

class MultiTierFileSystem(
    private val context: Context,
    private val rootModeEnabledProvider: () -> Boolean,
    private val safTreeUrisProvider: () -> List<String>
) {
    private val localFs = LocalFileSystem()
    private val shizukuFs = ShellFileSystem(AccessTier.SHIZUKU) { ShizukuBridge.exec(it) }
    private val rootFs = ShellFileSystem(AccessTier.ROOT) { RootBridge.exec(it) }
    val safFs = SafFileSystem(context, safTreeUrisProvider)

    fun currentCapabilities(path: String): AccessCapabilities {
        val hasAllFiles = MainActivity.hasAllFilesAccess(context)
        val isAndroid11Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
        val shizukuReady = ShizukuBridge.isReady()
        val rootEnabled = rootModeEnabledProvider()
        val rootAvailable = if (rootEnabled) RootBridge.isRootAvailable() else false
        val hasSaf = safTreeUrisProvider().any { uri ->
            path.startsWith("content://") || uri.contains("Android%2Fdata", ignoreCase = true)
        }
        return AccessCapabilities(
            hasAllFilesAccess = hasAllFiles,
            isAndroid11OrHigher = isAndroid11Plus,
            shizukuReady = shizukuReady,
            hasSafGrantForPath = hasSaf,
            rootModeEnabled = rootEnabled,
            rootAvailable = rootAvailable
        )
    }

    fun resolveTier(path: String): TierResolution {
        return AccessTierResolver.resolve(path, currentCapabilities(path))
    }

    private fun backendFor(tier: AccessTier): PxFileSystem = when (tier) {
        AccessTier.LOCAL -> localFs
        AccessTier.SHIZUKU -> shizukuFs
        AccessTier.ROOT -> rootFs
        AccessTier.SAF -> localFs
    }

    suspend fun listChildren(path: String): Pair<TierResolution, Result<List<PxFileEntry>>> {
        if (path.startsWith("content://")) {
            return TierResolution.Granted(AccessTier.SAF) to safFs.listFromSafUri(path)
        }
        val resolution = resolveTier(path)
        return when (resolution) {
            is TierResolution.Granted -> resolution to backendFor(resolution.tier).listChildren(path)
            else -> resolution to Result.failure(IllegalStateException("Izin akses belum diberikan untuk $path"))
        }
    }

    suspend fun createDirectory(parentPath: String, name: String): Result<Unit> {
        val res = resolveTier(parentPath)
        return if (res is TierResolution.Granted) backendFor(res.tier).createDirectory(parentPath, name)
        else Result.failure(IllegalStateException("Akses ditolak untuk $parentPath"))
    }

    suspend fun createFile(parentPath: String, name: String): Result<Unit> {
        val res = resolveTier(parentPath)
        return if (res is TierResolution.Granted) backendFor(res.tier).createFile(parentPath, name)
        else Result.failure(IllegalStateException("Akses ditolak untuk $parentPath"))
    }

    suspend fun rename(path: String, newName: String): Result<Unit> {
        val res = resolveTier(path)
        return if (res is TierResolution.Granted) backendFor(res.tier).rename(path, newName)
        else Result.failure(IllegalStateException("Akses ditolak untuk $path"))
    }

    suspend fun delete(path: String): Result<Unit> {
        val res = resolveTier(path)
        return if (res is TierResolution.Granted) backendFor(res.tier).delete(path)
        else Result.failure(IllegalStateException("Akses ditolak untuk $path"))
    }

    suspend fun copy(sourcePath: String, destDirPath: String, destName: String): Result<Unit> {
        val srcRes = resolveTier(sourcePath)
        val dstRes = resolveTier(destDirPath)
        if (srcRes !is TierResolution.Granted || dstRes !is TierResolution.Granted) {
            return Result.failure(IllegalStateException("Akses ditolak untuk operasi salin."))
        }
        val tier = when {
            srcRes.tier == AccessTier.ROOT || dstRes.tier == AccessTier.ROOT -> AccessTier.ROOT
            srcRes.tier == AccessTier.SHIZUKU || dstRes.tier == AccessTier.SHIZUKU -> AccessTier.SHIZUKU
            else -> AccessTier.LOCAL
        }
        return backendFor(tier).copy(sourcePath, destDirPath, destName)
    }

    suspend fun move(sourcePath: String, destDirPath: String, destName: String): Result<Unit> {
        val srcRes = resolveTier(sourcePath)
        val dstRes = resolveTier(destDirPath)
        if (srcRes !is TierResolution.Granted || dstRes !is TierResolution.Granted) {
            return Result.failure(IllegalStateException("Akses ditolak untuk operasi pindah."))
        }
        val tier = when {
            srcRes.tier == AccessTier.ROOT || dstRes.tier == AccessTier.ROOT -> AccessTier.ROOT
            srcRes.tier == AccessTier.SHIZUKU || dstRes.tier == AccessTier.SHIZUKU -> AccessTier.SHIZUKU
            else -> AccessTier.LOCAL
        }
        return backendFor(tier).move(sourcePath, destDirPath, destName)
    }

    suspend fun readTextPreview(path: String): Result<String> {
        val res = resolveTier(path)
        return if (res is TierResolution.Granted) backendFor(res.tier).readTextPreview(path)
        else Result.failure(IllegalStateException("Akses ditolak untuk $path"))
    }

    suspend fun exists(path: String): Boolean {
        val res = resolveTier(path)
        return if (res is TierResolution.Granted) backendFor(res.tier).exists(path) else false
    }

    fun detectStorageVolumes(): List<StorageVolumeInfo> {
        val volumes = mutableListOf<StorageVolumeInfo>()
        val internalPath = Environment.getExternalStorageDirectory().absolutePath
        val internalStat = runCatching { StatFs(internalPath) }.getOrNull()
        volumes.add(
            StorageVolumeInfo(
                id = "internal",
                label = "Internal Storage",
                path = internalPath,
                totalBytes = internalStat?.totalBytes ?: 0L,
                availableBytes = internalStat?.availableBytes ?: 0L,
                tier = AccessTier.LOCAL
            )
        )

        // Deteksi SD Card / USB OTG eksternal dari externalFilesDirs
        runCatching {
            val externalDirs = context.getExternalFilesDirs(null)
            externalDirs.drop(1).forEachIndexed { idx, dir ->
                if (dir != null) {
                    val rootPath = dir.absolutePath.substringBefore("/Android/")
                    if (rootPath.isNotBlank() && rootPath != internalPath) {
                        val stat = runCatching { StatFs(rootPath) }.getOrNull()
                        volumes.add(
                            StorageVolumeInfo(
                                id = "ext_$idx",
                                label = "SD / USB ${idx + 1}",
                                path = rootPath,
                                totalBytes = stat?.totalBytes ?: 0L,
                                availableBytes = stat?.availableBytes ?: 0L,
                                tier = AccessTier.LOCAL
                            )
                        )
                    }
                }
            }
        }

        // Entri khusus /Android/data untuk akses cepat Shizuku
        volumes.add(
            StorageVolumeInfo(
                id = "android_data",
                label = "Android/data",
                path = "$internalPath/Android/data",
                totalBytes = internalStat?.totalBytes ?: 0L,
                availableBytes = internalStat?.availableBytes ?: 0L,
                tier = AccessTier.SHIZUKU,
                isAvailable = ShizukuBridge.isReady() || Build.VERSION.SDK_INT < Build.VERSION_CODES.R
            )
        )

        if (rootModeEnabledProvider()) {
            val rootStat = runCatching { StatFs("/") }.getOrNull()
            volumes.add(
                StorageVolumeInfo(
                    id = "root_fs",
                    label = "Root (/)",
                    path = "/",
                    totalBytes = rootStat?.totalBytes ?: 0L,
                    availableBytes = rootStat?.availableBytes ?: 0L,
                    tier = AccessTier.ROOT,
                    isAvailable = RootBridge.isRootAvailable()
                )
            )
        }
        return volumes
    }
}
