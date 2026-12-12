package com.metrolist.shared.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.metrolist.shared.settings.Settings

enum class VeloceColorSource {
    PRESET,
    CUSTOM,
    ALBUM_ART_AUTO,
}

enum class VeloceThemePreset(
    val bgHex: Long,
    val cardHex: Long,
    val accentHex: Long,
    val secondaryTextHex: Long,
) {
    GOK_TURKUAZI(0xFF090C10L, 0xFF141A22L, 0xFF2DD4BFL, 0xFF94A3B8L),
    OBSIDYEN_KEHRIBAR(0xFF0B0B0DL, 0xFF17161AL, 0xFFF59E0BL, 0xFFA1A1AAL),
    KLASIK_ZUMRUT(0xFF0E0E10L, 0xFF18181BL, 0xFF1ED760L, 0xFFA1A1AAL),
    YAKUT_GECE(0xFF0A0A0CL, 0xFF16161AL, 0xFFFF2E54L, 0xFF9CA3AFL),
    SAF_AMOLED(0xFF000000L, 0xFF121214L, 0xFFF8FAFCL, 0xFFA1A1AAL),
    GECE_LAVANTA(0xFF0A0812L, 0xFF161324L, 0xFFC084FCL, 0xFFA59EC2L),
    BAKIR_GUN_BATIMI(0xFF100A08L, 0xFF1E1512L, 0xFFFB923CL, 0xFFB8A296L),
    KUZEY_BUZU(0xFF070C12L, 0xFF121C28L, 0xFF38BDF8L, 0xFF94ADC4L),
    SIBER_PEMBE(0xFF0E0810L, 0xFF1B1220L, 0xFFF472B6L, 0xFFB59AB0L),
    DERIN_OKYANUS(0xFF060E12L, 0xFF0F1E26L, 0xFF22D3EEL, 0xFF88B0BFL),
}

enum class VeloceAutoThemeStyle {
    SUBTLE_TINT,
    RICH_GRADIENT,
    AMBIENT_GLOW,
    FULL_BLUR_BACKDROP,
    FIREFLY,
}

enum class VeloceSurfaceStyle {
    SOLID_SPOTIFY,
    AMOLED_EDGE,
    VELVET_MATTE,
    BRUSHED_TITANIUM,
    SOFT_CLAY,
    FROSTED_GLASS,
    ACRYLIC,
    LIQUID_GLASS,
    REAL_LIQUID_GLASS,
    PRISM_GLASS,
}

enum class VelocePlayerLikeStyle {
    SPOTIFY_HEART,
    YTMUSIC_PILLS,
}

enum class VeloceNavBarStyle {
    DOCKED,
    FLOATING,
}

enum class VeloceSeekBarStyle {
    WITH_THUMB,
    THUMBLESS,
}

enum class VeloceFireflyDistribution {
    MIXED,
    ZONED,
}

enum class VeloceOutlineStyle {
    ACCENT,
    GLASS_WHITE,
    GRADIENT,
}

enum class VeloceGlassLightMode {
    BALANCED,
    LEFT_SHINE,
    TOP_GLOW,
    CENTER_SPOT,
    DUAL_RIM,
}

enum class VeloceSeekBarGradientMode {
    ELASTIC_LIVE,
    STATIC_REVEAL,
}

enum class VelocePlayerSwipeUpAction {
    QUEUE,
    LYRICS,
    OFF,
}

enum class VeloceMixMode {
    OFF,
    SMOOTH,
    DJ_CLUB,
    RADIO_QUICK,
    V_DIP,
    CINEMATIC,
    CUSTOM,
}

enum class VeloceCrossfadeCurve {
    S_CURVE,
    EQUAL_POWER,
    LINEAR,
    V_DIP,
    EXPONENTIAL,
}

enum class VeloceGenreGlobeStyle {
    WORLD_ATLAS,
    GALAXY,
}

enum class VeloceLayoutModeOverride {
    AUTO,
    PHONE,
    TABLET,
}

