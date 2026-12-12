@file:OptIn(ExperimentalLayoutApi::class)
@file:Suppress("FunctionName", "ktlint:standard:no-wildcard-imports")

package com.metrolist.shared.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.*
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.VeloceAutoThemeStyle
import com.metrolist.shared.ui.theme.VeloceBackdrop
import com.metrolist.shared.ui.theme.VeloceColorSource
import com.metrolist.shared.ui.theme.VeloceColorVibrancy
import com.metrolist.shared.ui.theme.VeloceCornerStyle
import com.metrolist.shared.ui.theme.VeloceFireflyDistribution
import com.metrolist.shared.ui.theme.VeloceGlassLightMode
import com.metrolist.shared.ui.theme.VeloceLayoutModeOverride
import com.metrolist.shared.ui.theme.VeloceNavBarStyle
import com.metrolist.shared.ui.theme.VeloceOutlineStyle
import com.metrolist.shared.ui.theme.VelocePlayerLikeStyle
import com.metrolist.shared.ui.theme.VeloceSeekBarGradientMode
import com.metrolist.shared.ui.theme.VeloceSeekBarStyle
import com.metrolist.shared.ui.theme.VeloceSurfaceStyle
import com.metrolist.shared.ui.theme.VeloceThemePreset
import com.metrolist.shared.ui.theme.VeloceThemeState
import com.metrolist.shared.ui.theme.VeloceVideoColorEngineMode
import com.metrolist.shared.ui.theme.VeloceVideoColorMemoryMode
import com.metrolist.shared.ui.theme.VeloceVideoColorSamplingMode
import com.metrolist.shared.ui.theme.VeloceVideoColorScope
import com.metrolist.shared.ui.theme.parseHexColorOrNull
import com.metrolist.shared.ui.theme.resolveVeloceThemeState
import com.metrolist.shared.ui.theme.toHexRgbString
import com.metrolist.shared.ui.theme.toHsv
import com.metrolist.shared.ui.theme.veloceSurface
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun VeloceThemeStudio(
    onAccentChanged: (Long) -> Unit = {},
    onRequestAudioReactiveToggle: ((Boolean) -> Unit)? = null,
    livePreviewContent: (@Composable (VeloceThemeState) -> Unit)? = null,
    liveThemeState: VeloceThemeState? = null,
    showInlinePreview: Boolean = true,
    isTablet: Boolean = false,
) {
    val settings = Settings.shared
    val previewState =
        liveThemeState
            ?: resolveVeloceThemeState(
                settings = settings,
                isDark = settings.getCurrentThemeIsDark(),
                pureBlack = settings.isPureBlackTheme(settings.getCurrentThemeIsDark()),
            )

    var selectedStudioTab by remember { mutableIntStateOf(0) } // 0 = Colors & Backdrop, 1 = Glass & Surface, 2 = Layout & Controls
    val sources =
        listOf(
            VeloceColorSource.PRESET to stringResource(Res.string.veloce_source_preset),
            VeloceColorSource.CUSTOM to stringResource(Res.string.veloce_source_custom),
            VeloceColorSource.ALBUM_ART_AUTO to stringResource(Res.string.veloce_source_album),
        )

    CompositionLocalProvider(LocalContentColor provides Color.White) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (showInlinePreview) {
            // Live Theme Preview Card (uses real MiniPlayer when supplied)
            if (livePreviewContent != null) {
                livePreviewContent(previewState)
            } else {
                ThemeStudioLivePreview(previewState)
            }
        }

        // Logical 3-tab Theme & Appearance organizer
        val studioTabs =
            listOf(
                stringResource(Res.string.veloce_theme_tab_colors),
                stringResource(Res.string.veloce_theme_tab_glass),
                stringResource(Res.string.veloce_theme_tab_interface),
            )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            studioTabs.forEachIndexed { index, label ->
                SegmentedButton(
                    selected = selectedStudioTab == index,
                    onClick = { selectedStudioTab = index },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = studioTabs.size),
                    label = { Text(label, maxLines = 1) },
                )
            }
        }

        if (selectedStudioTab == 0) {
        // Tab 0: Color Source + Video Color Engine + Backdrop Style + Separate Big Player Theme
        Text(
            text = stringResource(Res.string.veloce_color_source_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            sources.forEachIndexed { index, (source, label) ->
                SegmentedButton(
                    selected = settings.veloceColorSource == source,
                    onClick = { settings.veloceColorSource = source },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = sources.size),
                    label = { Text(label, maxLines = 1) },
                )
            }
        }

        when (settings.veloceColorSource) {
            VeloceColorSource.PRESET -> {
                PresetSelectorGrid(
                    selected = settings.veloceThemePreset,
                    onSelect = { preset ->
                        settings.veloceThemePreset = preset
                        onAccentChanged(preset.accentHex)
                    },
                )
            }

            VeloceColorSource.CUSTOM -> {
                CustomHsvWheelAndHexPicker(
                    currentColor = Color(0xFF000000L or (settings.veloceCustomAccentColor and 0xFFFFFFL)),
                    onColorChanged = { color ->
                        val argb = color.toArgb().toLong() and 0xFFFFFFFFL
                        settings.veloceCustomAccentColor = argb
                        settings.selectedThemeColor = argb
                        onAccentChanged(argb)
                    },
                )
            }

            VeloceColorSource.ALBUM_ART_AUTO -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(Res.string.veloce_auto_style_title),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .veloceSurface(shape = RoundedCornerShape(12.dp), state = previewState)
                                .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = stringResource(Res.string.veloce_video_color_auto),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                )
                                Text(
                                    text = stringResource(Res.string.veloce_video_color_auto_warning),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFFBBF24),
                                )
                            }
                            Switch(
                                checked = settings.veloceVideoColorAutoEnabled,
                                onCheckedChange = { settings.veloceVideoColorAutoEnabled = it },
                            )
                        }

                        AnimatedVisibility(visible = settings.veloceVideoColorAutoEnabled) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = stringResource(Res.string.veloce_video_color_engine),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FilterChip(
                                        selected = settings.veloceVideoColorEngineMode == VeloceVideoColorEngineMode.YOUTUBE_AMBIENT,
                                        onClick = { settings.veloceVideoColorEngineMode = VeloceVideoColorEngineMode.YOUTUBE_AMBIENT },
                                        label = { Text(stringResource(Res.string.veloce_video_color_engine_ambient)) },
                                    )
                                    FilterChip(
                                        selected = settings.veloceVideoColorEngineMode == VeloceVideoColorEngineMode.EXPERIMENTAL_HUE_FAMILIES,
                                        onClick = { settings.veloceVideoColorEngineMode = VeloceVideoColorEngineMode.EXPERIMENTAL_HUE_FAMILIES },
                                        label = { Text(stringResource(Res.string.veloce_video_color_engine_experimental)) },
                                    )
                                }

                                AnimatedVisibility(
                                    visible = settings.veloceVideoColorEngineMode == VeloceVideoColorEngineMode.EXPERIMENTAL_HUE_FAMILIES,
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(
                                            text = stringResource(Res.string.veloce_video_color_sampling),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            FilterChip(
                                                selected = settings.veloceVideoColorSamplingMode == VeloceVideoColorSamplingMode.BALANCED,
                                                onClick = { settings.veloceVideoColorSamplingMode = VeloceVideoColorSamplingMode.BALANCED },
                                                label = { Text(stringResource(Res.string.veloce_video_color_sampling_balanced)) },
                                            )
                                            FilterChip(
                                                selected = settings.veloceVideoColorSamplingMode == VeloceVideoColorSamplingMode.FAST_REACTIVE,
                                                onClick = { settings.veloceVideoColorSamplingMode = VeloceVideoColorSamplingMode.FAST_REACTIVE },
                                                label = { Text(stringResource(Res.string.veloce_video_color_sampling_fast)) },
                                            )
                                        }
                                        if (settings.veloceVideoColorSamplingMode == VeloceVideoColorSamplingMode.FAST_REACTIVE) {
                                            Text(
                                                text = stringResource(Res.string.veloce_video_color_sampling_fast_warning),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFFF97316),
                                            )
                                        }

                                        Text(
                                            text = stringResource(Res.string.veloce_video_color_memory),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            FilterChip(
                                                selected = settings.veloceVideoColorMemoryMode == VeloceVideoColorMemoryMode.SLIDING_WINDOW,
                                                onClick = { settings.veloceVideoColorMemoryMode = VeloceVideoColorMemoryMode.SLIDING_WINDOW },
                                                label = { Text(stringResource(Res.string.veloce_video_color_memory_sliding)) },
                                            )
                                            FilterChip(
                                                selected = settings.veloceVideoColorMemoryMode == VeloceVideoColorMemoryMode.CUMULATIVE,
                                                onClick = { settings.veloceVideoColorMemoryMode = VeloceVideoColorMemoryMode.CUMULATIVE },
                                                label = { Text(stringResource(Res.string.veloce_video_color_memory_cumulative)) },
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = stringResource(Res.string.veloce_video_color_scope),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FilterChip(
                                        selected = settings.veloceVideoColorScope == VeloceVideoColorScope.BACKDROP_ONLY,
                                        onClick = { settings.veloceVideoColorScope = VeloceVideoColorScope.BACKDROP_ONLY },
                                        label = { Text(stringResource(Res.string.veloce_video_color_scope_backdrop)) },
                                    )
                                    FilterChip(
                                        selected = settings.veloceVideoColorScope == VeloceVideoColorScope.FULL_PLAYER,
                                        onClick = { settings.veloceVideoColorScope = VeloceVideoColorScope.FULL_PLAYER },
                                        label = { Text(stringResource(Res.string.veloce_video_color_scope_full)) },
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                        Text(
                                            text = stringResource(Res.string.veloce_video_color_use_learned),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White,
                                        )
                                        Text(
                                            text = stringResource(Res.string.veloce_video_color_use_learned_desc),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = previewState.secondaryTextColor,
                                        )
                                    }
                                    Switch(
                                        checked = settings.veloceVideoColorUseLearnedInAudio,
                                        onCheckedChange = { settings.veloceVideoColorUseLearnedInAudio = it },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Color Vibrancy (Pastel / Balanced / Vivid) — applies to Preset, Custom & Album Art
        Text(
            text = stringResource(Res.string.veloce_vibrancy_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
        )
        val vibrancies =
            listOf(
                VeloceColorVibrancy.PASTEL to stringResource(Res.string.veloce_vibrancy_pastel),
                VeloceColorVibrancy.BALANCED to stringResource(Res.string.veloce_vibrancy_balanced),
                VeloceColorVibrancy.VIVID to stringResource(Res.string.veloce_vibrancy_vivid),
            )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            vibrancies.forEachIndexed { index, (vib, label) ->
                SegmentedButton(
                    selected = settings.veloceColorVibrancy == vib,
                    onClick = { settings.veloceColorVibrancy = vib },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = vibrancies.size),
                    label = { Text(label, maxLines = 1) },
                )
            }
        }

        // Layer 1B: Independent Background Style (works for Preset, Custom Color, and Album Art)
        Text(
            text = stringResource(Res.string.veloce_backdrop_style_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val styles =
                listOf(
                    VeloceAutoThemeStyle.SUBTLE_TINT to stringResource(Res.string.veloce_auto_subtle),
                    VeloceAutoThemeStyle.RICH_GRADIENT to stringResource(Res.string.veloce_auto_gradient),
                    VeloceAutoThemeStyle.AMBIENT_GLOW to stringResource(Res.string.veloce_auto_ambient),
                    VeloceAutoThemeStyle.FULL_BLUR_BACKDROP to stringResource(Res.string.veloce_auto_full_blur),
                    VeloceAutoThemeStyle.FIREFLY to stringResource(Res.string.veloce_auto_firefly),
                )
            styles.forEach { (style, label) ->
                FilterChip(
                    selected = settings.veloceAutoThemeStyle == style,
                    onClick = { settings.veloceAutoThemeStyle = style },
                    label = { Text(label) },
                )
            }
        }

        if (settings.veloceAutoThemeStyle == VeloceAutoThemeStyle.FULL_BLUR_BACKDROP) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(Res.string.veloce_full_cover_blur), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Text("${settings.veloceFullCoverBlurDp.roundToInt()} dp", style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
                Slider(
                    value = settings.veloceFullCoverBlurDp,
                    onValueChange = { settings.veloceFullCoverBlurDp = it },
                    valueRange = 12f..64f,
                )
            }
        }

        if (settings.veloceAutoThemeStyle == VeloceAutoThemeStyle.FIREFLY) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(Res.string.veloce_firefly_speed),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (settings.veloceFireflyAudioReactive) Color.White.copy(alpha = 0.45f) else Color.White,
                    )
                    Text(
                        text = "${(settings.veloceFireflySpeed * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                }
                Slider(
                    value = settings.veloceFireflySpeed,
                    onValueChange = { settings.veloceFireflySpeed = it },
                    valueRange = 0.15f..1.5f,
                    enabled = !settings.veloceFireflyAudioReactive,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(Res.string.veloce_firefly_glow_size), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Text("${(settings.veloceFireflyGlowSize * 100f).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = Color.White)
                }
                Slider(
                    value = settings.veloceFireflyGlowSize,
                    onValueChange = { settings.veloceFireflyGlowSize = it },
                    valueRange = 0.35f..1.4f,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(stringResource(Res.string.veloce_firefly_audio_reactive), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text(
                            text = stringResource(Res.string.veloce_firefly_battery_warning),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = settings.veloceFireflyAudioReactive,
                        onCheckedChange = { checked ->
                            if (onRequestAudioReactiveToggle != null) {
                                onRequestAudioReactiveToggle(checked)
                            } else {
                                settings.veloceFireflyAudioReactive = checked
                            }
                        },
                    )
                }

                Text(
                    text = stringResource(Res.string.veloce_firefly_distribution),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.veloceFireflyDistribution == VeloceFireflyDistribution.MIXED,
                        onClick = { settings.veloceFireflyDistribution = VeloceFireflyDistribution.MIXED },
                        label = { Text(stringResource(Res.string.veloce_firefly_mixed)) },
                    )
                    FilterChip(
                        selected = settings.veloceFireflyDistribution == VeloceFireflyDistribution.ZONED,
                        onClick = { settings.veloceFireflyDistribution = VeloceFireflyDistribution.ZONED },
                        label = { Text(stringResource(Res.string.veloce_firefly_zoned)) },
                    )
                }
            }
        }

        // Optional Independent Fullscreen Player Theme (off by default)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(stringResource(Res.string.veloce_player_custom_theme), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                Text(
                    text = stringResource(Res.string.veloce_player_custom_theme_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = settings.velocePlayerCustomThemeEnabled,
                onCheckedChange = { settings.velocePlayerCustomThemeEnabled = it },
            )
        }

        if (settings.velocePlayerCustomThemeEnabled) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .veloceSurface(shape = RoundedCornerShape(14.dp), state = previewState)
                        .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(Res.string.veloce_player_theme_section),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    sources.forEach { (source, label) ->
                        FilterChip(
                            selected = settings.velocePlayerColorSource == source,
                            onClick = { settings.velocePlayerColorSource = source },
                            label = { Text(label) },
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val styles =
                        listOf(
                            VeloceAutoThemeStyle.SUBTLE_TINT to stringResource(Res.string.veloce_auto_subtle),
                            VeloceAutoThemeStyle.RICH_GRADIENT to stringResource(Res.string.veloce_auto_gradient),
                            VeloceAutoThemeStyle.AMBIENT_GLOW to stringResource(Res.string.veloce_auto_ambient),
                            VeloceAutoThemeStyle.FULL_BLUR_BACKDROP to stringResource(Res.string.veloce_auto_full_blur),
                            VeloceAutoThemeStyle.FIREFLY to stringResource(Res.string.veloce_auto_firefly),
                        )
                    styles.forEach { (style, label) ->
                        FilterChip(
                            selected = settings.velocePlayerAutoThemeStyle == style,
                            onClick = { settings.velocePlayerAutoThemeStyle = style },
                            label = { Text(label) },
                        )
                    }
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val playerSurfaceChoices =
                        listOf(
                            VeloceSurfaceStyle.SOLID_SPOTIFY to stringResource(Res.string.veloce_surface_solid),
                            VeloceSurfaceStyle.AMOLED_EDGE to stringResource(Res.string.veloce_surface_amoled),
                            VeloceSurfaceStyle.VELVET_MATTE to stringResource(Res.string.veloce_surface_velvet),
                            VeloceSurfaceStyle.BRUSHED_TITANIUM to stringResource(Res.string.veloce_surface_titanium),
                            VeloceSurfaceStyle.SOFT_CLAY to stringResource(Res.string.veloce_surface_clay),
                            VeloceSurfaceStyle.FROSTED_GLASS to stringResource(Res.string.veloce_surface_frosted),
                            VeloceSurfaceStyle.ACRYLIC to stringResource(Res.string.veloce_surface_acrylic),
                            VeloceSurfaceStyle.LIQUID_GLASS to stringResource(Res.string.veloce_surface_liquid),
                            VeloceSurfaceStyle.REAL_LIQUID_GLASS to stringResource(Res.string.veloce_surface_real_liquid),
                            VeloceSurfaceStyle.PRISM_GLASS to stringResource(Res.string.veloce_surface_prism),
                        )
                    playerSurfaceChoices.forEach { (style, label) ->
                        FilterChip(
                            selected = settings.velocePlayerSurfaceStyle == style,
                            onClick = { settings.velocePlayerSurfaceStyle = style },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }
        }

        if (selectedStudioTab == 1) {
        // Tab 1: Surface & Glass Engine + Outline Customization
        Text(
            text = stringResource(Res.string.veloce_surface_engine_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val surfaceChoices =
                listOf(
                    VeloceSurfaceStyle.SOLID_SPOTIFY to stringResource(Res.string.veloce_surface_solid),
                    VeloceSurfaceStyle.AMOLED_EDGE to stringResource(Res.string.veloce_surface_amoled),
                    VeloceSurfaceStyle.VELVET_MATTE to stringResource(Res.string.veloce_surface_velvet),
                    VeloceSurfaceStyle.BRUSHED_TITANIUM to stringResource(Res.string.veloce_surface_titanium),
                    VeloceSurfaceStyle.SOFT_CLAY to stringResource(Res.string.veloce_surface_clay),
                    VeloceSurfaceStyle.FROSTED_GLASS to stringResource(Res.string.veloce_surface_frosted),
                    VeloceSurfaceStyle.ACRYLIC to stringResource(Res.string.veloce_surface_acrylic),
                    VeloceSurfaceStyle.LIQUID_GLASS to stringResource(Res.string.veloce_surface_liquid),
                    VeloceSurfaceStyle.REAL_LIQUID_GLASS to stringResource(Res.string.veloce_surface_real_liquid),
                    VeloceSurfaceStyle.PRISM_GLASS to stringResource(Res.string.veloce_surface_prism),
                )
            surfaceChoices.forEach { (style, label) ->
                FilterChip(
                    selected = settings.veloceSurfaceStyle == style,
                    onClick = { settings.veloceSurfaceStyle = style },
                    label = { Text(label) },
                )
            }
        }

        if (settings.veloceSurfaceStyle != VeloceSurfaceStyle.SOLID_SPOTIFY) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (settings.veloceSurfaceStyle == VeloceSurfaceStyle.REAL_LIQUID_GLASS) {
                    OutlinedButton(
                        onClick = {
                            settings.veloceBlurRadiusDp = 24f
                            settings.veloceGlassOpacity = 0.30f
                            settings.veloceSurfaceTintIntensity = 0.42f
                            settings.veloceGlassRefraction = 0.72f
                        },
                    ) {
                        Text(stringResource(Res.string.veloce_glass_ios_reset), color = Color.White)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(stringResource(Res.string.veloce_blur_intensity), style = MaterialTheme.typography.bodyMedium)
                        Text("${settings.veloceBlurRadiusDp.roundToInt()} dp", style = MaterialTheme.typography.labelMedium)
                    }
                    Slider(
                        value = settings.veloceBlurRadiusDp,
                        onValueChange = { settings.veloceBlurRadiusDp = it },
                        valueRange = 8f..40f,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(stringResource(Res.string.veloce_glass_refraction), style = MaterialTheme.typography.bodyMedium)
                        Text("${(settings.veloceGlassRefraction * 100f).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                    }
                    Slider(
                        value = settings.veloceGlassRefraction,
                        onValueChange = { settings.veloceGlassRefraction = it },
                        valueRange = 0f..1f,
                    )
                }

                if (previewState.supportsGlassLightMode) {
                    Text(
                        text = stringResource(Res.string.veloce_light_distribution_title),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val lightModes =
                            listOf(
                                VeloceGlassLightMode.BALANCED to stringResource(Res.string.veloce_light_balanced),
                                VeloceGlassLightMode.LEFT_SHINE to stringResource(Res.string.veloce_light_left_shine),
                                VeloceGlassLightMode.TOP_GLOW to stringResource(Res.string.veloce_light_top_glow),
                                VeloceGlassLightMode.CENTER_SPOT to stringResource(Res.string.veloce_light_center_spot),
                                VeloceGlassLightMode.DUAL_RIM to stringResource(Res.string.veloce_light_dual_rim),
                            )
                        lightModes.forEach { (mode, label) ->
                            FilterChip(
                                selected = settings.veloceGlassLightMode == mode,
                                onClick = { settings.veloceGlassLightMode = mode },
                                label = { Text(label) },
                            )
                        }
                    }
                }

                if (previewState.isGlassSurface) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(stringResource(Res.string.veloce_glass_opacity), style = MaterialTheme.typography.bodyMedium)
                        Text("${(settings.veloceGlassOpacity * 100f).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                    }
                    Slider(
                        value = settings.veloceGlassOpacity,
                        onValueChange = { settings.veloceGlassOpacity = it },
                        valueRange = 0.18f..0.85f,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(Res.string.veloce_surface_tint), style = MaterialTheme.typography.bodyMedium)
                    Text("${(settings.veloceSurfaceTintIntensity * 100f).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                }
                Slider(
                    value = settings.veloceSurfaceTintIntensity,
                    onValueChange = { settings.veloceSurfaceTintIntensity = it },
                    valueRange = 0f..1f,
                )
            }
        }

        // Outline Customization (inside Glass & Surface tab)
        Text(
            text = stringResource(Res.string.veloce_outline_section),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(Res.string.veloce_outline_enabled), style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Switch(
                checked = settings.veloceOutlineEnabled,
                onCheckedChange = { settings.veloceOutlineEnabled = it },
            )
        }
        if (settings.veloceOutlineEnabled) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val outlineStyles =
                    listOf(
                        VeloceOutlineStyle.ACCENT to stringResource(Res.string.veloce_outline_accent),
                        VeloceOutlineStyle.GLASS_WHITE to stringResource(Res.string.veloce_outline_white),
                        VeloceOutlineStyle.GRADIENT to stringResource(Res.string.veloce_outline_gradient),
                    )
                outlineStyles.forEach { (style, label) ->
                    FilterChip(
                        selected = settings.veloceOutlineStyle == style,
                        onClick = { settings.veloceOutlineStyle = style },
                        label = { Text(label) },
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(Res.string.veloce_outline_width), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                Text("${((settings.veloceOutlineWidthDp * 10f).roundToInt() / 10f)} dp", style = MaterialTheme.typography.labelMedium, color = Color.White)
            }
            Slider(
                value = settings.veloceOutlineWidthDp,
                onValueChange = { settings.veloceOutlineWidthDp = it },
                valueRange = 0.5f..2.5f,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(Res.string.veloce_outline_opacity), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                Text("${(settings.veloceOutlineOpacity * 100f).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = Color.White)
            }
            Slider(
                value = settings.veloceOutlineOpacity,
                onValueChange = { settings.veloceOutlineOpacity = it },
                valueRange = 0.05f..1f,
            )
        }
        }

        if (selectedStudioTab == 2) {
        // Tab 2: Device Layout Mode + Seek Bar + Player Like Style + Navigation Bar + UI Mode
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .veloceSurface(shape = RoundedCornerShape(14.dp), state = previewState)
                    .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(Res.string.veloce_layout_mode_section),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = previewState.accentColor,
            )
            Text(
                text = stringResource(Res.string.veloce_layout_mode_desc),
                style = MaterialTheme.typography.bodySmall,
                color = previewState.secondaryTextColor,
            )
            val layoutModes =
                listOf(
                    VeloceLayoutModeOverride.AUTO to stringResource(Res.string.veloce_layout_mode_auto),
                    VeloceLayoutModeOverride.PHONE to stringResource(Res.string.veloce_layout_mode_phone),
                    VeloceLayoutModeOverride.TABLET to stringResource(Res.string.veloce_layout_mode_tablet),
                )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                layoutModes.forEachIndexed { index, (mode, label) ->
                    SegmentedButton(
                        selected = settings.veloceLayoutModeOverride == mode,
                        onClick = { settings.veloceLayoutModeOverride = mode },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = layoutModes.size),
                        label = { Text(label, maxLines = 1) },
                    )
                }
            }
        }

        // Player & Controls Appearance Card
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .veloceSurface(shape = RoundedCornerShape(14.dp), state = previewState)
                    .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(Res.string.veloce_theme_section_player_ui),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = previewState.accentColor,
            )
            Text(
                text = stringResource(Res.string.veloce_seekbar_section),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = settings.veloceSeekBarStyle == VeloceSeekBarStyle.WITH_THUMB,
                    onClick = { settings.veloceSeekBarStyle = VeloceSeekBarStyle.WITH_THUMB },
                    label = { Text(stringResource(Res.string.veloce_seekbar_thumb)) },
                )
                FilterChip(
                    selected = settings.veloceSeekBarStyle == VeloceSeekBarStyle.THUMBLESS,
                    onClick = { settings.veloceSeekBarStyle = VeloceSeekBarStyle.THUMBLESS },
                    label = { Text(stringResource(Res.string.veloce_seekbar_thumbless)) },
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = settings.veloceSeekBarGradientMode == VeloceSeekBarGradientMode.ELASTIC_LIVE,
                    onClick = { settings.veloceSeekBarGradientMode = VeloceSeekBarGradientMode.ELASTIC_LIVE },
                    label = { Text(stringResource(Res.string.veloce_seekbar_elastic)) },
                )
                FilterChip(
                    selected = settings.veloceSeekBarGradientMode == VeloceSeekBarGradientMode.STATIC_REVEAL,
                    onClick = { settings.veloceSeekBarGradientMode = VeloceSeekBarGradientMode.STATIC_REVEAL },
                    label = { Text(stringResource(Res.string.veloce_seekbar_static)) },
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(Res.string.veloce_seekbar_shimmer), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                Switch(
                    checked = settings.veloceSeekBarShimmer,
                    onCheckedChange = { settings.veloceSeekBarShimmer = it },
                )
            }

            Text(
                text = stringResource(Res.string.veloce_corner_style_title),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
            )
            val corners =
                listOf(
                    VeloceCornerStyle.SHARP to stringResource(Res.string.veloce_corner_sharp),
                    VeloceCornerStyle.BALANCED to stringResource(Res.string.veloce_corner_balanced),
                    VeloceCornerStyle.SOFT to stringResource(Res.string.veloce_corner_soft),
                )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                corners.forEachIndexed { index, (cornerStyle, label) ->
                    SegmentedButton(
                        selected = settings.veloceCornerStyle == cornerStyle,
                        onClick = { settings.veloceCornerStyle = cornerStyle },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = corners.size),
                        label = { Text(label, maxLines = 1) },
                    )
                }
            }

            Text(
                text = stringResource(Res.string.veloce_player_like_style),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.SPOTIFY_HEART,
                    onClick = { settings.velocePlayerLikeStyle = VelocePlayerLikeStyle.SPOTIFY_HEART },
                    label = { Text(stringResource(Res.string.veloce_like_style_spotify)) },
                )
                FilterChip(
                    selected = settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.YTMUSIC_PILLS,
                    onClick = { settings.velocePlayerLikeStyle = VelocePlayerLikeStyle.YTMUSIC_PILLS },
                    label = { Text(stringResource(Res.string.veloce_like_style_ytmusic)) },
                )
            }
        }

        // Navigation Bar Style (Phone)
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .veloceSurface(shape = RoundedCornerShape(14.dp), state = previewState)
                    .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(Res.string.veloce_nav_bar_style),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
            )
            val navStyles =
                listOf(
                    VeloceNavBarStyle.DOCKED to
                        stringResource(
                            if (isTablet) Res.string.veloce_nav_bar_docked_side else Res.string.veloce_nav_bar_docked,
                        ),
                    VeloceNavBarStyle.FLOATING to stringResource(Res.string.veloce_nav_bar_floating),
                )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                navStyles.forEachIndexed { index, (navStyle, label) ->
                    SegmentedButton(
                        selected = settings.veloceNavBarStyle == navStyle,
                        onClick = { settings.veloceNavBarStyle = navStyle },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = navStyles.size),
                        label = { Text(label, maxLines = 1) },
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(Res.string.veloce_spotify_ui), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                Switch(
                    checked = settings.veloceSpotifyUiEnabled,
                    onCheckedChange = { settings.veloceSpotifyUiEnabled = it },
                )
            }
        }
        }
    }
    }
}

