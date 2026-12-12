package com.pratamax.pxfiles.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxfiles.core.fs.AccessTier
import com.pratamax.pxfiles.core.fs.FileCategory
import com.pratamax.pxfiles.core.fs.PathSafety
import com.pratamax.pxfiles.core.fs.PxFileEntry
import com.pratamax.pxfiles.core.fs.TierResolution
import com.pratamax.pxfiles.core.ops.ClipboardMode
import com.pratamax.pxfiles.core.ops.ConflictPolicy
import com.pratamax.pxfiles.core.ops.FileChecksums
import com.pratamax.pxfiles.core.ops.FileClipboard
import com.pratamax.pxfiles.core.ops.FileIntentHelper
import com.pratamax.pxfiles.core.ops.OperationProgress
import com.pratamax.pxfiles.core.storage.ExplorerViewMode
import com.pratamax.pxfiles.core.storage.SortField
import com.pratamax.pxfiles.ui.components.PxIcons
import com.pratamax.pxfiles.ui.theme.LocalPxColors
import com.pratamax.pxfiles.ui.theme.LocalPxStrings

data class ExplorerTabState(
    val id: Int,
    val path: String
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExplorerScreen(
    tabs: List<ExplorerTabState>,
    activeTabIndex: Int,
    entries: List<PxFileEntry>,
    tierResolution: TierResolution,
    isLoading: Boolean,
    viewMode: ExplorerViewMode,
    sortField: SortField,
    searchQuery: String,
    selectedPaths: Set<String>,
    clipboard: FileClipboard?,
    opsProgress: OperationProgress,
    onSelectTab: (Int) -> Unit,
    onAddTab: () -> Unit,
    onCloseTab: (Int) -> Unit,
    onNavigate: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleViewMode: () -> Unit,
    onChangeSort: (SortField) -> Unit,
    onToggleSelect: (String) -> Unit,
    onClearSelection: () -> Unit,
    onOpenEntry: (PxFileEntry) -> Unit,
    onOpenWithPxPlayer: (PxFileEntry) -> Unit,
    onViewText: (PxFileEntry) -> Unit,
    onCreateFolder: (String) -> Unit,
    onCreateFile: (String) -> Unit,
    onRename: (PxFileEntry, String) -> Unit,
    onDeletePaths: (List<String>) -> Unit,
    onSetClipboard: (ClipboardMode, List<String>) -> Unit,
    onPaste: (ConflictPolicy) -> Unit,
    onClearClipboard: () -> Unit,
    onExtractZip: (PxFileEntry) -> Unit,
    onCompressZip: (List<String>, String) -> Unit,
    onShare: (PxFileEntry) -> Unit,
    onComputeChecksums: (PxFileEntry, (FileChecksums?) -> Unit) -> Unit,
    onRequestAllFiles: () -> Unit,
    onRequestShizuku: () -> Unit,
    onRequestSaf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current
    val currentPath = tabs.getOrNull(activeTabIndex)?.path ?: "/storage/emulated/0"

    var showCreateDialog by remember { mutableStateOf<Boolean?>(null) } // true=folder, false=file
    var renameTarget by remember { mutableStateOf<PxFileEntry?>(null) }
    var propsTarget by remember { mutableStateOf<PxFileEntry?>(null) }
    var propsChecksums by remember { mutableStateOf<FileChecksums?>(null) }
    var showConflictDialog by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showZipDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // Multi-Tab Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = index == activeTabIndex
                val title = tab.path.trimEnd('/').substringAfterLast('/').ifBlank { "/" }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (isSelected) colors.primaryCtaBg else colors.surface)
                        .border(1.dp, if (isSelected) colors.primaryCtaBg else colors.border, RoundedCornerShape(9.dp))
                        .clickable { onSelectTab(index) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        color = if (isSelected) colors.primaryCtaText else colors.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    if (tabs.size > 1) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = if (isSelected) colors.primaryCtaText else colors.textSecondary,
                            modifier = Modifier
                                .size(13.dp)
                                .clickable { onCloseTab(index) }
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(colors.elevated)
                    .border(1.dp, colors.border, RoundedCornerShape(9.dp))
                    .clickable(onClick = onAddTab)
                    .padding(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New Tab",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Breadcrumb Bar
        BreadcrumbBar(
            currentPath = currentPath,
            tier = (tierResolution as? TierResolution.Granted)?.tier,
            onNavigate = onNavigate
        )

        // Search & Controls Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text(strings.searchPlaceholder, fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                shape = RoundedCornerShape(10.dp)
            )
            IconButton(onClick = onToggleViewMode) {
                Icon(
                    imageVector = if (viewMode == ExplorerViewMode.LIST) PxIcons.GridView else PxIcons.ListView,
                    contentDescription = "Toggle View",
                    tint = colors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Box {
                IconButton(onClick = { showSortMenu = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = colors.textPrimary)
                }
                DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(strings.newFolder) },
                        onClick = { showSortMenu = false; showCreateDialog = true }
                    )
                    DropdownMenuItem(
                        text = { Text(strings.newFile) },
                        onClick = { showSortMenu = false; showCreateDialog = false }
                    )
                    SortField.entries.forEach { field ->
                        DropdownMenuItem(
                            text = { Text("Sort: ${field.name}" + if (field == sortField) " ✓" else "") },
                            onClick = { showSortMenu = false; onChangeSort(field) }
                        )
                    }
                }
            }
        }

        // Operation Progress Bar
        if (opsProgress.isRunning) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "${opsProgress.label} (${opsProgress.completed}/${opsProgress.total}): ${opsProgress.currentFile}",
                    color = colors.textPrimary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { opsProgress.fraction },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                    color = colors.success,
                    trackColor = colors.elevated
                )
            }
        }

        // Multi-Select Action Bar
        if (selectedPaths.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.elevated)
                    .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${selectedPaths.size} ${strings.itemsLabel}",
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { onSetClipboard(ClipboardMode.COPY, selectedPaths.toList()) }) {
                        Icon(PxIcons.Copy, contentDescription = strings.copy, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onSetClipboard(ClipboardMode.MOVE, selectedPaths.toList()) }) {
                        Icon(PxIcons.Move, contentDescription = strings.move, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { showZipDialog = true }) {
                        Icon(PxIcons.Archive, contentDescription = strings.compressZip, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onDeletePaths(selectedPaths.toList()) }) {
                        Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = colors.danger, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onClearSelection) {
                        Icon(Icons.Default.Close, contentDescription = strings.cancel, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Clipboard Paste Banner
        if (clipboard != null && clipboard.sourcePaths.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.success, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${if (clipboard.mode == ClipboardMode.COPY) strings.copy else strings.move}: ${clipboard.sourcePaths.size} ${strings.itemsLabel}",
                    color = colors.textPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onClearClipboard) {
                        Text(strings.cancel, color = colors.textSecondary, fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            val existingNames = entries.map { it.name }.toSet()
                            val hasConflict = clipboard.sourcePaths.any {
                                it.trimEnd('/').substringAfterLast('/') in existingNames
                            }
                            if (hasConflict) showConflictDialog = true else onPaste(ConflictPolicy.KEEP_BOTH)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryCtaBg,
                            contentColor = colors.primaryCtaText
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(strings.pasteHere, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Main Content Area
        when (tierResolution) {
            is TierResolution.RequiresAllFilesPermission -> {
                ProtectedAccessCard(
                    title = strings.protectedTitle,
                    description = strings.protectedAllFilesDesc,
                    primaryLabel = strings.actionGrant,
                    onPrimary = onRequestAllFiles
                )
            }
            is TierResolution.RequiresShizukuOrSaf -> {
                ProtectedAccessCard(
                    title = strings.protectedTitle,
                    description = strings.protectedShizukuDesc,
                    primaryLabel = strings.accessShizuku,
                    onPrimary = onRequestShizuku,
                    secondaryLabel = strings.actionAuthorizeSaf,
                    onSecondary = onRequestSaf
                )
            }
            is TierResolution.RequiresRootMode -> {
                ProtectedAccessCard(
                    title = strings.protectedTitle,
                    description = strings.protectedRootDesc,
                    primaryLabel = strings.navSettings,
                    onPrimary = {}
                )
            }
            is TierResolution.Granted -> {
                if (isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                        color = colors.textPrimary,
                        trackColor = colors.elevated
                    )
                }

                if (entries.isEmpty() && !isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(strings.emptyFolder, color = colors.textSecondary, fontSize = 13.sp)
                    }
                } else if (viewMode == ExplorerViewMode.LIST) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(entries, key = { it.path }) { entry ->
                            FileListRow(
                                entry = entry,
                                selected = entry.path in selectedPaths,
                                onClick = {
                                    if (selectedPaths.isNotEmpty()) onToggleSelect(entry.path)
                                    else onOpenEntry(entry)
                                },
                                onLongClick = { onToggleSelect(entry.path) },
                                onOpenWithPxPlayer = { onOpenWithPxPlayer(entry) },
                                onViewText = { onViewText(entry) },
                                onExtractZip = { onExtractZip(entry) },
                                onCopy = { onSetClipboard(ClipboardMode.COPY, listOf(entry.path)) },
                                onMove = { onSetClipboard(ClipboardMode.MOVE, listOf(entry.path)) },
                                onRename = { renameTarget = entry },
                                onProperties = {
                                    propsTarget = entry
                                    propsChecksums = null
                                    if (!entry.isDirectory) {
                                        onComputeChecksums(entry) { propsChecksums = it }
                                    }
                                },
                                onShare = { onShare(entry) },
                                onDelete = { onDeletePaths(listOf(entry.path)) }
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(entries, key = { it.path }) { entry ->
                            val isSelected = entry.path in selectedPaths
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) colors.elevated else colors.surface)
                                    .border(1.dp, if (isSelected) colors.primaryCtaBg else colors.border, RoundedCornerShape(12.dp))
                                    .combinedClickable(
                                        onClick = {
                                            if (selectedPaths.isNotEmpty()) onToggleSelect(entry.path)
                                            else onOpenEntry(entry)
                                        },
                                        onLongClick = { onToggleSelect(entry.path) }
                                    )
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = iconForCategory(entry.category),
                                    contentDescription = null,
                                    tint = if (entry.isDirectory) colors.warning else colors.textPrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = entry.name,
                                    color = colors.textPrimary,
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Create Folder / File Dialog
    showCreateDialog?.let { isFolder ->
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = null },
            title = { Text(if (isFolder) strings.newFolder else strings.newFile) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    placeholder = { Text(if (isFolder) "folder_baru" else "catatan.txt") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (name.isNotBlank()) {
                            if (isFolder) onCreateFolder(name.trim()) else onCreateFile(name.trim())
                            showCreateDialog = null
                        }
                    }
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = null }) { Text(strings.cancel) }
            }
        )
    }

    // Rename Dialog
    renameTarget?.let { target ->
        var newName by remember(target.path) { mutableStateOf(target.name) }
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text(strings.rename) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newName.isNotBlank() && newName != target.name) {
                            onRename(target, newName.trim())
                        }
                        renameTarget = null
                    }
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text(strings.cancel) }
            }
        )
    }

    // Compress ZIP Dialog
    if (showZipDialog) {
        var zipName by remember { mutableStateOf("archive.zip") }
        AlertDialog(
            onDismissRequest = { showZipDialog = false },
            title = { Text(strings.compressZip) },
            text = {
                OutlinedTextField(
                    value = zipName,
                    onValueChange = { zipName = it },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val finalName = if (zipName.endsWith(".zip", true)) zipName.trim() else "${zipName.trim()}.zip"
                        onCompressZip(selectedPaths.toList(), finalName)
                        showZipDialog = false
                    }
                ) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showZipDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    // Conflict Policy Dialog
    if (showConflictDialog) {
        AlertDialog(
            onDismissRequest = { showConflictDialog = false },
            title = { Text(strings.conflictTitle) },
            text = { Text(strings.conflictBody) },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { showConflictDialog = false; onPaste(ConflictPolicy.SKIP) }) {
                        Text(strings.skip)
                    }
                    TextButton(onClick = { showConflictDialog = false; onPaste(ConflictPolicy.KEEP_BOTH) }) {
                        Text(strings.keepBoth)
                    }
                    TextButton(onClick = { showConflictDialog = false; onPaste(ConflictPolicy.OVERWRITE) }) {
                        Text(strings.overwrite, color = colors.danger)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showConflictDialog = false }) { Text(strings.cancel) }
            }
        )
    }

    // Properties & Checksums Dialog
    propsTarget?.let { entry ->
        AlertDialog(
            onDismissRequest = { propsTarget = null },
            title = { Text(entry.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Path: ${entry.path}", fontSize = 12.sp)
                    Text("Tier: ${entry.tier.name}", fontSize = 12.sp)
                    if (!entry.isDirectory) {
                        Text("Size: ${FileIntentHelper.formatBytes(entry.sizeBytes)}", fontSize = 12.sp)
                    }
                    if (entry.permissions.isNotBlank()) {
                        Text("Mode: ${entry.permissions}", fontSize = 12.sp)
                    }
                    if (!entry.isDirectory) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(strings.checksums, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        val cs = propsChecksums
                        if (cs == null) {
                            Text("Menghitung...", fontSize = 11.sp, color = colors.textSecondary)
                        } else {
                            Text("MD5: ${cs.md5}", fontSize = 10.sp)
                            Text("SHA-1: ${cs.sha1}", fontSize = 10.sp)
                            Text("SHA-256: ${cs.sha256}", fontSize = 10.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { propsTarget = null }) { Text(strings.confirm) }
            }
        )
    }
}

@Composable
private fun BreadcrumbBar(
    currentPath: String,
    tier: AccessTier?,
    onNavigate: (String) -> Unit
) {
    val colors = LocalPxColors.current
    val norm = PathSafety.normalizePath(currentPath)
    val segments = norm.split('/').filter { it.isNotEmpty() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (tier != null) {
            TierBadge(tier)
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = "/",
            color = colors.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable { onNavigate("/") }
                .padding(horizontal = 6.dp, vertical = 3.dp)
        )
        var acc = ""
        segments.forEachIndexed { idx, seg ->
            acc = "$acc/$seg"
            val target = acc
            Text("›", color = colors.textSecondary, fontSize = 12.sp)
            Text(
                text = seg,
                color = if (idx == segments.lastIndex) colors.textPrimary else colors.textSecondary,
                fontSize = 12.sp,
                fontWeight = if (idx == segments.lastIndex) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onNavigate(target) }
                    .padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileListRow(
    entry: PxFileEntry,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onOpenWithPxPlayer: () -> Unit,
    onViewText: () -> Unit,
    onExtractZip: () -> Unit,
    onCopy: () -> Unit,
    onMove: () -> Unit,
    onRename: () -> Unit,
    onProperties: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) colors.elevated else colors.surface)
            .border(1.dp, if (selected) colors.primaryCtaBg else colors.border, RoundedCornerShape(12.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = iconForCategory(entry.category),
            contentDescription = null,
            tint = if (entry.isDirectory) colors.warning else colors.textPrimary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.name,
                color = colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val meta = if (entry.isDirectory) {
                entry.permissions.ifBlank { "Folder" }
            } else {
                "${FileIntentHelper.formatBytes(entry.sizeBytes)} • ${entry.extension.uppercase().ifBlank { "FILE" }}"
            }
            Text(
                text = meta,
                color = colors.textSecondary,
                fontSize = 11.sp
            )
        }
        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
            }
            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                if (entry.category == FileCategory.VIDEO) {
                    DropdownMenuItem(
                        text = { Text(strings.openWithPxPlayer) },
                        onClick = { menuExpanded = false; onOpenWithPxPlayer() }
                    )
                }
                if (entry.isTextViewable) {
                    DropdownMenuItem(
                        text = { Text("Lihat Teks / Kode") },
                        onClick = { menuExpanded = false; onViewText() }
                    )
                }
                if (entry.extension == "zip") {
                    DropdownMenuItem(
                        text = { Text(strings.extractZip) },
                        onClick = { menuExpanded = false; onExtractZip() }
                    )
                }
                DropdownMenuItem(text = { Text(strings.copy) }, onClick = { menuExpanded = false; onCopy() })
                DropdownMenuItem(text = { Text(strings.move) }, onClick = { menuExpanded = false; onMove() })
                DropdownMenuItem(text = { Text(strings.rename) }, onClick = { menuExpanded = false; onRename() })
                DropdownMenuItem(text = { Text(strings.properties) }, onClick = { menuExpanded = false; onProperties() })
                if (!entry.isDirectory) {
                    DropdownMenuItem(text = { Text("Share") }, onClick = { menuExpanded = false; onShare() })
                }
                DropdownMenuItem(
                    text = { Text(strings.delete, color = colors.danger) },
                    onClick = { menuExpanded = false; onDelete() }
                )
            }
        }
    }
}

@Composable
private fun ProtectedAccessCard(
    title: String,
    description: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null
) {
    val colors = LocalPxColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(16.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(PxIcons.ShieldKey, contentDescription = null, tint = colors.warning, modifier = Modifier.size(28.dp))
        Text(title, color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(description, color = colors.textSecondary, fontSize = 13.sp, lineHeight = 19.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onPrimary,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryCtaBg,
                    contentColor = colors.primaryCtaText
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(primaryLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            if (secondaryLabel != null && onSecondary != null) {
                Button(
                    onClick = onSecondary,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.elevated,
                        contentColor = colors.textPrimary
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(secondaryLabel, fontSize = 12.sp)
                }
            }
        }
    }
}

private fun iconForCategory(category: FileCategory) = when (category) {
    FileCategory.FOLDER -> PxIcons.Folder
    FileCategory.VIDEO -> PxIcons.Video
    FileCategory.ARCHIVE -> PxIcons.Archive
    FileCategory.CODE -> PxIcons.CodeFile
    else -> PxIcons.FileDoc
}
