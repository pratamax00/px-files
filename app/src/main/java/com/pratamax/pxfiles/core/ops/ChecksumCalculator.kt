package com.pratamax.pxfiles.core.ops

import java.io.File
import java.io.InputStream
import java.security.MessageDigest

data class FileChecksums(
    val md5: String,
    val sha1: String,
    val sha256: String
)

object ChecksumCalculator {

    fun compute(file: File): Result<FileChecksums> = runCatching {
        file.inputStream().use { computeStream(it) }
    }

    fun computeStream(input: InputStream): FileChecksums {
        val md5 = MessageDigest.getInstance("MD5")
        val sha1 = MessageDigest.getInstance("SHA-1")
        val sha256 = MessageDigest.getInstance("SHA-256")

        val buffer = ByteArray(16 * 1024)
        while (true) {
            val read = input.read(buffer)
            if (read <= 0) break
            md5.update(buffer, 0, read)
            sha1.update(buffer, 0, read)
            sha256.update(buffer, 0, read)
        }

        return FileChecksums(
            md5 = md5.digest().toHex(),
            sha1 = sha1.digest().toHex(),
            sha256 = sha256.digest().toHex()
        )
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
}
