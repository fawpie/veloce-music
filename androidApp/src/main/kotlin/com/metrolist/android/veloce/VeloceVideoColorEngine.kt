package com.metrolist.android.veloce

import android.graphics.Bitmap
import android.graphics.Outline
import android.view.LayoutInflater
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import com.metrolist.android.R
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.VeloceVideoColorEngineMode
import com.metrolist.shared.ui.theme.VeloceVideoColorMemoryMode
import com.metrolist.shared.ui.theme.VeloceVideoColorSamplingMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Result of analyzing video frames into weighted dominant hue-family colors.
 */
data class VeloceVideoPaletteSnapshot(
    val palette: List<Color> = emptyList(),
    val accent: Color? = null,
)

/**
 * Shared live color stream so Player, Seekbar, Chips, Mini Player, and Home Backdrop
 * stay synchronized and preserve the last video colors when paused or minimized.
 */
object VeloceLiveVideoColorStore {
    private val _snapshot = MutableStateFlow(VeloceVideoPaletteSnapshot())
    val snapshot: StateFlow<VeloceVideoPaletteSnapshot> = _snapshot.asStateFlow()

    private val _songId = MutableStateFlow<String?>(null)
    val songId: StateFlow<String?> = _songId.asStateFlow()

    fun update(
        songId: String,
        value: VeloceVideoPaletteSnapshot,
    ) {
        _songId.value = songId
        _snapshot.value = value
    }

    fun clearForSong(songId: String?) {
        _songId.value = songId
        _snapshot.value = VeloceVideoPaletteSnapshot()
    }
}

/**
 * 12-hue-family HSV video color analyzer with sliding-window / cumulative memory
 * and fast intra-family shade adaptation.
 */
class VeloceVideoColorEngine {
    companion object {
        private const val HUE_BUCKETS = 12
        private const val MIN_DOMINANCE_SHARE = 0.13f
        private const val SLIDING_DECAY = 0.88f
        private const val TONE_EMA_ALPHA = 0.28f
        private const val MAX_PERSISTED_SONGS = 120
    }

    private var currentSongId: String? = null
    private val bucketWeight = FloatArray(HUE_BUCKETS)
    private val bucketHueSin = FloatArray(HUE_BUCKETS)
    private val bucketHueCos = FloatArray(HUE_BUCKETS)
    private val bucketSat = FloatArray(HUE_BUCKETS)
    private val bucketVal = FloatArray(HUE_BUCKETS)
    private var sampleCount = 0
    private var ambientZones = IntArray(4)
    private var lastAmbientPixels: IntArray? = null
    private var lastAmbientSnapshot: VeloceVideoPaletteSnapshot? = null

    /**
     * Resets session accumulators for [songId] and seeds from stored profile if available.
     */
    fun beginSong(songId: String): VeloceVideoPaletteSnapshot {
        if (currentSongId != songId) {
            currentSongId = songId
            bucketWeight.fill(0f)
            bucketHueSin.fill(0f)
            bucketHueCos.fill(0f)
            bucketSat.fill(0f)
            bucketVal.fill(0f)
            ambientZones.fill(0)
            lastAmbientPixels = null
            lastAmbientSnapshot = null
            sampleCount = 0
        }
        return loadStoredSnapshot(songId) ?: VeloceVideoPaletteSnapshot()
    }