enum class VeloceColorVibrancy {
    PASTEL,
    BALANCED,
    VIVID,
}

enum class VeloceCornerStyle(
    val cardDp: Float,
    val panelDp: Float,
) {
    SHARP(8f, 12f),
    BALANCED(14f, 20f),
    SOFT(22f, 28f),
}

enum class VeloceLyricsFontStyle {
    MODERN,
    EDITORIAL_SERIF,
    BOLD_DISPLAY,
}

enum class VeloceFullscreenVisualScene {
    CLASSIC,
    AURORA_MESH,
    COSMIC_STARFIELD,
    CINEMATIC_GRAIN,
    VINYL_TURNTABLE,
    RETRO_CASSETTE,
    LIQUID_LAVA,
    SOUNDWAVE_HORIZON,
    PRISM_RAYS,
}

enum class VeloceVideoColorSamplingMode {
    BALANCED,
    FAST_REACTIVE,
}

enum class VeloceVideoColorMemoryMode {
    SLIDING_WINDOW,
    CUMULATIVE,
}

enum class VeloceVideoColorScope {
    BACKDROP_ONLY,
    FULL_PLAYER,
}

enum class VeloceVideoColorEngineMode {
    YOUTUBE_AMBIENT,
    EXPERIMENTAL_HUE_FAMILIES,
}

enum class VeloceFullscreenPreset {
    CINEMATIC,
    STUDIO_SPLIT,
    POSTER,
    MINIMAL_TYPO,
    VINYL_STAGE,
    SPOTLIGHT,
}

enum class VeloceFullscreenCoverPlacement {
    TOP,
    LEFT,
    BACKGROUND,
    HIDDEN,
}

enum class VeloceFullscreenLyricsAlign {
    CENTER,
    START,
}

enum class VeloceFullscreenTextAnim {
    SCALE_POP,
    FLUID_SLIDE,
    KARAOKE_GLOW,
    SOFT_FADE,
}

enum class VeloceFullscreenControlsAlign {
    LEFT,
    CENTER,
    RIGHT,
}

enum class VeloceFullscreenControlsOrientation {
    HORIZONTAL,
    VERTICAL,
}

@Immutable
data class VeloceThemeState(
    val colorSource: VeloceColorSource = VeloceColorSource.PRESET,
    val preset: VeloceThemePreset = VeloceThemePreset.GOK_TURKUAZI,
    val accentColor: Color = Color(0xFF2DD4BFL),
    val onAccentColor: Color = Color(0xFF090C10L),
    val backgroundColor: Color = Color(0xFF090C10L),
    val cardColor: Color = Color(0xFF141A22L),
    val secondaryTextColor: Color = Color(0xFF94A3B8L),
    val paletteColors: List<Color> = emptyList(),
    val autoThemeStyle: VeloceAutoThemeStyle = VeloceAutoThemeStyle.AMBIENT_GLOW,
    val surfaceStyle: VeloceSurfaceStyle = VeloceSurfaceStyle.LIQUID_GLASS,
    val blurRadiusDp: Float = 20f,
    val fullCoverBlurDp: Float = 32f,
    val glassOpacity: Float = 0.48f,
    val surfaceTintIntensity: Float = 0.35f,
    val glassRefraction: Float = 0.65f,
    val glassLightMode: VeloceGlassLightMode = VeloceGlassLightMode.BALANCED,
    val fireflySpeed: Float = 0.55f,
    val fireflyGlowSize: Float = 0.65f,
    val fireflyAudioReactive: Boolean = false,
    val fireflyDistribution: VeloceFireflyDistribution = VeloceFireflyDistribution.MIXED,
    val navBarStyle: VeloceNavBarStyle = VeloceNavBarStyle.DOCKED,
    val seekBarStyle: VeloceSeekBarStyle = VeloceSeekBarStyle.WITH_THUMB,
    val seekBarGradientMode: VeloceSeekBarGradientMode = VeloceSeekBarGradientMode.ELASTIC_LIVE,
    val seekBarShimmer: Boolean = true,
    val outlineEnabled: Boolean = true,
    val outlineWidthDp: Float = 1.1f,
    val outlineOpacity: Float = 0.45f,
    val outlineStyle: VeloceOutlineStyle = VeloceOutlineStyle.GRADIENT,
    val colorVibrancy: VeloceColorVibrancy = VeloceColorVibrancy.BALANCED,
    val cornerStyle: VeloceCornerStyle = VeloceCornerStyle.BALANCED,
    val auraAnimated: Boolean = true,
    val spotifyUiEnabled: Boolean = true,
    val isDark: Boolean = true,
    val artworkUrl: String? = null,
) {
    val isGlassSurface: Boolean
        get() =
            surfaceStyle == VeloceSurfaceStyle.FROSTED_GLASS ||
                surfaceStyle == VeloceSurfaceStyle.ACRYLIC ||
                surfaceStyle == VeloceSurfaceStyle.LIQUID_GLASS ||
                surfaceStyle == VeloceSurfaceStyle.REAL_LIQUID_GLASS ||
                surfaceStyle == VeloceSurfaceStyle.PRISM_GLASS

    val supportsGlassLightMode: Boolean
        get() =
            surfaceStyle == VeloceSurfaceStyle.LIQUID_GLASS ||
                surfaceStyle == VeloceSurfaceStyle.REAL_LIQUID_GLASS ||
                surfaceStyle == VeloceSurfaceStyle.PRISM_GLASS
}

