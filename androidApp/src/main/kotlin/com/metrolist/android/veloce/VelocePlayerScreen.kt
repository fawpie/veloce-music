@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.metrolist.android.veloce

import android.view.TextureView
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.media3.common.Player
import coil3.compose.AsyncImage
import com.metrolist.android.LocalPlaylistAdder
import com.metrolist.android.extensions.findActivity
import com.metrolist.android.locale.AppLocale
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.playback.PlayerConnection
import com.metrolist.shared.api.lyrics.LyricsClient
import com.metrolist.shared.api.lyrics.MusicVideoLyricsRetimer
import com.metrolist.shared.api.musicvideo.CounterpartPositionMap
import com.metrolist.shared.api.musicvideo.MusicVideoResolver
import com.metrolist.shared.api.musicvideo.MusicVideoResult
import com.metrolist.shared.repository.LyricsRepository
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.veloce_blocked_count_badge
import com.metrolist.shared.generated.resources.veloce_comments_empty
import com.metrolist.shared.generated.resources.veloce_comments_title
import com.metrolist.shared.generated.resources.veloce_exit_driving_mode
import com.metrolist.shared.generated.resources.veloce_fs_enter
import com.metrolist.shared.generated.resources.veloce_no_lyrics
import com.metrolist.shared.generated.resources.veloce_queue_tracks_count
import com.metrolist.shared.generated.resources.veloce_save_queue_playlist
import com.metrolist.shared.generated.resources.veloce_share_lyric_card
import com.metrolist.shared.generated.resources.veloce_tab_lyrics
import com.metrolist.shared.generated.resources.veloce_tab_queue
import com.metrolist.shared.generated.resources.veloce_translate_lyrics
import com.metrolist.shared.generated.resources.veloce_translation_failed
import com.metrolist.shared.generated.resources.veloce_video_no_more_clips
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.model.isVideoSong
import com.metrolist.shared.playback.QualityGuard
import com.metrolist.shared.ui.theme.VeloceBackdrop
import com.metrolist.shared.ui.theme.VeloceColorSource
import com.metrolist.shared.ui.theme.VeloceFullscreenLyricsAlign
import com.metrolist.shared.ui.theme.VeloceFullscreenPreset
import com.metrolist.shared.ui.theme.VeloceFullscreenTextAnim
import com.metrolist.shared.ui.theme.VeloceVideoColorScope
import com.metrolist.shared.ui.theme.ensureReadableAccent
import com.metrolist.shared.ui.theme.pickAlbumSeekThumbColor
import com.metrolist.shared.ui.theme.resolveVelocePlayerThemeState
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.components.isLikedAsState
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.VelocePlayerLikeStyle
import com.metrolist.shared.ui.theme.VelocePlayerSwipeUpAction
import com.metrolist.shared.ui.theme.VeloceSeekBarGradientMode
import com.metrolist.shared.ui.theme.VeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import org.json.JSONArray
import org.koin.compose.koinInject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

private enum class VelocePlayerPane {
    MAIN,
    QUEUE,
    LYRICS,
}