@Composable
private fun ThemeStudioLivePreview(state: VeloceThemeState) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp)),
    ) {
        VeloceBackdrop(
            artworkUrl = state.artworkUrl,
            isPlaying = true,
            state = state,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier =
                Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .veloceSurface(shape = RoundedCornerShape(14.dp), elevated = true, state = state)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(state.accentColor, state.accentColor.copy(alpha = 0.45f)),
                                    ),
                                ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = MetrolistIcons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(Res.string.veloce_preview_track),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Text(
                            text = stringResource(Res.string.veloce_preview_artist),
                            style = MaterialTheme.typography.bodySmall,
                            color = state.secondaryTextColor,
                        )
                    }
                }
                Box(
                    modifier =
                        Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(state.accentColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MetrolistIcons.Filled.Pause,
                        contentDescription = null,
                        tint = Color(0xFF090C10),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetSelectorGrid(
    selected: VeloceThemePreset,
    onSelect: (VeloceThemePreset) -> Unit,
) {
    val presets =
        listOf(
            VeloceThemePreset.GOK_TURKUAZI to stringResource(Res.string.veloce_preset_turkuaz),
            VeloceThemePreset.OBSIDYEN_KEHRIBAR to stringResource(Res.string.veloce_preset_kehribar),
            VeloceThemePreset.KLASIK_ZUMRUT to stringResource(Res.string.veloce_preset_zumrut),
            VeloceThemePreset.YAKUT_GECE to stringResource(Res.string.veloce_preset_yakut),
            VeloceThemePreset.SAF_AMOLED to stringResource(Res.string.veloce_preset_amoled),
            VeloceThemePreset.GECE_LAVANTA to stringResource(Res.string.veloce_preset_lavanta),
            VeloceThemePreset.BAKIR_GUN_BATIMI to stringResource(Res.string.veloce_preset_bakir),
            VeloceThemePreset.KUZEY_BUZU to stringResource(Res.string.veloce_preset_buz),
            VeloceThemePreset.SIBER_PEMBE to stringResource(Res.string.veloce_preset_siber),
            VeloceThemePreset.DERIN_OKYANUS to stringResource(Res.string.veloce_preset_okyanus),
        )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        presets.forEach { (preset, label) ->
            val isSelected = selected == preset
            Row(
                modifier =
                    Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(preset.cardHex))
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) Color(preset.accentHex) else Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(12.dp),
                        ).clickable { onSelect(preset) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Color(preset.accentHex))
                            .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun CustomHsvWheelAndHexPicker(
    currentColor: Color,
    onColorChanged: (Color) -> Unit,
) {
    val initialHsv = remember(currentColor) { currentColor.toHsv() }
    var hue by remember { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember { mutableFloatStateOf(initialHsv[1].coerceAtLeast(0.2f)) }
    var value by remember { mutableFloatStateOf(initialHsv[2].coerceAtLeast(0.4f)) }
    var hexInput by remember(currentColor) { mutableStateOf(currentColor.toHexRgbString()) }

    fun emitFromHsv() {
        val next = Color.hsv(hue.coerceIn(0f, 360f), saturation.coerceIn(0f, 1f), value.coerceIn(0.15f, 1f))
        hexInput = next.toHexRgbString()
        onColorChanged(next)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(Res.string.veloce_custom_wheel_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Interactive HSV Color Wheel ("Renk Topu")
        Box(
            modifier = Modifier.size(210.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val radius = minOf(cx, cy)
                                val dx = offset.x - cx
                                val dy = offset.y - cy
                                val dist = hypot(dx, dy).coerceAtMost(radius)
                                var angle = (atan2(dy, dx) * 180.0 / PI).toFloat()
                                if (angle < 0f) angle += 360f
                                hue = angle
                                saturation = (dist / radius).coerceIn(0f, 1f)
                                emitFromHsv()
                            }
                        }.pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val radius = minOf(cx, cy)
                                val dx = change.position.x - cx
                                val dy = change.position.y - cy
                                val dist = hypot(dx, dy).coerceAtMost(radius)
                                var angle = (atan2(dy, dx) * 180.0 / PI).toFloat()
                                if (angle < 0f) angle += 360f
                                hue = angle
                                saturation = (dist / radius).coerceIn(0f, 1f)
                                emitFromHsv()
                            }
                        },
            ) {
                val radius = minOf(size.width, size.height) / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                val hueColors =
                    listOf(
                        Color.hsv(0f, 1f, value),
                        Color.hsv(60f, 1f, value),
                        Color.hsv(120f, 1f, value),
                        Color.hsv(180f, 1f, value),
                        Color.hsv(240f, 1f, value),
                        Color.hsv(300f, 1f, value),
                        Color.hsv(360f, 1f, value),
                    )
                drawCircle(brush = Brush.sweepGradient(hueColors, center = center), radius = radius, center = center)
                drawCircle(
                    brush =
                        Brush.radialGradient(
                            colors = listOf(Color.hsv(0f, 0f, value), Color.Transparent),
                            center = center,
                            radius = radius,
                        ),
                    radius = radius,
                    center = center,
                )

                val angleRad = (hue * PI / 180.0).toFloat()
                val thumbX = center.x + cos(angleRad) * saturation * radius
                val thumbY = center.y + sin(angleRad) * saturation * radius
                drawCircle(
                    color = Color.White,
                    radius = 12.dp.toPx(),
                    center = Offset(thumbX, thumbY),
                )
                drawCircle(
                    color = Color.hsv(hue, saturation, value),
                    radius = 9.dp.toPx(),
                    center = Offset(thumbX, thumbY),
                )
            }
        }

        // Brightness (Value) Slider
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(Res.string.veloce_brightness), style = MaterialTheme.typography.bodySmall)
                Text("${(value * 100f).roundToInt()}%", style = MaterialTheme.typography.labelSmall)
            }
            Slider(
                value = value,
                onValueChange = {
                    value = it
                    emitFromHsv()
                },
                valueRange = 0.2f..1f,
            )
        }

        // Manual HEX Input
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(currentColor)
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp)),
            )
            OutlinedTextField(
                value = hexInput,
                onValueChange = { next ->
                    val filtered = next.uppercase().filter { it == '#' || it in '0'..'9' || it in 'A'..'F' }.take(7)
                    hexInput = filtered
                    parseHexColorOrNull(filtered)?.let { parsed ->
                        val hsv = parsed.toHsv()
                        hue = hsv[0]
                        saturation = hsv[1]
                        value = hsv[2]
                        onColorChanged(parsed)
                    }
                },
                label = { Text(stringResource(Res.string.veloce_hex_code)) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
