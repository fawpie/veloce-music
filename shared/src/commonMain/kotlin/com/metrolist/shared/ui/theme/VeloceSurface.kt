package com.metrolist.shared.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import com.metrolist.shared.settings.Settings
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun buildGlassLightingBrushes(
    mode: VeloceGlassLightMode,
    size: Size,
    alpha: Float,
    accent: Color,
): List<Brush> {
    val w = size.width.coerceAtLeast(1f)
    val h = size.height.coerceAtLeast(1f)
    val maxDim = maxOf(w, h)
    return when (mode) {
        VeloceGlassLightMode.BALANCED ->
            listOf(
                Brush.verticalGradient(
                    colors =
                        listOf(
                            Color.White.copy(alpha = alpha * 0.44f),
                            accent.copy(alpha = alpha * 0.22f),
                            Color.White.copy(alpha = alpha * 0.16f),
                        ),
                    startY = 0f,
                    endY = h,
                ),
            )

        VeloceGlassLightMode.LEFT_SHINE ->
            listOf(
                Brush.radialGradient(
                    colors =
                        listOf(
                            Color.White.copy(alpha = alpha),
                            accent.copy(alpha = alpha * 0.6f),
                            Color.Transparent,
                        ),
                    center = Offset(w * 0.18f, 0f),
                    radius = maxDim * 0.85f,
                ),
            )

        VeloceGlassLightMode.TOP_GLOW ->
            listOf(
                Brush.radialGradient(
                    colors =
                        listOf(
                            Color.White.copy(alpha = alpha * 0.92f),
                            accent.copy(alpha = alpha * 0.45f),
                            Color.Transparent,
                        ),
                    center = Offset(w * 0.5f, 0f),
                    radius = maxDim * 0.78f,
                ),
            )

        VeloceGlassLightMode.CENTER_SPOT ->
            listOf(
                Brush.radialGradient(
                    colors =
                        listOf(
                            Color.White.copy(alpha = alpha * 0.80f),
                            accent.copy(alpha = alpha * 0.42f),
                            Color.Transparent,
                        ),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = maxDim * 0.72f,
                ),
            )

        VeloceGlassLightMode.DUAL_RIM ->
            listOf(
                Brush.radialGradient(
                    colors =
                        listOf(
                            Color.White.copy(alpha = alpha * 0.75f),
                            accent.copy(alpha = alpha * 0.35f),
                            Color.Transparent,
                        ),
                    center = Offset(0f, h * 0.5f),
                    radius = maxDim * 0.58f,
                ),
                Brush.radialGradient(
                    colors =
                        listOf(
                            Color.White.copy(alpha = alpha * 0.75f),
                            accent.copy(alpha = alpha * 0.35f),
                            Color.Transparent,
                        ),
                    center = Offset(w, h * 0.5f),
                    radius = maxDim * 0.58f,
                ),
            )
    }
}

