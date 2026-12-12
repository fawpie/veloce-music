@file:OptIn(ExperimentalLayoutApi::class)

package com.metrolist.android.veloce

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import com.metrolist.android.BuildConfig
import com.metrolist.android.extensions.findActivity
import com.metrolist.android.locale.AppLocale
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.shared.api.lyrics.LyricsClient
import com.metrolist.shared.settings.MusicVideoQuality
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.audio_normalization
import com.metrolist.shared.generated.resources.audio_quality
import com.metrolist.shared.generated.resources.audio_quality_auto
import com.metrolist.shared.generated.resources.audio_quality_high
import com.metrolist.shared.generated.resources.audio_quality_low
import com.metrolist.shared.generated.resources.auto_load_more
import com.metrolist.shared.generated.resources.quality_guard_allow_omv
import com.metrolist.shared.generated.resources.quality_guard_artist_diversity
import com.metrolist.shared.generated.resources.quality_guard_blacklist_enabled
import com.metrolist.shared.generated.resources.quality_guard_duration_enabled
import com.metrolist.shared.generated.resources.quality_guard_enabled
import com.metrolist.shared.generated.resources.quality_guard_min_likes
import com.metrolist.shared.generated.resources.quality_guard_min_views
import com.metrolist.shared.generated.resources.quality_guard_official_atv_only
import com.metrolist.shared.generated.resources.skip_silence
import com.metrolist.shared.generated.resources.veloce_account_sign_in
import com.metrolist.shared.generated.resources.veloce_account_signed_in_desc
import com.metrolist.shared.generated.resources.veloce_auto_ambient
import com.metrolist.shared.generated.resources.veloce_auto_firefly
import com.metrolist.shared.generated.resources.veloce_auto_full_blur
import com.metrolist.shared.generated.resources.veloce_auto_gradient
import com.metrolist.shared.generated.resources.veloce_auto_subtle
import com.metrolist.shared.generated.resources.veloce_backdrop_style_title
import com.metrolist.shared.generated.resources.veloce_battery_saver_master
import com.metrolist.shared.generated.resources.veloce_color_source_title
import com.metrolist.shared.generated.resources.veloce_corner_balanced
import com.metrolist.shared.generated.resources.veloce_corner_sharp
import com.metrolist.shared.generated.resources.veloce_corner_soft
import com.metrolist.shared.generated.resources.veloce_corner_style_title
import com.metrolist.shared.generated.resources.veloce_data_saver_disable_video
import com.metrolist.shared.generated.resources.veloce_data_saver_keep_video_mini
import com.metrolist.shared.generated.resources.veloce_data_saver_master
import com.metrolist.shared.generated.resources.veloce_data_saver_stop_autoload
import com.metrolist.shared.generated.resources.veloce_fs_align_center
import com.metrolist.shared.generated.resources.veloce_fs_align_start
import com.metrolist.shared.generated.resources.veloce_fs_anim_fade
import com.metrolist.shared.generated.resources.veloce_fs_anim_karaoke
import com.metrolist.shared.generated.resources.veloce_fs_anim_scale
import com.metrolist.shared.generated.resources.veloce_fs_anim_slide
import com.metrolist.shared.generated.resources.veloce_fs_cover_bg
import com.metrolist.shared.generated.resources.veloce_fs_cover_hidden
import com.metrolist.shared.generated.resources.veloce_fs_cover_left
import com.metrolist.shared.generated.resources.veloce_fs_cover_placement
import com.metrolist.shared.generated.resources.veloce_fs_cover_top
import com.metrolist.shared.generated.resources.veloce_fs_depth_blur
import com.metrolist.shared.generated.resources.veloce_fs_lyrics_align
import com.metrolist.shared.generated.resources.veloce_fs_preset_cinematic
import com.metrolist.shared.generated.resources.veloce_fs_preset_minimal
import com.metrolist.shared.generated.resources.veloce_fs_preset_poster
import com.metrolist.shared.generated.resources.veloce_fs_preset_spotlight
import com.metrolist.shared.generated.resources.veloce_fs_preset_studio
import com.metrolist.shared.generated.resources.veloce_fs_preset_vinyl
import com.metrolist.shared.generated.resources.veloce_fs_presets_hint
import com.metrolist.shared.generated.resources.veloce_fs_presets_title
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
import com.metrolist.shared.generated.resources.veloce_gesture_artwork_skip
import com.metrolist.shared.generated.resources.veloce_gesture_close_pane
import com.metrolist.shared.generated.resources.veloce_gesture_collapse_player
import com.metrolist.shared.generated.resources.veloce_gesture_double_tap_like
import com.metrolist.shared.generated.resources.veloce_gesture_off
import com.metrolist.shared.generated.resources.veloce_gesture_profile_phone
import com.metrolist.shared.generated.resources.veloce_gesture_profile_tablet
import com.metrolist.shared.generated.resources.veloce_gesture_song_swipe
import com.metrolist.shared.generated.resources.veloce_gesture_swipe_up_action
import com.metrolist.shared.generated.resources.veloce_gesture_tablet_bar_expand
import com.metrolist.shared.generated.resources.veloce_gesture_tablet_bar_swipe
import com.metrolist.shared.generated.resources.veloce_glass_opacity
import com.metrolist.shared.generated.resources.veloce_layout_mode_auto
import com.metrolist.shared.generated.resources.veloce_layout_mode_phone
import com.metrolist.shared.generated.resources.veloce_layout_mode_section
import com.metrolist.shared.generated.resources.veloce_layout_mode_tablet
import com.metrolist.shared.generated.resources.veloce_light_balanced
import com.metrolist.shared.generated.resources.veloce_light_center_spot
import com.metrolist.shared.generated.resources.veloce_light_distribution_title
import com.metrolist.shared.generated.resources.veloce_light_dual_rim
import com.metrolist.shared.generated.resources.veloce_light_left_shine
import com.metrolist.shared.generated.resources.veloce_light_top_glow
import com.metrolist.shared.generated.resources.veloce_like_style_spotify
import com.metrolist.shared.generated.resources.veloce_like_style_ytmusic
import com.metrolist.shared.generated.resources.veloce_lyrics_font_bold
import com.metrolist.shared.generated.resources.veloce_lyrics_font_modern
import com.metrolist.shared.generated.resources.veloce_lyrics_font_serif
import com.metrolist.shared.generated.resources.veloce_lyrics_font_title
import com.metrolist.shared.generated.resources.veloce_mix_cinematic
import com.metrolist.shared.generated.resources.veloce_mix_dj
import com.metrolist.shared.generated.resources.veloce_mix_off
import com.metrolist.shared.generated.resources.veloce_mix_radio
import com.metrolist.shared.generated.resources.veloce_mix_section
import com.metrolist.shared.generated.resources.veloce_mix_smooth
import com.metrolist.shared.generated.resources.veloce_mix_vdip
import com.metrolist.shared.generated.resources.veloce_nav_bar_docked
import com.metrolist.shared.generated.resources.veloce_nav_bar_docked_side
import com.metrolist.shared.generated.resources.veloce_nav_bar_floating
import com.metrolist.shared.generated.resources.veloce_nav_bar_style
import com.metrolist.shared.generated.resources.veloce_ob_back
import com.metrolist.shared.generated.resources.veloce_ob_customize_cta
import com.metrolist.shared.generated.resources.veloce_ob_quick_skip
import com.metrolist.shared.generated.resources.veloce_ob_step_colors
import com.metrolist.shared.generated.resources.veloce_ob_step_gestures
import com.metrolist.shared.generated.resources.veloce_ob_step_interface
import com.metrolist.shared.generated.resources.veloce_ob_step_lyrics
import com.metrolist.shared.generated.resources.veloce_ob_step_playback
import com.metrolist.shared.generated.resources.veloce_ob_step_surface
import com.metrolist.shared.generated.resources.veloce_ob_welcome_subtitle
import com.metrolist.shared.generated.resources.veloce_ob_welcome_title
import com.metrolist.shared.generated.resources.veloce_onboarding_next
import com.metrolist.shared.generated.resources.veloce_onboarding_skip
import com.metrolist.shared.generated.resources.veloce_onboarding_start
import com.metrolist.shared.generated.resources.veloce_onboarding_step
import com.metrolist.shared.generated.resources.veloce_outline_accent
import com.metrolist.shared.generated.resources.veloce_outline_enabled
import com.metrolist.shared.generated.resources.veloce_outline_gradient
import com.metrolist.shared.generated.resources.veloce_outline_white
import com.metrolist.shared.generated.resources.veloce_player_like_style
import com.metrolist.shared.generated.resources.veloce_preset_amoled
import com.metrolist.shared.generated.resources.veloce_preset_bakir
import com.metrolist.shared.generated.resources.veloce_preset_buz
import com.metrolist.shared.generated.resources.veloce_preset_kehribar
import com.metrolist.shared.generated.resources.veloce_preset_lavanta
import com.metrolist.shared.generated.resources.veloce_preset_okyanus
import com.metrolist.shared.generated.resources.veloce_preset_siber
import com.metrolist.shared.generated.resources.veloce_preset_turkuaz
import com.metrolist.shared.generated.resources.veloce_preset_yakut
import com.metrolist.shared.generated.resources.veloce_preset_zumrut
import com.metrolist.shared.generated.resources.veloce_seekbar_elastic
import com.metrolist.shared.generated.resources.veloce_seekbar_shimmer
import com.metrolist.shared.generated.resources.veloce_seekbar_static
import com.metrolist.shared.generated.resources.veloce_seekbar_style
import com.metrolist.shared.generated.resources.veloce_seekbar_thumb
import com.metrolist.shared.generated.resources.veloce_seekbar_thumbless
import com.metrolist.shared.generated.resources.veloce_tab_lyrics
import com.metrolist.shared.generated.resources.veloce_tab_queue
import com.metrolist.shared.generated.resources.veloce_source_album
import com.metrolist.shared.generated.resources.veloce_source_custom
import com.metrolist.shared.generated.resources.veloce_source_preset
import com.metrolist.shared.generated.resources.veloce_surface_acrylic
import com.metrolist.shared.generated.resources.veloce_surface_amoled
import com.metrolist.shared.generated.resources.veloce_surface_clay
import com.metrolist.shared.generated.resources.veloce_surface_engine_title
import com.metrolist.shared.generated.resources.veloce_surface_frosted
import com.metrolist.shared.generated.resources.veloce_surface_liquid
import com.metrolist.shared.generated.resources.veloce_surface_prism
import com.metrolist.shared.generated.resources.veloce_surface_real_liquid
import com.metrolist.shared.generated.resources.veloce_surface_solid
import com.metrolist.shared.generated.resources.veloce_surface_tint
import com.metrolist.shared.generated.resources.veloce_surface_titanium
import com.metrolist.shared.generated.resources.veloce_surface_velvet
import com.metrolist.shared.generated.resources.veloce_system_section_language
import com.metrolist.shared.generated.resources.veloce_vibrancy_balanced
import com.metrolist.shared.generated.resources.veloce_vibrancy_pastel
import com.metrolist.shared.generated.resources.veloce_vibrancy_title
import com.metrolist.shared.generated.resources.veloce_vibrancy_vivid
import com.metrolist.shared.generated.resources.veloce_video_color_auto
import com.metrolist.shared.generated.resources.veloce_video_quality
import com.metrolist.shared.generated.resources.veloce_video_quality_auto
import com.metrolist.shared.generated.resources.veloce_video_skip_non_video
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.VeloceAutoThemeStyle
import com.metrolist.shared.ui.theme.VeloceBackdrop
import com.metrolist.shared.ui.theme.VeloceColorSource
import com.metrolist.shared.ui.theme.VeloceColorVibrancy
import com.metrolist.shared.ui.theme.VeloceCornerStyle
import com.metrolist.shared.ui.theme.VeloceFullscreenCoverPlacement
import com.metrolist.shared.ui.theme.VeloceFullscreenLyricsAlign
import com.metrolist.shared.ui.theme.VeloceFullscreenPreset
import com.metrolist.shared.ui.theme.VeloceFullscreenTextAnim
import com.metrolist.shared.ui.theme.VeloceFullscreenVisualScene
import com.metrolist.shared.ui.theme.VeloceGlassLightMode
import com.metrolist.shared.ui.theme.VeloceLayoutModeOverride
import com.metrolist.shared.ui.theme.VeloceLyricsFontStyle
import com.metrolist.shared.ui.theme.VeloceMixMode
import com.metrolist.shared.ui.theme.VeloceNavBarStyle
import com.metrolist.shared.ui.theme.VeloceOutlineStyle
import com.metrolist.shared.ui.theme.VelocePlayerLikeStyle
import com.metrolist.shared.ui.theme.VelocePlayerSwipeUpAction
import com.metrolist.shared.ui.theme.VeloceSeekBarGradientMode
import com.metrolist.shared.ui.theme.VeloceSeekBarStyle
import com.metrolist.shared.ui.theme.VeloceSurfaceStyle
import com.metrolist.shared.ui.theme.VeloceThemePreset
import com.metrolist.shared.ui.theme.VeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Full 7-step interactive Veloce Onboarding & Setup Wizard:
 * - Step 0: Welcome + 6-language selector + "Quick Start (Curated Preset)" or "Start Customizing".
 * - Steps 1–6: Streams a live timeless vocal preview song ("Fly Me To The Moon") with synced lyrics
 *   (falling back seamlessly to built-in synced lyrics if offline) and presents a 45% live preview card
 *   on top + a 55% scrollable configuration card underneath so users tailor every visual & audio detail
 *   before entering the app.
 */
