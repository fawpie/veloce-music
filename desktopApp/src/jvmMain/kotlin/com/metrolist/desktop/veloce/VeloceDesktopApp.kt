/*
 * Veloce Music (GPL-3.0) — Built on Metrolist (MetrolistGroup/Metrolist)
 */

@file:OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)

package com.metrolist.desktop.veloce

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.desktop.state.app.AppState
import com.metrolist.desktop.state.app.UiState
import com.metrolist.desktop.state.auth.AuthState
import com.metrolist.desktop.state.content.ArtistState
import com.metrolist.desktop.state.content.HomeState
import com.metrolist.desktop.state.content.LibraryContentState
import com.metrolist.desktop.state.content.PlaylistAlbumState
import com.metrolist.desktop.state.content.SearchState
import com.metrolist.desktop.state.playback.ListenTogetherState
import com.metrolist.desktop.state.playback.LyricsState
import com.metrolist.desktop.state.playback.PlayerState
import com.metrolist.desktop.ui.components.LocalCaptionBarInsets
import com.metrolist.desktop.ui.components.VideoRenderer
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.db.historyStatisticsSnapshot
import com.metrolist.shared.generated.resources.*
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.RepeatMode
import com.metrolist.shared.model.SearchFilter
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.components.isLikedAsState
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.VeloceBackdrop
import com.metrolist.shared.ui.theme.VeloceColorSource
import com.metrolist.shared.ui.theme.VeloceFullscreenVisualScene
import com.metrolist.shared.ui.theme.VeloceNavBarStyle
import com.metrolist.shared.ui.theme.VelocePlayerLikeStyle
import com.metrolist.shared.ui.theme.VeloceSurfaceStyle
import com.metrolist.shared.ui.theme.VeloceThemePreset
import com.metrolist.shared.ui.theme.VeloceThemeState
import com.metrolist.shared.ui.theme.VeloceVideoColorScope
import com.metrolist.shared.ui.theme.buildVeloceColorScheme
import com.metrolist.shared.ui.theme.ensureReadableAccent
import com.metrolist.shared.ui.theme.resolveVeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import org.koin.core.context.GlobalContext
import java.time.LocalTime

private sealed interface DesktopVeloceRoute {
    data object Home : DesktopVeloceRoute
    data object Search : DesktopVeloceRoute
    data object Library : DesktopVeloceRoute
    data object GenreGlobe : DesktopVeloceRoute
    data object ListenTogether : DesktopVeloceRoute
    data object Stats : DesktopVeloceRoute
    data object SettingsPage : DesktopVeloceRoute
    data class Album(val id: String, val title: String) : DesktopVeloceRoute
    data class Playlist(val id: String, val title: String) : DesktopVeloceRoute
    data class Artist(val id: String, val name: String) : DesktopVeloceRoute
}

/**
 * Unified 3-Pane Veloce Native Desktop Shell (Windows / Linux / macOS).
 * Hosts the collapsible Docked/Floating Left Sidebar, Discovery/Search/Library/Globe/Jam/Stats/Settings
 * center pane, toggleable Right Vertical Full-Screen Stage Pane with live FFmpeg Video & Video Color
 * extraction, Bottom Seek Dock, Full-Screen Ambient Stage, and 7-Step Onboarding Wizard.
 */
