/*
 * Veloce Music (GPL-3.0) — Built on Metrolist (MetrolistGroup/Metrolist)
 */

@file:OptIn(ExperimentalLayoutApi::class)

package com.metrolist.desktop.veloce

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.veloce_no_lyrics
import com.metrolist.shared.model.LyricsEntry
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.VeloceBackdrop
import com.metrolist.shared.ui.theme.VeloceFullscreenLyricsAlign
import com.metrolist.shared.ui.theme.VeloceFullscreenTextAnim
import com.metrolist.shared.ui.theme.VeloceFullscreenVisualScene
import com.metrolist.shared.ui.theme.VeloceLyricsFontStyle
import com.metrolist.shared.ui.theme.VeloceSeekBarGradientMode
import com.metrolist.shared.ui.theme.VeloceSeekBarStyle
import com.metrolist.shared.ui.theme.VeloceThemeState
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.ImageFilter
import org.jetbrains.skia.RuntimeEffect
import org.jetbrains.skia.RuntimeShaderBuilder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private const val DESKTOP_LIQUID_GLASS_SKSL = """
uniform shader content;
uniform float4 rect0;
uniform float radius0;
uniform float4 rect1;
uniform float radius1;
uniform float4 rect2;
uniform float radius2;
uniform float refraction;

float sdRoundRect(float2 p, float4 rect, float r) {
    float2 halfSize = (rect.zw - rect.xy) * 0.5;
    float2 center = (rect.xy + rect.zw) * 0.5;
    float2 q = abs(p - center) - halfSize + r;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

half4 sampleLens(float2 p, float4 rect, float r) {
    float2 halfSize = (rect.zw - rect.xy) * 0.5;
    float2 center = (rect.xy + rect.zw) * 0.5;
    float d = sdRoundRect(p, rect, r);
    if (d > 0.0) return half4(0.0);
    float edgeBand = clamp(1.0 + d / 26.0, 0.0, 1.0);
    float2 dir = normalize(p - center + float2(0.001, 0.001));
    float disp = edgeBand * edgeBand * refraction * 18.0;
    float2 uv = p - dir * disp;
    half4 rCol = content.eval(uv + dir * (disp * 0.16));
    half4 gCol = content.eval(uv);
    half4 bCol = content.eval(uv - dir * (disp * 0.16));
    half3 rgb = half3(rCol.r, gCol.g, bCol.b);
    float rim = smoothstep(0.62, 1.0, edgeBand) * 0.14;
    return half4(rgb + half3(rim), 1.0);
}

half4 main(float2 fragCoord) {
    if (rect0.z > rect0.x && sdRoundRect(fragCoord, rect0, radius0) <= 0.0) {
        return sampleLens(fragCoord, rect0, radius0);
    }
    if (rect1.z > rect1.x && sdRoundRect(fragCoord, rect1, radius1) <= 0.0) {
        return sampleLens(fragCoord, rect1, radius1);
    }
    if (rect2.z > rect2.x && sdRoundRect(fragCoord, rect2, radius2) <= 0.0) {
        return sampleLens(fragCoord, rect2, radius2);
    }
    return content.eval(fragCoord);
}
"""

private val desktopLiquidGlassEffect: RuntimeEffect? by lazy {
    runCatching { RuntimeEffect.makeForShader(DESKTOP_LIQUID_GLASS_SKSL) }.getOrNull()
}

/**
 * GPU-accelerated Skia RuntimeEffect Real Liquid Glass lens refraction for Windows, macOS & Linux.
 */
@Composable
fun Modifier.veloceDesktopLiquidGlass(
    rect0: Rect = Rect.Zero,
    radius0Px: Float = 20f,
    rect1: Rect = Rect.Zero,
    radius1Px: Float = 20f,
    rect2: Rect = Rect.Zero,
    radius2Px: Float = 20f,
    blurRadiusPx: Float = 18f,
    refractionStrength: Float = 0.72f,
    enabled: Boolean = false,
): Modifier {
    if (!enabled) return this
    val effect = desktopLiquidGlassEffect ?: return this
    val hasAnyRect = rect0.width > 1f || rect1.width > 1f || rect2.width > 1f
    if (!hasAnyRect) return this

    val renderEffect =
        remember(rect0, radius0Px, rect1, radius1Px, rect2, radius2Px, blurRadiusPx, refractionStrength) {
            runCatching {
                val builder = RuntimeShaderBuilder(effect)
                builder.uniform("rect0", rect0.left, rect0.top, rect0.right, rect0.bottom)
                builder.uniform("radius0", radius0Px)
                builder.uniform("rect1", rect1.left, rect1.top, rect1.right, rect1.bottom)
                builder.uniform("radius1", radius1Px)
                builder.uniform("rect2", rect2.left, rect2.top, rect2.right, rect2.bottom)
                builder.uniform("radius2", radius2Px)
                builder.uniform("refraction", refractionStrength.coerceIn(0.1f, 1.5f))
                val blur = ImageFilter.makeBlur(blurRadiusPx * 0.45f, blurRadiusPx * 0.45f, FilterTileMode.CLAMP)
                ImageFilter.makeRuntimeShader(builder, "content", blur).asComposeRenderEffect()
            }.getOrNull()
        } ?: return this

    return this.graphicsLayer { this.renderEffect = renderEffect }
}