@Composable
fun VelocePlayerScreen(
    playerConnection: PlayerConnection,
    song: SongItem,
    isPlaying: Boolean,
    coverSeedColor: Color?,
    artworkPalette: List<Color> = emptyList(),
    jamParticipantCount: Int = 0,
    onCollapse: () -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenQualityGuard: () -> Unit,
    onOpenListenTogether: () -> Unit = {},
) {
    val themeState = LocalVeloceThemeState.current
    val layoutSpec = LocalVeloceLayoutSpec.current
    val settings = Settings.shared
    val currentPosition by playerConnection.currentPosition.collectAsState()
    val duration by playerConnection.duration.collectAsState()
    val repeatMode by playerConnection.repeatMode.collectAsState()
    val shuffleEnabled by playerConnection.shuffleModeEnabled.collectAsState()
    val queue by playerConnection.queueSongs.collectAsState()
    val currentIndex by playerConnection.currentMediaItemIndex.collectAsState()
    val queueTitle by playerConnection.queueTitle.collectAsState()
    val queueChips by playerConnection.queueChips.collectAsState()
    val blockedLog by QualityGuard.blockedLog.collectAsState()
    val sleepState by playerConnection.sleepTimerState.collectAsState()
    val addToPlaylist = LocalPlaylistAdder.current
    val openSongMenu = LocalVeloceOpenSongMenu.current
    val liked = SongLikeState.isLikedAsState(song.id)

    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lyricsClient: LyricsClient = koinInject()
    val lyricsRepository: LyricsRepository = koinInject()
    val musicVideoResolver: MusicVideoResolver = koinInject()
    val isVideoModeActive by playerConnection.isVideoModeActive.collectAsState()
    val isVideoModeResolving by playerConnection.isVideoModeResolving.collectAsState()
    var hasMusicVideo by remember(song.id) { mutableStateOf(song.isVideoSong) }
    var userWantsVideoMode by remember { mutableStateOf(playerConnection.isVideoModeActive.value || playerConnection.isVideoModeResolving.value) }
    var consecutiveVideoSkips by remember { mutableIntStateOf(0) }
    var isFullscreenLyrics by remember { mutableStateOf(false) }
    var showCoverFullscreenOverlay by remember { mutableStateOf(false) }
    var videoTextureView by remember { mutableStateOf<TextureView?>(null) }
    var videoAspectRatio by remember(song.id) { mutableFloatStateOf(16f / 9f) }
    val noMoreClipsText = stringResource(Res.string.veloce_video_no_more_clips)

    var activePane by remember { mutableStateOf(VelocePlayerPane.MAIN) }
    var lastOpenPane by remember { mutableStateOf(VelocePlayerPane.QUEUE) }
    val sheetProgress = remember { Animatable(0f) } // 0f = FULL MAIN, 1f = MIDDLE SPLIT, 2f = COMPACT TOP
    var isDraggingSheet by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var showCommentsSheet by remember { mutableStateOf(false) }
    var showPlayerMenu by remember { mutableStateOf(false) }
    var showSpeedPitchSheet by remember { mutableStateOf(false) }
    var showSaveQueueDialog by remember { mutableStateOf(false) }
    var isDrivingMode by remember { mutableStateOf(false) }
    var translateLyricsEnabled by remember { mutableStateOf(false) }
    var isTranslatingLyrics by remember { mutableStateOf(false) }
    var isLyricsTranslationDisabled by remember { mutableStateOf(false) }
    var heartBurstCount by remember { mutableStateOf(0) }
    var engagement by remember(song.id) { mutableStateOf<VeloceTrackEngagement?>(null) }

    LaunchedEffect(showCoverFullscreenOverlay) {
        if (showCoverFullscreenOverlay) {
            delay(2_800L)
            showCoverFullscreenOverlay = false
        }
    }

    LaunchedEffect(song.id) {
        showCoverFullscreenOverlay = false
        val found =
            if (settings.veloceDataSaverDisableVideo) {
                false
            } else if (song.isVideoSong) {
                true
            } else {
                withContext(Dispatchers.IO) {
                    runCatching {
                        musicVideoResolver.resolveMusicVideo(song) is MusicVideoResult.Found
                    }.getOrDefault(false)
                }
            }
        hasMusicVideo = found
        if (settings.veloceDataSaverDisableVideo) {
            if (isVideoModeActive || isVideoModeResolving) {
                playerConnection.setVideoMode(false)
            }
        } else if (userWantsVideoMode) {
            if (found) {
                consecutiveVideoSkips = 0
                if (!isVideoModeActive && !isVideoModeResolving) {
                    playerConnection.setVideoMode(true)
                }
            } else if (settings.veloceVideoSkipNonVideoTracks) {
                val curIdx = queue.indexOfFirst { it.id == song.id }
                val hasNext = curIdx >= 0 && curIdx < queue.lastIndex
                if (hasNext && consecutiveVideoSkips < 12) {
                    consecutiveVideoSkips++
                    playerConnection.skipToNext()
                } else {
                    consecutiveVideoSkips = 0
                    Toast.makeText(context, noMoreClipsText, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    DisposableEffect(activity, isVideoModeActive, isPlaying, isFullscreenLyrics) {
        val keepAwake = isFullscreenLyrics || (isVideoModeActive && isPlaying)
        if (keepAwake) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(song.id, settings.velocePlayerLikeStyle) {
        if (settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.YTMUSIC_PILLS) {
            engagement = VeloceCommentsApi.fetchEngagement(song.id)
        }
    }

    // Proactively prefetch current and upcoming queue covers so artwork never flashes black
    val upcomingCoverUrls =
        remember(song.id, queue, currentIndex) {
            buildList {
                add(song.displayThumbnailUrl)
                val idx = currentIndex.takeIf { it in queue.indices } ?: queue.indexOfFirst { it.id == song.id }
                if (idx >= 0) {
                    for (offset in 1..4) {
                        queue.getOrNull(idx + offset)?.displayThumbnailUrl?.let(::add)
                    }
                }
            }
        }
    VelocePrefetchImages(urls = upcomingCoverUrls, sizePx = 720, maxBatch = 6)

    LaunchedEffect(song.id, queue, isVideoModeActive) {
        translateLyricsEnabled = false
        isTranslatingLyrics = false
        isLyricsTranslationDisabled = false
        val isVideoCtx = isVideoModeActive || song.isVideoSong
        withContext(Dispatchers.IO) {
            VeloceLyricsCache.prefetch(
                lyricsClient = lyricsClient,
                song = song,
                isVideoContext = isVideoCtx,
                lyricsRepository = lyricsRepository,
            )
            if (!settings.veloceBatterySaverEnabled && !settings.veloceDataSaverEnabled) {
                val idx = queue.indexOfFirst { it.id == song.id }
                val nextSong1 = if (idx >= 0) queue.getOrNull(idx + 1) else null
                if (nextSong1 != null) {
                    delay(450L)
                    VeloceLyricsCache.prefetch(
                        lyricsClient = lyricsClient,
                        song = nextSong1,
                        isVideoContext = nextSong1.isVideoSong,
                        lyricsRepository = lyricsRepository,
                    )
                }
                val nextSong2 = if (idx >= 0) queue.getOrNull(idx + 2) else null
                if (nextSong2 != null) {
                    delay(500L)
                    VeloceLyricsCache.prefetch(
                        lyricsClient = lyricsClient,
                        song = nextSong2,
                        isVideoContext = nextSong2.isVideoSong,
                        lyricsRepository = lyricsRepository,
                    )
                }
            }
        }
    }

    LaunchedEffect(isDraggingSheet, sheetProgress.isRunning) {
        if (!isDraggingSheet && !sheetProgress.isRunning) {
            val cur = sheetProgress.value
            val nearest = cur.roundToInt().toFloat().coerceIn(0f, 2f)
            if (abs(cur - nearest) > 0.01f) {
                sheetProgress.animateTo(
                    targetValue = nearest,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = 400f),
                )
                if (nearest <= 0.01f) activePane = VelocePlayerPane.MAIN
            }
        }
    }

    fun animateSheetTo(
        target: Float,
        pane: VelocePlayerPane? = null,
    ) {
        val clamped = target.coerceIn(0f, 2f)
        if (pane != null && pane != VelocePlayerPane.MAIN) {
            lastOpenPane = pane
            activePane = pane
        }
        scope.launch {
            sheetProgress.animateTo(
                targetValue = clamped,
                animationSpec = spring(dampingRatio = 0.84f, stiffness = 360f),
            )
            if (clamped <= 0.01f) {
                activePane = VelocePlayerPane.MAIN
            }
        }
    }

    BackHandler {
        when {
            isFullscreenLyrics -> isFullscreenLyrics = false
            isDrivingMode -> isDrivingMode = false
            activePane != VelocePlayerPane.MAIN -> animateSheetTo(0f)
            else -> {
                if (!settings.veloceVideoKeepInMiniPlayer) {
                    playerConnection.setVideoMode(false)
                }
                onCollapse()
            }
        }
    }

    val basePlayerThemeState =
        resolveVelocePlayerThemeState(
            appState = themeState,
            settings = settings,
            artworkSeedColor = coverSeedColor,
            artworkPalette = artworkPalette,
            artworkUrl = song.thumbnail,
        )
    val videoPaletteSnapshot by rememberVeloceVideoPaletteState(
        songId = song.id,
        textureView = videoTextureView,
        enabled =
            !settings.veloceBatterySaverEnabled &&
                settings.veloceVideoColorAutoEnabled &&
                basePlayerThemeState.colorSource == VeloceColorSource.ALBUM_ART_AUTO,
        isVideoActive = isVideoModeActive,
        isPlaying = isPlaying,
        useLearnedInAudio = settings.veloceVideoColorUseLearnedInAudio,
        engineMode = settings.veloceVideoColorEngineMode,
        samplingMode = settings.veloceVideoColorSamplingMode,
        memoryMode = settings.veloceVideoColorMemoryMode,
    )
    val useVideoPalette =
        settings.veloceVideoColorAutoEnabled &&
                basePlayerThemeState.colorSource == VeloceColorSource.ALBUM_ART_AUTO &&
                videoPaletteSnapshot.palette.isNotEmpty()
    val animatedVideoAccent by animateColorAsState(
        targetValue =
            if (useVideoPalette) {
                ensureReadableAccent(videoPaletteSnapshot.accent ?: basePlayerThemeState.accentColor, isDark = true)
            } else {
                basePlayerThemeState.accentColor
            },
        animationSpec = tween(durationMillis = 700),
        label = "videoAccentColor",
    )
    val fixedVideoPalette =
        List(6) { idx ->
            val targetColor =
                if (useVideoPalette) {
                    videoPaletteSnapshot.palette.getOrNull(idx)
                        ?: videoPaletteSnapshot.palette.lastOrNull()
                        ?: basePlayerThemeState.accentColor
                } else {
                    basePlayerThemeState.paletteColors.getOrElse(idx) { basePlayerThemeState.accentColor }
                }
            val animatedSlot by animateColorAsState(
                targetValue = targetColor,
                animationSpec = tween(durationMillis = 700),
                label = "videoPaletteSlot_$idx",
            )
            animatedSlot
        }
    val playerThemeState =
        if (useVideoPalette) {
            if (settings.veloceVideoColorScope == VeloceVideoColorScope.FULL_PLAYER) {
                basePlayerThemeState.copy(
                    accentColor = animatedVideoAccent,
                    paletteColors = fixedVideoPalette,
                )
            } else {
                basePlayerThemeState.copy(paletteColors = fixedVideoPalette)
            }
        } else {
            basePlayerThemeState
        }
    val primaryColor = playerThemeState.accentColor
    val seekThumbColor = pickAlbumSeekThumbColor(primaryColor, playerThemeState.paletteColors.ifEmpty { artworkPalette })
    val activeVideoPlayer = playerConnection.videoPlayer

    var verticalDragAccum by remember { mutableFloatStateOf(0f) }

    val closePaneGestureModifier =
        Modifier.pointerInput(activePane, settings.veloceGestureSwipeDownClosePane) {
            if (activePane != VelocePlayerPane.MAIN && settings.veloceGestureSwipeDownClosePane) {
                detectVerticalDragGestures(
                    onDragStart = { verticalDragAccum = 0f },
                    onVerticalDrag = { _, dy -> if (dy > 0) verticalDragAccum += dy },
                    onDragEnd = {
                        if (verticalDragAccum > 95f) animateSheetTo(0f)
                        verticalDragAccum = 0f
                    },
                )
            }
        }

    Box(modifier = Modifier.fillMaxSize()) {
        VeloceBackdrop(
            artworkUrl = song.thumbnail,
            isPlaying = isPlaying,
            state = playerThemeState,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops =
                                arrayOf(
                                    0.0f to Color.Black.copy(alpha = 0.14f),
                                    0.65f to Color.Black.copy(alpha = 0.34f),
                                    1.0f to Color.Black.copy(alpha = 0.68f),
                                ),
                        ),
                    ),
        )

        if (layoutSpec.isLandscape || layoutSpec.isTablet) {
            VeloceWidePlayerContent(
                playerConnection = playerConnection,
                song = song,
                isPlaying = isPlaying,
                liked = liked,
                currentPosition = currentPosition,
                duration = duration,
                repeatMode = repeatMode,
                shuffleEnabled = shuffleEnabled,
                queue = queue,
                currentIndex = currentIndex,
                queueTitle = queueTitle,
                blockedLog = blockedLog,
                primaryColor = primaryColor,
                seekThumbColor = seekThumbColor,
                playerThemeState = playerThemeState,
                hasMusicVideo = hasMusicVideo,
                isVideoModeActive = isVideoModeActive,
                isVideoModeResolving = isVideoModeResolving,
                videoAspectRatio = videoAspectRatio,
                isFullscreenLyrics = isFullscreenLyrics,
                translateLyricsEnabled = translateLyricsEnabled,
                isTranslatingLyrics = isTranslatingLyrics,
                isLyricsTranslationDisabled = isLyricsTranslationDisabled,
                onToggleTranslate = { translateLyricsEnabled = !translateLyricsEnabled },
                onTranslatingChanged = { isTranslatingLyrics = it },
                onTranslationDisabledChanged = { disabled ->
                    isLyricsTranslationDisabled = disabled
                    if (disabled) translateLyricsEnabled = false
                },
                onSelectVideoMode = { wantVideo ->
                    if (!settings.veloceDataSaverDisableVideo && (hasMusicVideo || !wantVideo)) {
                        userWantsVideoMode = wantVideo
                        consecutiveVideoSkips = 0
                        playerConnection.setVideoMode(wantVideo)
                    }
                },
                onVideoTextureViewChanged = { videoTextureView = it },
                onVideoAspectRatioChanged = { videoAspectRatio = it },
                onCollapse = onCollapse,
                onOpenArtist = onOpenArtist,
                onOpenQualityGuard = onOpenQualityGuard,
                onOpenFullscreenLyrics = { isFullscreenLyrics = true },
                onOpenPlayerMenu = { showPlayerMenu = true },
                onOpenSaveQueue = { showSaveQueueDialog = true },
                jamParticipantCount = jamParticipantCount,
                onOpenListenTogether = onOpenListenTogether,
            )
        } else {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .pointerInput(
                        activePane,
                        settings.veloceGestureSwipeDownCollapsePlayer,
                        settings.veloceGestureSwipeUpAction,
                        settings.veloceGestureSwipeDownClosePane,
                    ) {
                        detectVerticalDragGestures(
                            onDragStart = { verticalDragAccum = 0f },
                            onVerticalDrag = { _, dy -> verticalDragAccum += dy },
                            onDragCancel = { verticalDragAccum = 0f },
                            onDragEnd = {
                                when {
                                    activePane == VelocePlayerPane.MAIN &&
                                            settings.veloceGestureSwipeDownCollapsePlayer &&
                                            verticalDragAccum > 130f -> {
                                        onCollapse()
                                    }
                                    activePane == VelocePlayerPane.MAIN &&
                                            settings.veloceGestureSwipeUpAction != VelocePlayerSwipeUpAction.OFF &&
                                            verticalDragAccum < -130f -> {
                                        val targetPane =
                                            when (settings.veloceGestureSwipeUpAction) {
                                                VelocePlayerSwipeUpAction.LYRICS -> VelocePlayerPane.LYRICS
                                                VelocePlayerSwipeUpAction.QUEUE -> VelocePlayerPane.QUEUE
                                                VelocePlayerSwipeUpAction.OFF -> VelocePlayerPane.MAIN
                                            }
                                        if (targetPane != VelocePlayerPane.MAIN) {
                                            animateSheetTo(1f, pane = targetPane)
                                        }
                                    }
                                }
                                verticalDragAccum = 0f
                            },
                        )
                    },
        ) {
            // Top Header Bar (symmetric Box so title + blocked pill stay dead-center)
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .then(closePaneGestureModifier)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                IconButton(
                    onClick = {
                        if (activePane != VelocePlayerPane.MAIN) {
                            animateSheetTo(0f)
                        } else {
                            onCollapse()
                        }
                    },
                    modifier = Modifier.align(Alignment.CenterStart).size(40.dp),
                ) {
                    Icon(
                        imageVector = VeloceIcons.ChevronDown,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp),
                    )
                }

                Column(
                    modifier =
                        Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 88.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = queueTitle?.takeIf { it.isNotBlank() } ?: "Veloce",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.veloceLimitedMarquee(enabled = true, iterations = 2),
                    )
                    if (blockedLog.isNotEmpty()) {
                        Row(
                            modifier =
                                Modifier
                                    .padding(top = 2.dp)
                                    .clip(CircleShape)
                                    .background(themeState.accentColor.copy(alpha = 0.16f))
                                    .clickable(onClick = onOpenQualityGuard)
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = VeloceIcons.Shield,
                                contentDescription = null,
                                tint = themeState.accentColor,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = stringResource(Res.string.veloce_blocked_count_badge, blockedLog.size),
                                style = MaterialTheme.typography.labelSmall,
                                color = themeState.accentColor,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    if (sleepState.isActive) {
                        val mins = (((sleepState.remainingMs ?: 0L) + 59_999L) / 60_000L).coerceAtLeast(1L)
                        Box(
                            modifier =
                                Modifier
                                    .clip(CircleShape)
                                    .background(primaryColor.copy(alpha = 0.25f))
                                    .clickable { showPlayerMenu = true }
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "${mins}m",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    if (jamParticipantCount > 0) {
                        Row(
                            modifier =
                                Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFF4ADE80).copy(alpha = 0.22f))
                                    .clickable(onClick = onOpenListenTogether)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(VeloceIcons.Group, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(15.dp))
                            Text(
                                text = "$jamParticipantCount",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4ADE80),
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onOpenListenTogether,
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(
                                imageVector = VeloceIcons.Group,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    IconButton(
                        onClick = { playerConnection.startRadio(song) },
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(
                            imageVector = VeloceIcons.Radio,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    IconButton(
                        onClick = { showPlayerMenu = true },
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(
                            imageVector = VeloceIcons.MoreVert,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }

            // Main / Middle Split / Compact Top Area with unified continuous 3-stage Animatable morph (0f -> 1f -> 2f)
            BoxWithConstraints(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .pointerInput(activePane) {
                            if (activePane == VelocePlayerPane.MAIN) return@pointerInput
                            val velocityTracker = VelocityTracker()
                            detectVerticalDragGestures(
                                onDragStart = {
                                    isDraggingSheet = true
                                    velocityTracker.resetTracking()
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    velocityTracker.addPosition(change.uptimeMillis, change.position)
                                    val cur = sheetProgress.value
                                    val totalH = size.height.toFloat().coerceAtLeast(1f)
                                    val spanPx = (totalH * 0.40f).coerceAtLeast(1f)
                                    val next = (cur - dragAmount / spanPx).coerceIn(0f, 2f)
                                    scope.launch { sheetProgress.snapTo(next) }
                                },
                                onDragEnd = {
                                    isDraggingSheet = false
                                    val vy = velocityTracker.calculateVelocity().y
                                    val cur = sheetProgress.value
                                    val target =
                                        when {
                                            vy < -600f -> if (cur < 1f) 1f else 2f
                                            vy > 600f -> if (cur > 1f) 1f else 0f
                                            cur < 0.5f -> 0f
                                            cur < 1.5f -> 1f
                                            else -> 2f
                                        }
                                    animateSheetTo(target)
                                },
                                onDragCancel = {
                                    isDraggingSheet = false
                                    val cur = sheetProgress.value
                                    val target =
                                        when {
                                            cur < 0.5f -> 0f
                                            cur < 1.5f -> 1f
                                            else -> 2f
                                        }
                                    animateSheetTo(target)
                                },
                            )
                        },
            ) {
                val density = LocalDensity.current
                val haptic = LocalHapticFeedback.current
                val p = sheetProgress.value.coerceIn(0f, 2f)
                val tMainToSplit = p.coerceIn(0f, 1f)
                val tSplitToCompact = (p - 1f).coerceIn(0f, 1f)

                val fullCoverZoneTop = 40.dp
                val controlsReserveDp =
                    if (settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.YTMUSIC_PILLS) {
                        244.dp
                    } else {
                        206.dp
                    }
                val coverZoneHeight = (maxHeight - fullCoverZoneTop - controlsReserveDp - 10.dp).coerceAtLeast(180.dp)
                val fullCoverSize = minOf(maxWidth - 36.dp, coverZoneHeight - 10.dp).coerceAtLeast(196.dp)
                val compactHeaderDp = 74.dp
                val halfHeaderDp = (maxHeight * 0.47f).coerceIn(236.dp, 330.dp)
                val dividerHeightDp = 26.dp
                val halfCoverSize = (halfHeaderDp - 120.dp).coerceIn(104.dp, 168.dp)

                val showVideoInPlayer = isVideoModeActive && !isFullscreenLyrics && !settings.veloceDataSaverDisableVideo
                val animatedMediaRatio by animateFloatAsState(
                    targetValue = if (isVideoModeActive) videoAspectRatio.coerceIn(0.65f, 1.95f) else 1f,
                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 240f),
                    label = "playerMediaAspectRatio",
                )
                val maxFullW = maxWidth - 28.dp
                val fullTargetW = (fullCoverSize * animatedMediaRatio).coerceAtMost(maxFullW)
                val fullTargetH = (fullTargetW / animatedMediaRatio).coerceAtMost(coverZoneHeight - 8.dp)

                val maxHalfW = maxWidth - 48.dp
                val halfTargetW = (halfCoverSize * animatedMediaRatio).coerceAtMost(maxHalfW)
                val halfTargetH = (halfTargetW / animatedMediaRatio).coerceAtMost(halfCoverSize)

                val compactTargetH = 48.dp
                val compactTargetW = (compactTargetH * animatedMediaRatio).coerceIn(48.dp, 86.dp)

                val coverWidth =
                    if (p <= 1f) {
                        androidx.compose.ui.unit.lerp(fullTargetW, halfTargetW, tMainToSplit)
                    } else {
                        androidx.compose.ui.unit.lerp(halfTargetW, compactTargetW, tSplitToCompact)
                    }
                val coverHeight =
                    if (p <= 1f) {
                        androidx.compose.ui.unit.lerp(fullTargetH, halfTargetH, tMainToSplit)
                    } else {
                        androidx.compose.ui.unit.lerp(halfTargetH, compactTargetH, tSplitToCompact)
                    }
                val coverX =
                    if (p <= 1f) {
                        (maxWidth - coverWidth) / 2f
                    } else {
                        androidx.compose.ui.unit.lerp((maxWidth - halfTargetW) / 2f, 26.dp, tSplitToCompact)
                    }
                val fullCenteredY = fullCoverZoneTop + ((coverZoneHeight - fullTargetH) / 2f).coerceAtLeast(4.dp)
                val halfCenteredY = 4.dp + (halfCoverSize - halfTargetH) / 2f
                val coverY =
                    if (p <= 1f) {
                        androidx.compose.ui.unit.lerp(fullCenteredY, halfCenteredY, tMainToSplit)
                    } else {
                        androidx.compose.ui.unit.lerp(halfCenteredY, 10.dp, tSplitToCompact)
                    }
                val coverCorner =
                    if (p <= 1f) {
                        androidx.compose.ui.unit.lerp(16.dp, 14.dp, tMainToSplit)
                    } else {
                        androidx.compose.ui.unit.lerp(14.dp, 8.dp, tSplitToCompact)
                    }
                var compactDragX by remember { mutableFloatStateOf(0f) }
                val compactOffsetX by animateFloatAsState(
                    targetValue = if (p > 1.20f) (compactDragX * 0.28f).coerceIn(-42f, 42f) else 0f,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f),
                    label = "compactBarSwipeX",
                )

                // Slim Song | Video chip centered under top header in Full Main mode
                if (p < 0.45f) {
                    val chipAlpha = (1f - p / 0.45f).coerceIn(0f, 1f)
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                                .graphicsLayer { alpha = chipAlpha },
                        contentAlignment = Alignment.Center,
                    ) {
                        VeloceVideoModeChipSwitch(
                            isVideoSelected = (isVideoModeActive || isVideoModeResolving) && !settings.veloceDataSaverDisableVideo,
                            isResolving = isVideoModeResolving,
                            videoEnabled = hasMusicVideo && !settings.veloceDataSaverDisableVideo,
                            themeState = playerThemeState,
                            compact = true,
                            onSelectVideo = { wantVideo ->
                                if (!settings.veloceDataSaverDisableVideo && (hasMusicVideo || !wantVideo)) {
                                    userWantsVideoMode = wantVideo
                                    consecutiveVideoSkips = 0
                                    playerConnection.setVideoMode(wantVideo)
                                }
                            },
                        )
                    }
                }

                // Middle Split Controls: Heart beside song title, Play/Pause dead-center
                if (p in 0.20f..1.80f) {
                    val enterAlpha = ((tMainToSplit - 0.30f) / 0.60f).coerceIn(0f, 1f)
                    val exitAlpha = (1f - tSplitToCompact / 0.55f).coerceIn(0f, 1f)
                    val splitAlpha = enterAlpha * exitAlpha
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(halfHeaderDp)
                                .padding(top = halfCoverSize + 8.dp, start = 24.dp, end = 24.dp)
                                .graphicsLayer {
                                    alpha = splitAlpha
                                    translationY = (1f - tMainToSplit) * 28.dp.toPx() - tSplitToCompact * 36.dp.toPx()
                                },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Spacer(Modifier.width(40.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                VeloceMarqueeText(
                                    text = song.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    enabled = isPlaying,
                                )
                                Text(
                                    text = song.artists.joinToString(", ") { it.name }.ifBlank { "-" },
                                    fontSize = 13.sp,
                                    color = Color.White.copy(alpha = 0.74f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            IconButton(onClick = { SongLikeState.toggleLike(song) }, modifier = Modifier.size(40.dp)) {
                                Icon(
                                    imageVector = if (liked) VeloceIcons.HeartFilled else VeloceIcons.Heart,
                                    contentDescription = null,
                                    tint = if (liked) primaryColor else Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = { playerConnection.skipToPrevious() }, modifier = Modifier.size(42.dp)) {
                                Icon(
                                    imageVector = VeloceIcons.SkipPrevious,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Box(
                                modifier =
                                    Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .clickable { playerConnection.togglePlayPause() },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) VeloceIcons.Pause else VeloceIcons.Play,
                                    contentDescription = null,
                                    tint = Color(0xFF090C10),
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            IconButton(onClick = { playerConnection.skipToNext() }, modifier = Modifier.size(42.dp)) {
                                Icon(
                                    imageVector = VeloceIcons.SkipNext,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }
                }

                // Compact top-bar header when dragged up to Compact mode (p -> 2f)
                if (p > 1.20f) {
                    val compactAlpha = ((tSplitToCompact - 0.35f) / 0.65f).coerceIn(0f, 1f)
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(68.dp)
                                .graphicsLayer {
                                    alpha = compactAlpha
                                    translationX = compactOffsetX
                                    translationY = (1f - tSplitToCompact) * 18.dp.toPx()
                                }
                                .veloceSurface(shape = RoundedCornerShape(12.dp), elevated = false, state = playerThemeState)
                                .pointerInput(song.id) {
                                    detectHorizontalDragGestures(
                                        onDragStart = { compactDragX = 0f },
                                        onHorizontalDrag = { change, dragAmount ->
                                            change.consume()
                                            compactDragX += dragAmount
                                        },
                                        onDragEnd = {
                                            if (compactDragX < -72f) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                playerConnection.skipToNext()
                                            } else if (compactDragX > 72f) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                playerConnection.skipToPrevious()
                                            }
                                            compactDragX = 0f
                                        },
                                        onDragCancel = { compactDragX = 0f },
                                    )
                                }
                                .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Spacer(Modifier.width(compactTargetW + 10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            VeloceMarqueeText(
                                text = song.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                enabled = isPlaying,
                            )
                            Text(
                                text = song.artists.joinToString(", ") { it.name }.ifBlank { "-" },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.74f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Box(
                            modifier =
                                Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .clickable { playerConnection.togglePlayPause() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isPlaying) VeloceIcons.Pause else VeloceIcons.Play,
                                contentDescription = null,
                                tint = Color(0xFF090C10),
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                // Main Player Controls (compactly anchored toward bottom, opening generous showcase room above)
                if (p < 0.85f) {
                    val controlsAlpha = (1f - tMainToSplit / 0.65f).coerceIn(0f, 1f)
                    Column(
                        modifier =
                            Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(start = 24.dp, end = 24.dp, bottom = 8.dp)
                                .graphicsLayer {
                                    alpha = controlsAlpha
                                    translationY = tMainToSplit * 44.dp.toPx()
                                },
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {

                        // Title + Artist + Like Style (Spotify Heart OR YT Music Like + Comments Pills)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                VeloceMarqueeText(
                                    text = song.title,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    enabled = isPlaying,
                                )
                                Spacer(Modifier.height(2.dp))
                                val firstArtist = song.artists.firstOrNull()
                                Text(
                                    text = song.artists.joinToString(", ") { it.name }.ifBlank { "-" },
                                    fontSize = 15.sp,
                                    color = Color.White.copy(alpha = 0.74f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier =
                                        if (firstArtist?.id != null) {
                                            Modifier.clickable {
                                                onCollapse()
                                                onOpenArtist(firstArtist.id!!)
                                            }
                                        } else {
                                            Modifier
                                        },
                                )
                            }
                            if (settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.SPOTIFY_HEART) {
                                IconButton(onClick = { SongLikeState.toggleLike(song) }) {
                                    Icon(
                                        imageVector = if (liked) VeloceIcons.HeartFilled else VeloceIcons.Heart,
                                        contentDescription = null,
                                        tint = if (liked) primaryColor else Color.White,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                        }

                        if (settings.velocePlayerLikeStyle == VelocePlayerLikeStyle.YTMUSIC_PILLS) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val baseLikes = engagement?.likeCount
                                val displayedLikes =
                                    baseLikes?.let { count ->
                                        val adjusted = if (liked) count + 1L else count
                                        QualityGuard.formatCompactCount(adjusted.coerceAtLeast(0L))
                                    } ?: if (liked) "1" else "—"

                                Row(
                                    modifier =
                                        Modifier
                                            .height(34.dp)
                                            .veloceSurface(shape = CircleShape, elevated = false, state = playerThemeState)
                                            .background(if (liked) primaryColor.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f))
                                            .clickable { SongLikeState.toggleLike(song) }
                                            .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = if (liked) VeloceIcons.ThumbUpFilled else VeloceIcons.ThumbUp,
                                        contentDescription = null,
                                        tint = if (liked) primaryColor else Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = displayedLikes,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (liked) primaryColor else Color.White,
                                    )
                                }

                                val commentText = engagement?.commentCountText ?: "—"
                                Row(
                                    modifier =
                                        Modifier
                                            .height(34.dp)
                                            .veloceSurface(shape = CircleShape, elevated = false, state = playerThemeState)
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .clickable { showCommentsSheet = true }
                                            .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = VeloceIcons.Comment,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = commentText,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                    )
                                }
                            }
                        }

                        // Sleek Custom Seek Bar + Timestamps
                        val totalMs = duration.coerceAtLeast(1L)
                        var scrubPosition by remember(song.id) { mutableStateOf<Float?>(null) }
                        val sliderPos = scrubPosition ?: (currentPosition.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)

                        Column(modifier = Modifier.fillMaxWidth()) {
                            VeloceSeekBar(
                                progress = sliderPos,
                                accentColor = primaryColor,
                                thumbColor = seekThumbColor,
                                seekBarStyle = playerThemeState.seekBarStyle,
                                gradientMode = playerThemeState.seekBarGradientMode,
                                shimmerEnabled = playerThemeState.seekBarShimmer && isPlaying,
                                onScrub = { scrubPosition = it },
                                onScrubFinished = { frac ->
                                    playerConnection.seekTo((frac * totalMs).toLong())
                                    scrubPosition = null
                                },
                                onScrubCancel = { scrubPosition = null },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = formatMillis((sliderPos * totalMs).toLong()),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                )
                                Text(
                                    text = formatMillis(duration),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.72f),
                                )
                            }
                        }

                        // Transport Row (slightly lifted without affecting surrounding layout)
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .offset(y = (-5).dp)
                                    .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = { playerConnection.toggleShuffle() }) {
                                Icon(
                                    imageVector = VeloceIcons.Shuffle,
                                    contentDescription = null,
                                    tint = if (shuffleEnabled) primaryColor else Color.White.copy(alpha = 0.68f),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            IconButton(onClick = { playerConnection.skipToPrevious() }) {
                                Icon(
                                    imageVector = VeloceIcons.SkipPrevious,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                            Box(
                                modifier =
                                    Modifier
                                        .size(66.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .clickable { playerConnection.togglePlayPause() },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) VeloceIcons.Pause else VeloceIcons.Play,
                                    contentDescription = null,
                                    tint = Color(0xFF090C10),
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                            IconButton(onClick = { playerConnection.skipToNext() }) {
                                Icon(
                                    imageVector = VeloceIcons.SkipNext,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                            IconButton(onClick = { playerConnection.cycleRepeatMode() }) {
                                Icon(
                                    imageVector = if (repeatMode == Player.REPEAT_MODE_ONE) VeloceIcons.RepeatOne else VeloceIcons.Repeat,
                                    contentDescription = null,
                                    tint = if (repeatMode != Player.REPEAT_MODE_OFF) primaryColor else Color.White.copy(alpha = 0.68f),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }

                // Unified Rising Sheet: Draggable Divider Handle + Queue/Lyrics Body
                if (p > 0.01f) {
                    val sheetTopDp =
                        if (p <= 1f) {
                            androidx.compose.ui.unit.lerp(maxHeight, halfHeaderDp, tMainToSplit)
                        } else {
                            androidx.compose.ui.unit.lerp(halfHeaderDp, compactHeaderDp, tSplitToCompact)
                        }
                    val sheetAlpha = (tMainToSplit / 0.45f).coerceIn(0f, 1f)
                    val maxHeightPx = with(density) { maxHeight.toPx() }
                    val halfPx = with(density) { halfHeaderDp.toPx() }
                    val compactPx = with(density) { compactHeaderDp.toPx() }

                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .offset(y = sheetTopDp)
                                .height((maxHeight - sheetTopDp).coerceAtLeast(0.dp))
                                .graphicsLayer { alpha = sheetAlpha },
                    ) {
                        val handleInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(dividerHeightDp)
                                    .clickable(
                                        interactionSource = handleInteraction,
                                        indication = null,
                                    ) {
                                        animateSheetTo(if (sheetProgress.value >= 1.5f) 1f else 2f)
                                    }.pointerInput(maxHeightPx) {
                                        val velocityTracker = VelocityTracker()
                                        detectVerticalDragGestures(
                                            onDragStart = {
                                                isDraggingSheet = true
                                                velocityTracker.resetTracking()
                                            },
                                            onVerticalDrag = { change, dragAmount ->
                                                change.consume()
                                                velocityTracker.addPosition(change.uptimeMillis, change.position)
                                                val cur = sheetProgress.value
                                                val spanPx =
                                                    if (cur < 1f) {
                                                        (maxHeightPx - halfPx).coerceAtLeast(1f)
                                                    } else {
                                                        (halfPx - compactPx).coerceAtLeast(1f)
                                                    }
                                                val next = (cur - dragAmount / spanPx).coerceIn(0f, 2f)
                                                scope.launch { sheetProgress.snapTo(next) }
                                            },
                                            onDragEnd = {
                                                isDraggingSheet = false
                                                val vy = velocityTracker.calculateVelocity().y
                                                val cur = sheetProgress.value
                                                val target =
                                                    when {
                                                        vy < -650f -> if (cur < 1f) 1f else 2f
                                                        vy > 650f -> if (cur > 1f) 1f else 0f
                                                        cur < 0.5f -> 0f
                                                        cur < 1.5f -> 1f
                                                        else -> 2f
                                                    }
                                                animateSheetTo(target)
                                            },
                                            onDragCancel = {
                                                isDraggingSheet = false
                                                val cur = sheetProgress.value
                                                val target =
                                                    when {
                                                        cur < 0.5f -> 0f
                                                        cur < 1.5f -> 1f
                                                        else -> 2f
                                                    }
                                                animateSheetTo(target)
                                            },
                                        )
                                    },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp)
                                        .height(1.dp)
                                        .background(Color.White.copy(alpha = 0.12f)),
                            )
                            Box(
                                modifier =
                                    Modifier
                                        .width(44.dp)
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.50f)),
                            )
                        }

                        var paneSwipeX by remember { mutableFloatStateOf(0f) }
                        Box(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .pointerInput(lastOpenPane) {
                                        detectHorizontalDragGestures(
                                            onDragStart = { paneSwipeX = 0f },
                                            onHorizontalDrag = { _, dx -> paneSwipeX += dx },
                                            onDragEnd = {
                                                if (paneSwipeX < -72f && lastOpenPane != VelocePlayerPane.LYRICS) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    lastOpenPane = VelocePlayerPane.LYRICS
                                                    activePane = VelocePlayerPane.LYRICS
                                                } else if (paneSwipeX > 72f && lastOpenPane != VelocePlayerPane.QUEUE) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    lastOpenPane = VelocePlayerPane.QUEUE
                                                    activePane = VelocePlayerPane.QUEUE
                                                }
                                                paneSwipeX = 0f
                                            },
                                            onDragCancel = { paneSwipeX = 0f },
                                        )
                                    },
                        ) {
                            if (lastOpenPane == VelocePlayerPane.QUEUE) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    if (queue.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = stringResource(Res.string.veloce_queue_tracks_count, queue.size),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = Color.White.copy(alpha = 0.72f),
                                            )
                                            Row(
                                                modifier =
                                                    Modifier
                                                        .clip(CircleShape)
                                                        .background(primaryColor.copy(alpha = 0.22f))
                                                        .border(1.dp, primaryColor.copy(alpha = 0.45f), CircleShape)
                                                        .clickable { showSaveQueueDialog = true }
                                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            ) {
                                                Icon(VeloceIcons.PlaylistAdd, contentDescription = null, tint = primaryColor, modifier = Modifier.size(15.dp))
                                                Text(
                                                    text = stringResource(Res.string.veloce_save_queue_playlist),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    modifier = Modifier.veloceLimitedMarquee(enabled = true, iterations = 2),
                                                )
                                            }
                                        }
                                    }
                                    if (queueChips.isNotEmpty()) {
                                        LazyRow(
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            items(queueChips, key = { it.id }) { chip ->
                                                Box(
                                                    modifier =
                                                        Modifier
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (chip.isSelected) primaryColor else Color.White.copy(alpha = 0.12f),
                                                            ).clickable { playerConnection.selectQueueChip(chip.id) }
                                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                                ) {
                                                    Text(
                                                        text = chip.title,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color =
                                                            if (chip.isSelected) {
                                                                com.metrolist.shared.ui.theme.contrastingContentColor(primaryColor)
                                                            } else {
                                                                Color.White
                                                            },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    val keyedQueue =
                                        remember(queue) {
                                            val seen = HashMap<String, Int>()
                                            queue.map { s ->
                                                val occ = seen[s.id] ?: 0
                                                seen[s.id] = occ + 1
                                                "${s.id}#$occ" to s
                                            }
                                        }
                                    var activeDragKey by remember { mutableStateOf<String?>(null) }
                                    var activeDragIndex by remember { mutableIntStateOf(-1) }
                                    var dragOffsetY by remember { mutableFloatStateOf(0f) }
                                    val latestQueue by rememberUpdatedState(queue)
                                    val latestKeyedQueue by rememberUpdatedState(keyedQueue)
                                    val queueRowHeightPx = with(density) { 62.dp.toPx() }

                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        userScrollEnabled = activeDragKey == null,
                                        contentPadding = PaddingValues(vertical = 8.dp),
                                    ) {
                                        itemsIndexed(keyedQueue, key = { _, pair -> pair.first }) { idx, (itemKey, qSong) ->
                                            val isDragging = activeDragKey == itemKey
                                            Row(
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .zIndex(if (isDragging) 10f else 0f)
                                                        .graphicsLayer {
                                                            translationY = if (isDragging) dragOffsetY else 0f
                                                            scaleX = if (isDragging) 1.02f else 1f
                                                            scaleY = if (isDragging) 1.02f else 1f
                                                        }.background(
                                                            if (isDragging) primaryColor.copy(alpha = 0.16f) else Color.Transparent,
                                                        ).padding(end = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Box(modifier = Modifier.weight(1f)) {
                                                    VeloceSongRow(
                                                        song = qSong,
                                                        isPlayingNow = idx == currentIndex,
                                                        onClick = { if (activeDragKey == null) playerConnection.skipToQueueItem(idx) },
                                                        onMoreClick = null,
                                                        swipeEnabled = activeDragKey == null,
                                                        onSwipePlayNext = { playerConnection.playNext(qSong) },
                                                        onSwipeAddToPlaylist = { addToPlaylist(listOf(qSong)) },
                                                    )
                                                }
                                                if (idx != currentIndex) {
                                                    IconButton(
                                                        onClick = { playerConnection.removeQueueItems(setOf(idx)) },
                                                        modifier = Modifier.size(30.dp),
                                                    ) {
                                                        Icon(
                                                            imageVector = VeloceIcons.Close,
                                                            contentDescription = null,
                                                            tint = themeState.secondaryTextColor,
                                                            modifier = Modifier.size(15.dp),
                                                        )
                                                    }
                                                }
                                                Box(
                                                    modifier =
                                                        Modifier
                                                            .size(40.dp)
                                                            .clip(CircleShape)
                                                            .clickable {
                                                                if (activeDragKey == null) openSongMenu(qSong)
                                                            }.pointerInput(itemKey) {
                                                                detectDragGesturesAfterLongPress(
                                                                    onDragStart = {
                                                                        val startIdx = latestKeyedQueue.indexOfFirst { it.first == itemKey }
                                                                        if (startIdx >= 0) {
                                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                            activeDragKey = itemKey
                                                                            activeDragIndex = startIdx
                                                                            dragOffsetY = 0f
                                                                        }
                                                                    },
                                                                    onDrag = { change, dragAmount ->
                                                                        change.consume()
                                                                        if (activeDragKey != itemKey || activeDragIndex < 0) return@detectDragGesturesAfterLongPress
                                                                        dragOffsetY += dragAmount.y
                                                                        val threshold = queueRowHeightPx * 0.72f
                                                                        while (dragOffsetY > threshold && activeDragIndex < latestQueue.lastIndex) {
                                                                            val from = activeDragIndex
                                                                            val to = from + 1
                                                                            playerConnection.moveQueueItem(from, to)
                                                                            activeDragIndex = to
                                                                            dragOffsetY -= queueRowHeightPx
                                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                        }
                                                                        while (dragOffsetY < -threshold && activeDragIndex > 0) {
                                                                            val from = activeDragIndex
                                                                            val to = from - 1
                                                                            playerConnection.moveQueueItem(from, to)
                                                                            activeDragIndex = to
                                                                            dragOffsetY += queueRowHeightPx
                                                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                        }
                                                                    },
                                                                    onDragEnd = {
                                                                        activeDragKey = null
                                                                        activeDragIndex = -1
                                                                        dragOffsetY = 0f
                                                                    },
                                                                    onDragCancel = {
                                                                        activeDragKey = null
                                                                        activeDragIndex = -1
                                                                        dragOffsetY = 0f
                                                                    },
                                                                )
                                                            },
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = VeloceIcons.MoreVert,
                                                        contentDescription = null,
                                                        tint = if (isDragging) primaryColor else Color.White.copy(alpha = 0.78f),
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            } else if (lastOpenPane == VelocePlayerPane.LYRICS) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    VeloceIntegratedLyricsView(
                                        song = song,
                                        isPlaying = isPlaying,
                                        isVideoModeActive = isVideoModeActive,
                                        currentPositionMs = currentPosition,
                                        primaryCoverColor = primaryColor,
                                        playerThemeState = playerThemeState,
                                        translateEnabled = translateLyricsEnabled && !isLyricsTranslationDisabled,
                                        onTranslatingChanged = { isTranslatingLyrics = it },
                                        onTranslationDisabledChanged = { disabled ->
                                            isLyricsTranslationDisabled = disabled
                                            if (disabled) translateLyricsEnabled = false
                                        },
                                        onSeekTo = { ms -> playerConnection.seekTo(ms) },
                                    )
                                    VeloceAnimatedVisibility(
                                        visible = p > 0.35f,
                                        enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.88f),
                                        exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.88f),
                                        modifier =
                                            Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(top = 12.dp, end = 24.dp),
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(36.dp)
                                                    .veloceSurface(shape = CircleShape, elevated = true, state = playerThemeState)
                                                    .clickable { isFullscreenLyrics = true },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = VeloceIcons.Fullscreen,
                                                contentDescription = stringResource(Res.string.veloce_fs_enter),
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                    VeloceAnimatedVisibility(
                                        visible = p > 0.35f,
                                        enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.88f),
                                        exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.88f),
                                        modifier =
                                            Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(bottom = 12.dp, end = 24.dp),
                                    ) {
                                        val translateActive = translateLyricsEnabled && !isLyricsTranslationDisabled
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(40.dp)
                                                    .graphicsLayer { alpha = if (isLyricsTranslationDisabled) 0.36f else 1f }
                                                    .veloceSurface(shape = CircleShape, elevated = true, state = playerThemeState)
                                                    .background(
                                                        if (translateActive) primaryColor.copy(alpha = 0.28f) else Color(0xCC0C1018),
                                                    ).border(
                                                        width = 1.dp,
                                                        color = if (translateActive) primaryColor else Color.White.copy(alpha = 0.22f),
                                                        shape = CircleShape,
                                                    ).clickable(enabled = !isLyricsTranslationDisabled) {
                                                        translateLyricsEnabled = !translateLyricsEnabled
                                                    },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = VeloceIcons.Translate,
                                                contentDescription = stringResource(Res.string.veloce_translate_lyrics),
                                                tint = if (translateActive) primaryColor else Color.White,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            if (isTranslatingLyrics && !isLyricsTranslationDisabled) {
                                                CircularProgressIndicator(
                                                    color = primaryColor,
                                                    trackColor = Color.Transparent,
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.fillMaxSize().padding(3.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Single persistent album artwork / music video surface morphing smoothly across full -> split -> compact
                var artDragX by remember { mutableFloatStateOf(0f) }
                Box(
                    modifier =
                        Modifier
                            .offset(x = coverX, y = coverY)
                            .graphicsLayer {
                                translationX = if (p > 1.20f) compactOffsetX else 0f
                            }
                            .width(coverWidth)
                            .height(coverHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    val mediaModifier =
                        Modifier
                            .fillMaxSize()
                            .shadow((22f * (1f - tMainToSplit) + 4f).dp, RoundedCornerShape(coverCorner))
                            .clip(RoundedCornerShape(coverCorner))
                            .background(Color.White.copy(alpha = 0.08f))
                            .pointerInput(song.id, activePane, settings.veloceGestureDoubleTapArtworkLike) {
                                if (activePane == VelocePlayerPane.MAIN) {
                                    detectTapGestures(
                                        onTap = { showCoverFullscreenOverlay = !showCoverFullscreenOverlay },
                                        onDoubleTap = {
                                            if (settings.veloceGestureDoubleTapArtworkLike) {
                                                if (!liked) SongLikeState.toggleLike(song)
                                                heartBurstCount++
                                            }
                                        },
                                    )
                                }
                            }.pointerInput(song.id, activePane, p > 1.20f, settings.veloceGestureArtworkSwipeSkip) {
                                val allowCompactSwipe = p > 1.20f
                                if (allowCompactSwipe || (activePane == VelocePlayerPane.MAIN && settings.veloceGestureArtworkSwipeSkip)) {
                                    val threshold = if (allowCompactSwipe) 72f else 100f
                                    detectHorizontalDragGestures(
                                        onDragStart = {
                                            artDragX = 0f
                                            if (allowCompactSwipe) compactDragX = 0f
                                        },
                                        onHorizontalDrag = { change, dx ->
                                            if (allowCompactSwipe) {
                                                change.consume()
                                                compactDragX += dx
                                            }
                                            artDragX += dx
                                        },
                                        onDragEnd = {
                                            if (artDragX < -threshold) {
                                                if (allowCompactSwipe) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                playerConnection.skipToNext()
                                            } else if (artDragX > threshold) {
                                                if (allowCompactSwipe) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                playerConnection.skipToPrevious()
                                            }
                                            artDragX = 0f
                                            if (allowCompactSwipe) compactDragX = 0f
                                        },
                                        onDragCancel = {
                                            artDragX = 0f
                                            if (allowCompactSwipe) compactDragX = 0f
                                        },
                                    )
                                }
                            }
                    if (showVideoInPlayer) {
                        Box(modifier = mediaModifier) {
                            VeloceVideoSurface(
                                player = activeVideoPlayer,
                                artworkUrl = song.displayThumbnailUrl,
                                cornerRadius = coverCorner,
                                cropToFill = true,
                                rebindKey = Triple(song.id, isVideoModeActive, false),
                                onTextureViewChanged = { videoTextureView = it },
                                onVideoAspectRatioChanged = { ratio ->
                                    if (ratio != null && ratio.isFinite() && ratio > 0.2f) {
                                        videoAspectRatio = ratio
                                    }
                                },
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    } else {
                        VeloceArtworkImage(
                            url = song.displayThumbnailUrl,
                            contentDescription = song.title,
                            contentScale = ContentScale.Crop,
                            modifier = mediaModifier,
                        )
                    }
                    VeloceAnimatedVisibility(
                        visible = p < 0.25f && showCoverFullscreenOverlay,
                        enter = fadeIn(tween(180)),
                        exit = fadeOut(tween(180)),
                        modifier = Modifier.matchParentSize(),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(coverCorner))
                                    .background(Color.Black.copy(alpha = 0.36f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(48.dp)
                                        .veloceSurface(shape = CircleShape, elevated = true, state = playerThemeState)
                                        .clickable {
                                            showCoverFullscreenOverlay = false
                                            isFullscreenLyrics = true
                                        },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = VeloceIcons.Fullscreen,
                                    contentDescription = stringResource(Res.string.veloce_fs_enter),
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                    if (heartBurstCount > 0) {
                        var showBurst by remember(heartBurstCount) { mutableStateOf(true) }
                        LaunchedEffect(heartBurstCount) {
                            kotlinx.coroutines.delay(550)
                            showBurst = false
                        }
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showBurst,
                            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                            exit = scaleOut(tween(220)) + fadeOut(tween(220)),
                        ) {
                            Icon(
                                imageVector = VeloceIcons.HeartFilled,
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(72.dp),
                            )
                        }
                    }
                }
            }

            // Bottom 2-Button Pill Bar (always visible so user can toggle back to player)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val preservedHeight = if (sheetProgress.value > 1.5f) 2f else 1f
                PlayerBottomTogglePill(
                    label = stringResource(Res.string.veloce_tab_queue),
                    icon = VeloceIcons.Queue,
                    selected = activePane == VelocePlayerPane.QUEUE && sheetProgress.value > 0.25f,
                    accentColor = primaryColor,
                    themeState = playerThemeState,
                    onClick = {
                        if (activePane == VelocePlayerPane.QUEUE && sheetProgress.value > 0.25f) {
                            animateSheetTo(0f)
                        } else {
                            animateSheetTo(preservedHeight, pane = VelocePlayerPane.QUEUE)
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                PlayerBottomTogglePill(
                    label = stringResource(Res.string.veloce_tab_lyrics),
                    icon = VeloceIcons.Lyrics,
                    selected = activePane == VelocePlayerPane.LYRICS && sheetProgress.value > 0.25f,
                    accentColor = primaryColor,
                    themeState = playerThemeState,
                    onClick = {
                        if (activePane == VelocePlayerPane.LYRICS && sheetProgress.value > 0.25f) {
                            animateSheetTo(0f)
                        } else {
                            animateSheetTo(preservedHeight, pane = VelocePlayerPane.LYRICS)
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        }

        if (showCommentsSheet) {
            VeloceCommentsBottomSheet(
                commentsToken = engagement?.commentsToken,
                accentColor = primaryColor,
                onDismiss = { showCommentsSheet = false },
            )
        }

        if (showPlayerMenu) {
            VeloceSongMenuSheet(
                song = song,
                isFromPlayer = true,
                onDismiss = { showPlayerMenu = false },
                onOpenArtist = { artistId ->
                    showPlayerMenu = false
                    onCollapse()
                    onOpenArtist(artistId)
                },
                onOpenSpeedPitch = { showSpeedPitchSheet = true },
                onOpenDrivingMode = { isDrivingMode = true },
            )
        }

        if (showSpeedPitchSheet) {
            VeloceSpeedPitchSheet(onDismiss = { showSpeedPitchSheet = false })
        }

        if (showSaveQueueDialog && queue.isNotEmpty()) {
            VeloceCreatePlaylistDialog(
                initialSongs = queue,
                onDismiss = { showSaveQueueDialog = false },
            )
        }

        AnimatedVisibility(
            visible = isFullscreenLyrics,
            enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.96f),
            exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.96f),
        ) {
            VeloceFullscreenLyricsOverlay(
                song = song,
                isPlaying = isPlaying,
                isLiked = liked,
                currentPositionMs = currentPosition,
                durationMs = duration,
                translateEnabled = translateLyricsEnabled && !isLyricsTranslationDisabled,
                isTranslating = isTranslatingLyrics,
                isTranslationDisabled = isLyricsTranslationDisabled,
                onToggleTranslate = { translateLyricsEnabled = !translateLyricsEnabled },
                onSeekTo = { ms -> playerConnection.seekTo(ms) },
                onTogglePlayPause = { playerConnection.togglePlayPause() },
                onSkipNext = { playerConnection.skipToNext() },
                onSkipPrevious = { playerConnection.skipToPrevious() },
                onToggleLike = { SongLikeState.toggleLike(song) },
                hasMusicVideo = hasMusicVideo && !settings.veloceDataSaverDisableVideo,
                isVideoModeActive = isVideoModeActive && !settings.veloceDataSaverDisableVideo,
                isVideoModeResolving = isVideoModeResolving && !settings.veloceDataSaverDisableVideo,
                onSelectVideoMode = { wantVideo ->
                    if (!settings.veloceDataSaverDisableVideo) {
                        userWantsVideoMode = wantVideo
                        consecutiveVideoSkips = 0
                        playerConnection.setVideoMode(wantVideo)
                    }
                },
                videoAspectRatio = videoAspectRatio,
                videoSurfaceSlot = { slotMod, slotCorner ->
                    if (isFullscreenLyrics) {
                        VeloceVideoSurface(
                            player = activeVideoPlayer,
                            artworkUrl = song.displayThumbnailUrl,
                            cornerRadius = slotCorner,
                            cropToFill = true,
                            rebindKey = Triple(song.id, isVideoModeActive, true),
                            onTextureViewChanged = { videoTextureView = it },
                            onVideoAspectRatioChanged = { ratio ->
                                if (ratio != null && ratio.isFinite() && ratio > 0.2f) {
                                    videoAspectRatio = ratio
                                }
                            },
                            modifier = slotMod,
                        )
                    } else {
                        AsyncImage(
                            model = song.displayThumbnailUrl,
                            contentDescription = song.title,
                            contentScale = ContentScale.Crop,
                            modifier = slotMod,
                        )
                    }
                },
                baseThemeState = playerThemeState,
                onExit = { isFullscreenLyrics = false },
            )
        }

        if (isDrivingMode) {
            VeloceDrivingModeOverlay(
                song = song,
                isPlaying = isPlaying,
                liked = liked,
                currentPosition = currentPosition,
                duration = duration,
                primaryColor = primaryColor,
                onTogglePlayPause = { playerConnection.togglePlayPause() },
                onSkipNext = { playerConnection.skipToNext() },
                onSkipPrevious = { playerConnection.skipToPrevious() },
                onToggleLike = { SongLikeState.toggleLike(song) },
                onExit = { isDrivingMode = false },
            )
        }
    }
}

@Composable
private fun CompactCoverHeaderBar(
    song: SongItem,
    isPlaying: Boolean,
    onTogglePlayPause: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = song.displayThumbnailUrl,
            contentDescription = song.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = song.artists.joinToString(", ") { it.name }.ifBlank { "-" },
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.74f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier =
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(onClick = onTogglePlayPause),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isPlaying) VeloceIcons.Pause else VeloceIcons.Play,
                contentDescription = null,
                tint = Color(0xFF090C10),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
internal fun VeloceSeekBar(
    progress: Float,
    accentColor: Color,
    thumbColor: Color,
    seekBarStyle: com.metrolist.shared.ui.theme.VeloceSeekBarStyle,
    gradientMode: VeloceSeekBarGradientMode = VeloceSeekBarGradientMode.ELASTIC_LIVE,
    shimmerEnabled: Boolean = false,
    onScrub: (Float) -> Unit,
    onScrubFinished: (Float) -> Unit,
    onScrubCancel: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var dragFrac by remember { mutableStateOf<Float?>(null) }
    val dragging = dragFrac != null
    val displayFrac = (dragFrac ?: progress).coerceIn(0f, 1f)
    val latestOnScrub by androidx.compose.runtime.rememberUpdatedState(onScrub)
    val latestOnScrubFinished by androidx.compose.runtime.rememberUpdatedState(onScrubFinished)
    val latestOnScrubCancel by androidx.compose.runtime.rememberUpdatedState(onScrubCancel)
    val thumbless = seekBarStyle == com.metrolist.shared.ui.theme.VeloceSeekBarStyle.THUMBLESS
    val shimmerOffset by rememberInfiniteTransition(label = "seekShimmer").animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Restart),
        label = "seekShimmerPos",
    )
    val trackHeight by animateDpAsState(
        targetValue =
            when {
                thumbless && dragging -> 9.dp
                thumbless -> 6.dp
                dragging -> 6.dp
                else -> 4.dp
            },
        label = "seekTrack",
    )
    val thumbRadius by animateDpAsState(targetValue = if (dragging) 7.dp else 5.5.dp, label = "seekThumb")

    Box(
        modifier =
            modifier
                .height(30.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val frac = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        latestOnScrubFinished(frac)
                    }
                }.pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            val frac = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                            dragFrac = frac
                            latestOnScrub(frac)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val frac = (change.position.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                            dragFrac = frac
                            latestOnScrub(frac)
                        },
                        onDragEnd = {
                            val finalFrac = dragFrac ?: progress
                            dragFrac = null
                            latestOnScrubFinished(finalFrac.coerceIn(0f, 1f))
                        },
                        onDragCancel = {
                            dragFrac = null
                            latestOnScrubCancel()
                        },
                    )
                },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(18.dp)) {
            val cy = size.height / 2f
            val hPx = trackHeight.toPx()
            val top = cy - hPx / 2f
            val r = hPx / 2f
            val activeW = (size.width * displayFrac)

            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f),
                topLeft = Offset(0f, top),
                size = Size(size.width, hPx),
                cornerRadius = CornerRadius(r, r),
            )
            if (activeW > 0f) {
                val endX =
                    if (gradientMode == VeloceSeekBarGradientMode.ELASTIC_LIVE) {
                        activeW.coerceAtLeast(1f)
                    } else {
                        size.width.coerceAtLeast(1f)
                    }
                val midColor = lerp(Color.White, accentColor, 0.48f)
                drawRoundRect(
                    brush =
                        Brush.horizontalGradient(
                            colors = listOf(Color.White, midColor, accentColor),
                            startX = 0f,
                            endX = endX,
                        ),
                    topLeft = Offset(0f, top),
                    size = Size(activeW, hPx),
                    cornerRadius = CornerRadius(r, r),
                )
                if (shimmerEnabled && activeW > 12f) {
                    val centerX = shimmerOffset * activeW
                    val span = (activeW * 0.35f).coerceAtLeast(24f)
                    drawRoundRect(
                        brush =
                            Brush.horizontalGradient(
                                colors =
                                    listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.42f),
                                        Color.Transparent,
                                    ),
                                startX = centerX - span,
                                endX = centerX + span,
                            ),
                        topLeft = Offset(0f, top),
                        size = Size(activeW, hPx),
                        cornerRadius = CornerRadius(r, r),
                    )
                }
            }
            if (!thumbless) {
                drawCircle(
                    color = thumbColor,
                    radius = thumbRadius.toPx(),
                    center = Offset(activeW, cy),
                )
            }
        }
    }
}

@Composable
private fun PlayerBottomTogglePill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    themeState: VeloceThemeState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .height(42.dp)
                .veloceSurface(shape = CircleShape, elevated = false, state = themeState)
                .background(if (selected) accentColor.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f))
                .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) accentColor else Color.White,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) accentColor else Color.White,
            maxLines = 1,
            modifier = Modifier.veloceLimitedMarquee(enabled = true, iterations = 2),
        )
    }
}

@Composable
internal fun VeloceIntegratedLyricsView(
    song: SongItem,
    isPlaying: Boolean,
    isVideoModeActive: Boolean = false,
    currentPositionMs: Long,
    primaryCoverColor: Color,
    playerThemeState: com.metrolist.shared.ui.theme.VeloceThemeState,
    horizontalPadding: Dp = 20.dp,
    transparentCard: Boolean = false,
    translateEnabled: Boolean = false,
    onTranslatingChanged: (Boolean) -> Unit = {},
    onTranslationDisabledChanged: (Boolean) -> Unit = {},
    onSeekTo: (Long) -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val settings = Settings.shared
    val playerConnection = LocalPlayerConnection.current
    val playbackResource by playerConnection?.currentPlaybackResource?.collectAsState()
        ?: remember { mutableStateOf(null) }
    val lyricsClient: LyricsClient = koinInject()
    val lyricsRepository: LyricsRepository = koinInject()
    val isVideoContext = isVideoModeActive || song.isVideoSong
    val activeVideoId = playbackResource?.takeIf { it.videoId == song.id }?.musicVideoId
    val videoPositionMap = playbackResource?.takeIf { it.videoId == song.id }?.musicVideoPositionMap
    val cachedInitial = remember(song.id, isVideoContext, activeVideoId, videoPositionMap != null) {
        VeloceLyricsCache.get(song, isVideoContext, activeVideoId, hasPositionMap = videoPositionMap != null)
    }
    var loading by remember(song.id, isVideoContext, activeVideoId, videoPositionMap != null) { mutableStateOf(cachedInitial == null) }
    var parsedLyrics by remember(song.id, isVideoContext, activeVideoId, videoPositionMap != null) {
        mutableStateOf(cachedInitial ?: VeloceLyricsData(emptyList(), false))
    }
    var translatedLines by remember(song.id) { mutableStateOf<List<String>?>(null) }
    val resolvedTargetLang =
        remember(settings.veloceLyricsTargetLang, settings.appLanguage) {
            val explicit = settings.veloceLyricsTargetLang
            if (explicit.isNotBlank() && !explicit.equals("AUTO", ignoreCase = true)) {
                explicit.substringBefore('-').lowercase()
            } else {
                val appLang = settings.appLanguage
                if (appLang.isNotBlank() && appLang != AppLocale.SYSTEM) {
                    appLang.substringBefore('-').lowercase()
                } else {
                    AppLocale.systemLocale(context).language.substringBefore('-').lowercase()
                }
            }
        }
    val excludedLangsRaw = settings.veloceLyricsExcludedLangs
    val excludedLangs = remember(excludedLangsRaw) { settings.getVeloceLyricsExcludedLangs() }
    val translationFailedMsg = stringResource(Res.string.veloce_translation_failed)

    LaunchedEffect(song.id, isVideoContext, activeVideoId, videoPositionMap) {
        val hit = VeloceLyricsCache.get(song, isVideoContext, activeVideoId, hasPositionMap = videoPositionMap != null)
        if (hit != null) {
            parsedLyrics = hit
            loading = false
            return@LaunchedEffect
        }
        loading = true
        translatedLines = null
        val fetched =
            VeloceLyricsCache.prefetch(
                lyricsClient = lyricsClient,
                song = song,
                isVideoContext = isVideoContext,
                lyricsRepository = lyricsRepository,
                musicVideoId = activeVideoId,
                positionMap = videoPositionMap,
            )
        parsedLyrics = fetched
        loading = false
    }

    LaunchedEffect(song.id, parsedLyrics.lines.size, excludedLangsRaw, resolvedTargetLang) {
        if (parsedLyrics.lines.isEmpty()) {
            onTranslationDisabledChanged(false)
            return@LaunchedEffect
        }
        val detected =
            VeloceLyricsTranslator.detectLanguages(
                songId = song.id,
                lines = parsedLyrics.lines.map { it.text },
            )
        val skipSet = excludedLangs + resolvedTargetLang
        val purelyExcluded = detected.isNotEmpty() && detected.all { it in skipSet }
        onTranslationDisabledChanged(purelyExcluded)
    }

    LaunchedEffect(song.id, translateEnabled, parsedLyrics.lines.size, resolvedTargetLang) {
        if (!translateEnabled || parsedLyrics.lines.isEmpty()) {
            onTranslatingChanged(false)
            return@LaunchedEffect
        }
        val cached = VeloceLyricsTranslator.getCached(song.id, resolvedTargetLang)
        if (cached != null) {
            translatedLines = cached
            onTranslatingChanged(false)
            return@LaunchedEffect
        }
        onTranslatingChanged(true)
        val result =
            VeloceLyricsTranslator.translateLines(
                songId = song.id,
                lines = parsedLyrics.lines.map { it.text },
                targetLang = resolvedTargetLang,
            )
        onTranslatingChanged(false)
        if (result != null) {
            translatedLines = result
        } else {
            Toast.makeText(context, translationFailedMsg, Toast.LENGTH_SHORT).show()
        }
    }

    val cardBg = lerp(primaryCoverColor, Color(0xFF101318), 0.22f)
    val effectiveCardBg = lerp(playerThemeState.cardColor, cardBg, 0.42f)
    val contrastText =
        if (transparentCard || playerThemeState.isDark) {
            Color.White
        } else if (effectiveCardBg.luminance() > 0.55f) {
            Color(0xFF0A0D12)
        } else {
            Color.White
        }
    val contrastSub = contrastText.copy(alpha = 0.72f)

    val listState = rememberLazyListState()
    var viewportHeightPx by remember { mutableIntStateOf(0) }
    var selectedIndices by remember(song.id) { mutableStateOf<Set<Int>>(emptySet()) }
    var showShareSheet by remember(song.id) { mutableStateOf(false) }

    val smoothPosMs =
        rememberSmoothPlaybackPositionMs(
            reportedPositionMs = currentPositionMs,
            isPlaying = isPlaying,
            realtimePositionProvider = playerConnection?.let { conn -> { conn.currentPositionMs() } },
        )
    val syncOffsetMs = VeloceLyricsOffsetStore.get(song.id, isVideoContext)
    val effectivePosMs = (smoothPosMs + syncOffsetMs).coerceAtLeast(0L)
    val lyricsAlign = settings.veloceFullscreenLyricsAlign
    val isCentered = lyricsAlign == VeloceFullscreenLyricsAlign.CENTER
    val fontScale = settings.veloceFullscreenFontScale.coerceIn(0.75f, 1.45f)
    val textAnim = settings.veloceFullscreenTextAnim
    val glowIntensity = settings.veloceFullscreenGlowIntensity.coerceIn(0f, 1f)
    val inactiveAlpha = settings.veloceFullscreenInactiveAlpha.coerceIn(0.12f, 0.75f)
    val spotlightOnly = settings.veloceFullscreenPreset == VeloceFullscreenPreset.SPOTLIGHT
    val lyricsFontStyle = settings.veloceLyricsFontStyle
    val depthBlurEnabled = settings.veloceFullscreenDepthBlur && !settings.veloceBatterySaverEnabled
    val isKaraoke = textAnim == VeloceFullscreenTextAnim.KARAOKE_GLOW
    val karaokeWordHighlight = isKaraoke && !settings.veloceBatterySaverEnabled
    val karaokeAccent = primaryCoverColor.takeIf { it.luminance() > 0.25f } ?: contrastText
    var syncControlsExpanded by remember(song.id, isVideoContext) { mutableStateOf(false) }

    val activeIdx =
        if (parsedLyrics.isSynced) {
            VeloceLyricsParser.activeLineIndex(parsedLyrics.lines, effectivePosMs)
        } else {
            -1
        }
    val viewportDp = with(density) { viewportHeightPx.toDp() }
    val edgePad = (viewportDp * 0.42f).coerceAtLeast(36.dp)
    val edgePadPx = with(density) { edgePad.roundToPx() }

    LaunchedEffect(activeIdx, viewportHeightPx, parsedLyrics.lines.size, translateEnabled, translatedLines != null) {
        if (activeIdx >= 0 && selectedIndices.isEmpty() && viewportHeightPx > 0) {
            val itemH =
                listState.layoutInfo.visibleItemsInfo
                    .firstOrNull { it.index == activeIdx }
                    ?.size
                    ?: with(density) { (if (translateEnabled && translatedLines != null) 70.dp else 46.dp).roundToPx() }
            val centerOffset = edgePadPx - ((viewportHeightPx - itemH) / 2)
            listState.animateScrollToItem(index = activeIdx, scrollOffset = centerOffset)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onSizeChanged { viewportHeightPx = it.height }
                    .then(
                        if (transparentCard) {
                            Modifier.clip(RoundedCornerShape(16.dp)).background(Color.Black.copy(alpha = 0.16f))
                        } else {
                            Modifier
                                .veloceSurface(shape = RoundedCornerShape(18.dp), elevated = false, state = playerThemeState)
                                .background(cardBg.copy(alpha = 0.42f))
                        },
                    ),
            contentAlignment = Alignment.Center,
        ) {
            when {
                loading -> CircularProgressIndicator(color = contrastText)
                parsedLyrics.lines.isNotEmpty() -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = edgePad, bottom = edgePad),
                        verticalArrangement = Arrangement.spacedBy((14f * fontScale).dp),
                    ) {
                        itemsIndexed(parsedLyrics.lines, key = { idx, line -> "${idx}_${line.startMs ?: -1}" }) { idx, line ->
                            val isActive = parsedLyrics.isSynced && idx == activeIdx
                            val isSelected = idx in selectedIndices
                            val distance = if (activeIdx >= 0) abs(idx - activeIdx) else 0
                            val lineAlpha by animateFloatAsState(
                                targetValue =
                                    when {
                                        !parsedLyrics.isSynced -> 0.90f
                                        isActive || isSelected -> 1f
                                        spotlightOnly && distance > 1 -> (inactiveAlpha * 0.35f).coerceIn(0.06f, 0.24f)
                                        else -> inactiveAlpha
                                    },
                                animationSpec = tween(240),
                                label = "intLineAlpha",
                            )
                            val lineScale by animateFloatAsState(
                                targetValue =
                                    when {
                                        settings.veloceBatterySaverEnabled || !isActive -> 1f
                                        textAnim == VeloceFullscreenTextAnim.SCALE_POP -> 1.045f
                                        textAnim == VeloceFullscreenTextAnim.KARAOKE_GLOW -> 1.03f
                                        else -> 1f
                                    },
                                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = 320f),
                                label = "intLineScale",
                            )
                            val slideOffset by animateDpAsState(
                                targetValue =
                                    if (!settings.veloceBatterySaverEnabled && isActive && textAnim == VeloceFullscreenTextAnim.FLUID_SLIDE && !isCentered) {
                                        9.dp
                                    } else {
                                        0.dp
                                    },
                                animationSpec = spring(dampingRatio = 0.78f, stiffness = 300f),
                                label = "intLineSlide",
                            )
                            val translated = if (translateEnabled) translatedLines?.getOrNull(idx)?.takeIf { it.isNotBlank() && !it.equals(line.text, ignoreCase = true) } else null
                            val toggleSelect: () -> Unit = {
                                selectedIndices =
                                    if (isSelected) {
                                        selectedIndices - idx
                                    } else if (selectedIndices.size < 4) {
                                        selectedIndices + idx
                                    } else {
                                        selectedIndices
                                    }
                            }
                            val blurDp by animateDpAsState(
                                targetValue =
                                    if (depthBlurEnabled && parsedLyrics.isSynced && !isActive && !isSelected) {
                                        (distance.coerceAtMost(3) * 0.9f).dp
                                    } else {
                                        0.dp
                                    },
                                animationSpec = tween(260),
                                label = "intLineBlur",
                            )
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .then(if (blurDp > 0.1.dp) Modifier.blur(blurDp) else Modifier)
                                        .graphicsLayer {
                                            translationX = slideOffset.toPx()
                                            scaleX = lineScale
                                            scaleY = lineScale
                                            alpha = if (isActive || isSelected) 1f else lineAlpha
                                        },
                                horizontalAlignment = if (isCentered) Alignment.CenterHorizontally else Alignment.Start,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, if (isCentered) Alignment.CenterHorizontally else Alignment.Start),
                                ) {
                                    if (isSelected) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(primaryCoverColor),
                                        )
                                    }
                                    VeloceKaraokeLineText(
                                        line = line,
                                        positionMs = effectivePosMs,
                                        isActive = isActive,
                                        isSelected = isSelected,
                                        isSynced = parsedLyrics.isSynced,
                                        wordByWordEnabled = karaokeWordHighlight,
                                        fontSize = ((if (isActive) 22f else 18f) * fontScale).sp,
                                        lineHeight = ((if (isActive) 30f else 26f) * fontScale).sp,
                                        fontWeight = if (isActive || isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        activeColor = if (isKaraoke) karaokeAccent else contrastText,
                                        pastColor = if (isKaraoke) karaokeAccent.copy(alpha = 0.94f) else contrastText.copy(alpha = 0.94f),
                                        upcomingColor = contrastText.copy(alpha = 0.34f),
                                        inactiveColor = if (!parsedLyrics.isSynced) contrastText else contrastText.copy(alpha = lineAlpha),
                                        glowColor = karaokeAccent,
                                        glowIntensity = if (isSelected) 0.95f else glowIntensity,
                                        centered = isCentered,
                                        fontStyle = lyricsFontStyle,
                                        onClick = {
                                            if (selectedIndices.isNotEmpty()) {
                                                toggleSelect()
                                            } else if (line.startMs != null) {
                                                onSeekTo((line.startMs - syncOffsetMs).coerceAtLeast(0L))
                                            }
                                        },
                                        onLongClick = toggleSelect,
                                    )
                                }
                                if (translated != null) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = translated,
                                        fontSize = ((if (isActive) 14.5f else 13f) * fontScale).sp,
                                        lineHeight = ((if (isActive) 20f else 18f) * fontScale).sp,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = if (isCentered) TextAlign.Center else TextAlign.Start,
                                        color =
                                            when {
                                                isSelected -> primaryCoverColor
                                                !parsedLyrics.isSynced -> contrastText.copy(alpha = 0.72f)
                                                isActive -> karaokeAccent
                                                else -> contrastText.copy(alpha = (lineAlpha * 0.85f).coerceIn(0.18f, 0.75f))
                                            },
                                        modifier =
                                            Modifier.clickable(
                                                enabled = parsedLyrics.isSynced && line.startMs != null,
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                            ) {
                                                line.startMs?.let { onSeekTo((it - syncOffsetMs).coerceAtLeast(0L)) }
                                            },
                                    )
                                }
                            }
                        }
                    }
                    if (parsedLyrics.isSynced) {
                        Box(
                            modifier =
                                Modifier
                                    .align(Alignment.TopStart)
                                    .padding(start = 10.dp, top = 10.dp),
                        ) {
                            if (syncControlsExpanded || syncOffsetMs != 0L) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    VeloceLyricsSyncControlsPill(
                                        offsetMs = syncOffsetMs,
                                        isVideoRetimed = parsedLyrics.isVideoRetimed,
                                        themeState = playerThemeState,
                                        onNudge = { delta -> VeloceLyricsOffsetStore.nudge(song.id, isVideoContext, delta) },
                                        onReset = {
                                            VeloceLyricsOffsetStore.reset(song.id, isVideoContext)
                                            syncControlsExpanded = false
                                        },
                                    )
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xB80C1018))
                                                .clickable { syncControlsExpanded = false },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(VeloceIcons.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                    }
                                }
                            } else {
                                Row(
                                    modifier =
                                        Modifier
                                            .clip(CircleShape)
                                            .background(Color(0x990C1018))
                                            .clickable { syncControlsExpanded = true }
                                            .padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = VeloceIcons.Timer,
                                        contentDescription = null,
                                        tint = if (parsedLyrics.isVideoRetimed) primaryCoverColor else Color.White.copy(alpha = 0.78f),
                                        modifier = Modifier.size(14.dp),
                                    )
                                    if (parsedLyrics.isVideoRetimed) {
                                        Text(
                                            text = "MV",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = primaryCoverColor,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (selectedIndices.isNotEmpty()) {
                        Row(
                            modifier =
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 14.dp)
                                    .veloceSurface(shape = CircleShape, elevated = true, state = playerThemeState)
                                    .background(primaryCoverColor.copy(alpha = 0.32f))
                                    .clickable { showShareSheet = true }
                                    .padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = VeloceIcons.Share,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(Res.string.veloce_share_lyric_card),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                modifier = Modifier.veloceLimitedMarquee(enabled = true, iterations = 2),
                            )
                        }
                    }
                }
                else -> {
                    Text(
                        text = stringResource(Res.string.veloce_no_lyrics),
                        style = MaterialTheme.typography.bodyLarge,
                        color = contrastSub,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp),
                    )
                }
            }
        }
    }

    if (showShareSheet && selectedIndices.isNotEmpty()) {
        val chosen = selectedIndices.sorted().mapNotNull { parsedLyrics.lines.getOrNull(it)?.text }
        if (chosen.isNotEmpty()) {
            VeloceLyricShareSheet(
                song = song,
                selectedLines = chosen,
                accentColor = primaryCoverColor,
                onDismiss = {
                    showShareSheet = false
                    selectedIndices = emptySet()
                },
            )
        }
    }
}

@Composable
private fun VeloceCommentsBottomSheet(
    commentsToken: String?,
    accentColor: Color,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var loading by remember(commentsToken) { mutableStateOf(true) }
    var comments by remember(commentsToken) { mutableStateOf<List<VeloceComment>>(emptyList()) }

    LaunchedEffect(commentsToken) {
        loading = true
        comments =
            if (!commentsToken.isNullOrBlank()) {
                VeloceCommentsApi.fetchComments(commentsToken)
            } else {
                emptyList()
            }
        loading = false
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF12151B),
        contentColor = Color.White,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().heightIn(min = 260.dp, max = 560.dp).padding(horizontal = 16.dp),
        ) {
            Text(
                text = stringResource(Res.string.veloce_comments_title),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 12.dp),
            )
            when {
                loading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = accentColor)
                    }
                }
                comments.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(160.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(Res.string.veloce_comments_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.65f),
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(comments, key = { it.id }) { c ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                AsyncImage(
                                    model = c.authorAvatar,
                                    contentDescription = c.author,
                                    contentScale = ContentScale.Crop,
                                    modifier =
                                        Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.12f)),
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = c.author,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White.copy(alpha = 0.85f),
                                        )
                                        if (c.publishedTime.isNotBlank()) {
                                            Text(
                                                text = c.publishedTime,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.50f),
                                            )
                                        }
                                    }
                                    Text(
                                        text = c.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White,
                                    )
                                    if (c.likeCount.isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                imageVector = VeloceIcons.ThumbUp,
                                                contentDescription = null,
                                                tint = Color.White.copy(alpha = 0.55f),
                                                modifier = Modifier.size(12.dp),
                                            )
                                            Text(
                                                text = c.likeCount,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.55f),
                                            )
                                        }
                                    }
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
internal fun VeloceAnimatedVisibility(
    visible: Boolean,
    enter: EnterTransition,
    exit: ExitTransition,
    modifier: Modifier = Modifier,
    content: @Composable AnimatedVisibilityScope.() -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = enter,
        exit = exit,
        content = content,
    )
}

