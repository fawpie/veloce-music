/*
 * Veloce Music (GPL-3.0) — Built on Metrolist (MetrolistGroup/Metrolist)
 */

@file:OptIn(ExperimentalLayoutApi::class)

package com.metrolist.desktop.veloce

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.desktop.state.DesktopLocaleManager
import com.metrolist.desktop.state.auth.AuthState
import com.metrolist.desktop.state.playback.LyricsState
import com.metrolist.desktop.state.playback.PlayerState
import com.metrolist.shared.generated.resources.*
import com.metrolist.shared.model.LyricsEntry
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.settings.MusicVideoQuality
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.settings.VeloceThemeStudio
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.VeloceBackdrop
import com.metrolist.shared.ui.theme.VeloceFullscreenCoverPlacement
import com.metrolist.shared.ui.theme.VeloceFullscreenLyricsAlign
import com.metrolist.shared.ui.theme.VeloceFullscreenPreset
import com.metrolist.shared.ui.theme.VeloceFullscreenTextAnim
import com.metrolist.shared.ui.theme.VeloceFullscreenVisualScene
import com.metrolist.shared.ui.theme.VeloceLyricsFontStyle
import com.metrolist.shared.ui.theme.VeloceMixMode
import com.metrolist.shared.ui.theme.veloceSurface
import org.jetbrains.compose.resources.stringResource
import java.util.Locale

private enum class DesktopSettingsCategory {
    APPEARANCE,
    LYRICS_STAGE,
    QUALITY_GUARD,
    PLAYBACK_SAVINGS,
    ACCOUNT_ABOUT,
}

/**
 * Master-Detail Veloce Desktop Settings Screen with top 45% live horizontal previews,
 * full Theme Studio, Full-Screen Stage settings, Quality Guard, Playback/Savings,
 * Account Sign-Out confirmation, Language Switcher, and GPL-3.0 / Metrolist Attribution.
 */
