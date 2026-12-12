/*
 * Veloce Music (GPL-3.0) — Built on Metrolist (MetrolistGroup/Metrolist)
 */

@file:OptIn(ExperimentalLayoutApi::class)

package com.metrolist.desktop.veloce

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import com.metrolist.desktop.state.DesktopLocaleManager
import com.metrolist.desktop.state.auth.AuthState
import com.metrolist.desktop.state.playback.LyricsState
import com.metrolist.desktop.state.playback.PlayerState
import com.metrolist.shared.generated.resources.*
import com.metrolist.shared.model.LyricsEntry
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.settings.MusicVideoQuality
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
import com.metrolist.shared.ui.theme.VeloceLyricsFontStyle
import com.metrolist.shared.ui.theme.VeloceMixMode
import com.metrolist.shared.ui.theme.VeloceNavBarStyle
import com.metrolist.shared.ui.theme.VeloceOutlineStyle
import com.metrolist.shared.ui.theme.VelocePlayerLikeStyle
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
import java.util.Locale
import kotlin.math.roundToInt

/**
 * 7-Step Live-Preview Veloce Desktop Onboarding & Setup Wizard.
 * - Step 0: Welcome + dynamic language selector + Quick Start (Curated Preset) or Start Customizing.
 * - Steps 1-6: Streams a vocal preview track ("Fly Me To The Moon") with synced karaoke lyrics
 *   and renders a live 45% top preview box + 55% bottom scrollable configuration box.
 */
