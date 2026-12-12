@file:OptIn(ExperimentalLayoutApi::class, androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.metrolist.android.veloce

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.android.LocalMiniPlayerBottomInset
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.playback.PlayerConnection
import com.metrolist.shared.api.lyrics.LyricsClient
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.veloce_auto_ambient
import com.metrolist.shared.generated.resources.veloce_auto_firefly
import com.metrolist.shared.generated.resources.veloce_auto_full_blur
import com.metrolist.shared.generated.resources.veloce_auto_gradient
import com.metrolist.shared.generated.resources.veloce_auto_subtle
import com.metrolist.shared.generated.resources.veloce_backdrop_style_title
import com.metrolist.shared.generated.resources.veloce_fs_align_center
import com.metrolist.shared.generated.resources.veloce_fs_align_left
import com.metrolist.shared.generated.resources.veloce_fs_align_right
import com.metrolist.shared.generated.resources.veloce_fs_align_start
import com.metrolist.shared.generated.resources.veloce_fs_anim_fade
import com.metrolist.shared.generated.resources.veloce_fs_anim_karaoke
import com.metrolist.shared.generated.resources.veloce_fs_anim_scale
import com.metrolist.shared.generated.resources.veloce_fs_anim_slide
import com.metrolist.shared.generated.resources.veloce_fs_controls_align
import com.metrolist.shared.generated.resources.veloce_fs_controls_orientation
import com.metrolist.shared.generated.resources.veloce_fs_controls_title
import com.metrolist.shared.generated.resources.veloce_fs_cover_bg
import com.metrolist.shared.generated.resources.veloce_fs_cover_hidden
import com.metrolist.shared.generated.resources.veloce_fs_cover_left
import com.metrolist.shared.generated.resources.veloce_fs_cover_placement
import com.metrolist.shared.generated.resources.veloce_fs_cover_size
import com.metrolist.shared.generated.resources.veloce_fs_cover_top
import com.metrolist.shared.generated.resources.veloce_fs_depth_blur
import com.metrolist.shared.generated.resources.veloce_fs_depth_blur_desc
import com.metrolist.shared.generated.resources.veloce_fs_detach_theme
import com.metrolist.shared.generated.resources.veloce_fs_detach_theme_desc
import com.metrolist.shared.generated.resources.veloce_fs_font_size
import com.metrolist.shared.generated.resources.veloce_fs_glow_intensity
import com.metrolist.shared.generated.resources.veloce_fs_immersive_bars
import com.metrolist.shared.generated.resources.veloce_fs_immersive_bars_desc
import com.metrolist.shared.generated.resources.veloce_fs_inactive_opacity
import com.metrolist.shared.generated.resources.veloce_fs_lyrics_align
import com.metrolist.shared.generated.resources.veloce_fs_orient_horizontal
import com.metrolist.shared.generated.resources.veloce_fs_orient_vertical
import com.metrolist.shared.generated.resources.veloce_fs_preset_cinematic
import com.metrolist.shared.generated.resources.veloce_fs_preset_minimal
import com.metrolist.shared.generated.resources.veloce_fs_preset_poster
import com.metrolist.shared.generated.resources.veloce_fs_preset_spotlight
import com.metrolist.shared.generated.resources.veloce_fs_preset_studio
import com.metrolist.shared.generated.resources.veloce_fs_preset_vinyl
import com.metrolist.shared.generated.resources.veloce_fs_presets_hint
import com.metrolist.shared.generated.resources.veloce_fs_presets_title
import com.metrolist.shared.generated.resources.veloce_fs_preview_controls
import com.metrolist.shared.generated.resources.veloce_fs_preview_landscape
import com.metrolist.shared.generated.resources.veloce_fs_preview_portrait
import com.metrolist.shared.generated.resources.veloce_fs_scene_aurora
import com.metrolist.shared.generated.resources.veloce_fs_scene_cassette
import com.metrolist.shared.generated.resources.veloce_fs_scene_classic
import com.metrolist.shared.generated.resources.veloce_fs_scene_cosmic
import com.metrolist.shared.generated.resources.veloce_fs_scene_grain
import com.metrolist.shared.generated.resources.veloce_fs_scene_lava
import com.metrolist.shared.generated.resources.veloce_fs_scene_rays
import com.metrolist.shared.generated.resources.veloce_fs_scene_soundwave
import com.metrolist.shared.generated.resources.veloce_fs_scene_title
import com.metrolist.shared.generated.resources.veloce_fs_scene_vinyl
import com.metrolist.shared.generated.resources.veloce_fs_text_anim
import com.metrolist.shared.generated.resources.veloce_lyrics_font_bold
import com.metrolist.shared.generated.resources.veloce_lyrics_font_modern
import com.metrolist.shared.generated.resources.veloce_lyrics_font_serif
import com.metrolist.shared.generated.resources.veloce_lyrics_font_title
import com.metrolist.shared.generated.resources.veloce_lyrics_fullscreen_section
import com.metrolist.shared.generated.resources.veloce_lyrics_shared_desc
import com.metrolist.shared.generated.resources.veloce_lyrics_shared_section
import com.metrolist.shared.generated.resources.veloce_lyrics_skip_langs
import com.metrolist.shared.generated.resources.veloce_lyrics_skip_langs_desc
import com.metrolist.shared.generated.resources.veloce_lyrics_target_auto
import com.metrolist.shared.generated.resources.veloce_lyrics_target_lang
import com.metrolist.shared.generated.resources.veloce_lyrics_translation_section
import com.metrolist.shared.generated.resources.veloce_preview_hide
import com.metrolist.shared.generated.resources.veloce_preview_show
import com.metrolist.shared.generated.resources.veloce_surface_acrylic
import com.metrolist.shared.generated.resources.veloce_surface_amoled
import com.metrolist.shared.generated.resources.veloce_surface_clay
import com.metrolist.shared.generated.resources.veloce_surface_engine_title
import com.metrolist.shared.generated.resources.veloce_surface_frosted
import com.metrolist.shared.generated.resources.veloce_surface_liquid
import com.metrolist.shared.generated.resources.veloce_surface_prism
import com.metrolist.shared.generated.resources.veloce_surface_real_liquid
import com.metrolist.shared.generated.resources.veloce_surface_solid
import com.metrolist.shared.generated.resources.veloce_surface_titanium
import com.metrolist.shared.generated.resources.veloce_surface_velvet
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.VeloceAutoThemeStyle
import com.metrolist.shared.ui.theme.VeloceFullscreenControlsAlign
import com.metrolist.shared.ui.theme.VeloceFullscreenControlsOrientation
import com.metrolist.shared.ui.theme.VeloceFullscreenCoverPlacement
import com.metrolist.shared.ui.theme.VeloceFullscreenLyricsAlign
import com.metrolist.shared.ui.theme.VeloceFullscreenPreset
import com.metrolist.shared.ui.theme.VeloceFullscreenTextAnim
import com.metrolist.shared.ui.theme.VeloceFullscreenVisualScene
import com.metrolist.shared.ui.theme.VeloceLyricsFontStyle
import com.metrolist.shared.ui.theme.VeloceSurfaceStyle
import com.metrolist.shared.ui.theme.VeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Dedicated settings page for Full-Screen Ambient Lyrics with a pinned live preview
 * supporting both Portrait and Landscape orientations for the currently playing song.
 */
@Composable
fun VeloceFullscreenLyricsSettingsPage() {
    val settings = Settings.shared
    val layoutSpec = LocalVeloceLayoutSpec.current
    val baseThemeState = LocalVeloceThemeState.current
    val effectiveTheme = resolveFullscreenLyricsTheme(baseThemeState, settings)
    val playerConnection: PlayerConnection? = LocalPlayerConnection.current
    val lyricsClient: LyricsClient = koinInject()
    val bottomInset = LocalMiniPlayerBottomInset.current

    val currentSong by playerConnection?.currentSong?.collectAsState(initial = null)
        ?: remember { mutableStateOf(null) }
    val isPlaying by playerConnection?.isPlaying?.collectAsState()
        ?: remember { mutableStateOf(true) }
    val currentPositionMs by playerConnection?.currentPosition?.collectAsState()
        ?: remember { mutableStateOf(24_000L) }

    val previewSong =
        currentSong
            ?: SongItem(
                id = "veloce_fs_preview",
                title = "Midnight Horizon",
                artists = emptyList(),
                album = null,
                thumbnail = null,
            )

    var previewLyrics by remember(previewSong.id) {
        mutableStateOf(VeloceLyricsCache.get(previewSong))
    }
    LaunchedEffect(previewSong.id) {
        if (previewSong.id != "veloce_fs_preview" && previewLyrics == null) {
            previewLyrics = VeloceLyricsCache.prefetch(lyricsClient, previewSong)
        }
    }

    val sampleLines =
        remember {
            VeloceLyricsParser
                .parse(
                    """
                    [00:00.00]Drift into the neon night
                    [00:05.00]Every echo turns to light
                    [00:10.00]Floating on the quiet sound
                    [00:15.00]Lost inside the ambient glow
                    """.trimIndent(),
                ).lines
        }
    val previewLines = previewLyrics?.lines?.takeIf { it.isNotEmpty() } ?: sampleLines
    val previewIsSynced = if (previewLyrics?.lines?.isNotEmpty() == true) previewLyrics?.isSynced == true else true
    val smoothLivePos = rememberSmoothPlaybackPositionMs(currentPositionMs, isPlaying)
    var demoClockMs by remember { mutableStateOf(6_500L) }
    LaunchedEffect(previewLyrics?.lines?.isEmpty()) {
        if (previewLyrics?.lines.isNullOrEmpty()) {
            while (true) {
                kotlinx.coroutines.delay(50L)
                demoClockMs = (demoClockMs + 50L) % 20_000L
            }
        }
    }
    val previewPos = if (previewLyrics?.lines?.isNotEmpty() == true) smoothLivePos else demoClockMs

    var previewLandscape by remember(layoutSpec.isTablet) { mutableStateOf(layoutSpec.isTablet) }
    var previewShowControls by remember { mutableStateOf(true) }
    var showPreviewCard by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()
    val previewAspect by animateFloatAsState(
        targetValue = if (previewLandscape) 1.72f else 0.72f,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 260f),
        label = "fsPreviewAspect",
    )
    val useSideBySidePreview = layoutSpec.isTablet && layoutSpec.isLandscape

    val previewCardContent: @Composable (Modifier) -> Unit = { containerMod ->
        Column(
            modifier =
                containerMod
                    .veloceSurface(shape = RoundedCornerShape(16.dp), elevated = false, state = baseThemeState)
                    .background(baseThemeState.backgroundColor.copy(alpha = 0.76f), RoundedCornerShape(16.dp))
                    .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showPreviewCard) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                        SegmentedButton(
                            selected = !previewLandscape,
                            onClick = { previewLandscape = false },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            label = { Text(stringResource(Res.string.veloce_fs_preview_portrait), maxLines = 1) },
                        )
                        SegmentedButton(
                            selected = previewLandscape,
                            onClick = { previewLandscape = true },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            label = { Text(stringResource(Res.string.veloce_fs_preview_landscape), maxLines = 1) },
                        )
                    }
                    FilterChip(
                        selected = previewShowControls,
                        onClick = { previewShowControls = !previewShowControls },
                        label = { Text(stringResource(Res.string.veloce_fs_preview_controls), maxLines = 1) },
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.veloce_preview_show),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                }
                FilterChip(
                    selected = showPreviewCard,
                    onClick = { showPreviewCard = !showPreviewCard },
                    label = {
                        Text(
                            text = stringResource(if (showPreviewCard) Res.string.veloce_preview_hide else Res.string.veloce_preview_show),
                            maxLines = 1,
                        )
                    },
                )
            }

            AnimatedVisibility(
                visible = showPreviewCard,
                modifier = if (useSideBySidePreview && showPreviewCard) Modifier.weight(1f).fillMaxWidth() else Modifier,
            ) {
                Box(
                    modifier =
                        Modifier
                            .then(
                                when {
                                    useSideBySidePreview && previewLandscape ->
                                        Modifier.fillMaxSize()
                                    useSideBySidePreview ->
                                        Modifier.widthIn(max = 220.dp).fillMaxHeight()
                                    previewLandscape ->
                                        Modifier.widthIn(max = 290.dp).fillMaxWidth().aspectRatio(previewAspect)
                                    else ->
                                        Modifier.widthIn(max = 138.dp).height(172.dp)
                                },
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .veloceSurface(shape = RoundedCornerShape(16.dp), elevated = true, state = effectiveTheme)
                            .animateContentSize(),
                ) {
                    VeloceFullscreenLyricsStage(
                        song = previewSong,
                        isPlaying = isPlaying,
                        isLiked = true,
                        currentPositionMs = previewPos,
                        lines = previewLines,
                        translatedLines = null,
                        isSynced = previewIsSynced,
                        isLandscape = previewLandscape,
                        controlsVisible = previewShowControls,
                        hasMusicVideo = false,
                        isVideoModeActive = false,
                        isVideoModeResolving = false,
                        videoAspectRatio = 16f / 9f,
                        onSelectVideoMode = {},
                        videoSurfaceSlot = null,
                        themeState = effectiveTheme,
                        isPreview = true,
                        onRotateClick = { previewLandscape = !previewLandscape },
                        onExitClick = {},
                    )
                }
            }
        }
    }

    val settingsList: @Composable (Modifier) -> Unit = { listMod ->
    LazyColumn(
        state = listState,
        modifier = listMod,
        contentPadding = PaddingValues(bottom = bottomInset + 28.dp),
    ) {
        if (!useSideBySidePreview) {
            stickyHeader(key = "fs_live_preview") {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .background(baseThemeState.backgroundColor.copy(alpha = 0.90f))
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    previewCardContent(Modifier.fillMaxWidth())
                }
            }
        }

        // 0. Quick-Start Stage Templates (placed at the very top so they pre-fill cleanly before fine-tuning below)
        item(key = "fs_presets") {
            SectionCard(themeState = baseThemeState) {
                Text(stringResource(Res.string.veloce_fs_presets_title), color = baseThemeState.accentColor, fontWeight = FontWeight.Bold)
                Text(
                    text = stringResource(Res.string.veloce_fs_presets_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = baseThemeState.secondaryTextColor,
                )
                val presets =
                    listOf(
                        VeloceFullscreenPreset.CINEMATIC to stringResource(Res.string.veloce_fs_preset_cinematic),
                        VeloceFullscreenPreset.STUDIO_SPLIT to stringResource(Res.string.veloce_fs_preset_studio),
                        VeloceFullscreenPreset.POSTER to stringResource(Res.string.veloce_fs_preset_poster),
                        VeloceFullscreenPreset.MINIMAL_TYPO to stringResource(Res.string.veloce_fs_preset_minimal),
                        VeloceFullscreenPreset.VINYL_STAGE to stringResource(Res.string.veloce_fs_preset_vinyl),
                        VeloceFullscreenPreset.SPOTLIGHT to stringResource(Res.string.veloce_fs_preset_spotlight),
                    )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    presets.forEach { (preset, label) ->
                        FilterChip(
                            selected = settings.veloceFullscreenPreset == preset,
                            onClick = { settings.applyVeloceFullscreenPreset(preset) },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }

        // 1. Unified Lyrics & Karaoke Style (applies to BOTH normal player lyrics and Full-Screen Lyrics!)
        item(key = "fs_typography") {
            SectionCard(themeState = baseThemeState) {
                Text(
                    text = stringResource(Res.string.veloce_lyrics_shared_section),
                    color = baseThemeState.accentColor,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(Res.string.veloce_lyrics_shared_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = baseThemeState.secondaryTextColor,
                )

                Text(stringResource(Res.string.veloce_fs_text_anim), color = Color.White, fontWeight = FontWeight.SemiBold)
                val anims =
                    listOf(
                        VeloceFullscreenTextAnim.KARAOKE_GLOW to stringResource(Res.string.veloce_fs_anim_karaoke),
                        VeloceFullscreenTextAnim.SCALE_POP to stringResource(Res.string.veloce_fs_anim_scale),
                        VeloceFullscreenTextAnim.FLUID_SLIDE to stringResource(Res.string.veloce_fs_anim_slide),
                        VeloceFullscreenTextAnim.SOFT_FADE to stringResource(Res.string.veloce_fs_anim_fade),
                    )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    anims.forEach { (anim, label) ->
                        FilterChip(
                            selected = settings.veloceFullscreenTextAnim == anim,
                            onClick = { settings.veloceFullscreenTextAnim = anim },
                            label = { Text(label) },
                        )
                    }
                }

                Text(stringResource(Res.string.veloce_fs_lyrics_align), color = Color.White, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.veloceFullscreenLyricsAlign == VeloceFullscreenLyricsAlign.CENTER,
                        onClick = { settings.veloceFullscreenLyricsAlign = VeloceFullscreenLyricsAlign.CENTER },
                        label = { Text(stringResource(Res.string.veloce_fs_align_center)) },
                    )
                    FilterChip(
                        selected = settings.veloceFullscreenLyricsAlign == VeloceFullscreenLyricsAlign.START,
                        onClick = { settings.veloceFullscreenLyricsAlign = VeloceFullscreenLyricsAlign.START },
                        label = { Text(stringResource(Res.string.veloce_fs_align_start)) },
                    )
                }

                Text(stringResource(Res.string.veloce_lyrics_font_title), color = Color.White, fontWeight = FontWeight.SemiBold)
                val fontStyles =
                    listOf(
                        VeloceLyricsFontStyle.MODERN to stringResource(Res.string.veloce_lyrics_font_modern),
                        VeloceLyricsFontStyle.EDITORIAL_SERIF to stringResource(Res.string.veloce_lyrics_font_serif),
                        VeloceLyricsFontStyle.BOLD_DISPLAY to stringResource(Res.string.veloce_lyrics_font_bold),
                    )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    fontStyles.forEach { (style, label) ->
                        FilterChip(
                            selected = settings.veloceLyricsFontStyle == style,
                            onClick = { settings.veloceLyricsFontStyle = style },
                            label = { Text(label) },
                        )
                    }
                }

                LabeledSlider(
                    label = stringResource(Res.string.veloce_fs_font_size),
                    valueText = "${(settings.veloceFullscreenFontScale * 100f).roundToInt()}%",
                    value = settings.veloceFullscreenFontScale,
                    range = 0.75f..1.45f,
                    onValueChange = { settings.veloceFullscreenFontScale = it },
                )

                LabeledSlider(
                    label = stringResource(Res.string.veloce_fs_glow_intensity),
                    valueText = "${(settings.veloceFullscreenGlowIntensity * 100f).roundToInt()}%",
                    value = settings.veloceFullscreenGlowIntensity,
                    range = 0f..1f,
                    onValueChange = { settings.veloceFullscreenGlowIntensity = it },
                )
                LabeledSlider(
                    label = stringResource(Res.string.veloce_fs_inactive_opacity),
                    valueText = "${(settings.veloceFullscreenInactiveAlpha * 100f).roundToInt()}%",
                    value = settings.veloceFullscreenInactiveAlpha,
                    range = 0.12f..0.75f,
                    onValueChange = { settings.veloceFullscreenInactiveAlpha = it },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(stringResource(Res.string.veloce_fs_depth_blur), color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = stringResource(Res.string.veloce_fs_depth_blur_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = baseThemeState.secondaryTextColor,
                        )
                    }
                    Switch(
                        checked = settings.veloceFullscreenDepthBlur,
                        onCheckedChange = { settings.veloceFullscreenDepthBlur = it },
                    )
                }
            }
        }

        // 2. Full-Screen Stage Layout Header + Visual Ambiance Scenes + 6 Presets
        item(key = "fs_stage_hdr") {
            Text(
                text = stringResource(Res.string.veloce_lyrics_fullscreen_section),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = baseThemeState.accentColor,
                modifier = Modifier.padding(start = 18.dp, top = 8.dp, bottom = 2.dp),
            )
        }
        item(key = "fs_visual_scene") {
            SectionCard(themeState = baseThemeState) {
                Text(stringResource(Res.string.veloce_fs_scene_title), color = Color.White, fontWeight = FontWeight.Bold)
                val scenes =
                    listOf(
                        VeloceFullscreenVisualScene.CLASSIC to stringResource(Res.string.veloce_fs_scene_classic),
                        VeloceFullscreenVisualScene.AURORA_MESH to stringResource(Res.string.veloce_fs_scene_aurora),
                        VeloceFullscreenVisualScene.COSMIC_STARFIELD to stringResource(Res.string.veloce_fs_scene_cosmic),
                        VeloceFullscreenVisualScene.CINEMATIC_GRAIN to stringResource(Res.string.veloce_fs_scene_grain),
                        VeloceFullscreenVisualScene.VINYL_TURNTABLE to stringResource(Res.string.veloce_fs_scene_vinyl),
                        VeloceFullscreenVisualScene.RETRO_CASSETTE to stringResource(Res.string.veloce_fs_scene_cassette),
                        VeloceFullscreenVisualScene.LIQUID_LAVA to stringResource(Res.string.veloce_fs_scene_lava),
                        VeloceFullscreenVisualScene.SOUNDWAVE_HORIZON to stringResource(Res.string.veloce_fs_scene_soundwave),
                        VeloceFullscreenVisualScene.PRISM_RAYS to stringResource(Res.string.veloce_fs_scene_rays),
                    )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    scenes.forEach { (scene, label) ->
                        FilterChip(
                            selected = settings.veloceFullscreenVisualScene == scene,
                            onClick = { settings.veloceFullscreenVisualScene = scene },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }

        // Cover Placement & Size
        item(key = "fs_cover") {
            SectionCard(themeState = baseThemeState) {
                Text(stringResource(Res.string.veloce_fs_cover_placement), color = Color.White, fontWeight = FontWeight.SemiBold)
                val placements =
                    listOf(
                        VeloceFullscreenCoverPlacement.TOP to stringResource(Res.string.veloce_fs_cover_top),
                        VeloceFullscreenCoverPlacement.LEFT to stringResource(Res.string.veloce_fs_cover_left),
                        VeloceFullscreenCoverPlacement.BACKGROUND to stringResource(Res.string.veloce_fs_cover_bg),
                        VeloceFullscreenCoverPlacement.HIDDEN to stringResource(Res.string.veloce_fs_cover_hidden),
                    )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    placements.forEach { (place, label) ->
                        FilterChip(
                            selected = settings.veloceFullscreenCoverPlacement == place,
                            onClick = { settings.veloceFullscreenCoverPlacement = place },
                            label = { Text(label) },
                        )
                    }
                }
                if (settings.veloceFullscreenCoverPlacement == VeloceFullscreenCoverPlacement.TOP ||
                    settings.veloceFullscreenCoverPlacement == VeloceFullscreenCoverPlacement.LEFT
                ) {
                    LabeledSlider(
                        label = stringResource(Res.string.veloce_fs_cover_size),
                        valueText = "${(settings.veloceFullscreenCoverScale * 100f).roundToInt()}%",
                        value = settings.veloceFullscreenCoverScale,
                        range = 0.65f..1.35f,
                        onValueChange = { settings.veloceFullscreenCoverScale = it },
                    )
                }
            }
        }

        // Controls Dock Position & Orientation
        item(key = "fs_controls") {
            SectionCard(themeState = baseThemeState) {
                Text(stringResource(Res.string.veloce_fs_controls_title), color = Color.White, fontWeight = FontWeight.Bold)
                Text(stringResource(Res.string.veloce_fs_controls_align), color = Color.White, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.veloceFullscreenControlsAlign == VeloceFullscreenControlsAlign.LEFT,
                        onClick = { settings.veloceFullscreenControlsAlign = VeloceFullscreenControlsAlign.LEFT },
                        label = { Text(stringResource(Res.string.veloce_fs_align_left)) },
                    )
                    FilterChip(
                        selected = settings.veloceFullscreenControlsAlign == VeloceFullscreenControlsAlign.CENTER,
                        onClick = { settings.veloceFullscreenControlsAlign = VeloceFullscreenControlsAlign.CENTER },
                        label = { Text(stringResource(Res.string.veloce_fs_align_center)) },
                    )
                    FilterChip(
                        selected = settings.veloceFullscreenControlsAlign == VeloceFullscreenControlsAlign.RIGHT,
                        onClick = { settings.veloceFullscreenControlsAlign = VeloceFullscreenControlsAlign.RIGHT },
                        label = { Text(stringResource(Res.string.veloce_fs_align_right)) },
                    )
                }

                Text(stringResource(Res.string.veloce_fs_controls_orientation), color = Color.White, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.veloceFullscreenControlsOrientation == VeloceFullscreenControlsOrientation.HORIZONTAL,
                        onClick = { settings.veloceFullscreenControlsOrientation = VeloceFullscreenControlsOrientation.HORIZONTAL },
                        label = { Text(stringResource(Res.string.veloce_fs_orient_horizontal)) },
                    )
                    FilterChip(
                        selected = settings.veloceFullscreenControlsOrientation == VeloceFullscreenControlsOrientation.VERTICAL,
                        onClick = { settings.veloceFullscreenControlsOrientation = VeloceFullscreenControlsOrientation.VERTICAL },
                        label = { Text(stringResource(Res.string.veloce_fs_orient_vertical)) },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(stringResource(Res.string.veloce_fs_immersive_bars), color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(
                            stringResource(Res.string.veloce_fs_immersive_bars_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = baseThemeState.secondaryTextColor,
                        )
                    }
                    Switch(
                        checked = settings.veloceFullscreenImmersiveBars,
                        onCheckedChange = { settings.veloceFullscreenImmersiveBars = it },
                    )
                }
            }
        }

        // Theme Detach Toggle + Independent Backdrop & Surface
        item(key = "fs_theme_detach") {
            SectionCard(themeState = baseThemeState) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(stringResource(Res.string.veloce_fs_detach_theme), color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(
                            stringResource(Res.string.veloce_fs_detach_theme_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = baseThemeState.secondaryTextColor,
                        )
                    }
                    Switch(
                        checked = settings.veloceFullscreenCustomThemeEnabled,
                        onCheckedChange = { settings.veloceFullscreenCustomThemeEnabled = it },
                    )
                }

                AnimatedVisibility(visible = settings.veloceFullscreenCustomThemeEnabled) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(stringResource(Res.string.veloce_backdrop_style_title), color = Color.White, fontWeight = FontWeight.SemiBold)
                        val backdrops =
                            listOf(
                                VeloceAutoThemeStyle.SUBTLE_TINT to stringResource(Res.string.veloce_auto_subtle),
                                VeloceAutoThemeStyle.RICH_GRADIENT to stringResource(Res.string.veloce_auto_gradient),
                                VeloceAutoThemeStyle.AMBIENT_GLOW to stringResource(Res.string.veloce_auto_ambient),
                                VeloceAutoThemeStyle.FULL_BLUR_BACKDROP to stringResource(Res.string.veloce_auto_full_blur),
                                VeloceAutoThemeStyle.FIREFLY to stringResource(Res.string.veloce_auto_firefly),
                            )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            backdrops.forEach { (style, label) ->
                                FilterChip(
                                    selected = settings.veloceFullscreenAutoThemeStyle == style,
                                    onClick = { settings.veloceFullscreenAutoThemeStyle = style },
                                    label = { Text(label) },
                                )
                            }
                        }

                        Text(stringResource(Res.string.veloce_surface_engine_title), color = Color.White, fontWeight = FontWeight.SemiBold)
                        val surfaces =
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
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            surfaces.forEach { (style, label) ->
                                FilterChip(
                                    selected = settings.veloceFullscreenSurfaceStyle == style,
                                    onClick = { settings.veloceFullscreenSurfaceStyle = style },
                                    label = { Text(label) },
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Lyrics Translation Settings (grouped logically with Lyrics & Karaoke)
        item(key = "lyrics_translation_section") {
            val translationLangOptions =
                remember {
                    listOf("tr", "en", "de", "es", "fr", "it", "ru", "ja", "ko", "ar", "pt").map { code ->
                        val loc = Locale.forLanguageTag(code)
                        code to loc.getDisplayLanguage(loc).replaceFirstChar { it.uppercase(loc) }
                    }
                }
            val excludedRaw = settings.veloceLyricsExcludedLangs
            val excludedSet = remember(excludedRaw) { settings.getVeloceLyricsExcludedLangs() }
            SectionCard(themeState = baseThemeState) {
                Text(
                    text = stringResource(Res.string.veloce_lyrics_translation_section),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = baseThemeState.accentColor,
                )
                Text(
                    text = stringResource(Res.string.veloce_lyrics_target_lang),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    VeloceThemeChip(
                        label = stringResource(Res.string.veloce_lyrics_target_auto),
                        selected = settings.veloceLyricsTargetLang.equals("AUTO", ignoreCase = true),
                        themeState = baseThemeState,
                        onClick = { settings.veloceLyricsTargetLang = "AUTO" },
                    )
                    translationLangOptions.forEach { (code, name) ->
                        VeloceThemeChip(
                            label = name,
                            selected = settings.veloceLyricsTargetLang.equals(code, ignoreCase = true),
                            themeState = baseThemeState,
                            onClick = { settings.veloceLyricsTargetLang = code },
                        )
                    }
                }
                Text(
                    text = stringResource(Res.string.veloce_lyrics_skip_langs),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                )
                Text(
                    text = stringResource(Res.string.veloce_lyrics_skip_langs_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = baseThemeState.secondaryTextColor,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    translationLangOptions.forEach { (code, name) ->
                        VeloceThemeChip(
                            label = name,
                            selected = code in excludedSet,
                            themeState = baseThemeState,
                            onClick = { settings.toggleVeloceLyricsExcludedLang(code) },
                        )
                    }
                }
            }
        }
    }
    }

    if (useSideBySidePreview) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Horizontal Preview Card (45% height when expanded)
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .then(if (showPreviewCard) Modifier.weight(0.45f) else Modifier)
                        .animateContentSize(),
            ) {
                previewCardContent(if (showPreviewCard) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
            }
            // Bottom Separate Scrollable Settings Card (55% height when preview expanded)
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .weight(if (showPreviewCard) 0.55f else 1f)
                        .veloceSurface(shape = RoundedCornerShape(18.dp), elevated = false, state = baseThemeState)
                        .clip(RoundedCornerShape(18.dp)),
            ) {
                settingsList(Modifier.fillMaxSize())
            }
        }
    } else {
        settingsList(Modifier.fillMaxSize())
    }
}

@Composable
private fun SectionCard(
    themeState: VeloceThemeState,
    content: @Composable () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .veloceSurface(shape = RoundedCornerShape(14.dp), state = themeState)
                .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        content()
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}