private fun formatMillis(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "$min:${sec.toString().padStart(2, '0')}"
}

internal object VeloceLyricsCache {
    private val cache = ConcurrentHashMap<String, VeloceLyricsData>()

    private fun cacheKey(
        songId: String,
        isVideoContext: Boolean,
        musicVideoId: String? = null,
        hasPositionMap: Boolean = false,
    ): String = "$songId|v=$isVideoContext|mv=${musicVideoId.orEmpty()}|pm=$hasPositionMap"

    fun get(
        songId: String,
        isVideoContext: Boolean = false,
        musicVideoId: String? = null,
        hasPositionMap: Boolean = false,
    ): VeloceLyricsData? = cache[cacheKey(songId, isVideoContext, musicVideoId, hasPositionMap)]

    fun get(
        song: SongItem,
        isVideoContext: Boolean = song.isVideoSong,
        musicVideoId: String? = null,
        hasPositionMap: Boolean = false,
    ): VeloceLyricsData? = cache[cacheKey(song.id, isVideoContext, musicVideoId, hasPositionMap)]

    suspend fun prefetch(
        lyricsClient: LyricsClient,
        song: SongItem,
        isVideoContext: Boolean = song.isVideoSong,
        lyricsRepository: LyricsRepository? = null,
        musicVideoId: String? = null,
        positionMap: CounterpartPositionMap? = null,
    ): VeloceLyricsData {
        val key = cacheKey(song.id, isVideoContext, musicVideoId, hasPositionMap = positionMap != null)
        cache[key]?.let { return it }

        val artistName = song.artists.joinToString(", ") { it.name }
        val durationMs = song.duration?.let { if (it in 1L..10_000L) it * 1000L else it }
        // Reuse already-fetched audio lyrics when available so switching Song <-> Video is instant and consistent
        val audioKey = cacheKey(song.id, isVideoContext = false)
        val baseAudioLyrics =
            cache[audioKey] ?: run {
                val raw =
                    withContext(Dispatchers.IO) {
                        runCatching {
                            lyricsClient.getLyrics(
                                title = song.title,
                                artist = artistName,
                                duration = durationMs,
                                album = song.album?.name,
                                videoId = song.id,
                                isVideoContext = false,
                            )?.lyrics
                        }.getOrNull()
                    }
                val parsedAudio =
                    if (!raw.isNullOrBlank()) {
                        VeloceLyricsParser.parse(raw, songTitle = song.title, artistName = artistName)
                    } else {
                        VeloceLyricsData(emptyList(), false)
                    }
                if (parsedAudio.lines.isNotEmpty()) {
                    cache[audioKey] = parsedAudio
                }
                parsedAudio
            }

        var parsed = baseAudioLyrics

        // When playing a music video, lock lyrics onto the video's exact timeline:
        // 1) Instant 0ms frame-exact CounterpartPositionMap (official YouTube ATV <-> OMV offset map)
        // 2) Fallback to MusicVideoLyricsRetimer (Unison / YouTube transcript alignment) using the real musicVideoId
        if (isVideoContext && parsed.isSynced && parsed.mlxDocument != null) {
            if (positionMap != null && positionMap.segments.isNotEmpty()) {
                val mappedDoc = MusicVideoLyricsRetimer.retimeLyricsWithPositionMap(parsed.mlxDocument!!, positionMap)
                parsed =
                    VeloceLyricsParser.fromMlxDocument(
                        doc = mappedDoc,
                        isVideoRetimed = true,
                        songTitle = song.title,
                        artistName = artistName,
                    )
            } else if (lyricsRepository != null) {
                val retimedDoc =
                    withContext(Dispatchers.IO) {
                        runCatching {
                            lyricsRepository.getRetimedMvLyrics(
                                videoId = musicVideoId ?: song.id,
                                richLyrics = parsed.mlxDocument!!,
                                title = song.title,
                                artist = artistName,
                                duration = durationMs,
                                album = song.album?.name,
                            )
                        }.getOrNull()
                    }
                if (retimedDoc != null && retimedDoc.lines.isNotEmpty()) {
                    parsed =
                        VeloceLyricsParser.fromMlxDocument(
                            doc = retimedDoc,
                            isVideoRetimed = true,
                            songTitle = song.title,
                            artistName = artistName,
                        )
                }
            }
        }

        cache[key] = parsed
        return parsed
    }
}