/**
 * Renders all 9 Veloce Full-Screen Visual Ambience Scenes at silky 60fps on Skia Desktop.
 */
@Composable
fun VeloceDesktopVisualSceneBackdrop(
    scene: VeloceFullscreenVisualScene,
    artworkUrl: String?,
    isPlaying: Boolean,
    themeState: VeloceThemeState,
    isPreview: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val animate = isPlaying && !Settings.shared.veloceBatterySaverEnabled
    Box(modifier = modifier) {
        VeloceBackdrop(
            artworkUrl = artworkUrl,
            isPlaying = animate,
            state = themeState,
            modifier = Modifier.fillMaxSize(),
        )
        when (scene) {
            VeloceFullscreenVisualScene.CLASSIC -> Unit

            VeloceFullscreenVisualScene.AURORA_MESH -> {
                val inf = rememberInfiniteTransition(label = "dAurora")
                val drift by inf.animateFloat(
                    initialValue = 0f,
                    targetValue = (2.0 * PI).toFloat(),
                    animationSpec = infiniteRepeatable(tween(15_000, easing = LinearEasing), RepeatMode.Restart),
                    label = "dAuroraDrift",
                )
                val t = if (animate) drift else 0.9f
                val c1 = themeState.accentColor
                val c2 = themeState.paletteColors.getOrElse(1) { Color(0xFF38BDF8) }
                val c3 = themeState.paletteColors.getOrElse(2) { Color(0xFFA855F7) }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawCircle(
                        brush = Brush.radialGradient(listOf(c1.copy(alpha = 0.42f), Color.Transparent), Offset(w * (0.28f + 0.14f * cos(t)), h * (0.30f + 0.10f * sin(t))), w * 0.65f),
                        radius = w * 0.65f,
                        center = Offset(w * (0.28f + 0.14f * cos(t)), h * (0.30f + 0.10f * sin(t))),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(listOf(c2.copy(alpha = 0.34f), Color.Transparent), Offset(w * (0.74f + 0.12f * sin(t * 1.3f)), h * (0.64f + 0.10f * cos(t))), w * 0.60f),
                        radius = w * 0.60f,
                        center = Offset(w * (0.74f + 0.12f * sin(t * 1.3f)), h * (0.64f + 0.10f * cos(t))),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(listOf(c3.copy(alpha = 0.26f), Color.Transparent), Offset(w * (0.50f + 0.16f * cos(t * 0.7f)), h * (0.82f - 0.08f * sin(t))), w * 0.55f),
                        radius = w * 0.55f,
                        center = Offset(w * (0.50f + 0.16f * cos(t * 0.7f)), h * (0.82f - 0.08f * sin(t))),
                    )
                }
            }

            VeloceFullscreenVisualScene.COSMIC_STARFIELD -> {
                val inf = rememberInfiniteTransition(label = "dStars")
                val phase by inf.animateFloat(
                    initialValue = 0f,
                    targetValue = (2.0 * PI).toFloat(),
                    animationSpec = infiniteRepeatable(tween(11_000, easing = LinearEasing), RepeatMode.Restart),
                    label = "dStarPhase",
                )
                val t = if (animate) phase else 1.2f
                val count = if (isPreview) 28 else 64
                val accent = themeState.accentColor
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(Brush.verticalGradient(listOf(Color(0x88050712), Color(0x55090E1C), Color(0x9904060D))))
                    for (i in 0 until count) {
                        val sx = (((i * 73 + 17) % 100) / 100f) * size.width
                        val sy = (((i * 41 + 29) % 100) / 100f) * size.height
                        val twinkle = (0.35f + 0.65f * ((sin(t * (1f + (i % 3)) + i) + 1f) * 0.5f))
                        val r = (if (isPreview) 1.2f else 1.8f) + (i % 3) * 0.7f
                        drawCircle(
                            color = if (i % 5 == 0) accent.copy(alpha = twinkle * 0.85f) else Color.White.copy(alpha = twinkle * 0.72f),
                            radius = r,
                            center = Offset(sx, sy),
                        )
                    }
                }
            }

            VeloceFullscreenVisualScene.CINEMATIC_GRAIN -> {
                val accent = themeState.accentColor
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.16f), Color(0x8804060A), Color(0xCC020306)),
                            center = Offset(size.width * 0.5f, size.height * 0.45f),
                            radius = maxOf(size.width, size.height) * 0.78f,
                        ),
                    )
                    val grainCount = if (isPreview) 40 else 90
                    for (i in 0 until grainCount) {
                        val gx = ((i * 97 + 19) % 100) / 100f * size.width
                        val gy = ((i * 53 + 7) % 100) / 100f * size.height
                        drawCircle(color = Color.White.copy(alpha = 0.06f), radius = 1.1f, center = Offset(gx, gy))
                    }
                }
            }

            VeloceFullscreenVisualScene.VINYL_TURNTABLE,
            VeloceFullscreenVisualScene.RETRO_CASSETTE,
            -> {
                val accent = themeState.accentColor
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.24f), Color(0x7007090F), Color(0xB804050A)),
                            center = Offset(size.width * 0.5f, size.height * 0.36f),
                            radius = maxOf(size.width, size.height) * 0.72f,
                        ),
                    )
                }
            }

            VeloceFullscreenVisualScene.LIQUID_LAVA -> {
                val inf = rememberInfiniteTransition(label = "dLava")
                val drift by inf.animateFloat(
                    initialValue = 0f,
                    targetValue = (2.0 * PI).toFloat(),
                    animationSpec = infiniteRepeatable(tween(18_000, easing = LinearEasing), RepeatMode.Restart),
                    label = "dLavaDrift",
                )
                val t = if (animate) drift else 1.4f
                val c1 = themeState.accentColor
                val c2 = themeState.paletteColors.getOrElse(1) { Color(0xFFF97316) }
                val c3 = themeState.paletteColors.getOrElse(2) { Color(0xFFEC4899) }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val blobs =
                        listOf(
                            Triple(Offset(w * (0.24f + 0.16f * sin(t)), h * (0.32f + 0.14f * cos(t * 0.8f))), w * 0.44f, c1),
                            Triple(Offset(w * (0.76f + 0.14f * cos(t * 1.1f)), h * (0.58f + 0.16f * sin(t * 0.9f))), w * 0.48f, c2),
                            Triple(Offset(w * (0.48f + 0.18f * sin(t * 0.6f + 1.5f)), h * (0.78f + 0.10f * cos(t))), w * 0.42f, c3),
                        )
                    blobs.forEach { (center, radius, color) ->
                        drawCircle(
                            brush = Brush.radialGradient(listOf(color.copy(alpha = 0.48f), color.copy(alpha = 0.14f), Color.Transparent), center, radius),
                            radius = radius,
                            center = center,
                        )
                    }
                }
            }

            VeloceFullscreenVisualScene.SOUNDWAVE_HORIZON -> {
                val inf = rememberInfiniteTransition(label = "dSoundwave")
                val phase by inf.animateFloat(
                    initialValue = 0f,
                    targetValue = (2.0 * PI).toFloat(),
                    animationSpec = infiniteRepeatable(tween(12_000, easing = LinearEasing), RepeatMode.Restart),
                    label = "dWavePhase",
                )
                val breath by inf.animateFloat(
                    initialValue = 0.72f,
                    targetValue = 1.18f,
                    animationSpec = infiniteRepeatable(tween(3_600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                    label = "dWaveBreath",
                )
                val t = if (animate) phase else 1.25f
                val pulse = if (animate) breath else 0.92f
                val accent = themeState.accentColor
                val secondary = themeState.paletteColors.getOrElse(1) { accent }
                val tertiary = themeState.paletteColors.getOrElse(2) { Color(0xFF38BDF8) }
                val steps = if (isPreview) 36 else 64

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val horizonY = h * 0.64f
                    drawRect(Brush.verticalGradient(listOf(Color(0x66050810), Color(0x33080D18), Color(0x8804060C))))
                    drawCircle(
                        brush = Brush.radialGradient(listOf(accent.copy(alpha = 0.34f * pulse.coerceAtMost(1.1f)), secondary.copy(alpha = 0.14f), Color.Transparent), Offset(w * 0.5f, horizonY), maxOf(w, h) * 0.62f),
                        radius = maxOf(w, h) * 0.62f,
                        center = Offset(w * 0.5f, horizonY),
                    )
                    data class Layer(val yF: Float, val ampF: Float, val freq: Float, val speed: Float, val off: Float, val color: Color, val fillA: Float, val sw: Float)
                    val layers =
                        listOf(
                            Layer(0.58f, 0.068f, 1.35f, 1f, 0.0f, secondary, 0.16f, if (isPreview) 1.5f else 2.0f),
                            Layer(0.63f, 0.056f, 2.05f, -1f, 1.4f, accent, 0.22f, if (isPreview) 2.0f else 2.6f),
                            Layer(0.69f, 0.044f, 2.75f, 2f, 2.8f, tertiary, 0.14f, if (isPreview) 1.4f else 1.8f),
                            Layer(0.75f, 0.032f, 1.65f, -2f, 4.1f, Color.White, 0.08f, if (isPreview) 1.1f else 1.4f),
                        )
                    layers.forEach { l ->
                        val baseY = h * l.yF
                        val amp = h * l.ampF * pulse
                        val linePath = Path()
                        val fillPath = Path()
                        for (s in 0..steps) {
                            val u = s.toFloat() / steps.toFloat()
                            val x = u * w
                            val env = sin(u * PI).toFloat().let { it * it * 0.72f + 0.28f }
                            val y =
                                baseY +
                                    (sin(u * l.freq * 2.0 * PI + t * l.speed + l.off).toFloat() + sin(u * (l.freq * 2.15f) * 2.0 * PI - t * 1.5f + l.off).toFloat() * 0.32f) *
                                    amp * env
                            if (s == 0) {
                                linePath.moveTo(x, y)
                                fillPath.moveTo(x, h)
                                fillPath.lineTo(x, y)
                            } else {
                                linePath.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                        }
                        fillPath.lineTo(w, h)
                        fillPath.close()
                        drawPath(fillPath, Brush.verticalGradient(listOf(l.color.copy(alpha = l.fillA), Color.Transparent), startY = baseY - amp, endY = h))
                        drawPath(linePath, color = l.color.copy(alpha = 0.26f), style = Stroke(width = l.sw * 4.2f, cap = StrokeCap.Round))
                        drawPath(linePath, color = lerp(l.color, Color.White, 0.38f).copy(alpha = 0.82f), style = Stroke(width = l.sw, cap = StrokeCap.Round))
                    }
                }
            }

            VeloceFullscreenVisualScene.PRISM_RAYS -> {
                val inf = rememberInfiniteTransition(label = "dRays")
                val sway by inf.animateFloat(
                    initialValue = 0f,
                    targetValue = (2.0 * PI).toFloat(),
                    animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Restart),
                    label = "dRaysSway",
                )
                val t = if (animate) sway else 0.7f
                val accent = themeState.accentColor
                val secondary = themeState.paletteColors.getOrElse(1) { Color(0xFF38BDF8) }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    for (i in 0 until 4) {
                        val xTop = w * (0.15f + i * 0.24f) + sin(t + i) * w * 0.06f
                        val ray =
                            Path().apply {
                                moveTo(xTop - w * 0.06f, 0f)
                                lineTo(xTop + w * 0.06f, 0f)
                                lineTo(xTop + w * 0.22f, h)
                                lineTo(xTop - w * 0.14f, h)
                                close()
                            }
                        val col = if (i % 2 == 0) accent else secondary
                        drawPath(ray, Brush.verticalGradient(listOf(col.copy(alpha = 0.22f), col.copy(alpha = 0.04f), Color.Transparent)))
                    }
                }
            }
        }
    }
}