@Composable
fun VeloceDesktopSettingsScreen(
    onReplayOnboarding: () -> Unit,
    onOpenLogin: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val settings = Settings.shared
    val themeState = LocalVeloceThemeState.current
    var activeCategory by remember { mutableStateOf(DesktopSettingsCategory.APPEARANCE) }
    var showPreview by remember { mutableStateOf(true) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    val panelCorner = themeState.cornerStyle.panelDp.dp

    Row(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Master Left Category Rail
        Column(
            modifier =
                Modifier
                    .width(230.dp)
                    .fillMaxHeight()
                    .veloceSurface(shape = RoundedCornerShape(panelCorner), elevated = true, state = themeState)
                    .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(Res.string.settings),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            )
            listOf(
                DesktopSettingsCategory.APPEARANCE to stringResource(Res.string.veloce_ob_step_colors),
                DesktopSettingsCategory.LYRICS_STAGE to stringResource(Res.string.veloce_settings_fullscreen_lyrics),
                DesktopSettingsCategory.QUALITY_GUARD to stringResource(Res.string.quality_guard_title),
                DesktopSettingsCategory.PLAYBACK_SAVINGS to stringResource(Res.string.veloce_ob_step_playback),
                DesktopSettingsCategory.ACCOUNT_ABOUT to stringResource(Res.string.veloce_settings_storage_about),
            ).forEach { (cat, label) ->
                val selected = activeCategory == cat
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) themeState.accentColor.copy(alpha = 0.22f) else Color.Transparent)
                            .clickable { activeCategory = cat }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        color = if (selected) themeState.accentColor else Color.White.copy(alpha = 0.84f),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        // Detail Right Area
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (activeCategory) {
                DesktopSettingsCategory.APPEARANCE -> {
                    // 45% Top Horizontal Preview Box + 55% Bottom Scrollable Theme Studio
                    if (showPreview) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .weight(0.42f)
                                    .veloceSurface(shape = RoundedCornerShape(panelCorner), elevated = true, state = themeState)
                                    .clip(RoundedCornerShape(panelCorner)),
                        ) {
                            VeloceBackdrop(
                                artworkUrl = PlayerState.currentTrack?.displayThumbnailUrl,
                                isPlaying = PlayerState.isPlaying,
                                state = themeState,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Column(
                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Veloce Theme Studio", color = themeState.accentColor, fontWeight = FontWeight.Bold)
                                    TextButton(onClick = { showPreview = false }) {
                                        Text(stringResource(Res.string.veloce_fs_cover_hidden), color = Color.White.copy(alpha = 0.78f))
                                    }
                                }
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .veloceSurface(shape = RoundedCornerShape(themeState.cornerStyle.cardDp.dp), elevated = true, state = themeState)
                                            .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    AsyncImage(
                                        model = PlayerState.currentTrack?.displayThumbnailUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.1f)),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(PlayerState.currentTrack?.title ?: "Veloce Desktop", color = Color.White, fontWeight = FontWeight.Bold)
                                        Text(PlayerState.currentTrack?.artists?.joinToString(", ") { it.name } ?: "Live Preview", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
                                    }
                                    Box(
                                        modifier = Modifier.size(36.dp).clip(CircleShape).background(themeState.accentColor),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(VeloceDesktopIcons.Play, contentDescription = null, tint = themeState.onAccentColor, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    } else {
                        TextButton(onClick = { showPreview = true }) {
                            Text("Show Live Preview", color = themeState.accentColor)
                        }
                    }
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .weight(if (showPreview) 0.58f else 1f)
                                .veloceSurface(shape = RoundedCornerShape(panelCorner), elevated = false, state = themeState)
                                .clip(RoundedCornerShape(panelCorner))
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp),
                    ) {
                        VeloceThemeStudio(
                            onAccentChanged = { color -> settings.selectedThemeColor = color },
                            liveThemeState = themeState,
                            showInlinePreview = false,
                            isTablet = true,
                        )
                    }
                }

                DesktopSettingsCategory.LYRICS_STAGE -> {
                    val sampleEntries =
                        remember {
                            LyricsState.currentLyricsEntries.takeIf { it.isNotEmpty() }
                                ?: listOf(
                                    LyricsEntry(0L, "Fly me to the moon"),
                                    LyricsEntry(3_500L, "Let me play among the stars"),
                                    LyricsEntry(7_000L, "Let me see what spring is like"),
                                )
                        }
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .weight(0.42f)
                                .veloceSurface(shape = RoundedCornerShape(panelCorner), elevated = true, state = themeState)
                                .clip(RoundedCornerShape(panelCorner)),
                    ) {
                        VeloceDesktopVisualSceneBackdrop(
                            scene = settings.veloceFullscreenVisualScene,
                            artworkUrl = PlayerState.currentTrack?.displayThumbnailUrl,
                            isPlaying = true,
                            themeState = themeState,
                            isPreview = true,
                            modifier = Modifier.fillMaxSize(),
                        )
                        VeloceDesktopLyricsView(
                            entries = sampleEntries,
                            isLoading = false,
                            positionMs = 4_200L,
                            isPlaying = true,
                            themeState = themeState,
                            onSeekTo = {},
                        )
                    }
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .weight(0.58f)
                                .veloceSurface(shape = RoundedCornerShape(panelCorner), elevated = false, state = themeState)
                                .clip(RoundedCornerShape(panelCorner))
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(stringResource(Res.string.veloce_fs_presets_title), color = themeState.accentColor, fontWeight = FontWeight.Bold)
                        Text(stringResource(Res.string.veloce_fs_presets_hint), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.68f))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                VeloceFullscreenPreset.CINEMATIC to stringResource(Res.string.veloce_fs_preset_cinematic),
                                VeloceFullscreenPreset.STUDIO_SPLIT to stringResource(Res.string.veloce_fs_preset_studio),
                                VeloceFullscreenPreset.POSTER to stringResource(Res.string.veloce_fs_preset_poster),
                                VeloceFullscreenPreset.MINIMAL_TYPO to stringResource(Res.string.veloce_fs_preset_minimal),
                                VeloceFullscreenPreset.VINYL_STAGE to stringResource(Res.string.veloce_fs_preset_vinyl),
                                VeloceFullscreenPreset.SPOTLIGHT to stringResource(Res.string.veloce_fs_preset_spotlight),
                            ).forEach { (p, l) -> FilterChip(selected = settings.veloceFullscreenPreset == p, onClick = { settings.applyVeloceFullscreenPreset(p) }, label = { Text(l) }) }
                        }
                        Text(stringResource(Res.string.veloce_fs_scene_title), color = Color.White, fontWeight = FontWeight.SemiBold)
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
                            ).forEach { (s, l) -> FilterChip(selected = settings.veloceFullscreenVisualScene == s, onClick = { settings.veloceFullscreenVisualScene = s }, label = { Text(l) }) }
                        }
                        Text(stringResource(Res.string.veloce_fs_cover_placement), color = Color.White, fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                VeloceFullscreenCoverPlacement.TOP to stringResource(Res.string.veloce_fs_cover_top),
                                VeloceFullscreenCoverPlacement.LEFT to stringResource(Res.string.veloce_fs_cover_left),
                                VeloceFullscreenCoverPlacement.BACKGROUND to stringResource(Res.string.veloce_fs_cover_bg),
                                VeloceFullscreenCoverPlacement.HIDDEN to stringResource(Res.string.veloce_fs_cover_hidden),
                            ).forEach { (pl, l) -> FilterChip(selected = settings.veloceFullscreenCoverPlacement == pl, onClick = { settings.veloceFullscreenCoverPlacement = pl }, label = { Text(l) }) }
                        }
                        Text(stringResource(Res.string.veloce_fs_text_anim), color = Color.White, fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                VeloceFullscreenTextAnim.KARAOKE_GLOW to stringResource(Res.string.veloce_fs_anim_karaoke),
                                VeloceFullscreenTextAnim.SCALE_POP to stringResource(Res.string.veloce_fs_anim_scale),
                                VeloceFullscreenTextAnim.FLUID_SLIDE to stringResource(Res.string.veloce_fs_anim_slide),
                                VeloceFullscreenTextAnim.SOFT_FADE to stringResource(Res.string.veloce_fs_anim_fade),
                            ).forEach { (a, l) -> FilterChip(selected = settings.veloceFullscreenTextAnim == a, onClick = { settings.veloceFullscreenTextAnim = a }, label = { Text(l) }) }
                        }
                        Text(stringResource(Res.string.veloce_lyrics_font_title), color = Color.White, fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                VeloceLyricsFontStyle.MODERN to stringResource(Res.string.veloce_lyrics_font_modern),
                                VeloceLyricsFontStyle.EDITORIAL_SERIF to stringResource(Res.string.veloce_lyrics_font_serif),
                                VeloceLyricsFontStyle.BOLD_DISPLAY to stringResource(Res.string.veloce_lyrics_font_bold),
                            ).forEach { (f, l) -> FilterChip(selected = settings.veloceLyricsFontStyle == f, onClick = { settings.veloceLyricsFontStyle = f }, label = { Text(l) }) }
                        }
                        Text(stringResource(Res.string.veloce_fs_lyrics_align), color = Color.White, fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = settings.veloceFullscreenLyricsAlign == VeloceFullscreenLyricsAlign.CENTER, onClick = { settings.veloceFullscreenLyricsAlign = VeloceFullscreenLyricsAlign.CENTER }, label = { Text(stringResource(Res.string.veloce_fs_align_center)) })
                            FilterChip(selected = settings.veloceFullscreenLyricsAlign == VeloceFullscreenLyricsAlign.START, onClick = { settings.veloceFullscreenLyricsAlign = VeloceFullscreenLyricsAlign.START }, label = { Text(stringResource(Res.string.veloce_fs_align_start)) })
                        }
                        DesktopToggleRow(stringResource(Res.string.veloce_fs_depth_blur), settings.veloceFullscreenDepthBlur, { settings.veloceFullscreenDepthBlur = it })
                        Text(stringResource(Res.string.veloce_fs_font_size), color = Color.White, fontWeight = FontWeight.SemiBold)
                        Slider(value = settings.veloceFullscreenFontScale, onValueChange = { settings.veloceFullscreenFontScale = it }, valueRange = 0.78f..1.40f)
                    }
                }

                DesktopSettingsCategory.QUALITY_GUARD -> {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .veloceSurface(shape = RoundedCornerShape(panelCorner), elevated = false, state = themeState)
                                .verticalScroll(rememberScrollState())
                                .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(stringResource(Res.string.quality_guard_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = themeState.accentColor)
                        Text(stringResource(Res.string.quality_guard_subtitle), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.72f))
                        DesktopToggleRow(stringResource(Res.string.quality_guard_enabled), settings.qualityGuardEnabled, { settings.qualityGuardEnabled = it })
                        if (settings.qualityGuardEnabled) {
                            DesktopToggleRow(stringResource(Res.string.quality_guard_official_atv_only), settings.qualityGuardOfficialAtvOnly, { settings.qualityGuardOfficialAtvOnly = it })
                            DesktopToggleRow(stringResource(Res.string.quality_guard_allow_omv), settings.qualityGuardAllowOfficialVideos, { settings.qualityGuardAllowOfficialVideos = it })
                            DesktopToggleRow(stringResource(Res.string.quality_guard_artist_diversity), settings.qualityGuardArtistDiversity, { settings.qualityGuardArtistDiversity = it })
                            DesktopToggleRow(stringResource(Res.string.quality_guard_min_views), settings.qualityGuardMinViewsEnabled, { settings.qualityGuardMinViewsEnabled = it })
                            if (settings.qualityGuardMinViewsEnabled) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(1_000L to "1K", 10_000L to "10K", 100_000L to "100K", 1_000_000L to "1M").forEach { (v, l) ->
                                        FilterChip(selected = settings.qualityGuardMinViews == v, onClick = { settings.qualityGuardMinViews = v }, label = { Text(l) })
                                    }
                                }
                            }
                            DesktopToggleRow(stringResource(Res.string.quality_guard_min_likes), settings.qualityGuardMinLikesEnabled, { settings.qualityGuardMinLikesEnabled = it })
                            if (settings.qualityGuardMinLikesEnabled) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(100L to "100", 1_000L to "1K", 10_000L to "10K", 50_000L to "50K").forEach { (l, lbl) ->
                                        FilterChip(selected = settings.qualityGuardMinLikes == l, onClick = { settings.qualityGuardMinLikes = l }, label = { Text(lbl) })
                                    }
                                }
                            }
                            DesktopToggleRow(stringResource(Res.string.quality_guard_duration_enabled), settings.qualityGuardDurationEnabled, { settings.qualityGuardDurationEnabled = it })
                            DesktopToggleRow(stringResource(Res.string.quality_guard_blacklist_enabled), settings.qualityGuardBlacklistEnabled, { settings.qualityGuardBlacklistEnabled = it })
                        }
                    }
                }

                DesktopSettingsCategory.PLAYBACK_SAVINGS -> {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .veloceSurface(shape = RoundedCornerShape(panelCorner), elevated = false, state = themeState)
                                .verticalScroll(rememberScrollState())
                                .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(stringResource(Res.string.veloce_ob_step_playback), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = themeState.accentColor)
                        Text(stringResource(Res.string.audio_quality), color = Color.White, fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("AUTO" to stringResource(Res.string.audio_quality_auto), "HIGH" to stringResource(Res.string.audio_quality_high), "LOW" to stringResource(Res.string.audio_quality_low)).forEach { (q, l) ->
                                FilterChip(selected = settings.audioQuality == q, onClick = { settings.audioQuality = q }, label = { Text(l) })
                            }
                        }
                        DesktopToggleRow(stringResource(Res.string.audio_normalization), settings.audioNormalization, { settings.audioNormalization = it })
                        DesktopToggleRow(stringResource(Res.string.skip_silence), settings.skipSilence, { settings.skipSilence = it })
                        DesktopToggleRow(stringResource(Res.string.auto_load_more), settings.autoLoadMore, { settings.autoLoadMore = it })
                        Text(stringResource(Res.string.veloce_mix_section), color = Color.White, fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                VeloceMixMode.OFF to stringResource(Res.string.veloce_mix_off),
                                VeloceMixMode.SMOOTH to stringResource(Res.string.veloce_mix_smooth),
                                VeloceMixMode.DJ_CLUB to stringResource(Res.string.veloce_mix_dj),
                                VeloceMixMode.RADIO_QUICK to stringResource(Res.string.veloce_mix_radio),
                                VeloceMixMode.V_DIP to stringResource(Res.string.veloce_mix_vdip),
                                VeloceMixMode.CINEMATIC to stringResource(Res.string.veloce_mix_cinematic),
                            ).forEach { (m, l) -> FilterChip(selected = settings.veloceMixMode == m, onClick = { settings.applyVeloceMixMode(m) }, label = { Text(l) }) }
                        }
                        Text(stringResource(Res.string.veloce_video_quality), color = Color.White, fontWeight = FontWeight.SemiBold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(
                                MusicVideoQuality.AUTO to stringResource(Res.string.veloce_video_quality_auto),
                                MusicVideoQuality.P480 to "480p",
                                MusicVideoQuality.P720 to "720p",
                                MusicVideoQuality.P1080 to "1080p",
                                MusicVideoQuality.P1440 to "1440p",
                                MusicVideoQuality.P2160 to "2160p",
                            ).forEach { (vq, l) -> FilterChip(selected = settings.musicVideoQuality == vq, onClick = { settings.musicVideoQuality = vq }, label = { Text(l) }) }
                        }
                        DesktopToggleRow(stringResource(Res.string.veloce_video_color_auto), settings.veloceVideoColorAutoEnabled, { settings.veloceVideoColorAutoEnabled = it })
                        DesktopToggleRow(stringResource(Res.string.veloce_battery_saver_master), settings.veloceBatterySaverEnabled, { settings.veloceBatterySaverEnabled = it })
                        DesktopToggleRow(stringResource(Res.string.veloce_data_saver_master), settings.veloceDataSaverEnabled, { settings.applyVeloceDataSaver(it) })
                    }
                }

                DesktopSettingsCategory.ACCOUNT_ABOUT -> {
                    val langs = remember { listOf("SYSTEM", "tr", "en", "de", "es", "fr", "ru") }
                    Column(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .veloceSurface(shape = RoundedCornerShape(panelCorner), elevated = false, state = themeState)
                                .verticalScroll(rememberScrollState())
                                .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // Account Card
                        Row(
                            modifier = Modifier.fillMaxWidth().veloceSurface(shape = RoundedCornerShape(14.dp), elevated = true, state = themeState).padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            val avatar = AuthState.profilePicUrl ?: settings.accountThumbnail
                            Box(
                                modifier = Modifier.size(48.dp).clip(CircleShape).background(themeState.accentColor.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (avatar.isNotBlank()) {
                                    AsyncImage(model = avatar, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                                } else {
                                    Icon(VeloceDesktopIcons.Person, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(24.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (AuthState.isSignedIn) settings.accountName.ifBlank { "YouTube Music" } else stringResource(Res.string.veloce_account_sign_in), color = Color.White, fontWeight = FontWeight.Bold)
                                if (AuthState.isSignedIn && settings.accountEmail.isNotBlank()) {
                                    Text(settings.accountEmail, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                }
                            }
                            if (AuthState.isSignedIn) {
                                OutlinedButton(onClick = { showSignOutDialog = true }) {
                                    Text(stringResource(Res.string.veloce_account_sign_out), color = Color.White)
                                }
                            } else {
                                Button(onClick = onOpenLogin, colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor)) {
                                    Text(stringResource(Res.string.veloce_account_sign_in), color = themeState.onAccentColor, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Language Switcher
                        Text(stringResource(Res.string.veloce_system_section_language), color = themeState.accentColor, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            langs.forEach { tag ->
                                val label =
                                    if (tag == "SYSTEM") {
                                        Locale.getDefault().displayLanguage.replaceFirstChar { it.uppercase() }
                                    } else {
                                        val loc = Locale.forLanguageTag(tag)
                                        loc.getDisplayName(loc).replaceFirstChar { it.uppercase(loc) }
                                    }
                                FilterChip(
                                    selected = settings.appLanguage == tag || (tag == "SYSTEM" && settings.appLanguage.isBlank()),
                                    onClick = {
                                        settings.appLanguage = tag
                                        DesktopLocaleManager.apply(tag)
                                    },
                                    label = { Text(label) },
                                )
                            }
                        }

                        // Replay Onboarding
                        OutlinedButton(onClick = onReplayOnboarding, shape = RoundedCornerShape(12.dp)) {
                            Text(stringResource(Res.string.veloce_onboarding_replay), color = Color.White)
                        }

                        // Open-Source GPL-3.0 Attribution Card (Metrolist & InnerTune)
                        Column(
                            modifier = Modifier.fillMaxWidth().veloceSurface(shape = RoundedCornerShape(14.dp), elevated = true, state = themeState).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                VeloceDesktopBrandLogo(size = 36.dp)
                                Column {
                                    Text("Veloce Music — v1.0.0", color = Color.White, fontWeight = FontWeight.Black)
                                    Text("GNU General Public License v3.0 (GPL-3.0)", color = themeState.accentColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Text(
                                text = "Built as an open-source fork of Metrolist (github.com/MetrolistGroup/Metrolist) & InnerTune, preserving full GPL-3.0 freedoms, attribution, and git history. Source code: github.com/fawpie/veloce-music",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text(stringResource(Res.string.veloce_sign_out_confirm_title)) },
            text = { Text(stringResource(Res.string.veloce_sign_out_confirm_desc)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        onSignOut()
                    },
                ) { Text(stringResource(Res.string.veloce_account_sign_out)) }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) { Text(stringResource(Res.string.cancel)) }
            },
        )
    }
}