internal object VeloceLyricsTranslator {
    private val cache = ConcurrentHashMap<String, List<String>>()
    private val detectedLangCache = ConcurrentHashMap<String, Set<String>>()

    fun getCached(
        songId: String,
        targetLang: String,
    ): List<String>? = cache["${songId}_$targetLang"]

    suspend fun detectLanguages(
        songId: String,
        lines: List<String>,
    ): Set<String> {
        detectedLangCache[songId]?.let { return it }
        val nonBlank = lines.map { it.replace('\n', ' ').trim() }.filter { it.length >= 4 }
        if (nonBlank.isEmpty()) return emptySet()

        val samples =
            if (nonBlank.size <= 6) {
                listOf(nonBlank.joinToString("\n"))
            } else {
                listOf(
                    nonBlank.take(4).joinToString("\n"),
                    nonBlank.drop(nonBlank.size / 2).take(4).joinToString("\n"),
                    nonBlank.takeLast(4).joinToString("\n"),
                )
            }

        val detected =
            runCatching {
                coroutineScope {
                    samples
                        .map { sample ->
                            async(Dispatchers.IO) {
                                runCatching {
                                    val encoded = URLEncoder.encode(sample, "UTF-8")
                                    val url = URL("https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=en&dt=t&q=$encoded")
                                    val conn =
                                        (url.openConnection() as HttpURLConnection).apply {
                                            connectTimeout = 4500
                                            readTimeout = 4500
                                            setRequestProperty("User-Agent", "Mozilla/5.0")
                                        }
                                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                                    val root = JSONArray(body)
                                    root.optString(2).substringBefore('-').trim().lowercase().takeIf { it.isNotBlank() }
                                }.getOrNull()
                            }
                        }.awaitAll()
                        .filterNotNull()
                        .toSet()
                }
            }.getOrDefault(emptySet())

        if (detected.isNotEmpty()) {
            detectedLangCache[songId] = detected
        }
        return detected
    }