    /**
     * YouTube Ambient-style ultra-fast 16x9 spatial frame sampler (~0.05ms) with
     * static-frame lock, pure-black noise suppression, and smooth EMA blending.
     */
    fun analyzeAmbientBitmap(
        songId: String,
        bitmap: Bitmap,
    ): VeloceVideoPaletteSnapshot {
        if (currentSongId != songId) {
            beginSong(songId)
        }
        val w = bitmap.width
        val h = bitmap.height
        val total = w * h
        if (w < 2 || h < 2) return lastAmbientSnapshot ?: VeloceVideoPaletteSnapshot()

        val pixels = IntArray(total)
        bitmap.getPixels(pixels, 0, w, 0, 0, w, h)

        val prevPixels = lastAmbientPixels
        if (prevPixels != null && prevPixels.size == total && lastAmbientSnapshot != null) {
            var diffSum = 0L
            for (i in 0 until total) {
                val p1 = pixels[i]
                val p2 = prevPixels[i]
                diffSum +=
                    kotlin.math.abs(android.graphics.Color.red(p1) - android.graphics.Color.red(p2)) +
                            kotlin.math.abs(android.graphics.Color.green(p1) - android.graphics.Color.green(p2)) +
                            kotlin.math.abs(android.graphics.Color.blue(p1) - android.graphics.Color.blue(p2))
            }
            val meanDelta = diffSum.toFloat() / (total * 3f)
            if (meanDelta < 4.5f) {
                return lastAmbientSnapshot!!
            }
        }
        lastAmbientPixels = pixels

        val halfW = w / 2
        val halfH = h / 2
        val sumR = IntArray(4)
        val sumG = IntArray(4)
        val sumB = IntArray(4)
        val cnt = IntArray(4)
        val hsv = FloatArray(3)

        var lumaSum = 0f
        var chromaticCount = 0
        var chromaSumR = 0f
        var chromaSumG = 0f
        var chromaSumB = 0f
        var chromaWeightSum = 0f

        // Skip outer top/bottom 12% letterbox bars when measuring scene luminance & chroma
        val yMargin = (h * 0.12f).toInt()
        val yStart = yMargin.coerceIn(0, (h - 1).coerceAtLeast(0))
        val yEnd = (h - yMargin).coerceIn(yStart + 1, h)
        var innerTotal = 0

        for (y in yStart until yEnd) {
            for (x in 0 until w) {
                val pixel = pixels[y * w + x]
                val r = android.graphics.Color.red(pixel)
                val g = android.graphics.Color.green(pixel)
                val b = android.graphics.Color.blue(pixel)
                val q = (if (y >= halfH) 2 else 0) + (if (x >= halfW) 1 else 0)
                sumR[q] += r
                sumG[q] += g
                sumB[q] += b
                cnt[q]++
                innerTotal++

                android.graphics.Color.colorToHSV(pixel, hsv)
                val sat = hsv[1]
                val valB = hsv[2]
                lumaSum += valB
                if (sat >= 0.20f && valB >= 0.18f) {
                    chromaticCount++
                    val weight = sat * valB
                    chromaSumR += r * weight
                    chromaSumG += g * weight
                    chromaSumB += b * weight
                    chromaWeightSum += weight
                }
            }
        }

        val avgLuma = lumaSum / innerTotal.coerceAtLeast(1).toFloat()
        if (avgLuma < 0.07f) {
            // Truly pure-black scene cut / fade-out: gently dim prior palette without hallucinating noise
            val prior = lastAmbientSnapshot
            if (prior != null && prior.palette.isNotEmpty()) {
                val dimmed =
                    prior.palette.map { col ->
                        android.graphics.Color.colorToHSV(col.toArgb(), hsv)
                        hsv[2] = (hsv[2] * 0.72f).coerceIn(0.16f, 0.38f)
                        Color(android.graphics.Color.HSVToColor(hsv))
                    }
                val darkAccent =
                    prior.accent?.let { acc ->
                        android.graphics.Color.colorToHSV(acc.toArgb(), hsv)
                        hsv[2] = (hsv[2] * 0.75f).coerceIn(0.20f, 0.42f)
                        Color(android.graphics.Color.HSVToColor(hsv))
                    } ?: dimmed.first()
                val darkSnap = VeloceVideoPaletteSnapshot(palette = dimmed, accent = darkAccent)
                lastAmbientSnapshot = darkSnap
                return darkSnap
            }
            return VeloceVideoPaletteSnapshot()
        }

        // Visible monochrome / black-and-white music video scene (non-black luma, negligible saturation):
        // emit sleek silver/graphite monochrome tones instead of getting stuck on an old chromatic color!
        if (chromaticCount < 6 || chromaWeightSum <= 0.01f) {
            val accentLuma = (avgLuma * 0.55f + 0.46f).coerceIn(0.68f, 0.90f)
            val accentByte = (accentLuma * 255f).roundToInt().coerceIn(160, 236)
            val monoAccent = Color(android.graphics.Color.rgb(accentByte, accentByte, (accentByte + 4).coerceAtMost(240)))
            val zoneColors = ArrayList<Color>(6)
            for (q in 0 until 4) {
                val c = cnt[q].coerceAtLeast(1)
                val qLuma = ((sumR[q] + sumG[q] + sumB[q]) / (3f * c) / 255f).coerceIn(0.18f, 0.78f)
                val gByte = (qLuma * 255f).roundToInt().coerceIn(42, 200)
                val rawMono = android.graphics.Color.rgb(gByte, gByte, (gByte + 4).coerceAtMost(206))
                val prev = ambientZones[q]
                val blended = if (prev == 0) rawMono else blendArgb(prev, rawMono, 0.36f)
                ambientZones[q] = blended
                zoneColors.add(Color(blended))
            }
            zoneColors.add(monoAccent)
            zoneColors.add(zoneColors.first())
            val monoSnap = VeloceVideoPaletteSnapshot(palette = zoneColors, accent = monoAccent)
            lastAmbientSnapshot = monoSnap
            return monoSnap
        }

        val domRgb =
            android.graphics.Color.rgb(
                (chromaSumR / chromaWeightSum).roundToInt().coerceIn(0, 255),
                (chromaSumG / chromaWeightSum).roundToInt().coerceIn(0, 255),
                (chromaSumB / chromaWeightSum).roundToInt().coerceIn(0, 255),
            )
        android.graphics.Color.colorToHSV(domRgb, hsv)
        hsv[1] = hsv[1].coerceIn(0.36f, 0.94f)
        hsv[2] = hsv[2].coerceIn(0.38f, 0.94f)
        val accentArgb = android.graphics.Color.HSVToColor(hsv)
        val accentColor = Color(accentArgb)

        val zoneColors = ArrayList<Color>(6)
        for (q in 0 until 4) {
            val c = cnt[q].coerceAtLeast(1)
            val raw = android.graphics.Color.rgb(sumR[q] / c, sumG[q] / c, sumB[q] / c)
            android.graphics.Color.colorToHSV(raw, hsv)
            val boosted =
                if (hsv[1] >= 0.14f && hsv[2] >= 0.14f) {
                    hsv[1] = (hsv[1] * 1.18f).coerceIn(0.22f, 0.92f)
                    hsv[2] = (hsv[2] * 1.12f + 0.04f).coerceIn(0.22f, 0.90f)
                    android.graphics.Color.HSVToColor(hsv)
                } else {
                    // Dark/neutral quadrant anchors to a darkened shade of the frame's real dominant color
                    android.graphics.Color.colorToHSV(accentArgb, hsv)
                    hsv[2] = (hsv[2] * 0.48f).coerceIn(0.18f, 0.42f)
                    android.graphics.Color.HSVToColor(hsv)
                }
            val prev = ambientZones[q]
            val blended =
                if (prev == 0) {
                    boosted
                } else {
                    blendArgb(prev, boosted, 0.34f)
                }
            ambientZones[q] = blended
            zoneColors.add(Color(blended))
        }

        zoneColors.add(accentColor)
        zoneColors.add(zoneColors.first())

        sampleCount++
        val snap = VeloceVideoPaletteSnapshot(palette = zoneColors, accent = accentColor)
        lastAmbientSnapshot = snap
        if (sampleCount % 8 == 0) {
            persistSnapshot(songId, snap)
        }
        return snap
    }

