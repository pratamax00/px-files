package com.pratamax.pxfiles.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxfiles.core.fs.AccessTier
import com.pratamax.pxfiles.core.fs.StorageVolumeInfo
import com.pratamax.pxfiles.core.ops.FileIntentHelper
import com.pratamax.pxfiles.core.storage.FileBookmark
import com.pratamax.pxfiles.ui.components.PxIcons
import com.pratamax.pxfiles.ui.theme.LocalPxColors
import com.pratamax.pxfiles.ui.theme.LocalPxStrings

@Composable
fun DashboardScreen(
    volumes: List<StorageVolumeInfo>,
    bookmarks: List<FileBookmark>,
    hasAllFilesAccess: Boolean,
    shizukuReady: Boolean,
    safCount: Int,
    rootEnabled: Boolean,
    rootAvailable: Boolean,
    onOpenPath: (String) -> Unit,
    onRequestAllFiles: () -> Unit,
    onRequestShizuku: () -> Unit,
    onRequestSaf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTitle(strings.storageOverview)
        }

        items(volumes, key = { it.id }) { vol ->
            StorageVolumeCard(
                volume = vol,
                onClick = { onOpenPath(vol.path) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionTitle(strings.accessEngine)
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AccessTierRow(
                    title = strings.accessAllFiles,
                    active = hasAllFilesAccess,
                    statusText = if (hasAllFilesAccess) strings.statusGranted else strings.statusNeeded,
                    actionLabel = if (!hasAllFilesAccess) strings.actionGrant else null,
                    onAction = onRequestAllFiles
                )
                AccessTierRow(
                    title = strings.accessShizuku,
                    active = shizukuReady,
                    statusText = if (shizukuReady) strings.statusReady else strings.statusInactive,
                    actionLabel = if (!shizukuReady) strings.actionGrant else null,
                    onAction = onRequestShizuku
                )
                AccessTierRow(
                    title = strings.accessSaf,
                    active = safCount > 0,
                    statusText = if (safCount > 0) "$safCount folder" else strings.statusInactive,
                    actionLabel = strings.actionAuthorizeSaf,
                    onAction = onRequestSaf
                )
                AccessTierRow(
                    title = strings.accessRoot,
                    active = rootEnabled && rootAvailable,
                    statusText = when {
                        rootEnabled && rootAvailable -> strings.statusGranted
                        rootEnabled -> "su N/A"
                        else -> strings.statusInactive
                    },
                    actionLabel = null,
                    onAction = {}
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionTitle(strings.bookmarksTitle)
        }

        items(bookmarks, key = { it.id }) { bm ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.border, RoundedCornerShape(12.dp))
                    .clickable { onOpenPath(bm.path) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (bm.tier == AccessTier.SHIZUKU) PxIcons.ShieldKey else PxIcons.Folder,
                    contentDescription = null,
                    tint = if (bm.tier == AccessTier.SHIZUKU) colors.warning else colors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = bm.label,
                        color = colors.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = bm.path,
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TierBadge(bm.tier)
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    val colors = LocalPxColors.current
    Text(
        text = title.uppercase(),
        color = colors.textSecondary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp
    )
}

@Composable
private fun StorageVolumeCard(
    volume: StorageVolumeInfo,
    onClick: () -> Unit
) {
    val colors = LocalPxColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when (volume.tier) {
                    AccessTier.SHIZUKU, AccessTier.ROOT -> PxIcons.ShieldKey
                    else -> PxIcons.StorageDrive
                },
                contentDescription = null,
                tint = colors.textPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = volume.label,
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = volume.path,
                    color = colors.textSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TierBadge(volume.tier)
        }

        if (volume.totalBytes > 0L) {
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { volume.usedFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (volume.usedFraction > 0.9f) colors.danger else colors.textPrimary,
                trackColor = colors.elevated
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${FileIntentHelper.formatBytes(volume.usedBytes)} / ${FileIntentHelper.formatBytes(volume.totalBytes)}",
                    color = colors.textSecondary,
                    fontSize = 11.sp
                )
                Text(
                    text = "${FileIntentHelper.formatBytes(volume.availableBytes)} free",
                    color = colors.success,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun AccessTierRow(
    title: String,
    active: Boolean,
    statusText: String,
    actionLabel: String?,
    onAction: () -> Unit
) {
    val colors = LocalPxColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (active) colors.success else colors.warning)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = statusText,
                color = if (active) colors.success else colors.textSecondary,
                fontSize = 11.sp
            )
        }
        if (actionLabel != null) {
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.elevated,
                    contentColor = colors.textPrimary
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(actionLabel, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun TierBadge(tier: AccessTier) {
    val colors = LocalPxColors.current
    val tint = when (tier) {
        AccessTier.LOCAL -> colors.textSecondary
        AccessTier.SHIZUKU -> colors.warning
        AccessTier.SAF -> colors.success
        AccessTier.ROOT -> colors.danger
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(colors.elevated)
            .border(1.dp, colors.border, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = tier.name,
            color = tint,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
    }
}