@Composable
fun VeloceOnboardingScreen(
    onFinished: () -> Unit,
    onOpenLogin: () -> Unit = {},
) {
    val context = LocalContext.current
    val settings = Settings.shared
    val themeState = LocalVeloceThemeState.current
    val layoutSpec = LocalVeloceLayoutSpec.current
    val playerConnection = LocalPlayerConnection.current
    val lyricsClient: LyricsClient = koinInject()

    val currentSong by playerConnection?.currentSong?.collectAsState(initial = null)
        ?: remember { mutableStateOf(null) }
    val isPlaying by playerConnection?.isPlaying?.collectAsState()
        ?: remember { mutableStateOf(false) }
    val progress by playerConnection?.progress?.collectAsState()
        ?: remember { mutableStateOf(0.35f) }
    val currentPosMs by playerConnection?.currentPosition?.collectAsState()
        ?: remember { mutableLongStateOf(0L) }

    val totalSteps = 7
    var step by rememberSaveable { mutableIntStateOf(0) }
    var demoAudioStarted by rememberSaveable { mutableStateOf(false) }
    var demoMuted by rememberSaveable { mutableStateOf(false) }
    var selectedLangTag by remember { mutableStateOf(settings.appLanguage) }

    // Always open Welcome in Automatic device layout mode so tablets & phones detect natively
    LaunchedEffect(Unit) {
        if (settings.veloceLayoutModeOverride != VeloceLayoutModeOverride.AUTO) {
            settings.veloceLayoutModeOverride = VeloceLayoutModeOverride.AUTO
        }
    }

    // Start the timeless vocal preview track once user enters the customization steps (Step 1+)
    LaunchedEffect(step, demoMuted) {
        if (step >= 1 && !demoAudioStarted && !demoMuted && playerConnection != null) {
            demoAudioStarted = true
            if (playerConnection.currentSong.value == null) {
                val track: SongItem? =
                    withContext(Dispatchers.IO) {
                        runCatching {
                            GlobalYouTubeRepository.instance
                                .search("Frank Sinatra Fly Me To The Moon", recordSearchHistory = false)
                                .filterIsInstance<SongItem>()
                                .firstOrNull()
                        }.getOrNull()
                    }
                if (track != null && playerConnection.currentSong.value == null) {
                    playerConnection.playSong(track, "")
                }
            }
        }
    }

    val previewSong =
        currentSong
            ?: SongItem(
                id = "veloce_ob_demo",
                title = "Fly Me To The Moon",
                artists = emptyList(),
                album = null,
                thumbnail = null,
            )

    var realLyrics by remember(previewSong.id) { mutableStateOf(VeloceLyricsCache.get(previewSong)) }
    LaunchedEffect(previewSong.id) {
        if (previewSong.id != "veloce_ob_demo" && realLyrics == null) {
            realLyrics = VeloceLyricsCache.prefetch(lyricsClient, previewSong)
        }
    }

    val fallbackSyncedLines =
        remember {
            VeloceLyricsParser
                .parse(
                    """
                    [00:00.00]Fly me to the moon
                    [00:04.20]Let me play among the stars
                    [00:08.50]Let me see what spring is like
                    [00:12.80]On Jupiter and Mars
                    [00:17.20]In other words, hold my hand
                    [00:21.50]In other words, baby, kiss me
                    """.trimIndent(),
                ).lines
        }
    val hasRealSynced = realLyrics?.lines?.isNotEmpty() == true
    val previewLines = if (hasRealSynced) realLyrics!!.lines else fallbackSyncedLines
    val previewSynced = if (hasRealSynced) realLyrics!!.isSynced else true
    val smoothLivePos = rememberSmoothPlaybackPositionMs(currentPosMs, isPlaying)
    var demoClockMs by remember { mutableLongStateOf(4_500L) }
    LaunchedEffect(hasRealSynced) {
        if (!hasRealSynced) {
            while (true) {
                delay(55L)
                demoClockMs = (demoClockMs + 55L) % 26_000L
            }
        }
    }
    val effectivePreviewPos = if (hasRealSynced) smoothLivePos else demoClockMs
    val effectiveProgress = if (currentSong != null) progress else (demoClockMs / 26_000f).coerceIn(0f, 1f)

    val stageTheme = resolveFullscreenLyricsTheme(themeState, settings)
    val cardRadius = themeState.cornerStyle.panelDp.dp

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .zIndex(100f)
                .background(themeState.backgroundColor)
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(PointerEventPass.Main).changes.forEach { change ->
                                if (!change.isConsumed) change.consume()
                            }
                        }
                    }
                },
    ) {
        VeloceBackdrop(
            artworkUrl = previewSong.displayThumbnailUrl,
            isPlaying = isPlaying || step >= 1,
            state = themeState,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x18000000),
                                Color(0x0A000000),
                                Color(0x28000000),
                            ),
                        ),
                    ),
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = if (layoutSpec.isTablet) 24.dp else 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Top Bar: Step Indicator + Live Audio Mute Toggle + Skip (Curated Preset)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.veloce_onboarding_step, step + 1, totalSteps),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = themeState.accentColor,
                    )
                    if (step >= 1 && playerConnection != null) {
                        Box(
                            modifier =
                                Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.10f))
                                    .clickable {
                                        demoMuted = !demoMuted
                                        if (demoMuted) {
                                            if (playerConnection.isPlaying.value) playerConnection.togglePlayPause()
                                        } else {
                                            playerConnection.play()
                                        }
                                    }.padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = if (isPlaying && !demoMuted) VeloceIcons.Pause else VeloceIcons.Play,
                                    contentDescription = null,
                                    tint = themeState.accentColor,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = previewSong.title,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White.copy(alpha = 0.88f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 160.dp),
                                )
                            }
                        }
                    }
                }
                TextButton(
                    onClick = {
                        if (step == 0) {
                            settings.applyVeloceCuratedDefaultPreset()
                        }
                        onFinished()
                    },
                ) {
                    Text(
                        text = stringResource(Res.string.veloce_onboarding_skip),
                        color = Color.White.copy(alpha = 0.78f),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            // Main Step Content
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "onboardingStepContent",
                ) { activeStep ->
                    if (activeStep == 0) {
                        // STEP 0: Welcome Hero + Dynamic 6-Language Selector + Quick Skip vs Start Customizing
                        val languageTags =
                            remember {
                                listOf(AppLocale.SYSTEM) +
                                    BuildConfig.VELOCE_LANGUAGE_TAGS
                                        .split(",")
                                        .map { it.trim() }
                                        .filter { it.isNotBlank() }
                            }
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                modifier =
                                    Modifier
                                        .widthIn(max = 640.dp)
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                        .veloceSurface(shape = RoundedCornerShape(cardRadius), elevated = true, state = themeState)
                                        .padding(horizontal = 24.dp, vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                VeloceBrandLogo(size = 82.dp)
                                Text(
                                    text = stringResource(Res.string.veloce_ob_welcome_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = stringResource(Res.string.veloce_ob_welcome_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.78f),
                                    textAlign = TextAlign.Center,
                                )

                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = stringResource(Res.string.veloce_system_section_language),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = themeState.accentColor,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    languageTags.forEach { tag ->
                                        val isSystem = tag == AppLocale.SYSTEM
                                        val label =
                                            if (isSystem) {
                                                Locale.getDefault().displayLanguage.replaceFirstChar { it.uppercase() }
                                            } else {
                                                val loc = Locale.forLanguageTag(tag)
                                                loc.getDisplayName(loc).replaceFirstChar { it.uppercase(loc) }
                                            }
                                        val selected = selectedLangTag == tag || (isSystem && selectedLangTag.isBlank())
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                selectedLangTag = tag
                                                settings.appLanguage = tag
                                                AppLocale.applySelection(context, tag)
                                                context.findActivity()?.recreate()
                                            },
                                            label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                                        )
                                    }
                                }

                                Spacer(Modifier.height(6.dp))
                                Button(
                                    onClick = { step = 1 },
                                    colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.veloce_ob_customize_cta),
                                        color = themeState.onAccentColor,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        settings.applyVeloceCuratedDefaultPreset()
                                        onFinished()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(46.dp),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.veloce_ob_quick_skip),
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    } else {
                        // STEPS 1–6: Two Separate Horizontal Boxes (45% Top Live Preview + 55% Bottom Scrollable Settings)
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // TOP 45% LIVE PREVIEW CARD
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .weight(0.45f)
                                        .veloceSurface(shape = RoundedCornerShape(cardRadius), elevated = true, state = themeState)
                                        .clip(RoundedCornerShape(cardRadius)),
                            ) {
                                when (activeStep) {
                                    1, 2 -> {
                                        // Live Backdrop + Surface Card + MiniPlayer preview
                                        VeloceBackdrop(
                                            artworkUrl = previewSong.displayThumbnailUrl,
                                            isPlaying = isPlaying || !demoMuted,
                                            state = themeState,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Column(
                                            modifier = Modifier.fillMaxSize().padding(16.dp),
                                            verticalArrangement = Arrangement.SpaceEvenly,
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Box(
                                                    modifier =
                                                        Modifier
                                                            .clip(CircleShape)
                                                            .background(themeState.accentColor)
                                                            .padding(horizontal = 14.dp, vertical = 6.dp),
                                                ) {
                                                    Text("Veloce", color = themeState.onAccentColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                                Box(
                                                    modifier =
                                                        Modifier
                                                            .veloceSurface(shape = RoundedCornerShape(themeState.cornerStyle.cardDp.dp), elevated = true, state = themeState)
                                                            .padding(horizontal = 14.dp, vertical = 6.dp),
                                                ) {
                                                    Text(
                                                        text = previewSong.title,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 12.sp,
                                                        maxLines = 1,
                                                    )
                                                }
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    val swatches =
                                                        (listOf(themeState.accentColor) + themeState.paletteColors)
                                                            .distinct()
                                                            .take(4)
                                                    swatches.forEach { swatch ->
                                                        Box(
                                                            modifier =
                                                                Modifier
                                                                    .size(16.dp)
                                                                    .clip(CircleShape)
                                                                    .background(swatch)
                                                                    .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                                                        )
                                                    }
                                                }
                                            }
                                            VeloceMiniPlayer(
                                                song = previewSong,
                                                isPlaying = isPlaying || !demoMuted,
                                                progress = effectiveProgress,
                                                coverSeedColor = themeState.accentColor,
                                                onTogglePlayPause = { playerConnection?.togglePlayPause() },
                                                onSkipNext = {},
                                                onSkipPrevious = {},
                                                onExpand = {},
                                                modifier = Modifier.widthIn(max = 520.dp),
                                            )
                                        }
                                    }

                                    3 -> {
                                        // Live Full-Player Controls + Like Style (Spotify Heart vs YT Music Pills) + Seekbar + Nav Bar Style preview
                                        VeloceBackdrop(
                                            artworkUrl = previewSong.displayThumbnailUrl,
                                            isPlaying = isPlaying || !demoMuted,
                                            state = themeState,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        val isFloatingNav = settings.veloceNavBarStyle == VeloceNavBarStyle.FLOATING
                                        Row(
                                            modifier =
                                                Modifier
                                                    .fillMaxSize()
                                                    .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                                        ) {
                                            // Live Tablet Vertical Sidebar Preview (Docked vs Floating Capsule with bubble)
                                            if (layoutSpec.isTablet) {
                                                val miniRailShape =
                                                    if (isFloatingNav) {
                                                        CircleShape
                                                    } else {
                                                        RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp)
                                                    }
                                                Column(
                                                    modifier =
                                                        Modifier
                                                            .fillMaxHeight()
                                                            .width(42.dp)
                                                            .padding(vertical = if (isFloatingNav) 6.dp else 0.dp)
                                                            .veloceSurface(shape = miniRailShape, elevated = true, state = themeState)
                                                            .padding(vertical = 8.dp),
                                                    verticalArrangement = Arrangement.SpaceEvenly,
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                ) {
                                                    Box(
                                                        modifier =
                                                            Modifier
                                                                .size(28.dp)
                                                                .clip(if (isFloatingNav) CircleShape else RoundedCornerShape(8.dp))
                                                                .background(themeState.accentColor.copy(alpha = if (isFloatingNav) 0.34f else 0.22f))
                                                                .then(
                                                                    if (isFloatingNav) {
                                                                        Modifier.border(1.dp, themeState.accentColor.copy(alpha = 0.6f), CircleShape)
                                                                    } else {
                                                                        Modifier
                                                                    },
                                                                ),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Icon(VeloceIcons.HomeFilled, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(15.dp))
                                                    }
                                                    Icon(VeloceIcons.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(15.dp))
                                                    Icon(VeloceIcons.Library, contentDescription = null, tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(15.dp))
                                                }
                                            }
                                            VeloceArtworkImage(
                                                url = previewSong.displayThumbnailUrl,
                                                contentDescription = previewSong.title,
                                                shape = RoundedCornerShape(themeState.cornerStyle.cardDp.dp),
                                                modifier = Modifier.size(if (layoutSpec.isTablet) 108.dp else 80.dp),
                                            )
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(previewSong.title, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        Text(
                                                            previewSong.artists.joinToString(", ") { it.name }.ifBlank { "Frank Sinatra" },
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = Color.White.copy(alpha = 0.72f),
                                                            maxLines = 1,
                                                        )
                                                    }
                                                    if (settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.SPOTIFY_HEART) {
                                                        Icon(
                                                            imageVector = VeloceIcons.HeartFilled,
                                                            contentDescription = null,
                                                            tint = themeState.accentColor,
                                                            modifier = Modifier.size(22.dp),
                                                        )
                                                    }
                                                }
                                                if (settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.YTMUSIC_PILLS) {
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        Row(
                                                            modifier =
                                                                Modifier
                                                                    .height(28.dp)
                                                                    .clip(CircleShape)
                                                                    .background(themeState.accentColor.copy(alpha = 0.28f))
                                                                    .border(1.dp, themeState.accentColor.copy(alpha = 0.55f), CircleShape)
                                                                    .padding(horizontal = 10.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                        ) {
                                                            Icon(VeloceIcons.ThumbUpFilled, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(14.dp))
                                                            Text("1.2M", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                        }
                                                        Row(
                                                            modifier =
                                                                Modifier
                                                                    .height(28.dp)
                                                                    .clip(CircleShape)
                                                                    .background(Color.White.copy(alpha = 0.12f))
                                                                    .padding(horizontal = 10.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                        ) {
                                                            Icon(VeloceIcons.Comment, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(13.dp))
                                                            Text("48K", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.9f))
                                                        }
                                                    }
                                                }
                                                VeloceSeekBar(
                                                    progress = effectiveProgress,
                                                    accentColor = themeState.accentColor,
                                                    thumbColor = Color.White,
                                                    seekBarStyle = settings.veloceSeekBarStyle,
                                                    gradientMode = settings.veloceSeekBarGradientMode,
                                                    shimmerEnabled = settings.veloceSeekBarShimmer,
                                                    onScrub = {},
                                                    onScrubFinished = {},
                                                    onScrubCancel = {},
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                                if (!layoutSpec.isTablet) {
                                                    Row(
                                                        modifier =
                                                            Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = if (isFloatingNav) 12.dp else 0.dp)
                                                                .veloceSurface(
                                                                    shape = if (isFloatingNav) CircleShape else RoundedCornerShape(8.dp),
                                                                    elevated = true,
                                                                    state = themeState,
                                                                ).padding(horizontal = 14.dp, vertical = 5.dp),
                                                        horizontalArrangement = Arrangement.SpaceAround,
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        Box(
                                                            modifier =
                                                                Modifier
                                                                    .clip(CircleShape)
                                                                    .background(themeState.accentColor.copy(alpha = if (isFloatingNav) 0.32f else 0.20f))
                                                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                                                        ) {
                                                            Icon(VeloceIcons.HomeFilled, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(13.dp))
                                                        }
                                                        Icon(VeloceIcons.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(13.dp))
                                                        Icon(VeloceIcons.Library, contentDescription = null, tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(13.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    4 -> {
                                        // Live Full-Screen Stage + Synced Karaoke + Visual Scene preview!
                                        VeloceFullscreenLyricsStage(
                                            song = previewSong,
                                            isPlaying = isPlaying || !demoMuted,
                                            isLiked = true,
                                            currentPositionMs = effectivePreviewPos,
                                            lines = previewLines,
                                            translatedLines = null,
                                            isSynced = previewSynced,
                                            isLandscape = layoutSpec.isTablet || layoutSpec.isLandscape,
                                            controlsVisible = false,
                                            hasMusicVideo = false,
                                            isVideoModeActive = false,
                                            isVideoModeResolving = false,
                                            videoAspectRatio = 16f / 9f,
                                            onSelectVideoMode = {},
                                            videoSurfaceSlot = null,
                                            themeState = stageTheme,
                                            isPreview = true,
                                        )
                                    }

                                    5 -> {
                                        // Quality Guard & Audio summary visual card
                                        VeloceBackdrop(
                                            artworkUrl = previewSong.displayThumbnailUrl,
                                            isPlaying = isPlaying || !demoMuted,
                                            state = themeState,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Column(
                                            modifier = Modifier.fillMaxSize().padding(18.dp),
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Icon(
                                                imageVector = VeloceIcons.Shield,
                                                contentDescription = null,
                                                tint = themeState.accentColor,
                                                modifier = Modifier.size(44.dp),
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                text = stringResource(Res.string.veloce_ob_step_playback),
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                if (settings.qualityGuardEnabled) {
                                                    OnboardingStatusPill(stringResource(Res.string.quality_guard_enabled), themeState.accentColor)
                                                }
                                                OnboardingStatusPill(settings.veloceMixMode.name, themeState.accentColor)
                                                OnboardingStatusPill(settings.audioQuality, themeState.accentColor)
                                                if (settings.veloceBatterySaverEnabled) {
                                                    OnboardingStatusPill(stringResource(Res.string.veloce_battery_saver_master), themeState.accentColor)
                                                }
                                            }
                                        }
                                    }

                                    else -> {
                                        // Step 6: Gestures & Account readiness card
                                        val isSignedIn = settings.accountName.isNotBlank() || settings.innerTubeCookie.isNotBlank()
                                        val thumb = settings.accountThumbnail.trim()
                                        VeloceBackdrop(
                                            artworkUrl = previewSong.displayThumbnailUrl,
                                            isPlaying = isPlaying || !demoMuted,
                                            state = themeState,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Column(
                                            modifier = Modifier.fillMaxSize().padding(18.dp),
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .size(58.dp)
                                                        .clip(CircleShape)
                                                        .background(themeState.accentColor.copy(alpha = 0.22f))
                                                        .border(1.5.dp, themeState.accentColor.copy(alpha = 0.6f), CircleShape),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (thumb.isNotBlank()) {
                                                    AsyncImage(
                                                        model = thumb,
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                                                    )
                                                } else {
                                                    Icon(VeloceIcons.Person, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(28.dp))
                                                }
                                            }
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                text = if (isSignedIn) settings.accountName.ifBlank { "YouTube Music" } else stringResource(Res.string.veloce_ob_step_gestures),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                            )
                                            if (isSignedIn) {
                                                Text(
                                                    text = settings.accountEmail.ifBlank { stringResource(Res.string.veloce_account_signed_in_desc) },
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White.copy(alpha = 0.72f),
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // BOTTOM 55% SCROLLABLE SETTINGS CARD
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .weight(0.55f)
                                        .veloceSurface(shape = RoundedCornerShape(cardRadius), elevated = false, state = themeState)
                                        .clip(RoundedCornerShape(cardRadius))
                                        .verticalScroll(rememberScrollState())
                                        .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                when (activeStep) {
                                    1 -> OnboardingColorsStep(settings = settings, themeState = themeState)
                                    2 -> OnboardingSurfaceStep(settings = settings, themeState = themeState)
                                    3 -> OnboardingInterfaceStep(settings = settings, themeState = themeState, isTablet = layoutSpec.isTablet)
                                    4 -> OnboardingLyricsStageStep(settings = settings, themeState = themeState)
                                    5 -> OnboardingPlaybackStep(settings = settings, themeState = themeState)
                                    6 -> OnboardingGesturesAccountStep(settings = settings, themeState = themeState, isTablet = layoutSpec.isTablet, onOpenLogin = onOpenLogin)
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Navigation Controls (Steps 1–6)
            if (step >= 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = { step = (step - 1).coerceAtLeast(0) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text(stringResource(Res.string.veloce_ob_back), color = Color.White, fontWeight = FontWeight.SemiBold)
                    }

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(totalSteps) { idx ->
                            val active = idx == step
                            Box(
                                modifier =
                                    Modifier
                                        .height(6.dp)
                                        .width(if (active) 22.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(if (active) themeState.accentColor else Color.White.copy(alpha = 0.25f)),
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (step < totalSteps - 1) {
                                step += 1
                            } else {
                                onFinished()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Text(
                            text =
                                stringResource(
                                    if (step == totalSteps - 1) Res.string.veloce_onboarding_start else Res.string.veloce_onboarding_next,
                                ),
                            color = themeState.onAccentColor,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingStatusPill(
    label: String,
    accent: Color,
) {
    Box(
        modifier =
            Modifier
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.22f))
                .border(1.dp, accent.copy(alpha = 0.55f), CircleShape)
                .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
    }
}

@Composable
private fun OnboardingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.White, modifier = Modifier.weight(1f).padding(end = 10.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun OnboardingColorsStep(
    settings: Settings,
    themeState: VeloceThemeState,
) {
    Text(stringResource(Res.string.veloce_ob_step_colors), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = themeState.accentColor)

    Text(stringResource(Res.string.veloce_color_source_title), style = MaterialTheme.typography.labelLarge, color = Color.White)
    val sources =
        listOf(
            VeloceColorSource.PRESET to stringResource(Res.string.veloce_source_preset),
            VeloceColorSource.CUSTOM to stringResource(Res.string.veloce_source_custom),
            VeloceColorSource.ALBUM_ART_AUTO to stringResource(Res.string.veloce_source_album),
        )
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        sources.forEachIndexed { idx, (src, label) ->
            SegmentedButton(
                selected = settings.veloceColorSource == src,
                onClick = { settings.veloceColorSource = src },
                shape = SegmentedButtonDefaults.itemShape(idx, sources.size),
                label = { Text(label, maxLines = 1) },
            )
        }
    }

    if (settings.veloceColorSource == VeloceColorSource.PRESET) {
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
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            presets.forEach { (preset, label) ->
                FilterChip(
                    selected = settings.veloceThemePreset == preset,
                    onClick = { settings.veloceThemePreset = preset },
                    label = { Text(label) },
                )
            }
        }
    }

    Text(stringResource(Res.string.veloce_vibrancy_title), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            VeloceColorVibrancy.PASTEL to stringResource(Res.string.veloce_vibrancy_pastel),
            VeloceColorVibrancy.BALANCED to stringResource(Res.string.veloce_vibrancy_balanced),
            VeloceColorVibrancy.VIVID to stringResource(Res.string.veloce_vibrancy_vivid),
        ).forEach { (vib, label) ->
            FilterChip(selected = settings.veloceColorVibrancy == vib, onClick = { settings.veloceColorVibrancy = vib }, label = { Text(label) })
        }
    }

    Text(stringResource(Res.string.veloce_backdrop_style_title), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
            VeloceAutoThemeStyle.SUBTLE_TINT to stringResource(Res.string.veloce_auto_subtle),
            VeloceAutoThemeStyle.RICH_GRADIENT to stringResource(Res.string.veloce_auto_gradient),
            VeloceAutoThemeStyle.AMBIENT_GLOW to stringResource(Res.string.veloce_auto_ambient),
            VeloceAutoThemeStyle.FULL_BLUR_BACKDROP to stringResource(Res.string.veloce_auto_full_blur),
            VeloceAutoThemeStyle.FIREFLY to stringResource(Res.string.veloce_auto_firefly),
        ).forEach { (style, label) ->
            FilterChip(selected = settings.veloceAutoThemeStyle == style, onClick = { settings.veloceAutoThemeStyle = style }, label = { Text(label) })
        }
    }

    OnboardingToggleRow(
        label = stringResource(Res.string.veloce_video_color_auto),
        checked = settings.veloceVideoColorAutoEnabled,
        onCheckedChange = { settings.veloceVideoColorAutoEnabled = it },
    )
}

@Composable
private fun OnboardingSurfaceStep(
    settings: Settings,
    themeState: VeloceThemeState,
) {
    Text(stringResource(Res.string.veloce_ob_step_surface), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = themeState.accentColor)
    Text(stringResource(Res.string.veloce_surface_engine_title), style = MaterialTheme.typography.labelLarge, color = Color.White)

    val supportsRealLiquid = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val surfaces =
        buildList {
            add(VeloceSurfaceStyle.SOLID_SPOTIFY to stringResource(Res.string.veloce_surface_solid))
            add(VeloceSurfaceStyle.AMOLED_EDGE to stringResource(Res.string.veloce_surface_amoled))
            add(VeloceSurfaceStyle.VELVET_MATTE to stringResource(Res.string.veloce_surface_velvet))
            add(VeloceSurfaceStyle.BRUSHED_TITANIUM to stringResource(Res.string.veloce_surface_titanium))
            add(VeloceSurfaceStyle.SOFT_CLAY to stringResource(Res.string.veloce_surface_clay))
            add(VeloceSurfaceStyle.FROSTED_GLASS to stringResource(Res.string.veloce_surface_frosted))
            add(VeloceSurfaceStyle.ACRYLIC to stringResource(Res.string.veloce_surface_acrylic))
            add(VeloceSurfaceStyle.LIQUID_GLASS to stringResource(Res.string.veloce_surface_liquid))
            if (supportsRealLiquid) {
                add(VeloceSurfaceStyle.REAL_LIQUID_GLASS to stringResource(Res.string.veloce_surface_real_liquid))
            }
            add(VeloceSurfaceStyle.PRISM_GLASS to stringResource(Res.string.veloce_surface_prism))
        }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        surfaces.forEach { (style, label) ->
            FilterChip(selected = settings.veloceSurfaceStyle == style, onClick = { settings.veloceSurfaceStyle = style }, label = { Text(label) })
        }
    }

    if (themeState.supportsGlassLightMode) {
        Text(stringResource(Res.string.veloce_light_distribution_title), style = MaterialTheme.typography.labelLarge, color = Color.White)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                VeloceGlassLightMode.BALANCED to stringResource(Res.string.veloce_light_balanced),
                VeloceGlassLightMode.LEFT_SHINE to stringResource(Res.string.veloce_light_left_shine),
                VeloceGlassLightMode.TOP_GLOW to stringResource(Res.string.veloce_light_top_glow),
                VeloceGlassLightMode.CENTER_SPOT to stringResource(Res.string.veloce_light_center_spot),
                VeloceGlassLightMode.DUAL_RIM to stringResource(Res.string.veloce_light_dual_rim),
            ).forEach { (mode, label) ->
                FilterChip(selected = settings.veloceGlassLightMode == mode, onClick = { settings.veloceGlassLightMode = mode }, label = { Text(label) })
            }
        }
    }

    if (themeState.isGlassSurface) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(Res.string.veloce_glass_opacity), style = MaterialTheme.typography.bodySmall, color = Color.White)
            Text("${(settings.veloceGlassOpacity * 100f).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
        Slider(value = settings.veloceGlassOpacity, onValueChange = { settings.veloceGlassOpacity = it }, valueRange = 0.18f..0.85f)
    }

    if (settings.veloceSurfaceStyle != VeloceSurfaceStyle.SOLID_SPOTIFY) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(Res.string.veloce_surface_tint), style = MaterialTheme.typography.bodySmall, color = Color.White)
            Text("${(settings.veloceSurfaceTintIntensity * 100f).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
        Slider(value = settings.veloceSurfaceTintIntensity, onValueChange = { settings.veloceSurfaceTintIntensity = it }, valueRange = 0f..1f)
    }

    OnboardingToggleRow(
        label = stringResource(Res.string.veloce_outline_enabled),
        checked = settings.veloceOutlineEnabled,
        onCheckedChange = { settings.veloceOutlineEnabled = it },
    )
    if (settings.veloceOutlineEnabled) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                VeloceOutlineStyle.ACCENT to stringResource(Res.string.veloce_outline_accent),
                VeloceOutlineStyle.GLASS_WHITE to stringResource(Res.string.veloce_outline_white),
                VeloceOutlineStyle.GRADIENT to stringResource(Res.string.veloce_outline_gradient),
            ).forEach { (st, label) ->
                FilterChip(selected = settings.veloceOutlineStyle == st, onClick = { settings.veloceOutlineStyle = st }, label = { Text(label) })
            }
        }
    }
}

@Composable
private fun OnboardingInterfaceStep(
    settings: Settings,
    themeState: VeloceThemeState,
    isTablet: Boolean,
) {
    Text(stringResource(Res.string.veloce_ob_step_interface), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = themeState.accentColor)

    Text(stringResource(Res.string.veloce_seekbar_style), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
    OnboardingToggleRow(
        label = stringResource(Res.string.veloce_seekbar_shimmer),
        checked = settings.veloceSeekBarShimmer,
        onCheckedChange = { settings.veloceSeekBarShimmer = it },
    )

    Text(stringResource(Res.string.veloce_corner_style_title), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            VeloceCornerStyle.SHARP to stringResource(Res.string.veloce_corner_sharp),
            VeloceCornerStyle.BALANCED to stringResource(Res.string.veloce_corner_balanced),
            VeloceCornerStyle.SOFT to stringResource(Res.string.veloce_corner_soft),
        ).forEach { (c, label) ->
            FilterChip(selected = settings.veloceCornerStyle == c, onClick = { settings.veloceCornerStyle = c }, label = { Text(label) })
        }
    }

    Text(stringResource(Res.string.veloce_player_like_style), style = MaterialTheme.typography.labelLarge, color = Color.White)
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

    Text(stringResource(Res.string.veloce_nav_bar_style), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = settings.veloceNavBarStyle == VeloceNavBarStyle.DOCKED,
            onClick = { settings.veloceNavBarStyle = VeloceNavBarStyle.DOCKED },
            label = {
                Text(
                    stringResource(
                        if (isTablet) Res.string.veloce_nav_bar_docked_side else Res.string.veloce_nav_bar_docked,
                    ),
                )
            },
        )
        FilterChip(
            selected = settings.veloceNavBarStyle == VeloceNavBarStyle.FLOATING,
            onClick = { settings.veloceNavBarStyle = VeloceNavBarStyle.FLOATING },
            label = { Text(stringResource(Res.string.veloce_nav_bar_floating)) },
        )
    }

    Text(stringResource(Res.string.veloce_layout_mode_section), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            VeloceLayoutModeOverride.AUTO to stringResource(Res.string.veloce_layout_mode_auto),
            VeloceLayoutModeOverride.PHONE to stringResource(Res.string.veloce_layout_mode_phone),
            VeloceLayoutModeOverride.TABLET to stringResource(Res.string.veloce_layout_mode_tablet),
        ).forEach { (m, label) ->
            FilterChip(selected = settings.veloceLayoutModeOverride == m, onClick = { settings.veloceLayoutModeOverride = m }, label = { Text(label) })
        }
    }
}

@Composable
private fun OnboardingLyricsStageStep(
    settings: Settings,
    themeState: VeloceThemeState,
) {
    Text(stringResource(Res.string.veloce_ob_step_lyrics), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = themeState.accentColor)

    // Quick-Start Templates at the VERY TOP so they pre-fill cleanly before fine-tuning individual controls below
    Text(stringResource(Res.string.veloce_fs_presets_title), style = MaterialTheme.typography.labelLarge, color = Color.White)
    Text(
        text = stringResource(Res.string.veloce_fs_presets_hint),
        style = MaterialTheme.typography.bodySmall,
        color = Color.White.copy(alpha = 0.68f),
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
            VeloceFullscreenPreset.CINEMATIC to stringResource(Res.string.veloce_fs_preset_cinematic),
            VeloceFullscreenPreset.STUDIO_SPLIT to stringResource(Res.string.veloce_fs_preset_studio),
            VeloceFullscreenPreset.POSTER to stringResource(Res.string.veloce_fs_preset_poster),
            VeloceFullscreenPreset.MINIMAL_TYPO to stringResource(Res.string.veloce_fs_preset_minimal),
            VeloceFullscreenPreset.VINYL_STAGE to stringResource(Res.string.veloce_fs_preset_vinyl),
            VeloceFullscreenPreset.SPOTLIGHT to stringResource(Res.string.veloce_fs_preset_spotlight),
        ).forEach { (p, label) ->
            FilterChip(selected = settings.veloceFullscreenPreset == p, onClick = { settings.applyVeloceFullscreenPreset(p) }, label = { Text(label) })
        }
    }

    Text(stringResource(Res.string.veloce_fs_scene_title), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
        ).forEach { (scene, label) ->
            FilterChip(selected = settings.veloceFullscreenVisualScene == scene, onClick = { settings.veloceFullscreenVisualScene = scene }, label = { Text(label) })
        }
    }

    Text(stringResource(Res.string.veloce_fs_cover_placement), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
            VeloceFullscreenCoverPlacement.TOP to stringResource(Res.string.veloce_fs_cover_top),
            VeloceFullscreenCoverPlacement.LEFT to stringResource(Res.string.veloce_fs_cover_left),
            VeloceFullscreenCoverPlacement.BACKGROUND to stringResource(Res.string.veloce_fs_cover_bg),
            VeloceFullscreenCoverPlacement.HIDDEN to stringResource(Res.string.veloce_fs_cover_hidden),
        ).forEach { (placement, label) ->
            FilterChip(selected = settings.veloceFullscreenCoverPlacement == placement, onClick = { settings.veloceFullscreenCoverPlacement = placement }, label = { Text(label) })
        }
    }

    Text(stringResource(Res.string.veloce_fs_text_anim), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
            VeloceFullscreenTextAnim.KARAOKE_GLOW to stringResource(Res.string.veloce_fs_anim_karaoke),
            VeloceFullscreenTextAnim.SCALE_POP to stringResource(Res.string.veloce_fs_anim_scale),
            VeloceFullscreenTextAnim.FLUID_SLIDE to stringResource(Res.string.veloce_fs_anim_slide),
            VeloceFullscreenTextAnim.SOFT_FADE to stringResource(Res.string.veloce_fs_anim_fade),
        ).forEach { (anim, label) ->
            FilterChip(selected = settings.veloceFullscreenTextAnim == anim, onClick = { settings.veloceFullscreenTextAnim = anim }, label = { Text(label) })
        }
    }

    Text(stringResource(Res.string.veloce_lyrics_font_title), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            VeloceLyricsFontStyle.MODERN to stringResource(Res.string.veloce_lyrics_font_modern),
            VeloceLyricsFontStyle.EDITORIAL_SERIF to stringResource(Res.string.veloce_lyrics_font_serif),
            VeloceLyricsFontStyle.BOLD_DISPLAY to stringResource(Res.string.veloce_lyrics_font_bold),
        ).forEach { (f, label) ->
            FilterChip(selected = settings.veloceLyricsFontStyle == f, onClick = { settings.veloceLyricsFontStyle = f }, label = { Text(label) })
        }
    }

    Text(stringResource(Res.string.veloce_fs_lyrics_align), style = MaterialTheme.typography.labelLarge, color = Color.White)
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

    OnboardingToggleRow(
        label = stringResource(Res.string.veloce_fs_depth_blur),
        checked = settings.veloceFullscreenDepthBlur,
        onCheckedChange = { settings.veloceFullscreenDepthBlur = it },
    )
}

