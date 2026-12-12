package com.pratamax.pxfiles.ui

import android.os.Environment
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxfiles.MainActivity
import com.pratamax.pxfiles.core.archive.ArchiveEngine
import com.pratamax.pxfiles.core.fs.AccessTier
import com.pratamax.pxfiles.core.fs.MultiTierFileSystem
import com.pratamax.pxfiles.core.fs.PathSafety
import com.pratamax.pxfiles.core.fs.PxFileEntry
import com.pratamax.pxfiles.core.fs.RootBridge
import com.pratamax.pxfiles.core.fs.ShizukuBridge
import com.pratamax.pxfiles.core.fs.TierResolution
import com.pratamax.pxfiles.core.ops.ChecksumCalculator
import com.pratamax.pxfiles.core.ops.FileClipboard
import com.pratamax.pxfiles.core.ops.FileIntentHelper
import com.pratamax.pxfiles.core.ops.FileOpsEngine
import com.pratamax.pxfiles.core.ops.FileOpsForegroundService
import com.pratamax.pxfiles.core.ops.FileOpsStateHolder
import com.pratamax.pxfiles.core.storage.ExplorerViewMode
import com.pratamax.pxfiles.core.storage.PxFilesConfig
import com.pratamax.pxfiles.core.storage.PxFilesStore
import com.pratamax.pxfiles.core.storage.SortField
import com.pratamax.pxfiles.core.updater.GitHubUpdater
import com.pratamax.pxfiles.core.updater.ReleaseInfo
import com.pratamax.pxfiles.ui.components.FloatingUpdateBanner
import com.pratamax.pxfiles.ui.components.PxFilesLogoMark
import com.pratamax.pxfiles.ui.screens.DashboardScreen
import com.pratamax.pxfiles.ui.screens.ExplorerScreen
import com.pratamax.pxfiles.ui.screens.ExplorerTabState
import com.pratamax.pxfiles.ui.screens.SettingsScreen
import com.pratamax.pxfiles.ui.screens.TextViewerScreen
import com.pratamax.pxfiles.ui.theme.LocalPxColors
import com.pratamax.pxfiles.ui.theme.LocalPxStrings
import com.pratamax.pxfiles.ui.theme.PxFilesTheme
import com.pratamax.pxfiles.ui.theme.stringsFor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class PxDestination { DASHBOARD, EXPLORER, SETTINGS }