val LocalVeloceThemeState = compositionLocalOf { VeloceThemeState() }

fun applyColorVibrancy(
    color: Color,
    vibrancy: VeloceColorVibrancy,
): Color {
    if (vibrancy == VeloceColorVibrancy.BALANCED) return color
    val (h, s, v) = color.toHsv()
    if (s < 0.08f) return color
    return when (vibrancy) {
        VeloceColorVibrancy.PASTEL -> Color.hsv(h, (s * 0.44f).coerceIn(0.12f, 0.46f), maxOf(v, 0.88f))
        VeloceColorVibrancy.BALANCED -> color
        VeloceColorVibrancy.VIVID -> Color.hsv(h, (s * 1.48f).coerceIn(0.68f, 1.0f), maxOf(v, 0.96f))
    }
}

fun ensureReadableAccent(
    color: Color,
    isDark: Boolean,
): Color {
    if (!isDark) {
        return if (color.luminance() > 0.72f) lerp(color, Color(0xFF0F172A), 0.55f) else color
    }
    if (color.luminance() >= 0.30f) return color
    val (h, s, v) = color.toHsv()
    if (s < 0.09f) {
        // Pure monochrome/black/white artwork: keep strictly neutral crisp silver/platinum (never add fake blue/red hue)
        return Color(0xFFE2E6EC)
    }
    if (s < 0.14f) {
        // Near-charcoal subtly tinted artwork: lift cleanly while staying understated
        return lerp(Color(0xFFDCE3EE), Color.hsv(h, 0.16f, 0.90f), 0.25f)
    }
    // Deep blues, purples, dark greens, and browns have low perceptual luminance even at medium HSV value;
    // gently lift value and soften saturation until WCAG-comfortable readability on dark glass is reached.
    var lifted = Color.hsv(h, s.coerceAtMost(0.76f), maxOf(v, 0.84f))
    if (lifted.luminance() < 0.30f) {
        lifted = Color.hsv(h, s.coerceAtMost(0.56f), maxOf(v, 0.94f))
    }
    if (lifted.luminance() < 0.30f) {
        lifted = lerp(lifted, Color.White, 0.32f)
    }
    return lifted
}

fun contrastingContentColor(background: Color): Color =
    if (background.luminance() > 0.42f) Color(0xFF090C10) else Color.White

