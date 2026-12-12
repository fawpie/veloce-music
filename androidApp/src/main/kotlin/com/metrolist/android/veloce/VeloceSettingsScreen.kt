@file:OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)

package com.metrolist.android.veloce

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.imageLoader
import com.metrolist.android.BuildConfig
import com.metrolist.android.LocalMiniPlayerBottomInset
import com.metrolist.android.locale.AppLocale
import com.metrolist.android.playback.AudioCacheManager
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.shared.auth.AuthManager
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.ui.theme.VeloceBackdrop
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.audio_normalization
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.veloce_preview_hide
import com.metrolist.shared.generated.resources.veloce_preview_show
import com.metrolist.shared.generated.resources.veloce_sign_out_confirm_desc
import com.metrolist.shared.generated.resources.veloce_sign_out_confirm_title
import com.metrolist.shared.generated.resources.audio_quality
import com.metrolist.shared.generated.resources.audio_quality_auto
import com.metrolist.shared.generated.resources.audio_quality_high
import com.metrolist.shared.generated.resources.audio_quality_low
import com.metrolist.shared.generated.resources.auto_load_more
import com.metrolist.shared.generated.resources.quality_guard_allow_omv
import com.metrolist.shared.generated.resources.quality_guard_allow_omv_desc
import com.metrolist.shared.generated.resources.quality_guard_apply
import com.metrolist.shared.generated.resources.quality_guard_artist_diversity
import com.metrolist.shared.generated.resources.quality_guard_artist_diversity_desc
import com.metrolist.shared.generated.resources.quality_guard_blacklist_add
import com.metrolist.shared.generated.resources.quality_guard_blacklist_add_hint
import com.metrolist.shared.generated.resources.quality_guard_blacklist_enabled
import com.metrolist.shared.generated.resources.quality_guard_blacklist_enabled_desc
import com.metrolist.shared.generated.resources.quality_guard_blacklist_reset
import com.metrolist.shared.generated.resources.quality_guard_custom_value
import com.metrolist.shared.generated.resources.quality_guard_duration_enabled
import com.metrolist.shared.generated.resources.quality_guard_duration_enabled_desc
import com.metrolist.shared.generated.resources.quality_guard_enabled
import com.metrolist.shared.generated.resources.quality_guard_enabled_desc
import com.metrolist.shared.generated.resources.quality_guard_group_blacklist
import com.metrolist.shared.generated.resources.quality_guard_group_duration
import com.metrolist.shared.generated.resources.quality_guard_group_log
import com.metrolist.shared.generated.resources.quality_guard_group_popularity
import com.metrolist.shared.generated.resources.quality_guard_group_source
import com.metrolist.shared.generated.resources.quality_guard_log_clear
import com.metrolist.shared.generated.resources.quality_guard_log_empty
import com.metrolist.shared.generated.resources.quality_guard_max_duration
import com.metrolist.shared.generated.resources.quality_guard_min_duration
import com.metrolist.shared.generated.resources.quality_guard_min_likes
import com.metrolist.shared.generated.resources.quality_guard_min_views
import com.metrolist.shared.generated.resources.quality_guard_official_atv_only
import com.metrolist.shared.generated.resources.quality_guard_official_atv_only_desc
import com.metrolist.shared.generated.resources.quality_guard_reason_keyword
import com.metrolist.shared.generated.resources.quality_guard_reason_likes
import com.metrolist.shared.generated.resources.quality_guard_reason_long
import com.metrolist.shared.generated.resources.quality_guard_reason_short
import com.metrolist.shared.generated.resources.quality_guard_reason_ugc
import com.metrolist.shared.generated.resources.quality_guard_reason_views
import com.metrolist.shared.generated.resources.quality_guard_subtitle
import com.metrolist.shared.generated.resources.quality_guard_title
import com.metrolist.shared.generated.resources.skip_silence
import com.metrolist.shared.generated.resources.veloce_account_sign_in
import com.metrolist.shared.generated.resources.veloce_account_sign_in_desc
import com.metrolist.shared.generated.resources.veloce_account_sign_out
import com.metrolist.shared.generated.resources.veloce_account_signed_in_desc
import com.metrolist.shared.generated.resources.veloce_blocked_count_badge
import com.metrolist.shared.generated.resources.veloce_cache_cleared
import com.metrolist.shared.generated.resources.veloce_clear_cache
import com.metrolist.shared.generated.resources.veloce_gesture_artwork_skip
import com.metrolist.shared.generated.resources.veloce_gesture_close_pane
import com.metrolist.shared.generated.resources.veloce_gesture_close_pane_desc
import com.metrolist.shared.generated.resources.veloce_gesture_collapse_player
import com.metrolist.shared.generated.resources.veloce_gesture_double_tap_like
import com.metrolist.shared.generated.resources.veloce_gesture_off
import com.metrolist.shared.generated.resources.veloce_gesture_song_swipe
import com.metrolist.shared.generated.resources.veloce_gesture_swipe_up_action
import com.metrolist.shared.generated.resources.veloce_like_style_spotify
import com.metrolist.shared.generated.resources.veloce_like_style_ytmusic
import com.metrolist.shared.generated.resources.veloce_lyrics_skip_langs
import com.metrolist.shared.generated.resources.veloce_lyrics_skip_langs_desc
import com.metrolist.shared.generated.resources.veloce_lyrics_target_auto
import com.metrolist.shared.generated.resources.veloce_lyrics_target_lang
import com.metrolist.shared.generated.resources.veloce_lyrics_translation_section
import com.metrolist.shared.generated.resources.veloce_mix_cinematic
import com.metrolist.shared.generated.resources.veloce_mix_curve
import com.metrolist.shared.generated.resources.veloce_mix_curve_equal_power
import com.metrolist.shared.generated.resources.veloce_mix_curve_exp
import com.metrolist.shared.generated.resources.veloce_mix_curve_linear
import com.metrolist.shared.generated.resources.veloce_mix_curve_scurve
import com.metrolist.shared.generated.resources.veloce_mix_curve_vdip
import com.metrolist.shared.generated.resources.veloce_mix_custom
import com.metrolist.shared.generated.resources.veloce_mix_dj
import com.metrolist.shared.generated.resources.veloce_mix_duration
import com.metrolist.shared.generated.resources.veloce_mix_gapless
import com.metrolist.shared.generated.resources.veloce_mix_off
import com.metrolist.shared.generated.resources.veloce_mix_overlap
import com.metrolist.shared.generated.resources.veloce_mix_radio
import com.metrolist.shared.generated.resources.veloce_mix_section
import com.metrolist.shared.generated.resources.veloce_mix_smooth
import com.metrolist.shared.generated.resources.veloce_mix_vdip
import com.metrolist.shared.generated.resources.veloce_onboarding_replay
import com.metrolist.shared.generated.resources.veloce_player_like_style
import com.metrolist.shared.generated.resources.veloce_search_retap_keyboard
import com.metrolist.shared.generated.resources.veloce_search_retap_keyboard_desc
import com.metrolist.shared.generated.resources.veloce_seekbar_style
import com.metrolist.shared.generated.resources.veloce_seekbar_thumb
import com.metrolist.shared.generated.resources.veloce_seekbar_thumbless
import com.metrolist.shared.generated.resources.veloce_settings_audio_playback
import com.metrolist.shared.generated.resources.veloce_settings_audio_playback_desc
import com.metrolist.shared.generated.resources.veloce_settings_fullscreen_lyrics
import com.metrolist.shared.generated.resources.veloce_settings_fullscreen_lyrics_desc
import com.metrolist.shared.generated.resources.veloce_settings_gestures
import com.metrolist.shared.generated.resources.veloce_settings_gestures_desc
import com.metrolist.shared.generated.resources.veloce_settings_language
import com.metrolist.shared.generated.resources.veloce_settings_language_desc
import com.metrolist.shared.generated.resources.veloce_settings_local_stats
import com.metrolist.shared.generated.resources.veloce_settings_local_stats_desc
import com.metrolist.shared.generated.resources.veloce_settings_storage_about
import com.metrolist.shared.generated.resources.veloce_settings_storage_about_desc
import com.metrolist.shared.generated.resources.veloce_settings_title
import com.metrolist.shared.generated.resources.veloce_source_album
import com.metrolist.shared.generated.resources.veloce_source_custom
import com.metrolist.shared.generated.resources.veloce_source_preset
import com.metrolist.shared.generated.resources.veloce_surface_acrylic
import com.metrolist.shared.generated.resources.veloce_surface_amoled
import com.metrolist.shared.generated.resources.veloce_surface_clay
import com.metrolist.shared.generated.resources.veloce_surface_frosted
import com.metrolist.shared.generated.resources.veloce_surface_liquid
import com.metrolist.shared.generated.resources.veloce_surface_prism
import com.metrolist.shared.generated.resources.veloce_surface_real_liquid
import com.metrolist.shared.generated.resources.veloce_surface_solid
import com.metrolist.shared.generated.resources.veloce_surface_titanium
import com.metrolist.shared.generated.resources.veloce_surface_velvet
import com.metrolist.shared.generated.resources.veloce_tab_lyrics
import com.metrolist.shared.generated.resources.veloce_tab_queue
import com.metrolist.shared.generated.resources.veloce_theme_studio_title
import com.metrolist.shared.generated.resources.veloce_data_saver_disable_video
import com.metrolist.shared.generated.resources.veloce_data_saver_disable_video_desc
import com.metrolist.shared.generated.resources.veloce_data_saver_keep_video_mini
import com.metrolist.shared.generated.resources.veloce_data_saver_keep_video_mini_desc
import com.metrolist.shared.generated.resources.veloce_data_saver_master
import com.metrolist.shared.generated.resources.veloce_data_saver_master_desc
import com.metrolist.shared.generated.resources.veloce_battery_saver_master
import com.metrolist.shared.generated.resources.veloce_battery_saver_master_desc
import com.metrolist.shared.generated.resources.veloce_battery_saver_section
import com.metrolist.shared.generated.resources.veloce_cat_appearance
import com.metrolist.shared.generated.resources.veloce_cat_appearance_desc
import com.metrolist.shared.generated.resources.veloce_cat_discovery
import com.metrolist.shared.generated.resources.veloce_cat_discovery_desc
import com.metrolist.shared.generated.resources.veloce_cat_gestures
import com.metrolist.shared.generated.resources.veloce_cat_gestures_desc
import com.metrolist.shared.generated.resources.veloce_cat_lyrics
import com.metrolist.shared.generated.resources.veloce_cat_lyrics_desc
import com.metrolist.shared.generated.resources.veloce_cat_playback
import com.metrolist.shared.generated.resources.veloce_cat_playback_desc
import com.metrolist.shared.generated.resources.veloce_cat_system
import com.metrolist.shared.generated.resources.veloce_cat_system_desc
import com.metrolist.shared.generated.resources.veloce_data_saver_section
import com.metrolist.shared.generated.resources.veloce_data_saver_stop_autoload
import com.metrolist.shared.generated.resources.veloce_data_saver_stop_autoload_desc
import com.metrolist.shared.generated.resources.veloce_genre_explorer_desc
import com.metrolist.shared.generated.resources.veloce_genre_explorer_section
import com.metrolist.shared.generated.resources.veloce_genre_style_galaxy
import com.metrolist.shared.generated.resources.veloce_genre_style_world
import com.metrolist.shared.generated.resources.veloce_gesture_profile_active_hint
import com.metrolist.shared.generated.resources.veloce_gesture_profile_phone
import com.metrolist.shared.generated.resources.veloce_gesture_profile_tablet
import com.metrolist.shared.generated.resources.veloce_gesture_tablet_bar_expand
import com.metrolist.shared.generated.resources.veloce_gesture_tablet_bar_swipe
import com.metrolist.shared.generated.resources.veloce_gesture_tablet_swipe_up
import com.metrolist.shared.generated.resources.veloce_playback_section_audio
import com.metrolist.shared.generated.resources.veloce_playback_section_savings
import com.metrolist.shared.generated.resources.veloce_system_section_language
import com.metrolist.shared.generated.resources.veloce_system_section_storage
import com.metrolist.shared.generated.resources.veloce_video_quality
import com.metrolist.shared.generated.resources.veloce_video_quality_auto
import com.metrolist.shared.generated.resources.veloce_video_section
import com.metrolist.shared.generated.resources.veloce_video_skip_non_video
import com.metrolist.shared.generated.resources.veloce_video_skip_non_video_desc
import com.metrolist.shared.playback.QualityGuard
import com.metrolist.shared.playback.QualityGuardReason
import com.metrolist.shared.playback.playbackCrossfadeGains
import com.metrolist.shared.settings.MusicVideoQuality
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.settings.VeloceThemeStudio
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.VeloceColorSource
import com.metrolist.shared.ui.theme.VeloceCrossfadeCurve
import com.metrolist.shared.ui.theme.VeloceGenreGlobeStyle
import com.metrolist.shared.ui.theme.VeloceMixMode
import com.metrolist.shared.ui.theme.VelocePlayerSwipeUpAction
import com.metrolist.shared.ui.theme.VeloceSurfaceStyle
import com.metrolist.shared.ui.theme.veloceSurface
import java.util.Locale
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import kotlin.math.roundToInt