@Composable
private fun OnboardingPlaybackStep(
    settings: Settings,
    themeState: VeloceThemeState,
) {
    Text(stringResource(Res.string.veloce_ob_step_playback), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = themeState.accentColor)

    // Quality Guard (full parity with Settings)
    OnboardingToggleRow(
        label = stringResource(Res.string.quality_guard_enabled),
        checked = settings.qualityGuardEnabled,
        onCheckedChange = { settings.qualityGuardEnabled = it },
    )
    if (settings.qualityGuardEnabled) {
        OnboardingToggleRow(
            label = stringResource(Res.string.quality_guard_official_atv_only),
            checked = settings.qualityGuardOfficialAtvOnly,
            onCheckedChange = { settings.qualityGuardOfficialAtvOnly = it },
        )
        OnboardingToggleRow(
            label = stringResource(Res.string.quality_guard_allow_omv),
            checked = settings.qualityGuardAllowOfficialVideos,
            onCheckedChange = { settings.qualityGuardAllowOfficialVideos = it },
        )
        OnboardingToggleRow(
            label = stringResource(Res.string.quality_guard_artist_diversity),
            checked = settings.qualityGuardArtistDiversity,
            onCheckedChange = { settings.qualityGuardArtistDiversity = it },
        )
        OnboardingToggleRow(
            label = stringResource(Res.string.quality_guard_min_views),
            checked = settings.qualityGuardMinViewsEnabled,
            onCheckedChange = { settings.qualityGuardMinViewsEnabled = it },
        )
        if (settings.qualityGuardMinViewsEnabled) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1_000L to "1K", 10_000L to "10K", 100_000L to "100K", 1_000_000L to "1M").forEach { (v, lbl) ->
                    FilterChip(selected = settings.qualityGuardMinViews == v, onClick = { settings.qualityGuardMinViews = v }, label = { Text(lbl) })
                }
            }
        }
        OnboardingToggleRow(
            label = stringResource(Res.string.quality_guard_min_likes),
            checked = settings.qualityGuardMinLikesEnabled,
            onCheckedChange = { settings.qualityGuardMinLikesEnabled = it },
        )
        if (settings.qualityGuardMinLikesEnabled) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(100L to "100", 1_000L to "1K", 10_000L to "10K", 50_000L to "50K").forEach { (l, lbl) ->
                    FilterChip(selected = settings.qualityGuardMinLikes == l, onClick = { settings.qualityGuardMinLikes = l }, label = { Text(lbl) })
                }
            }
        }
        OnboardingToggleRow(
            label = stringResource(Res.string.quality_guard_duration_enabled),
            checked = settings.qualityGuardDurationEnabled,
            onCheckedChange = { settings.qualityGuardDurationEnabled = it },
        )
        OnboardingToggleRow(
            label = stringResource(Res.string.quality_guard_blacklist_enabled),
            checked = settings.qualityGuardBlacklistEnabled,
            onCheckedChange = { settings.qualityGuardBlacklistEnabled = it },
        )
    }

    // Smart Mix / Crossfade
    Text(stringResource(Res.string.veloce_mix_section), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
            VeloceMixMode.OFF to stringResource(Res.string.veloce_mix_off),
            VeloceMixMode.SMOOTH to stringResource(Res.string.veloce_mix_smooth),
            VeloceMixMode.DJ_CLUB to stringResource(Res.string.veloce_mix_dj),
            VeloceMixMode.RADIO_QUICK to stringResource(Res.string.veloce_mix_radio),
            VeloceMixMode.V_DIP to stringResource(Res.string.veloce_mix_vdip),
            VeloceMixMode.CINEMATIC to stringResource(Res.string.veloce_mix_cinematic),
        ).forEach { (m, label) ->
            FilterChip(selected = settings.veloceMixMode == m, onClick = { settings.applyVeloceMixMode(m) }, label = { Text(label) })
        }
    }

    // Audio Quality & Enhancements
    Text(stringResource(Res.string.audio_quality), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            "AUTO" to stringResource(Res.string.audio_quality_auto),
            "HIGH" to stringResource(Res.string.audio_quality_high),
            "LOW" to stringResource(Res.string.audio_quality_low),
        ).forEach { (q, label) ->
            FilterChip(selected = settings.audioQuality == q, onClick = { settings.audioQuality = q }, label = { Text(label) })
        }
    }
    OnboardingToggleRow(
        label = stringResource(Res.string.audio_normalization),
        checked = settings.audioNormalization,
        onCheckedChange = { settings.audioNormalization = it },
    )
    OnboardingToggleRow(
        label = stringResource(Res.string.skip_silence),
        checked = settings.skipSilence,
        onCheckedChange = { settings.skipSilence = it },
    )
    OnboardingToggleRow(
        label = stringResource(Res.string.auto_load_more),
        checked = settings.autoLoadMore,
        onCheckedChange = { settings.autoLoadMore = it },
    )

    // Music Video Quality & Behavior
    Text(stringResource(Res.string.veloce_video_quality), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
            MusicVideoQuality.AUTO to stringResource(Res.string.veloce_video_quality_auto),
            MusicVideoQuality.P480 to "480p",
            MusicVideoQuality.P720 to "720p",
            MusicVideoQuality.P1080 to "1080p",
            MusicVideoQuality.P1440 to "1440p",
            MusicVideoQuality.P2160 to "2160p",
        ).forEach { (vq, label) ->
            FilterChip(selected = settings.musicVideoQuality == vq, onClick = { settings.musicVideoQuality = vq }, label = { Text(label) })
        }
    }
    OnboardingToggleRow(
        label = stringResource(Res.string.veloce_video_skip_non_video),
        checked = settings.veloceVideoSkipNonVideoTracks,
        onCheckedChange = { settings.veloceVideoSkipNonVideoTracks = it },
    )

    // Battery & Data Saver
    OnboardingToggleRow(
        label = stringResource(Res.string.veloce_battery_saver_master),
        checked = settings.veloceBatterySaverEnabled,
        onCheckedChange = { settings.veloceBatterySaverEnabled = it },
    )
    OnboardingToggleRow(
        label = stringResource(Res.string.veloce_data_saver_master),
        checked = settings.veloceDataSaverEnabled,
        onCheckedChange = { settings.applyVeloceDataSaver(it) },
    )
    OnboardingToggleRow(
        label = stringResource(Res.string.veloce_data_saver_keep_video_mini),
        checked = settings.veloceVideoKeepInMiniPlayer,
        onCheckedChange = { settings.veloceVideoKeepInMiniPlayer = it },
    )
    OnboardingToggleRow(
        label = stringResource(Res.string.veloce_data_saver_disable_video),
        checked = settings.veloceDataSaverDisableVideo,
        onCheckedChange = { disabled ->
            settings.veloceDataSaverDisableVideo = disabled
            settings.musicVideoPlaybackEnabled = !disabled
        },
    )
    OnboardingToggleRow(
        label = stringResource(Res.string.veloce_data_saver_stop_autoload),
        checked = !settings.autoLoadMore,
        onCheckedChange = { stop -> settings.autoLoadMore = !stop },
    )
}