fun Modifier.veloceSurface(
    shape: Shape,
    elevated: Boolean = false,
    state: VeloceThemeState? = null,
): Modifier =
    composed {
        val resolved = state ?: LocalVeloceThemeState.current
        val card = resolved.cardColor
        val bg = resolved.backgroundColor
        val accent = resolved.accentColor
        val opacity = resolved.glassOpacity
        val tint = resolved.surfaceTintIntensity
        val refraction = resolved.glassRefraction

        fun Modifier.applyVeloceOutline(defaultAlphaScale: Float = 1f): Modifier {
            if (!resolved.outlineEnabled || resolved.outlineOpacity <= 0.01f) return this
            val alpha = (resolved.outlineOpacity * defaultAlphaScale).coerceIn(0.04f, 0.92f)
            val width = resolved.outlineWidthDp.dp
            return when (resolved.outlineStyle) {
                VeloceOutlineStyle.ACCENT -> border(width, accent.copy(alpha = alpha), shape)
                VeloceOutlineStyle.GLASS_WHITE -> border(width, Color.White.copy(alpha = alpha), shape)
                VeloceOutlineStyle.GRADIENT ->
                    border(
                        width = width,
                        brush =
                            Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = alpha),
                                    accent.copy(alpha = alpha * 0.85f),
                                    Color.White.copy(alpha = alpha * 0.22f),
                                    accent.copy(alpha = alpha * 0.70f),
                                ),
                            ),
                        shape = shape,
                    )
            }
        }

        when (resolved.surfaceStyle) {
            VeloceSurfaceStyle.SOLID_SPOTIFY -> {
                val fill = if (elevated) lerp(card, Color.White, 0.04f) else card
                this
                    .clip(shape)
                    .background(fill, shape)
                    .applyVeloceOutline(defaultAlphaScale = 0.28f)
            }

            VeloceSurfaceStyle.AMOLED_EDGE -> {
                val fill = if (elevated) Color(0xFF0A0A0D) else Color(0xFF050507)
                this
                    .clip(shape)
                    .background(lerp(fill, accent, tint * 0.06f), shape)
                    .applyVeloceOutline(defaultAlphaScale = if (elevated) 1.0f else 0.75f)
            }

            VeloceSurfaceStyle.VELVET_MATTE -> {
                val topColor = lerp(card, accent, 0.08f + tint * 0.16f)
                val bottomColor = lerp(card, bg, 0.35f)
                this
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                if (elevated) lerp(topColor, Color.White, 0.04f) else topColor,
                                bottomColor,
                            ),
                        ),
                        shape,
                    ).applyVeloceOutline(defaultAlphaScale = 0.42f)
            }

            VeloceSurfaceStyle.BRUSHED_TITANIUM -> {
                val baseMetal = lerp(Color(0xFF1A1E26), accent, tint * 0.10f)
                val highlightMetal = lerp(baseMetal, Color(0xFFE2E8F0), if (elevated) 0.16f else 0.10f)
                this
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(highlightMetal, baseMetal, lerp(baseMetal, Color.Black, 0.22f), highlightMetal.copy(alpha = 0.92f)),
                        ),
                        shape,
                    ).border(
                        width = 0.9.dp,
                        brush =
                            Brush.linearGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.32f),
                                    Color.White.copy(alpha = 0.08f),
                                    accent.copy(alpha = 0.26f),
                                ),
                            ),
                        shape = shape,
                    ).applyVeloceOutline(defaultAlphaScale = 0.55f)
            }

            VeloceSurfaceStyle.SOFT_CLAY -> {
                val clayBase = lerp(card, accent, tint * 0.12f)
                val clayTop = lerp(clayBase, Color.White, if (elevated) 0.11f else 0.07f)
                val clayBottom = lerp(clayBase, Color.Black, 0.34f)
                this
                    .clip(shape)
                    .background(
                        Brush.linearGradient(listOf(clayTop, clayBase, clayBottom)),
                        shape,
                    ).border(
                        width = 1.2.dp,
                        brush =
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.22f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.46f),
                                ),
                            ),
                        shape = shape,
                    ).applyVeloceOutline(defaultAlphaScale = 0.48f)
            }

            VeloceSurfaceStyle.FROSTED_GLASS -> {
                val fillAlpha = if (elevated) (opacity + 0.12f).coerceAtMost(0.90f) else opacity
                val tintedCard = lerp(card, accent, tint * 0.14f)
                this
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    tintedCard.copy(alpha = fillAlpha),
                                    lerp(tintedCard, bg, 0.25f).copy(alpha = (fillAlpha * 0.85f).coerceAtLeast(0.16f)),
                                ),
                        ),
                        shape,
                    ).applyVeloceOutline(defaultAlphaScale = 0.65f)
            }

            VeloceSurfaceStyle.ACRYLIC -> {
                val fillAlpha = if (elevated) (opacity + 0.10f).coerceAtMost(0.88f) else opacity
                val tintMix = 0.04f + tint * 0.24f
                this
                    .clip(shape)
                    .background(lerp(card, accent, tintMix).copy(alpha = fillAlpha), shape)
                    .applyVeloceOutline(defaultAlphaScale = 0.85f)
            }

            VeloceSurfaceStyle.LIQUID_GLASS -> {
                val fillAlpha = (opacity * if (elevated) 0.86f else 0.78f).coerceIn(0.16f, 0.80f)
                val sheenAlpha = 0.06f + tint * 0.14f
                this
                    .clip(shape)
                    .background(
                        lerp(card, Color.White, 0.06f).copy(alpha = fillAlpha),
                        shape,
                    ).drawWithCache {
                        val brushes = buildGlassLightingBrushes(resolved.glassLightMode, size, sheenAlpha, accent)
                        onDrawWithContent {
                            brushes.forEach { drawRect(it) }
                            drawContent()
                        }
                    }.applyVeloceOutline(defaultAlphaScale = 0.95f)
            }

            VeloceSurfaceStyle.REAL_LIQUID_GLASS -> {
                val fillAlpha = (opacity * if (elevated) 0.72f else 0.62f).coerceIn(0.14f, 0.72f)
                val lensAlpha = 0.10f + refraction * 0.18f
                this
                    .clip(shape)
                    .background(
                        lerp(card, Color.White, 0.08f + tint * 0.06f).copy(alpha = fillAlpha),
                        shape,
                    ).drawWithCache {
                        val brushes = buildGlassLightingBrushes(resolved.glassLightMode, size, lensAlpha, accent)
                        onDrawWithContent {
                            brushes.forEach { drawRect(it) }
                            drawContent()
                        }
                    }.applyVeloceOutline(defaultAlphaScale = 1.15f)
            }

            VeloceSurfaceStyle.PRISM_GLASS -> {
                val fillAlpha = (opacity * if (elevated) 0.76f else 0.66f).coerceIn(0.16f, 0.74f)
                val sheenAlpha = 0.11f + tint * 0.16f
                val prismA = lerp(accent, Color(0xFF38BDF8), 0.42f)
                val prismB = lerp(accent, Color(0xFFF472B6), 0.42f)
                this
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                lerp(card, prismA, 0.16f).copy(alpha = fillAlpha),
                                lerp(card, Color.White, 0.06f).copy(alpha = fillAlpha * 0.88f),
                                lerp(card, prismB, 0.16f).copy(alpha = fillAlpha),
                            ),
                        ),
                        shape,
                    ).drawWithCache {
                        val brushes = buildGlassLightingBrushes(resolved.glassLightMode, size, sheenAlpha, accent)
                        onDrawWithContent {
                            brushes.forEach { drawRect(it) }
                            drawContent()
                        }
                    }.border(
                        width = 1.1.dp,
                        brush =
                            Brush.linearGradient(
                                listOf(
                                    prismA.copy(alpha = 0.55f),
                                    Color.White.copy(alpha = 0.35f),
                                    prismB.copy(alpha = 0.55f),
                                ),
                            ),
                        shape = shape,
                    ).applyVeloceOutline(defaultAlphaScale = 0.90f)
            }
        }
    }