fun harmoniousGlowColor(
    base: Color,
    hueShiftDeg: Float,
    lightnessBoost: Float = 0.08f,
): Color {
    val (h, s, v) = base.toHsv()
    if (s < 0.14f) {
        return lerp(Color(0xFFD9C7A3), Color(0xFFE2E8F0), ((hueShiftDeg + 30f) / 60f).coerceIn(0f, 1f))
    }
    val shiftedHue = (h + hueShiftDeg + 360f) % 360f
    return Color.hsv(
        shiftedHue,
        (s * 0.92f).coerceIn(0.25f, 0.88f),
        (v + lightnessBoost).coerceIn(0.45f, 0.96f),
    )
}

fun opposingAccentColor(color: Color): Color {
    val (h, s, _) = color.toHsv()
    if (s < 0.12f) {
        return if (color.luminance() > 0.45f) Color(0xFF0EA5E9) else Color(0xFF38BDF8)
    }
    val opposingHue = (h + 180f) % 360f
    return Color.hsv(opposingHue, maxOf(s, 0.68f).coerceAtMost(0.92f), 0.96f)
}

fun pickAlbumSeekThumbColor(
    trackAccent: Color,
    palette: List<Color>,
): Color {
    val trackLum = trackAccent.luminance()
    val candidates = palette.take(3)
    var bestColor: Color? = null
    var bestScore = 0f

    candidates.forEach { candidate ->
        val lumDiff = kotlin.math.abs(candidate.luminance() - trackLum)
        val rgbDist =
            kotlin.math.abs(candidate.red - trackAccent.red) +
                kotlin.math.abs(candidate.green - trackAccent.green) +
                kotlin.math.abs(candidate.blue - trackAccent.blue)
        val score = lumDiff * 1.4f + rgbDist * 0.35f
        if (score > bestScore) {
            bestScore = score
            bestColor = candidate
        }
    }

    val chosen = bestColor
    if (chosen != null && bestScore >= 0.34f) {
        return ensureReadableAccent(chosen, isDark = true)
    }
    return if (trackLum > 0.48f) {
        lerp(trackAccent, Color(0xFF0A0D12), 0.78f)
    } else {
        lerp(trackAccent, Color.White, 0.84f)
    }
}

fun resolveVelocePlayerThemeState(
    appState: VeloceThemeState,
    settings: Settings = Settings.shared,
    artworkSeedColor: Color? = null,
    artworkPalette: List<Color> = emptyList(),
    artworkUrl: String? = null,
): VeloceThemeState {
    if (!settings.velocePlayerCustomThemeEnabled) {
        return appState
    }
    val rawAccent =
        when (settings.velocePlayerColorSource) {
            VeloceColorSource.PRESET -> Color(settings.veloceThemePreset.accentHex)
            VeloceColorSource.CUSTOM -> Color(0xFF000000L or (settings.veloceCustomAccentColor and 0xFFFFFFL))
            VeloceColorSource.ALBUM_ART_AUTO -> artworkSeedColor ?: appState.accentColor
        }
    val accent = ensureReadableAccent(applyColorVibrancy(rawAccent, settings.veloceColorVibrancy), appState.isDark)
    return appState.copy(
        colorSource = settings.velocePlayerColorSource,
        accentColor = accent,
        onAccentColor = contrastingContentColor(accent),
        autoThemeStyle = settings.velocePlayerAutoThemeStyle,
        surfaceStyle = settings.velocePlayerSurfaceStyle,
        paletteColors = artworkPalette,
        artworkUrl = artworkUrl ?: appState.artworkUrl,
    )
}

