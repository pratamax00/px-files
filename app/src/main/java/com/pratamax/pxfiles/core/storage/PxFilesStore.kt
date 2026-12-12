package com.pratamax.pxfiles.core.storage

import android.content.Context
import androidx.compose.runtime.Immutable
import com.pratamax.pxfiles.core.fs.AccessTier
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

enum class PxThemeMode { AMOLED, DARK, LIGHT, SYSTEM }
enum class PxLanguage { ID, EN, ZH }
enum class ExplorerViewMode { LIST, GRID }
enum class SortField { NAME, SIZE, DATE, TYPE }

@Immutable
data class FileBookmark(
    val id: String,
    val label: String,
    val path: String,
    val tier: AccessTier = AccessTier.LOCAL
)

@Immutable
data class PxFilesConfig(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val themeMode: PxThemeMode = PxThemeMode.AMOLED,
    val language: PxLanguage = PxLanguage.ID,
    val viewMode: ExplorerViewMode = ExplorerViewMode.LIST,
    val sortBy: SortField = SortField.NAME,
    val sortAscending: Boolean = true,
    val foldersFirst: Boolean = true,
    val showHiddenFiles: Boolean = false,
    val rootModeEnabled: Boolean = false,
    val bookmarks: List<FileBookmark> = defaultBookmarks(),
    val safTreeUris: List<String> = emptyList()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1

        fun defaultBookmarks(): List<FileBookmark> = listOf(
            FileBookmark("bm_download", "Download", "/storage/emulated/0/Download", AccessTier.LOCAL),
            FileBookmark("bm_dcim", "DCIM", "/storage/emulated/0/DCIM", AccessTier.LOCAL),
            FileBookmark("bm_documents", "Documents", "/storage/emulated/0/Documents", AccessTier.LOCAL),
            FileBookmark("bm_android_data", "Android/data", "/storage/emulated/0/Android/data", AccessTier.SHIZUKU)
        )
    }
}

class PxFilesStore(private val storageFile: File) {

    constructor(context: Context) : this(File(context.filesDir, "pxfiles_config.json"))

    fun load(): PxFilesConfig {
        if (!storageFile.exists()) return PxFilesConfig()
        return runCatching {
            fromJson(storageFile.readText(Charsets.UTF_8))
        }.getOrElse { PxFilesConfig() }
    }

    fun save(config: PxFilesConfig) {
        runCatching {
            storageFile.parentFile?.mkdirs()
            storageFile.writeText(toJson(config), Charsets.UTF_8)
        }
    }

    fun addSafTreeUri(uri: String) {
        val current = load()
        if (uri !in current.safTreeUris) {
            save(current.copy(safTreeUris = current.safTreeUris + uri))
        }
    }

    fun exportBackupJson(config: PxFilesConfig): String = toJson(config)

    fun importBackupJson(rawJson: String): Result<PxFilesConfig> = runCatching {
        val obj = JSONObject(rawJson)
        val version = obj.optInt("schemaVersion", 0)
        if (version <= 0) {
            throw IllegalArgumentException("Berkas backup .pxfiles tidak memiliki schemaVersion yang valid.")
        }
        val parsed = fromJson(rawJson)
        save(parsed)
        parsed
    }

    companion object {
        fun toJson(config: PxFilesConfig): String {
            val root = JSONObject().apply {
                put("schemaVersion", PxFilesConfig.CURRENT_SCHEMA_VERSION)
                put("themeMode", config.themeMode.name)
                put("language", config.language.name)
                put("viewMode", config.viewMode.name)
                put("sortBy", config.sortBy.name)
                put("sortAscending", config.sortAscending)
                put("foldersFirst", config.foldersFirst)
                put("showHiddenFiles", config.showHiddenFiles)
                put("rootModeEnabled", config.rootModeEnabled)

                val bmArray = JSONArray()
                config.bookmarks.forEach { bm ->
                    bmArray.put(
                        JSONObject().apply {
                            put("id", bm.id)
                            put("label", bm.label)
                            put("path", bm.path)
                            put("tier", bm.tier.name)
                        }
                    )
                }
                put("bookmarks", bmArray)

                val safArray = JSONArray()
                config.safTreeUris.forEach { safArray.put(it) }
                put("safTreeUris", safArray)
            }
            return root.toString(2)
        }

        fun fromJson(raw: String): PxFilesConfig {
            val obj = JSONObject(raw)
            val theme = runCatching {
                PxThemeMode.valueOf(obj.optString("themeMode", PxThemeMode.AMOLED.name))
            }.getOrDefault(PxThemeMode.AMOLED)

            val lang = runCatching {
                PxLanguage.valueOf(obj.optString("language", PxLanguage.ID.name))
            }.getOrDefault(PxLanguage.ID)

            val viewMode = runCatching {
                ExplorerViewMode.valueOf(obj.optString("viewMode", ExplorerViewMode.LIST.name))
            }.getOrDefault(ExplorerViewMode.LIST)

            val sortBy = runCatching {
                SortField.valueOf(obj.optString("sortBy", SortField.NAME.name))
            }.getOrDefault(SortField.NAME)

            val bookmarks = mutableListOf<FileBookmark>()
            val bmArray = obj.optJSONArray("bookmarks")
            if (bmArray != null) {
                for (i in 0 until bmArray.length()) {
                    val item = bmArray.optJSONObject(i) ?: continue
                    val path = item.optString("path", "").trim()
                    val label = item.optString("label", "").trim()
                    if (path.isNotEmpty() && label.isNotEmpty()) {
                        val tier = runCatching {
                            AccessTier.valueOf(item.optString("tier", AccessTier.LOCAL.name))
                        }.getOrDefault(AccessTier.LOCAL)
                        bookmarks.add(
                            FileBookmark(
                                id = item.optString("id", "bm_$i"),
                                label = label,
                                path = path,
                                tier = tier
                            )
                        )
                    }
                }
            }

            val safUris = mutableListOf<String>()
            val safArray = obj.optJSONArray("safTreeUris")
            if (safArray != null) {
                for (i in 0 until safArray.length()) {
                    val u = safArray.optString(i, "").trim()
                    if (u.isNotEmpty()) safUris.add(u)
                }
            }

            return PxFilesConfig(
                schemaVersion = obj.optInt("schemaVersion", PxFilesConfig.CURRENT_SCHEMA_VERSION),
                themeMode = theme,
                language = lang,
                viewMode = viewMode,
                sortBy = sortBy,
                sortAscending = obj.optBoolean("sortAscending", true),
                foldersFirst = obj.optBoolean("foldersFirst", true),
                showHiddenFiles = obj.optBoolean("showHiddenFiles", false),
                rootModeEnabled = obj.optBoolean("rootModeEnabled", false),
                bookmarks = if (bookmarks.isEmpty()) PxFilesConfig.defaultBookmarks() else bookmarks,
                safTreeUris = safUris
            )
        }
    }
}