@Composable
fun VeloceBackdrop(
    artworkUrl: String?,
    @Suppress("UNUSED_PARAMETER") isPlaying: Boolean = false,
    modifier: Modifier = Modifier,
    state: VeloceThemeState = LocalVeloceThemeState.current,
) {
    val baseBg = state.backgroundColor
    val accent = state.accentColor
    val batterySaver = Settings.shared.veloceBatterySaverEnabled

    if (batterySaver && (state.autoThemeStyle == VeloceAutoThemeStyle.FIREFLY || state.autoThemeStyle == VeloceAutoThemeStyle.FULL_BLUR_BACKDROP)) {
        Box(
            modifier =
                modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops =
                                arrayOf(
                                    0.0f to lerp(baseBg, accent, 0.28f),
                                    0.45f to lerp(baseBg, accent, 0.10f),
                                    1.0f to baseBg,
                                ),
                        ),
                    ),
        )
        return
    }

    when (state.autoThemeStyle) {
        VeloceAutoThemeStyle.FIREFLY -> {
            VeloceFireflyBackdrop(
                isPlaying = isPlaying,
                state = state,
                modifier = modifier,
            )
            return
        }

        VeloceAutoThemeStyle.FULL_BLUR_BACKDROP if !artworkUrl.isNullOrBlank() -> {
            val context = LocalPlatformContext.current
            Box(modifier = modifier.fillMaxSize().background(baseBg)) {
                AsyncImage(
                    model =
                        ImageRequest
                            .Builder(context)
                            .data(artworkUrl)
                            .size(256, 256)
                            .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().blur(state.fullCoverBlurDp.dp),
                )
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.45f),
                                        Color.Black.copy(alpha = 0.82f),
                                    ),
                                ),
                            ),
                )
            }
            return
        }

        VeloceAutoThemeStyle.RICH_GRADIENT,
        VeloceAutoThemeStyle.FULL_BLUR_BACKDROP -> {
            Box(
                modifier =
                    modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops =
                                    arrayOf(
                                        0.0f to lerp(baseBg, accent, 0.36f),
                                        0.45f to lerp(baseBg, accent, 0.14f),
                                        1.0f to baseBg,
                                    ),
                            ),
                        ),
            )
            return
        }

        VeloceAutoThemeStyle.SUBTLE_TINT -> {
            Box(
                modifier =
                    modifier
                        .fillMaxSize()
                        .background(lerp(baseBg, accent, 0.08f)),
            )
            return
        }

        VeloceAutoThemeStyle.AMBIENT_GLOW -> Unit
    }

    val orbStrength =
        when (state.surfaceStyle) {
            VeloceSurfaceStyle.REAL_LIQUID_GLASS -> 0.36f
            VeloceSurfaceStyle.LIQUID_GLASS -> 0.30f
            VeloceSurfaceStyle.ACRYLIC -> 0.24f
            VeloceSurfaceStyle.FROSTED_GLASS -> 0.20f
            else -> 0.18f
        }
    val secondaryOrb = state.paletteColors.getOrNull(1) ?: harmoniousGlowColor(accent, 22f, 0.08f)

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(baseBg)
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val orb1 =
                        Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = orbStrength), Color.Transparent),
                            center = Offset(w * 0.22f, h * 0.14f),
                            radius = maxOf(w, h) * 0.68f,
                        )
                    val orb2 =
                        Brush.radialGradient(
                            colors = listOf(secondaryOrb.copy(alpha = orbStrength * 0.75f), Color.Transparent),
                            center = Offset(w * 0.82f, h * 0.68f),
                            radius = maxOf(w, h) * 0.62f,
                        )
                    onDrawBehind {
                        drawRect(orb1)
                        drawRect(orb2)
                    }
                },
    )
}

