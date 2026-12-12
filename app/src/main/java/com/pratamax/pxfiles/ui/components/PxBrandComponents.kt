package com.pratamax.pxfiles.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pratamax.pxfiles.core.updater.ReleaseInfo
import com.pratamax.pxfiles.ui.theme.LocalPxColors
import com.pratamax.pxfiles.ui.theme.LocalPxStrings

/**
 * Logo 1:1 PX Product sesuai px-standards/BRAND-GUIDELINES.md:
 * - Compact Header: 42dp x 42dp, radius 11dp, Canvas PX 25dp x 18dp, wordmark FILES 5.5sp
 * - Splash: 92dp x 92dp, radius 22dp, Canvas PX 56dp x 40dp, wordmark FILES 9.5sp
 */
@Composable
fun PxFilesLogoMark(
    compact: Boolean = true,
    modifier: Modifier = Modifier
) {
    val boxSize: Dp = if (compact) 42.dp else 92.dp
    val radius: Dp = if (compact) 11.dp else 22.dp
    val canvasW: Dp = if (compact) 25.dp else 56.dp
    val canvasH: Dp = if (compact) 18.dp else 40.dp
    val gap: Dp = if (compact) 2.dp else 6.dp
    val fontSize = if (compact) 5.5.sp else 9.5.sp
    val letterSpacing = if (compact) 1.0.sp else 2.6.sp

    Box(
        modifier = modifier
            .size(boxSize)
            .clip(RoundedCornerShape(radius))
            .background(Color.Black)
            .border(1.dp, Color(0xFF262626), RoundedCornerShape(radius)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PxMonogramCanvas(modifier = Modifier.size(canvasW, canvasH))
            Spacer(modifier = Modifier.height(gap))
            Text(
                text = "FILES",
                color = Color(0xFFD4D4D8),
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = letterSpacing,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PxMonogramCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 60f
        val sy = size.height / 42f

        val pPath = Path().apply {
            fillType = PathFillType.EvenOdd
            moveTo(0f * sx, 0f * sy)
            lineTo(20f * sx, 0f * sy)
            cubicTo(27.5f * sx, 0f * sy, 31f * sx, 4.5f * sy, 31f * sx, 11.5f * sy)
            cubicTo(31f * sx, 18.5f * sy, 27.5f * sx, 23f * sy, 20f * sx, 23f * sy)
            lineTo(9f * sx, 23f * sy)
            lineTo(9f * sx, 42f * sy)
            lineTo(0f * sx, 42f * sy)
            close()

            moveTo(9f * sx, 7.5f * sy)
            lineTo(18.5f * sx, 7.5f * sy)
            cubicTo(21.5f * sx, 7.5f * sy, 22.8f * sx, 9f * sy, 22.8f * sx, 11.5f * sy)
            cubicTo(22.8f * sx, 14f * sy, 21.5f * sx, 15.5f * sy, 18.5f * sx, 15.5f * sy)
            lineTo(9f * sx, 15.5f * sy)
            close()
        }
        drawPath(pPath, color = Color.White)

        val xMain = Path().apply {
            moveTo(31f * sx, 0f * sy)
            lineTo(40.5f * sx, 0f * sy)
            lineTo(60f * sx, 42f * sy)
            lineTo(50.5f * sx, 42f * sy)
            close()
        }
        drawPath(xMain, color = Color.White)

        val xTopWing = Path().apply {
            moveTo(50.5f * sx, 0f * sy)
            lineTo(60f * sx, 0f * sy)
            lineTo(51.8f * sx, 17.6f * sy)
            lineTo(47.1f * sx, 7.3f * sy)
            close()
        }
        drawPath(xTopWing, color = Color(0xFFD4D4D8))

        val xBottomWing = Path().apply {
            moveTo(39.2f * sx, 24.4f * sy)
            lineTo(43.9f * sx, 34.7f * sy)
            lineTo(40.5f * sx, 42f * sy)
            lineTo(31f * sx, 42f * sy)
            close()
        }
        drawPath(xBottomWing, color = Color(0xFFD4D4D8))
    }
}

@Composable
fun FloatingUpdateBanner(
    release: ReleaseInfo,
    downloadProgress: Float?,
    onDownload: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPxColors.current
    val strings = LocalPxStrings.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(1.dp, colors.border, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${strings.updateAvailablePrefix} ${release.tagName}",
                color = colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = colors.textSecondary, fontSize = 12.sp)
            }
        }
        Text(
            text = release.changelog,
            color = colors.textSecondary,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (downloadProgress != null) {
            LinearProgressIndicator(
                progress = { downloadProgress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = colors.success,
                trackColor = colors.elevated
            )
        } else {
            Button(
                onClick = onDownload,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryCtaBg,
                    contentColor = colors.primaryCtaText
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(strings.downloadUpdate, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