/**
 * Interactive Vinyl Turntable with DJ scratch-to-scrub & hold-to-brake Easter Egg.
 */
@Composable
fun VeloceDesktopVinylTurntable(
    artworkUrl: String?,
    title: String,
    size: Dp,
    isPlaying: Boolean,
    rotationAngle: Float,
    accentColor: Color,
    currentPositionMs: Long,
    durationMs: Long,
    onPauseForScratch: () -> Unit,
    onResumeFromScratch: () -> Unit,
    onScrubPosition: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var scratchAngleOffset by remember { mutableFloatStateOf(0f) }
    var isHoldingVinyl by remember { mutableStateOf(false) }

    val gestureMod =
        Modifier.pointerInput(durationMs, isPlaying) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val cx = this.size.width / 2f
                val cy = this.size.height / 2f
                if (hypot(down.position.x - cx, down.position.y - cy) > this.size.width * 0.52f) return@awaitEachGesture
                val wasPlaying = isPlaying
                isHoldingVinyl = true
                if (wasPlaying) onPauseForScratch()
                var lastAngle = atan2(down.position.y - cy, down.position.x - cx)
                var accumPosMs = currentPositionMs
                val maxDur = durationMs.coerceAtLeast(1_000L)
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) break
                    val curAngle = atan2(change.position.y - cy, change.position.x - cx)
                    var deltaRad = curAngle - lastAngle
                    if (deltaRad > PI) deltaRad -= (2.0 * PI).toFloat()
                    if (deltaRad < -PI) deltaRad += (2.0 * PI).toFloat()
                    if (abs(deltaRad) > 0.004f) {
                        val deltaDeg = (deltaRad * 180.0 / PI).toFloat()
                        scratchAngleOffset += deltaDeg
                        accumPosMs = (accumPosMs + (deltaDeg * 65f).toLong()).coerceIn(0L, maxDur)
                        onScrubPosition(accumPosMs)
                        lastAngle = curAngle
                        change.consume()
                    }
                }
                isHoldingVinyl = false
                if (wasPlaying) onResumeFromScratch()
            }
        }

    val effectiveAngle = (if (isPlaying && !isHoldingVinyl) rotationAngle else 0f) + scratchAngleOffset
    Box(
        modifier = modifier.size(size).then(gestureMod),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFF1F2430), Color(0xFF0A0C12), Color(0xFF171B24), Color(0xFF06070B))),
                radius = r,
            )
            for (g in 1..6) {
                drawCircle(
                    color = Color.White.copy(alpha = if (g % 2 == 0) 0.07f else 0.03f),
                    radius = r * (0.48f + g * 0.08f),
                    style = Stroke(width = 1.1f),
                )
            }
            drawCircle(color = accentColor.copy(alpha = if (isHoldingVinyl) 0.72f else 0.35f), radius = r - 1f, style = Stroke(width = 2f))
        }
        AsyncImage(
            model = artworkUrl,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .size(size * 0.50f)
                    .graphicsLayer { rotationZ = effectiveAngle }
                    .clip(CircleShape)
                    .border(2.dp, accentColor.copy(alpha = 0.65f), CircleShape),
        )
        Box(
            modifier =
                Modifier
                    .size(size * 0.09f)
                    .clip(CircleShape)
                    .background(Color(0xFF0A0D14))
                    .border(1.2.dp, Color.White.copy(alpha = 0.5f), CircleShape),
        )
    }
}