    private fun blendArgb(
        from: Int,
        to: Int,
        fraction: Float,
    ): Int {
        val inv = 1f - fraction
        val r = (android.graphics.Color.red(from) * inv + android.graphics.Color.red(to) * fraction).roundToInt().coerceIn(0, 255)
        val g = (android.graphics.Color.green(from) * inv + android.graphics.Color.green(to) * fraction).roundToInt().coerceIn(0, 255)
        val b = (android.graphics.Color.blue(from) * inv + android.graphics.Color.blue(to) * fraction).roundToInt().coerceIn(0, 255)
        return android.graphics.Color.rgb(r, g, b)
    }

    /**
     * Extracts chromatic pixels from [bitmap] (ignoring letterbox edges and neutral grays),
     * updates the 12 hue-family accumulators, and returns dominant colors if thresholded.
     */
    fun analyzeBitmap(
        songId: String,
        bitmap: Bitmap,
        memoryMode: VeloceVideoColorMemoryMode,
    ): VeloceVideoPaletteSnapshot {
        if (currentSongId != songId) {
            beginSong(songId)
        }
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0) return buildSnapshotLocked()

        val yStart = (h * 0.10f).toInt().coerceIn(0, h - 1)
        val yEnd = (h * 0.90f).toInt().coerceIn(yStart + 1, h)

