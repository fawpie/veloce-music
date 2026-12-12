@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.veloce

import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.metrolist.android.LocalMiniPlayerBottomInset
import com.metrolist.android.LocalPlaylistAdder
import com.metrolist.android.MainActivity
import com.metrolist.android.listentogether.AndroidListenTogetherManager
import com.metrolist.android.locale.AppLocale
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.ui.component.BottomSheetMenu
import com.metrolist.android.ui.component.LocalMenuState
import com.metrolist.android.ui.component.MenuState
import com.metrolist.shared.ui.mobile.rememberSongsPlaylistAdder
import com.metrolist.android.ui.screens.LoginScreen
import com.metrolist.android.ui.theme.MetrolistTheme
import com.metrolist.android.viewmodels.HomeViewModel
import com.metrolist.android.viewmodels.LibraryViewModel
import com.metrolist.android.viewmodels.PlaybackViewModel
import com.metrolist.android.viewmodels.SearchViewModel
import com.metrolist.shared.auth.AuthManager
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.veloce_collab_joined_msg
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.UserPlaylist
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.GlobalYouTube
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.state.UploadNotificationState
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.theme.VeloceBackdrop
import com.metrolist.shared.ui.theme.VeloceColorSource
import com.metrolist.shared.ui.theme.VeloceSurfaceStyle
import com.metrolist.shared.ui.theme.VeloceVideoColorScope
import com.metrolist.shared.ui.theme.ensureReadableAccent
import com.metrolist.shared.ui.theme.resolveVeloceThemeState
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

val LocalVeloceOpenSongMenu = compositionLocalOf<(SongItem) -> Unit> { {} }

sealed interface VeloceRoute {
    data class Album(val id: String) : VeloceRoute

    data class Artist(val id: String) : VeloceRoute

    data class Playlist(val id: String, val thumbnailHint: String? = null) : VeloceRoute

    data class Podcast(val podcastId: String, val titleHint: String? = null, val thumbnailHint: String? = null) : VeloceRoute

    data class AutoPlaylist(val type: String) : VeloceRoute

    data class SettingsPage(val subPage: VeloceSettingsSubPage = VeloceSettingsSubPage.MAIN) : VeloceRoute

    data class SongFeed(val title: String, val songs: List<SongItem>) : VeloceRoute

    data object GenreGlobe : VeloceRoute

    data object ListenTogether : VeloceRoute

    data object Stats : VeloceRoute

    data object Login : VeloceRoute
}

