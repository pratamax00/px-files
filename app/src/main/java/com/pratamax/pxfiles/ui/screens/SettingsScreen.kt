package com.pratamax.pxfiles.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxfiles.BuildConfig
import com.pratamax.pxfiles.core.storage.PxFilesConfig
import com.pratamax.pxfiles.core.storage.PxLanguage
import com.pratamax.pxfiles.core.storage.PxThemeMode
import com.pratamax.pxfiles.ui.theme.LocalPxColors
import com.pratamax.pxfiles.ui.theme.LocalPxStrings

@Composable
fun SettingsScreen(
    config: PxFilesConfig,
    onUpdateConfig: (PxFilesConfig) -> Unit,
    onRequestAllFiles: () -> Unit,
    onRequestShizuku: () -> Unit,
    onRequestSaf: () -> Unit,
    onCheckUpdate: () -> Unit,
    onExportBackup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SettingsCard(title = strings.settingsAppearance) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PxThemeMode.entries.forEach { mode ->
                        val selected = config.themeMode == mode
                        ChipPill(
                            label = mode.name,
                            selected = selected,
                            onClick = { onUpdateConfig(config.copy(themeMode = mode)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            SettingsCard(title = strings.settingsLanguage) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        PxLanguage.ID to "Indonesia",
                        PxLanguage.EN to "English",
                        PxLanguage.ZH to "中文"
                    ).forEach { (lang, label) ->
                        ChipPill(
                            label = label,
                            selected = config.language == lang,
                            onClick = { onUpdateConfig(config.copy(language = lang)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            SettingsCard(title = strings.settingsAccess) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.settingsHiddenToggle,
                            color = colors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Switch(
                        checked = config.showHiddenFiles,
                        onCheckedChange = { onUpdateConfig(config.copy(showHiddenFiles = it)) }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.settingsRootToggle,
                            color = colors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = strings.settingsRootDesc,
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = config.rootModeEnabled,
                        onCheckedChange = { onUpdateConfig(config.copy(rootModeEnabled = it)) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SecondaryActionButton(
                        label = "All Files",
                        onClick = onRequestAllFiles,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryActionButton(
                        label = "Shizuku",
                        onClick = onRequestShizuku,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryActionButton(
                        label = "SAF",
                        onClick = onRequestSaf,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            SettingsCard(title = strings.settingsUpdateSection) {
                Button(
                    onClick = onCheckUpdate,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryCtaBg,
                        contentColor = colors.primaryCtaText
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(strings.checkUpdate, fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                SecondaryActionButton(
                    label = strings.backupConfig,
                    onClick = onExportBackup,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "PX-Files v${BuildConfig.VERSION_NAME} • pratamax00/px-files",
                    color = colors.textSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    val colors = LocalPxColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Text(
            text = title.uppercase(),
            color = colors.textSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.1.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun ChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) colors.primaryCtaBg else colors.elevated)
            .border(1.dp, if (selected) colors.primaryCtaBg else colors.border, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color = if (selected) colors.primaryCtaText else colors.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SecondaryActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.elevated,
            contentColor = colors.textPrimary
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