enum class VeloceSettingsSubPage {
    MAIN,
    QUALITY_GUARD,
    THEME_STUDIO,
    FULLSCREEN_LYRICS,
    PLAYBACK,
    GESTURES,
    LANGUAGE,
    STORAGE_ABOUT,
}

@Composable
fun VeloceSettingsScreen(
    initialSubPage: VeloceSettingsSubPage = VeloceSettingsSubPage.MAIN,
    onBack: () -> Unit,
    onOpenLogin: () -> Unit,
) {
    val layoutSpec = LocalVeloceLayoutSpec.current
    val useMasterDetail = layoutSpec.isTablet || layoutSpec.isPhoneLandscape
    var subPage by remember(initialSubPage, useMasterDetail) {
        mutableStateOf(
            if (useMasterDetail && initialSubPage == VeloceSettingsSubPage.MAIN) {
                VeloceSettingsSubPage.THEME_STUDIO
            } else {
                initialSubPage
            },
        )
    }
    val handleBack = {
        if (!useMasterDetail && subPage != VeloceSettingsSubPage.MAIN && initialSubPage == VeloceSettingsSubPage.MAIN) {
            subPage = VeloceSettingsSubPage.MAIN
        } else {
            onBack()
        }
    }
    BackHandler(onBack = handleBack)

    val title =
        when (subPage) {
            VeloceSettingsSubPage.MAIN -> stringResource(Res.string.veloce_settings_title)
            VeloceSettingsSubPage.THEME_STUDIO -> stringResource(Res.string.veloce_cat_appearance)
            VeloceSettingsSubPage.FULLSCREEN_LYRICS -> stringResource(Res.string.veloce_cat_lyrics)
            VeloceSettingsSubPage.PLAYBACK -> stringResource(Res.string.veloce_cat_playback)
            VeloceSettingsSubPage.QUALITY_GUARD -> stringResource(Res.string.veloce_cat_discovery)
            VeloceSettingsSubPage.GESTURES -> stringResource(Res.string.veloce_cat_gestures)
            VeloceSettingsSubPage.LANGUAGE, VeloceSettingsSubPage.STORAGE_ABOUT -> stringResource(Res.string.veloce_cat_system)
        }

    @Composable
    fun SubPageContent(page: VeloceSettingsSubPage) {
        when (page) {
            VeloceSettingsSubPage.MAIN -> VeloceSettingsMain(
                onNavigateSubPage = { subPage = it },
                onOpenLogin = onOpenLogin,
            )
            VeloceSettingsSubPage.QUALITY_GUARD -> VeloceQualityGuardPage()
            VeloceSettingsSubPage.THEME_STUDIO -> {
                val context = LocalContext.current
                val playerConnection = LocalPlayerConnection.current
                val liveThemeState = LocalVeloceThemeState.current
                val bottomInset = LocalMiniPlayerBottomInset.current
                val currentSong by playerConnection?.currentSong?.collectAsState(initial = null)
                    ?: remember { mutableStateOf(null) }
                val isPlaying by playerConnection?.isPlaying?.collectAsState()
                    ?: remember { mutableStateOf(false) }
                val progress by playerConnection?.progress?.collectAsState()
                    ?: remember { mutableStateOf(0.35f) }
                val studioListState = rememberLazyListState()
                val isPreviewPinned by remember {
                    derivedStateOf {
                        studioListState.firstVisibleItemIndex > 0 || studioListState.firstVisibleItemScrollOffset > 8
                    }
                }
                val pinnedBgAlpha by animateFloatAsState(
                    targetValue = if (isPreviewPinned) 0.92f else 0f,
                    animationSpec = tween(180),
                    label = "themePreviewPinnedAlpha",
                )
                val micLauncher =
                    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                        Settings.shared.veloceFireflyAudioReactive = granted
                    }
                val previewSong =
                    currentSong ?: SongItem(
                        id = "veloce_preview",
                        title = "Veloce Audio",
                        artists = emptyList(),
                        album = null,
                        thumbnail = null,
                    )
                var showThemePreview by remember { mutableStateOf(true) }
                val useSideBySideTheme = layoutSpec.isTablet && layoutSpec.isLandscape

                val themePreviewCard: @Composable (Modifier) -> Unit = { cardMod ->
                    Column(
                        modifier =
                            cardMod
                                .veloceSurface(shape = RoundedCornerShape(16.dp), elevated = false, state = liveThemeState)
                                .background(liveThemeState.backgroundColor.copy(alpha = 0.78f), RoundedCornerShape(16.dp))
                                .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(Res.string.veloce_preview_show),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            FilterChip(
                                selected = showThemePreview,
                                onClick = { showThemePreview = !showThemePreview },
                                label = {
                                    Text(
                                        text = stringResource(if (showThemePreview) Res.string.veloce_preview_hide else Res.string.veloce_preview_show),
                                        maxLines = 1,
                                    )
                                },
                            )
                        }
                        AnimatedVisibility(visible = showThemePreview) {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(if (useSideBySideTheme) 168.dp else if (layoutSpec.isPhoneLandscape) 86.dp else 112.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                            ) {
                                VeloceBackdrop(
                                    artworkUrl = currentSong?.thumbnail,
                                    isPlaying = isPlaying,
                                    state = liveThemeState,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                VeloceMiniPlayer(
                                    song = previewSong,
                                    isPlaying = isPlaying,
                                    progress = progress,
                                    coverSeedColor = liveThemeState.accentColor,
                                    onTogglePlayPause = { playerConnection?.togglePlayPause() },
                                    onSkipNext = { playerConnection?.skipToNext() },
                                    onSkipPrevious = { playerConnection?.skipToPrevious() },
                                    onExpand = {},
                                    modifier = Modifier.align(Alignment.Center),
                                )
                            }
                        }
                    }
                }

                val themeStudioList: @Composable (Modifier) -> Unit = { listMod ->
                    LazyColumn(
                        state = studioListState,
                        modifier = listMod,
                        contentPadding = PaddingValues(bottom = bottomInset + 24.dp),
                    ) {
                        if (!useSideBySideTheme) {
                            stickyHeader(key = "theme_live_preview") {
                                Column(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .background(
                                                liveThemeState.backgroundColor.copy(alpha = if (isPreviewPinned) 0.94f else 0.72f),
                                                RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
                                            ).padding(horizontal = 16.dp, vertical = 6.dp),
                                ) {
                                    themePreviewCard(Modifier.fillMaxWidth())
                                    if (pinnedBgAlpha > 0.01f) {
                                        Spacer(Modifier.height(4.dp))
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .height(1.dp)
                                                    .background(Color.White.copy(alpha = pinnedBgAlpha * 0.14f)),
                                        )
                                    }
                                }
                            }
                        }
                        item(key = "studio") {
                            VeloceThemeStudio(
                                onAccentChanged = { color -> Settings.shared.selectedThemeColor = color },
                                onRequestAudioReactiveToggle = { enable ->
                                    if (!enable) {
                                        Settings.shared.veloceFireflyAudioReactive = false
                                    } else if (
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                                        PackageManager.PERMISSION_GRANTED
                                    ) {
                                        Settings.shared.veloceFireflyAudioReactive = true
                                    } else {
                                        micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                liveThemeState = liveThemeState,
                                showInlinePreview = false,
                                isTablet = layoutSpec.isTablet,
                            )
                        }
                    }
                }

                if (useSideBySideTheme) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Top Horizontal Preview Box (~45% height when open, slim toggle header when collapsed)
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .then(if (showThemePreview) Modifier.weight(0.45f) else Modifier)
                                    .animateContentSize(),
                        ) {
                            Column(
                                modifier =
                                    Modifier
                                        .then(if (showThemePreview) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
                                        .veloceSurface(shape = RoundedCornerShape(18.dp), elevated = true, state = liveThemeState)
                                        .background(liveThemeState.backgroundColor.copy(alpha = 0.72f), RoundedCornerShape(18.dp))
                                        .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = stringResource(Res.string.veloce_preview_show),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                    FilterChip(
                                        selected = showThemePreview,
                                        onClick = { showThemePreview = !showThemePreview },
                                        label = {
                                            Text(
                                                text = stringResource(if (showThemePreview) Res.string.veloce_preview_hide else Res.string.veloce_preview_show),
                                                maxLines = 1,
                                            )
                                        },
                                    )
                                }
                                if (showThemePreview) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp)),
                                    ) {
                                        VeloceBackdrop(
                                            artworkUrl = currentSong?.thumbnail,
                                            isPlaying = isPlaying,
                                            state = liveThemeState,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        VeloceMiniPlayer(
                                            song = previewSong,
                                            isPlaying = isPlaying,
                                            progress = progress,
                                            coverSeedColor = liveThemeState.accentColor,
                                            onTogglePlayPause = { playerConnection?.togglePlayPause() },
                                            onSkipNext = { playerConnection?.skipToNext() },
                                            onSkipPrevious = { playerConnection?.skipToPrevious() },
                                            onExpand = {},
                                            modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
                                        )
                                    }
                                }
                            }
                        }

                        // Bottom Separate Scrollable Settings Card (~55% height when preview open)
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .weight(if (showThemePreview) 0.55f else 1f)
                                    .veloceSurface(shape = RoundedCornerShape(18.dp), elevated = false, state = liveThemeState)
                                    .clip(RoundedCornerShape(18.dp)),
                        ) {
                            themeStudioList(Modifier.fillMaxSize())
                        }
                    }
                } else {
                    themeStudioList(Modifier.fillMaxSize())
                }
            }
            VeloceSettingsSubPage.FULLSCREEN_LYRICS -> VeloceFullscreenLyricsSettingsPage()
            VeloceSettingsSubPage.PLAYBACK -> VelocePlaybackSettingsPage()
            VeloceSettingsSubPage.GESTURES -> VeloceGesturesSettingsPage()
            VeloceSettingsSubPage.LANGUAGE, VeloceSettingsSubPage.STORAGE_ABOUT -> VeloceStorageAboutPage()
        }
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .then(if (layoutSpec.isTablet) Modifier else Modifier.navigationBarsPadding()),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = if (layoutSpec.isPhoneLandscape) 4.dp else 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = handleBack) {
                Icon(
                    imageVector = VeloceIcons.ChevronLeft,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
            Text(
                text = if (useMasterDetail) "${stringResource(Res.string.veloce_settings_title)} · $title" else title,
                fontSize = if (layoutSpec.isPhoneLandscape) 18.sp else 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (useMasterDetail) {
            // Master-Detail two-pane Settings for Tablet & Phone Landscape
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(modifier = Modifier.width(if (layoutSpec.isTablet) 304.dp else 236.dp).fillMaxHeight()) {
                    VeloceSettingsMain(
                        selectedSubPage = if (subPage == VeloceSettingsSubPage.MAIN) VeloceSettingsSubPage.THEME_STUDIO else subPage,
                        compactMasterMode = true,
                        onNavigateSubPage = { subPage = it },
                        onOpenLogin = onOpenLogin,
                    )
                }
                Box(
                    modifier =
                        Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .padding(vertical = 8.dp)
                            .background(Color.White.copy(alpha = 0.10f)),
                )
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    SubPageContent(if (subPage == VeloceSettingsSubPage.MAIN) VeloceSettingsSubPage.THEME_STUDIO else subPage)
                }
            }
        } else {
            SubPageContent(subPage)
        }
    }
}