@Composable
fun VeloceDesktopApp(
    onToggleWindowFullscreen: () -> Unit,
    onRequestFocus: () -> Unit,
) {
    val settings = Settings.shared
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val currentTrack = PlayerState.currentTrack
    val isPlaying = PlayerState.isPlaying
    val progress = PlayerState.progress
    val positionMs by PlayerState.playbackPosition.collectAsState()
    val durationMs by PlayerState.playbackDuration.collectAsState()
    val queueItems by PlayerState.queue.items.collectAsState()
    val currentIndex by PlayerState.queue.currentIndex.collectAsState()

    val isDark = settings.getCurrentThemeIsDark()
    val (refinedSeed, refinedPalette) = remember(UiState.artworkSeedColor, isDark) {
        resolveDesktopArtworkPalette(UiState.artworkSeedColor, isDark)
    }

    val baseThemeState =
        resolveVeloceThemeState(
            settings = settings,
            isDark = isDark,
            pureBlack = settings.veloceThemePreset == VeloceThemePreset.SAF_AMOLED,
            artworkSeedColor = refinedSeed,
            artworkPalette = refinedPalette,
            artworkUrl = currentTrack?.displayThumbnailUrl,
        )

    // Sample live FFmpeg video frames whenever video is active on Desktop!
    val showVideoNow =
        (PlayerState.isVideoActive || UiState.showVideoViewer) &&
            !settings.veloceDataSaverDisableVideo
    rememberVeloceDesktopVideoPaletteState(
        songId = currentTrack?.id,
        videoFrameProvider = { PlayerState.videoFrame },
        enabled = !settings.veloceBatterySaverEnabled && settings.veloceVideoColorAutoEnabled && baseThemeState.colorSource == VeloceColorSource.ALBUM_ART_AUTO,
        isVideoActive = showVideoNow,
        isPlaying = isPlaying,
    )

    val liveVideoSnapshot by VeloceDesktopLiveVideoColorStore.snapshot.collectAsState()
    val liveVideoSongId by VeloceDesktopLiveVideoColorStore.songId.collectAsState()
    val useLiveVideoColors =
        !settings.veloceBatterySaverEnabled &&
            settings.veloceVideoColorAutoEnabled &&
            baseThemeState.colorSource == VeloceColorSource.ALBUM_ART_AUTO &&
            liveVideoSongId == currentTrack?.id &&
            liveVideoSnapshot.palette.isNotEmpty()

    val animatedLiveAccent by animateColorAsState(
        targetValue = if (useLiveVideoColors) ensureReadableAccent(liveVideoSnapshot.accent ?: baseThemeState.accentColor, isDark) else baseThemeState.accentColor,
        animationSpec = tween(700),
        label = "dLiveVideoAccent",
    )
    val fixedLivePalette =
        List(6) { idx ->
            val target =
                if (useLiveVideoColors) {
                    liveVideoSnapshot.palette.getOrNull(idx) ?: baseThemeState.accentColor
                } else {
                    baseThemeState.paletteColors.getOrElse(idx) { baseThemeState.accentColor }
                }
            val animated by animateColorAsState(targetValue = target, animationSpec = tween(700), label = "dLiveSlot_$idx")
            animated
        }
    val veloceThemeState =
        if (useLiveVideoColors) {
            if (settings.veloceVideoColorScope == VeloceVideoColorScope.FULL_PLAYER) {
                baseThemeState.copy(accentColor = animatedLiveAccent, paletteColors = fixedLivePalette)
            } else {
                baseThemeState.copy(paletteColors = fixedLivePalette)
            }
        } else {
            baseThemeState
        }

    var route by remember { mutableStateOf<DesktopVeloceRoute>(DesktopVeloceRoute.Home) }
    var sidebarCollapsed by remember { mutableStateOf(settings.veloceTabletSidebarCollapsed) }
    var rightPaneOpen by remember { mutableStateOf(settings.veloceTabletRightPaneOpen) }
    var showFullscreenStage by remember { mutableStateOf(false) }
    var showOnboarding by remember { mutableStateOf(!settings.veloceOnboardingCompleted) }

    var sidebarRect by remember { mutableStateOf(Rect.Zero) }
    var bottomBarRect by remember { mutableStateOf(Rect.Zero) }
    var rightPaneRect by remember { mutableStateOf(Rect.Zero) }

    val jamRoomState by ListenTogetherState.listenTogetherManager.roomState.collectAsState()
    val jamInRoom by ListenTogetherState.listenTogetherManager.isInRoom.collectAsState()
    val jamCount = if (jamInRoom) jamRoomState?.users?.size ?: 0 else 0

    // Keep Home & Library freshly loaded
    LaunchedEffect(Unit) {
        if (HomeState.homePageData.sections.isEmpty()) HomeState.refresh()
        LibraryContentState.fetchLibraryData(force = false)
    }

    // Automatically fetch & sync lyrics whenever a track is playing and the Right Stage or Fullscreen Stage is visible.
    // PlayerState gates auto-fetch on UiState.showLyricsDrawer, so keep it synchronized with Veloce's lyrics stages.
    LaunchedEffect(currentTrack?.id, rightPaneOpen, showFullscreenStage, showVideoNow) {
        val song = currentTrack ?: return@LaunchedEffect
        val lyricsVisible = rightPaneOpen || showFullscreenStage
        if (lyricsVisible) {
            if (!UiState.showLyricsDrawer) {
                UiState.showLyricsDrawer = true
            }
            if (LyricsState.currentLyricsSongId != song.id || (LyricsState.currentLyricsEntries.isEmpty() && !LyricsState.isLyricsLoading)) {
                LyricsState.fetchLyrics(song)
            }
            LyricsState.syncLyricsOffsetForVideoMode()
        }
    }

    val colorScheme = buildVeloceColorScheme(veloceThemeState)
    val realLiquidEnabled = !settings.veloceBatterySaverEnabled && veloceThemeState.surfaceStyle == VeloceSurfaceStyle.REAL_LIQUID_GLASS
    val panelRadiusPx = with(density) { veloceThemeState.cornerStyle.panelDp.dp.toPx() }

    CompositionLocalProvider(LocalVeloceThemeState provides veloceThemeState) {
        MaterialTheme(colorScheme = colorScheme) {
            Box(modifier = Modifier.fillMaxSize().background(veloceThemeState.backgroundColor)) {
                VeloceBackdrop(
                    artworkUrl = currentTrack?.displayThumbnailUrl,
                    isPlaying = isPlaying,
                    state = veloceThemeState,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .veloceDesktopLiquidGlass(
                                rect0 = sidebarRect,
                                radius0Px = panelRadiusPx,
                                rect1 = bottomBarRect,
                                radius1Px = panelRadiusPx,
                                rect2 = if (rightPaneOpen && currentTrack != null) rightPaneRect else Rect.Zero,
                                radius2Px = panelRadiusPx,
                                blurRadiusPx = with(density) { 18.dp.toPx() },
                                refractionStrength = veloceThemeState.glassRefraction,
                                enabled = realLiquidEnabled,
                            ),
                )

                if (showOnboarding && !UiState.showSignIn) {
                    VeloceDesktopOnboardingOverlay(
                        onFinished = {
                            settings.veloceOnboardingCompleted = true
                            settings.desktopOnboardingComplete = true
                            showOnboarding = false
                        },
                        onOpenLogin = { UiState.showSignIn = true },
                    )
                } else {
                Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(LocalCaptionBarInsets.current.only(WindowInsetsSides.Top))) {
                    // Main 3-Pane Row
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        VeloceDesktopSidebar(
                            route = route,
                            collapsed = sidebarCollapsed,
                            jamCount = jamCount,
                            onToggleCollapse = {
                                sidebarCollapsed = !sidebarCollapsed
                                settings.veloceTabletSidebarCollapsed = sidebarCollapsed
                            },
                            onSelectRoute = { next ->
                                route = next
                                if (next == DesktopVeloceRoute.Library) LibraryContentState.fetchLibraryData(force = false)
                                onRequestFocus()
                            },
                            onOpenPlaylist = { id, title ->
                                PlaylistAlbumState.fetchPlaylistData(id)
                                route = DesktopVeloceRoute.Playlist(id, title)
                            },
                            onGlassBoundsChanged = { sidebarRect = it },
                        )

                        // Center Workspace
                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            when (val r = route) {
                                DesktopVeloceRoute.Home ->
                                    VeloceDesktopHomePane(
                                        onOpenAlbum = { id, title ->
                                            PlaylistAlbumState.fetchAlbumData(id)
                                            route = DesktopVeloceRoute.Album(id, title)
                                        },
                                        onOpenPlaylist = { id, title ->
                                            PlaylistAlbumState.fetchPlaylistData(id)
                                            route = DesktopVeloceRoute.Playlist(id, title)
                                        },
                                        onOpenArtist = { id, name ->
                                            ArtistState.fetchArtistData(id)
                                            route = DesktopVeloceRoute.Artist(id, name)
                                        },
                                        onOpenLogin = { UiState.showSignIn = true },
                                    )

                                DesktopVeloceRoute.Search ->
                                    VeloceDesktopSearchPane(
                                        onOpenAlbum = { id, title ->
                                            PlaylistAlbumState.fetchAlbumData(id)
                                            route = DesktopVeloceRoute.Album(id, title)
                                        },
                                        onOpenPlaylist = { id, title ->
                                            PlaylistAlbumState.fetchPlaylistData(id)
                                            route = DesktopVeloceRoute.Playlist(id, title)
                                        },
                                        onOpenArtist = { id, name ->
                                            ArtistState.fetchArtistData(id)
                                            route = DesktopVeloceRoute.Artist(id, name)
                                        },
                                    )

                                DesktopVeloceRoute.Library ->
                                    VeloceDesktopLibraryPane(
                                        onOpenAlbum = { id, title ->
                                            PlaylistAlbumState.fetchAlbumData(id)
                                            route = DesktopVeloceRoute.Album(id, title)
                                        },
                                        onOpenPlaylist = { id, title ->
                                            PlaylistAlbumState.fetchPlaylistData(id)
                                            route = DesktopVeloceRoute.Playlist(id, title)
                                        },
                                    )

                                DesktopVeloceRoute.GenreGlobe -> VeloceDesktopGenreGlobeScreen()

                                DesktopVeloceRoute.ListenTogether -> VeloceDesktopListenTogetherPane()

                                DesktopVeloceRoute.Stats -> VeloceDesktopStatsPane()

                                DesktopVeloceRoute.SettingsPage ->
                                    VeloceDesktopSettingsScreen(
                                        onReplayOnboarding = {
                                            settings.veloceOnboardingCompleted = false
                                            showOnboarding = true
                                        },
                                        onOpenLogin = { UiState.showSignIn = true },
                                        onSignOut = {
                                            scope.launch { AuthState.signOut() }
                                        },
                                    )

                                is DesktopVeloceRoute.Album ->
                                    VeloceDesktopDetailPane(
                                        title = r.title,
                                        isLoading = PlaylistAlbumState.isAlbumLoading,
                                        items = PlaylistAlbumState.albumPageData?.songs.orEmpty(),
                                        onBack = { route = DesktopVeloceRoute.Home },
                                        onOpenArtist = { id, name ->
                                            ArtistState.fetchArtistData(id)
                                            route = DesktopVeloceRoute.Artist(id, name)
                                        },
                                    )

                                is DesktopVeloceRoute.Playlist ->
                                    VeloceDesktopDetailPane(
                                        title = r.title,
                                        isLoading = PlaylistAlbumState.isPlaylistLoading,
                                        items = PlaylistAlbumState.playlistData.values.flatten().filterIsInstance<SongItem>(),
                                        onBack = { route = DesktopVeloceRoute.Library },
                                        onOpenArtist = { id, name ->
                                            ArtistState.fetchArtistData(id)
                                            route = DesktopVeloceRoute.Artist(id, name)
                                        },
                                    )

                                is DesktopVeloceRoute.Artist ->
                                    VeloceDesktopDetailPane(
                                        title = r.name,
                                        isLoading = ArtistState.isArtistLoading,
                                        items = ArtistState.artistData.values.flatten().filterIsInstance<SongItem>(),
                                        onBack = { route = DesktopVeloceRoute.Home },
                                        onOpenArtist = { id, name ->
                                            ArtistState.fetchArtistData(id)
                                            route = DesktopVeloceRoute.Artist(id, name)
                                        },
                                    )
                            }

                            // Sleek right-edge sliver handle to reopen Now Playing stage when collapsed (1:1 Android Tablet)
                            if (!rightPaneOpen && currentTrack != null && route != DesktopVeloceRoute.SettingsPage && route != DesktopVeloceRoute.GenreGlobe) {
                                VeloceDesktopRightEdgeHandle(
                                    accentColor = veloceThemeState.accentColor,
                                    onClick = {
                                        rightPaneOpen = true
                                        settings.veloceTabletRightPaneOpen = true
                                    },
                                    modifier = Modifier.align(Alignment.CenterEnd),
                                )
                            }
                        }

                        // Right Vertical Full-Screen Stage Pane (with live FFmpeg Video + Lyrics + Queue)
                        AnimatedVisibility(
                            visible = rightPaneOpen && currentTrack != null && route != DesktopVeloceRoute.SettingsPage && route != DesktopVeloceRoute.GenreGlobe,
                            enter = expandHorizontally() + fadeIn(tween(180)),
                            exit = shrinkHorizontally() + fadeOut(tween(150)),
                        ) {
                            currentTrack?.let { song ->
                                VeloceDesktopRightPane(
                                    song = song,
                                    isPlaying = isPlaying,
                                    positionMs = positionMs,
                                    durationMs = durationMs,
                                    queue = queueItems,
                                    currentIndex = currentIndex,
                                    onOpenFullscreen = { showFullscreenStage = true },
                                    onClose = {
                                        rightPaneOpen = false
                                        settings.veloceTabletRightPaneOpen = false
                                    },
                                    onGlassBoundsChanged = { rightPaneRect = it },
                                )
                            }
                        }
                    }

                    // Bottom Player Dock
                    currentTrack?.let { song ->
                        VeloceDesktopBottomBar(
                            song = song,
                            isPlaying = isPlaying,
                            progress = progress,
                            positionMs = positionMs,
                            durationMs = durationMs,
                            rightPaneOpen = rightPaneOpen,
                            onToggleRightPane = {
                                rightPaneOpen = !rightPaneOpen
                                settings.veloceTabletRightPaneOpen = rightPaneOpen
                            },
                            onOpenFullscreen = { showFullscreenStage = true },
                            onOpenArtist = { id, name ->
                                ArtistState.fetchArtistData(id)
                                route = DesktopVeloceRoute.Artist(id, name)
                            },
                            onGlassBoundsChanged = { bottomBarRect = it },
                        )
                    }
                }

                // Full-Screen Ambient Stage Overlay (9 Scenes + Split/Clean + Karaoke + Video + Vinyl/Cassette)
                if (showFullscreenStage && currentTrack != null) {
                    VeloceDesktopFullscreenStage(
                        song = currentTrack,
                        isPlaying = isPlaying,
                        positionMs = positionMs,
                        durationMs = durationMs,
                        progress = progress,
                        queue = queueItems,
                        currentIndex = currentIndex,
                        onToggleWindowFullscreen = onToggleWindowFullscreen,
                        onClose = { showFullscreenStage = false },
                    )
                }
                }
            }
        }
    }
}

