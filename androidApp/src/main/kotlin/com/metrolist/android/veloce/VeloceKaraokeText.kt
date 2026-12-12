@file:OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

package com.metrolist.android.veloce

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.veloce_lyrics_mv_retimed
import com.metrolist.shared.generated.resources.veloce_lyrics_sync_reset
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.VeloceLyricsFontStyle
import com.metrolist.shared.ui.theme.VeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.sin

/**
 * Per-(songId, isVideoMode) lyrics timing offset store so audio and music-video sync
 * adjustments stay completely independent.
 */
object VeloceLyricsOffsetStore {
    private val offsets = mutableStateMapOf<String, Long>()

    fun key(
        songId: String,
        isVideoMode: Boolean,
    ): String = "${songId}|video=$isVideoMode"

    fun get(
        songId: String,
        isVideoMode: Boolean,
    ): Long = offsets[key(songId, isVideoMode)] ?: 0L

    fun nudge(
        songId: String,
        isVideoMode: Boolean,
        deltaMs: Long,
    ) {
        val k = key(songId, isVideoMode)
        val next = ((offsets[k] ?: 0L) + deltaMs).coerceIn(-60_000L, 60_000L)
        if (next == 0L) offsets.remove(k) else offsets[k] = next
    }

    fun reset(
        songId: String,
        isVideoMode: Boolean,
    ) {
        offsets.remove(key(songId, isVideoMode))
    }
}

/**
 * Smoothly interpolates ExoPlayer's playback clock to 60fps (or 16fps in Battery Saver),
 * honoring playback speed and monotonic anti-jitter, and reading ExoPlayer's real-time
 * position directly when [realtimePositionProvider] is supplied.
 */
@Composable
fun rememberSmoothPlaybackPositionMs(
    reportedPositionMs: Long,
    isPlaying: Boolean,
    realtimePositionProvider: (() -> Long)? = null,
): Long {
    val batterySaver = Settings.shared.veloceBatterySaverEnabled
    val playbackSpeed = Settings.shared.playbackSpeed.coerceIn(0.25f, 3.0f)
    var smoothMs by remember { mutableLongStateOf(reportedPositionMs) }
    var anchorPosMs by remember { mutableLongStateOf(reportedPositionMs) }
    var anchorSystemMs by remember { mutableLongStateOf(android.os.SystemClock.elapsedRealtime()) }

    LaunchedEffect(reportedPositionMs, isPlaying, playbackSpeed) {
        val liveNow = realtimePositionProvider?.invoke() ?: reportedPositionMs
        val now = android.os.SystemClock.elapsedRealtime()
        val predicted = anchorPosMs + ((now - anchorSystemMs) * playbackSpeed).toLong()
        val drift = abs(predicted - liveNow)
        if (!isPlaying || drift > 120L || liveNow < anchorPosMs - 80L) {
            anchorPosMs = liveNow
            anchorSystemMs = now
            smoothMs = liveNow
        } else {
            anchorPosMs = liveNow
            anchorSystemMs = now
        }
    }

    LaunchedEffect(isPlaying, batterySaver, playbackSpeed, realtimePositionProvider) {
        if (!isPlaying) return@LaunchedEffect
        if (batterySaver) {
            while (true) {
                delay(60L)
                val direct = realtimePositionProvider?.invoke()
                val next =
                    if (direct != null) {
                        direct
                    } else {
                        val now = android.os.SystemClock.elapsedRealtime()
                        anchorPosMs + ((now - anchorSystemMs).coerceIn(0L, 1_500L) * playbackSpeed).toLong()
                    }
                smoothMs = if (next < smoothMs - 200L) next else maxOf(smoothMs, next)
            }
        } else {
            while (true) {
                withFrameNanos {
                    val direct = realtimePositionProvider?.invoke()
                    val next =
                        if (direct != null) {
                            direct
                        } else {
                            val now = android.os.SystemClock.elapsedRealtime()
                            anchorPosMs + ((now - anchorSystemMs).coerceIn(0L, 1_500L) * playbackSpeed).toLong()
                        }
                    smoothMs = if (next < smoothMs - 200L) next else maxOf(smoothMs, next)
                }
            }
        }
    }

    return smoothMs
}

fun veloceLyricsFontFamily(style: VeloceLyricsFontStyle): FontFamily =
    when (style) {
        VeloceLyricsFontStyle.MODERN -> FontFamily.SansSerif
        VeloceLyricsFontStyle.EDITORIAL_SERIF -> FontFamily.Serif
        VeloceLyricsFontStyle.BOLD_DISPLAY -> FontFamily.SansSerif
    }