@Composable
fun VeloceDesktopOnboardingOverlay(
    onFinished: () -> Unit,
    onOpenLogin: () -> Unit,
) {
    val settings = Settings.shared
    val themeState = LocalVeloceThemeState.current
    val currentTrack = PlayerState.currentTrack
    val isPlaying = PlayerState.isPlaying
    val livePosMs by PlayerState.playbackPosition.collectAsState()
    val liveProgress = PlayerState.progress

    val totalSteps = 7
    var step by remember { mutableIntStateOf(0) }
    var demoStarted by remember { mutableStateOf(false) }
    var demoMuted by remember { mutableStateOf(false) }
    var selectedLang by remember { mutableStateOf(settings.appLanguage) }

    LaunchedEffect(step, demoMuted) {
        if (step >= 1 && !demoStarted && !demoMuted) {
            demoStarted = true
            if (PlayerState.currentTrack == null) {
                val track =
                    withContext(Dispatchers.IO) {
                        runCatching {
                            GlobalYouTubeRepository.instance
                                .search("Frank Sinatra Fly Me To The Moon", recordSearchHistory = false)
                                .filterIsInstance<SongItem>()
                                .firstOrNull()
                        }.getOrNull()
                    }
                if (track != null && PlayerState.currentTrack == null) {
                    PlayerState.playTrack(track)
                }
            }
        }
    }

    val previewSong =
        currentTrack
            ?: SongItem(
                id = "veloce_desktop_demo",
                title = "Fly Me To The Moon",
                artists = emptyList(),
                album = null,
                thumbnail = null,
            )

    val fallbackEntries =
        remember {
            listOf(
                LyricsEntry(0L, "Fly me to the moon"),
                LyricsEntry(4_200L, "Let me play among the stars"),
                LyricsEntry(8_500L, "Let me see what spring is like"),
                LyricsEntry(12_800L, "On Jupiter and Mars"),
                LyricsEntry(17_200L, "In other words, hold my hand"),
                LyricsEntry(21_500L, "In other words, baby, kiss me"),
            )
        }
    val hasRealLyrics = LyricsState.currentLyricsEntries.isNotEmpty()
    val previewEntries = if (hasRealLyrics) LyricsState.currentLyricsEntries else fallbackEntries
    var demoClockMs by remember { mutableLongStateOf(4_500L) }
    LaunchedEffect(hasRealLyrics) {
        if (!hasRealLyrics) {
            while (true) {
                delay(55L)
                demoClockMs = (demoClockMs + 55L) % 26_000L
            }
        }
    }
    val effectivePosMs = if (hasRealLyrics) livePosMs else demoClockMs
    val effectiveProgress = if (currentTrack != null) liveProgress else (demoClockMs / 26_000f).coerceIn(0f, 1f)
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
                    .background(Brush.verticalGradient(listOf(Color(0x18000000), Color(0x0A000000), Color(0x28000000)))),
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(Res.string.veloce_onboarding_step, step + 1, totalSteps),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = themeState.accentColor,
                    )
                    if (step >= 1) {
                        Row(
                            modifier =
                                Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .clickable {
                                        demoMuted = !demoMuted
                                        if (demoMuted && PlayerState.isPlaying) {
                                            PlayerState.togglePlay()
                                        } else if (!demoMuted && !PlayerState.isPlaying) {
                                            PlayerState.togglePlay()
                                        }
                                    }.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (isPlaying && !demoMuted) VeloceDesktopIcons.Pause else VeloceDesktopIcons.Play,
                                contentDescription = null,
                                tint = themeState.accentColor,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = previewSong.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 220.dp),
                            )
                        }
                    }
                }
                TextButton(
                    onClick = {
                        if (step == 0) settings.applyVeloceCuratedDefaultPreset()
                        onFinished()
                    },
                ) {
                    Text(stringResource(Res.string.veloce_onboarding_skip), color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.SemiBold)
                }
            }

            // Content Body
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "desktopObStep",
                ) { activeStep ->
                    if (activeStep == 0) {
                        val langs = remember { listOf("SYSTEM", "tr", "en", "de", "es", "fr", "ru") }
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                modifier =
                                    Modifier
                                        .widthIn(max = 620.dp)
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                        .veloceSurface(shape = RoundedCornerShape(cardRadius), elevated = true, state = themeState)
                                        .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                VeloceDesktopBrandLogo(size = 86.dp)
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
                                    langs.forEach { tag ->
                                        val isSys = tag == "SYSTEM"
                                        val label =
                                            if (isSys) {
                                                Locale.getDefault().displayLanguage.replaceFirstChar { it.uppercase() }
                                            } else {
                                                val loc = Locale.forLanguageTag(tag)
                                                loc.getDisplayName(loc).replaceFirstChar { it.uppercase(loc) }
                                            }
                                        val selected = selectedLang == tag || (isSys && selectedLang.isBlank())
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                selectedLang = tag
                                                settings.appLanguage = tag
                                                DesktopLocaleManager.apply(tag)
                                            },
                                            label = { Text(label) },
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Button(
                                    onClick = { step = 1 },
                                    colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                ) {
                                    Text(stringResource(Res.string.veloce_ob_customize_cta), color = themeState.onAccentColor, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = {
                                        settings.applyVeloceCuratedDefaultPreset()
                                        onFinished()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(46.dp),
                                ) {
                                    Text(stringResource(Res.string.veloce_ob_quick_skip), color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    } else {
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
                                        VeloceBackdrop(
                                            artworkUrl = previewSong.displayThumbnailUrl,
                                            isPlaying = isPlaying || !demoMuted,
                                            state = themeState,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Column(
                                            modifier = Modifier.fillMaxSize().padding(18.dp),
                                            verticalArrangement = Arrangement.SpaceEvenly,
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier.clip(CircleShape).background(themeState.accentColor).padding(horizontal = 14.dp, vertical = 6.dp),
                                                ) {
                                                    Text("Veloce", color = themeState.onAccentColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                                Box(
                                                    modifier =
                                                        Modifier
                                                            .veloceSurface(shape = RoundedCornerShape(themeState.cornerStyle.cardDp.dp), elevated = true, state = themeState)
                                                            .padding(horizontal = 14.dp, vertical = 6.dp),
                                                ) {
                                                    Text(previewSong.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                    (listOf(themeState.accentColor) + themeState.paletteColors).distinct().take(4).forEach { swatch ->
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
                                            Row(
                                                modifier =
                                                    Modifier
                                                        .widthIn(max = 560.dp)
                                                        .fillMaxWidth()
                                                        .veloceSurface(shape = RoundedCornerShape(themeState.cornerStyle.cardDp.dp), elevated = true, state = themeState)
                                                        .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            ) {
                                                AsyncImage(
                                                    model = previewSong.displayThumbnailUrl,
                                                    contentDescription = previewSong.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.1f)),
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(previewSong.title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(previewSong.artists.joinToString(", ") { it.name }.ifBlank { "Frank Sinatra" }, color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp, maxLines = 1)
                                                }
                                                Box(
                                                    modifier = Modifier.size(36.dp).clip(CircleShape).background(themeState.accentColor),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(if (isPlaying) VeloceDesktopIcons.Pause else VeloceDesktopIcons.Play, contentDescription = null, tint = themeState.onAccentColor, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }

                                    3 -> {
                                        val isFloatingNav = settings.veloceNavBarStyle == VeloceNavBarStyle.FLOATING
                                        VeloceBackdrop(
                                            artworkUrl = previewSong.displayThumbnailUrl,
                                            isPlaying = isPlaying || !demoMuted,
                                            state = themeState,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxSize().padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        ) {
                                            // Mini Sidebar style preview
                                            val railShape = if (isFloatingNav) CircleShape else RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp)
                                            Column(
                                                modifier =
                                                    Modifier
                                                        .fillMaxHeight()
                                                        .width(44.dp)
                                                        .padding(vertical = if (isFloatingNav) 6.dp else 0.dp)
                                                        .veloceSurface(shape = railShape, elevated = true, state = themeState)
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
                                                            .then(if (isFloatingNav) Modifier.border(1.dp, themeState.accentColor.copy(alpha = 0.6f), CircleShape) else Modifier),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(VeloceDesktopIcons.HomeFilled, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(15.dp))
                                                }
                                                Icon(VeloceDesktopIcons.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(15.dp))
                                                Icon(VeloceDesktopIcons.Library, contentDescription = null, tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(15.dp))
                                            }
                                            AsyncImage(
                                                model = previewSong.displayThumbnailUrl,
                                                contentDescription = previewSong.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.size(104.dp).clip(RoundedCornerShape(themeState.cornerStyle.cardDp.dp)).background(Color.White.copy(alpha = 0.1f)),
                                            )
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(previewSong.title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        Text(previewSong.artists.joinToString(", ") { it.name }.ifBlank { "Frank Sinatra" }, color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
                                                    }
                                                    if (settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.SPOTIFY_HEART) {
                                                        Icon(VeloceDesktopIcons.HeartFilled, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(22.dp))
                                                    }
                                                }
                                                if (settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.YTMUSIC_PILLS) {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Row(
                                                            modifier = Modifier.height(28.dp).clip(CircleShape).background(themeState.accentColor.copy(alpha = 0.28f)).border(1.dp, themeState.accentColor.copy(alpha = 0.55f), CircleShape).padding(horizontal = 10.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                        ) {
                                                            Icon(VeloceDesktopIcons.ThumbUpFilled, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(14.dp))
                                                            Text("1.2M", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                        }
                                                        Row(
                                                            modifier = Modifier.height(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.12f)).padding(horizontal = 10.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                        ) {
                                                            Icon(VeloceDesktopIcons.Comment, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(13.dp))
                                                            Text("48K", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                                        }
                                                    }
                                                }
                                                VeloceDesktopSeekBar(
                                                    progress = effectiveProgress,
                                                    accentColor = themeState.accentColor,
                                                    seekBarStyle = settings.veloceSeekBarStyle,
                                                    gradientMode = settings.veloceSeekBarGradientMode,
                                                    shimmerEnabled = settings.veloceSeekBarShimmer,
                                                    onSeek = {},
                                                    modifier = Modifier.fillMaxWidth(),
                                                )
                                            }
                                        }
                                    }

                                    4 -> {
                                        Box(modifier = Modifier.fillMaxSize()) {
                                            VeloceDesktopVisualSceneBackdrop(
                                                scene = settings.veloceFullscreenVisualScene,
                                                artworkUrl = previewSong.displayThumbnailUrl,
                                                isPlaying = isPlaying || !demoMuted,
                                                themeState = themeState,
                                                isPreview = true,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(18.dp),
                                            ) {
                                                if (settings.veloceFullscreenCoverPlacement != VeloceFullscreenCoverPlacement.HIDDEN) {
                                                    when (settings.veloceFullscreenVisualScene) {
                                                        VeloceFullscreenVisualScene.VINYL_TURNTABLE ->
                                                            VeloceDesktopVinylTurntable(
                                                                artworkUrl = previewSong.displayThumbnailUrl,
                                                                title = previewSong.title,
                                                                size = 132.dp,
                                                                isPlaying = isPlaying || !demoMuted,
                                                                rotationAngle = (demoClockMs / 40f) % 360f,
                                                                accentColor = themeState.accentColor,
                                                                currentPositionMs = effectivePosMs,
                                                                durationMs = 26_000L,
                                                                onPauseForScratch = {},
                                                                onResumeFromScratch = {},
                                                                onScrubPosition = {},
                                                            )
                                                        VeloceFullscreenVisualScene.RETRO_CASSETTE ->
                                                            VeloceDesktopRetroCassette(
                                                                artworkUrl = previewSong.displayThumbnailUrl,
                                                                title = previewSong.title,
                                                                width = 186.dp,
                                                                height = 116.dp,
                                                                isPlaying = isPlaying || !demoMuted,
                                                                rotationAngle = (demoClockMs / 35f) % 360f,
                                                                accentColor = themeState.accentColor,
                                                            )
                                                        else ->
                                                            AsyncImage(
                                                                model = previewSong.displayThumbnailUrl,
                                                                contentDescription = previewSong.title,
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier.size(120.dp).clip(RoundedCornerShape(themeState.cornerStyle.cardDp.dp)).background(Color.White.copy(alpha = 0.1f)),
                                                            )
                                                    }
                                                }
                                                VeloceDesktopLyricsView(
                                                    entries = previewEntries,
                                                    isLoading = false,
                                                    positionMs = effectivePosMs,
                                                    isPlaying = isPlaying || !demoMuted,
                                                    themeState = themeState,
                                                    onSeekTo = {},
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                    }

                                    5 -> {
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
                                            Icon(VeloceDesktopIcons.Shield, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(44.dp))
                                            Spacer(Modifier.height(8.dp))
                                            Text(stringResource(Res.string.veloce_ob_step_playback), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                                            Spacer(Modifier.height(6.dp))
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
                                                if (settings.qualityGuardEnabled) DesktopObPill(stringResource(Res.string.quality_guard_enabled), themeState.accentColor)
                                                DesktopObPill(settings.veloceMixMode.name, themeState.accentColor)
                                                DesktopObPill(settings.audioQuality, themeState.accentColor)
                                                DesktopObPill(settings.musicVideoQuality.name, themeState.accentColor)
                                            }
                                        }
                                    }

                                    else -> {
                                        val isSignedIn = AuthState.isSignedIn
                                        val thumb = AuthState.profilePicUrl ?: settings.accountThumbnail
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
                                                modifier = Modifier.size(60.dp).clip(CircleShape).background(themeState.accentColor.copy(alpha = 0.22f)).border(1.5.dp, themeState.accentColor.copy(alpha = 0.6f), CircleShape),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (thumb.isNotBlank()) {
                                                    AsyncImage(model = thumb, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                                                } else {
                                                    Icon(VeloceDesktopIcons.Person, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(28.dp))
                                                }
                                            }
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                text = if (isSignedIn) settings.accountName.ifBlank { "YouTube Music" } else stringResource(Res.string.veloce_account_sign_in),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                            )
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
                                        .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                when (activeStep) {
                                    1 -> DesktopObColorsStep(settings, themeState)
                                    2 -> DesktopObSurfaceStep(settings, themeState)
                                    3 -> DesktopObInterfaceStep(settings, themeState)
                                    4 -> DesktopObLyricsStageStep(settings, themeState)
                                    5 -> DesktopObPlaybackStep(settings, themeState)
                                    6 -> DesktopObShortcutsAccountStep(settings, themeState, onOpenLogin)
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Navigation Controls (Steps 1-6)
            if (step >= 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = { step = (step - 1).coerceAtLeast(0) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(46.dp),
                    ) {
                        Text(stringResource(Res.string.veloce_ob_back), color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    ) {
                        repeat(totalSteps) { idx ->
                            val active = idx == step
                            Box(
                                modifier =
                                    Modifier
                                        .height(6.dp)
                                        .width(if (active) 24.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(if (active) themeState.accentColor else Color.White.copy(alpha = 0.25f)),
                            )
                        }
                    }
                    Button(
                        onClick = { if (step < totalSteps - 1) step += 1 else onFinished() },
                        colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(46.dp),
                    ) {
                        Text(
                            text = stringResource(if (step == totalSteps - 1) Res.string.veloce_onboarding_start else Res.string.veloce_onboarding_next),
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
private fun DesktopObPill(label: String, accent: Color) {
    Box(
        modifier = Modifier.clip(CircleShape).background(accent.copy(alpha = 0.24f)).border(1.dp, accent.copy(alpha = 0.55f), CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
    }
}

@Composable
internal fun DesktopToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Color.White)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.65f))
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun DesktopObColorsStep(settings: Settings, themeState: VeloceThemeState) {
    Text(stringResource(Res.string.veloce_ob_step_colors), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = themeState.accentColor)
    val sources =
        listOf(
            VeloceColorSource.PRESET to stringResource(Res.string.veloce_source_preset),
            VeloceColorSource.CUSTOM to stringResource(Res.string.veloce_source_custom),
            VeloceColorSource.ALBUM_ART_AUTO to stringResource(Res.string.veloce_source_album),
        )
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        sources.forEachIndexed { idx, (src, label) ->
            SegmentedButton(selected = settings.veloceColorSource == src, onClick = { settings.veloceColorSource = src }, shape = SegmentedButtonDefaults.itemShape(idx, sources.size), label = { Text(label, maxLines = 1) })
        }
    }
    if (settings.veloceColorSource == VeloceColorSource.PRESET) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
            ).forEach { (preset, label) ->
                FilterChip(selected = settings.veloceThemePreset == preset, onClick = { settings.veloceThemePreset = preset }, label = { Text(label) })
            }
        }
    }
    Text(stringResource(Res.string.veloce_vibrancy_title), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            VeloceColorVibrancy.PASTEL to stringResource(Res.string.veloce_vibrancy_pastel),
            VeloceColorVibrancy.BALANCED to stringResource(Res.string.veloce_vibrancy_balanced),
            VeloceColorVibrancy.VIVID to stringResource(Res.string.veloce_vibrancy_vivid),
        ).forEach { (v, l) -> FilterChip(selected = settings.veloceColorVibrancy == v, onClick = { settings.veloceColorVibrancy = v }, label = { Text(l) }) }
    }
    Text(stringResource(Res.string.veloce_backdrop_style_title), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(
            VeloceAutoThemeStyle.SUBTLE_TINT to stringResource(Res.string.veloce_auto_subtle),
            VeloceAutoThemeStyle.RICH_GRADIENT to stringResource(Res.string.veloce_auto_gradient),
            VeloceAutoThemeStyle.AMBIENT_GLOW to stringResource(Res.string.veloce_auto_ambient),
            VeloceAutoThemeStyle.FULL_BLUR_BACKDROP to stringResource(Res.string.veloce_auto_full_blur),
            VeloceAutoThemeStyle.FIREFLY to stringResource(Res.string.veloce_auto_firefly),
        ).forEach { (s, l) -> FilterChip(selected = settings.veloceAutoThemeStyle == s, onClick = { settings.veloceAutoThemeStyle = s }, label = { Text(l) }) }
    }
    DesktopToggleRow(stringResource(Res.string.veloce_video_color_auto), settings.veloceVideoColorAutoEnabled, { settings.veloceVideoColorAutoEnabled = it })
}

@Composable
private fun DesktopObSurfaceStep(settings: Settings, themeState: VeloceThemeState) {
    Text(stringResource(Res.string.veloce_ob_step_surface), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = themeState.accentColor)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
        ).forEach { (s, l) -> FilterChip(selected = settings.veloceSurfaceStyle == s, onClick = { settings.veloceSurfaceStyle = s }, label = { Text(l) }) }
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
            ).forEach { (m, l) -> FilterChip(selected = settings.veloceGlassLightMode == m, onClick = { settings.veloceGlassLightMode = m }, label = { Text(l) }) }
        }
    }
    if (themeState.isGlassSurface) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(Res.string.veloce_glass_opacity), style = MaterialTheme.typography.bodySmall, color = Color.White)
            Text("${(settings.veloceGlassOpacity * 100f).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White)
        }
        Slider(value = settings.veloceGlassOpacity, onValueChange = { settings.veloceGlassOpacity = it }, valueRange = 0.18f..0.85f)
    }
    DesktopToggleRow(stringResource(Res.string.veloce_outline_enabled), settings.veloceOutlineEnabled, { settings.veloceOutlineEnabled = it })
    if (settings.veloceOutlineEnabled) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                VeloceOutlineStyle.ACCENT to stringResource(Res.string.veloce_outline_accent),
                VeloceOutlineStyle.GLASS_WHITE to stringResource(Res.string.veloce_outline_white),
                VeloceOutlineStyle.GRADIENT to stringResource(Res.string.veloce_outline_gradient),
            ).forEach { (st, l) -> FilterChip(selected = settings.veloceOutlineStyle == st, onClick = { settings.veloceOutlineStyle = st }, label = { Text(l) }) }
        }
    }
}

@Composable
private fun DesktopObInterfaceStep(settings: Settings, themeState: VeloceThemeState) {
    Text(stringResource(Res.string.veloce_ob_step_interface), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = themeState.accentColor)
    Text(stringResource(Res.string.veloce_seekbar_style), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FilterChip(selected = settings.veloceSeekBarStyle == VeloceSeekBarStyle.WITH_THUMB, onClick = { settings.veloceSeekBarStyle = VeloceSeekBarStyle.WITH_THUMB }, label = { Text(stringResource(Res.string.veloce_seekbar_thumb)) })
        FilterChip(selected = settings.veloceSeekBarStyle == VeloceSeekBarStyle.THUMBLESS, onClick = { settings.veloceSeekBarStyle = VeloceSeekBarStyle.THUMBLESS }, label = { Text(stringResource(Res.string.veloce_seekbar_thumbless)) })
        FilterChip(selected = settings.veloceSeekBarGradientMode == VeloceSeekBarGradientMode.ELASTIC_LIVE, onClick = { settings.veloceSeekBarGradientMode = VeloceSeekBarGradientMode.ELASTIC_LIVE }, label = { Text(stringResource(Res.string.veloce_seekbar_elastic)) })
        FilterChip(selected = settings.veloceSeekBarGradientMode == VeloceSeekBarGradientMode.STATIC_REVEAL, onClick = { settings.veloceSeekBarGradientMode = VeloceSeekBarGradientMode.STATIC_REVEAL }, label = { Text(stringResource(Res.string.veloce_seekbar_static)) })
    }
    DesktopToggleRow(stringResource(Res.string.veloce_seekbar_shimmer), settings.veloceSeekBarShimmer, { settings.veloceSeekBarShimmer = it })
    Text(stringResource(Res.string.veloce_corner_style_title), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            VeloceCornerStyle.SHARP to stringResource(Res.string.veloce_corner_sharp),
            VeloceCornerStyle.BALANCED to stringResource(Res.string.veloce_corner_balanced),
            VeloceCornerStyle.SOFT to stringResource(Res.string.veloce_corner_soft),
        ).forEach { (c, l) -> FilterChip(selected = settings.veloceCornerStyle == c, onClick = { settings.veloceCornerStyle = c }, label = { Text(l) }) }
    }
    Text(stringResource(Res.string.veloce_player_like_style), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.SPOTIFY_HEART, onClick = { settings.velocePlayerLikeStyle = VelocePlayerLikeStyle.SPOTIFY_HEART }, label = { Text(stringResource(Res.string.veloce_like_style_spotify)) })
        FilterChip(selected = settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.YTMUSIC_PILLS, onClick = { settings.velocePlayerLikeStyle = VelocePlayerLikeStyle.YTMUSIC_PILLS }, label = { Text(stringResource(Res.string.veloce_like_style_ytmusic)) })
    }
    Text(stringResource(Res.string.veloce_nav_bar_style), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = settings.veloceNavBarStyle == VeloceNavBarStyle.DOCKED, onClick = { settings.veloceNavBarStyle = VeloceNavBarStyle.DOCKED }, label = { Text(stringResource(Res.string.veloce_nav_bar_docked_side)) })
        FilterChip(selected = settings.veloceNavBarStyle == VeloceNavBarStyle.FLOATING, onClick = { settings.veloceNavBarStyle = VeloceNavBarStyle.FLOATING }, label = { Text(stringResource(Res.string.veloce_nav_bar_floating)) })
    }
}

@Composable
private fun DesktopObLyricsStageStep(settings: Settings, themeState: VeloceThemeState) {
    Text(stringResource(Res.string.veloce_ob_step_lyrics), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = themeState.accentColor)
    Text(stringResource(Res.string.veloce_fs_presets_title), style = MaterialTheme.typography.labelLarge, color = Color.White)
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
        ).forEach { (sc, l) -> FilterChip(selected = settings.veloceFullscreenVisualScene == sc, onClick = { settings.veloceFullscreenVisualScene = sc }, label = { Text(l) }) }
    }
    Text(stringResource(Res.string.veloce_fs_cover_placement), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            VeloceFullscreenCoverPlacement.TOP to stringResource(Res.string.veloce_fs_cover_top),
            VeloceFullscreenCoverPlacement.LEFT to stringResource(Res.string.veloce_fs_cover_left),
            VeloceFullscreenCoverPlacement.BACKGROUND to stringResource(Res.string.veloce_fs_cover_bg),
            VeloceFullscreenCoverPlacement.HIDDEN to stringResource(Res.string.veloce_fs_cover_hidden),
        ).forEach { (pl, l) -> FilterChip(selected = settings.veloceFullscreenCoverPlacement == pl, onClick = { settings.veloceFullscreenCoverPlacement = pl }, label = { Text(l) }) }
    }
    Text(stringResource(Res.string.veloce_fs_text_anim), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            VeloceFullscreenTextAnim.KARAOKE_GLOW to stringResource(Res.string.veloce_fs_anim_karaoke),
            VeloceFullscreenTextAnim.SCALE_POP to stringResource(Res.string.veloce_fs_anim_scale),
            VeloceFullscreenTextAnim.FLUID_SLIDE to stringResource(Res.string.veloce_fs_anim_slide),
            VeloceFullscreenTextAnim.SOFT_FADE to stringResource(Res.string.veloce_fs_anim_fade),
        ).forEach { (a, l) -> FilterChip(selected = settings.veloceFullscreenTextAnim == a, onClick = { settings.veloceFullscreenTextAnim = a }, label = { Text(l) }) }
    }
    Text(stringResource(Res.string.veloce_lyrics_font_title), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            VeloceLyricsFontStyle.MODERN to stringResource(Res.string.veloce_lyrics_font_modern),
            VeloceLyricsFontStyle.EDITORIAL_SERIF to stringResource(Res.string.veloce_lyrics_font_serif),
            VeloceLyricsFontStyle.BOLD_DISPLAY to stringResource(Res.string.veloce_lyrics_font_bold),
        ).forEach { (f, l) -> FilterChip(selected = settings.veloceLyricsFontStyle == f, onClick = { settings.veloceLyricsFontStyle = f }, label = { Text(l) }) }
    }
    Text(stringResource(Res.string.veloce_fs_lyrics_align), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = settings.veloceFullscreenLyricsAlign == VeloceFullscreenLyricsAlign.CENTER, onClick = { settings.veloceFullscreenLyricsAlign = VeloceFullscreenLyricsAlign.CENTER }, label = { Text(stringResource(Res.string.veloce_fs_align_center)) })
        FilterChip(selected = settings.veloceFullscreenLyricsAlign == VeloceFullscreenLyricsAlign.START, onClick = { settings.veloceFullscreenLyricsAlign = VeloceFullscreenLyricsAlign.START }, label = { Text(stringResource(Res.string.veloce_fs_align_start)) })
    }
    DesktopToggleRow(stringResource(Res.string.veloce_fs_depth_blur), settings.veloceFullscreenDepthBlur, { settings.veloceFullscreenDepthBlur = it })
}

