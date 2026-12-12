package com.pratamax.pxfiles.core.fs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PathSafetyAndLsParserTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun normalizePathCleansTraversalAndSlashes() {
        assertEquals("/storage/emulated/0/Download", PathSafety.normalizePath("/storage/emulated/0//DCIM/../Download/"))
        assertEquals("/", PathSafety.normalizePath("/../../"))
    }

    @Test
    fun zipSlipDetectionBlocksOutsideTarget() {
        val dest = tempFolder.newFolder("extract")
        assertTrue(PathSafety.isSafeExtractionTarget(dest, "sub/file.txt"))
        assertFalse(PathSafety.isSafeExtractionTarget(dest, "../../evil.sh"))
        assertFalse(PathSafety.isSafeExtractionTarget(dest, ""))
    }

    @Test
    fun resolveKeepBothAppendsIncrementingCounter() {
        val existing = setOf("report.pdf", "report (1).pdf", "notes")
        assertEquals("report (2).pdf", PathSafety.resolveKeepBothName("report.pdf", existing))
        assertEquals("notes (1)", PathSafety.resolveKeepBothName("notes", existing))
        assertEquals("fresh.txt", PathSafety.resolveKeepBothName("fresh.txt", existing))
    }

    @Test
    fun parseLsOutputExtractsDirectoriesFilesAndSymlinks() {
        val sample = """
            total 16
            drwxrwx--x 4 u0_a211 ext_data_rw 4096 2026-12-10 12:30 files
            -rw-rw---- 1 u0_a211 ext_data_rw 2048 2026-12-10 12:31 config.json
            lrwxrwxrwx 1 root root 11 2026-12-10 12:32 current -> /data/local
        """.trimIndent()

        val parsed = ShellFileSystem.parseLsOutput("/storage/emulated/0/Android/data/com.app", sample, AccessTier.SHIZUKU)
        assertEquals(3, parsed.size)
        assertTrue(parsed[0].isDirectory)
        assertEquals("files", parsed[0].name)
        assertEquals(2048L, parsed[1].sizeBytes)
        assertEquals("config.json", parsed[1].name)
        assertTrue(parsed[2].isSymlink)
        assertEquals("current", parsed[2].name)
    }
}
