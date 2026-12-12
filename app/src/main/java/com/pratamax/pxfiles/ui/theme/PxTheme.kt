package com.pratamax.pxfiles.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.pratamax.pxfiles.core.storage.PxThemeMode

@Immutable
data class PxColors(
    val background: Color,
    val surface: Color,
    val elevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val primaryCtaBg: Color,
    val primaryCtaText: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val isDark: Boolean
)

val AmoledPxColors = PxColors(
    background = Color(0xFF000000),
    surface = Color(0xFF141414),
    elevated = Color(0xFF1F1F1F),
    border = Color(0xFF262626),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFA1A1AA),
    primaryCtaBg = Color(0xFFFFFFFF),
    primaryCtaText = Color(0xFF000000),
    success = Color(0xFF22C55E),
    warning = Color(0xFFF59E0B),
    danger = Color(0xFFEF4444),
    isDark = true
)

val DarkPxColors = PxColors(
    background = Color(0xFF0F1115),
    surface = Color(0xFF181B22),
    elevated = Color(0xFF232732),
    border = Color(0xFF2C313E),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    primaryCtaBg = Color(0xFFFFFFFF),
    primaryCtaText = Color(0xFF0F1115),
    success = Color(0xFF22C55E),
    warning = Color(0xFFF59E0B),
    danger = Color(0xFFEF4444),
    isDark = true
)

val LightPxColors = PxColors(
    background = Color(0xFFF8FAFC),
    surface = Color(0xFFFFFFFF),
    elevated = Color(0xFFF1F5F9),
    border = Color(0xFFE2E8F0),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF64748B),
    primaryCtaBg = Color(0xFF0F172A),
    primaryCtaText = Color(0xFFFFFFFF),
    success = Color(0xFF16A34A),
    warning = Color(0xFFF59E0B),
    danger = Color(0xFFDC2626),
    isDark = false
)

val LocalPxColors = staticCompositionLocalOf { AmoledPxColors }

@Composable
fun PxFilesTheme(
    themeMode: PxThemeMode,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val pxColors = when (themeMode) {
        PxThemeMode.AMOLED -> AmoledPxColors
        PxThemeMode.DARK -> DarkPxColors
        PxThemeMode.LIGHT -> LightPxColors
        PxThemeMode.SYSTEM -> if (systemDark) DarkPxColors else LightPxColors
    }

    val m3Scheme = if (pxColors.isDark) {
        darkColorScheme(
            primary = pxColors.primaryCtaBg,
            onPrimary = pxColors.primaryCtaText,
            background = pxColors.background,
            onBackground = pxColors.textPrimary,
            surface = pxColors.surface,
            onSurface = pxColors.textPrimary,
            surfaceVariant = pxColors.elevated,
            onSurfaceVariant = pxColors.textSecondary,
            outline = pxColors.border,
            error = pxColors.danger
        )
    } else {
        lightColorScheme(
            primary = pxColors.primaryCtaBg,
            onPrimary = pxColors.primaryCtaText,
            background = pxColors.background,
            onBackground = pxColors.textPrimary,
            surface = pxColors.surface,
            onSurface = pxColors.textPrimary,
            surfaceVariant = pxColors.elevated,
            onSurfaceVariant = pxColors.textSecondary,
            outline = pxColors.border,
            error = pxColors.danger
        )
    }

    CompositionLocalProvider(LocalPxColors provides pxColors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            content = content
        )
    }
}