        val frameCounts = IntArray(HUE_BUCKETS)
        val frameSin = FloatArray(HUE_BUCKETS)
        val frameCos = FloatArray(HUE_BUCKETS)
        val frameSat = FloatArray(HUE_BUCKETS)
        val frameVal = FloatArray(HUE_BUCKETS)
        val hsv = FloatArray(3)
        var validPixels = 0

        for (y in yStart until yEnd) {
            for (x in 0 until w) {
                val pixel = bitmap.getPixel(x, y)
                android.graphics.Color.colorToHSV(pixel, hsv)
                val hue = hsv[0]
                val sat = hsv[1]
                val value = hsv[2]
                // Skip dark letterbox bars, near-black shadows, and desaturated grays/whites
                if (sat < 0.18f || value < 0.14f || (value > 0.96f && sat < 0.15f)) continue

                val bucket = ((hue / 30f).toInt()).coerceIn(0, HUE_BUCKETS - 1)
                val rad = (hue * PI / 180.0).toFloat()
                frameCounts[bucket]++
                frameSin[bucket] += sin(rad)
                frameCos[bucket] += cos(rad)
                frameSat[bucket] += sat
                frameVal[bucket] += value
                validPixels++
            }
        }

        if (validPixels < 12) {
            return buildSnapshotLocked()
        }

        val decay = if (memoryMode == VeloceVideoColorMemoryMode.SLIDING_WINDOW) SLIDING_DECAY else 1f
        for (i in 0 until HUE_BUCKETS) {
            bucketWeight[i] *= decay
            val count = frameCounts[i]
            if (count <= 0) continue

            val share = count.toFloat() / validPixels.toFloat()
            bucketWeight[i] += share

            val avgSin = frameSin[i] / count
            val avgCos = frameCos[i] / count
            val avgSat = frameSat[i] / count
            val avgVal = frameVal[i] / count

            if (bucketHueSin[i] == 0f && bucketHueCos[i] == 0f && bucketSat[i] == 0f) {
                bucketHueSin[i] = avgSin
                bucketHueCos[i] = avgCos
                bucketSat[i] = avgSat
                bucketVal[i] = avgVal
            } else {
                bucketHueSin[i] += (avgSin - bucketHueSin[i]) * TONE_EMA_ALPHA
                bucketHueCos[i] += (avgCos - bucketHueCos[i]) * TONE_EMA_ALPHA
                bucketSat[i] += (avgSat - bucketSat[i]) * TONE_EMA_ALPHA
                bucketVal[i] += (avgVal - bucketVal[i]) * TONE_EMA_ALPHA
            }
        }

