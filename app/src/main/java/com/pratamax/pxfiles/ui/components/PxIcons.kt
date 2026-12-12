package com.pratamax.pxfiles.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Vektor ikon ringan inline (menggantikan material-icons-extended sesuai standar PX Suite).
 */
object PxIcons {

    val Folder: ImageVector by lazy {
        icon("Folder") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 7f)
                verticalLineTo(18f)
                curveTo(3f, 19.1f, 3.9f, 20f, 5f, 20f)
                horizontalLineTo(19f)
                curveTo(20.1f, 20f, 21f, 19.1f, 21f, 18f)
                verticalLineTo(9f)
                curveTo(21f, 7.9f, 20.1f, 7f, 19f, 7f)
                horizontalLineTo(11.5f)
                lineTo(9.5f, 5f)
                horizontalLineTo(5f)
                curveTo(3.9f, 5f, 3f, 5.9f, 3f, 7f)
                close()
            }
        }
    }

    val FileDoc: ImageVector by lazy {
        icon("FileDoc") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(14f, 3f)
                horizontalLineTo(7f)
                curveTo(5.9f, 3f, 5f, 3.9f, 5f, 5f)
                verticalLineTo(19f)
                curveTo(5f, 20.1f, 5.9f, 21f, 7f, 21f)
                horizontalLineTo(17f)
                curveTo(18.1f, 21f, 19f, 20.1f, 19f, 19f)
                verticalLineTo(8f)
                close()
                moveTo(14f, 3f)
                verticalLineTo(8f)
                horizontalLineTo(19f)
            }
        }
    }

    val Archive: ImageVector by lazy {
        icon("Archive") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 5f)
                horizontalLineTo(20f)
                verticalLineTo(9f)
                horizontalLineTo(4f)
                close()
                moveTo(5.5f, 9f)
                verticalLineTo(19f)
                horizontalLineTo(18.5f)
                verticalLineTo(9f)
                moveTo(10f, 13f)
                horizontalLineTo(14f)
            }
        }
    }

    val Video: ImageVector by lazy {
        icon("Video") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 6f)
                horizontalLineTo(20f)
                verticalLineTo(18f)
                horizontalLineTo(4f)
                close()
                moveTo(10f, 9.5f)
                lineTo(15f, 12f)
                lineTo(10f, 14.5f)
                close()
            }
        }
    }

    val ShieldKey: ImageVector by lazy {
        icon("ShieldKey") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 3f)
                lineTo(19f, 6f)
                verticalLineTo(11.5f)
                curveTo(19f, 16f, 16f, 19.5f, 12f, 21f)
                curveTo(8f, 19.5f, 5f, 16f, 5f, 11.5f)
                verticalLineTo(6f)
                close()
                moveTo(9.5f, 12f)
                lineTo(11.2f, 13.7f)
                lineTo(14.8f, 10.1f)
            }
        }
    }

    val StorageDrive: ImageVector by lazy {
        icon("StorageDrive") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 6f)
                horizontalLineTo(20f)
                verticalLineTo(18f)
                horizontalLineTo(4f)
                close()
                moveTo(4f, 13.5f)
                horizontalLineTo(20f)
                moveTo(7.5f, 15.8f)
                horizontalLineTo(8.5f)
                moveTo(11f, 15.8f)
                horizontalLineTo(12f)
            }
        }
    }

    val GridView: ImageVector by lazy {
        icon("GridView") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 4f); horizontalLineTo(10f); verticalLineTo(10f); horizontalLineTo(4f); close()
                moveTo(14f, 4f); horizontalLineTo(20f); verticalLineTo(10f); horizontalLineTo(14f); close()
                moveTo(4f, 14f); horizontalLineTo(10f); verticalLineTo(20f); horizontalLineTo(4f); close()
                moveTo(14f, 14f); horizontalLineTo(20f); verticalLineTo(20f); horizontalLineTo(14f); close()
            }
        }
    }

    val ListView: ImageVector by lazy {
        icon("ListView") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(4f, 6f); horizontalLineTo(20f)
                moveTo(4f, 12f); horizontalLineTo(20f)
                moveTo(4f, 18f); horizontalLineTo(20f)
            }
        }
    }

    val Copy: ImageVector by lazy {
        icon("Copy") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(9f, 9f); horizontalLineTo(19f); verticalLineTo(19f); horizontalLineTo(9f); close()
                moveTo(5f, 15f); verticalLineTo(5f); horizontalLineTo(15f)
            }
        }
    }

    val Move: ImageVector by lazy {
        icon("Move") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5f, 12f); horizontalLineTo(19f)
                moveTo(14f, 7f); lineTo(19f, 12f); lineTo(14f, 17f)
            }
        }
    }

    val CodeFile: ImageVector by lazy {
        icon("CodeFile") {
            path(
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8f, 8f); lineTo(4f, 12f); lineTo(8f, 16f)
                moveTo(16f, 8f); lineTo(20f, 12f); lineTo(16f, 16f)
                moveTo(13.5f, 6f); lineTo(10.5f, 18f)
            }
        }
    }

    private fun icon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector {
        return ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
    }
}