fun resolveVeloceThemeState(
    settings: Settings = Settings.shared,
    isDark: Boolean = true,
    pureBlack: Boolean = false,
    artworkSeedColor: Color? = null,
    artworkPalette: List<Color> = emptyList(),
    artworkUrl: String? = null,
): VeloceThemeState {
    val preset = settings.veloceThemePreset
    val colorSource = settings.veloceColorSource
    val surfaceStyle = if (pureBlack) VeloceSurfaceStyle.AMOLED_EDGE else settings.veloceSurfaceStyle

    val baseBg =
        when {
            !isDark -> Color(0xFFF6F8FA)
            surfaceStyle == VeloceSurfaceStyle.AMOLED_EDGE -> Color.Black
            colorSource == VeloceColorSource.PRESET -> Color(preset.bgHex)
            else -> Color(0xFF0A0B0E)
        }

    val baseCard =
        when {
            !isDark -> Color(0xFFFFFFFF)
            surfaceStyle == VeloceSurfaceStyle.AMOLED_EDGE -> Color(0xFF09090B)
            colorSource == VeloceColorSource.PRESET -> Color(preset.cardHex)
            else -> Color(0xFF14161B)
        }

    val rawAccent =
        when (colorSource) {
            VeloceColorSource.PRESET -> Color(preset.accentHex)
            VeloceColorSource.CUSTOM -> Color(0xFF000000L or (settings.veloceCustomAccentColor and 0xFFFFFFL))
            VeloceColorSource.ALBUM_ART_AUTO -> artworkSeedColor ?: Color(preset.accentHex)
        }
    val vibrancy = settings.veloceColorVibrancy
    val accent = ensureReadableAccent(applyColorVibrancy(rawAccent, vibrancy), isDark)
    val onAccent = contrastingContentColor(accent)
    val tunedPalette =
        if (vibrancy == VeloceColorVibrancy.BALANCED) {
            artworkPalette
        } else {
            artworkPalette.map { applyColorVibrancy(it, vibrancy) }
        }

    val secondaryText =
        when {
            !isDark -> Color(0xFF475569)
            colorSource == VeloceColorSource.PRESET -> Color(preset.secondaryTextHex)
            else -> Color(0xFF9CA3AF)
        }

    val tunedBg =
        if (isDark && colorSource == VeloceColorSource.ALBUM_ART_AUTO &&
            settings.veloceAutoThemeStyle == VeloceAutoThemeStyle.SUBTLE_TINT &&
            surfaceStyle != VeloceSurfaceStyle.AMOLED_EDGE
        ) {
            lerp(baseBg, accent, 0.08f)
        } else {
            baseBg
        }

    return VeloceThemeState(
        colorSource = colorSource,
        preset = preset,
        accentColor = accent,
        onAccentColor = onAccent,
        backgroundColor = tunedBg,
        cardColor = baseCard,
        secondaryTextColor = secondaryText,
        paletteColors = tunedPalette,
        autoThemeStyle = settings.veloceAutoThemeStyle,
        surfaceStyle = surfaceStyle,
        blurRadiusDp = settings.veloceBlurRadiusDp.coerceIn(8f, 40f),
        fullCoverBlurDp = settings.veloceFullCoverBlurDp.coerceIn(12f, 64f),
        glassOpacity = settings.veloceGlassOpacity.coerceIn(0.15f, 0.85f),
        surfaceTintIntensity = settings.veloceSurfaceTintIntensity.coerceIn(0f, 1f),
        glassRefraction = settings.veloceGlassRefraction.coerceIn(0f, 1f),
        glassLightMode = settings.veloceGlassLightMode,
        fireflySpeed = settings.veloceFireflySpeed.coerceIn(0.15f, 1.5f),
        fireflyGlowSize = settings.veloceFireflyGlowSize.coerceIn(0.35f, 1.4f),
        fireflyAudioReactive = settings.veloceFireflyAudioReactive,
        fireflyDistribution = settings.veloceFireflyDistribution,
        navBarStyle = settings.veloceNavBarStyle,
        seekBarStyle = settings.veloceSeekBarStyle,
        seekBarGradientMode = settings.veloceSeekBarGradientMode,
        seekBarShimmer = settings.veloceSeekBarShimmer,
        outlineEnabled = settings.veloceOutlineEnabled,
        outlineWidthDp = settings.veloceOutlineWidthDp.coerceIn(0.5f, 2.5f),
        outlineOpacity = settings.veloceOutlineOpacity.coerceIn(0f, 1f),
        outlineStyle = settings.veloceOutlineStyle,
        colorVibrancy = vibrancy,
        cornerStyle = settings.veloceCornerStyle,
        auraAnimated = settings.veloceAuraAnimated,
        spotifyUiEnabled = settings.veloceSpotifyUiEnabled,
        isDark = isDark,
        artworkUrl = artworkUrl,
    )
}