        sampleCount++
        val snapshot = buildSnapshotLocked()
        if (sampleCount % 4 == 0 && snapshot.palette.isNotEmpty()) {
            persistSnapshot(songId, snapshot)
        }
        return snapshot
    }

    private fun buildSnapshotLocked(): VeloceVideoPaletteSnapshot {
        val totalWeight = bucketWeight.sum()
        if (totalWeight <= 0.01f) return VeloceVideoPaletteSnapshot()

        val ranked =
            (0 until HUE_BUCKETS)
                .map { idx -> idx to (bucketWeight[idx] / totalWeight) }
                .filter { (_, share) -> share >= MIN_DOMINANCE_SHARE }
                .sortedByDescending { (_, share) -> share }
                .take(3)

        if (ranked.isEmpty()) return VeloceVideoPaletteSnapshot()

        val resolvedColors =
            ranked.map { (idx, share) ->
                val rawHue = (atan2(bucketHueSin[idx], bucketHueCos[idx]) * 180.0 / PI).toFloat()
                val hue = ((rawHue % 360f) + 360f) % 360f
                val sat = bucketSat[idx].coerceIn(0.32f, 0.94f)
                val value = bucketVal[idx].coerceIn(0.34f, 0.96f)
                val argb = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value))
                Color(argb) to share
            }

        // Distribute 6 weighted Firefly slots proportionally so dominant hue appears more often
        val totalTopShare = resolvedColors.sumOf { it.second.toDouble() }.toFloat().coerceAtLeast(0.01f)
        val weightedSlots = mutableListOf<Color>()
        resolvedColors.forEach { (color, share) ->
            val slots = ((share / totalTopShare) * 6f).roundToInt().coerceIn(1, 4)
            repeat(slots) { weightedSlots.add(color) }
        }
        while (weightedSlots.size > 6) weightedSlots.removeAt(weightedSlots.lastIndex)

        return VeloceVideoPaletteSnapshot(
            palette = weightedSlots,
            accent = resolvedColors.first().first,
        )
    }

    /**
     * Loads a previously learned clip color signature for [songId] if present.
     */
    fun loadStoredSnapshot(songId: String): VeloceVideoPaletteSnapshot? {
        if (songId.isBlank()) return null
        return runCatching {
            val root = JSONObject(Settings.shared.veloceVideoColorProfilesJson.ifBlank { "{}" })
            val arr = root.optJSONArray(songId) ?: return null
            val colors = mutableListOf<Color>()
            for (i in 0 until arr.length()) {
                val argb = arr.optInt(i, 0)
                if (argb != 0) colors.add(Color(argb))
            }
            if (colors.isEmpty()) null else VeloceVideoPaletteSnapshot(palette = colors, accent = colors.first())
        }.getOrNull()
    }

    private fun persistSnapshot(
        songId: String,
        snapshot: VeloceVideoPaletteSnapshot,
    ) {
        if (songId.isBlank() || snapshot.palette.isEmpty()) return
        runCatching {
            val root = JSONObject(Settings.shared.veloceVideoColorProfilesJson.ifBlank { "{}" })
            val arr = JSONArray()
            snapshot.palette.take(6).forEach { arr.put(it.toArgb()) }
            root.remove(songId)
            root.put(songId, arr)

            // Keep JSON compact by trimming oldest entries
            while (root.length() > MAX_PERSISTED_SONGS) {
                val oldestKey = root.keys().asSequence().firstOrNull() ?: break
                root.remove(oldestKey)
            }
            Settings.shared.veloceVideoColorProfilesJson = root.toString()
        }
    }
}

/**
 * Periodically samples [textureView] frames when video mode is playing and produces
 * either YouTube Ambient or 12-hue-family palette snapshots, publishing them to [VeloceLiveVideoColorStore].
 */
