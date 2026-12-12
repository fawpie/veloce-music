/*
 * Veloce Music (GPL-3.0) — Built on Metrolist (MetrolistGroup/Metrolist)
 */

package com.metrolist.desktop.veloce

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.playback.VideoFrame
import com.metrolist.shared.playback.VideoPixelFormat
import com.metrolist.shared.ui.theme.toHsv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlin.math.abs

data class VeloceDesktopVideoPaletteSnapshot(
    val accent: Color? = null,
    val palette: List<Color> = emptyList(),
)

/**
 * Shared live video color store for Veloce Desktop so right-pane inline video and
 * full-screen video seamlessly drive the entire app's ambient palette.
 */
object VeloceDesktopLiveVideoColorStore {
    private val _songId = MutableStateFlow<String?>(null)
    val songId: StateFlow<String?> = _songId.asStateFlow()

    private val _snapshot = MutableStateFlow(VeloceDesktopVideoPaletteSnapshot())
    val snapshot: StateFlow<VeloceDesktopVideoPaletteSnapshot> = _snapshot.asStateFlow()

    fun update(
        songId: String,
        snapshot: VeloceDesktopVideoPaletteSnapshot,
    ) {
        _songId.value = songId
        _snapshot.value = snapshot
    }

    fun clearForSong(songId: String?) {
        if (songId == null || _songId.value == songId) {
            _snapshot.value = VeloceDesktopVideoPaletteSnapshot()
        }
    }
}

/**
 * Samples decoded FFmpeg [VideoFrame] buffers directly in memory (excluding 12% top/bottom
 * letterbox bars) to extract live ambient colors with full monochrome (B&W) video support.
 */
@Composable
fun rememberVeloceDesktopVideoPaletteState(
    songId: String?,
    videoFrameProvider: () -> VideoFrame?,
    enabled: Boolean,
    isVideoActive: Boolean,
    isPlaying: Boolean,
): State<VeloceDesktopVideoPaletteSnapshot> {
    val state = remember { mutableStateOf(VeloceDesktopVideoPaletteSnapshot()) }

    LaunchedEffect(songId, enabled, isVideoActive) {
        if (songId.isNullOrBlank() || !enabled || !isVideoActive) {
            state.value = VeloceDesktopVideoPaletteSnapshot()
            VeloceDesktopLiveVideoColorStore.clearForSong(songId)
        }
    }

    LaunchedEffect(songId, enabled, isVideoActive, isPlaying) {
        if (songId.isNullOrBlank() || !enabled || !isVideoActive || !isPlaying) return@LaunchedEffect
        while (isActive) {
            val frame = videoFrameProvider()
            if (frame != null) {
                val sampled =
                    withContext(Dispatchers.Default) {
                        extractAmbientPaletteFromVideoFrame(frame)
                    }
                if (sampled != null && sampled.palette.isNotEmpty()) {
                    state.value = sampled
                    VeloceDesktopLiveVideoColorStore.update(songId, sampled)
                }
            }
            delay(360L)
        }
    }

    return state
}

/**
 * Extracts a 6-color ambient palette from a Skia/FFmpeg [VideoFrame] without allocating
 * full-resolution bitmaps. Handles BGRA, YUV420P, and NV12 frames, skips 12% letterbox
 * strips, ignores pure-black transitions, and emits sleek silver/graphite on B&W clips.
 */
