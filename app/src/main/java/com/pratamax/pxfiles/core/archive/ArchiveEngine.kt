package com.pratamax.pxfiles.core.archive

import com.pratamax.pxfiles.core.fs.PathSafety
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object ArchiveEngine {

    suspend fun extractZip(
        zipFile: File,
        destinationDir: File,
        onProgress: (current: Int, fileName: String) -> Unit = { _, _ -> }
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            if (!destinationDir.exists()) destinationDir.mkdirs()
            var count = 0
            ZipInputStream(BufferedInputStream(zipFile.inputStream())).use { zis ->
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val entry = zis.nextEntry ?: break
                    if (!PathSafety.isSafeExtractionTarget(destinationDir, entry.name)) {
                        throw SecurityException("Zip Slip terdeteksi dan diblokir: ${entry.name}")
                    }
                    val outFile = File(destinationDir, entry.name)
                    if (entry.isDirectory) {
                        outFile.mkdirs()
                    } else {
                        outFile.parentFile?.mkdirs()
                        BufferedOutputStream(outFile.outputStream()).use { bos ->
                            while (true) {
                                val read = zis.read(buffer)
                                if (read <= 0) break
                                bos.write(buffer, 0, read)
                            }
                        }
                        count++
                        onProgress(count, entry.name)
                    }
                    zis.closeEntry()
                }
            }
            count
        }
    }

    suspend fun compressZip(
        sources: List<File>,
        outputZip: File,
        onProgress: (current: Int, fileName: String) -> Unit = { _, _ -> }
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            outputZip.parentFile?.mkdirs()
            var count = 0
            ZipOutputStream(BufferedOutputStream(outputZip.outputStream())).use { zos ->
                fun addFile(file: File, entryPath: String) {
                    if (file.isDirectory) {
                        val dirPath = if (entryPath.endsWith("/")) entryPath else "$entryPath/"
                        zos.putNextEntry(ZipEntry(dirPath))
                        zos.closeEntry()
                        file.listFiles()?.forEach { child ->
                            addFile(child, "$dirPath${child.name}")
                        }
                    } else {
                        zos.putNextEntry(ZipEntry(entryPath))
                        BufferedInputStream(file.inputStream()).use { bis ->
                            bis.copyTo(zos, 16 * 1024)
                        }
                        zos.closeEntry()
                        count++
                        onProgress(count, entryPath)
                    }
                }
                for (src in sources) {
                    if (src.exists()) addFile(src, src.name)
                }
            }
            count
        }
    }
}