@Composable
fun rememberVeloceVideoPaletteState(
    songId: String?,
    textureView: TextureView?,
    enabled: Boolean,
    isVideoActive: Boolean,
    isPlaying: Boolean,
    useLearnedInAudio: Boolean,
    engineMode: VeloceVideoColorEngineMode,
    samplingMode: VeloceVideoColorSamplingMode,
    memoryMode: VeloceVideoColorMemoryMode,
): State<VeloceVideoPaletteSnapshot> {
    val engine = remember { VeloceVideoColorEngine() }
    val state = remember { mutableStateOf(VeloceVideoPaletteSnapshot()) }

    LaunchedEffect(songId, enabled, isVideoActive, useLearnedInAudio) {
        if (songId.isNullOrBlank() || !enabled) {
            state.value = VeloceVideoPaletteSnapshot()
            VeloceLiveVideoColorStore.clearForSong(songId)
            return@LaunchedEffect
        }
        val stored = engine.beginSong(songId)
        val currentShared =
            if (VeloceLiveVideoColorStore.songId.value == songId) {
                VeloceLiveVideoColorStore.snapshot.value
            } else {
                VeloceVideoPaletteSnapshot()
            }
        val seed =
            when {
                currentShared.palette.isNotEmpty() && (isVideoActive || useLearnedInAudio) -> currentShared
                isVideoActive || useLearnedInAudio -> stored
                else -> VeloceVideoPaletteSnapshot()
            }
        state.value = seed
        if (seed.palette.isNotEmpty()) {
            VeloceLiveVideoColorStore.update(songId, seed)
        } else {
            VeloceLiveVideoColorStore.clearForSong(songId)
        }
    }

    LaunchedEffect(songId, textureView, enabled, isVideoActive, isPlaying, engineMode, samplingMode, memoryMode) {
        if (songId.isNullOrBlank() || !enabled || !isVideoActive || !isPlaying || textureView == null) {
            return@LaunchedEffect
        }
        val (sampleW, sampleH, intervalMs) =
            when (engineMode) {
                VeloceVideoColorEngineMode.YOUTUBE_AMBIENT -> Triple(16, 9, 320L)
                VeloceVideoColorEngineMode.EXPERIMENTAL_HUE_FAMILIES ->
                    when (samplingMode) {
                        VeloceVideoColorSamplingMode.BALANCED -> Triple(24, 24, 1_600L)
                        VeloceVideoColorSamplingMode.FAST_REACTIVE -> Triple(24, 24, 420L)
                    }
            }
        while (isActive) {
            val bitmap =
                if (textureView.isAvailable && textureView.width > 0 && textureView.height > 0) {
                    runCatching { textureView.getBitmap(sampleW, sampleH) }.getOrNull()
                } else {
                    null
                }
            if (bitmap != null) {
                val next =
                    withContext(Dispatchers.Default) {
                        try {
                            when (engineMode) {
                                VeloceVideoColorEngineMode.YOUTUBE_AMBIENT ->
                                    engine.analyzeAmbientBitmap(songId, bitmap)
                                VeloceVideoColorEngineMode.EXPERIMENTAL_HUE_FAMILIES ->
                                    engine.analyzeBitmap(songId, bitmap, memoryMode)
                            }
                        } finally {
                            bitmap.recycle()
                        }
                    }
                if (next.palette.isNotEmpty()) {
                    state.value = next
                    VeloceLiveVideoColorStore.update(songId, next)
                }
            }
            delay(intervalMs)
        }
    }

    return state
}

/**
 * Single TextureView-backed PlayerView host that keeps album cover art visible underneath
 * until the first video frame renders, preventing black flashes during layout morphs.
 */