@Composable
fun PxFilesApp(
    store: PxFilesStore,
    updater: GitHubUpdater,
    accessRefreshTick: Int,
    onRequestAllFilesAccess: () -> Unit,
    onRequestShizukuAccess: () -> Unit,
    onRequestSafTree: () -> Unit,
    onRefreshAccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var config by remember { mutableStateOf(store.load()) }
    var destination by remember { mutableStateOf(PxDestination.DASHBOARD) }

    val fs = remember(context) {
        MultiTierFileSystem(
            context = context,
            rootModeEnabledProvider = { config.rootModeEnabled },
            safTreeUrisProvider = { config.safTreeUris }
        )
    }
    val opsEngine = remember(fs) { FileOpsEngine(fs) }
    val opsProgress by FileOpsStateHolder.progress.collectAsState()

    val defaultRoot = remember { Environment.getExternalStorageDirectory().absolutePath }
    var tabs by remember { mutableStateOf(listOf(ExplorerTabState(1, defaultRoot))) }
    var activeTabIndex by remember { mutableIntStateOf(0) }
    var nextTabId by remember { mutableIntStateOf(2) }

    var entries by remember { mutableStateOf<List<PxFileEntry>>(emptyList()) }
    var tierResolution by remember { mutableStateOf<TierResolution>(TierResolution.Granted(AccessTier.LOCAL)) }
    var isLoading by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPaths by remember { mutableStateOf<Set<String>>(emptySet()) }
    var clipboard by remember { mutableStateOf<FileClipboard?>(null) }
    var refreshDirTick by remember { mutableIntStateOf(0) }

    var textViewerState by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    var availableRelease by remember { mutableStateOf<ReleaseInfo?>(null) }
    var updateDownloadProgress by remember { mutableStateOf<Float?>(null) }

    fun showInstantSnackbar(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    fun updateConfig(newConfig: PxFilesConfig) {
        config = newConfig
        store.save(newConfig)
    }

    fun navigateToPath(path: String) {
        val norm = if (path.startsWith("content://")) path else PathSafety.normalizePath(path)
        tabs = tabs.mapIndexed { idx, tab ->
            if (idx == activeTabIndex) tab.copy(path = norm) else tab
        }
        selectedPaths = emptySet()
        searchQuery = ""
        destination = PxDestination.EXPLORER
    }

    // Silent update check on startup
    LaunchedEffect(Unit) {
        updater.checkLatestRelease().onSuccess { rel ->
            if (rel.isNewerThanCurrent) availableRelease = rel
        }
    }

    // Reload active explorer directory
    val currentPath = tabs.getOrNull(activeTabIndex)?.path ?: defaultRoot
    LaunchedEffect(currentPath, config.showHiddenFiles, config.sortBy, config.sortAscending, config.rootModeEnabled, accessRefreshTick, refreshDirTick) {
        isLoading = true
        val (resolution, result) = fs.listChildren(currentPath)
        tierResolution = resolution
        entries = result.getOrDefault(emptyList())
        isLoading = false
    }

    val filteredSortedEntries = remember(entries, searchQuery, config.showHiddenFiles, config.sortBy, config.sortAscending, config.foldersFirst) {
        entries
            .filter { config.showHiddenFiles || !it.isHidden }
            .filter { searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true) }
            .sortedWith(
                compareBy<PxFileEntry> { if (config.foldersFirst) !it.isDirectory else false }
                    .thenComparator { a, b ->
                        val cmp = when (config.sortBy) {
                            SortField.NAME -> a.name.compareTo(b.name, ignoreCase = true)
                            SortField.SIZE -> a.sizeBytes.compareTo(b.sizeBytes)
                            SortField.DATE -> a.lastModifiedMs.compareTo(b.lastModifiedMs)
                            SortField.TYPE -> a.extension.compareTo(b.extension, ignoreCase = true)
                        }
                        if (config.sortAscending) cmp else -cmp
                    }
            )
    }

    BackHandler(enabled = textViewerState != null || (destination == PxDestination.EXPLORER && currentPath != "/" && currentPath != defaultRoot)) {
        if (textViewerState != null) {
            textViewerState = null
        } else if (destination == PxDestination.EXPLORER) {
            navigateToPath(PathSafety.parentPath(currentPath))
        }
    }

    PxFilesTheme(themeMode = config.themeMode) {
        val colors = LocalPxColors.current
        val strings = stringsFor(config.language)

        CompositionLocalProvider(LocalPxStrings provides strings) {
            val volumes = remember(accessRefreshTick, config.rootModeEnabled) { fs.detectStorageVolumes() }
            val hasAllFiles = remember(accessRefreshTick) { MainActivity.hasAllFilesAccess(context) }
            val shizukuReady = remember(accessRefreshTick) { ShizukuBridge.isReady() }
            val rootAvailable = remember(accessRefreshTick, config.rootModeEnabled) {
                if (config.rootModeEnabled) RootBridge.isRootAvailable() else false
            }

            if (textViewerState != null) {
                val (fileName, filePath, content) = textViewerState!!
                TextViewerScreen(
                    fileName = fileName,
                    filePath = filePath,
                    content = content,
                    onClose = { textViewerState = null },
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                )
            } else {
                Scaffold(
                    containerColor = colors.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.background)
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PxFilesLogoMark(compact = true)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "PX-Files",
                                        color = colors.textPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = when (destination) {
                                            PxDestination.DASHBOARD -> strings.storageOverview
                                            PxDestination.EXPLORER -> currentPath
                                            PxDestination.SETTINGS -> strings.navSettings
                                        },
                                        color = colors.textSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }
                            }

                            availableRelease?.let { rel ->
                                FloatingUpdateBanner(
                                    release = rel,
                                    downloadProgress = updateDownloadProgress,
                                    onDownload = {
                                        val url = rel.apkDownloadUrl
                                        if (url == null) {
                                            showInstantSnackbar("URL APK rilis tidak ditemukan.")
                                        } else {
                                            scope.launch {
                                                updateDownloadProgress = 0f
                                                updater.downloadApk(url) { p -> updateDownloadProgress = p }
                                                    .onSuccess { apk ->
                                                        updateDownloadProgress = null
                                                        updater.launchApkInstaller(apk)
                                                    }
                                                    .onFailure { err ->
                                                        updateDownloadProgress = null
                                                        showInstantSnackbar(err.message ?: "Gagal mengunduh APK.")
                                                    }
                                            }
                                        }
                                    },
                                    onDismiss = { availableRelease = null },
                                    modifier = Modifier.padding(top = 10.dp)
                                )
                            }
                        }
                    },
                    bottomBar = {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.surface)
                                .border(1.dp, colors.border)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                PxDestination.DASHBOARD to strings.navDashboard,
                                PxDestination.EXPLORER to strings.navExplorer,
                                PxDestination.SETTINGS to strings.navSettings
                            ).forEach { (dest, label) ->
                                val selected = destination == dest
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) colors.primaryCtaBg else colors.surface)
                                        .clickable { destination = dest }
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = label,
                                        color = if (selected) colors.primaryCtaText else colors.textSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    when (destination) {
                        PxDestination.DASHBOARD -> {
                            DashboardScreen(
                                volumes = volumes,
                                bookmarks = config.bookmarks,
                                hasAllFilesAccess = hasAllFiles,
                                shizukuReady = shizukuReady,
                                safCount = config.safTreeUris.size,
                                rootEnabled = config.rootModeEnabled,
                                rootAvailable = rootAvailable,
                                onOpenPath = { navigateToPath(it) },
                                onRequestAllFiles = onRequestAllFilesAccess,
                                onRequestShizuku = onRequestShizukuAccess,
                                onRequestSaf = onRequestSafTree,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        PxDestination.EXPLORER -> {
                            ExplorerScreen(
                                tabs = tabs,
                                activeTabIndex = activeTabIndex,
                                entries = filteredSortedEntries,
                                tierResolution = tierResolution,
                                isLoading = isLoading,
                                viewMode = config.viewMode,
                                sortField = config.sortBy,
                                searchQuery = searchQuery,
                                selectedPaths = selectedPaths,
                                clipboard = clipboard,
                                opsProgress = opsProgress,
                                onSelectTab = { activeTabIndex = it; selectedPaths = emptySet() },
                                onAddTab = {
                                    tabs = tabs + ExplorerTabState(nextTabId++, defaultRoot)
                                    activeTabIndex = tabs.lastIndex
                                },
                                onCloseTab = { idx ->
                                    if (tabs.size > 1) {
                                        tabs = tabs.filterIndexed { i, _ -> i != idx }
                                        activeTabIndex = activeTabIndex.coerceAtMost(tabs.lastIndex)
                                    }
                                },
                                onNavigate = { navigateToPath(it) },
                                onSearchChange = { searchQuery = it },
                                onToggleViewMode = {
                                    val next = if (config.viewMode == ExplorerViewMode.LIST) ExplorerViewMode.GRID else ExplorerViewMode.LIST
                                    updateConfig(config.copy(viewMode = next))
                                },
                                onChangeSort = { field ->
                                    val asc = if (config.sortBy == field) !config.sortAscending else true
                                    updateConfig(config.copy(sortBy = field, sortAscending = asc))
                                },
                                onToggleSelect = { path ->
                                    selectedPaths = if (path in selectedPaths) selectedPaths - path else selectedPaths + path
                                },
                                onClearSelection = { selectedPaths = emptySet() },
                                onOpenEntry = { entry ->
                                    if (entry.isDirectory) {
                                        navigateToPath(entry.path)
                                    } else if (entry.isTextViewable) {
                                        scope.launch {
                                            fs.readTextPreview(entry.path)
                                                .onSuccess { textViewerState = Triple(entry.name, entry.path, it) }
                                                .onFailure { showInstantSnackbar(it.message ?: "Gagal membuka berkas.") }
                                        }
                                    } else {
                                        FileIntentHelper.openFile(context, entry, preferPxPlayer = true)
                                            .onFailure { showInstantSnackbar(it.message ?: "Tidak ada aplikasi untuk membuka berkas.") }
                                    }
                                },
                                onOpenWithPxPlayer = { entry ->
                                    FileIntentHelper.openFile(context, entry, preferPxPlayer = true)
                                        .onFailure { showInstantSnackbar(it.message ?: "Gagal membuka di PX-Player.") }
                                },
                                onViewText = { entry ->
                                    scope.launch {
                                        fs.readTextPreview(entry.path)
                                            .onSuccess { textViewerState = Triple(entry.name, entry.path, it) }
                                            .onFailure { showInstantSnackbar(it.message ?: "Gagal membaca berkas.") }
                                    }
                                },
                                onCreateFolder = { name ->
                                    scope.launch {
                                        fs.createDirectory(currentPath, name)
                                            .onSuccess { refreshDirTick++; showInstantSnackbar("Folder dibuat: $name") }
                                            .onFailure { showInstantSnackbar(it.message ?: "Gagal membuat folder.") }
                                    }
                                },
                                onCreateFile = { name ->
                                    scope.launch {
                                        fs.createFile(currentPath, name)
                                            .onSuccess { refreshDirTick++; showInstantSnackbar("Berkas dibuat: $name") }
                                            .onFailure { showInstantSnackbar(it.message ?: "Gagal membuat berkas.") }
                                    }
                                },
                                onRename = { entry, newName ->
                                    scope.launch {
                                        fs.rename(entry.path, newName)
                                            .onSuccess { refreshDirTick++; showInstantSnackbar("Nama diubah menjadi $newName") }
                                            .onFailure { showInstantSnackbar(it.message ?: "Gagal mengubah nama.") }
                                    }
                                },
                                onDeletePaths = { paths ->
                                    scope.launch {
                                        var deleted = 0
                                        paths.forEach { p ->
                                            if (fs.delete(p).isSuccess) deleted++
                                        }
                                        selectedPaths = emptySet()
                                        refreshDirTick++
                                        showInstantSnackbar("$deleted item dihapus")
                                    }
                                },
                                onSetClipboard = { mode, paths ->
                                    clipboard = FileClipboard(mode, paths)
                                    selectedPaths = emptySet()
                                    showInstantSnackbar("${paths.size} item siap ditempel")
                                },
                                onPaste = { policy ->
                                    val cb = clipboard ?: return@ExplorerScreen
                                    scope.launch {
                                        FileOpsForegroundService.notifyProgress(context, "PX-Files", "Memproses ${cb.sourcePaths.size} item...", 0, cb.sourcePaths.size)
                                        val existing = entries.map { it.name }.toSet()
                                        opsEngine.executeTransfer(cb, currentPath, policy, existing)
                                            .onSuccess { count ->
                                                clipboard = null
                                                refreshDirTick++
                                                showInstantSnackbar("Selesai memproses $count item")
                                            }
                                            .onFailure { err ->
                                                showInstantSnackbar(err.message ?: "Operasi gagal.")
                                            }
                                        FileOpsForegroundService.stop(context)
                                    }
                                },
                                onClearClipboard = { clipboard = null },
                                onExtractZip = { entry ->
                                    scope.launch {
                                        val outDir = File(currentPath, entry.name.substringBeforeLast('.'))
                                        ArchiveEngine.extractZip(File(entry.path), outDir)
                                            .onSuccess { count ->
                                                refreshDirTick++
                                                showInstantSnackbar("Diekstrak $count berkas ke ${outDir.name}")
                                            }
                                            .onFailure { err ->
                                                showInstantSnackbar(err.message ?: "Gagal mengekstrak arsip.")
                                            }
                                    }
                                },
                                onCompressZip = { paths, zipName ->
                                    scope.launch {
                                        val outZip = File(currentPath, zipName)
                                        ArchiveEngine.compressZip(paths.map { File(it) }, outZip)
                                            .onSuccess { count ->
                                                selectedPaths = emptySet()
                                                refreshDirTick++
                                                showInstantSnackbar("Arsip $zipName dibuat ($count berkas)")
                                            }
                                            .onFailure { err ->
                                                showInstantSnackbar(err.message ?: "Gagal mengompres ZIP.")
                                            }
                                    }
                                },
                                onShare = { entry ->
                                    FileIntentHelper.shareFile(context, entry)
                                        .onFailure { showInstantSnackbar(it.message ?: "Gagal membagikan berkas.") }
                                },
                                onComputeChecksums = { entry, callback ->
                                    scope.launch {
                                        val res = withContext(Dispatchers.IO) {
                                            ChecksumCalculator.compute(File(entry.path)).getOrNull()
                                        }
                                        callback(res)
                                    }
                                },
                                onRequestAllFiles = onRequestAllFilesAccess,
                                onRequestShizuku = onRequestShizukuAccess,
                                onRequestSaf = onRequestSafTree,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        PxDestination.SETTINGS -> {
                            SettingsScreen(
                                config = config,
                                onUpdateConfig = { updateConfig(it); onRefreshAccess() },
                                onRequestAllFiles = onRequestAllFilesAccess,
                                onRequestShizuku = onRequestShizukuAccess,
                                onRequestSaf = onRequestSafTree,
                                onCheckUpdate = {
                                    scope.launch {
                                        updater.checkLatestRelease()
                                            .onSuccess { rel ->
                                                if (rel.isNewerThanCurrent) {
                                                    availableRelease = rel
                                                    destination = PxDestination.DASHBOARD
                                                    showInstantSnackbar("Pembaruan ${rel.tagName} tersedia")
                                                } else {
                                                    showInstantSnackbar(strings.alreadyLatest)
                                                }
                                            }
                                            .onFailure { err ->
                                                showInstantSnackbar(err.message ?: "Gagal memeriksa pembaruan.")
                                            }
                                    }
                                },
                                onExportBackup = {
                                    scope.launch {
                                        runCatching {
                                            val dl = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                                            val outFile = File(dl, "px-files-backup.pxfiles")
                                            outFile.writeText(store.exportBackupJson(config), Charsets.UTF_8)
                                            outFile.absolutePath
                                        }.onSuccess { path ->
                                            showInstantSnackbar("Backup tersimpan: $path")
                                        }.onFailure { err ->
                                            showInstantSnackbar(err.message ?: "Gagal mengekspor konfigurasi.")
                                        }
                                    }
                                },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