/**
 * Brightened Retro Cassette View where album artwork shines vividly inside the tape label.
 */
@Composable
fun VeloceDesktopRetroCassette(
    artworkUrl: String?,
    title: String,
    width: Dp,
    height: Dp,
    isPlaying: Boolean,
    rotationAngle: Float,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .width(width)
                .height(height)
                .shadow(16.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(Color(0xE0181C26), Color(0xEB0E1017))))
                .border(1.2.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                .padding(10.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.76f)
                    .align(Alignment.TopCenter)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF10131C)),
        ) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(0.92f),
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0x14FFFFFF), Color(0x18080A10), Color(0x36080A10)))),
            )
            Canvas(
                modifier = Modifier.align(Alignment.Center).fillMaxWidth(0.74f).fillMaxHeight(0.52f),
            ) {
                val w = this.size.width
                val h = this.size.height
                drawRoundRect(color = Color(0xB8090B10), cornerRadius = CornerRadius(h / 2f, h / 2f))
                drawRoundRect(color = Color.White.copy(alpha = 0.24f), cornerRadius = CornerRadius(h / 2f, h / 2f), style = Stroke(width = 1.4f))
                val reelR = h * 0.36f
                val leftCenter = Offset(w * 0.25f, h * 0.5f)
                val rightCenter = Offset(w * 0.75f, h * 0.5f)
                drawLine(accentColor.copy(alpha = 0.55f), Offset(leftCenter.x, leftCenter.y + reelR * 0.85f), Offset(rightCenter.x, rightCenter.y + reelR * 0.85f), strokeWidth = 2.2f)
                listOf(leftCenter, rightCenter).forEach { c ->
                    drawCircle(color = Color(0xFF222633), radius = reelR * 1.18f, center = c)
                    drawCircle(color = Color(0xFFE2E8F0), radius = reelR * 0.72f, center = c, style = Stroke(width = 2.2f))
                    val spin = if (isPlaying) rotationAngle else 0f
                    rotate(degrees = spin, pivot = c) {
                        for (k in 0 until 6) {
                            val a = (k * 60.0) * PI / 180.0
                            drawLine(
                                color = accentColor,
                                start = Offset(c.x + cos(a).toFloat() * reelR * 0.25f, c.y + sin(a).toFloat() * reelR * 0.25f),
                                end = Offset(c.x + cos(a).toFloat() * reelR * 0.66f, c.y + sin(a).toFloat() * reelR * 0.66f),
                                strokeWidth = 2.4f,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 1:1 Android Tablet VeloceSeekBar (With-Thumb, Thumbless, Elastic Live Gradient, Static Reveal & subtle horizontal sheen — NO rolling white bead!).
 */
@Composable
fun VeloceDesktopSeekBar(
    progress: Float,
    accentColor: Color,
    seekBarStyle: VeloceSeekBarStyle,
    gradientMode: VeloceSeekBarGradientMode,
    shimmerEnabled: Boolean,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    thumbColor: Color = Color.White,
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    var dragFraction by remember { mutableFloatStateOf(-1f) }
    val dragging = dragFraction >= 0f
    val shown = (if (dragging) dragFraction else progress).coerceIn(0f, 1f)
    val thumbless = seekBarStyle == VeloceSeekBarStyle.THUMBLESS
    val trackHeight by animateDpAsState(
        targetValue =
            when {
                thumbless && dragging -> 9.dp
                thumbless -> 6.dp
                dragging -> 6.dp
                else -> 4.dp
            },
        label = "dSeekTrackH",
    )
    val thumbRadius by animateDpAsState(targetValue = if (dragging) 7.dp else 5.5.dp, label = "dSeekThumbR")
    val shimmerOffset by rememberInfiniteTransition(label = "dSeekShim").animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(tween(1_800, easing = LinearEasing), RepeatMode.Restart),
        label = "dSeekShimPos",
    )

    Box(
        modifier =
            modifier
                .height(26.dp)
                .onSizeChanged { widthPx = it.width.coerceAtLeast(1).toFloat() }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        onSeek((offset.x / widthPx).coerceIn(0f, 1f))
                    }
                }.pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset -> dragFraction = (offset.x / widthPx).coerceIn(0f, 1f) },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            dragFraction = (change.position.x / widthPx).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            if (dragFraction >= 0f) onSeek(dragFraction)
                            dragFraction = -1f
                        },
                        onDragCancel = { dragFraction = -1f },
                    )
                },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
            val cy = size.height / 2f
            val hPx = trackHeight.toPx()
            val top = cy - hPx / 2f
            val r = hPx / 2f
            val activeW = size.width * shown

            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f),
                topLeft = Offset(0f, top),
                size = Size(size.width, hPx),
                cornerRadius = CornerRadius(r, r),
            )
            if (activeW > 0f) {
                val endX =
                    if (gradientMode == VeloceSeekBarGradientMode.ELASTIC_LIVE) {
                        activeW.coerceAtLeast(1f)
                    } else {
                        size.width.coerceAtLeast(1f)
                    }
                val midColor = lerp(Color.White, accentColor, 0.48f)
                drawRoundRect(
                    brush =
                        Brush.horizontalGradient(
                            colors = listOf(Color.White, midColor, accentColor),
                            startX = 0f,
                            endX = endX,
                        ),
                    topLeft = Offset(0f, top),
                    size = Size(activeW, hPx),
                    cornerRadius = CornerRadius(r, r),
                )
                if (shimmerEnabled && !Settings.shared.veloceBatterySaverEnabled && activeW > 12f) {
                    val centerX = shimmerOffset * activeW
                    val span = (activeW * 0.35f).coerceAtLeast(24f)
                    drawRoundRect(
                        brush =
                            Brush.horizontalGradient(
                                colors =
                                    listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.32f),
                                        Color.Transparent,
                                    ),
                                startX = centerX - span,
                                endX = centerX + span,
                            ),
                        topLeft = Offset(0f, top),
                        size = Size(activeW, hPx),
                        cornerRadius = CornerRadius(r, r),
                    )
                }
            }
            if (!thumbless) {
                drawCircle(
                    color = thumbColor,
                    radius = thumbRadius.toPx(),
                    center = Offset(activeW.coerceIn(thumbRadius.toPx(), (size.width - thumbRadius.toPx()).coerceAtLeast(thumbRadius.toPx())), cy),
                )
            }
        }
    }
}