@Composable
private fun DesktopObPlaybackStep(settings: Settings, themeState: VeloceThemeState) {
    Text(stringResource(Res.string.veloce_ob_step_playback), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = themeState.accentColor)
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
    Text(stringResource(Res.string.veloce_mix_section), style = MaterialTheme.typography.labelLarge, color = Color.White)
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
    Text(stringResource(Res.string.audio_quality), style = MaterialTheme.typography.labelLarge, color = Color.White)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("AUTO" to stringResource(Res.string.audio_quality_auto), "HIGH" to stringResource(Res.string.audio_quality_high), "LOW" to stringResource(Res.string.audio_quality_low)).forEach { (q, l) ->
            FilterChip(selected = settings.audioQuality == q, onClick = { settings.audioQuality = q }, label = { Text(l) })
        }
    }
    DesktopToggleRow(stringResource(Res.string.audio_normalization), settings.audioNormalization, { settings.audioNormalization = it })
    DesktopToggleRow(stringResource(Res.string.skip_silence), settings.skipSilence, { settings.skipSilence = it })
    DesktopToggleRow(stringResource(Res.string.auto_load_more), settings.autoLoadMore, { settings.autoLoadMore = it })
    Text(stringResource(Res.string.veloce_video_quality), style = MaterialTheme.typography.labelLarge, color = Color.White)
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
    DesktopToggleRow(stringResource(Res.string.veloce_battery_saver_master), settings.veloceBatterySaverEnabled, { settings.veloceBatterySaverEnabled = it })
    DesktopToggleRow(stringResource(Res.string.veloce_data_saver_master), settings.veloceDataSaverEnabled, { settings.applyVeloceDataSaver(it) })
}

@Composable
private fun DesktopObShortcutsAccountStep(
    settings: Settings,
    themeState: VeloceThemeState,
    onOpenLogin: () -> Unit,
) {
    Text(stringResource(Res.string.veloce_ob_step_gestures), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = themeState.accentColor)
    listOf(
        "Space" to "Play / Pause",
        "Ctrl + F / Ctrl + K" to "Search",
        "Shift + Left / Right" to "Previous / Next",
        "F11" to "Full-Screen Stage",
    ).forEach { (keys, desc) ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(desc, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
            Box(
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.10f)).padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(keys, color = themeState.accentColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
    if (!AuthState.isSignedIn) {
        Spacer(Modifier.height(6.dp))
        OutlinedButton(onClick = onOpenLogin, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(46.dp)) {
            Icon(VeloceDesktopIcons.Person, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(Res.string.veloce_account_sign_in), color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}