fun buildVeloceColorScheme(state: VeloceThemeState): ColorScheme {
    val accent = state.accentColor
    val onAccent = if (accent.luminance() > 0.45f) Color(0xFF090C10) else Color.White

    if (!state.isDark) {
        return lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = lerp(Color.White, accent, 0.16f),
            onPrimaryContainer = Color(0xFF0F172A),
            secondary = lerp(accent, Color(0xFF334155), 0.3f),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE2E8F0),
            onSecondaryContainer = Color(0xFF0F172A),
            background = state.backgroundColor,
            onBackground = Color(0xFF0F172A),
            surface = state.backgroundColor,
            onSurface = Color(0xFF0F172A),
            surfaceVariant = Color(0xFFE2E8F0),
            onSurfaceVariant = state.secondaryTextColor,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFF8FAFC),
            surfaceContainer = Color(0xFFF1F5F9),
            surfaceContainerHigh = Color(0xFFE2E8F0),
            surfaceContainerHighest = Color(0xFFCBD5E1),
            outline = Color(0xFFCBD5E1),
            outlineVariant = Color(0xFFE2E8F0),
        )
    }

    val bg = state.backgroundColor
    val card = state.cardColor
    val glassAlpha = if (state.isGlassSurface) (state.glassOpacity + 0.15f).coerceIn(0.35f, 0.85f) else 1f
    val containerBase = if (state.isGlassSurface) card.copy(alpha = glassAlpha) else card

    return darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = lerp(card, accent, 0.24f),
        onPrimaryContainer = Color(0xFFF8FAFC),
        secondary = lerp(accent, Color.White, 0.25f),
        onSecondary = onAccent,
        secondaryContainer = lerp(card, accent, 0.18f),
        onSecondaryContainer = Color(0xFFF8FAFC),
        tertiary = lerp(accent, Color(0xFF38BDF8), 0.35f),
        onTertiary = Color(0xFF090C10),
        background = bg,
        onBackground = Color(0xFFF8FAFC),
        surface = bg,
        onSurface = Color(0xFFF8FAFC),
        surfaceVariant = lerp(card, Color.White, 0.06f),
        onSurfaceVariant = state.secondaryTextColor,
        surfaceContainerLowest = bg,
        surfaceContainerLow = lerp(bg, card, 0.55f),
        surfaceContainer = containerBase,
        surfaceContainerHigh = lerp(card, Color.White, 0.05f).copy(alpha = glassAlpha),
        surfaceContainerHighest = lerp(card, Color.White, 0.10f).copy(alpha = glassAlpha),
        outline = Color.White.copy(alpha = 0.16f),
        outlineVariant = Color.White.copy(alpha = 0.08f),
        error = Color(0xFFEF4444),
        onError = Color.White,
    )
}

fun Color.toHexRgbString(): String {
    val r = (red * 255f).toInt().coerceIn(0, 255)
    val g = (green * 255f).toInt().coerceIn(0, 255)
    val b = (blue * 255f).toInt().coerceIn(0, 255)
    return "#" +
        r.toString(16).padStart(2, '0').uppercase() +
        g.toString(16).padStart(2, '0').uppercase() +
        b.toString(16).padStart(2, '0').uppercase()
}

fun parseHexColorOrNull(input: String): Color? {
    val cleaned = input.trim().removePrefix("#")
    if (cleaned.length != 6) return null
    val rgb = cleaned.toLongOrNull(16) ?: return null
    return Color(0xFF000000L or rgb)
}