internal fun extractAmbientPaletteFromVideoFrame(frame: VideoFrame): VeloceDesktopVideoPaletteSnapshot? {
    val rgbSamples = ArrayList<Triple<Int, Int, Int>>(64)
    val ok =
        frame.drawSafely {
            val w = width
            val h = height
            if (w < 8 || h < 8) return@drawSafely

            val startY = (h * 0.12f).toInt().coerceIn(0, h - 1)
            val endY = (h * 0.88f).toInt().coerceIn(startY + 1, h)
            val startX = (w * 0.06f).toInt().coerceIn(0, w - 1)
            val endX = (w * 0.94f).toInt().coerceIn(startX + 1, w)
            val stepX = ((endX - startX) / 8).coerceAtLeast(1)
            val stepY = ((endY - startY) / 6).coerceAtLeast(1)

            when (format) {
                VideoPixelFormat.BGRA -> {
                    val bmp = bgraBitmap ?: return@drawSafely
                    for (y in startY until endY step stepY) {
                        for (x in startX until endX step stepX) {
                            val argb = bmp.getColor(x.coerceIn(0, bmp.width - 1), y.coerceIn(0, bmp.height - 1))
                            val r = (argb ushr 16) and 0xFF
                            val g = (argb ushr 8) and 0xFF
                            val b = argb and 0xFF
                            rgbSamples.add(Triple(r, g, b))
                        }
                    }
                }

                VideoPixelFormat.YUV420P -> {
                    val yBmp = planeY ?: return@drawSafely
                    val uBmp = planeU ?: return@drawSafely
                    val vBmp = planeV ?: return@drawSafely
                    for (y in startY until endY step stepY) {
                        val cy = (y / 2).coerceIn(0, uBmp.height - 1)
                        val ly = y.coerceIn(0, yBmp.height - 1)
                        for (x in startX until endX step stepX) {
                            val cx = (x / 2).coerceIn(0, uBmp.width - 1)
                            val lx = x.coerceIn(0, yBmp.width - 1)
                            val yVal = yBmp.getColor(lx, ly) and 0xFF
                            val uVal = (uBmp.getColor(cx, cy) and 0xFF) - 128
                            val vVal = (vBmp.getColor(cx, cy) and 0xFF) - 128
                            rgbSamples.add(yuvToRgb(yVal, uVal, vVal))
                        }
                    }
                }

                VideoPixelFormat.NV12 -> {
                    val yBmp = planeY ?: return@drawSafely
                    val uvBmp = planeUV ?: return@drawSafely
                    for (y in startY until endY step stepY) {
                        val cy = (y / 2).coerceIn(0, uvBmp.height - 1)
                        val ly = y.coerceIn(0, yBmp.height - 1)
                        for (x in startX until endX step stepX) {
                            val cx = (x / 2).coerceIn(0, uvBmp.width - 1)
                            val lx = x.coerceIn(0, yBmp.width - 1)
                            val yVal = yBmp.getColor(lx, ly) and 0xFF
                            val uvPx = uvBmp.getColor(cx, cy)
                            val uVal = ((uvPx ushr 16) and 0xFF) - 128
                            val vVal = ((uvPx ushr 8) and 0xFF) - 128
                            rgbSamples.add(yuvToRgb(yVal, uVal, vVal))
                        }
                    }
                }
            }
        }
    if (!ok || rgbSamples.isEmpty()) return null

    var sumLuma = 0f
    val chromatic = ArrayList<Color>(rgbSamples.size)
    rgbSamples.forEach { (r, g, b) ->
        val luma = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
        sumLuma += luma
        val c = Color(r, g, b)
        val (_, s, v) = c.toHsv()
        if (s >= 0.16f && v in 0.14f..0.95f) {
            chromatic.add(c)
        }
    }
    val avgLuma = sumLuma / rgbSamples.size.toFloat()

    // Pure black fade/cut -> keep previous palette stable
    if (avgLuma < 0.065f) return null

    // Visible monochrome (B&W) video frame -> emit sleek neutral silver/graphite palette
    if (chromatic.size < 4) {
        val silver = Color(0xFFE2E6EC)
        val graphite = Color(0xFF475569)
        val slate = Color(0xFF272E3A)
        val charcoal = Color(0xFF161A22)
        return VeloceDesktopVideoPaletteSnapshot(
            accent = silver,
            palette = listOf(silver, graphite, slate, charcoal, silver.copy(alpha = 0.72f), graphite),
        )
    }

    // Sort chromatic colors by saturation * mid-brightness score and pick 6 harmonious slots
    val ranked =
        chromatic.sortedByDescending { c ->
            val (_, s, v) = c.toHsv()
            s * (1f - abs(v - 0.62f))
        }
    val primary = ranked.first()
    val picked = ArrayList<Color>(6)
    picked.add(primary)
    for (candidate in ranked) {
        if (picked.size >= 6) break
        val (h, _, _) = candidate.toHsv()
        if (picked.none { existing ->
                val (eh, _, _) = existing.toHsv()
                val diff = abs(h - eh).let { if (it > 180f) 360f - it else it }
                diff < 22f
            }
        ) {
            picked.add(candidate)
        }
    }
    while (picked.size < 6) {
        picked.add(ranked[picked.size % ranked.size])
    }
    return VeloceDesktopVideoPaletteSnapshot(accent = primary, palette = picked)
}

private fun yuvToRgb(
    y: Int,
    u: Int,
    v: Int,
): Triple<Int, Int, Int> {
    val r = (y + 1.402f * v).toInt().coerceIn(0, 255)
    val g = (y - 0.344136f * u - 0.714136f * v).toInt().coerceIn(0, 255)
    val b = (y + 1.772f * u).toInt().coerceIn(0, 255)
    return Triple(r, g, b)
}

/**
 * Ensures monochrome (black/white/grey) album covers on desktop emit sleek platinum/graphite
 * palettes instead of falling back to an unrelated blue hue.
 */
internal fun resolveDesktopArtworkPalette(
    seedColor: Color?,
    isDark: Boolean,
): Pair<Color?, List<Color>> {
    if (seedColor == null) return null to emptyList()
    val (h, s, v) = seedColor.toHsv()
    if (s < 0.10f) {
        val silver = if (isDark) Color(0xFFE2E6EC) else Color(0xFF334155)
        val slate = Color(0xFF475569)
        val charcoal = Color(0xFF1E2430)
        return silver to listOf(silver, slate, charcoal, silver.copy(alpha = 0.72f), slate, charcoal)
    }
    val secondary = Color.hsv((h + 28f) % 360f, (s * 0.85f).coerceIn(0.25f, 0.95f), (v * 0.78f).coerceIn(0.22f, 0.85f))
    val tertiary = Color.hsv((h + 332f) % 360f, (s * 0.75f).coerceIn(0.20f, 0.90f), (v * 0.62f).coerceIn(0.18f, 0.78f))
    val deep = Color.hsv(h, (s * 0.70f).coerceIn(0.18f, 0.85f), 0.24f)
    return seedColor to listOf(seedColor, secondary, tertiary, deep, secondary, deep)
}