    suspend fun translateLines(
        songId: String,
        lines: List<String>,
        targetLang: String,
    ): List<String>? {
        val key = "${songId}_$targetLang"
        cache[key]?.let { return it }
        if (lines.isEmpty()) return emptyList()

        return runCatching {
            val out = MutableList(lines.size) { "" }
            val nonBlankIndices = lines.mapIndexedNotNull { idx, s -> if (s.isNotBlank()) idx else null }
            val chunkSize = 18
            val chunks = nonBlankIndices.chunked(chunkSize)
            val chunkResults =
                coroutineScope {
                    chunks.map { chunkIdx ->
                        async(Dispatchers.IO) {
                            val payload = chunkIdx.joinToString("\n") { lines[it].replace('\n', ' ').trim() }
                            val encoded = URLEncoder.encode(payload, "UTF-8")
                            val url = URL("https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=$targetLang&dt=t&q=$encoded")
                            val conn =
                                (url.openConnection() as HttpURLConnection).apply {
                                    connectTimeout = 6000
                                    readTimeout = 6000
                                    setRequestProperty("User-Agent", "Mozilla/5.0")
                                }
                            val body = conn.inputStream.bufferedReader().use { it.readText() }
                            val root = JSONArray(body)
                            val segments = root.getJSONArray(0)
                            val fullTranslated =
                                buildString {
                                    for (i in 0 until segments.length()) {
                                        append(segments.getJSONArray(i).optString(0, ""))
                                    }
                                }
                            chunkIdx to fullTranslated.split('\n')
                        }
                    }.awaitAll()
                }
            chunkResults.forEach { (chunkIdx, splitTranslated) ->
                chunkIdx.forEachIndexed { localIdx, origIdx ->
                    out[origIdx] = splitTranslated.getOrNull(localIdx)?.trim().orEmpty()
                }
            }
            cache[key] = out
            out
        }.getOrNull()
    }
}

