package com.metrolist.shared.playback

import com.metrolist.shared.model.SongItem
import com.metrolist.shared.settings.LoudnessLevel
import com.metrolist.shared.ui.theme.VeloceCrossfadeCurve
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.nextDown
import kotlin.math.pow
import kotlin.math.sin

data class PlaybackCrossfadeState<T>(
    val nextSong: T,
    val progress: Float,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val outgoingSong: T? = null,
)

class PlaybackCrossfadeController<T> {
    private val mutableState = MutableStateFlow<PlaybackCrossfadeState<T>?>(null)
    val state = mutableState.asStateFlow()

    fun start(
        nextSong: T,
        outgoingSong: T? = null,
        positionMs: Long = 0L,
        durationMs: Long = 0L,
    ) {
        mutableState.value =
            PlaybackCrossfadeState(
                nextSong = nextSong,
                progress = 0f,
                positionMs = positionMs.coerceAtLeast(0L),
                durationMs = durationMs.coerceAtLeast(0L),
                outgoingSong = outgoingSong,
            )
    }

    fun update(
        progress: Float,
        positionMs: Long? = null,
        durationMs: Long? = null,
    ) {
        val current = mutableState.value ?: return
        if (!progress.isFinite()) return
        mutableState.value =
            current.copy(
                progress = maxOf(current.progress, progress.coerceIn(0f, 1f)),
                positionMs = positionMs?.coerceAtLeast(current.positionMs) ?: current.positionMs,
                durationMs = durationMs?.takeIf { it > 0L } ?: current.durationMs,
            )
    }

    fun complete() {
        update(1f)
    }

    fun cancel() {
        mutableState.value = null
    }
}

internal fun playbackInstanceIdForCurrentPlayer(
    playbackInstanceId: Long,
    crossfadeOutgoingInstanceId: Long?,
): Long = crossfadeOutgoingInstanceId ?: playbackInstanceId

fun playbackCrossfadeProgress(
    startPositionMs: Long,
    endPositionMs: Long,
    currentPositionMs: Long,
    outgoingHasEnded: Boolean = false,
): Float {
    if (outgoingHasEnded || endPositionMs <= startPositionMs) return 1f
    return ((currentPositionMs - startPositionMs).toFloat() / (endPositionMs - startPositionMs)).coerceIn(0f, 1f)
}

fun shouldStartPlaybackCrossfade(
    currentPositionMs: Long,
    durationMs: Long,
    fadeDurationMs: Long,
    incomingIsRendering: Boolean,
): Boolean = incomingIsRendering && currentPositionMs > 0L && durationMs - currentPositionMs in 1L..fadeDurationMs

fun songsShareAlbum(
    first: SongItem?,
    second: SongItem?,
): Boolean {
    val firstAlbum = first?.album ?: return false
    val secondAlbum = second?.album ?: return false
    if (!firstAlbum.id.isNullOrBlank() || !secondAlbum.id.isNullOrBlank()) {
        return !firstAlbum.id.isNullOrBlank() && firstAlbum.id == secondAlbum.id
    }
    return firstAlbum.name.isNotBlank() && firstAlbum.name == secondAlbum.name &&
        first.artists.isNotEmpty() &&
        first.artists.map { it.id?.takeIf(String::isNotBlank) ?: it.name }.toSet() ==
        second.artists.map { it.id?.takeIf(String::isNotBlank) ?: it.name }.toSet()
}

fun playbackCrossfadeDurationMs(
    enabled: Boolean,
    preserveSameAlbumGapless: Boolean,
    sameAlbum: Boolean,
    configuredDurationMs: Long,
    outgoingDurationMs: Long,
    incomingDurationMs: Long,
): Long {
    if (!enabled || (preserveSameAlbumGapless && sameAlbum)) return 0L
    return minOf(configuredDurationMs.coerceIn(0L, 15_000L), outgoingDurationMs.coerceAtLeast(0L), incomingDurationMs.coerceAtLeast(0L))
}

fun playbackCrossfadeGains(progress: Float): Pair<Float, Float> =
    playbackCrossfadeGains(progress, VeloceCrossfadeCurve.S_CURVE, 0f)

fun playbackCrossfadeGains(
    progress: Float,
    curve: VeloceCrossfadeCurve,
    overlap: Float = 0f,
): Pair<Float, Float> {
    if (!progress.isFinite() || progress <= 0f) return 1f to 0f
    if (progress >= 1f) return 0f to 1f
    val t = progress.coerceIn(0f, 1f)
    val gap = overlap.coerceIn(0f, 0.45f)
    val inT = if (gap > 0f) ((t - gap) / (1f - gap)).coerceIn(0f, 1f) else t
    val outT = if (gap > 0f) (t / (1f - gap * 0.4f)).coerceIn(0f, 1f) else t

    return when (curve) {
        VeloceCrossfadeCurve.S_CURVE -> {
            val outShape = outT * outT * outT * (outT * (outT * 6f - 15f) + 10f)
            val inShape = inT * inT * inT * (inT * (inT * 6f - 15f) + 10f)
            (1f - outShape).coerceAtLeast(0f) to inShape.coerceAtMost(1f.nextDown())
        }
        VeloceCrossfadeCurve.EQUAL_POWER -> {
            val outGain = cos(outT * (PI / 2.0)).toFloat().coerceIn(0f, 1f)
            val inGain = sin(inT * (PI / 2.0)).toFloat().coerceIn(0f, 1f.nextDown())
            outGain to inGain
        }
        VeloceCrossfadeCurve.LINEAR -> {
            (1f - outT).coerceAtLeast(0f) to inT.coerceAtMost(1f.nextDown())
        }
        VeloceCrossfadeCurve.V_DIP -> {
            val outGain = (1f - outT).pow(1.8f).coerceAtLeast(0f)
            val inGain = inT.pow(1.8f).coerceAtMost(1f.nextDown())
            outGain to inGain
        }
        VeloceCrossfadeCurve.EXPONENTIAL -> {
            val outGain = (1f - outT.pow(2.4f)).coerceAtLeast(0f)
            val inGain = (1f - (1f - inT).pow(2.4f)).coerceAtMost(1f.nextDown())
            outGain to inGain
        }
    }
}

fun playbackNormalizationGain(
    loudnessDb: Double?,
    enabled: Boolean,
    level: LoudnessLevel = LoudnessLevel.BALANCED,
    perceptualLoudnessDb: Double? = null,
): Float {
    if (!enabled) return 1f
    val measuredLufs =
        perceptualLoudnessDb?.takeIf { it.isFinite() }
            ?: loudnessDb?.takeIf { it.isFinite() }?.let { it + LoudnessLevel.AGGRESSIVE.targetLufs }
            ?: return 1f
    val gainMb = ((level.targetLufs - measuredLufs) * 100.0).toInt().coerceIn(-1500, 300)
    return 10.0.pow(gainMb / 2000.0).toFloat()
}

fun playbackOutputGain(
    requestedVolume: Float,
    sleepTimerGain: Float,
    transitionGain: Float,
    normalizationGain: Float = 1f,
): Float =
    (requestedVolume.coerceIn(0f, 1f) * normalizationGain.coerceAtLeast(0f)).coerceAtMost(1f) *
        sleepTimerGain.coerceIn(0f, 1f) *
        transitionGain.coerceIn(0f, 1f)
