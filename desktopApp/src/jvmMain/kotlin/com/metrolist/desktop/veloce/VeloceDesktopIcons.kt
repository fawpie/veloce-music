/*
 * Veloce Music (GPL-3.0) — Built on Metrolist (MetrolistGroup/Metrolist)
 */

package com.metrolist.desktop.veloce

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Pure Compose Multiplatform icon set for Veloce Desktop (Windows / Linux / macOS).
 */
object VeloceDesktopIcons {
    private val black = SolidColor(Color.Black)

    private fun vector(
        name: String,
        block: ImageVector.Builder.() -> Unit,
    ): ImageVector =
        ImageVector
            .Builder(
                name = name,
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply(block)
            .build()

    private fun ImageVector.Builder.strokePath(
        width: Float = 1.9f,
        block: PathBuilder.() -> Unit,
    ) {
        path(
            stroke = black,
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }

    val Home: ImageVector by lazy {
        vector("Home") {
            strokePath {
                moveTo(3.5f, 10.5f)
                lineTo(12f, 3.5f)
                lineTo(20.5f, 10.5f)
                verticalLineTo(19.5f)
                curveTo(20.5f, 20.1f, 20.0f, 20.5f, 19.5f, 20.5f)
                horizontalLineTo(14.5f)
                verticalLineTo(14.5f)
                horizontalLineTo(9.5f)
                verticalLineTo(20.5f)
                horizontalLineTo(4.5f)
                curveTo(4.0f, 20.5f, 3.5f, 20.1f, 3.5f, 19.5f)
                close()
            }
        }
    }

    val HomeFilled: ImageVector by lazy {
        vector("HomeFilled") {
            path(fill = black) {
                moveTo(12f, 3f)
                lineTo(3f, 10.5f)
                verticalLineTo(20f)
                curveTo(3f, 20.6f, 3.4f, 21f, 4f, 21f)
                horizontalLineTo(9.5f)
                verticalLineTo(14.5f)
                horizontalLineTo(14.5f)
                verticalLineTo(21f)
                horizontalLineTo(20f)
                curveTo(20.6f, 21f, 21f, 20.6f, 21f, 20f)
                verticalLineTo(10.5f)
                close()
            }
        }
    }

    val Search: ImageVector by lazy {
        vector("Search") {
            strokePath {
                moveTo(18f, 11f)
                arcTo(7f, 7f, 0f, true, true, 4f, 11f)
                arcTo(7f, 7f, 0f, true, true, 18f, 11f)
                moveTo(16.2f, 16.2f)
                lineTo(20.8f, 20.8f)
            }
        }
    }

    val Library: ImageVector by lazy {
        vector("Library") {
            strokePath {
                moveTo(4.5f, 5f)
                verticalLineTo(19f)
                moveTo(9.5f, 5f)
                verticalLineTo(19f)
                moveTo(14.5f, 6f)
                lineTo(19.5f, 18.5f)
            }
        }
    }

    val Globe: ImageVector by lazy {
        vector("Globe") {
            strokePath(1.75f) {
                moveTo(21f, 12f)
                arcTo(9f, 9f, 0f, true, true, 3f, 12f)
                arcTo(9f, 9f, 0f, true, true, 21f, 12f)
                moveTo(3.4f, 12f)
                horizontalLineTo(20.6f)
                moveTo(12f, 3f)
                curveTo(14.6f, 5.5f, 16f, 8.6f, 16f, 12f)
                curveTo(16f, 15.4f, 14.6f, 18.5f, 12f, 21f)
                curveTo(9.4f, 18.5f, 8f, 15.4f, 8f, 12f)
                curveTo(8f, 8.6f, 9.4f, 5.5f, 12f, 3f)
            }
        }
    }

    val Group: ImageVector by lazy {
        vector("Group") {
            strokePath(1.85f) {
                // Primary person head (center 9, 7.5, r=3.0)
                moveTo(12f, 7.5f)
                arcTo(3f, 3f, 0f, true, true, 6f, 7.5f)
                arcTo(3f, 3f, 0f, true, true, 12f, 7.5f)
                // Primary person shoulders
                moveTo(2.5f, 19.5f)
                verticalLineTo(18f)
                curveTo(2.5f, 15.6f, 4.4f, 13.8f, 6.8f, 13.8f)
                horizontalLineTo(11.2f)
                curveTo(13.6f, 13.8f, 15.5f, 15.6f, 15.5f, 18f)
                verticalLineTo(19.5f)
                // Companion head arc
                moveTo(16f, 5.4f)
                arcTo(2.4f, 2.4f, 0f, false, true, 16f, 10.2f)
                // Companion shoulder
                moveTo(17.8f, 14.1f)
                curveTo(19.9f, 14.5f, 21.5f, 16.0f, 21.5f, 18.1f)
                verticalLineTo(19.5f)
            }
        }
    }

    val BarChart: ImageVector by lazy {
        vector("BarChart") {
            strokePath(2.1f) {
                moveTo(5.5f, 19.5f)
                verticalLineTo(13f)
                moveTo(12f, 19.5f)
                verticalLineTo(6f)
                moveTo(18.5f, 19.5f)
                verticalLineTo(10f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        vector("Settings") {
            strokePath(1.8f) {
                moveTo(15f, 12f)
                arcTo(3f, 3f, 0f, true, true, 9f, 12f)
                arcTo(3f, 3f, 0f, true, true, 15f, 12f)
                moveTo(12f, 2.5f)
                verticalLineTo(5f)
                moveTo(12f, 19f)
                verticalLineTo(21.5f)
                moveTo(4.8f, 4.8f)
                lineTo(6.6f, 6.6f)
                moveTo(17.4f, 17.4f)
                lineTo(19.2f, 19.2f)
                moveTo(2.5f, 12f)
                horizontalLineTo(5f)
                moveTo(19f, 12f)
                horizontalLineTo(21.5f)
                moveTo(4.8f, 19.2f)
                lineTo(6.6f, 17.4f)
                moveTo(17.4f, 6.6f)
                lineTo(19.2f, 4.8f)
            }
        }
    }

    val Play: ImageVector by lazy {
        vector("Play") {
            path(fill = black) {
                moveTo(7.5f, 5.2f)
                lineTo(19.2f, 12f)
                lineTo(7.5f, 18.8f)
                close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        vector("Pause") {
            path(fill = black) {
                moveTo(6.5f, 5f)
                horizontalLineTo(10.2f)
                verticalLineTo(19f)
                horizontalLineTo(6.5f)
                close()
                moveTo(13.8f, 5f)
                horizontalLineTo(17.5f)
                verticalLineTo(19f)
                horizontalLineTo(13.8f)
                close()
            }
        }
    }

    val SkipNext: ImageVector by lazy {
        vector("SkipNext") {
            path(fill = black) {
                moveTo(5.5f, 6f)
                lineTo(14.5f, 12f)
                lineTo(5.5f, 18f)
                close()
                moveTo(16.2f, 6f)
                horizontalLineTo(18.5f)
                verticalLineTo(18f)
                horizontalLineTo(16.2f)
                close()
            }
        }
    }

    val SkipPrevious: ImageVector by lazy {
        vector("SkipPrevious") {
            path(fill = black) {
                moveTo(18.5f, 6f)
                lineTo(9.5f, 12f)
                lineTo(18.5f, 18f)
                close()
                moveTo(5.5f, 6f)
                horizontalLineTo(7.8f)
                verticalLineTo(18f)
                horizontalLineTo(5.5f)
                close()
            }
        }
    }

    val Shuffle: ImageVector by lazy {
        vector("Shuffle") {
            strokePath(1.9f) {
                moveTo(3.5f, 7f)
                horizontalLineTo(7.5f)
                lineTo(16.5f, 17f)
                horizontalLineTo(20.5f)
                moveTo(18f, 14.5f)
                lineTo(20.5f, 17f)
                lineTo(18f, 19.5f)
                moveTo(3.5f, 17f)
                horizontalLineTo(7.5f)
                lineTo(10.5f, 13.7f)
                moveTo(13.5f, 10.3f)
                lineTo(16.5f, 7f)
                horizontalLineTo(20.5f)
                moveTo(18f, 4.5f)
                lineTo(20.5f, 7f)
                lineTo(18f, 9.5f)
            }
        }
    }

    val Repeat: ImageVector by lazy {
        vector("Repeat") {
            strokePath(1.9f) {
                moveTo(4f, 11f)
                verticalLineTo(8.5f)
                curveTo(4f, 7.1f, 5.1f, 6f, 6.5f, 6f)
                horizontalLineTo(19f)
                moveTo(16.5f, 3.5f)
                lineTo(19f, 6f)
                lineTo(16.5f, 8.5f)
                moveTo(20f, 13f)
                verticalLineTo(15.5f)
                curveTo(20f, 16.9f, 18.9f, 18f, 17.5f, 18f)
                horizontalLineTo(5f)
                moveTo(7.5f, 15.5f)
                lineTo(5f, 18f)
                lineTo(7.5f, 20.5f)
            }
        }
    }

    val Heart: ImageVector by lazy {
        vector("Heart") {
            strokePath(1.9f) {
                moveTo(12f, 20.2f)
                curveTo(12f, 20.2f, 4f, 14.8f, 4f, 9.2f)
                curveTo(4f, 6.5f, 6.1f, 4.5f, 8.6f, 4.5f)
                curveTo(10.2f, 4.5f, 11.4f, 5.4f, 12f, 6.6f)
                curveTo(12.6f, 5.4f, 13.8f, 4.5f, 15.4f, 4.5f)
                curveTo(17.9f, 4.5f, 20f, 6.5f, 20f, 9.2f)
                curveTo(20f, 14.8f, 12f, 20.2f, 12f, 20.2f)
                close()
            }
        }
    }

    val HeartFilled: ImageVector by lazy {
        vector("HeartFilled") {
            path(fill = black) {
                moveTo(12f, 20.4f)
                curveTo(12f, 20.4f, 3.5f, 14.8f, 3.5f, 9.1f)
                curveTo(3.5f, 6.2f, 5.8f, 4f, 8.6f, 4f)
                curveTo(10.3f, 4f, 11.4f, 5f, 12f, 6.2f)
                curveTo(12.6f, 5f, 13.7f, 4f, 15.4f, 4f)
                curveTo(18.2f, 4f, 20.5f, 6.2f, 20.5f, 9.1f)
                curveTo(20.5f, 14.8f, 12f, 20.4f, 12f, 20.4f)
                close()
            }
        }
    }

    val ThumbUpFilled: ImageVector by lazy {
        vector("ThumbUpFilled") {
            path(fill = black) {
                moveTo(9f, 20f)
                horizontalLineTo(17.6f)
                curveTo(18.7f, 20f, 19.6f, 19.2f, 19.8f, 18.1f)
                lineTo(21f, 11.9f)
                curveTo(21.2f, 10.6f, 20.2f, 9.5f, 18.9f, 9.5f)
                horizontalLineTo(14.3f)
                lineTo(15.1f, 5.6f)
                curveTo(15.3f, 4.7f, 14.7f, 3.8f, 13.8f, 3.6f)
                lineTo(13.2f, 3.5f)
                lineTo(8.5f, 9.5f)
                verticalLineTo(20f)
                close()
                moveTo(3.5f, 10f)
                horizontalLineTo(6.5f)
                verticalLineTo(20f)
                horizontalLineTo(3.5f)
                close()
            }
        }
    }

    val Comment: ImageVector by lazy {
        vector("Comment") {
            strokePath(1.85f) {
                moveTo(4.5f, 5.5f)
                horizontalLineTo(19.5f)
                curveTo(20.3f, 5.5f, 21f, 6.2f, 21f, 7f)
                verticalLineTo(16f)
                curveTo(21f, 16.8f, 20.3f, 17.5f, 19.5f, 17.5f)
                horizontalLineTo(9f)
                lineTo(4.5f, 20.5f)
                verticalLineTo(7f)
                curveTo(4.5f, 6.2f, 5.2f, 5.5f, 4.5f, 5.5f)
                close()
            }
        }
    }

    val Volume: ImageVector by lazy {
        vector("Volume") {
            strokePath(1.9f) {
                moveTo(4f, 9.5f)
                horizontalLineTo(8f)
                lineTo(13f, 5.5f)
                verticalLineTo(18.5f)
                lineTo(8f, 14.5f)
                horizontalLineTo(4f)
                close()
                moveTo(16.5f, 8.8f)
                curveTo(17.8f, 10.2f, 17.8f, 13.8f, 16.5f, 15.2f)
                moveTo(19.2f, 6.5f)
                curveTo(21.4f, 9.2f, 21.4f, 14.8f, 19.2f, 17.5f)
            }
        }
    }

    val Fullscreen: ImageVector by lazy {
        vector("Fullscreen") {
            strokePath(1.9f) {
                moveTo(4f, 9f)
                verticalLineTo(4f)
                horizontalLineTo(9f)
                moveTo(15f, 4f)
                horizontalLineTo(20f)
                verticalLineTo(9f)
                moveTo(20f, 15f)
                verticalLineTo(20f)
                horizontalLineTo(15f)
                moveTo(9f, 20f)
                horizontalLineTo(4f)
                verticalLineTo(15f)
            }
        }
    }

    val Close: ImageVector by lazy {
        vector("Close") {
            strokePath(2.0f) {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
        }
    }

    val Back: ImageVector by lazy {
        vector("Back") {
            strokePath(2.0f) {
                moveTo(15f, 5f)
                lineTo(8f, 12f)
                lineTo(15f, 19f)
            }
        }
    }

    val Shield: ImageVector by lazy {
        vector("Shield") {
            strokePath(1.85f) {
                moveTo(12f, 3f)
                lineTo(19.5f, 6.2f)
                verticalLineTo(11.6f)
                curveTo(19.5f, 16.2f, 16.2f, 19.8f, 12f, 21f)
                curveTo(7.8f, 19.8f, 4.5f, 16.2f, 4.5f, 11.6f)
                verticalLineTo(6.2f)
                close()
                moveTo(9f, 12.2f)
                lineTo(11.1f, 14.3f)
                lineTo(15.4f, 9.8f)
            }
        }
    }

    val Video: ImageVector by lazy {
        vector("Video") {
            strokePath(1.85f) {
                moveTo(3.5f, 7f)
                horizontalLineTo(14.5f)
                curveTo(15.6f, 7f, 16.5f, 7.9f, 16.5f, 9f)
                verticalLineTo(15f)
                curveTo(16.5f, 16.1f, 15.6f, 17f, 14.5f, 17f)
                horizontalLineTo(3.5f)
                close()
                moveTo(16.5f, 10.5f)
                lineTo(21f, 8f)
                verticalLineTo(16f)
                lineTo(16.5f, 13.5f)
            }
        }
    }

    val MusicNote: ImageVector by lazy {
        vector("MusicNote") {
            strokePath(1.85f) {
                moveTo(9f, 18f)
                verticalLineTo(6.5f)
                lineTo(19f, 4.5f)
                verticalLineTo(16f)
                moveTo(9f, 18f)
                arcTo(2.5f, 2.5f, 0f, true, true, 4f, 18f)
                arcTo(2.5f, 2.5f, 0f, true, true, 9f, 18f)
                moveTo(19f, 16f)
                arcTo(2.5f, 2.5f, 0f, true, true, 14f, 16f)
                arcTo(2.5f, 2.5f, 0f, true, true, 19f, 16f)
            }
        }
    }

    val Queue: ImageVector by lazy {
        vector("Queue") {
            strokePath(1.9f) {
                moveTo(4f, 6.5f)
                horizontalLineTo(20f)
                moveTo(4f, 12f)
                horizontalLineTo(15f)
                moveTo(4f, 17.5f)
                horizontalLineTo(12f)
                moveTo(16.5f, 15f)
                lineTo(20.5f, 17.5f)
                lineTo(16.5f, 20f)
                close()
            }
        }
    }

    val Person: ImageVector by lazy {
        vector("Person") {
            strokePath(1.85f) {
                moveTo(15.5f, 8f)
                arcTo(3.5f, 3.5f, 0f, true, true, 8.5f, 8f)
                arcTo(3.5f, 3.5f, 0f, true, true, 15.5f, 8f)
                moveTo(4.5f, 20f)
                verticalLineTo(18.5f)
                curveTo(4.5f, 15.8f, 7.2f, 14f, 12f, 14f)
                curveTo(16.8f, 14f, 19.5f, 15.8f, 19.5f, 18.5f)
                verticalLineTo(20f)
            }
        }
    }

    val Sparkle: ImageVector by lazy {
        vector("Sparkle") {
            path(fill = black) {
                moveTo(12f, 2.5f)
                lineTo(14.3f, 9.7f)
                lineTo(21.5f, 12f)
                lineTo(14.3f, 14.3f)
                lineTo(12f, 21.5f)
                lineTo(9.7f, 14.3f)
                lineTo(2.5f, 12f)
                lineTo(9.7f, 9.7f)
                close()
            }
        }
    }

    val Add: ImageVector by lazy {
        vector("Add") {
            strokePath(2.0f) {
                moveTo(12f, 5f)
                verticalLineTo(19f)
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
        }
    }
}

/**
 * Faceted Turquoise-to-Indigo V-Prism + 4 Subtle Nested Acoustic Bars Veloce Brand Logo.
 */
@Composable
fun VeloceDesktopBrandLogo(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Deep obsidian rounded squircle tile
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF0A0F1A), Color(0xFF11192B))),
            cornerRadius = CornerRadius(w * 0.26f, h * 0.26f),
            size = this.size,
        )

        // Left V wing (turquoise -> cyan)
        val leftWing =
            Path().apply {
                moveTo(w * 0.20f, h * 0.26f)
                lineTo(w * 0.36f, h * 0.26f)
                lineTo(w * 0.50f, h * 0.72f)
                lineTo(w * 0.42f, h * 0.78f)
                close()
            }
        drawPath(
            path = leftWing,
            brush = Brush.linearGradient(listOf(Color(0xFF2DD4BF), Color(0xFF06B6D4))),
        )

        // Right V wing (cyan -> indigo)
        val rightWing =
            Path().apply {
                moveTo(w * 0.80f, h * 0.26f)
                lineTo(w * 0.64f, h * 0.26f)
                lineTo(w * 0.50f, h * 0.72f)
                lineTo(w * 0.58f, h * 0.78f)
                close()
            }
        drawPath(
            path = rightWing,
            brush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF6366F1))),
        )

        // 4 subtle nested acoustic bars centered inside the V
        val barHeights = listOf(0.14f, 0.24f, 0.20f, 0.12f)
        val barWidth = w * 0.046f
        val gap = w * 0.032f
        val totalBarsW = barHeights.size * barWidth + (barHeights.size - 1) * gap
        val startX = (w - totalBarsW) / 2f
        val baseY = h * 0.50f
        barHeights.forEachIndexed { idx, frac ->
            val bh = h * frac
            val bx = startX + idx * (barWidth + gap)
            drawRoundRect(
                color = Color.White.copy(alpha = 0.88f),
                topLeft = Offset(bx, baseY - bh / 2f),
                size = Size(barWidth, bh),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
            )
        }
    }
}