@Composable
private fun VeloceDrivingModeOverlay(
    song: SongItem,
    isPlaying: Boolean,
    liked: Boolean,
    currentPosition: Long,
    duration: Long,
    primaryColor: Color,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onToggleLike: () -> Unit,
    onExit: () -> Unit,
) {
    val totalMs = duration.coerceAtLeast(1L)
    val progress = (currentPosition.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(Color(0xFF07090D))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            Row(
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        .clickable(onClick = onExit)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(VeloceIcons.Car, contentDescription = null, tint = primaryColor, modifier = Modifier.size(18.dp))
                Text(
                    text = stringResource(Res.string.veloce_exit_driving_mode),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            AsyncImage(
                model = song.displayThumbnailUrl,
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(180.dp).clip(RoundedCornerShape(22.dp)).background(Color.White.copy(alpha = 0.08f)),
            )
            Text(
                text = song.title,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = song.artists.joinToString(", ") { it.name }.ifBlank { "-" },
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f)),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth(progress)
                            .height(6.dp)
                            .background(primaryColor),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(74.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable(onClick = onSkipPrevious),
                contentAlignment = Alignment.Center,
            ) {
                Icon(VeloceIcons.SkipPrevious, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
            }
            Box(
                modifier =
                    Modifier
                        .size(94.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(onClick = onTogglePlayPause),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isPlaying) VeloceIcons.Pause else VeloceIcons.Play,
                    contentDescription = null,
                    tint = Color(0xFF090C10),
                    modifier = Modifier.size(46.dp),
                )
            }
            Box(
                modifier =
                    Modifier
                        .size(74.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable(onClick = onSkipNext),
                contentAlignment = Alignment.Center,
            ) {
                Icon(VeloceIcons.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
            }
        }

        Box(
            modifier =
                Modifier
                    .fillMaxWidth(0.65f)
                    .height(54.dp)
                    .clip(CircleShape)
                    .background(if (liked) primaryColor.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.10f))
                    .border(1.dp, if (liked) primaryColor else Color.White.copy(alpha = 0.18f), CircleShape)
                    .clickable(onClick = onToggleLike),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (liked) VeloceIcons.HeartFilled else VeloceIcons.Heart,
                contentDescription = null,
                tint = if (liked) primaryColor else Color.White,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}