private val LYRIC_META_REGEX =
    Regex(
        """^\s*(written by|produced by|composed by|lyrics by|feat\.?|ft\.?|songwriters?:|作词|作曲|编曲|词：|曲：)\b.*$""",
        RegexOption.IGNORE_CASE,
    )

/**
 * Cleans credit/metadata header lines and prepares lyrics entries for display.
 */
fun cleanDesktopLyricsEntries(entries: List<LyricsEntry>): List<LyricsEntry> =
    entries.filter { entry ->
        val txt = entry.text.trim()
        txt.isNotEmpty() && !LYRIC_META_REGEX.matches(txt)
    }

/**
 * Smooth 60fps interpolated playback clock for fluid word-by-word karaoke on Desktop.
 */
@Composable
fun rememberDesktopSmoothPositionMs(
    reportedPositionMs: Long,
    isPlaying: Boolean,
): Long {
    val batterySaver = Settings.shared.veloceBatterySaverEnabled
    var smoothMs by remember { mutableLongStateOf(reportedPositionMs) }
    var anchorPos by remember { mutableLongStateOf(reportedPositionMs) }
    var anchorWall by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(reportedPositionMs, isPlaying) {
        val now = System.currentTimeMillis()
        val predicted = anchorPos + (now - anchorWall)
        if (!isPlaying || abs(predicted - reportedPositionMs) > 160L || reportedPositionMs < anchorPos - 80L) {
            smoothMs = reportedPositionMs
        }
        anchorPos = reportedPositionMs
        anchorWall = now
    }

    LaunchedEffect(isPlaying, batterySaver) {
        if (!isPlaying) return@LaunchedEffect
        if (batterySaver) {
            while (true) {
                delay(64L)
                val next = anchorPos + (System.currentTimeMillis() - anchorWall).coerceIn(0L, 1_500L)
                smoothMs = if (next < smoothMs - 200L) next else maxOf(smoothMs, next)
            }
        } else {
            while (true) {
                withFrameNanos {
                    val next = anchorPos + (System.currentTimeMillis() - anchorWall).coerceIn(0L, 1_500L)
                    smoothMs = if (next < smoothMs - 200L) next else maxOf(smoothMs, next)
                }
            }
        }
    }
    return smoothMs
}