fun veloceLyricsLetterSpacing(style: VeloceLyricsFontStyle): TextUnit =
    when (style) {
        VeloceLyricsFontStyle.MODERN -> 0.sp
        VeloceLyricsFontStyle.EDITORIAL_SERIF -> 0.35.sp
        VeloceLyricsFontStyle.BOLD_DISPLAY -> (-0.5).sp
    }

/**
 * Professional Apple Music / BetterLyrics-style word-by-word karaoke line renderer.
 * - Highlights word-by-word with a left-to-right liquid gradient sweep inside the active word.
 * - Gently lifts & glows the active word while keeping already-sung words bright and upcoming words dimmed.
 * - Hitbox strictly hugs the rendered words/characters (no full-width rectangle or ripple highlight).
 */
@Composable
fun VeloceKaraokeLineText(
    line: VeloceLyricLine,
    positionMs: Long,
    isActive: Boolean,
    isSelected: Boolean,
    isSynced: Boolean,
    wordByWordEnabled: Boolean,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    fontWeight: FontWeight,
    activeColor: Color,
    pastColor: Color,
    upcomingColor: Color,
    inactiveColor: Color,
    glowColor: Color,
    glowIntensity: Float,
    centered: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    fontStyle: VeloceLyricsFontStyle = Settings.shared.veloceLyricsFontStyle,
    modifier: Modifier = Modifier,
) {
    val batterySaver = Settings.shared.veloceBatterySaverEnabled
    val resolvedFontFamily = veloceLyricsFontFamily(fontStyle)
    val resolvedLetterSpacing = veloceLyricsLetterSpacing(fontStyle)
    val resolvedWeight =
        when (fontStyle) {
            VeloceLyricsFontStyle.BOLD_DISPLAY -> if (isActive || isSelected) FontWeight.Black else FontWeight.Bold
            VeloceLyricsFontStyle.EDITORIAL_SERIF -> if (isActive || isSelected) FontWeight.Bold else FontWeight.Normal
            VeloceLyricsFontStyle.MODERN -> fontWeight
        }
    val interactionSource = remember { MutableInteractionSource() }
    val clickModifier =
        if (onLongClick != null) {
            Modifier.combinedClickable(
                enabled = isSynced && line.startMs != null || onLongClick != null,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick,
            )
        } else {
            Modifier.clickable(
                enabled = isSynced && line.startMs != null,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
        }

    val useWordSweep = isActive && isSynced && wordByWordEnabled && line.words.isNotEmpty()
    val horizontalAlign = if (centered) Alignment.CenterHorizontally else Alignment.Start
    val textAlign = if (centered) TextAlign.Center else TextAlign.Start

    if (!useWordSweep) {
        val color =
            when {
                isSelected -> glowColor
                isActive -> activeColor
                else -> inactiveColor
            }
        val shadow =
            if ((isActive || isSelected) && glowIntensity > 0.04f && !batterySaver) {
                Shadow(
                    color = glowColor.copy(alpha = (0.52f * glowIntensity).coerceIn(0f, 0.78f)),
                    offset = Offset.Zero,
                    blurRadius = if (isSelected) 11f else 10.5f * glowIntensity,
                )
            } else {
                null
            }
        Text(
            text = line.text,
            style =
                TextStyle(
                    fontSize = fontSize,
                    lineHeight = lineHeight,
                    fontWeight = resolvedWeight,
                    fontFamily = resolvedFontFamily,
                    letterSpacing = resolvedLetterSpacing,
                    color = color,
                    shadow = shadow,
                    textAlign = textAlign,
                ),
            modifier =
                modifier
                    .wrapContentWidth(align = horizontalAlign)
                    .then(clickModifier),
        )
        return
    }

    // Word-by-word liquid sweep karaoke — silky smooth left-to-right fill, calm & never frantic
    val isExact = line.hasExactWordTiming
    FlowRow(
        modifier =
            modifier
                .wrapContentWidth(align = horizontalAlign)
                .then(clickModifier),
        horizontalArrangement =
            if (centered) {
                Arrangement.spacedBy(0.dp, Alignment.CenterHorizontally)
            } else {
                Arrangement.Start
            },
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        line.words.forEach { word ->
            val displayText = if (word.hasTrailingSpace) "${word.text} " else word.text
            val span = (word.endMs - word.startMs).coerceAtLeast(120L).toFloat()
            val rawProgress = ((positionMs - word.startMs).toFloat() / span).coerceIn(0f, 1f)
            // Gentle smoothstep easing for synthesized timings; linear faithful progress for exact TTML/MLX word timings
            val progress =
                if (isExact) {
                    rawProgress
                } else {
                    rawProgress * rawProgress * (3f - 2f * rawProgress)
                }
            val isCurrentlySinging = rawProgress > 0.001f && rawProgress < 0.999f
            val isAlreadySung = rawProgress >= 0.999f

            // Calm subtle float ONLY on exact sustained words (>= 260ms) so rapid syllables never jitter or bounce
            val allowGentleLift = isExact && span >= 260f && isCurrentlySinging && !batterySaver
            val liftPhase = if (allowGentleLift) sin(progress * Math.PI).toFloat() else 0f
            val wordScale = if (allowGentleLift) 1f + (0.018f * liftPhase) else 1f
            val liftDp = if (allowGentleLift) -1.0f * liftPhase else 0f

            val wordShadow =
                when {
                    batterySaver -> null
                    isSelected -> Shadow(color = glowColor.copy(alpha = 0.62f), offset = Offset.Zero, blurRadius = 11f)
                    isCurrentlySinging && glowIntensity > 0.04f ->
                        Shadow(
                            color = glowColor.copy(alpha = (0.50f * glowIntensity).coerceIn(0.08f, 0.70f)),
                            offset = Offset.Zero,
                            blurRadius = 8.5f * glowIntensity + 2.0f * liftPhase,
                        )
                    isAlreadySung && glowIntensity > 0.15f ->
                        Shadow(
                            color = glowColor.copy(alpha = (0.22f * glowIntensity).coerceIn(0f, 0.32f)),
                            offset = Offset.Zero,
                            blurRadius = 5.0f * glowIntensity,
                        )
                    else -> null
                }

            val wordStyle =
                when {
                    isSelected ->
                        TextStyle(
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            fontWeight = resolvedWeight,
                            fontFamily = resolvedFontFamily,
                            letterSpacing = resolvedLetterSpacing,
                            color = glowColor,
                            shadow = wordShadow,
                        )
                    isCurrentlySinging -> {
                        // Wide soft feather edge creates Apple-Music-style liquid ink fill without harsh snapping
                        val edge = if (isExact) 0.22f else 0.30f
                        val p0 = (progress - edge).coerceIn(0f, 1f)
                        val p1 = (progress + edge).coerceIn(0f, 1f)
                        TextStyle(
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            fontWeight = resolvedWeight,
                            fontFamily = resolvedFontFamily,
                            letterSpacing = resolvedLetterSpacing,
                            brush =
                                Brush.horizontalGradient(
                                    colorStops =
                                        arrayOf(
                                            0f to activeColor,
                                            p0 to activeColor,
                                            p1 to upcomingColor,
                                            1f to upcomingColor,
                                        ),
                                ),
                            shadow = wordShadow,
                        )
                    }
                    isAlreadySung ->
                        TextStyle(
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            fontWeight = resolvedWeight,
                            fontFamily = resolvedFontFamily,
                            letterSpacing = resolvedLetterSpacing,
                            color = pastColor,
                            shadow = wordShadow,
                        )
                    else ->
                        TextStyle(
                            fontSize = fontSize,
                            lineHeight = lineHeight,
                            fontWeight = resolvedWeight,
                            fontFamily = resolvedFontFamily,
                            letterSpacing = resolvedLetterSpacing,
                            color = upcomingColor,
                        )
                }

            Text(
                text = displayText,
                style = wordStyle,
                modifier =
                    Modifier.graphicsLayer {
                        if (allowGentleLift) {
                            scaleX = wordScale
                            scaleY = wordScale
                            translationY = liftDp.dp.toPx()
                        }
                    },
            )
        }
    }
}

/**
 * Compact floating sync fine-tune pill (-0.5s / offset / +0.5s) shown for synced lyrics
 * so users can also fine-tune music video intro delays in one tap.
 */
@Composable
fun VeloceLyricsSyncControlsPill(
    offsetMs: Long,
    isVideoRetimed: Boolean,
    themeState: VeloceThemeState,
    onNudge: (Long) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .veloceSurface(shape = CircleShape, elevated = true, state = themeState)
                .background(Color(0xB80C1018))
                .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (isVideoRetimed && offsetMs == 0L) {
            Text(
                text = stringResource(Res.string.veloce_lyrics_mv_retimed),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = themeState.accentColor,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }
        Box(
            modifier =
                Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onNudge(-500L) }
                    .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            Text("-0.5s", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        if (offsetMs != 0L) {
            val secLabel = String.format("%+.1fs", offsetMs / 1000f)
            Box(
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(themeState.accentColor.copy(alpha = 0.24f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onReset() }
                        .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = "$secLabel · ${stringResource(Res.string.veloce_lyrics_sync_reset)}",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }
        Box(
            modifier =
                Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onNudge(500L) }
                    .padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            Text("+0.5s", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}