@Composable
private fun VeloceDesktopSidebar(
    route: DesktopVeloceRoute,
    collapsed: Boolean,
    jamCount: Int,
    onToggleCollapse: () -> Unit,
    onSelectRoute: (DesktopVeloceRoute) -> Unit,
    onOpenPlaylist: (String, String) -> Unit,
    onGlassBoundsChanged: (Rect) -> Unit,
) {
    val themeState = LocalVeloceThemeState.current
    val isFloating = Settings.shared.veloceNavBarStyle == VeloceNavBarStyle.FLOATING
    val targetW by animateDpAsState(
        targetValue = if (collapsed) 74.dp else 236.dp,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 360f),
        label = "dSidebarW",
    )
    val panelCorner = themeState.cornerStyle.panelDp.dp
    val floatingRadius by animateDpAsState(
        targetValue = if (collapsed) 36.dp else panelCorner,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 360f),
        label = "dSidebarRad",
    )
    val shape =
        if (isFloating) {
            RoundedCornerShape(floatingRadius)
        } else {
            RoundedCornerShape(topStart = 0.dp, bottomStart = 0.dp, topEnd = panelCorner, bottomEnd = panelCorner)
        }

    Column(
        modifier =
            Modifier
                .fillMaxHeight()
                .then(
                    if (isFloating) {
                        Modifier
                            .padding(start = 12.dp, top = 12.dp, bottom = 10.dp, end = 6.dp)
                            .width(targetW)
                            .onGloballyPositioned { onGlassBoundsChanged(it.boundsInRoot()) }
                            .shadow(14.dp, shape, ambientColor = themeState.accentColor.copy(alpha = 0.22f))
                            .veloceSurface(shape = shape, elevated = true, state = themeState)
                            .padding(horizontal = if (collapsed) 8.dp else 12.dp, vertical = 12.dp)
                    } else {
                        Modifier
                            .padding(end = 6.dp)
                            .width(targetW)
                            .onGloballyPositioned { onGlassBoundsChanged(it.boundsInRoot()) }
                            .veloceSurface(shape = shape, elevated = true, state = themeState)
                            .padding(horizontal = if (collapsed) 8.dp else 12.dp, vertical = 12.dp)
                    },
                ),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        // Animated Sidebar Toggle Button (1:1 Android Tablet — sleek expand/collapse button only, no oversized banner)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = if (collapsed) 0.dp else 4.dp, vertical = 2.dp),
            horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleCollapse),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    val w = size.width
                    val h = size.height
                    drawRoundRect(color = Color.White.copy(alpha = 0.85f), cornerRadius = CornerRadius(3.5f, 3.5f), style = Stroke(width = 1.6f))
                    val splitX = if (collapsed) w * 0.36f else w * 0.44f
                    drawLine(themeState.accentColor, Offset(splitX, 2f), Offset(splitX, h - 2f), strokeWidth = 1.6f, cap = StrokeCap.Round)
                }
            }
        }

        DesktopSidebarItem(stringResource(Res.string.veloce_nav_home), if (route == DesktopVeloceRoute.Home) VeloceDesktopIcons.HomeFilled else VeloceDesktopIcons.Home, route == DesktopVeloceRoute.Home, collapsed, isFloating, themeState.accentColor) { onSelectRoute(DesktopVeloceRoute.Home) }
        DesktopSidebarItem(stringResource(Res.string.veloce_nav_search), VeloceDesktopIcons.Search, route == DesktopVeloceRoute.Search, collapsed, isFloating, themeState.accentColor) { onSelectRoute(DesktopVeloceRoute.Search) }
        DesktopSidebarItem(stringResource(Res.string.veloce_nav_library), VeloceDesktopIcons.Library, route == DesktopVeloceRoute.Library, collapsed, isFloating, themeState.accentColor) { onSelectRoute(DesktopVeloceRoute.Library) }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color.White.copy(alpha = 0.10f))

        DesktopSidebarItem(stringResource(Res.string.veloce_genre_globe_title), VeloceDesktopIcons.Globe, route == DesktopVeloceRoute.GenreGlobe, collapsed, isFloating, themeState.accentColor) { onSelectRoute(DesktopVeloceRoute.GenreGlobe) }
        DesktopSidebarItem(stringResource(Res.string.veloce_jam_title), VeloceDesktopIcons.Group, route == DesktopVeloceRoute.ListenTogether, collapsed, isFloating, themeState.accentColor, badge = jamCount) { onSelectRoute(DesktopVeloceRoute.ListenTogether) }
        DesktopSidebarItem(stringResource(Res.string.veloce_stats_title), VeloceDesktopIcons.BarChart, route == DesktopVeloceRoute.Stats, collapsed, isFloating, themeState.accentColor) { onSelectRoute(DesktopVeloceRoute.Stats) }
        DesktopSidebarItem(stringResource(Res.string.settings), VeloceDesktopIcons.Settings, route == DesktopVeloceRoute.SettingsPage, collapsed, isFloating, themeState.accentColor) { onSelectRoute(DesktopVeloceRoute.SettingsPage) }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color.White.copy(alpha = 0.10f))

        // Scrollable Liked Songs + Pinned Playlists (1:1 Android Tablet)
        val likedTitle = stringResource(Res.string.veloce_liked_songs)
        val likedSelected = route is DesktopVeloceRoute.Playlist && route.id == "LM"
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (likedSelected) themeState.accentColor.copy(alpha = 0.22f) else Color.Transparent)
                        .clickable { onOpenPlaylist("LM", likedTitle) }
                        .padding(horizontal = if (collapsed) 4.dp else 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier.size(30.dp).clip(RoundedCornerShape(7.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(VeloceDesktopIcons.HeartFilled, contentDescription = likedTitle, tint = if (likedSelected) themeState.accentColor else Color.White.copy(alpha = 0.88f), modifier = Modifier.size(19.dp))
                }
                if (!collapsed) {
                    Text(likedTitle, style = MaterialTheme.typography.bodySmall, color = if (likedSelected) Color.White else Color.White.copy(alpha = 0.88f), fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                }
            }
            LibraryContentState.userPlaylists.filterNot { it.id == "LM" || it.id == "VLLM" }.take(12).forEach { pl ->
                val selected = route is DesktopVeloceRoute.Playlist && route.id == pl.id
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) themeState.accentColor.copy(alpha = 0.22f) else Color.Transparent)
                            .clickable { onOpenPlaylist(pl.id, pl.name) }
                            .padding(horizontal = if (collapsed) 4.dp else 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.spacedBy(10.dp),
                ) {
                    AsyncImage(
                        model = pl.thumbnailUrl,
                        contentDescription = pl.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(30.dp).clip(RoundedCornerShape(7.dp)).background(Color.White.copy(alpha = 0.1f)),
                    )
                    if (!collapsed) {
                        Text(pl.name, style = MaterialTheme.typography.bodySmall, color = if (selected) Color.White else Color.White.copy(alpha = 0.84f), fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopSidebarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    collapsed: Boolean,
    isFloating: Boolean,
    accent: Color,
    badge: Int = 0,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(
        targetValue = when {
            selected && isFloating -> accent.copy(alpha = 0.30f)
            selected -> accent.copy(alpha = 0.20f)
            else -> Color.Transparent
        },
        animationSpec = tween(180),
        label = "dNavBg",
    )
    val scale by animateFloatAsState(if (selected && isFloating) 1.04f else 1f, spring(dampingRatio = 0.65f, stiffness = 420f), label = "dNavSc")
    val shape = if (isFloating) CircleShape else RoundedCornerShape(12.dp)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(shape)
                .background(bg)
                .then(if (selected && isFloating) Modifier.border(1.dp, accent.copy(alpha = 0.55f), shape) else Modifier)
                .clickable(onClick = onClick)
                .padding(horizontal = if (collapsed) 0.dp else 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.spacedBy(12.dp),
    ) {
        if (selected && !isFloating && !collapsed) {
            Box(modifier = Modifier.width(3.dp).height(18.dp).clip(CircleShape).background(accent))
        }
        Icon(icon, contentDescription = label, tint = if (selected || badge > 0) accent else Color.White.copy(alpha = 0.78f), modifier = Modifier.size(20.dp))
        if (!collapsed) {
            Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) Color.White else Color.White.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (badge > 0) {
                Box(modifier = Modifier.clip(CircleShape).background(Color(0xFF22C55E).copy(alpha = 0.25f)).padding(horizontal = 7.dp, vertical = 2.dp)) {
                    Text("$badge", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF22C55E))
                }
            }
        }
    }
}

@Composable
private fun VeloceDesktopHomePane(
    onOpenAlbum: (String, String) -> Unit,
    onOpenPlaylist: (String, String) -> Unit,
    onOpenArtist: (String, String) -> Unit,
    onOpenLogin: () -> Unit,
) {
    val themeState = LocalVeloceThemeState.current
    val homeData = HomeState.homePageData
    val uiState = HomeState.uiState
    val isLoading = HomeState.isHomeLoading
    val cardRadius = themeState.cornerStyle.cardDp.dp

    val greetingText =
        when (remember { LocalTime.now().hour }) {
            in 5..11 -> stringResource(Res.string.veloce_greeting_morning)
            in 12..16 -> stringResource(Res.string.veloce_greeting_afternoon)
            in 17..21 -> stringResource(Res.string.veloce_greeting_evening)
            else -> stringResource(Res.string.veloce_greeting_night)
        }

    // Build Speed Dial pool (1:1 Android Tablet 2-row x 5-col paged grid, strictly excluding library/local items)
    val speedDialItems =
        remember(uiState.speedDialItems, homeData.sections, HomeState.selectedChip) {
            if (HomeState.selectedChip != null) {
                emptyList()
            } else {
                val primary = uiState.speedDialItems
                val fallback =
                    if (primary.size >= 10) {
                        emptyList()
                    } else {
                        homeData.sections.flatMap { it.items }.distinctBy { it.id }
                    }
                (primary + fallback).distinctBy { it.id }.take(30)
            }
        }
    val speedDialPages = remember(speedDialItems) { speedDialItems.chunked(10).take(3) }
    var speedDialPage by remember(speedDialPages.size) { mutableIntStateOf(0) }
    val safeSpeedDialPage = speedDialPage.coerceIn(0, (speedDialPages.size - 1).coerceAtLeast(0))

    fun openItem(item: YTItem) {
        when (item) {
            is SongItem -> PlayerState.playTrack(item)
            is AlbumItem -> onOpenAlbum(item.id, item.title)
            is PlaylistItem -> onOpenPlaylist(item.id, item.title)
            is ArtistItem -> onOpenArtist(item.id, item.title)
            else -> Unit
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Header (Time-of-day Greeting + Circular Profile Avatar) + Pill Mood Filter Chips (1:1 Android Tablet)
        item(key = "d_home_hdr") {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(greetingText, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = Color.White)
                    val avatar = AuthState.profilePicUrl ?: Settings.shared.accountThumbnail
                    Box(
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)).border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape).clickable { onOpenLogin() },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (avatar.isNotBlank()) {
                            AsyncImage(model = avatar, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                        } else {
                            Icon(VeloceDesktopIcons.Person, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                if (homeData.chips.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item(key = "chip_all") {
                            val allSelected = HomeState.selectedChip == null
                            Box(
                                modifier =
                                    Modifier
                                        .clip(CircleShape)
                                        .background(if (allSelected) themeState.accentColor else Color.White.copy(alpha = 0.08f))
                                        .border(1.dp, if (allSelected) Color.Transparent else Color.White.copy(alpha = 0.10f), CircleShape)
                                        .clickable { if (!allSelected) HomeState.toggleChip(null) }
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.veloce_all),
                                    color = if (allSelected) themeState.onAccentColor else Color.White.copy(alpha = 0.90f),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                        items(homeData.chips, key = { it.title }) { chip ->
                            val selected = HomeState.selectedChip?.title == chip.title
                            Box(
                                modifier =
                                    Modifier
                                        .clip(CircleShape)
                                        .background(if (selected) themeState.accentColor else Color.White.copy(alpha = 0.08f))
                                        .border(1.dp, if (selected) Color.Transparent else Color.White.copy(alpha = 0.10f), CircleShape)
                                        .clickable { HomeState.toggleChip(if (selected) null else chip) }
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = chip.title,
                                    color = if (selected) themeState.onAccentColor else Color.White.copy(alpha = 0.90f),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Speed Dial 2-row x 5-column Paged Grid (1:1 Android Tablet)
        if (speedDialPages.isNotEmpty()) {
            item(key = "d_home_speed_dial") {
                val pageItems = speedDialPages[safeSpeedDialPage]
                val row1 = pageItems.take(5)
                val row2 = pageItems.drop(5).take(5)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(Res.string.veloce_speed_dial_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(row1, row2).filter { it.isNotEmpty() }.forEach { rowItems ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                for (col in 0 until 5) {
                                    val item = rowItems.getOrNull(col)
                                    if (item != null) {
                                        DesktopSpeedDialTile(
                                            item = item,
                                            cardRadius = cardRadius,
                                            onClick = { openItem(item) },
                                            onOpenArtist = onOpenArtist,
                                            modifier = Modifier.weight(1f),
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                    if (speedDialPages.size > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            speedDialPages.indices.forEach { pageIdx ->
                                val active = pageIdx == safeSpeedDialPage
                                Box(
                                    modifier =
                                        Modifier
                                            .padding(horizontal = 3.dp)
                                            .width(if (active) 20.dp else 6.dp)
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(if (active) themeState.accentColor else Color.White.copy(alpha = 0.28f))
                                            .clickable { speedDialPage = pageIdx },
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isLoading && homeData.sections.isEmpty()) {
            item(key = "d_home_load") {
                Box(modifier = Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = themeState.accentColor)
                }
            }
        }

        // Personalized YouTube Music API Discovery Sections (library/local sections already excluded by HomeState.forDesktopDiscovery)
        items(homeData.sections, key = { it.title }) { section ->
            val sectionSongs = remember(section.items) { section.items.filterIsInstance<SongItem>() }
            val isSongShelf = sectionSongs.size >= 4 && sectionSongs.size >= (section.items.size * 2 / 3)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(section.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.weight(1f))
                    if (sectionSongs.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .clickable {
                                            val shuffled = sectionSongs.shuffled()
                                            PlayerState.playTrack(shuffled.first(), list = shuffled, startIndex = 0)
                                        },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(VeloceDesktopIcons.Shuffle, contentDescription = stringResource(Res.string.shuffle), tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                            }
                            Box(
                                modifier =
                                    Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .clickable { PlayerState.playSongRadio(sectionSongs.first()) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(VeloceDesktopIcons.Radio, contentDescription = stringResource(Res.string.start_radio), tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                if (isSongShelf) {
                    // 2-column compact song rows matching Android Tablet "Yeniden dinle" shelf
                    val rows = remember(sectionSongs) { sectionSongs.take(10).chunked(2) }
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        rows.forEach { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                pair.forEach { song ->
                                    val idx = sectionSongs.indexOf(song).coerceAtLeast(0)
                                    DesktopHomeCompactSongRow(
                                        song = song,
                                        themeState = themeState,
                                        onClick = { PlayerState.playTrack(song, list = sectionSongs, startIndex = idx) },
                                        onOpenArtist = onOpenArtist,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(section.items, key = { "${section.title}_${it.id}_${it.title}" }) { item ->
                            DesktopMediaCard(
                                item = item,
                                cardRadius = cardRadius,
                                themeState = themeState,
                                onClick = { openItem(item) },
                                onOpenArtist = onOpenArtist,
                            )
                        }
                    }
                }
            }
        }

        if (homeData.continuation != null) {
            item(key = "d_home_more") {
                OutlinedButton(onClick = { HomeState.loadMoreSections() }, shape = CircleShape) {
                    Text(stringResource(Res.string.veloce_onboarding_next), color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun DesktopSpeedDialTile(
    item: YTItem,
    cardRadius: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    onOpenArtist: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showMenu by remember { mutableStateOf(false) }
    val thumb = if (item is SongItem) item.displayThumbnailUrl else item.thumbnail
    val badgeLabel =
        when (item) {
            is AlbumItem -> stringResource(Res.string.album)
            is PlaylistItem -> stringResource(Res.string.playlist)
            else -> null
        }

    Box(modifier = modifier) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(cardRadius))
                    .background(Color.White.copy(alpha = 0.08f))
                    .onPointerEvent(PointerEventType.Press) { ev ->
                        if (ev.buttons.isSecondaryPressed && item is SongItem) showMenu = true
                    }.clickable(onClick = onClick),
        ) {
            AsyncImage(
                model = thumb,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.55f to Color.Transparent,
                                1.0f to Color.Black.copy(alpha = 0.80f),
                            ),
                        ),
            )
            if (badgeLabel != null) {
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.62f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(badgeLabel, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.92f), maxLines = 1)
                }
            }
            Text(
                text = item.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 8.dp, vertical = 7.dp),
            )
        }
        if (item is SongItem) {
            DesktopSongContextMenu(song = item, expanded = showMenu, onDismiss = { showMenu = false }, onOpenArtist = onOpenArtist)
        }
    }
}

@Composable
private fun DesktopHomeCompactSongRow(
    song: SongItem,
    themeState: VeloceThemeState,
    onClick: () -> Unit,
    onOpenArtist: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showMenu by remember { mutableStateOf(false) }
    val artists = song.artists.joinToString(", ") { it.name }
    val durText = song.duration?.let { formatTimeMs(it * 1000L) }
    val subtitle = if (!durText.isNullOrBlank()) "$artists • $durText" else artists
    val active = PlayerState.currentTrack?.id == song.id

    Box(modifier = modifier) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) themeState.accentColor.copy(alpha = 0.14f) else Color.Transparent)
                    .onPointerEvent(PointerEventType.Press) { ev ->
                        if (ev.buttons.isSecondaryPressed) showMenu = true
                    }.clickable(onClick = onClick)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AsyncImage(
                model = song.displayThumbnailUrl,
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(46.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.08f)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = song.title,
                    color = if (active) themeState.accentColor else Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotBlank()) {
                    Text(subtitle, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            IconButton(onClick = { showMenu = true }, modifier = Modifier.size(30.dp)) {
                Icon(VeloceDesktopIcons.MoreVert, contentDescription = null, tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(16.dp))
            }
        }
        DesktopSongContextMenu(song = song, expanded = showMenu, onDismiss = { showMenu = false }, onOpenArtist = onOpenArtist)
    }
}

@Composable
private fun DesktopMediaCard(
    item: YTItem,
    cardRadius: androidx.compose.ui.unit.Dp,
    themeState: VeloceThemeState,
    onClick: () -> Unit,
    onOpenArtist: (String, String) -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }
    val thumb = if (item is SongItem) item.displayThumbnailUrl else item.thumbnail
    val subtitle =
        when (item) {
            is SongItem -> item.artists.joinToString(", ") { it.name }
            is AlbumItem -> item.artists.joinToString(", ") { it.name }
            is PlaylistItem -> item.author.orEmpty()
            is ArtistItem -> ""
            else -> ""
        }

    Box {
        Column(
            modifier =
                Modifier
                    .width(156.dp)
                    .veloceSurface(shape = RoundedCornerShape(cardRadius), elevated = false, state = themeState)
                    .clip(RoundedCornerShape(cardRadius))
                    .onPointerEvent(PointerEventType.Press) { ev ->
                        if (ev.buttons.isSecondaryPressed && item is SongItem) showMenu = true
                    }.clickable(onClick = onClick)
                    .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            AsyncImage(
                model = thumb,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(136.dp).clip(if (item is ArtistItem) CircleShape else RoundedCornerShape(cardRadius * 0.72f)).background(Color.White.copy(alpha = 0.08f)),
            )
            Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle.isNotBlank()) {
                Text(subtitle, color = Color.White.copy(alpha = 0.65f), fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (item is SongItem) {
            DesktopSongContextMenu(song = item, expanded = showMenu, onDismiss = { showMenu = false }, onOpenArtist = onOpenArtist)
        }
    }
}

@Composable
private fun DesktopSongContextMenu(
    song: SongItem,
    expanded: Boolean,
    onDismiss: () -> Unit,
    onOpenArtist: (String, String) -> Unit,
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        DropdownMenuItem(text = { Text(stringResource(Res.string.play_next)) }, onClick = { PlayerState.playNext(song); onDismiss() })
        DropdownMenuItem(text = { Text(stringResource(Res.string.add_to_queue)) }, onClick = { PlayerState.addToQueue(song); onDismiss() })
        DropdownMenuItem(text = { Text(stringResource(Res.string.start_radio)) }, onClick = { PlayerState.playSongRadio(song); onDismiss() })
        DropdownMenuItem(text = { Text(stringResource(Res.string.liked_songs)) }, onClick = { PlayerState.toggleLike(song); onDismiss() })
        song.artists.firstOrNull()?.let { art ->
            val aid = art.id
            if (!aid.isNullOrBlank()) {
                DropdownMenuItem(text = { Text(art.name) }, onClick = { onOpenArtist(aid, art.name); onDismiss() })
            }
        }
    }
}

@Composable
private fun VeloceDesktopSearchPane(
    onOpenAlbum: (String, String) -> Unit,
    onOpenPlaylist: (String, String) -> Unit,
    onOpenArtist: (String, String) -> Unit,
) {
    val themeState = LocalVeloceThemeState.current
    val state = SearchState.uiState
    var queryText by remember { mutableStateOf(state.query) }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = queryText,
                onValueChange = {
                    queryText = it
                    SearchState.onQueryChange(it)
                },
                placeholder = { Text(stringResource(Res.string.search_music)) },
                singleLine = true,
                shape = CircleShape,
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = { SearchState.search(queryText) },
                colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                shape = CircleShape,
                modifier = Modifier.height(50.dp),
            ) {
                Icon(VeloceDesktopIcons.Search, contentDescription = null, tint = themeState.onAccentColor, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(Res.string.veloce_nav_search), color = themeState.onAccentColor, fontWeight = FontWeight.Bold)
            }
        }

        // Filter Chips
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                null to stringResource(Res.string.filter_all),
                SearchFilter.SONG to stringResource(Res.string.songs),
                SearchFilter.VIDEO to stringResource(Res.string.veloce_mode_video),
                SearchFilter.ALBUM to stringResource(Res.string.albums),
                SearchFilter.ARTIST to stringResource(Res.string.artists),
                SearchFilter.COMMUNITY_PLAYLIST to stringResource(Res.string.playlists),
            ).forEach { (filter, label) ->
                FilterChip(selected = state.selectedFilter == filter, onClick = { SearchState.updateSearchFilter(filter) }, label = { Text(label) })
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val results: List<YTItem> =
                if (state.selectedFilter != null) {
                    state.filteredResults?.items.orEmpty()
                } else {
                    state.searchSummary?.summaries?.flatMap { it.items }.orEmpty()
                }
            if (state.isSearching && results.isEmpty()) {
                item { Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = themeState.accentColor) } }
            }
            if (results.isEmpty() && state.searchHistory.isNotEmpty() && queryText.isBlank()) {
                items(state.searchHistory.take(12)) { hist ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { queryText = hist; SearchState.search(hist) }.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(hist, color = Color.White.copy(alpha = 0.85f))
                    }
                }
            } else {
                items(results, key = { "${it.id}_${it.title}" }) { item ->
                    DesktopSearchResultRow(
                        item = item,
                        themeState = themeState,
                        onClick = {
                            when (item) {
                                is SongItem -> PlayerState.playTrack(item)
                                is AlbumItem -> onOpenAlbum(item.id, item.title)
                                is PlaylistItem -> onOpenPlaylist(item.id, item.title)
                                is ArtistItem -> onOpenArtist(item.id, item.title)
                                else -> Unit
                            }
                        },
                        onOpenArtist = onOpenArtist,
                    )
                }
            }
        }
    }
}

@Composable
private fun DesktopSearchResultRow(
    item: YTItem,
    themeState: VeloceThemeState,
    onClick: () -> Unit,
    onOpenArtist: (String, String) -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }
    val thumb = if (item is SongItem) item.displayThumbnailUrl else item.thumbnail
    val subtitle =
        when (item) {
            is SongItem -> item.artists.joinToString(", ") { it.name }
            is AlbumItem -> item.artists.joinToString(", ") { it.name }
            is PlaylistItem -> item.author.orEmpty()
            else -> ""
        }
    Box {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .veloceSurface(shape = RoundedCornerShape(12.dp), elevated = false, state = themeState)
                    .clip(RoundedCornerShape(12.dp))
                    .onPointerEvent(PointerEventType.Press) { ev -> if (ev.buttons.isSecondaryPressed && item is SongItem) showMenu = true }
                    .clickable(onClick = onClick)
                    .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AsyncImage(
                model = thumb,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(46.dp).clip(if (item is ArtistItem) CircleShape else RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.08f)),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle.isNotBlank()) Text(subtitle, color = Color.White.copy(alpha = 0.68f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (item is SongItem) DesktopSongContextMenu(item, showMenu, { showMenu = false }, onOpenArtist)
    }
}

@Composable
private fun VeloceDesktopLibraryPane(
    onOpenAlbum: (String, String) -> Unit,
    onOpenPlaylist: (String, String) -> Unit,
) {
    val themeState = LocalVeloceThemeState.current
    val playlists = LibraryContentState.userPlaylists
    val albums = LibraryContentState.libraryAlbums
    var newPlaylistName by remember { mutableStateOf("") }
    var showCreate by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(Res.string.veloce_your_library), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = Color.White)
            Button(onClick = { showCreate = !showCreate }, colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor), shape = CircleShape) {
                Icon(VeloceDesktopIcons.Add, contentDescription = null, tint = themeState.onAccentColor, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(Res.string.create_playlist), color = themeState.onAccentColor, fontWeight = FontWeight.Bold)
            }
        }
        if (showCreate) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = newPlaylistName, onValueChange = { newPlaylistName = it }, singleLine = true, placeholder = { Text(stringResource(Res.string.playlist_name)) }, modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        val name = newPlaylistName.trim()
                        if (name.isNotEmpty()) {
                            LibraryContentState.createPlaylist(name) {}
                            newPlaylistName = ""
                            showCreate = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                ) { Text(stringResource(Res.string.create_playlist), color = themeState.onAccentColor, fontWeight = FontWeight.Bold) }
            }
        }
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (playlists.isNotEmpty()) {
                item { Text(stringResource(Res.string.playlists), color = themeState.accentColor, fontWeight = FontWeight.Bold) }
                items(playlists, key = { it.id }) { pl ->
                    Row(
                        modifier = Modifier.fillMaxWidth().veloceSurface(shape = RoundedCornerShape(12.dp), state = themeState).clip(RoundedCornerShape(12.dp)).clickable { onOpenPlaylist(pl.id, pl.name) }.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AsyncImage(model = pl.thumbnailUrl, contentDescription = pl.name, contentScale = ContentScale.Crop, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.08f)))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pl.name, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            pl.songCount?.let { Text("$it", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp) }
                        }
                    }
                }
            }
            if (albums.isNotEmpty()) {
                item { Spacer(Modifier.height(6.dp)); Text(stringResource(Res.string.albums), color = themeState.accentColor, fontWeight = FontWeight.Bold) }
                items(albums, key = { it.id }) { alb ->
                    Row(
                        modifier = Modifier.fillMaxWidth().veloceSurface(shape = RoundedCornerShape(12.dp), state = themeState).clip(RoundedCornerShape(12.dp)).clickable { onOpenAlbum(alb.id, alb.title) }.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AsyncImage(model = alb.thumbnail, contentDescription = alb.title, contentScale = ContentScale.Crop, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.08f)))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(alb.title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(alb.artists.joinToString(", ") { it.name }, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VeloceDesktopDetailPane(
    title: String,
    isLoading: Boolean,
    items: List<SongItem>,
    onBack: () -> Unit,
    onOpenArtist: (String, String) -> Unit,
) {
    val themeState = LocalVeloceThemeState.current
    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IconButton(onClick = onBack) { Icon(VeloceDesktopIcons.Back, contentDescription = null, tint = Color.White) }
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (items.isNotEmpty()) {
                Button(onClick = { PlayerState.playTrack(items.first()) }, colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor), shape = CircleShape) {
                    Icon(VeloceDesktopIcons.Play, contentDescription = null, tint = themeState.onAccentColor, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(Res.string.play), color = themeState.onAccentColor, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (isLoading && items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = themeState.accentColor) }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(items, key = { idx, s -> "${idx}_${s.id}" }) { _, song ->
                    DesktopSearchResultRow(song, themeState, onClick = { PlayerState.playTrack(song) }, onOpenArtist = onOpenArtist)
                }
            }
        }
    }
}

@Composable
private fun VeloceDesktopListenTogetherPane() {
    val themeState = LocalVeloceThemeState.current
    val mgr = ListenTogetherState.listenTogetherManager
    val roomState by mgr.roomState.collectAsState()
    val isInRoom by mgr.isInRoom.collectAsState()
    var username by remember { mutableStateOf(Settings.shared.listenTogetherUsername.ifBlank { "Veloce User" }) }
    var joinCode by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(22.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(stringResource(Res.string.veloce_jam_title), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = Color.White)
        Text(stringResource(Res.string.veloce_jam_subtitle), color = Color.White.copy(alpha = 0.72f))

        if (isInRoom && roomState != null) {
            val room = roomState!!
            Column(
                modifier = Modifier.fillMaxWidth().veloceSurface(shape = RoundedCornerShape(16.dp), elevated = true, state = themeState).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Room Code: ${room.roomCode}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = themeState.accentColor)
                Text("${room.users.size} participants connected", color = Color.White.copy(alpha = 0.8f))
                room.users.forEach { u ->
                    Text("• ${u.username}${if (u.isHost) " (Host)" else ""}", color = Color.White)
                }
                OutlinedButton(onClick = { mgr.leaveRoom() }) {
                    Text(stringResource(Res.string.listen_together_leave), color = Color.White)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().veloceSurface(shape = RoundedCornerShape(16.dp), elevated = true, state = themeState).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        Settings.shared.listenTogetherUsername = it
                    },
                    label = { Text(stringResource(Res.string.listen_together_host)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = { mgr.createRoom(username.trim().ifBlank { "Veloce" }) },
                    colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                    modifier = Modifier.fillMaxWidth().height(46.dp),
                ) {
                    Text(stringResource(Res.string.listen_together_create_room_title), color = themeState.onAccentColor, fontWeight = FontWeight.Bold)
                }
                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = joinCode, onValueChange = { joinCode = it.uppercase() }, label = { Text(stringResource(Res.string.listen_together_room_code)) }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { if (joinCode.isNotBlank()) mgr.joinRoom(joinCode.trim(), username.trim().ifBlank { "Veloce" }) }, modifier = Modifier.height(50.dp)) {
                        Text(stringResource(Res.string.listen_together_join_tab), color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun VeloceDesktopStatsPane() {
    val themeState = LocalVeloceThemeState.current
    var totalPlays by remember { mutableIntStateOf(0) }
    var topArtists by remember { mutableStateOf<List<Pair<String, Int>>>(emptyList()) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            runCatching {
                val db = GlobalContext.get().get<MusicDatabase>()
                val snap = db.historyStatisticsSnapshot(sinceMs = 0L, untilMs = Long.MAX_VALUE)
                totalPlays = snap.songs.sumOf { it.playCount }
                topArtists = snap.artists.take(10).map { it.name to it.playCount }
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(22.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(stringResource(Res.string.veloce_stats_title), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = Color.White)
        Box(modifier = Modifier.fillMaxWidth().veloceSurface(shape = RoundedCornerShape(16.dp), elevated = true, state = themeState).padding(18.dp)) {
            Column {
                Text("$totalPlays", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black, color = themeState.accentColor)
                Text(stringResource(Res.string.veloce_stats_title), color = Color.White.copy(alpha = 0.72f))
            }
        }
        topArtists.forEachIndexed { idx, (name, count) ->
            Row(
                modifier = Modifier.fillMaxWidth().veloceSurface(shape = RoundedCornerShape(12.dp), state = themeState).padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("${idx + 1}. $name", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("$count", color = themeState.accentColor, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun VeloceDesktopRightEdgeHandle(
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .padding(end = 2.dp)
                .width(20.dp)
                .height(64.dp)
                .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                .background(Color.Black.copy(alpha = 0.48f))
                .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = VeloceDesktopIcons.Back,
            contentDescription = stringResource(Res.string.veloce_tablet_now_playing),
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
private fun VeloceDesktopRightPane(
    song: SongItem,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    queue: List<SongItem>,
    currentIndex: Int,
    onOpenFullscreen: () -> Unit,
    onClose: () -> Unit,
    onGlassBoundsChanged: (Rect) -> Unit,
) {
    val settings = Settings.shared
    val themeState = LocalVeloceThemeState.current
    val liked = SongLikeState.isLikedAsState(song.id)
    var activeTab by remember { mutableIntStateOf(1) } // 1 = Lyrics, 0 = Queue
    val visualScene = settings.veloceFullscreenVisualScene
    val showVideo = (PlayerState.isVideoActive || UiState.showVideoViewer) && !settings.veloceDataSaverDisableVideo
    val spinInf = rememberInfiniteTransition(label = "dRightSpin")
    val spinAngle by spinInf.animateFloat(0f, 360f, infiniteRepeatable(tween(14_000, easing = LinearEasing), AnimRepeatMode.Restart), label = "dRightAngle")
    val panelCorner = themeState.cornerStyle.panelDp.dp
    val cardCorner = themeState.cornerStyle.cardDp.dp

    Box(
        modifier =
            Modifier
                .fillMaxHeight()
                .padding(start = 6.dp, top = 10.dp, bottom = 10.dp, end = 10.dp)
                .width(366.dp)
                .onGloballyPositioned { onGlassBoundsChanged(it.boundsInRoot()) }
                .clip(RoundedCornerShape(panelCorner))
                .veloceSurface(shape = RoundedCornerShape(panelCorner), elevated = true, state = themeState),
    ) {
        VeloceDesktopVisualSceneBackdrop(
            scene = visualScene,
            artworkUrl = song.displayThumbnailUrl,
            isPlaying = isPlaying,
            themeState = themeState,
            modifier = Modifier.fillMaxSize(),
        )
        Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Top bar: Song | Video pill switch + Fullscreen + Collapse '>' chevron (1:1 Android Tablet)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.40f)).padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .clip(CircleShape)
                                .background(if (!showVideo) themeState.accentColor else Color.Transparent)
                                .clickable { if (UiState.showVideoViewer) PlayerState.closeVideoViewer() }
                                .padding(horizontal = 11.dp, vertical = 5.dp),
                    ) {
                        Text(stringResource(Res.string.veloce_mode_song), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (!showVideo) themeState.onAccentColor else Color.White.copy(alpha = 0.80f))
                    }
                    Row(
                        modifier =
                            Modifier
                                .clip(CircleShape)
                                .background(if (showVideo) themeState.accentColor else Color.Transparent)
                                .clickable { PlayerState.requestVideoMode() }
                                .padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(VeloceDesktopIcons.Video, contentDescription = null, tint = if (showVideo) themeState.onAccentColor else Color.White.copy(alpha = 0.80f), modifier = Modifier.size(13.dp))
                        Text(stringResource(Res.string.veloce_mode_video), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (showVideo) themeState.onAccentColor else Color.White.copy(alpha = 0.80f))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenFullscreen, modifier = Modifier.size(32.dp)) {
                        Icon(VeloceDesktopIcons.Fullscreen, contentDescription = null, tint = Color.White.copy(alpha = 0.90f), modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                        Icon(VeloceDesktopIcons.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.84f), modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Live Media Visual (16:9 FFmpeg Video OR Vinyl Turntable OR Brightened Retro Cassette OR Album Cover)
            Box(
                modifier = Modifier.fillMaxWidth().height(194.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    showVideo -> {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(cardCorner))
                                    .background(Color.Black)
                                    .clickable(onClick = onOpenFullscreen),
                        ) {
                            VideoRenderer(modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                    }
                    visualScene == VeloceFullscreenVisualScene.VINYL_TURNTABLE -> {
                        VeloceDesktopVinylTurntable(
                            artworkUrl = song.displayThumbnailUrl,
                            title = song.title,
                            size = 186.dp,
                            isPlaying = isPlaying,
                            rotationAngle = spinAngle,
                            accentColor = themeState.accentColor,
                            currentPositionMs = positionMs,
                            durationMs = durationMs,
                            onPauseForScratch = { if (PlayerState.isPlaying) PlayerState.togglePlay() },
                            onResumeFromScratch = { if (!PlayerState.isPlaying) PlayerState.togglePlay() },
                            onScrubPosition = { PlayerState.seekToPosition(it) },
                        )
                    }
                    visualScene == VeloceFullscreenVisualScene.RETRO_CASSETTE -> {
                        VeloceDesktopRetroCassette(
                            artworkUrl = song.displayThumbnailUrl,
                            title = song.title,
                            width = 272.dp,
                            height = 170.dp,
                            isPlaying = isPlaying,
                            rotationAngle = spinAngle,
                            accentColor = themeState.accentColor,
                        )
                    }
                    else -> {
                        AsyncImage(
                            model = song.displayThumbnailUrl,
                            contentDescription = song.title,
                            contentScale = ContentScale.Crop,
                            modifier =
                                Modifier
                                    .size(188.dp)
                                    .clip(RoundedCornerShape(cardCorner))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .clickable(onClick = onOpenFullscreen),
                        )
                    }
                }
            }

            // Track Info + Right-Aligned Heart/Like Button (1:1 Android Tablet)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(song.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(song.artists.joinToString(", ") { it.name }, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { PlayerState.toggleLike(song) }, modifier = Modifier.size(36.dp)) {
                    val likeIcon =
                        if (settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.YTMUSIC_PILLS) {
                            VeloceDesktopIcons.ThumbUpFilled
                        } else if (liked) {
                            VeloceDesktopIcons.HeartFilled
                        } else {
                            VeloceDesktopIcons.Heart
                        }
                    Icon(likeIcon, contentDescription = null, tint = if (liked) themeState.accentColor else Color.White.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
                }
            }

            // Lyrics | Queue Pill Switch (1:1 Android Tablet)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1 to stringResource(Res.string.veloce_tab_lyrics), 0 to stringResource(Res.string.veloce_tab_queue)).forEach { (idx, label) ->
                    val sel = activeTab == idx
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (sel) themeState.accentColor.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.26f))
                                .border(1.dp, if (sel) themeState.accentColor.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.14f), CircleShape)
                                .clickable { activeTab = idx }
                                .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (sel) Color.White else Color.White.copy(alpha = 0.78f))
                    }
                }
            }

            // Tab Body (Lyrics with MV badge or Queue)
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.22f)),
            ) {
                if (activeTab == 1) {
                    VeloceDesktopLyricsView(
                        entries = LyricsState.currentLyricsEntries,
                        isLoading = LyricsState.isLyricsLoading,
                        positionMs = positionMs,
                        isPlaying = isPlaying,
                        themeState = themeState,
                        onSeekTo = { PlayerState.seekToPosition(it) },
                    )
                    if (showVideo || LyricsState.mvLyricsRetimed) {
                        Row(
                            modifier =
                                Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(VeloceDesktopIcons.Video, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(11.dp))
                            Text("MV", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.90f))
                        }
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        itemsIndexed(queue, key = { idx, item -> "dq_${idx}_${item.id}" }) { idx, item ->
                            val active = idx == currentIndex
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) themeState.accentColor.copy(alpha = 0.22f) else Color.Transparent)
                                        .clickable { PlayerState.playTrack(item) }
                                        .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                AsyncImage(model = item.displayThumbnailUrl, contentDescription = item.title, contentScale = ContentScale.Crop, modifier = Modifier.size(36.dp).clip(RoundedCornerShape(6.dp)))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, color = if (active) themeState.accentColor else Color.White, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(item.artists.joinToString(", ") { it.name }, color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VeloceDesktopBottomBar(
    song: SongItem,
    isPlaying: Boolean,
    progress: Float,
    positionMs: Long,
    durationMs: Long,
    rightPaneOpen: Boolean,
    onToggleRightPane: () -> Unit,
    onOpenFullscreen: () -> Unit,
    onOpenArtist: (String, String) -> Unit,
    onGlassBoundsChanged: (Rect) -> Unit,
) {
    val settings = Settings.shared
    val themeState = LocalVeloceThemeState.current
    val liked = SongLikeState.isLikedAsState(song.id)
    val panelCorner = themeState.cornerStyle.panelDp.dp

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
                .height(86.dp)
                .onGloballyPositioned { onGlassBoundsChanged(it.boundsInRoot()) }
                .veloceSurface(shape = RoundedCornerShape(panelCorner), elevated = true, state = themeState)
                .clip(RoundedCornerShape(panelCorner))
                .clickable(onClick = onOpenFullscreen)
                .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Left: Track Info + Like Style (1:1 Android Tablet)
        Row(modifier = Modifier.width(276.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(
                model = song.displayThumbnailUrl,
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(54.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.08f)).clickable(onClick = onOpenFullscreen),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(song.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val firstArtist = song.artists.firstOrNull()
                Text(
                    text = song.artists.joinToString(", ") { it.name },
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable {
                        val aid = firstArtist?.id
                        if (!aid.isNullOrBlank()) onOpenArtist(aid, firstArtist.name)
                    },
                )
            }
            IconButton(onClick = { PlayerState.toggleLike(song) }, modifier = Modifier.size(34.dp)) {
                val icon =
                    if (settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.YTMUSIC_PILLS) {
                        VeloceDesktopIcons.ThumbUpFilled
                    } else if (liked) {
                        VeloceDesktopIcons.HeartFilled
                    } else {
                        VeloceDesktopIcons.Heart
                    }
                Icon(icon, contentDescription = null, tint = if (liked) themeState.accentColor else Color.White.copy(alpha = 0.80f), modifier = Modifier.size(20.dp))
            }
        }

        // Center: Transport Controls (Solid White Circle Play FAB) + Clean SeekBar (shimmerEnabled = false, 1:1 Android Tablet)
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                IconButton(onClick = { PlayerState.toggleShuffle() }, modifier = Modifier.size(30.dp)) {
                    Icon(VeloceDesktopIcons.Shuffle, contentDescription = null, tint = if (PlayerState.shuffleEnabled) themeState.accentColor else Color.White.copy(alpha = 0.72f), modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = { PlayerState.skipPrevious() }, modifier = Modifier.size(32.dp)) {
                    Icon(VeloceDesktopIcons.SkipPrevious, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White).clickable { PlayerState.togglePlay() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(if (isPlaying) VeloceDesktopIcons.Pause else VeloceDesktopIcons.Play, contentDescription = null, tint = Color(0xFF0A0D12), modifier = Modifier.size(21.dp))
                }
                IconButton(onClick = { PlayerState.skipNext() }, modifier = Modifier.size(32.dp)) {
                    Icon(VeloceDesktopIcons.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { PlayerState.cycleRepeatMode() }, modifier = Modifier.size(30.dp)) {
                    Icon(VeloceDesktopIcons.Repeat, contentDescription = null, tint = if (PlayerState.repeatMode != RepeatMode.OFF) themeState.accentColor else Color.White.copy(alpha = 0.72f), modifier = Modifier.size(16.dp))
                }
            }
            Row(modifier = Modifier.fillMaxWidth().widthIn(max = 600.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(formatTimeMs(positionMs), fontSize = 11.sp, color = Color.White.copy(alpha = 0.68f))
                VeloceDesktopSeekBar(
                    progress = progress,
                    accentColor = themeState.accentColor,
                    seekBarStyle = settings.veloceSeekBarStyle,
                    gradientMode = settings.veloceSeekBarGradientMode,
                    shimmerEnabled = false,
                    onSeek = { PlayerState.seekTo(it) },
                    modifier = Modifier.weight(1f),
                )
                Text(formatTimeMs(durationMs), fontSize = 11.sp, color = Color.White.copy(alpha = 0.68f))
            }
        }

        // Right: Volume + Circular Lyrics/Right-Pane Toggle + Circular Fullscreen (1:1 Android Tablet)
        Row(modifier = Modifier.width(236.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(VeloceDesktopIcons.Volume, contentDescription = null, tint = Color.White.copy(alpha = 0.78f), modifier = Modifier.size(17.dp))
            Slider(
                value = PlayerState.volume.coerceIn(0f, 1f),
                onValueChange = { PlayerState.setVolumeLevel(it) },
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier =
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (rightPaneOpen) themeState.accentColor.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.08f))
                        .clickable(onClick = onToggleRightPane),
                contentAlignment = Alignment.Center,
            ) {
                Icon(VeloceDesktopIcons.Lyrics, contentDescription = null, tint = if (rightPaneOpen) themeState.accentColor else Color.White.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
            }
            Box(
                modifier =
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable(onClick = onOpenFullscreen),
                contentAlignment = Alignment.Center,
            ) {
                Icon(VeloceDesktopIcons.Fullscreen, contentDescription = null, tint = Color.White.copy(alpha = 0.90f), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun VeloceDesktopFullscreenStage(
    song: SongItem,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    progress: Float,
    queue: List<SongItem>,
    currentIndex: Int,
    onToggleWindowFullscreen: () -> Unit,
    onClose: () -> Unit,
) {
    val settings = Settings.shared
    val themeState = LocalVeloceThemeState.current
    val liked = SongLikeState.isLikedAsState(song.id)
    val scene = settings.veloceFullscreenVisualScene
    val showVideo = (PlayerState.isVideoActive || UiState.showVideoViewer) && !settings.veloceDataSaverDisableVideo
    var splitMode by remember { mutableStateOf(true) } // true = Bölünmüş (Split), false = Sade (Focus/Clean)
    var stageTab by remember { mutableIntStateOf(1) } // 1 = Lyrics, 0 = Queue
    val spinInf = rememberInfiniteTransition(label = "dFsSpin")
    val spinAngle by spinInf.animateFloat(0f, 360f, infiniteRepeatable(tween(14_000, easing = LinearEasing), AnimRepeatMode.Restart), label = "dFsAngle")
    val panelCorner = themeState.cornerStyle.panelDp.dp
    val cardCorner = themeState.cornerStyle.cardDp.dp

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        VeloceDesktopVisualSceneBackdrop(
            scene = scene,
            artworkUrl = song.displayThumbnailUrl,
            isPlaying = isPlaying,
            themeState = themeState,
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(LocalCaptionBarInsets.current.only(WindowInsetsSides.Top))
                    .padding(horizontal = 28.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top Bar: Down Chevron left | Centered Song/Video pill | Right Split/Focus pill + Radio + Fullscreen (1:1 Android Tablet)
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterStart)) {
                    Icon(VeloceDesktopIcons.ChevronDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                }

                // Centered Song | Video switch
                Row(
                    modifier = Modifier.align(Alignment.Center).clip(CircleShape).background(Color.Black.copy(alpha = 0.42f)).padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .clip(CircleShape)
                                .background(if (!showVideo) themeState.accentColor else Color.Transparent)
                                .clickable { if (UiState.showVideoViewer) PlayerState.closeVideoViewer() }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text(stringResource(Res.string.veloce_mode_song), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (!showVideo) themeState.onAccentColor else Color.White.copy(alpha = 0.80f))
                    }
                    Row(
                        modifier =
                            Modifier
                                .clip(CircleShape)
                                .background(if (showVideo) themeState.accentColor else Color.Transparent)
                                .clickable { PlayerState.requestVideoMode() }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(VeloceDesktopIcons.Video, contentDescription = null, tint = if (showVideo) themeState.onAccentColor else Color.White.copy(alpha = 0.80f), modifier = Modifier.size(13.dp))
                        Text(stringResource(Res.string.veloce_mode_video), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (showVideo) themeState.onAccentColor else Color.White.copy(alpha = 0.80f))
                    }
                }

                // Right Controls: Split | Clean pill + Radio + Window Fullscreen
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.42f)).padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .clip(CircleShape)
                                    .background(if (splitMode) themeState.accentColor.copy(alpha = 0.28f) else Color.Transparent)
                                    .clickable { splitMode = true }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(stringResource(Res.string.veloce_tablet_split_mode), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (splitMode) themeState.accentColor else Color.White.copy(alpha = 0.78f))
                        }
                        Box(
                            modifier =
                                Modifier
                                    .clip(CircleShape)
                                    .background(if (!splitMode) themeState.accentColor.copy(alpha = 0.28f) else Color.Transparent)
                                    .clickable { splitMode = false }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(stringResource(Res.string.veloce_tablet_focus_mode), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (!splitMode) themeState.accentColor else Color.White.copy(alpha = 0.78f))
                        }
                    }
                    IconButton(onClick = { PlayerState.playSongRadio(song) }, modifier = Modifier.size(36.dp)) {
                        Icon(VeloceDesktopIcons.Radio, contentDescription = stringResource(Res.string.start_radio), tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onToggleWindowFullscreen, modifier = Modifier.size(36.dp)) {
                        Icon(VeloceDesktopIcons.Fullscreen, contentDescription = null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Stage Content: Split Mode (Left Player Column + Right Lyrics/Queue Card) OR Clean Mode (Centered)
            if (splitMode) {
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Left Column (0.46f): Large Media + Title/Artist/Heart + SeekBar + Timestamps + Transport with White Play FAB
                    Column(
                        modifier = Modifier.weight(0.46f).fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().weight(1f, fill = false), contentAlignment = Alignment.Center) {
                            when {
                                showVideo ->
                                    Box(modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(cardCorner)).background(Color.Black)) {
                                        VideoRenderer(Modifier.fillMaxSize(), ContentScale.Fit)
                                    }
                                scene == VeloceFullscreenVisualScene.VINYL_TURNTABLE ->
                                    VeloceDesktopVinylTurntable(
                                        artworkUrl = song.displayThumbnailUrl,
                                        title = song.title,
                                        size = 310.dp,
                                        isPlaying = isPlaying,
                                        rotationAngle = spinAngle,
                                        accentColor = themeState.accentColor,
                                        currentPositionMs = positionMs,
                                        durationMs = durationMs,
                                        onPauseForScratch = { if (PlayerState.isPlaying) PlayerState.togglePlay() },
                                        onResumeFromScratch = { if (!PlayerState.isPlaying) PlayerState.togglePlay() },
                                        onScrubPosition = { PlayerState.seekToPosition(it) },
                                    )
                                scene == VeloceFullscreenVisualScene.RETRO_CASSETTE ->
                                    VeloceDesktopRetroCassette(
                                        artworkUrl = song.displayThumbnailUrl,
                                        title = song.title,
                                        width = 370.dp,
                                        height = 232.dp,
                                        isPlaying = isPlaying,
                                        rotationAngle = spinAngle,
                                        accentColor = themeState.accentColor,
                                    )
                                else ->
                                    AsyncImage(
                                        model = song.displayThumbnailUrl,
                                        contentDescription = song.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(310.dp).shadow(24.dp, RoundedCornerShape(cardCorner)).clip(RoundedCornerShape(cardCorner)),
                                    )
                            }
                        }

                        Spacer(Modifier.height(22.dp))

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(song.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(song.artists.joinToString(", ") { it.name }, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { PlayerState.toggleLike(song) }) {
                                val likeIcon =
                                    if (settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.YTMUSIC_PILLS) {
                                        VeloceDesktopIcons.ThumbUpFilled
                                    } else if (liked) {
                                        VeloceDesktopIcons.HeartFilled
                                    } else {
                                        VeloceDesktopIcons.Heart
                                    }
                                Icon(likeIcon, contentDescription = null, tint = if (liked) themeState.accentColor else Color.White.copy(alpha = 0.88f), modifier = Modifier.size(22.dp))
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        VeloceDesktopSeekBar(
                            progress = progress,
                            accentColor = themeState.accentColor,
                            seekBarStyle = settings.veloceSeekBarStyle,
                            gradientMode = settings.veloceSeekBarGradientMode,
                            shimmerEnabled = settings.veloceSeekBarShimmer,
                            onSeek = { PlayerState.seekTo(it) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(formatTimeMs(positionMs), fontSize = 12.sp, color = Color.White.copy(alpha = 0.70f))
                            Text(formatTimeMs(durationMs), fontSize = 12.sp, color = Color.White.copy(alpha = 0.70f))
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = { PlayerState.toggleShuffle() }) {
                                Icon(VeloceDesktopIcons.Shuffle, contentDescription = null, tint = if (PlayerState.shuffleEnabled) themeState.accentColor else Color.White.copy(alpha = 0.78f), modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = { PlayerState.skipPrevious() }) {
                                Icon(VeloceDesktopIcons.SkipPrevious, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            Box(
                                modifier = Modifier.size(58.dp).clip(CircleShape).background(Color.White).clickable { PlayerState.togglePlay() },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(if (isPlaying) VeloceDesktopIcons.Pause else VeloceDesktopIcons.Play, contentDescription = null, tint = Color(0xFF0A0D12), modifier = Modifier.size(28.dp))
                            }
                            IconButton(onClick = { PlayerState.skipNext() }) {
                                Icon(VeloceDesktopIcons.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            IconButton(onClick = { PlayerState.cycleRepeatMode() }) {
                                Icon(VeloceDesktopIcons.Repeat, contentDescription = null, tint = if (PlayerState.repeatMode != RepeatMode.OFF) themeState.accentColor else Color.White.copy(alpha = 0.78f), modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    // Right Column (0.54f): Rounded Stage Card with Lyrics | Queue Tabs & MV Badge (1:1 Android Tablet)
                    Column(
                        modifier =
                            Modifier
                                .weight(0.54f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(panelCorner))
                                .veloceSurface(shape = RoundedCornerShape(panelCorner), elevated = true, state = themeState)
                                .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(
                                Triple(1, stringResource(Res.string.veloce_tab_lyrics), VeloceDesktopIcons.Lyrics),
                                Triple(0, stringResource(Res.string.veloce_tab_queue), VeloceDesktopIcons.Queue),
                            ).forEach { (idx, label, icon) ->
                                val sel = stageTab == idx
                                Row(
                                    modifier =
                                        Modifier
                                            .weight(1f)
                                            .clip(CircleShape)
                                            .background(if (sel) themeState.accentColor.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.30f))
                                            .border(1.dp, if (sel) themeState.accentColor.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.12f), CircleShape)
                                            .clickable { stageTab = idx }
                                            .padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(icon, contentDescription = null, tint = if (sel) themeState.accentColor else Color.White.copy(alpha = 0.75f), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (sel) themeState.accentColor else Color.White.copy(alpha = 0.82f))
                                }
                            }
                        }

                        Box(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.06f)),
                        ) {
                            if (stageTab == 1) {
                                VeloceDesktopLyricsView(
                                    entries = LyricsState.currentLyricsEntries,
                                    isLoading = LyricsState.isLyricsLoading,
                                    positionMs = positionMs,
                                    isPlaying = isPlaying,
                                    themeState = themeState,
                                    onSeekTo = { PlayerState.seekToPosition(it) },
                                    modifier = Modifier.fillMaxSize(),
                                )
                                if (showVideo || LyricsState.mvLyricsRetimed) {
                                    Row(
                                        modifier =
                                            Modifier
                                                .align(Alignment.TopStart)
                                                .padding(12.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.45f))
                                                .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                                                .padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(VeloceDesktopIcons.Video, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(12.dp))
                                        Text("MV", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            } else {
                                LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    itemsIndexed(queue, key = { idx, item -> "fsq_${idx}_${item.id}" }) { idx, item ->
                                        val active = idx == currentIndex
                                        Row(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (active) themeState.accentColor.copy(alpha = 0.24f) else Color.Transparent)
                                                    .clickable { PlayerState.playTrack(item) }
                                                    .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            AsyncImage(model = item.displayThumbnailUrl, contentDescription = item.title, contentScale = ContentScale.Crop, modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(item.title, color = if (active) themeState.accentColor else Color.White, fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold, fontSize = 13.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(item.artists.joinToString(", ") { it.name }, color = Color.White.copy(alpha = 0.68f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Clean / Focus Mode ("Sade") — Centered Visual Stage
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    when {
                        showVideo ->
                            Box(modifier = Modifier.fillMaxWidth(0.68f).aspectRatio(16f / 9f).clip(RoundedCornerShape(cardCorner)).background(Color.Black)) {
                                VideoRenderer(Modifier.fillMaxSize(), ContentScale.Fit)
                            }
                        scene == VeloceFullscreenVisualScene.VINYL_TURNTABLE ->
                            VeloceDesktopVinylTurntable(
                                artworkUrl = song.displayThumbnailUrl,
                                title = song.title,
                                size = 340.dp,
                                isPlaying = isPlaying,
                                rotationAngle = spinAngle,
                                accentColor = themeState.accentColor,
                                currentPositionMs = positionMs,
                                durationMs = durationMs,
                                onPauseForScratch = { if (PlayerState.isPlaying) PlayerState.togglePlay() },
                                onResumeFromScratch = { if (!PlayerState.isPlaying) PlayerState.togglePlay() },
                                onScrubPosition = { PlayerState.seekToPosition(it) },
                            )
                        scene == VeloceFullscreenVisualScene.RETRO_CASSETTE ->
                            VeloceDesktopRetroCassette(
                                artworkUrl = song.displayThumbnailUrl,
                                title = song.title,
                                width = 420.dp,
                                height = 264.dp,
                                isPlaying = isPlaying,
                                rotationAngle = spinAngle,
                                accentColor = themeState.accentColor,
                            )
                        else ->
                            AsyncImage(
                                model = song.displayThumbnailUrl,
                                contentDescription = song.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(340.dp).shadow(28.dp, RoundedCornerShape(cardCorner)).clip(RoundedCornerShape(cardCorner)),
                            )
                    }
                    Spacer(Modifier.height(22.dp))
                    Text(song.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = Color.White)
                    Text(song.artists.joinToString(", ") { it.name }, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.72f))
                    Spacer(Modifier.height(16.dp))
                    VeloceDesktopSeekBar(
                        progress = progress,
                        accentColor = themeState.accentColor,
                        seekBarStyle = settings.veloceSeekBarStyle,
                        gradientMode = settings.veloceSeekBarGradientMode,
                        shimmerEnabled = settings.veloceSeekBarShimmer,
                        onSeek = { PlayerState.seekTo(it) },
                        modifier = Modifier.fillMaxWidth(0.56f),
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { PlayerState.skipPrevious() }) { Icon(VeloceDesktopIcons.SkipPrevious, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp)) }
                        Box(modifier = Modifier.size(58.dp).clip(CircleShape).background(Color.White).clickable { PlayerState.togglePlay() }, contentAlignment = Alignment.Center) {
                            Icon(if (isPlaying) VeloceDesktopIcons.Pause else VeloceDesktopIcons.Play, contentDescription = null, tint = Color(0xFF0A0D12), modifier = Modifier.size(28.dp))
                        }
                        IconButton(onClick = { PlayerState.skipNext() }) { Icon(VeloceDesktopIcons.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp)) }
                    }
                }
            }
        }
    }
}

private fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "$min:${sec.toString().padStart(2, '0')}"
}