@UnstableApi
@Composable
fun VeloceApp(
    @Suppress("UNUSED_PARAMETER") navigationSaveKey: String,
    @Suppress("UNUSED_PARAMETER") incomingIntent: Intent?,
    @Suppress("UNUSED_PARAMETER") incomingPlaybackSong: Deferred<SongItem>?,
    @Suppress("UNUSED_PARAMETER") onExitApp: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onIncomingIntentConsumed: (Intent) -> Unit,
) {
    val context = LocalContext.current
    val authManager = remember { AuthManager() }
    val database: MusicDatabase = koinInject()

    Settings.shared.systemInDarkTheme = isSystemInDarkTheme()
    val darkTheme = Settings.shared.getCurrentThemeIsDark()
    val pureBlack = Settings.shared.isPureBlackTheme(darkTheme)

    LaunchedEffect(authManager) {
        authManager.restorePersistedSession()
        authManager.restoreSession()
    }

    LaunchedEffect(Unit) {
        if (!Settings.shared.veloceOnboardingCompleted) {
            Settings.shared.veloceSurfaceStyle =
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                    VeloceSurfaceStyle.FROSTED_GLASS
                } else {
                    VeloceSurfaceStyle.LIQUID_GLASS
                }
        } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU &&
            Settings.shared.veloceSurfaceStyle == VeloceSurfaceStyle.REAL_LIQUID_GLASS
        ) {
            Settings.shared.veloceSurfaceStyle = VeloceSurfaceStyle.LIQUID_GLASS
        }
        withContext(Dispatchers.IO) {
            runCatching { UploadNotificationState.refreshOnAppOpen(GlobalYouTubeRepository.instance) }
        }
    }

    val systemJvmLocale = AppLocale.systemLocale(context)
    GlobalYouTube.applyContentRegion(
        contentCountry = Settings.shared.contentCountry,
        contentLanguage = Settings.shared.contentLanguage,
        systemCountry = systemJvmLocale.country,
        systemLanguage = systemJvmLocale.toLanguageTag(),
    )

    val playbackViewModel: PlaybackViewModel = koinViewModel()
    val homeViewModel: HomeViewModel = koinViewModel()
    val searchViewModel: SearchViewModel = koinViewModel()
    val libraryViewModel: LibraryViewModel = koinViewModel()

    DisposableEffect(libraryViewModel) {
        libraryViewModel.shared.setActive(true)
        onDispose { libraryViewModel.shared.setActive(false) }
    }

    LaunchedEffect(
        Settings.shared.dataSyncId,
        Settings.shared.accountEmail,
        Settings.shared.innerTubeAuthUser,
        Settings.shared.innerTubeCookie,
    ) {
        libraryViewModel.shared.refresh(force = true)
    }

    val playerConnection = playbackViewModel.playerConnection
    val listenTogetherManager =
        remember(playerConnection) {
            AndroidListenTogetherManager.initialize(context, playerConnection)
        }
    val jamRoomState by listenTogetherManager.roomState.collectAsState()
    val jamIsInRoom by listenTogetherManager.isInRoom.collectAsState()
    val jamParticipantCount = if (jamIsInRoom) jamRoomState?.users?.size ?: 0 else 0
    val currentSong by playerConnection.currentSong.collectAsState(initial = null)
    val isPlaying by playerConnection.isPlaying.collectAsState()
    val progress by playerConnection.progress.collectAsState()
    val artworkSeedColor by playbackViewModel.seedColor.collectAsState()
    val artworkPalette by playbackViewModel.artworkPalette.collectAsState()
    val liveVideoSnapshot by VeloceLiveVideoColorStore.snapshot.collectAsState()
    val liveVideoSongId by VeloceLiveVideoColorStore.songId.collectAsState()

    val baseThemeState =
        resolveVeloceThemeState(
            settings = Settings.shared,
            isDark = darkTheme,
            pureBlack = pureBlack,
            artworkSeedColor = artworkSeedColor,
            artworkPalette = artworkPalette,
            artworkUrl = currentSong?.thumbnail,
        )
    val batterySaver = Settings.shared.veloceBatterySaverEnabled
    val useLiveVideoColors =
        !batterySaver &&
            Settings.shared.veloceVideoColorAutoEnabled &&
            baseThemeState.colorSource == VeloceColorSource.ALBUM_ART_AUTO &&
            liveVideoSongId == currentSong?.id &&
            liveVideoSnapshot.palette.isNotEmpty()
    val animatedLiveAccent by animateColorAsState(
        targetValue =
            if (useLiveVideoColors) {
                ensureReadableAccent(liveVideoSnapshot.accent ?: baseThemeState.accentColor, isDark = darkTheme)
            } else {
                baseThemeState.accentColor
            },
        animationSpec = tween(durationMillis = 700),
        label = "appVideoAccent",
    )
    val fixedLivePalette =
        List(6) { idx ->
            val targetColor =
                if (useLiveVideoColors) {
                    liveVideoSnapshot.palette.getOrNull(idx)
                        ?: liveVideoSnapshot.palette.lastOrNull()
                        ?: baseThemeState.accentColor
                } else {
                    baseThemeState.paletteColors.getOrElse(idx) { baseThemeState.accentColor }
                }
            val slot by animateColorAsState(
                targetValue = targetColor,
                animationSpec = tween(durationMillis = 700),
                label = "appVideoSlot_$idx",
            )
            slot
        }
    val veloceThemeState =
        if (useLiveVideoColors) {
            if (Settings.shared.veloceVideoColorScope == VeloceVideoColorScope.FULL_PLAYER) {
                baseThemeState.copy(
                    accentColor = animatedLiveAccent,
                    paletteColors = fixedLivePalette,
                )
            } else {
                baseThemeState.copy(paletteColors = fixedLivePalette)
            }
        } else {
            baseThemeState
        }

    VeloceAudioVisualizerEffect(
        audioSessionId = playerConnection.audioSessionId,
        isPlaying = isPlaying,
        enabled =
            !batterySaver &&
                veloceThemeState.autoThemeStyle == com.metrolist.shared.ui.theme.VeloceAutoThemeStyle.FIREFLY &&
                veloceThemeState.fireflyAudioReactive,
    )

    var selectedTab by rememberSaveable { mutableStateOf(VeloceTab.HOME) }
    val searchKeyboardEvents = remember { MutableSharedFlow<Unit>(extraBufferCapacity = 1) }
    var activeMenuSong by remember { mutableStateOf<SongItem?>(null) }
    val backStack = remember { mutableStateListOf<VeloceRoute>() }
    var isPlayerExpanded by rememberSaveable { mutableStateOf(false) }
    var pendingJamJoinCode by remember { mutableStateOf<String?>(null) }
    val collabJoinedToast = stringResource(Res.string.veloce_collab_joined_msg)

    LaunchedEffect(incomingIntent) {
        val intent = incomingIntent ?: return@LaunchedEffect
        val dataUri = intent.data
        val uriString = dataUri?.toString().orEmpty()
        when {
            intent.action == MainActivity.ACTION_LISTEN_TOGETHER -> {
                pendingJamJoinCode = dataUri?.getQueryParameter("code")
                backStack.add(VeloceRoute.ListenTogether)
                onIncomingIntentConsumed(intent)
            }
            uriString.contains("list=") && uriString.contains("jct=") -> {
                val res = VelocePlaylistCollaborationStore.joinCollaborativePlaylist(context, uriString)
                res.onSuccess { joinedId ->
                    Toast.makeText(context, collabJoinedToast, Toast.LENGTH_SHORT).show()
                    libraryViewModel.shared.refresh(force = true)
                    backStack.add(VeloceRoute.Playlist(joinedId))
                }
                onIncomingIntentConsumed(intent)
            }
            dataUri != null && (uriString.contains("list=") || uriString.contains("/playlist")) -> {
                val listId = dataUri.getQueryParameter("list")?.removePrefix("VL")?.trim()
                if (!listId.isNullOrBlank()) {
                    backStack.add(VeloceRoute.Playlist(listId))
                    onIncomingIntentConsumed(intent)
                }
            }
        }
    }

    val topRoute = backStack.lastOrNull()
    LaunchedEffect(topRoute) {
        when (topRoute) {
            is VeloceRoute.Album -> VeloceLibraryUsageStore.recordOpen(context, topRoute.id)
            is VeloceRoute.Artist -> VeloceLibraryUsageStore.recordOpen(context, topRoute.id)
            is VeloceRoute.Playlist -> VeloceLibraryUsageStore.recordOpen(context, topRoute.id)
            else -> Unit
        }
    }
    val showBottomBar = topRoute == null
    val miniPlayerInset =
        when {
            currentSong != null && showBottomBar -> 136.dp
            currentSong != null -> 76.dp
            showBottomBar -> 68.dp
            else -> 16.dp
        }

    var pendingAddSongs by remember { mutableStateOf<List<SongItem>?>(null) }
    val addToPlaylist: (List<SongItem>) -> Unit = { songs -> pendingAddSongs = songs }
    val menuState = remember { MenuState() }

    if (backStack.isNotEmpty() && !isPlayerExpanded) {
        BackHandler {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    val homeState by homeViewModel.shared.uiState.collectAsState()
    val libraryState by libraryViewModel.shared.uiState.collectAsState()
    val pinnedPlaylists =
        remember(libraryState.items, homeState.userPlaylists, Settings.shared.velocePinnedPlaylistIds) {
            val fromLib =
                libraryState.items
                    .filterIsInstance<PlaylistItem>()
                    .map { pl ->
                        UserPlaylist(
                            id = pl.id,
                            name = pl.title,
                            thumbnailUrl = pl.thumbnail,
                            songCount = null,
                            author = pl.author,
                        )
                    }
            val allPls =
                (homeState.userPlaylists + fromLib)
                    .filterNot { pl ->
                        val clean = pl.id.removePrefix("VL")
                        pl.isAutoPlaylist ||
                            clean.equals("LM", ignoreCase = true) ||
                            pl.id.equals("liked", ignoreCase = true) ||
                            pl.name.equals("Liked music", ignoreCase = true) ||
                            pl.name.equals("Liked songs", ignoreCase = true) ||
                            pl.name.equals("Beğenilen şarkılar", ignoreCase = true) ||
                            pl.name.equals("Beğendiğim müzikler", ignoreCase = true)
                    }.distinctBy { it.id.removePrefix("VL") }
            val pinned = allPls.filter { Settings.shared.isVelocePlaylistPinned(it.id) }
            if (pinned.isNotEmpty()) pinned else allPls.take(6)
        }

    var tabletSidebarCollapsed by remember { mutableStateOf(Settings.shared.veloceTabletSidebarCollapsed) }
    var tabletRightPaneOpen by remember { mutableStateOf(Settings.shared.veloceTabletRightPaneOpen) }

    MetrolistTheme(
        darkTheme = darkTheme,
        pureBlack = pureBlack,
        dynamicColor = false,
        veloceThemeState = veloceThemeState,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val layoutSpec = rememberVeloceLayoutSpec(maxWidth = maxWidth, maxHeight = maxHeight)
            val effectiveBottomInset =
                when {
                    layoutSpec.isTablet -> 16.dp
                    layoutSpec.isPhoneLandscape -> if (currentSong != null) 78.dp else 16.dp
                    else -> miniPlayerInset
                }

        CompositionLocalProvider(
            LocalIsTv provides false,
            LocalVeloceLayoutSpec provides layoutSpec,
            LocalPlayerConnection provides playerConnection,
            LocalMiniPlayerBottomInset provides effectiveBottomInset,
            LocalPlaylistAdder provides addToPlaylist,
            LocalMenuState provides menuState,
            LocalContentColor provides MaterialTheme.colorScheme.onBackground,
            LocalVeloceOpenSongMenu provides { song -> activeMenuSong = song },
        ) {
            val density = LocalDensity.current
            val isImeVisible = WindowInsets.ime.getBottom(density) > 0
            var miniPlayerRect by remember { mutableStateOf(Rect.Zero) }
            var bottomBarRect by remember { mutableStateOf(Rect.Zero) }
            var tabletSidebarRect by remember { mutableStateOf(Rect.Zero) }
            var tabletBottomBarRect by remember { mutableStateOf(Rect.Zero) }
            var tabletRightPaneRect by remember { mutableStateOf(Rect.Zero) }
            val showBottomChrome =
                !layoutSpec.isTablet &&
                    !isPlayerExpanded &&
                    topRoute !is VeloceRoute.SettingsPage &&
                    topRoute !is VeloceRoute.Login
            val isRealLiquidStyle =
                !batterySaver &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    veloceThemeState.surfaceStyle == VeloceSurfaceStyle.REAL_LIQUID_GLASS
            val realLiquidEnabled = isRealLiquidStyle && !layoutSpec.isTablet && showBottomChrome
            val tabletRealLiquidEnabled = isRealLiquidStyle && layoutSpec.isTablet && !isPlayerExpanded
            val glassBlurPx = with(density) { veloceThemeState.blurRadiusDp.dp.toPx() }
            val miniRadiusPx = with(density) { 12.dp.toPx() }
            val barRadiusPx = with(density) { if (veloceThemeState.navBarStyle == com.metrolist.shared.ui.theme.VeloceNavBarStyle.FLOATING) 26.dp.toPx() else 0f }
            val tabletPanelRadiusPx = with(density) { veloceThemeState.cornerStyle.panelDp.dp.toPx() }
            val tabletBottomRadiusPx = with(density) { 20.dp.toPx() }

            val activeContent: @Composable () -> Unit = {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (topRoute) {
                        is VeloceRoute.Album -> {
                            VeloceAlbumScreen(
                                albumId = topRoute.id,
                                themeState = veloceThemeState,
                                onBackClick = { backStack.removeAt(backStack.lastIndex) },
                                onArtistClick = { artistId -> backStack.add(VeloceRoute.Artist(artistId)) },
                            )
                        }

                        is VeloceRoute.Artist -> {
                            VeloceArtistScreen(
                                artistId = topRoute.id,
                                themeState = veloceThemeState,
                                onBackClick = { backStack.removeAt(backStack.lastIndex) },
                                onNavigateToAlbum = { albumId, _ -> backStack.add(VeloceRoute.Album(albumId)) },
                                onNavigateToPlaylist = { pid, thumb -> backStack.add(VeloceRoute.Playlist(pid, thumb)) },
                                onNavigateToArtist = { aid -> backStack.add(VeloceRoute.Artist(aid)) },
                            )
                        }

                        is VeloceRoute.Playlist -> {
                            VelocePlaylistScreen(
                                playlistId = topRoute.id,
                                thumbnailHint = topRoute.thumbnailHint,
                                themeState = veloceThemeState,
                                onBackClick = { backStack.removeAt(backStack.lastIndex) },
                                onArtistClick = { artistId -> backStack.add(VeloceRoute.Artist(artistId)) },
                            )
                        }

                        is VeloceRoute.Podcast -> {
                            VelocePodcastScreen(
                                podcastId = topRoute.podcastId,
                                titleHint = topRoute.titleHint,
                                thumbnailHint = topRoute.thumbnailHint,
                                themeState = veloceThemeState,
                                onBackClick = { backStack.removeAt(backStack.lastIndex) },
                            )
                        }

                        is VeloceRoute.AutoPlaylist -> {
                            VeloceLikedSongsScreen(
                                themeState = veloceThemeState,
                                onBackClick = { backStack.removeAt(backStack.lastIndex) },
                            )
                        }

                        is VeloceRoute.SettingsPage -> {
                            VeloceSettingsScreen(
                                initialSubPage = topRoute.subPage,
                                onBack = { backStack.removeAt(backStack.lastIndex) },
                                onOpenLogin = { backStack.add(VeloceRoute.Login) },
                            )
                        }

                        is VeloceRoute.SongFeed -> {
                            VeloceSongFeedScreen(
                                title = topRoute.title,
                                songs = topRoute.songs,
                                themeState = veloceThemeState,
                                onBackClick = { backStack.removeAt(backStack.lastIndex) },
                            )
                        }

                        VeloceRoute.GenreGlobe -> {
                            VeloceGenreGlobeScreen(
                                onBackClick = { backStack.removeAt(backStack.lastIndex) },
                            )
                        }

                        VeloceRoute.ListenTogether -> {
                            VeloceListenTogetherScreen(
                                onBackClick = {
                                    pendingJamJoinCode = null
                                    backStack.removeAt(backStack.lastIndex)
                                },
                                initialJoinCode = pendingJamJoinCode,
                            )
                        }

                        VeloceRoute.Stats -> {
                            VeloceStatsScreen(
                                onBackClick = { backStack.removeAt(backStack.lastIndex) },
                                onOpenArtist = { aid -> backStack.add(VeloceRoute.Artist(aid)) },
                                onOpenSettings = { backStack.add(VeloceRoute.SettingsPage(VeloceSettingsSubPage.STORAGE_ABOUT)) },
                            )
                        }

                        VeloceRoute.Login -> {
                            LoginScreen(
                                onNavigateBack = { backStack.removeAt(backStack.lastIndex) },
                                onNavigateToTokenLogin = { },
                            )
                        }

                        null -> {
                            when (selectedTab) {
                                VeloceTab.HOME -> {
                                    VeloceHomeScreen(
                                        homeViewModel = homeViewModel,
                                        bottomPadding = effectiveBottomInset,
                                        onOpenAlbum = { id -> backStack.add(VeloceRoute.Album(id)) },
                                        onOpenArtist = { id -> backStack.add(VeloceRoute.Artist(id)) },
                                        onOpenPlaylist = { id, thumb -> backStack.add(VeloceRoute.Playlist(id, thumb)) },
                                        onOpenPodcast = { id, title, thumb -> backStack.add(VeloceRoute.Podcast(id, title, thumb)) },
                                        onOpenSongFeed = { title, songs, _ -> backStack.add(VeloceRoute.SongFeed(title, songs)) },
                                        onOpenSettings = { backStack.add(VeloceRoute.SettingsPage()) },
                                        onOpenAccount = {
                                            if (Settings.shared.innerTubeCookie.isBlank()) {
                                                backStack.add(VeloceRoute.Login)
                                            } else {
                                                backStack.add(VeloceRoute.SettingsPage())
                                            }
                                        },
                                    )
                                }

                                VeloceTab.SEARCH -> {
                                    VeloceSearchScreen(
                                        searchViewModel = searchViewModel,
                                        homeViewModel = homeViewModel,
                                        bottomPadding = effectiveBottomInset,
                                        keyboardEvents = searchKeyboardEvents,
                                        onOpenAlbum = { id -> backStack.add(VeloceRoute.Album(id)) },
                                        onOpenArtist = { id -> backStack.add(VeloceRoute.Artist(id)) },
                                        onOpenPlaylist = { id, thumb -> backStack.add(VeloceRoute.Playlist(id, thumb)) },
                                        onOpenPodcast = { id, title, thumb -> backStack.add(VeloceRoute.Podcast(id, title, thumb)) },
                                        onOpenGenreGlobe = { backStack.add(VeloceRoute.GenreGlobe) },
                                    )
                                }

                                VeloceTab.LIBRARY -> {
                                    VeloceLibraryScreen(
                                        libraryViewModel = libraryViewModel,
                                        bottomPadding = effectiveBottomInset,
                                        onOpenAlbum = { id -> backStack.add(VeloceRoute.Album(id)) },
                                        onOpenArtist = { id -> backStack.add(VeloceRoute.Artist(id)) },
                                        onOpenPlaylist = { id, thumb -> backStack.add(VeloceRoute.Playlist(id, thumb)) },
                                        onOpenPodcast = { id, title, thumb -> backStack.add(VeloceRoute.Podcast(id, title, thumb)) },
                                        onOpenLikedSongs = { backStack.add(VeloceRoute.AutoPlaylist("liked")) },
                                        onOpenLogin = { backStack.add(VeloceRoute.Login) },
                                        onOpenStats = { backStack.add(VeloceRoute.Stats) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .veloceLiquidGlassBackdrop(
                                rect0 = if (currentSong != null && showBottomChrome) miniPlayerRect else Rect.Zero,
                                radius0Px = miniRadiusPx,
                                rect1 = if (showBottomBar && showBottomChrome && !layoutSpec.isPhoneLandscape) bottomBarRect else Rect.Zero,
                                radius1Px = barRadiusPx,
                                blurRadiusPx = glassBlurPx,
                                refractionStrength = veloceThemeState.glassRefraction,
                                enabled = realLiquidEnabled,
                            ),
                ) {
                    val showRightPaneAllowed =
                        layoutSpec.isTablet &&
                            layoutSpec.isTabletLandscape &&
                            currentSong != null &&
                            topRoute !is VeloceRoute.SettingsPage &&
                            topRoute !is VeloceRoute.Login &&
                            topRoute !is VeloceRoute.GenreGlobe

                    VeloceBackdrop(
                        artworkUrl = currentSong?.thumbnail,
                        isPlaying = isPlaying,
                        state = veloceThemeState,
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .veloceLiquidGlassBackdrop(
                                    rect0 = if (topRoute !is VeloceRoute.Login) tabletSidebarRect else Rect.Zero,
                                    radius0Px = tabletPanelRadiusPx,
                                    rect1 = if (currentSong != null && topRoute !is VeloceRoute.Login && !isImeVisible) tabletBottomBarRect else Rect.Zero,
                                    radius1Px = tabletBottomRadiusPx,
                                    rect2 = if (showRightPaneAllowed && tabletRightPaneOpen) tabletRightPaneRect else Rect.Zero,
                                    radius2Px = tabletPanelRadiusPx,
                                    blurRadiusPx = glassBlurPx,
                                    refractionStrength = veloceThemeState.glassRefraction,
                                    enabled = tabletRealLiquidEnabled,
                                ),
                    )

                    when {
                        layoutSpec.isTablet -> {
                            // Dedicated Multi-Pane Tablet Shell (Sidebar + Active Content + Toggleable Right Vertical Stage + Bottom Seek Dock)
                            Column(modifier = Modifier.fillMaxSize()) {
                                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    if (topRoute !is VeloceRoute.Login) {
                                        VeloceTabletSidebar(
                                            selectedTab = selectedTab,
                                            topRoute = topRoute,
                                            collapsed = tabletSidebarCollapsed,
                                            allowExpandToggle = layoutSpec.useExpandedSidebar,
                                            pinnedPlaylists = pinnedPlaylists,
                                            jamParticipantCount = jamParticipantCount,
                                            onToggleCollapse = {
                                                tabletSidebarCollapsed = !tabletSidebarCollapsed
                                                Settings.shared.veloceTabletSidebarCollapsed = tabletSidebarCollapsed
                                            },
                                            onSelectTab = { tab ->
                                                selectedTab = tab
                                                backStack.clear()
                                            },
                                            onRetapCurrentTab = { tab ->
                                                if (tab == VeloceTab.SEARCH && Settings.shared.effectiveSearchRetapOpenKeyboard(true)) {
                                                    searchKeyboardEvents.tryEmit(Unit)
                                                }
                                            },
                                            onOpenGenreGlobe = {
                                                backStack.clear()
                                                backStack.add(VeloceRoute.GenreGlobe)
                                            },
                                            onOpenListenTogether = {
                                                backStack.clear()
                                                backStack.add(VeloceRoute.ListenTogether)
                                            },
                                            onOpenStats = {
                                                backStack.clear()
                                                backStack.add(VeloceRoute.Stats)
                                            },
                                            onOpenSettings = {
                                                backStack.clear()
                                                backStack.add(VeloceRoute.SettingsPage())
                                            },
                                            onOpenLikedSongs = {
                                                backStack.clear()
                                                backStack.add(VeloceRoute.AutoPlaylist("liked"))
                                            },
                                            onOpenPlaylist = { pid, thumb ->
                                                backStack.clear()
                                                backStack.add(VeloceRoute.Playlist(pid, thumb))
                                            },
                                            onGlassBoundsChanged = { tabletSidebarRect = it },
                                        )
                                    }
                                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                        activeContent()
                                    }
                                    if (showRightPaneAllowed && !tabletRightPaneOpen) {
                                        VeloceTabletRightPaneEdgeHandle(
                                            onOpen = {
                                                tabletRightPaneOpen = true
                                                Settings.shared.veloceTabletRightPaneOpen = true
                                            },
                                        )
                                    }
                                    AnimatedVisibility(
                                        visible = showRightPaneAllowed && tabletRightPaneOpen,
                                        enter = expandHorizontally() + fadeIn(tween(180)),
                                        exit = shrinkHorizontally() + fadeOut(tween(160)),
                                    ) {
                                        val activeSong = currentSong
                                        if (activeSong != null) {
                                            VeloceTabletRightNowPlayingPane(
                                                playerConnection = playerConnection,
                                                song = activeSong,
                                                isPlaying = isPlaying,
                                                allowInlineVideo = !isPlayerExpanded,
                                                onExpandPlayer = { isPlayerExpanded = true },
                                                onClose = {
                                                    tabletRightPaneOpen = false
                                                    Settings.shared.veloceTabletRightPaneOpen = false
                                                },
                                                onOpenArtist = { id -> backStack.add(VeloceRoute.Artist(id)) },
                                                onGlassBoundsChanged = { tabletRightPaneRect = it },
                                            )
                                        }
                                    }
                                }

                                val activeSong = currentSong
                                if (activeSong != null && topRoute !is VeloceRoute.Login && !isImeVisible) {
                                    VeloceTabletBottomPlayerBar(
                                        playerConnection = playerConnection,
                                        song = activeSong,
                                        isPlaying = isPlaying,
                                        rightPaneOpen = tabletRightPaneOpen,
                                        showRightPaneToggle = showRightPaneAllowed,
                                        onToggleRightPane = {
                                            tabletRightPaneOpen = !tabletRightPaneOpen
                                            Settings.shared.veloceTabletRightPaneOpen = tabletRightPaneOpen
                                        },
                                        onExpandPlayer = { isPlayerExpanded = true },
                                        onOpenArtist = { id -> backStack.add(VeloceRoute.Artist(id)) },
                                        onGlassBoundsChanged = { tabletBottomBarRect = it },
                                    )
                                }
                            }
                        }

                        layoutSpec.isPhoneLandscape -> {
                            // Phone Landscape: Slim left Navigation Rail + full-height content + single sleek MiniPlayer
                            Row(modifier = Modifier.fillMaxSize()) {
                                if (topRoute !is VeloceRoute.Login && topRoute !is VeloceRoute.SettingsPage) {
                                    VelocePhoneLandscapeRail(
                                        selectedTab = selectedTab,
                                        isAtRoot = topRoute == null,
                                        onSelectTab = { tab ->
                                            selectedTab = tab
                                            backStack.clear()
                                        },
                                        onRetapCurrentTab = { tab ->
                                            if (tab == VeloceTab.SEARCH && Settings.shared.effectiveSearchRetapOpenKeyboard(false)) {
                                                searchKeyboardEvents.tryEmit(Unit)
                                            }
                                        },
                                        onOpenSettings = { backStack.add(VeloceRoute.SettingsPage()) },
                                    )
                                }
                                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                    activeContent()
                                }
                            }
                        }

                        else -> {
                            // Phone Portrait: Original Veloce layout preserved 100%
                            activeContent()
                        }
                    }
                }

                // Bottom Chrome for Phones (Phone Portrait: BottomBar + MiniPlayer; Phone Landscape: MiniPlayer only beside Rail)
                if (showBottomChrome) {
                    if (showBottomBar && !layoutSpec.isPhoneLandscape) {
                        Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                            VeloceBottomBar(
                                selectedTab = selectedTab,
                                onSelectTab = { tab, _ ->
                                    selectedTab = tab
                                    backStack.clear()
                                },
                                onRetapCurrentTab = { tab ->
                                    if (tab == VeloceTab.SEARCH && Settings.shared.effectiveSearchRetapOpenKeyboard(false)) {
                                        searchKeyboardEvents.tryEmit(Unit)
                                    }
                                },
                                onGlassBoundsChanged = { bottomBarRect = it },
                            )
                        }
                    }

                    val activeSong = currentSong
                    if (activeSong != null) {
                        val miniBottomGap =
                            when {
                                isImeVisible -> 8.dp
                                layoutSpec.isPhoneLandscape -> 8.dp
                                showBottomBar && veloceThemeState.navBarStyle == com.metrolist.shared.ui.theme.VeloceNavBarStyle.FLOATING -> 82.dp
                                showBottomBar -> 70.dp
                                else -> 12.dp
                            }
                        Box(
                            modifier =
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(start = if (layoutSpec.isPhoneLandscape) 74.dp else 0.dp)
                                    .then(if (isImeVisible) Modifier.imePadding() else Modifier.navigationBarsPadding()),
                        ) {
                            VeloceMiniPlayer(
                                song = activeSong,
                                isPlaying = isPlaying,
                                progress = progress,
                                coverSeedColor = artworkSeedColor,
                                onTogglePlayPause = { playerConnection.togglePlayPause() },
                                onSkipNext = { playerConnection.skipToNext() },
                                onSkipPrevious = { playerConnection.skipToPrevious() },
                                onExpand = { isPlayerExpanded = true },
                                onGlassBoundsChanged = { miniPlayerRect = it },
                                onDismiss = { playerConnection.stop() },
                                modifier = Modifier.padding(bottom = miniBottomGap),
                            )
                        }
                    }
                }

                // Fullscreen Player Overlay
                AnimatedVisibility(
                    visible = isPlayerExpanded && currentSong != null,
                    enter = slideInVertically(initialOffsetY = { it }),
                    exit = slideOutVertically(targetOffsetY = { it }),
                ) {
                    val activeSong = currentSong
                    if (activeSong != null) {
                        VelocePlayerScreen(
                            playerConnection = playerConnection,
                            song = activeSong,
                            isPlaying = isPlaying,
                            coverSeedColor = artworkSeedColor,
                            artworkPalette = artworkPalette,
                            jamParticipantCount = jamParticipantCount,
                            onCollapse = {
                                isPlayerExpanded = false
                                val rightPaneHandlesVideo =
                                    layoutSpec.isTablet && layoutSpec.isTabletLandscape && tabletRightPaneOpen
                                if (!Settings.shared.veloceVideoKeepInMiniPlayer && !rightPaneHandlesVideo) {
                                    playerConnection.setVideoMode(false)
                                }
                            },
                            onOpenArtist = { id -> backStack.add(VeloceRoute.Artist(id)) },
                            onOpenQualityGuard = {
                                isPlayerExpanded = false
                                if (!Settings.shared.veloceVideoKeepInMiniPlayer) {
                                    playerConnection.setVideoMode(false)
                                }
                                backStack.add(VeloceRoute.SettingsPage(VeloceSettingsSubPage.QUALITY_GUARD))
                            },
                            onOpenListenTogether = {
                                isPlayerExpanded = false
                                val rightPaneHandlesVideo =
                                    layoutSpec.isTablet && layoutSpec.isTabletLandscape && tabletRightPaneOpen
                                if (!Settings.shared.veloceVideoKeepInMiniPlayer && !rightPaneHandlesVideo) {
                                    playerConnection.setVideoMode(false)
                                }
                                backStack.add(VeloceRoute.ListenTogether)
                            },
                        )
                    }
                }

                BottomSheetMenu(state = menuState)

                activeMenuSong?.let { menuSong ->
                    VeloceSongMenuSheet(
                        song = menuSong,
                        isFromPlayer = false,
                        onDismiss = { activeMenuSong = null },
                        onOpenArtist = { id -> backStack.add(VeloceRoute.Artist(id)) },
                        onOpenAlbum = { id -> backStack.add(VeloceRoute.Album(id)) },
                    )
                }

                pendingAddSongs?.let { addSongs ->
                    VeloceAddToPlaylistSheet(
                        songs = addSongs,
                        onDismiss = { pendingAddSongs = null },
                    )
                }

                if (!Settings.shared.veloceOnboardingCompleted && topRoute !is VeloceRoute.Login) {
                    VeloceOnboardingScreen(
                        onFinished = { Settings.shared.veloceOnboardingCompleted = true },
                        onOpenLogin = { backStack.add(VeloceRoute.Login) },
                    )
                }
            }
        }
        }
    }
}