@Composable
private fun OnboardingGesturesAccountStep(
    settings: Settings,
    themeState: VeloceThemeState,
    isTablet: Boolean,
    onOpenLogin: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(Res.string.veloce_ob_step_gestures), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = themeState.accentColor)
        OnboardingStatusPill(
            label = stringResource(if (isTablet) Res.string.veloce_gesture_profile_tablet else Res.string.veloce_gesture_profile_phone),
            accent = themeState.accentColor,
        )
    }

    if (isTablet) {
        OnboardingToggleRow(
            label = stringResource(Res.string.veloce_gesture_tablet_bar_swipe),
            checked = settings.veloceTabletGestureBottomBarSwipeSkip,
            onCheckedChange = { settings.veloceTabletGestureBottomBarSwipeSkip = it },
        )
        OnboardingToggleRow(
            label = stringResource(Res.string.veloce_gesture_tablet_bar_expand),
            checked = settings.veloceTabletGestureBottomBarSwipeUpExpand,
            onCheckedChange = { settings.veloceTabletGestureBottomBarSwipeUpExpand = it },
        )
        OnboardingToggleRow(
            label = stringResource(Res.string.veloce_gesture_collapse_player),
            checked = settings.veloceTabletGestureSwipeDownCollapsePlayer,
            onCheckedChange = { settings.veloceTabletGestureSwipeDownCollapsePlayer = it },
        )
        OnboardingToggleRow(
            label = stringResource(Res.string.veloce_gesture_artwork_skip),
            checked = settings.veloceTabletGestureArtworkSwipeSkip,
            onCheckedChange = { settings.veloceTabletGestureArtworkSwipeSkip = it },
        )
        OnboardingToggleRow(
            label = stringResource(Res.string.veloce_gesture_double_tap_like),
            checked = settings.veloceTabletGestureDoubleTapArtworkLike,
            onCheckedChange = { settings.veloceTabletGestureDoubleTapArtworkLike = it },
        )
        OnboardingToggleRow(
            label = stringResource(Res.string.veloce_gesture_song_swipe),
            checked = settings.veloceTabletGestureSongRowSwipe,
            onCheckedChange = { settings.veloceTabletGestureSongRowSwipe = it },
        )
    } else {
        OnboardingToggleRow(
            label = stringResource(Res.string.veloce_gesture_close_pane),
            checked = settings.veloceGestureSwipeDownClosePane,
            onCheckedChange = { settings.veloceGestureSwipeDownClosePane = it },
        )
        OnboardingToggleRow(
            label = stringResource(Res.string.veloce_gesture_collapse_player),
            checked = settings.veloceGestureSwipeDownCollapsePlayer,
            onCheckedChange = { settings.veloceGestureSwipeDownCollapsePlayer = it },
        )
        OnboardingToggleRow(
            label = stringResource(Res.string.veloce_gesture_artwork_skip),
            checked = settings.veloceGestureArtworkSwipeSkip,
            onCheckedChange = { settings.veloceGestureArtworkSwipeSkip = it },
        )
        OnboardingToggleRow(
            label = stringResource(Res.string.veloce_gesture_double_tap_like),
            checked = settings.veloceGestureDoubleTapArtworkLike,
            onCheckedChange = { settings.veloceGestureDoubleTapArtworkLike = it },
        )
        OnboardingToggleRow(
            label = stringResource(Res.string.veloce_gesture_song_swipe),
            checked = settings.veloceGestureSongRowSwipe,
            onCheckedChange = { settings.veloceGestureSongRowSwipe = it },
        )

        Text(stringResource(Res.string.veloce_gesture_swipe_up_action), style = MaterialTheme.typography.labelLarge, color = Color.White)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                VelocePlayerSwipeUpAction.QUEUE to stringResource(Res.string.veloce_tab_queue),
                VelocePlayerSwipeUpAction.LYRICS to stringResource(Res.string.veloce_tab_lyrics),
                VelocePlayerSwipeUpAction.OFF to stringResource(Res.string.veloce_gesture_off),
            ).forEach { (action, label) ->
                FilterChip(
                    selected = settings.veloceGestureSwipeUpAction == action,
                    onClick = { settings.veloceGestureSwipeUpAction = action },
                    label = { Text(label) },
                )
            }
        }
    }

    val isSignedIn = settings.accountName.isNotBlank() || settings.innerTubeCookie.isNotBlank()
    if (!isSignedIn) {
        Spacer(Modifier.height(4.dp))
        OutlinedButton(
            onClick = onOpenLogin,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp),
        ) {
            Icon(VeloceIcons.Person, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.veloce_account_sign_in),
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