@Composable
private fun VeloceSettingsMain(
    selectedSubPage: VeloceSettingsSubPage? = null,
    compactMasterMode: Boolean = false,
    onNavigateSubPage: (VeloceSettingsSubPage) -> Unit,
    onOpenLogin: () -> Unit,
) {
    val settings = Settings.shared
    val themeState = LocalVeloceThemeState.current
    val blockedLog by QualityGuard.blockedLog.collectAsState()
    val scope = rememberCoroutineScope()
    val isSignedIn = settings.accountName.isNotBlank() || settings.innerTubeCookie.isNotBlank()
    val accountThumb = settings.accountThumbnail.trim()
    var showSignOutConfirm by remember { mutableStateOf(false) }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            containerColor = Color(0xFF151922),
            titleContentColor = Color.White,
            textContentColor = Color.White.copy(alpha = 0.82f),
            title = {
                Text(
                    text = stringResource(Res.string.veloce_sign_out_confirm_title),
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(text = stringResource(Res.string.veloce_sign_out_confirm_desc))
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    onClick = {
                        showSignOutConfirm = false
                        scope.launch { AuthManager().clearAllCredentials() }
                    },
                ) {
                    Text(
                        text = stringResource(Res.string.veloce_account_sign_out),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) {
                    Text(stringResource(Res.string.cancel), color = Color.White.copy(alpha = 0.78f))
                }
            },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = if (compactMasterMode) 10.dp else 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(if (compactMasterMode) 8.dp else 12.dp),
    ) {
        // Account Card (compact single-row in Master-Detail so all 7 categories remain visible without clipping)
        item(key = "account_card") {
            if (compactMasterMode) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .veloceSurface(shape = RoundedCornerShape(14.dp), elevated = true, state = themeState)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(themeState.accentColor.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        val initial = settings.accountName.trim().firstOrNull()?.uppercaseChar()?.toString()
                        when {
                            accountThumb.isNotBlank() -> {
                                AsyncImage(
                                    model = accountThumb,
                                    contentDescription = settings.accountName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                )
                            }
                            initial != null -> {
                                Text(initial, color = themeState.accentColor, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            else -> {
                                Icon(VeloceIcons.Person, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSignedIn) settings.accountName.ifBlank { "YouTube Music" } else stringResource(Res.string.veloce_account_sign_in),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text =
                                if (isSignedIn) {
                                    settings.accountEmail.ifBlank { stringResource(Res.string.veloce_account_signed_in_desc) }
                                } else {
                                    stringResource(Res.string.veloce_account_sign_in_desc)
                                },
                            style = MaterialTheme.typography.labelSmall,
                            color = themeState.secondaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    TextButton(
                        onClick = {
                            if (isSignedIn) {
                                showSignOutConfirm = true
                            } else {
                                onOpenLogin()
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = stringResource(if (isSignedIn) Res.string.veloce_account_sign_out else Res.string.veloce_account_sign_in),
                            color = themeState.accentColor,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                }
            } else {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .veloceSurface(shape = RoundedCornerShape(14.dp), elevated = true, state = themeState)
                        .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier =
                            Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(themeState.accentColor.copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        val initial = settings.accountName.trim().firstOrNull()?.uppercaseChar()?.toString()
                        when {
                            accountThumb.isNotBlank() -> {
                                AsyncImage(
                                    model = accountThumb,
                                    contentDescription = settings.accountName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                )
                            }
                            initial != null -> {
                                Text(
                                    text = initial,
                                    color = themeState.accentColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = VeloceIcons.Person,
                                    contentDescription = null,
                                    tint = themeState.accentColor,
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isSignedIn) settings.accountName.ifBlank { "YouTube Music" } else stringResource(Res.string.veloce_account_sign_in),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text =
                                if (isSignedIn) {
                                    settings.accountEmail.ifBlank { stringResource(Res.string.veloce_account_signed_in_desc) }
                                } else {
                                    stringResource(Res.string.veloce_account_sign_in_desc)
                                },
                            style = MaterialTheme.typography.bodySmall,
                            color = themeState.secondaryTextColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (isSignedIn) {
                    OutlinedButton(
                        onClick = { showSignOutConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(Res.string.veloce_account_sign_out), color = Color.White)
                    }
                } else {
                    Button(
                        onClick = onOpenLogin,
                        colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(Res.string.veloce_account_sign_in),
                            color = themeState.onAccentColor,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            }
        }

        // 6 Logical Settings Categories
        item(key = "nav_theme") {
            val sourceLabel =
                when (settings.veloceColorSource) {
                    VeloceColorSource.PRESET -> stringResource(Res.string.veloce_source_preset)
                    VeloceColorSource.CUSTOM -> stringResource(Res.string.veloce_source_custom)
                    VeloceColorSource.ALBUM_ART_AUTO -> stringResource(Res.string.veloce_source_album)
                }
            val surfaceLabel =
                when (settings.veloceSurfaceStyle) {
                    VeloceSurfaceStyle.SOLID_SPOTIFY -> stringResource(Res.string.veloce_surface_solid)
                    VeloceSurfaceStyle.AMOLED_EDGE -> stringResource(Res.string.veloce_surface_amoled)
                    VeloceSurfaceStyle.VELVET_MATTE -> stringResource(Res.string.veloce_surface_velvet)
                    VeloceSurfaceStyle.BRUSHED_TITANIUM -> stringResource(Res.string.veloce_surface_titanium)
                    VeloceSurfaceStyle.SOFT_CLAY -> stringResource(Res.string.veloce_surface_clay)
                    VeloceSurfaceStyle.FROSTED_GLASS -> stringResource(Res.string.veloce_surface_frosted)
                    VeloceSurfaceStyle.ACRYLIC -> stringResource(Res.string.veloce_surface_acrylic)
                    VeloceSurfaceStyle.LIQUID_GLASS -> stringResource(Res.string.veloce_surface_liquid)
                    VeloceSurfaceStyle.REAL_LIQUID_GLASS -> stringResource(Res.string.veloce_surface_real_liquid)
                    VeloceSurfaceStyle.PRISM_GLASS -> stringResource(Res.string.veloce_surface_prism)
                }
            SettingsNavRow(
                icon = VeloceIcons.Palette,
                title = stringResource(Res.string.veloce_cat_appearance),
                subtitle = "$sourceLabel • $surfaceLabel",
                selected = selectedSubPage == VeloceSettingsSubPage.THEME_STUDIO,
                compact = compactMasterMode,
                onClick = { onNavigateSubPage(VeloceSettingsSubPage.THEME_STUDIO) },
            )
        }

        item(key = "nav_fullscreen_lyrics") {
            SettingsNavRow(
                icon = VeloceIcons.Lyrics,
                title = stringResource(Res.string.veloce_cat_lyrics),
                subtitle = stringResource(Res.string.veloce_cat_lyrics_desc),
                selected = selectedSubPage == VeloceSettingsSubPage.FULLSCREEN_LYRICS,
                compact = compactMasterMode,
                onClick = { onNavigateSubPage(VeloceSettingsSubPage.FULLSCREEN_LYRICS) },
            )
        }

        item(key = "nav_playback") {
            SettingsNavRow(
                icon = VeloceIcons.MusicNote,
                title = stringResource(Res.string.veloce_cat_playback),
                subtitle = stringResource(Res.string.veloce_cat_playback_desc),
                selected = selectedSubPage == VeloceSettingsSubPage.PLAYBACK,
                compact = compactMasterMode,
                onClick = { onNavigateSubPage(VeloceSettingsSubPage.PLAYBACK) },
            )
        }

        item(key = "nav_quality") {
            SettingsNavRow(
                icon = VeloceIcons.Shield,
                title = stringResource(Res.string.veloce_cat_discovery),
                subtitle =
                    if (blockedLog.isNotEmpty()) {
                        stringResource(Res.string.veloce_blocked_count_badge, blockedLog.size)
                    } else {
                        stringResource(Res.string.veloce_cat_discovery_desc)
                    },
                selected = selectedSubPage == VeloceSettingsSubPage.QUALITY_GUARD,
                compact = compactMasterMode,
                onClick = { onNavigateSubPage(VeloceSettingsSubPage.QUALITY_GUARD) },
            )
        }

        item(key = "nav_gestures") {
            SettingsNavRow(
                icon = VeloceIcons.Gesture,
                title = stringResource(Res.string.veloce_cat_gestures),
                subtitle = stringResource(Res.string.veloce_cat_gestures_desc),
                selected = selectedSubPage == VeloceSettingsSubPage.GESTURES,
                compact = compactMasterMode,
                onClick = { onNavigateSubPage(VeloceSettingsSubPage.GESTURES) },
            )
        }

        item(key = "nav_storage") {
            SettingsNavRow(
                icon = VeloceIcons.Globe,
                title = stringResource(Res.string.veloce_cat_system),
                subtitle = stringResource(Res.string.veloce_cat_system_desc),
                selected = selectedSubPage == VeloceSettingsSubPage.STORAGE_ABOUT || selectedSubPage == VeloceSettingsSubPage.LANGUAGE,
                compact = compactMasterMode,
                onClick = { onNavigateSubPage(VeloceSettingsSubPage.STORAGE_ABOUT) },
            )
        }
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean = false,
    compact: Boolean = false,
    onClick: () -> Unit,
) {
    val themeState = LocalVeloceThemeState.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .veloceSurface(shape = shape, elevated = selected, state = themeState)
                .then(
                    if (selected) {
                        Modifier
                            .background(themeState.accentColor.copy(alpha = 0.16f), shape)
                            .border(1.dp, themeState.accentColor.copy(alpha = 0.55f), shape)
                    } else {
                        Modifier
                    },
                ).clickable(onClick = onClick)
                .padding(horizontal = if (compact) 12.dp else 16.dp, vertical = if (compact) 11.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = themeState.accentColor,
            modifier = Modifier.size(if (compact) 21.dp else 24.dp),
        )
        Spacer(Modifier.width(if (compact) 11.dp else 14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = themeState.secondaryTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    description: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    showSurface: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    val themeState = LocalVeloceThemeState.current
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .then(
                    if (showSurface) {
                        Modifier.veloceSurface(shape = RoundedCornerShape(12.dp), elevated = false, state = themeState)
                    } else {
                        Modifier.clip(RoundedCornerShape(10.dp))
                    },
                ).clickable(enabled = enabled) { onCheckedChange(!checked) }
                .padding(horizontal = if (showSurface) 14.dp else 4.dp, vertical = if (showSurface) 12.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) Color.White else Color.White.copy(alpha = 0.45f),
            )
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = themeState.secondaryTextColor,
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

@Composable
private fun VeloceQualityGuardPage() {
    val settings = Settings.shared
    val themeState = LocalVeloceThemeState.current
    val blockedLog by QualityGuard.blockedLog.collectAsState()
    val viewPresets = remember { listOf(1_000L, 5_000L, 10_000L, 50_000L, 100_000L, 500_000L, 1_000_000L) }
    val likePresets = remember { listOf(50L, 100L, 250L, 500L, 1_000L, 5_000L) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Discovery: 3D Genre Globe Style & Local Listening Stats
        item(key = "disc_globe_style") {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .veloceSurface(shape = RoundedCornerShape(14.dp), state = themeState)
                        .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(Res.string.veloce_genre_explorer_section),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = themeState.accentColor,
                )
                Text(
                    text = stringResource(Res.string.veloce_genre_explorer_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = themeState.secondaryTextColor,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.veloceGenreGlobeStyle == VeloceGenreGlobeStyle.WORLD_ATLAS,
                        onClick = { settings.veloceGenreGlobeStyle = VeloceGenreGlobeStyle.WORLD_ATLAS },
                        label = { Text(stringResource(Res.string.veloce_genre_style_world)) },
                    )
                    FilterChip(
                        selected = settings.veloceGenreGlobeStyle == VeloceGenreGlobeStyle.GALAXY,
                        onClick = { settings.veloceGenreGlobeStyle = VeloceGenreGlobeStyle.GALAXY },
                        label = { Text(stringResource(Res.string.veloce_genre_style_galaxy)) },
                    )
                }
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_settings_local_stats),
                    description = stringResource(Res.string.veloce_settings_local_stats_desc),
                    checked = settings.veloceLocalStatsEnabled,
                    showSurface = false,
                    onCheckedChange = { settings.veloceLocalStatsEnabled = it },
                )
            }
        }
        item(key = "qg_section_hdr") {
            Text(
                text = stringResource(Res.string.quality_guard_title),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = themeState.accentColor,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        item(key = "qg_master") {
            SettingsSwitchRow(
                title = stringResource(Res.string.quality_guard_enabled),
                description = stringResource(Res.string.quality_guard_enabled_desc),
                checked = settings.qualityGuardEnabled,
                onCheckedChange = { settings.qualityGuardEnabled = it },
            )
        }
        item(key = "qg_source_hdr") {
            Text(
                text = stringResource(Res.string.quality_guard_group_source),
                style = MaterialTheme.typography.labelLarge,
                color = themeState.accentColor,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        item(key = "qg_atv") {
            SettingsSwitchRow(
                title = stringResource(Res.string.quality_guard_official_atv_only),
                description = stringResource(Res.string.quality_guard_official_atv_only_desc),
                checked = settings.qualityGuardOfficialAtvOnly,
                enabled = settings.qualityGuardEnabled,
                onCheckedChange = { settings.qualityGuardOfficialAtvOnly = it },
            )
        }
        item(key = "qg_omv") {
            SettingsSwitchRow(
                title = stringResource(Res.string.quality_guard_allow_omv),
                description = stringResource(Res.string.quality_guard_allow_omv_desc),
                checked = settings.qualityGuardAllowOfficialVideos,
                enabled = settings.qualityGuardEnabled && settings.qualityGuardOfficialAtvOnly,
                onCheckedChange = { settings.qualityGuardAllowOfficialVideos = it },
            )
        }
        item(key = "qg_diversity") {
            SettingsSwitchRow(
                title = stringResource(Res.string.quality_guard_artist_diversity),
                description = stringResource(Res.string.quality_guard_artist_diversity_desc),
                checked = settings.qualityGuardArtistDiversity,
                enabled = settings.qualityGuardEnabled,
                onCheckedChange = { settings.qualityGuardArtistDiversity = it },
            )
        }
        item(key = "qg_pop_hdr") {
            Text(
                text = stringResource(Res.string.quality_guard_group_popularity),
                style = MaterialTheme.typography.labelLarge,
                color = themeState.accentColor,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        item(key = "qg_views") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.quality_guard_min_views),
                    checked = settings.qualityGuardMinViewsEnabled,
                    enabled = settings.qualityGuardEnabled,
                    onCheckedChange = { settings.qualityGuardMinViewsEnabled = it },
                )
                if (settings.qualityGuardEnabled && settings.qualityGuardMinViewsEnabled) {
                    VeloceThresholdCard(
                        currentValue = settings.qualityGuardMinViews,
                        presets = viewPresets,
                        onValueSelected = { settings.qualityGuardMinViews = it },
                    )
                }
            }
        }
        item(key = "qg_likes") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.quality_guard_min_likes),
                    checked = settings.qualityGuardMinLikesEnabled,
                    enabled = settings.qualityGuardEnabled,
                    onCheckedChange = { settings.qualityGuardMinLikesEnabled = it },
                )
                if (settings.qualityGuardEnabled && settings.qualityGuardMinLikesEnabled) {
                    VeloceThresholdCard(
                        currentValue = settings.qualityGuardMinLikes,
                        presets = likePresets,
                        onValueSelected = { settings.qualityGuardMinLikes = it },
                    )
                }
            }
        }
        item(key = "qg_dur_hdr") {
            Text(
                text = stringResource(Res.string.quality_guard_group_duration),
                style = MaterialTheme.typography.labelLarge,
                color = themeState.accentColor,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        item(key = "qg_dur") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.quality_guard_duration_enabled),
                    description = stringResource(Res.string.quality_guard_duration_enabled_desc),
                    checked = settings.qualityGuardDurationEnabled,
                    enabled = settings.qualityGuardEnabled,
                    onCheckedChange = { settings.qualityGuardDurationEnabled = it },
                )
                if (settings.qualityGuardEnabled && settings.qualityGuardDurationEnabled) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .veloceSurface(shape = RoundedCornerShape(12.dp), state = themeState)
                                .padding(14.dp),
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(Res.string.quality_guard_min_duration), color = Color.White)
                            Text(formatSec(settings.qualityGuardMinDurationSec), color = themeState.accentColor)
                        }
                        Slider(
                            value = settings.qualityGuardMinDurationSec.toFloat(),
                            onValueChange = {
                                val next = (it / 5f).roundToInt() * 5
                                settings.qualityGuardMinDurationSec = next.coerceAtMost(settings.qualityGuardMaxDurationSec)
                            },
                            valueRange = 0f..300f,
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stringResource(Res.string.quality_guard_max_duration), color = Color.White)
                            Text(formatSec(settings.qualityGuardMaxDurationSec), color = themeState.accentColor)
                        }
                        Slider(
                            value = settings.qualityGuardMaxDurationSec.toFloat(),
                            onValueChange = {
                                val next = (it / 30f).roundToInt() * 30
                                settings.qualityGuardMaxDurationSec = next.coerceAtLeast(settings.qualityGuardMinDurationSec)
                            },
                            valueRange = 120f..1800f,
                        )
                    }
                }
            }
        }
        item(key = "qg_kw_hdr") {
            Text(
                text = stringResource(Res.string.quality_guard_group_blacklist),
                style = MaterialTheme.typography.labelLarge,
                color = themeState.accentColor,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        item(key = "qg_kw") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.quality_guard_blacklist_enabled),
                    description = stringResource(Res.string.quality_guard_blacklist_enabled_desc),
                    checked = settings.qualityGuardBlacklistEnabled,
                    enabled = settings.qualityGuardEnabled,
                    onCheckedChange = { settings.qualityGuardBlacklistEnabled = it },
                )
                if (settings.qualityGuardEnabled && settings.qualityGuardBlacklistEnabled) {
                    VeloceBlacklistCard(
                        rawKeywords = settings.qualityGuardBlacklistKeywords,
                        onKeywordsChanged = { settings.qualityGuardBlacklistKeywords = it },
                    )
                }
            }
        }
        item(key = "qg_log_hdr") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.quality_guard_group_log, blockedLog.size),
                    style = MaterialTheme.typography.labelLarge,
                    color = themeState.accentColor,
                )
                if (blockedLog.isNotEmpty()) {
                    TextButton(onClick = QualityGuard::clearLog) {
                        Text(stringResource(Res.string.quality_guard_log_clear), color = Color.White)
                    }
                }
            }
        }
        item(key = "qg_log_body") {
            if (blockedLog.isEmpty()) {
                Text(
                    text = stringResource(Res.string.quality_guard_log_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = themeState.secondaryTextColor,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    blockedLog.take(20).forEach { entry ->
                        val reasonLabel =
                            when (entry.reason) {
                                QualityGuardReason.UNOFFICIAL_UGC -> stringResource(Res.string.quality_guard_reason_ugc)
                                QualityGuardReason.TOO_SHORT -> stringResource(Res.string.quality_guard_reason_short)
                                QualityGuardReason.TOO_LONG -> stringResource(Res.string.quality_guard_reason_long)
                                QualityGuardReason.BLACKLISTED_KEYWORD -> stringResource(Res.string.quality_guard_reason_keyword)
                                QualityGuardReason.LOW_VIEWS -> stringResource(Res.string.quality_guard_reason_views)
                                QualityGuardReason.LOW_LIKES -> stringResource(Res.string.quality_guard_reason_likes)
                            }
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .veloceSurface(shape = RoundedCornerShape(10.dp), state = themeState)
                                    .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(entry.artist, color = themeState.secondaryTextColor, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(reasonLabel, color = themeState.accentColor, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun VeloceThresholdCard(
    currentValue: Long,
    presets: List<Long>,
    onValueSelected: (Long) -> Unit,
) {
    val themeState = LocalVeloceThemeState.current
    var draft by remember(currentValue) { mutableStateOf(currentValue.toString()) }
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .veloceSurface(shape = RoundedCornerShape(12.dp), state = themeState)
                .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            presets.forEach { preset ->
                FilterChip(
                    selected = currentValue == preset,
                    onClick = { onValueSelected(preset) },
                    label = { Text(QualityGuard.formatCompactCount(preset)) },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it.filter(Char::isDigit).take(10) },
                label = { Text(stringResource(Res.string.quality_guard_custom_value)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
            Button(onClick = { draft.toLongOrNull()?.takeIf { it >= 0L }?.let(onValueSelected) }) {
                Text(stringResource(Res.string.quality_guard_apply))
            }
        }
    }
}

@Composable
private fun VeloceBlacklistCard(
    rawKeywords: String,
    onKeywordsChanged: (String) -> Unit,
) {
    val themeState = LocalVeloceThemeState.current
    val keywords = remember(rawKeywords) { QualityGuard.parsedKeywords(rawKeywords) }
    var draft by remember { mutableStateOf("") }
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .veloceSurface(shape = RoundedCornerShape(12.dp), state = themeState)
                .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            keywords.forEach { kw ->
                InputChip(
                    selected = false,
                    onClick = { onKeywordsChanged(QualityGuard.formatKeywords(keywords.filterNot { it == kw })) },
                    label = { Text(kw) },
                    trailingIcon = {
                        Icon(VeloceIcons.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text(stringResource(Res.string.quality_guard_blacklist_add_hint)) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = {
                    val trimmed = draft.trim()
                    if (trimmed.isNotEmpty()) {
                        onKeywordsChanged(QualityGuard.formatKeywords(keywords + trimmed))
                        draft = ""
                    }
                },
            ) {
                Text(stringResource(Res.string.quality_guard_blacklist_add))
            }
        }
        OutlinedButton(onClick = { onKeywordsChanged(QualityGuard.DEFAULT_BLACKLIST_KEYWORDS) }) {
            Text(stringResource(Res.string.quality_guard_blacklist_reset))
        }
    }
}

@Composable
private fun VelocePlaybackSettingsPage() {
    val settings = Settings.shared
    val themeState = LocalVeloceThemeState.current
    val playerConnection = LocalPlayerConnection.current
    val qualities =
        listOf(
            "AUTO" to stringResource(Res.string.audio_quality_auto),
            "HIGH" to stringResource(Res.string.audio_quality_high),
            "LOW" to stringResource(Res.string.audio_quality_low),
        )
    val videoQualities =
        listOf(
            MusicVideoQuality.AUTO to stringResource(Res.string.veloce_video_quality_auto),
            MusicVideoQuality.P480 to "480p",
            MusicVideoQuality.P720 to "720p",
            MusicVideoQuality.P1080 to "1080p",
            MusicVideoQuality.P1440 to "1440p",
            MusicVideoQuality.P2160 to "2160p",
        )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "pb_audio_hdr") {
            Text(
                text = stringResource(Res.string.veloce_playback_section_audio),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = themeState.accentColor,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        item(key = "pb_quality") {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .veloceSurface(shape = RoundedCornerShape(12.dp), state = themeState)
                        .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(stringResource(Res.string.audio_quality), color = Color.White, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    qualities.forEach { (id, label) ->
                        FilterChip(
                            selected = settings.audioQuality == id,
                            onClick = { settings.audioQuality = id },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }
        item(key = "pb_norm") {
            SettingsSwitchRow(
                title = stringResource(Res.string.audio_normalization),
                checked = settings.audioNormalization,
                onCheckedChange = { settings.audioNormalization = it },
            )
        }
        item(key = "pb_silence") {
            SettingsSwitchRow(
                title = stringResource(Res.string.skip_silence),
                checked = settings.skipSilence,
                onCheckedChange = { settings.skipSilence = it },
            )
        }
        item(key = "pb_autoload") {
            SettingsSwitchRow(
                title = stringResource(Res.string.auto_load_more),
                checked = settings.autoLoadMore,
                onCheckedChange = { settings.autoLoadMore = it },
            )
        }
        item(key = "pb_video_quality") {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .veloceSurface(shape = RoundedCornerShape(12.dp), state = themeState)
                        .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(stringResource(Res.string.veloce_video_section), color = themeState.accentColor, fontWeight = FontWeight.Bold)
                Text(stringResource(Res.string.veloce_video_quality), color = Color.White, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    videoQualities.forEach { (quality, label) ->
                        FilterChip(
                            selected = settings.musicVideoQuality == quality,
                            onClick = {
                                settings.musicVideoQuality = quality
                                playerConnection?.changeMusicVideoResolution(quality)
                            },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }
        item(key = "pb_video_skip") {
            SettingsSwitchRow(
                title = stringResource(Res.string.veloce_video_skip_non_video),
                description = stringResource(Res.string.veloce_video_skip_non_video_desc),
                checked = settings.veloceVideoSkipNonVideoTracks,
                onCheckedChange = { settings.veloceVideoSkipNonVideoTracks = it },
            )
        }
        item(key = "pb_savings_hdr") {
            Text(
                text = stringResource(Res.string.veloce_playback_section_savings),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = themeState.accentColor,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        item(key = "pb_data_saver") {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .veloceSurface(shape = RoundedCornerShape(12.dp), state = themeState)
                        .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(stringResource(Res.string.veloce_data_saver_section), color = themeState.accentColor, fontWeight = FontWeight.Bold)
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_data_saver_master),
                    description = stringResource(Res.string.veloce_data_saver_master_desc),
                    checked = settings.veloceDataSaverEnabled,
                    showSurface = false,
                    onCheckedChange = { settings.applyVeloceDataSaver(it) },
                )
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_data_saver_keep_video_mini),
                    description = stringResource(Res.string.veloce_data_saver_keep_video_mini_desc),
                    checked = settings.veloceVideoKeepInMiniPlayer,
                    showSurface = false,
                    onCheckedChange = { settings.veloceVideoKeepInMiniPlayer = it },
                )
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_data_saver_disable_video),
                    description = stringResource(Res.string.veloce_data_saver_disable_video_desc),
                    checked = settings.veloceDataSaverDisableVideo,
                    showSurface = false,
                    onCheckedChange = { disabled ->
                        settings.veloceDataSaverDisableVideo = disabled
                        settings.musicVideoPlaybackEnabled = !disabled
                        if (disabled) playerConnection?.setVideoMode(false)
                    },
                )
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_data_saver_stop_autoload),
                    description = stringResource(Res.string.veloce_data_saver_stop_autoload_desc),
                    checked = !settings.autoLoadMore,
                    showSurface = false,
                    onCheckedChange = { stop -> settings.autoLoadMore = !stop },
                )
            }
        }
        item(key = "pb_battery_saver") {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .veloceSurface(shape = RoundedCornerShape(12.dp), state = themeState)
                        .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(stringResource(Res.string.veloce_battery_saver_section), color = themeState.accentColor, fontWeight = FontWeight.Bold)
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_battery_saver_master),
                    description = stringResource(Res.string.veloce_battery_saver_master_desc),
                    checked = settings.veloceBatterySaverEnabled,
                    showSurface = false,
                    onCheckedChange = { enabled -> settings.veloceBatterySaverEnabled = enabled },
                )
            }
        }
        item(key = "p_smart_mix") {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .veloceSurface(shape = RoundedCornerShape(12.dp), state = themeState)
                        .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.veloce_mix_section),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (settings.crossfadeEnabled) {
                        Text(
                            text = "${settings.crossfadeDuration}s",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = themeState.accentColor,
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    VeloceMixMode.entries.forEach { mode ->
                        val label =
                            when (mode) {
                                VeloceMixMode.OFF -> stringResource(Res.string.veloce_mix_off)
                                VeloceMixMode.SMOOTH -> stringResource(Res.string.veloce_mix_smooth)
                                VeloceMixMode.DJ_CLUB -> stringResource(Res.string.veloce_mix_dj)
                                VeloceMixMode.RADIO_QUICK -> stringResource(Res.string.veloce_mix_radio)
                                VeloceMixMode.V_DIP -> stringResource(Res.string.veloce_mix_vdip)
                                VeloceMixMode.CINEMATIC -> stringResource(Res.string.veloce_mix_cinematic)
                                VeloceMixMode.CUSTOM -> stringResource(Res.string.veloce_mix_custom)
                            }
                        FilterChip(
                            selected = settings.veloceMixMode == mode,
                            onClick = { settings.applyVeloceMixMode(mode) },
                            label = { Text(label) },
                        )
                    }
                }
                if (settings.crossfadeEnabled) {
                    val activeCurve = settings.veloceCrossfadeCurve
                    val activeOverlap = settings.veloceCrossfadeOverlap
                    val accent = themeState.accentColor
                    Canvas(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(76.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.Black.copy(alpha = 0.28f))
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                    ) {
                        val w = size.width
                        val h = size.height
                        val steps = 48
                        val outPath = Path()
                        val inPath = Path()
                        for (i in 0..steps) {
                            val t = i.toFloat() / steps.toFloat()
                            val (outGain, inGain) = playbackCrossfadeGains(t, activeCurve, activeOverlap)
                            val x = t * w
                            val outY = (1f - outGain.coerceIn(0f, 1f)) * h
                            val inY = (1f - inGain.coerceIn(0f, 1f)) * h
                            if (i == 0) {
                                outPath.moveTo(x, outY)
                                inPath.moveTo(x, inY)
                            } else {
                                outPath.lineTo(x, outY)
                                inPath.lineTo(x, inY)
                            }
                        }
                        drawLine(
                            color = Color.White.copy(alpha = 0.12f),
                            start = Offset(0f, h),
                            end = Offset(w, h),
                            strokeWidth = 1.dp.toPx(),
                        )
                        drawPath(
                            path = outPath,
                            color = Color.White.copy(alpha = 0.55f),
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawPath(
                            path = inPath,
                            color = accent,
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                    if (settings.veloceMixMode == VeloceMixMode.CUSTOM) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(Res.string.veloce_mix_duration),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                            Text(
                                text = "${settings.crossfadeDuration}s",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                            )
                        }
                        Slider(
                            value = settings.crossfadeDuration.coerceIn(1f, 15f),
                            onValueChange = { settings.crossfadeDuration = it.roundToInt().coerceIn(1, 15).toFloat() },
                            valueRange = 1f..15f,
                            steps = 13,
                        )
                        Text(
                            text = stringResource(Res.string.veloce_mix_curve),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            VeloceCrossfadeCurve.entries.forEach { curve ->
                                val curveLabel =
                                    when (curve) {
                                        VeloceCrossfadeCurve.S_CURVE -> stringResource(Res.string.veloce_mix_curve_scurve)
                                        VeloceCrossfadeCurve.EQUAL_POWER -> stringResource(Res.string.veloce_mix_curve_equal_power)
                                        VeloceCrossfadeCurve.LINEAR -> stringResource(Res.string.veloce_mix_curve_linear)
                                        VeloceCrossfadeCurve.V_DIP -> stringResource(Res.string.veloce_mix_curve_vdip)
                                        VeloceCrossfadeCurve.EXPONENTIAL -> stringResource(Res.string.veloce_mix_curve_exp)
                                    }
                                FilterChip(
                                    selected = settings.veloceCrossfadeCurve == curve,
                                    onClick = { settings.veloceCrossfadeCurve = curve },
                                    label = { Text(curveLabel) },
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(Res.string.veloce_mix_overlap),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                            Text(
                                text = "${(settings.veloceCrossfadeOverlap * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                            )
                        }
                        Slider(
                            value = settings.veloceCrossfadeOverlap.coerceIn(0f, 0.45f),
                            onValueChange = { settings.veloceCrossfadeOverlap = it.coerceIn(0f, 0.45f) },
                            valueRange = 0f..0.45f,
                        )
                    }
                    SettingsSwitchRow(
                        title = stringResource(Res.string.veloce_mix_gapless),
                        checked = settings.crossfadeGapless,
                        onCheckedChange = { settings.crossfadeGapless = it },
                    )
                }
            }
        }
    }
}

@Composable
private fun VeloceGesturesSettingsPage() {
    val settings = Settings.shared
    val themeState = LocalVeloceThemeState.current
    val layoutSpec = LocalVeloceLayoutSpec.current
    var editingTablet by remember(layoutSpec.isTablet) { mutableStateOf(layoutSpec.isTablet) }
    val isEditingActiveDevice = editingTablet == layoutSpec.isTablet

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "g_profile_switcher") {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .veloceSurface(shape = RoundedCornerShape(14.dp), elevated = true, state = themeState)
                        .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !editingTablet,
                        onClick = { editingTablet = false },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        label = { Text(stringResource(Res.string.veloce_gesture_profile_phone), maxLines = 1) },
                    )
                    SegmentedButton(
                        selected = editingTablet,
                        onClick = { editingTablet = true },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        label = { Text(stringResource(Res.string.veloce_gesture_profile_tablet), maxLines = 1) },
                    )
                }
                if (isEditingActiveDevice) {
                    Text(
                        text = "• ${stringResource(Res.string.veloce_gesture_profile_active_hint)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = themeState.accentColor,
                    )
                }
            }
        }

        if (editingTablet) {
            item(key = "gt_bar_swipe") {
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_gesture_tablet_bar_swipe),
                    checked = settings.veloceTabletGestureBottomBarSwipeSkip,
                    onCheckedChange = { settings.veloceTabletGestureBottomBarSwipeSkip = it },
                )
            }
            item(key = "gt_bar_expand") {
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_gesture_tablet_bar_expand),
                    checked = settings.veloceTabletGestureBottomBarSwipeUpExpand,
                    onCheckedChange = { settings.veloceTabletGestureBottomBarSwipeUpExpand = it },
                )
            }
            item(key = "gt_collapse") {
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_gesture_collapse_player),
                    checked = settings.veloceTabletGestureSwipeDownCollapsePlayer,
                    onCheckedChange = { settings.veloceTabletGestureSwipeDownCollapsePlayer = it },
                )
            }
            item(key = "gt_artwork_skip") {
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_gesture_artwork_skip),
                    checked = settings.veloceTabletGestureArtworkSwipeSkip,
                    onCheckedChange = { settings.veloceTabletGestureArtworkSwipeSkip = it },
                )
            }
            item(key = "gt_double_tap_like") {
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_gesture_double_tap_like),
                    checked = settings.veloceTabletGestureDoubleTapArtworkLike,
                    onCheckedChange = { settings.veloceTabletGestureDoubleTapArtworkLike = it },
                )
            }
            item(key = "gt_song_swipe") {
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_gesture_song_swipe),
                    checked = settings.veloceTabletGestureSongRowSwipe,
                    onCheckedChange = { settings.veloceTabletGestureSongRowSwipe = it },
                )
            }
            item(key = "gt_search_retap") {
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_search_retap_keyboard),
                    description = stringResource(Res.string.veloce_search_retap_keyboard_desc),
                    checked = settings.veloceTabletSearchRetapOpenKeyboard,
                    onCheckedChange = { settings.veloceTabletSearchRetapOpenKeyboard = it },
                )
            }
        } else {
            item(key = "gp_search_retap") {
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_search_retap_keyboard),
                    description = stringResource(Res.string.veloce_search_retap_keyboard_desc),
                    checked = settings.veloceSearchRetapOpenKeyboard,
                    onCheckedChange = { settings.veloceSearchRetapOpenKeyboard = it },
                )
            }
            item(key = "gp_close_pane") {
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_gesture_close_pane),
                    description = stringResource(Res.string.veloce_gesture_close_pane_desc),
                    checked = settings.veloceGestureSwipeDownClosePane,
                    onCheckedChange = { settings.veloceGestureSwipeDownClosePane = it },
                )
            }
            item(key = "gp_collapse") {
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_gesture_collapse_player),
                    checked = settings.veloceGestureSwipeDownCollapsePlayer,
                    onCheckedChange = { settings.veloceGestureSwipeDownCollapsePlayer = it },
                )
            }
            item(key = "gp_artwork_skip") {
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_gesture_artwork_skip),
                    checked = settings.veloceGestureArtworkSwipeSkip,
                    onCheckedChange = { settings.veloceGestureArtworkSwipeSkip = it },
                )
            }
            item(key = "gp_swipe_up") {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .veloceSurface(shape = RoundedCornerShape(12.dp), state = themeState)
                            .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.veloce_gesture_swipe_up_action),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.veloceGestureSwipeUpAction == VelocePlayerSwipeUpAction.QUEUE,
                            onClick = { settings.veloceGestureSwipeUpAction = VelocePlayerSwipeUpAction.QUEUE },
                            label = { Text(stringResource(Res.string.veloce_tab_queue)) },
                        )
                        FilterChip(
                            selected = settings.veloceGestureSwipeUpAction == VelocePlayerSwipeUpAction.LYRICS,
                            onClick = { settings.veloceGestureSwipeUpAction = VelocePlayerSwipeUpAction.LYRICS },
                            label = { Text(stringResource(Res.string.veloce_tab_lyrics)) },
                        )
                        FilterChip(
                            selected = settings.veloceGestureSwipeUpAction == VelocePlayerSwipeUpAction.OFF,
                            onClick = { settings.veloceGestureSwipeUpAction = VelocePlayerSwipeUpAction.OFF },
                            label = { Text(stringResource(Res.string.veloce_gesture_off)) },
                        )
                    }
                }
            }
            item(key = "gp_double_tap_like") {
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_gesture_double_tap_like),
                    checked = settings.veloceGestureDoubleTapArtworkLike,
                    onCheckedChange = { settings.veloceGestureDoubleTapArtworkLike = it },
                )
            }
            item(key = "gp_song_swipe") {
                SettingsSwitchRow(
                    title = stringResource(Res.string.veloce_gesture_song_swipe),
                    checked = settings.veloceGestureSongRowSwipe,
                    onCheckedChange = { settings.veloceGestureSongRowSwipe = it },
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }

@Composable
private fun VeloceStorageAboutPage() {
    val context = LocalContext.current
    val settings = Settings.shared
    val themeState = LocalVeloceThemeState.current
    val audioCacheManager: AudioCacheManager = koinInject()
    val clearedText = stringResource(Res.string.veloce_cache_cleared)
    val scope = rememberCoroutineScope()
    var selectedTag by remember { mutableStateOf(settings.appLanguage) }
    val tags = remember {
        listOf(AppLocale.SYSTEM) +
            BuildConfig.VELOCE_LANGUAGE_TAGS.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "sys_storage_hdr") {
            Text(
                text = stringResource(Res.string.veloce_system_section_storage),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = themeState.accentColor,
            )
        }
        item(key = "clear_cache") {
            Button(
                onClick = {
                    scope.launch {
                        context.imageLoader.memoryCache?.clear()
                        context.imageLoader.diskCache?.clear()
                        audioCacheManager.clearCache()
                        Toast.makeText(context, clearedText, Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(Res.string.veloce_clear_cache),
                    color = themeState.onAccentColor,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        item(key = "about_card") {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .veloceSurface(shape = RoundedCornerShape(14.dp), state = themeState)
                        .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    VeloceBrandLogo(size = 44.dp)
                    Column {
                        Text("Veloce", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(
                            text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.bodySmall,
                            color = themeState.accentColor,
                        )
                    }
                }
                Text(
                    text = "GNU GPL-3.0 open-source fork based on Metrolist (MetrolistGroup/Metrolist) & InnerTune • Source: github.com/fawpie/veloce-music",
                    style = MaterialTheme.typography.bodySmall,
                    color = themeState.secondaryTextColor,
                )
                OutlinedButton(
                    onClick = { Settings.shared.veloceOnboardingCompleted = false },
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.veloce_onboarding_replay),
                        color = themeState.accentColor,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        item(key = "sys_lang_hdr") {
            Text(
                text = stringResource(Res.string.veloce_system_section_language),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = themeState.accentColor,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
        items(tags.size, key = { tags[it] }) { idx ->
            val tag = tags[idx]
            val isSystem = tag == AppLocale.SYSTEM
            val label =
                if (isSystem) {
                    "System (${Locale.getDefault().displayLanguage.replaceFirstChar { it.uppercase() }})"
                } else {
                    val locale = Locale.forLanguageTag(tag)
                    val nativeName = locale.getDisplayName(locale).replaceFirstChar { it.uppercase(locale) }
                    "$nativeName ($tag)"
                }
            val selected = selectedTag == tag || (isSystem && selectedTag.isBlank())
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .veloceSurface(shape = RoundedCornerShape(12.dp), elevated = selected, state = themeState)
                        .clickable {
                            selectedTag = tag
                            settings.appLanguage = tag
                            AppLocale.applySelection(context, tag)
                            context.findActivity()?.recreate()
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = label,
                    color = if (selected) themeState.accentColor else Color.White,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (selected) {
                    Icon(
                        imageVector = VeloceIcons.Check,
                        contentDescription = null,
                        tint = themeState.accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

private fun formatSec(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "$mins:${secs.toString().padStart(2, '0')}"
}
