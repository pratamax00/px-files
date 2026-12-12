package com.pratamax.pxfiles.core.ops

import com.pratamax.pxfiles.core.archive.ArchiveEngine
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ChecksumAndArchiveTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun checksumMatchesKnownVectorsForHelloWorld() {
        val cs = ChecksumCalculator.computeStream(ByteArrayInputStream("hello".toByteArray()))
        assertEquals("5d41402abc4b2a76b9719d911017c592", cs.md5)
        assertEquals("aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d", cs.sha1)
        assertEquals("2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824", cs.sha256)
    }

    @Test
    fun archiveCompressAndExtractRoundtripSucceeds() = runBlocking {
        val srcFile = tempFolder.newFile("sample.txt").apply { writeText("PX-Files Archive Test") }
        val zipFile = File(tempFolder.root, "out.zip")
        val extractDir = File(tempFolder.root, "extracted")

        val compressed = ArchiveEngine.compressZip(listOf(srcFile), zipFile)
        assertTrue(compressed.isSuccess)
        assertEquals(1, compressed.getOrThrow())

        val extracted = ArchiveEngine.extractZip(zipFile, extractDir)
        assertTrue(extracted.isSuccess)
        assertEquals("PX-Files Archive Test", File(extractDir, "sample.txt").readText())
    }

    @Test
    fun archiveExtractRejectsZipSlipPayload() = runBlocking {
        val evilZip = File(tempFolder.root, "evil.zip")
        ZipOutputStream(evilZip.outputStream()).use { zos ->
            zos.putNextEntry(ZipEntry("../../escaped.txt"))
            zos.write("malicious".toByteArray())
            zos.closeEntry()
        }
        val destDir = tempFolder.newFolder("safe_dest")
        val result = ArchiveEngine.extractZip(evilZip, destDir)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is SecurityException)
    }
}