@Composable
private fun VeloceFireflyBackdrop(
    isPlaying: Boolean,
    state: VeloceThemeState,
    modifier: Modifier = Modifier,
) {
    val dominant =
        if (state.colorSource == VeloceColorSource.ALBUM_ART_AUTO && state.paletteColors.isNotEmpty()) {
            state.paletteColors[0]
        } else {
            state.accentColor
        }
    val secondary =
        if (state.colorSource == VeloceColorSource.ALBUM_ART_AUTO && state.paletteColors.size > 1) {
            state.paletteColors[1]
        } else {
            harmoniousGlowColor(dominant, 22f, 0.06f)
        }
    val rareColor =
        if (state.colorSource == VeloceColorSource.ALBUM_ART_AUTO && state.paletteColors.size > 2) {
            state.paletteColors[2]
        } else {
            harmoniousGlowColor(dominant, -18f, 0.12f)
        }
    val sparkleColor = harmoniousGlowColor(secondary, 14f, 0.18f)

    val bass by VeloceAudioEnergy.bass.collectAsState()
    val mid by VeloceAudioEnergy.mid.collectAsState()
    val treble by VeloceAudioEnergy.treble.collectAsState()

    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying, state.fireflySpeed, state.fireflyAudioReactive) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val speed =
                        when {
                            state.fireflyAudioReactive && isPlaying ->
                                0.38f + VeloceAudioEnergy.bass.value * 1.35f + VeloceAudioEnergy.treble.value * 1.15f
                            isPlaying -> state.fireflySpeed
                            else -> state.fireflySpeed * 0.22f
                        }
                    phase += dt * speed
                }
                lastNanos = now
            }
        }
    }

    val topWash = lerp(state.backgroundColor, dominant, 0.34f)
    val midWash = lerp(state.backgroundColor, secondary, 0.22f)

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops =
                            arrayOf(
                                0.0f to topWash,
                                0.55f to midWash,
                                1.0f to state.backgroundColor,
                            ),
                    ),
                ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val baseScale = state.fireflyGlowSize
            val bassBoost = if (state.fireflyAudioReactive && isPlaying) 1f + bass * 0.55f else 1f
            val trebleBoost = if (state.fireflyAudioReactive && isPlaying) 1f + treble * 0.48f else 1f
            val midBoost = if (state.fireflyAudioReactive && isPlaying) 1f + mid * 0.35f else 1f

            val orbConfigs =
                if (state.fireflyDistribution == VeloceFireflyDistribution.MIXED) {
                    listOf(
                        Triple(dominant, 0.22f to 0.20f, 0.42f * baseScale * bassBoost),
                        Triple(sparkleColor, 0.78f to 0.22f, 0.34f * baseScale * trebleBoost),
                        Triple(secondary, 0.28f to 0.48f, 0.38f * baseScale * midBoost),
                        Triple(rareColor, 0.74f to 0.50f, 0.36f * baseScale * bassBoost),
                        Triple(sparkleColor, 0.20f to 0.76f, 0.32f * baseScale * trebleBoost),
                        Triple(dominant, 0.76f to 0.78f, 0.36f * baseScale * bassBoost),
                        Triple(secondary, 0.50f to 0.34f, 0.34f * baseScale * midBoost),
                        Triple(rareColor, 0.48f to 0.84f, 0.32f * baseScale * trebleBoost),
                    )
                } else {
                    listOf(
                        Triple(dominant, 0.24f to 0.18f, 0.42f * baseScale * bassBoost),
                        Triple(secondary, 0.78f to 0.26f, 0.38f * baseScale * bassBoost),
                        Triple(rareColor, 0.50f to 0.42f, 0.36f * baseScale * midBoost),
                        Triple(dominant, 0.26f to 0.52f, 0.34f * baseScale * midBoost),
                        Triple(sparkleColor, 0.72f to 0.72f, 0.33f * baseScale * trebleBoost),
                        Triple(sparkleColor, 0.18f to 0.78f, 0.32f * baseScale * trebleBoost),
                        Triple(rareColor, 0.84f to 0.16f, 0.34f * baseScale * bassBoost),
                        Triple(sparkleColor, 0.48f to 0.86f, 0.31f * baseScale * trebleBoost),
                    )
                }

            orbConfigs.forEachIndexed { idx, (orbColor, anchor, radiusFrac) ->
                val f1 = 0.7f + idx * 0.19f
                val f2 = 0.5f + idx * 0.23f
                val dx = sin(phase * f1 + idx * 1.3f) * w * 0.14f
                val dy = cos(phase * f2 + idx * 0.9f) * h * 0.11f
                val cx = (w * anchor.first + dx).coerceIn(-w * 0.15f, w * 1.15f)
                val cy = (h * anchor.second + dy).coerceIn(-h * 0.15f, h * 1.15f)
                val r = maxOf(w, h) * radiusFrac
                val alpha =
                    (
                        0.24f +
                            0.10f * sin(phase * 1.4f + idx * 0.8f) +
                            if (state.fireflyAudioReactive && isPlaying) (bass * 0.20f + treble * 0.16f) else 0f
                    ).coerceIn(0.12f, 0.58f)

                drawCircle(
                    brush =
                        Brush.radialGradient(
                            colorStops =
                                arrayOf(
                                    0.0f to orbColor.copy(alpha = alpha * 0.85f),
                                    0.24f to orbColor.copy(alpha = alpha * 0.62f),
                                    0.52f to orbColor.copy(alpha = alpha * 0.24f),
                                    0.78f to orbColor.copy(alpha = alpha * 0.06f),
                                    1.0f to Color.Transparent,
                                ),
                            center = Offset(cx, cy),
                            radius = r,
                        ),
                    radius = r,
                    center = Offset(cx, cy),
                )
            }
        }
    }
}
