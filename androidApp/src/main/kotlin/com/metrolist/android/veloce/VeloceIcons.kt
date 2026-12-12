package com.metrolist.android.veloce

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object VeloceIcons {
    private fun vector(
        name: String,
        block: ImageVector.Builder.() -> Unit,
    ): ImageVector =
        ImageVector
            .Builder(
                name = "Veloce.$name",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f,
            ).apply(block)
            .build()

    private val black = SolidColor(Color.Black)

    val Home: ImageVector by lazy {
        vector("Home") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3.5f, 10.5f)
                lineTo(12f, 3.5f)
                lineTo(20.5f, 10.5f)
                verticalLineTo(19.5f)
                curveTo(20.5f, 20.05f, 20.05f, 20.5f, 19.5f, 20.5f)
                horizontalLineTo(14.5f)
                verticalLineTo(14.5f)
                horizontalLineTo(9.5f)
                verticalLineTo(20.5f)
                horizontalLineTo(4.5f)
                curveTo(3.95f, 20.5f, 3.5f, 20.05f, 3.5f, 19.5f)
                close()
            }
        }
    }

    val HomeFilled: ImageVector by lazy {
        vector("HomeFilled") {
            path(fill = black) {
                moveTo(12f, 3f)
                lineTo(3f, 10.2f)
                verticalLineTo(20f)
                curveTo(3f, 20.55f, 3.45f, 21f, 4f, 21f)
                horizontalLineTo(9.5f)
                verticalLineTo(14.5f)
                horizontalLineTo(14.5f)
                verticalLineTo(21f)
                horizontalLineTo(20f)
                curveTo(20.55f, 21f, 21f, 20.55f, 21f, 20f)
                verticalLineTo(10.2f)
                close()
            }
        }
    }

    val Search: ImageVector by lazy {
        vector("Search") {
            path(stroke = black, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(11f, 4f)
                arcToRelative(7f, 7f, 0f, true, false, 0f, 14f)
                arcToRelative(7f, 7f, 0f, true, false, 0f, -14f)
                moveTo(16.2f, 16.2f)
                lineTo(20.5f, 20.5f)
            }
        }
    }

    val SearchFilled: ImageVector by lazy {
        vector("SearchFilled") {
            path(stroke = black, strokeLineWidth = 2.4f, strokeLineCap = StrokeCap.Round) {
                moveTo(10.8f, 4f)
                arcToRelative(6.8f, 6.8f, 0f, true, false, 0f, 13.6f)
                arcToRelative(6.8f, 6.8f, 0f, true, false, 0f, -13.6f)
                moveTo(16f, 16f)
                lineTo(20.8f, 20.8f)
            }
        }
    }

    val Library: ImageVector by lazy {
        vector("Library") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 4f)
                verticalLineTo(20f)
                moveTo(10f, 4f)
                verticalLineTo(20f)
                moveTo(15f, 5f)
                lineTo(19.5f, 19.5f)
            }
        }
    }

    val LibraryFilled: ImageVector by lazy {
        vector("LibraryFilled") {
            path(stroke = black, strokeLineWidth = 2.5f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 4f)
                verticalLineTo(20f)
                moveTo(10.5f, 4f)
                verticalLineTo(20f)
                moveTo(15.5f, 4.5f)
                lineTo(20f, 19.5f)
            }
        }
    }

    val Play: ImageVector by lazy {
        vector("Play") {
            path(fill = black) {
                moveTo(7f, 4.8f)
                curveTo(7f, 3.95f, 7.95f, 3.45f, 8.66f, 3.92f)
                lineTo(19.6f, 11.12f)
                curveTo(20.23f, 11.53f, 20.23f, 12.47f, 19.6f, 12.88f)
                lineTo(8.66f, 20.08f)
                curveTo(7.95f, 20.55f, 7f, 20.05f, 7f, 19.2f)
                close()
            }
        }
    }

    val Pause: ImageVector by lazy {
        vector("Pause") {
            path(fill = black) {
                moveTo(6.5f, 4.5f)
                horizontalLineTo(10f)
                verticalLineTo(19.5f)
                horizontalLineTo(6.5f)
                close()
                moveTo(14f, 4.5f)
                horizontalLineTo(17.5f)
                verticalLineTo(19.5f)
                horizontalLineTo(14f)
                close()
            }
        }
    }

    val SkipNext: ImageVector by lazy {
        vector("SkipNext") {
            path(fill = black) {
                moveTo(5.5f, 5.5f)
                lineTo(15.5f, 12f)
                lineTo(5.5f, 18.5f)
                close()
                moveTo(16.8f, 5.5f)
                horizontalLineTo(19f)
                verticalLineTo(18.5f)
                horizontalLineTo(16.8f)
                close()
            }
        }
    }

    val SkipPrevious: ImageVector by lazy {
        vector("SkipPrevious") {
            path(fill = black) {
                moveTo(18.5f, 5.5f)
                lineTo(8.5f, 12f)
                lineTo(18.5f, 18.5f)
                close()
                moveTo(5f, 5.5f)
                horizontalLineTo(7.2f)
                verticalLineTo(18.5f)
                horizontalLineTo(5f)
                close()
            }
        }
    }

    val Shuffle: ImageVector by lazy {
        vector("Shuffle") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3f, 7f)
                horizontalLineTo(7.5f)
                lineTo(15.5f, 17f)
                horizontalLineTo(20.5f)
                moveTo(18f, 14.5f)
                lineTo(20.5f, 17f)
                lineTo(18f, 19.5f)
                moveTo(3f, 17f)
                horizontalLineTo(7.5f)
                lineTo(10.2f, 13.6f)
                moveTo(13.8f, 10.4f)
                lineTo(15.5f, 7f)
                horizontalLineTo(20.5f)
                moveTo(18f, 4.5f)
                lineTo(20.5f, 7f)
                lineTo(18f, 9.5f)
            }
        }
    }

    val Repeat: ImageVector by lazy {
        vector("Repeat") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(17f, 3.5f)
                lineTo(20f, 6.5f)
                lineTo(17f, 9.5f)
                moveTo(4f, 11f)
                verticalLineTo(8.5f)
                curveTo(4f, 7.4f, 4.9f, 6.5f, 6f, 6.5f)
                horizontalLineTo(20f)
                moveTo(7f, 20.5f)
                lineTo(4f, 17.5f)
                lineTo(7f, 14.5f)
                moveTo(20f, 13f)
                verticalLineTo(15.5f)
                curveTo(20f, 16.6f, 19.1f, 17.5f, 18f, 17.5f)
                horizontalLineTo(4f)
            }
        }
    }

    val RepeatOne: ImageVector by lazy {
        vector("RepeatOne") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(17f, 3.5f)
                lineTo(20f, 6.5f)
                lineTo(17f, 9.5f)
                moveTo(4f, 11f)
                verticalLineTo(8.5f)
                curveTo(4f, 7.4f, 4.9f, 6.5f, 6f, 6.5f)
                horizontalLineTo(20f)
                moveTo(7f, 20.5f)
                lineTo(4f, 17.5f)
                lineTo(7f, 14.5f)
                moveTo(20f, 13f)
                verticalLineTo(15.5f)
                curveTo(20f, 16.6f, 19.1f, 17.5f, 18f, 17.5f)
                horizontalLineTo(4f)
                moveTo(12f, 9.5f)
                verticalLineTo(14.5f)
            }
        }
    }

    val Heart: ImageVector by lazy {
        vector("Heart") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 20.3f)
                curveTo(12f, 20.3f, 3.5f, 14.8f, 3.5f, 8.9f)
                curveTo(3.5f, 6.1f, 5.7f, 4f, 8.3f, 4f)
                curveTo(9.9f, 4f, 11.3f, 4.8f, 12f, 6.1f)
                curveTo(12.7f, 4.8f, 14.1f, 4f, 15.7f, 4f)
                curveTo(18.3f, 4f, 20.5f, 6.1f, 20.5f, 8.9f)
                curveTo(20.5f, 14.8f, 12f, 20.3f, 12f, 20.3f)
                close()
            }
        }
    }

    val HeartFilled: ImageVector by lazy {
        vector("HeartFilled") {
            path(fill = black) {
                moveTo(12f, 20.5f)
                curveTo(12f, 20.5f, 3.2f, 14.9f, 3.2f, 8.9f)
                curveTo(3.2f, 5.9f, 5.5f, 3.7f, 8.3f, 3.7f)
                curveTo(10f, 3.7f, 11.4f, 4.6f, 12f, 5.9f)
                curveTo(12.6f, 4.6f, 14f, 3.7f, 15.7f, 3.7f)
                curveTo(18.5f, 3.7f, 20.8f, 5.9f, 20.8f, 8.9f)
                curveTo(20.8f, 14.9f, 12f, 20.5f, 12f, 20.5f)
                close()
            }
        }
    }

    val ThumbUp: ImageVector by lazy {
        vector("ThumbUp") {
            path(stroke = black, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(7f, 10.5f)
                verticalLineTo(20f)
                horizontalLineTo(3.5f)
                verticalLineTo(10.5f)
                close()
                moveTo(7f, 10.5f)
                lineTo(11f, 3.5f)
                curveTo(12.2f, 3.5f, 13.2f, 4.5f, 13.2f, 5.7f)
                verticalLineTo(9.5f)
                horizontalLineTo(18.8f)
                curveTo(20f, 9.5f, 20.9f, 10.6f, 20.6f, 11.8f)
                lineTo(19.2f, 18.2f)
                curveTo(19f, 19.2f, 18.1f, 20f, 17f, 20f)
                horizontalLineTo(7f)
            }
        }
    }

    val ThumbUpFilled: ImageVector by lazy {
        vector("ThumbUpFilled") {
            path(fill = black) {
                moveTo(3f, 10.5f)
                horizontalLineTo(6.2f)
                verticalLineTo(20f)
                horizontalLineTo(3f)
                close()
                moveTo(8f, 10.3f)
                lineTo(11.3f, 3.5f)
                curveTo(12.5f, 3.5f, 13.5f, 4.5f, 13.5f, 5.7f)
                verticalLineTo(9.2f)
                horizontalLineTo(19f)
                curveTo(20.2f, 9.2f, 21.1f, 10.3f, 20.8f, 11.5f)
                lineTo(19.3f, 18.2f)
                curveTo(19.1f, 19.2f, 18.2f, 20f, 17.1f, 20f)
                horizontalLineTo(8f)
                close()
            }
        }
    }

    val Comment: ImageVector by lazy {
        vector("Comment") {
            path(stroke = black, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 5.5f)
                curveTo(4f, 4.67f, 4.67f, 4f, 5.5f, 4f)
                horizontalLineTo(18.5f)
                curveTo(19.33f, 4f, 20f, 4.67f, 20f, 5.5f)
                verticalLineTo(15.5f)
                curveTo(20f, 16.33f, 19.33f, 17f, 18.5f, 17f)
                horizontalLineTo(9f)
                lineTo(4f, 20.5f)
                close()
                moveTo(8f, 9f)
                horizontalLineTo(16f)
                moveTo(8f, 12.5f)
                horizontalLineTo(13f)
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        vector("ChevronDown") {
            path(stroke = black, strokeLineWidth = 2.1f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 9f)
                lineTo(12f, 15f)
                lineTo(18f, 9f)
            }
        }
    }

    val ChevronLeft: ImageVector by lazy {
        vector("ChevronLeft") {
            path(stroke = black, strokeLineWidth = 2.1f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(15f, 6f)
                lineTo(9f, 12f)
                lineTo(15f, 18f)
            }
        }
    }

    val Close: ImageVector by lazy {
        vector("Close") {
            path(stroke = black, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(6f, 6f)
                lineTo(18f, 18f)
                moveTo(18f, 6f)
                lineTo(6f, 18f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        vector("Settings") {
            path(stroke = black, strokeLineWidth = 1.75f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                // Inner hub circle
                moveTo(12f, 8.7f)
                arcToRelative(3.3f, 3.3f, 0f, true, false, 0f, 6.6f)
                arcToRelative(3.3f, 3.3f, 0f, true, false, 0f, -6.6f)
                // Precision 8-tooth gear perimeter
                moveTo(10.6f, 2.5f)
                horizontalLineTo(13.4f)
                lineTo(14.0f, 4.7f)
                lineTo(15.6f, 5.4f)
                lineTo(17.6f, 4.2f)
                lineTo(19.6f, 6.2f)
                lineTo(18.4f, 8.2f)
                lineTo(19.1f, 9.8f)
                lineTo(21.5f, 10.6f)
                verticalLineTo(13.4f)
                lineTo(19.1f, 14.2f)
                lineTo(18.4f, 15.8f)
                lineTo(19.6f, 17.8f)
                lineTo(17.6f, 19.8f)
                lineTo(15.6f, 18.6f)
                lineTo(14.0f, 19.3f)
                lineTo(13.4f, 21.5f)
                horizontalLineTo(10.6f)
                lineTo(10.0f, 19.3f)
                lineTo(8.4f, 18.6f)
                lineTo(6.4f, 19.8f)
                lineTo(4.4f, 17.8f)
                lineTo(5.6f, 15.8f)
                lineTo(4.9f, 14.2f)
                lineTo(2.5f, 13.4f)
                verticalLineTo(10.6f)
                lineTo(4.9f, 9.8f)
                lineTo(5.6f, 8.2f)
                lineTo(4.4f, 6.2f)
                lineTo(6.4f, 4.2f)
                lineTo(8.4f, 5.4f)
                lineTo(10.0f, 4.7f)
                close()
            }
        }
    }

    val Person: ImageVector by lazy {
        vector("Person") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 5f)
                arcToRelative(3.5f, 3.5f, 0f, true, false, 0f, 7f)
                arcToRelative(3.5f, 3.5f, 0f, true, false, 0f, -7f)
                moveTo(4.5f, 20f)
                curveTo(5.3f, 16.5f, 8.3f, 14.5f, 12f, 14.5f)
                curveTo(15.7f, 14.5f, 18.7f, 16.5f, 19.5f, 20f)
            }
        }
    }

    val Shield: ImageVector by lazy {
        vector("Shield") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f)
                lineTo(19.5f, 6f)
                verticalLineTo(11.5f)
                curveTo(19.5f, 16.2f, 16.3f, 19.8f, 12f, 21.2f)
                curveTo(7.7f, 19.8f, 4.5f, 16.2f, 4.5f, 11.5f)
                verticalLineTo(6f)
                close()
                moveTo(9.2f, 12f)
                lineTo(11.2f, 14f)
                lineTo(15f, 10f)
            }
        }
    }

    val Palette: ImageVector by lazy {
        vector("Palette") {
            path(stroke = black, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3.2f)
                curveTo(7f, 3.2f, 3.2f, 7f, 3.2f, 12f)
                curveTo(3.2f, 16.8f, 6.9f, 20.5f, 11.5f, 20.5f)
                curveTo(12.8f, 20.5f, 13.7f, 19.6f, 13.7f, 18.4f)
                curveTo(13.7f, 17.8f, 13.4f, 17.3f, 13.1f, 16.9f)
                curveTo(12.8f, 16.5f, 12.6f, 16f, 12.8f, 15.5f)
                curveTo(13f, 15f, 13.6f, 14.7f, 14.2f, 14.7f)
                horizontalLineTo(16.2f)
                curveTo(18.8f, 14.7f, 20.8f, 12.7f, 20.8f, 10.2f)
                curveTo(20.8f, 6.2f, 16.9f, 3.2f, 12f, 3.2f)
                close()
            }
        }
    }

    val Radio: ImageVector by lazy {
        vector("Radio") {
            path(stroke = black, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 11f)
                arcToRelative(1.5f, 1.5f, 0f, true, false, 0f, 3f)
                arcToRelative(1.5f, 1.5f, 0f, true, false, 0f, -3f)
                moveTo(8.5f, 9f)
                curveTo(6.9f, 10.8f, 6.9f, 14.2f, 8.5f, 16f)
                moveTo(15.5f, 9f)
                curveTo(17.1f, 10.8f, 17.1f, 14.2f, 15.5f, 16f)
                moveTo(5.6f, 6.5f)
                curveTo(2.8f, 9.8f, 2.8f, 15.2f, 5.6f, 18.5f)
                moveTo(18.4f, 6.5f)
                curveTo(21.2f, 9.8f, 21.2f, 15.2f, 18.4f, 18.5f)
            }
        }
    }

    val Queue: ImageVector by lazy {
        vector("Queue") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round) {
                moveTo(4f, 6f)
                horizontalLineTo(20f)
                moveTo(4f, 11f)
                horizontalLineTo(14f)
                moveTo(4f, 16f)
                horizontalLineTo(12f)
                moveTo(16f, 13.5f)
                lineTo(20.5f, 16f)
                lineTo(16f, 18.5f)
                close()
            }
        }
    }

    val Lyrics: ImageVector by lazy {
        vector("Lyrics") {
            path(stroke = black, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4.5f, 5f)
                horizontalLineTo(19.5f)
                moveTo(4.5f, 9.5f)
                horizontalLineTo(15.5f)
                moveTo(4.5f, 14f)
                horizontalLineTo(13.5f)
                moveTo(4.5f, 18.5f)
                horizontalLineTo(10.5f)
                moveTo(17.5f, 12.5f)
                verticalLineTo(18.5f)
                moveTo(17.5f, 12.5f)
                lineTo(20.5f, 13.5f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        vector("Refresh") {
            path(stroke = black, strokeLineWidth = 1.95f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(20f, 12f)
                arcToRelative(8f, 8f, 0f, true, true, -2.3f, -5.6f)
                moveTo(20f, 4f)
                verticalLineTo(8.5f)
                horizontalLineTo(15.5f)
            }
        }
    }

    val Globe: ImageVector by lazy {
        vector("Globe") {
            path(stroke = black, strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 3f)
                arcToRelative(9f, 9f, 0f, true, false, 0f, 18f)
                arcToRelative(9f, 9f, 0f, true, false, 0f, -18f)
                moveTo(3.5f, 12f)
                horizontalLineTo(20.5f)
                moveTo(12f, 3f)
                curveTo(14.8f, 6f, 14.8f, 18f, 12f, 21f)
                moveTo(12f, 3f)
                curveTo(9.2f, 6f, 9.2f, 18f, 12f, 21f)
            }
        }
    }

    val Gesture: ImageVector by lazy {
        vector("Gesture") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 4f)
                verticalLineTo(15f)
                moveTo(8f, 8f)
                lineTo(12f, 4f)
                lineTo(16f, 8f)
                moveTo(7f, 19f)
                horizontalLineTo(17f)
            }
        }
    }

    val Storage: ImageVector by lazy {
        vector("Storage") {
            path(stroke = black, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 6f)
                curveTo(4f, 4.9f, 4.9f, 4f, 6f, 4f)
                horizontalLineTo(18f)
                curveTo(19.1f, 4f, 20f, 4.9f, 20f, 6f)
                verticalLineTo(9f)
                curveTo(20f, 10.1f, 19.1f, 11f, 18f, 11f)
                horizontalLineTo(6f)
                curveTo(4.9f, 11f, 4f, 10.1f, 4f, 9f)
                close()
                moveTo(4f, 15f)
                curveTo(4f, 13.9f, 4.9f, 13f, 6f, 13f)
                horizontalLineTo(18f)
                curveTo(19.1f, 13f, 20f, 13.9f, 20f, 15f)
                verticalLineTo(18f)
                curveTo(20f, 19.1f, 19.1f, 20f, 18f, 20f)
                horizontalLineTo(6f)
                curveTo(4.9f, 20f, 4f, 19.1f, 4f, 18f)
                close()
            }
        }
    }

    val MusicNote: ImageVector by lazy {
        vector("MusicNote") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9.5f, 18f)
                verticalLineTo(5.5f)
                lineTo(19f, 4f)
                verticalLineTo(16f)
                moveTo(9.5f, 18f)
                arcToRelative(2.5f, 2.5f, 0f, true, true, -5f, 0f)
                arcToRelative(2.5f, 2.5f, 0f, true, true, 5f, 0f)
                moveTo(19f, 16f)
                arcToRelative(2.5f, 2.5f, 0f, true, true, -5f, 0f)
                arcToRelative(2.5f, 2.5f, 0f, true, true, 5f, 0f)
            }
        }
    }

    val Check: ImageVector by lazy {
        vector("Check") {
            path(stroke = black, strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 12.5f)
                lineTo(9.5f, 17f)
                lineTo(19f, 7f)
            }
        }
    }

    val MoreVert: ImageVector by lazy {
        vector("MoreVert") {
            path(fill = black) {
                moveTo(12f, 4.5f)
                arcToRelative(1.6f, 1.6f, 0f, true, false, 0f, 3.2f)
                arcToRelative(1.6f, 1.6f, 0f, true, false, 0f, -3.2f)
                moveTo(12f, 10.4f)
                arcToRelative(1.6f, 1.6f, 0f, true, false, 0f, 3.2f)
                arcToRelative(1.6f, 1.6f, 0f, true, false, 0f, -3.2f)
                moveTo(12f, 16.3f)
                arcToRelative(1.6f, 1.6f, 0f, true, false, 0f, 3.2f)
                arcToRelative(1.6f, 1.6f, 0f, true, false, 0f, -3.2f)
            }
        }
    }

    val Add: ImageVector by lazy {
        vector("Add") {
            path(stroke = black, strokeLineWidth = 2.1f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 5f)
                verticalLineTo(19f)
                moveTo(5f, 12f)
                horizontalLineTo(19f)
            }
        }
    }

    val PlaylistAdd: ImageVector by lazy {
        vector("PlaylistAdd") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 7f)
                horizontalLineTo(15f)
                moveTo(4f, 12f)
                horizontalLineTo(15f)
                moveTo(4f, 17f)
                horizontalLineTo(11f)
                moveTo(17.5f, 13.5f)
                verticalLineTo(20.5f)
                moveTo(14f, 17f)
                horizontalLineTo(21f)
            }
        }
    }

    val QueueNext: ImageVector by lazy {
        vector("QueueNext") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 6.5f)
                horizontalLineTo(16f)
                moveTo(4f, 11.5f)
                horizontalLineTo(12f)
                moveTo(4f, 16.5f)
                horizontalLineTo(12f)
                moveTo(15.5f, 12.5f)
                lineTo(20f, 15.5f)
                lineTo(15.5f, 18.5f)
                close()
            }
        }
    }

    val Share: ImageVector by lazy {
        vector("Share") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(18f, 4f)
                arcToRelative(2.2f, 2.2f, 0f, true, false, 0f, 4.4f)
                arcToRelative(2.2f, 2.2f, 0f, true, false, 0f, -4.4f)
                moveTo(6f, 9.8f)
                arcToRelative(2.2f, 2.2f, 0f, true, false, 0f, 4.4f)
                arcToRelative(2.2f, 2.2f, 0f, true, false, 0f, -4.4f)
                moveTo(18f, 15.6f)
                arcToRelative(2.2f, 2.2f, 0f, true, false, 0f, 4.4f)
                arcToRelative(2.2f, 2.2f, 0f, true, false, 0f, -4.4f)
                moveTo(8f, 11f)
                lineTo(16f, 7f)
                moveTo(8f, 13f)
                lineTo(16f, 17f)
            }
        }
    }

    val Link: ImageVector by lazy {
        vector("Link") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(10f, 13.5f)
                arcToRelative(4.2f, 4.2f, 0f, false, false, 6f, 0f)
                lineTo(18.5f, 11f)
                arcToRelative(4.2f, 4.2f, 0f, false, false, -6f, -6f)
                lineTo(11f, 6.5f)
                moveTo(14f, 10.5f)
                arcToRelative(4.2f, 4.2f, 0f, false, false, -6f, 0f)
                lineTo(5.5f, 13f)
                arcToRelative(4.2f, 4.2f, 0f, false, false, 6f, 6f)
                lineTo(13f, 17.5f)
            }
        }
    }

    val Timer: ImageVector by lazy {
        vector("Timer") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9.5f, 3f)
                horizontalLineTo(14.5f)
                moveTo(12f, 6f)
                arcToRelative(7.5f, 7.5f, 0f, true, false, 0f, 15f)
                arcToRelative(7.5f, 7.5f, 0f, true, false, 0f, -15f)
                moveTo(12f, 13.5f)
                lineTo(15.5f, 10f)
            }
        }
    }

    val Delete: ImageVector by lazy {
        vector("Delete") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4.5f, 7f)
                horizontalLineTo(19.5f)
                moveTo(9f, 7f)
                verticalLineTo(4.5f)
                horizontalLineTo(15f)
                verticalLineTo(7f)
                moveTo(7f, 7f)
                lineTo(8f, 19.5f)
                horizontalLineTo(16f)
                lineTo(17f, 7f)
            }
        }
    }

    val CheckCircle: ImageVector by lazy {
        vector("CheckCircle") {
            path(stroke = black, strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f)
                arcToRelative(9f, 9f, 0f, true, false, 0f, 18f)
                arcToRelative(9f, 9f, 0f, true, false, 0f, -18f)
                moveTo(8.5f, 12.2f)
                lineTo(11f, 14.7f)
                lineTo(15.8f, 9.6f)
            }
        }
    }

    val SelectAll: ImageVector by lazy {
        vector("SelectAll") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 7f)
                verticalLineTo(4f)
                horizontalLineTo(7f)
                moveTo(17f, 4f)
                horizontalLineTo(20f)
                verticalLineTo(7f)
                moveTo(20f, 17f)
                verticalLineTo(20f)
                horizontalLineTo(17f)
                moveTo(7f, 20f)
                horizontalLineTo(4f)
                verticalLineTo(17f)
                moveTo(8.5f, 12f)
                lineTo(11f, 14.5f)
                lineTo(15.8f, 9.5f)
            }
        }
    }

    val AutoAwesome: ImageVector by lazy {
        vector("AutoAwesome") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(3.5f, 14f)
                curveTo(6.5f, 14f, 8.5f, 8f, 12f, 8f)
                curveTo(15.5f, 8f, 17.5f, 14f, 20.5f, 14f)
                moveTo(3.5f, 10f)
                curveTo(6.5f, 10f, 8.5f, 16f, 12f, 16f)
                curveTo(15.5f, 16f, 17.5f, 10f, 20.5f, 10f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        vector("ChevronRight") {
            path(stroke = black, strokeLineWidth = 2.1f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 5.5f)
                lineTo(15.5f, 12f)
                lineTo(9f, 18.5f)
            }
        }
    }

    val Edit: ImageVector by lazy {
        vector("Edit") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 20f)
                horizontalLineTo(21f)
                moveTo(16.5f, 3.5f)
                lineTo(20.5f, 7.5f)
                lineTo(8f, 20f)
                horizontalLineTo(4f)
                verticalLineTo(16f)
                close()
            }
        }
    }

    val Image: ImageVector by lazy {
        vector("Image") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 5f)
                horizontalLineTo(20f)
                verticalLineTo(19f)
                horizontalLineTo(4f)
                close()
                moveTo(4f, 15.5f)
                lineTo(9f, 11f)
                lineTo(13.5f, 15f)
                lineTo(16.5f, 12.5f)
                lineTo(20f, 16f)
            }
        }
    }

    val Download: ImageVector by lazy {
        vector("Download") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 4f)
                verticalLineTo(15f)
                moveTo(7.5f, 10.5f)
                lineTo(12f, 15f)
                lineTo(16.5f, 10.5f)
                moveTo(4.5f, 19.5f)
                horizontalLineTo(19.5f)
            }
        }
    }

    val Lock: ImageVector by lazy {
        vector("Lock") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5.5f, 11f)
                horizontalLineTo(18.5f)
                verticalLineTo(20f)
                horizontalLineTo(5.5f)
                close()
                moveTo(8f, 11f)
                verticalLineTo(7.5f)
                curveTo(8f, 5.2f, 9.8f, 3.5f, 12f, 3.5f)
                curveTo(14.2f, 3.5f, 16f, 5.2f, 16f, 7.5f)
                verticalLineTo(11f)
            }
        }
    }

    val Translate: ImageVector by lazy {
        vector("Translate") {
            path(stroke = black, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 6f)
                horizontalLineTo(13f)
                moveTo(8.5f, 4f)
                verticalLineTo(6f)
                moveTo(11.5f, 6f)
                curveTo(11.2f, 10.2f, 8.8f, 13.6f, 5f, 16f)
                moveTo(6.5f, 9.5f)
                curveTo(8f, 11.8f, 9.8f, 13.6f, 12f, 15f)
                moveTo(13.5f, 20f)
                lineTo(16.8f, 11f)
                lineTo(20f, 20f)
                moveTo(14.8f, 17f)
                horizontalLineTo(18.8f)
            }
        }
    }

    val BarChart: ImageVector by lazy {
        vector("BarChart") {
            path(stroke = black, strokeLineWidth = 2.0f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 19.5f)
                horizontalLineTo(19f)
                moveTo(7.5f, 16.5f)
                verticalLineTo(11.5f)
                moveTo(12f, 16.5f)
                verticalLineTo(5.5f)
                moveTo(16.5f, 16.5f)
                verticalLineTo(9f)
            }
        }
    }

    val Speed: ImageVector by lazy {
        vector("Speed") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4.5f, 16.5f)
                arcToRelative(8.5f, 8.5f, 0f, true, true, 15f, 0f)
                moveTo(12f, 14f)
                lineTo(16.5f, 9.5f)
                moveTo(12f, 14f)
                arcToRelative(1.2f, 1.2f, 0f, true, false, 0.01f, 0f)
            }
        }
    }

    val Car: ImageVector by lazy {
        vector("Car") {
            path(stroke = black, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 11f)
                lineTo(7f, 6f)
                horizontalLineTo(17f)
                lineTo(19f, 11f)
                moveTo(4f, 11f)
                horizontalLineTo(20f)
                verticalLineTo(17f)
                horizontalLineTo(4f)
                close()
                moveTo(6.5f, 17f)
                verticalLineTo(19f)
                moveTo(17.5f, 17f)
                verticalLineTo(19f)
                moveTo(7.5f, 14f)
                horizontalLineTo(8.5f)
                moveTo(15.5f, 14f)
                horizontalLineTo(16.5f)
            }
        }
    }

    val ChevronUp: ImageVector by lazy {
        vector("ChevronUp") {
            path(stroke = black, strokeLineWidth = 2.1f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6.5f, 14.5f)
                lineTo(12f, 9f)
                lineTo(17.5f, 14.5f)
            }
        }
    }

    val Pin: ImageVector by lazy {
        vector("Pin") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(15f, 4.5f)
                lineTo(19.5f, 9f)
                lineTo(17f, 11.5f)
                lineTo(15.5f, 10f)
                lineTo(12f, 13.5f)
                lineTo(12.5f, 16.5f)
                lineTo(10.5f, 18.5f)
                lineTo(5.5f, 13.5f)
                lineTo(7.5f, 11.5f)
                lineTo(10.5f, 12f)
                lineTo(14f, 8.5f)
                lineTo(12.5f, 7f)
                close()
                moveTo(8f, 16f)
                lineTo(4f, 20f)
            }
        }
    }

    val Fullscreen: ImageVector by lazy {
        vector("Fullscreen") {
            path(stroke = black, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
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

    val FullscreenExit: ImageVector by lazy {
        vector("FullscreenExit") {
            path(stroke = black, strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(9f, 4f)
                verticalLineTo(9f)
                horizontalLineTo(4f)
                moveTo(20f, 9f)
                horizontalLineTo(15f)
                verticalLineTo(4f)
                moveTo(15f, 20f)
                verticalLineTo(15f)
                horizontalLineTo(20f)
                moveTo(4f, 15f)
                horizontalLineTo(9f)
                verticalLineTo(20f)
            }
        }
    }

    val ScreenRotation: ImageVector by lazy {
        vector("ScreenRotation") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(7.5f, 3.8f)
                lineTo(20.2f, 16.5f)
                lineTo(16.5f, 20.2f)
                lineTo(3.8f, 7.5f)
                close()
                moveTo(14.5f, 4f)
                arcToRelative(8f, 8f, 0f, false, true, 5.5f, 5.5f)
                moveTo(9.5f, 20f)
                arcToRelative(8f, 8f, 0f, false, true, -5.5f, -5.5f)
            }
        }
    }

    val Movie: ImageVector by lazy {
        vector("Movie") {
            path(stroke = black, strokeLineWidth = 1.9f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 6f)
                horizontalLineTo(20f)
                verticalLineTo(18f)
                horizontalLineTo(4f)
                close()
                moveTo(10f, 9.5f)
                lineTo(15.5f, 12f)
                lineTo(10f, 14.5f)
                close()
            }
        }
    }

    val MoreHoriz: ImageVector by lazy {
        vector("MoreHoriz") {
            path(fill = black) {
                moveTo(6f, 12f)
                arcTo(1.7f, 1.7f, 0f, true, true, 5.99f, 12f)
                close()
                moveTo(12f, 12f)
                arcTo(1.7f, 1.7f, 0f, true, true, 11.99f, 12f)
                close()
                moveTo(18f, 12f)
                arcTo(1.7f, 1.7f, 0f, true, true, 17.99f, 12f)
                close()
            }
        }
    }

    val Group: ImageVector by lazy {
        vector("Group") {
            path(stroke = black, strokeLineWidth = 1.85f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                // Primary person head (center 9, 7.5, r = 3.0 -> top 4.5, bottom 10.5)
                moveTo(12f, 7.5f)
                arcTo(3f, 3f, 0f, true, true, 6f, 7.5f)
                arcTo(3f, 3f, 0f, true, true, 12f, 7.5f)
                // Primary person shoulders (clean gap below head)
                moveTo(2.5f, 19.5f)
                verticalLineTo(18f)
                curveTo(2.5f, 15.6f, 4.4f, 13.8f, 6.8f, 13.8f)
                horizontalLineTo(11.2f)
                curveTo(13.6f, 13.8f, 15.5f, 15.6f, 15.5f, 18f)
                verticalLineTo(19.5f)
                // Companion head arc on right (center 16, 7.8, r = 2.4)
                moveTo(16f, 5.4f)
                arcTo(2.4f, 2.4f, 0f, false, true, 16f, 10.2f)
                // Companion shoulder on right
                moveTo(17.8f, 14.1f)
                curveTo(19.9f, 14.5f, 21.5f, 16.0f, 21.5f, 18.1f)
                verticalLineTo(19.5f)
            }
        }
    }
}
