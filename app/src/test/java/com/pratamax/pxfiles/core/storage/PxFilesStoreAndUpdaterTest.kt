package com.pratamax.pxfiles.core.storage

import com.pratamax.pxfiles.core.updater.GitHubUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class PxFilesStoreAndUpdaterTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun storeRoundtripPreservesThemeLanguageAndFlags() {
        val store = PxFilesStore(File(tempFolder.root, "config.json"))
        val original = PxFilesConfig(
            themeMode = PxThemeMode.DARK,
            language = PxLanguage.ZH,
            viewMode = ExplorerViewMode.GRID,
            sortBy = SortField.SIZE,
            sortAscending = false,
            showHiddenFiles = true,
            rootModeEnabled = true
        )
        store.save(original)
        val loaded = store.load()
        assertEquals(PxThemeMode.DARK, loaded.themeMode)
        assertEquals(PxLanguage.ZH, loaded.language)
        assertEquals(ExplorerViewMode.GRID, loaded.viewMode)
        assertEquals(SortField.SIZE, loaded.sortBy)
        assertFalse(loaded.sortAscending)
        assertTrue(loaded.showHiddenFiles)
        assertTrue(loaded.rootModeEnabled)
    }

    @Test
    fun importBackupRejectsInvalidSchemaVersion() {
        val store = PxFilesStore(File(tempFolder.root, "config2.json"))
        val res = store.importBackupJson("""{"themeMode":"AMOLED"}""")
        assertTrue(res.isFailure)
    }

    @Test
    fun updaterComparesSemanticVersionsCorrectly() {
        assertTrue(GitHubUpdater.isVersionNewer("v0.2.0", "0.1.0"))
        assertTrue(GitHubUpdater.isVersionNewer("v1.0.0", "0.9.9"))
        assertFalse(GitHubUpdater.isVersionNewer("v0.1.0", "0.1.0"))
        assertFalse(GitHubUpdater.isVersionNewer("v0.1.0", "0.2.0"))
    }

    @Test
    fun updaterSummarizesChangelogMaxFourPoints() {
        val body = """
            ## Release v0.2.0
            - Fitur 1
            - Fitur 2
            - Fitur 3
            - Fitur 4
            - Fitur 5
            **Full Changelog**: https://github.com/pratamax00/px-files
        """.trimIndent()
        val summary = GitHubUpdater.summarizeLatestChanges(body)
        assertEquals(4, summary.lines().size)
    }
}