@Composable
fun VeloceVideoSurface(
    player: Player?,
    artworkUrl: String?,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
    cropToFill: Boolean = true,
    rebindKey: Any? = null,
    onTextureViewChanged: (TextureView?) -> Unit = {},
    onVideoAspectRatioChanged: (Float?) -> Unit = {},
) {
    var hasFrame by remember(player, artworkUrl) { mutableStateOf(false) }
    var playerView by remember { mutableStateOf<PlayerView?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current

    LaunchedEffect(playerView, player, artworkUrl, rebindKey) {
        val view = playerView
        if (view != null && player != null && lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            view.player = null
            view.player = player
            onTextureViewChanged(findTextureView(view))
        }
        val size = player?.videoSize
        if (size != null && size.width > 0 && size.height > 0) {
            val ratio = (size.width * size.pixelWidthHeightRatio) / size.height
            if (ratio.isFinite() && ratio > 0f) {
                onVideoAspectRatioChanged(ratio)
            }
            hasFrame = true
        }
    }
    val outlineProvider =
        remember(cornerRadius, density) {
            val px = with(density) { cornerRadius.toPx() }
            object : ViewOutlineProvider() {
                override fun getOutline(
                    view: View,
                    outline: Outline,
                ) {
                    outline.setRoundRect(0, 0, view.width, view.height, px)
                }
            }
        }
    val videoAlpha by animateFloatAsState(
        targetValue = if (hasFrame) 1f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "veloceVideoFrameFade",
    )

    DisposableEffect(player, lifecycleOwner) {
        val currentSize = player?.videoSize
        if (currentSize != null && currentSize.width > 0 && currentSize.height > 0) {
            val ratio = (currentSize.width * currentSize.pixelWidthHeightRatio) / currentSize.height
            if (ratio.isFinite() && ratio > 0f) {
                onVideoAspectRatioChanged(ratio)
            }
            hasFrame = true
        }
        val listener =
            object : Player.Listener {
                override fun onRenderedFirstFrame() {
                    hasFrame = true
                    onTextureViewChanged(findTextureView(playerView))
                }

                override fun onVideoSizeChanged(videoSize: VideoSize) {
                    if (videoSize.width > 0 && videoSize.height > 0) {
                        val ratio = (videoSize.width * videoSize.pixelWidthHeightRatio) / videoSize.height
                        if (ratio.isFinite() && ratio > 0f) {
                            onVideoAspectRatioChanged(ratio)
                        }
                        hasFrame = true
                        onTextureViewChanged(findTextureView(playerView))
                    }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_READY) {
                        val size = player?.videoSize
                        if (size != null && size.width > 0 && size.height > 0) {
                            val ratio = (size.width * size.pixelWidthHeightRatio) / size.height
                            if (ratio.isFinite() && ratio > 0f) {
                                onVideoAspectRatioChanged(ratio)
                            }
                            hasFrame = true
                            onTextureViewChanged(findTextureView(playerView))
                        }
                    }
                }

                override fun onMediaItemTransition(
                    mediaItem: MediaItem?,
                    reason: Int,
                ) {
                    hasFrame = false
                    onVideoAspectRatioChanged(null)
                }
            }
        val lifecycleObserver =
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_START -> playerView?.player = player
                    Lifecycle.Event.ON_STOP, Lifecycle.Event.ON_DESTROY -> {
                        hasFrame = false
                        playerView?.player = null
                    }
                    else -> Unit
                }
            }
        player?.addListener(listener)
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        onDispose {
            player?.removeListener(listener)
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            playerView?.player = null
            onTextureViewChanged(null)
        }
    }

    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier =
            modifier
                .clip(shape)
                .background(Color.Black.copy(alpha = 0.35f)),
    ) {
        if (videoAlpha < 1f) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (player != null) {
            AndroidView(
                factory = { context ->
                    (LayoutInflater.from(context).inflate(R.layout.music_video_player_view, null, false) as PlayerView).also {
                        playerView = it
                        it.resizeMode =
                            if (cropToFill) {
                                AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                            } else {
                                AspectRatioFrameLayout.RESIZE_MODE_FIT
                            }
                        it.player = player
                        onTextureViewChanged(findTextureView(it))
                    }
                },
                update = { view ->
                    val targetMode =
                        if (cropToFill) {
                            AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                        } else {
                            AspectRatioFrameLayout.RESIZE_MODE_FIT
                        }
                    if (view.resizeMode != targetMode) {
                        view.resizeMode = targetMode
                    }
                    if (view.outlineProvider !== outlineProvider) {
                        view.outlineProvider = outlineProvider
                        view.clipToOutline = true
                        view.invalidateOutline()
                    }
                    val visiblePlayer =
                        player.takeIf {
                            lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
                        }
                    if (view.player !== visiblePlayer) {
                        view.player = visiblePlayer
                    }
                    onTextureViewChanged(findTextureView(view))
                },
                onRelease = { view ->
                    view.player = null
                    if (playerView === view) playerView = null
                    onTextureViewChanged(null)
                },
                modifier =
                    Modifier
                        .fillMaxSize()
                        .clip(shape)
                        .alpha(videoAlpha),
            )
        }
    }
}

private fun findTextureView(root: View?): TextureView? {
    if (root == null) return null
    if (root is TextureView) return root
    if (root is ViewGroup) {
        for (i in 0 until root.childCount) {
            val found = findTextureView(root.getChildAt(i))
            if (found != null) return found
        }
    }
    return null
}