/**
 * Synced Lyrics & Calm Word-by-Word Karaoke view for Veloce Desktop (always crisp white on dark stages).
 */
@Composable
fun VeloceDesktopLyricsView(
    entries: List<LyricsEntry>,
    isLoading: Boolean,
    positionMs: Long,
    isPlaying: Boolean,
    themeState: VeloceThemeState,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = Settings.shared
    val cleaned = remember(entries) { cleanDesktopLyricsEntries(entries) }
    val smoothPos = rememberDesktopSmoothPositionMs(positionMs, isPlaying)
    val isSynced = remember(cleaned) { cleaned.any { it.time > 0L } }
    val activeIdx =
        remember(cleaned, smoothPos, isSynced) {
            if (!isSynced) -1 else cleaned.indexOfLast { it.time <= smoothPos }
        }
    val listState = rememberLazyListState()
    val alignCenter = settings.veloceFullscreenLyricsAlign == VeloceFullscreenLyricsAlign.CENTER
    val fontScale = settings.veloceFullscreenFontScale.coerceIn(0.75f, 1.45f)
    val textAnim = settings.veloceFullscreenTextAnim
    val glowIntensity = settings.veloceFullscreenGlowIntensity.coerceIn(0f, 1f)
    val inactiveAlpha = settings.veloceFullscreenInactiveAlpha.coerceIn(0.16f, 0.75f)
    val depthBlur = settings.veloceFullscreenDepthBlur && !settings.veloceBatterySaverEnabled
    val fontFamily =
        when (settings.veloceLyricsFontStyle) {
            VeloceLyricsFontStyle.MODERN -> FontFamily.SansSerif
            VeloceLyricsFontStyle.EDITORIAL_SERIF -> FontFamily.Serif
            VeloceLyricsFontStyle.BOLD_DISPLAY -> FontFamily.SansSerif
        }
    val baseWeight =
        if (settings.veloceLyricsFontStyle == VeloceLyricsFontStyle.BOLD_DISPLAY) FontWeight.Black else FontWeight.ExtraBold

    LaunchedEffect(activeIdx) {
        if (activeIdx >= 0 && activeIdx < cleaned.size) {
            listState.animateScrollToItem((activeIdx - 2).coerceAtLeast(0))
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            isLoading -> CircularProgressIndicator(color = themeState.accentColor, modifier = Modifier.size(28.dp))
            cleaned.isEmpty() -> {
                Text(
                    text = stringResource(Res.string.veloce_no_lyrics),
                    color = Color.White.copy(alpha = 0.60f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 48.dp),
                    verticalArrangement = Arrangement.spacedBy((14f * fontScale).dp),
                ) {
                    itemsIndexed(cleaned, key = { idx, e -> "${idx}_${e.time}" }) { idx, entry ->
                        val isActive = isSynced && idx == activeIdx
                        val nextTime = cleaned.getOrNull(idx + 1)?.time ?: (entry.time + 3_500L)
                        val lineDuration = (nextTime - entry.time).coerceIn(900L, 9_000L)
                        val distance = if (activeIdx >= 0) abs(idx - activeIdx) else 0
                        val alpha by animateFloatAsState(
                            targetValue = if (!isSynced) 0.90f else if (isActive) 1f else inactiveAlpha,
                            animationSpec = tween(220),
                            label = "dLyricAlpha",
                        )
                        val scale by animateFloatAsState(
                            targetValue = if (isActive && textAnim == VeloceFullscreenTextAnim.SCALE_POP) 1.05f else 1f,
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f),
                            label = "dLyricScale",
                        )
                        val blurDp = if (depthBlur && isSynced && !isActive && distance >= 2) (distance.coerceAtMost(3) * 1.1f).dp else 0.dp
                        val interaction = remember { MutableInteractionSource() }

                        if (isActive && textAnim == VeloceFullscreenTextAnim.KARAOKE_GLOW && !settings.veloceBatterySaverEnabled) {
                            val words = remember(entry.text) { entry.text.split(Regex("\\s+")).filter { it.isNotBlank() } }
                            val progress = ((smoothPos - entry.time).toFloat() / lineDuration.toFloat()).coerceIn(0f, 1f)
                            val weightedEnds =
                                remember(words) {
                                    val weights = words.map { it.length.coerceAtLeast(2).toFloat() }
                                    val total = weights.sum().coerceAtLeast(1f)
                                    var acc = 0f
                                    weights.map { w ->
                                        val start = acc / total
                                        acc += w
                                        start to (acc / total)
                                    }
                                }
                            FlowRow(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable(interactionSource = interaction, indication = null) { onSeekTo(entry.time) },
                                horizontalArrangement = Arrangement.spacedBy(6.dp, if (alignCenter) Alignment.CenterHorizontally else Alignment.Start),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                words.forEachIndexed { wIdx, word ->
                                    val (wStart, wEnd) = weightedEnds.getOrElse(wIdx) { 0f to 1f }
                                    val wProg = ((progress - wStart) / (wEnd - wStart).coerceAtLeast(0.01f)).coerceIn(0f, 1f)
                                    val wordColor = lerp(Color.White.copy(alpha = 0.36f), Color.White, wProg)
                                    val glowAlpha = if (wProg in 0.05f..0.98f) glowIntensity * 0.60f else 0f
                                    Text(
                                        text = word,
                                        style =
                                            TextStyle(
                                                fontFamily = fontFamily,
                                                fontSize = (22f * fontScale).sp,
                                                lineHeight = (30f * fontScale).sp,
                                                fontWeight = baseWeight,
                                                color = wordColor,
                                                shadow =
                                                    if (glowAlpha > 0.02f) {
                                                        Shadow(color = themeState.accentColor.copy(alpha = glowAlpha), blurRadius = 9f)
                                                    } else {
                                                        null
                                                    },
                                            ),
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = entry.text,
                                textAlign = if (alignCenter) TextAlign.Center else TextAlign.Start,
                                style =
                                    TextStyle(
                                        fontFamily = fontFamily,
                                        fontSize = ((if (isActive) 22f else 17.5f) * fontScale).sp,
                                        lineHeight = ((if (isActive) 30f else 25f) * fontScale).sp,
                                        fontWeight = if (isActive) baseWeight else FontWeight.SemiBold,
                                        color = Color.White.copy(alpha = alpha),
                                    ),
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                        }.then(if (blurDp > 0.dp) Modifier.blur(blurDp) else Modifier)
                                        .clickable(interactionSource = interaction, indication = null) {
                                            if (isSynced) onSeekTo(entry.time)
                                        },
                            )
                        }
                    }
                }
            }
        }
    }
}
