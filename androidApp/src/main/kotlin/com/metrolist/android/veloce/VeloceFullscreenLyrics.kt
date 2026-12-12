package com.metrolist.android.veloce

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.view.WindowManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.android.extensions.findActivity
import com.metrolist.android.locale.AppLocale
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.shared.api.lyrics.LyricsClient
import com.metrolist.shared.repository.LyricsRepository
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.veloce_fs_exit
import com.metrolist.shared.generated.resources.veloce_fs_rotate
import com.metrolist.shared.generated.resources.veloce_mode_song
import com.metrolist.shared.generated.resources.veloce_mode_video
import com.metrolist.shared.generated.resources.veloce_no_lyrics
import com.metrolist.shared.generated.resources.veloce_translate_lyrics
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.model.isVideoSong
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.VeloceBackdrop
import com.metrolist.shared.ui.theme.VeloceFullscreenControlsAlign
import com.metrolist.shared.ui.theme.VeloceFullscreenControlsOrientation
import com.metrolist.shared.ui.theme.VeloceFullscreenCoverPlacement
import com.metrolist.shared.ui.theme.VeloceFullscreenLyricsAlign
import com.metrolist.shared.ui.theme.VeloceFullscreenPreset
import com.metrolist.shared.ui.theme.VeloceFullscreenTextAnim
import com.metrolist.shared.ui.theme.VeloceFullscreenVisualScene
import com.metrolist.shared.ui.theme.VeloceLyricsFontStyle
import com.metrolist.shared.ui.theme.VeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Resolves the effective [VeloceThemeState] for Full-Screen Ambient Lyrics,
 * respecting the optional "detach from app theme" toggle.
 */
fun resolveFullscreenLyricsTheme(
    baseThemeState: VeloceThemeState,
    settings: Settings = Settings.shared,
): VeloceThemeState =
    if (settings.veloceFullscreenCustomThemeEnabled) {
        baseThemeState.copy(
            autoThemeStyle = settings.veloceFullscreenAutoThemeStyle,
            surfaceStyle = settings.veloceFullscreenSurfaceStyle,
        )
    } else {
        baseThemeState
    }

/**
 * Full-screen distraction-free ambient lyrics overlay with screen-awake lock,
 * portrait/landscape rotation support, tap-to-reveal auto-hiding controls,
 * and Song/Video chip switch.
 */
@Composable
fun VeloceFullscreenLyricsOverlay(
    song: SongItem,
    isPlaying: Boolean,
    isLiked: Boolean,
    currentPositionMs: Long,
    durationMs: Long,
    translateEnabled: Boolean,
    isTranslating: Boolean,
    isTranslationDisabled: Boolean,
    onToggleTranslate: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onToggleLike: () -> Unit,
    hasMusicVideo: Boolean,
    isVideoModeActive: Boolean,
    isVideoModeResolving: Boolean,
    onSelectVideoMode: (Boolean) -> Unit,
    videoAspectRatio: Float,
    videoSurfaceSlot: @Composable (Modifier, Dp) -> Unit,
    baseThemeState: VeloceThemeState,
    onExit: () -> Unit,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val settings = Settings.shared
    val playerConnection = LocalPlayerConnection.current
    val playbackResource by playerConnection?.currentPlaybackResource?.collectAsState()
        ?: remember { mutableStateOf(null) }
    val lyricsClient: LyricsClient = koinInject()
    val lyricsRepository: LyricsRepository = koinInject()
    val isVideoContext = isVideoModeActive || song.isVideoSong
    val activeVideoId = playbackResource?.takeIf { it.videoId == song.id }?.musicVideoId
    val videoPositionMap = playbackResource?.takeIf { it.videoId == song.id }?.musicVideoPositionMap

    // Keep screen awake while in Full-Screen Ambient Lyrics mode
    DisposableEffect(activity) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Optional True Full-Screen: hide status & navigation bars while open
    DisposableEffect(activity, settings.veloceFullscreenImmersiveBars) {
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        if (controller != null && settings.veloceFullscreenImmersiveBars) {
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    BackHandler(onBack = onExit)

    val cachedInitial =
        remember(song.id, isVideoContext, activeVideoId, videoPositionMap != null) {
            VeloceLyricsCache.get(song, isVideoContext, activeVideoId, hasPositionMap = videoPositionMap != null)
        }
    var isLyricsLoading by remember(song.id, isVideoContext, activeVideoId, videoPositionMap != null) {
        mutableStateOf(cachedInitial == null)
    }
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

    LaunchedEffect(song.id, isVideoContext, activeVideoId, videoPositionMap) {
        val hit = VeloceLyricsCache.get(song, isVideoContext, activeVideoId, hasPositionMap = videoPositionMap != null)
        if (hit != null) {
            parsedLyrics = hit
            isLyricsLoading = false
        } else {
            isLyricsLoading = true
            parsedLyrics =
                VeloceLyricsCache.prefetch(
                    lyricsClient = lyricsClient,
                    song = song,
                    isVideoContext = isVideoContext,
                    lyricsRepository = lyricsRepository,
                    musicVideoId = activeVideoId,
                    positionMap = videoPositionMap,
                )
            isLyricsLoading = false
        }
    }

    LaunchedEffect(song.id, translateEnabled, parsedLyrics.lines.size, resolvedTargetLang) {
        if (!translateEnabled || parsedLyrics.lines.isEmpty()) {
            translatedLines = null
            return@LaunchedEffect
        }
        val cached = VeloceLyricsTranslator.getCached(song.id, resolvedTargetLang)
        if (cached != null) {
            translatedLines = cached
        } else {
            translatedLines =
                VeloceLyricsTranslator.translateLines(
                    songId = song.id,
                    lines = parsedLyrics.lines.map { it.text },
                    targetLang = resolvedTargetLang,
                )
        }
    }

    var controlsVisible by remember { mutableStateOf(false) }
    var interactionTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(controlsVisible, interactionTick) {
        if (controlsVisible) {
            delay(4_200L)
            controlsVisible = false
        }
    }

    val bumpTimer = { interactionTick++ }
    val themeState = resolveFullscreenLyricsTheme(baseThemeState, settings)
    val smoothPositionMs =
        rememberSmoothPlaybackPositionMs(
            reportedPositionMs = currentPositionMs,
            isPlaying = isPlaying,
            realtimePositionProvider = playerConnection?.let { conn -> { conn.currentPositionMs() } },
        )
    val syncOffsetMs = VeloceLyricsOffsetStore.get(song.id, isVideoContext)
    val effectiveLyricsPosMs = (smoothPositionMs + syncOffsetMs).coerceAtLeast(0L)

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(themeState.backgroundColor)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            controlsVisible = !controlsVisible
                            if (controlsVisible) bumpTimer()
                        },
                    )
                },
    ) {
        VeloceFullscreenLyricsStage(
            song = song,
            isPlaying = isPlaying,
            isLiked = isLiked,
            currentPositionMs = effectiveLyricsPosMs,
            durationMs = durationMs,
            lines = parsedLyrics.lines,
            isLyricsLoading = isLyricsLoading,
            translatedLines = if (translateEnabled) translatedLines else null,
            isSynced = parsedLyrics.isSynced,
            isLandscape = isLandscape,
            controlsVisible = controlsVisible,
            hasMusicVideo = hasMusicVideo,
            isVideoModeActive = isVideoModeActive,
            isVideoModeResolving = isVideoModeResolving,
            videoAspectRatio = videoAspectRatio,
            onSelectVideoMode = { want ->
                bumpTimer()
                onSelectVideoMode(want)
            },
            videoSurfaceSlot = videoSurfaceSlot,
            themeState = themeState,
            isPreview = false,
            onSeekTo = { ms ->
                bumpTimer()
                onSeekTo((ms - syncOffsetMs).coerceAtLeast(0L))
            },
            onTogglePlayPause = {
                bumpTimer()
                onTogglePlayPause()
            },
            onPausePlayback = {
                bumpTimer()
                if (playerConnection?.isPlaying?.value == true) {
                    playerConnection.togglePlayPause()
                }
            },
            onResumePlayback = {
                bumpTimer()
                playerConnection?.play()
            },
            onSkipNext = {
                bumpTimer()
                onSkipNext()
            },
            onSkipPrevious = {
                bumpTimer()
                onSkipPrevious()
            },
            onToggleLike = {
                bumpTimer()
                onToggleLike()
            },
            onToggleTranslate = {
                bumpTimer()
                onToggleTranslate()
            },
            isTranslating = isTranslating,
            isTranslationDisabled = isTranslationDisabled,
            translateEnabled = translateEnabled,
            onRotateClick = {
                bumpTimer()
                activity?.requestedOrientation =
                    if (isLandscape) {
                        ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    }
            },
            onExitClick = onExit,
        )

        AnimatedVisibility(
            visible = controlsVisible && parsedLyrics.isSynced,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180)),
            modifier =
                Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(start = 14.dp, top = 12.dp),
        ) {
            VeloceLyricsSyncControlsPill(
                offsetMs = syncOffsetMs,
                isVideoRetimed = parsedLyrics.isVideoRetimed,
                themeState = themeState,
                onNudge = { delta ->
                    bumpTimer()
                    VeloceLyricsOffsetStore.nudge(song.id, isVideoContext, delta)
                },
                onReset = {
                    bumpTimer()
                    VeloceLyricsOffsetStore.reset(song.id, isVideoContext)
                },
            )
        }
    }
}

/**
 * Shared stage renderer used by both the live Full-Screen Lyrics overlay and the
 * Settings live preview box so every preset, animation, and dock alignment matches 1:1.
 */
@Composable
fun VeloceFullscreenLyricsStage(
    song: SongItem,
    isPlaying: Boolean,
    isLiked: Boolean,
    currentPositionMs: Long,
    durationMs: Long = 180_000L,
    lines: List<VeloceLyricLine>,
    isLyricsLoading: Boolean = false,
    translatedLines: List<String>?,
    isSynced: Boolean,
    isLandscape: Boolean,
    controlsVisible: Boolean,
    hasMusicVideo: Boolean,
    isVideoModeActive: Boolean,
    isVideoModeResolving: Boolean,
    videoAspectRatio: Float,
    onSelectVideoMode: (Boolean) -> Unit,
    videoSurfaceSlot: (@Composable (Modifier, Dp) -> Unit)?,
    themeState: VeloceThemeState,
    isPreview: Boolean = false,
    onSeekTo: (Long) -> Unit = {},
    onTogglePlayPause: () -> Unit = {},
    onPausePlayback: () -> Unit = {},
    onResumePlayback: () -> Unit = {},
    onSkipNext: () -> Unit = {},
    onSkipPrevious: () -> Unit = {},
    onToggleLike: () -> Unit = {},
    onToggleTranslate: () -> Unit = {},
    isTranslating: Boolean = false,
    isTranslationDisabled: Boolean = false,
    translateEnabled: Boolean = false,
    onRotateClick: (() -> Unit)? = null,
    onExitClick: (() -> Unit)? = null,
) {
    val settings = Settings.shared
    val preset = settings.veloceFullscreenPreset
    val visualScene = settings.veloceFullscreenVisualScene
    val lyricsFontStyle = settings.veloceLyricsFontStyle
    val depthBlurEnabled = settings.veloceFullscreenDepthBlur && !settings.veloceBatterySaverEnabled
    val coverPlacement = settings.veloceFullscreenCoverPlacement
    val coverScale = settings.veloceFullscreenCoverScale.coerceIn(0.65f, 1.35f)
    val lyricsAlign = settings.veloceFullscreenLyricsAlign
    val fontScale = settings.veloceFullscreenFontScale.coerceIn(0.75f, 1.45f)
    val textAnim = settings.veloceFullscreenTextAnim
    val glowIntensity = settings.veloceFullscreenGlowIntensity.coerceIn(0f, 1f)
    val inactiveAlpha = settings.veloceFullscreenInactiveAlpha.coerceIn(0.12f, 0.75f)
    val controlsAlign = settings.veloceFullscreenControlsAlign
    val controlsOrientation = settings.veloceFullscreenControlsOrientation

    val uiScale = if (isPreview) 0.56f else 1f
    val showVideo = isVideoModeActive && videoSurfaceSlot != null
    val effectiveRatio by animateFloatAsState(
        targetValue = if (showVideo) videoAspectRatio.coerceIn(0.65f, 1.95f) else 1f,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 240f),
        label = "fsMediaRatio",
    )

    // Vinyl / Cassette rotation when VINYL_STAGE preset or VINYL_TURNTABLE / RETRO_CASSETTE visual scene is active
    val useTurntable = visualScene == VeloceFullscreenVisualScene.VINYL_TURNTABLE && !showVideo
    val useCassette = visualScene == VeloceFullscreenVisualScene.RETRO_CASSETTE && !showVideo
    val isVinylMode = (preset == VeloceFullscreenPreset.VINYL_STAGE || useTurntable) && !showVideo && !useCassette
    val vinylTransition = rememberInfiniteTransition(label = "fsVinylSpin")
    val vinylAngle by vinylTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 14_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "fsVinylAngle",
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // 1. Animated Backdrop + Selected Full-Screen Visual Ambiance Scene
        VeloceFullscreenVisualSceneBackdrop(
            scene = visualScene,
            artworkUrl = song.displayThumbnailUrl,
            isPlaying = isPlaying,
            themeState = themeState,
            isPreview = isPreview,
            modifier = Modifier.fillMaxSize(),
        )

        // Optional Background Cover / Video layer when coverPlacement == BACKGROUND
        if (coverPlacement == VeloceFullscreenCoverPlacement.BACKGROUND) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (showVideo && videoSurfaceSlot != null) {
                    videoSurfaceSlot(Modifier.fillMaxSize().alpha(0.45f), 0.dp)
                } else {
                    AsyncImage(
                        model = song.displayThumbnailUrl,
                        contentDescription = song.title,
                        contentScale = ContentScale.Crop,
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .blur(if (isPreview) 8.dp else 18.dp)
                                .alpha(0.38f),
                    )
                }
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.45f),
                                        Color.Black.copy(alpha = 0.62f),
                                        Color.Black.copy(alpha = 0.72f),
                                    ),
                                ),
                            ),
                )
            }
        }

        val safeTop = if (isPreview) 8.dp else 12.dp
        val safeBottom = if (isPreview) 8.dp else 18.dp
        val safeHoriz = if (isPreview) 10.dp else 20.dp

        val mediaBlock: @Composable (Dp) -> Unit = { maxCoverH ->
            val mediaH = (maxCoverH * coverScale).coerceIn(52.dp, maxCoverH * 1.25f)
            val mediaW =
                if (showVideo) {
                    (mediaH * effectiveRatio).coerceIn(mediaH * 0.75f, maxWidth * 0.84f)
                } else {
                    mediaH
                }
            val isVinyl = isVinylMode
            val cornerRadius by animateDpAsState(
                targetValue = if (isVinyl) mediaH / 2f else (14.dp * uiScale),
                animationSpec = spring(dampingRatio = 0.84f, stiffness = 260f),
                label = "fsCoverCorner",
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp * uiScale),
            ) {
                if (useTurntable) {
                    VeloceVinylTurntableView(
                        artworkUrl = song.displayThumbnailUrl,
                        title = song.title,
                        size = mediaH,
                        isPlaying = isPlaying && !settings.veloceBatterySaverEnabled,
                        rotationAngle = vinylAngle,
                        accentColor = themeState.accentColor,
                        showTonearm = true,
                        interactive = !isPreview,
                        currentPositionMs = currentPositionMs,
                        durationMs = durationMs,
                        onPauseForScratch = onPausePlayback,
                        onResumeFromScratch = onResumePlayback,
                        onScrubPosition = onSeekTo,
                    )
                } else if (useCassette) {
                    VeloceRetroCassetteView(
                        artworkUrl = song.displayThumbnailUrl,
                        title = song.title,
                        width = (mediaH * 1.48f).coerceAtMost(this@BoxWithConstraints.maxWidth * 0.86f),
                        height = (mediaH * 0.94f).coerceAtLeast(88.dp),
                        isPlaying = isPlaying && !settings.veloceBatterySaverEnabled,
                        rotationAngle = vinylAngle * 1.6f,
                        accentColor = themeState.accentColor,
                    )
                } else {
                    Box(
                        modifier =
                            Modifier
                                .width(mediaW)
                                .height(mediaH)
                                .shadow((16.dp * uiScale).coerceAtLeast(4.dp), RoundedCornerShape(cornerRadius))
                                .clip(RoundedCornerShape(cornerRadius))
                                .graphicsLayer {
                                    if (isVinyl && isPlaying && !settings.veloceBatterySaverEnabled) {
                                        rotationZ = vinylAngle
                                    }
                                },
                    ) {
                        if (showVideo && videoSurfaceSlot != null) {
                            videoSurfaceSlot(Modifier.fillMaxSize(), cornerRadius)
                        } else {
                            AsyncImage(
                                model = song.displayThumbnailUrl,
                                contentDescription = song.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        if (isVinyl) {
                            Box(
                                modifier =
                                    Modifier
                                        .align(Alignment.Center)
                                        .size((mediaH * 0.22f).coerceAtLeast(14.dp))
                                        .clip(CircleShape)
                                        .background(Color(0xFF0A0D12))
                                        .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                            )
                        }
                    }
                }
                Text(
                    text = song.title,
                    fontSize = (16f * uiScale).sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = song.artists.joinToString(", ") { it.name }.ifBlank { "-" },
                    fontSize = (12.5f * uiScale).sp,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }

        val lyricsBlock: @Composable (Modifier) -> Unit = { mod ->
            if (isLyricsLoading && lines.isEmpty()) {
                Box(modifier = mod, contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = themeState.accentColor,
                        strokeWidth = 2.4.dp,
                        modifier = Modifier.size(28.dp),
                    )
                }
            } else {
                VeloceFullscreenLyricsList(
                    lines = lines,
                    translatedLines = translatedLines,
                    isSynced = isSynced,
                    currentPositionMs = currentPositionMs,
                    accentColor = themeState.accentColor,
                    align = lyricsAlign,
                    fontScale = fontScale * uiScale,
                    textAnim = textAnim,
                    glowIntensity = glowIntensity,
                    inactiveAlpha = inactiveAlpha,
                    spotlightOnly = preset == VeloceFullscreenPreset.SPOTLIGHT,
                    depthBlurEnabled = depthBlurEnabled,
                    lyricsFontStyle = lyricsFontStyle,
                    isPreview = isPreview,
                    onSeekTo = onSeekTo,
                    modifier =
                        mod.then(
                            if (isPreview && controlsVisible && controlsOrientation == VeloceFullscreenControlsOrientation.HORIZONTAL) {
                                Modifier.padding(bottom = 36.dp)
                            } else {
                                Modifier
                            },
                        ),
                )
            }
        }

        val effectiveSideBySide =
            isLandscape || coverPlacement == VeloceFullscreenCoverPlacement.LEFT

        val contentMod =
            if (isPreview) {
                Modifier.fillMaxSize().padding(horizontal = safeHoriz, vertical = safeTop)
            } else {
                Modifier
                    .fillMaxSize()
                    .then(
                        if (settings.veloceFullscreenImmersiveBars) {
                            Modifier
                        } else {
                            Modifier.statusBarsPadding().navigationBarsPadding()
                        },
                    )
                    .padding(horizontal = safeHoriz, vertical = safeTop)
            }

        Box(modifier = contentMod) {
            if (lines.isEmpty() && !isLyricsLoading) {
                // Zen Ambient Showcase for instrumental / no-lyrics tracks
                val showcaseCoverMax =
                    if (isLandscape) {
                        (this@BoxWithConstraints.maxHeight * 0.54f).coerceIn(88.dp, 260.dp)
                    } else {
                        (this@BoxWithConstraints.maxWidth * 0.62f).coerceIn(112.dp, 290.dp)
                    }
                val showcaseHeight = (showcaseCoverMax * coverScale).coerceIn(88.dp, 310.dp)
                val showcaseWidth =
                    if (showVideo) {
                        (showcaseHeight * effectiveRatio).coerceIn(
                            showcaseHeight * 0.75f,
                            this@BoxWithConstraints.maxWidth * 0.86f,
                        )
                    } else {
                        showcaseHeight
                    }
                val isVinylShowcase = isVinylMode
                val showcaseCorner by animateDpAsState(
                    targetValue = if (isVinylShowcase) showcaseHeight / 2f else (18.dp * uiScale),
                    animationSpec = spring(dampingRatio = 0.84f, stiffness = 260f),
                    label = "fsShowcaseCorner",
                )
                val haloTransition = rememberInfiniteTransition(label = "fsShowcaseHalo")
                val haloPulse by haloTransition.animateFloat(
                    initialValue = 0.86f,
                    targetValue = 1.12f,
                    animationSpec =
                        infiniteRepeatable(
                            animation = tween(durationMillis = 3_200, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse,
                        ),
                    label = "fsShowcaseHaloScale",
                )
                val progressFrac =
                    if (durationMs > 0L) (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isPlaying && !settings.veloceBatterySaverEnabled) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(showcaseHeight * 1.18f)
                                        .graphicsLayer {
                                            scaleX = haloPulse
                                            scaleY = haloPulse
                                        }
                                        .blur(26.dp * uiScale)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(
                                                    themeState.accentColor.copy(alpha = 0.34f),
                                                    Color.Transparent,
                                                ),
                                            ),
                                            CircleShape,
                                        ),
                            )
                        }
                        if (useTurntable) {
                            VeloceVinylTurntableView(
                                artworkUrl = song.displayThumbnailUrl,
                                title = song.title,
                                size = showcaseHeight,
                                isPlaying = isPlaying && !settings.veloceBatterySaverEnabled,
                                rotationAngle = vinylAngle,
                                accentColor = themeState.accentColor,
                                showTonearm = true,
                                interactive = !isPreview,
                                currentPositionMs = currentPositionMs,
                                durationMs = durationMs,
                                onPauseForScratch = onPausePlayback,
                                onResumeFromScratch = onResumePlayback,
                                onScrubPosition = onSeekTo,
                            )
                        } else if (useCassette) {
                            VeloceRetroCassetteView(
                                artworkUrl = song.displayThumbnailUrl,
                                title = song.title,
                                width = (showcaseHeight * 1.48f).coerceAtMost(this@BoxWithConstraints.maxWidth * 0.88f),
                                height = (showcaseHeight * 0.94f).coerceAtLeast(108.dp),
                                isPlaying = isPlaying && !settings.veloceBatterySaverEnabled,
                                rotationAngle = vinylAngle * 1.6f,
                                accentColor = themeState.accentColor,
                            )
                        } else {
                            Box(
                                modifier =
                                    Modifier
                                        .width(showcaseWidth)
                                        .height(showcaseHeight)
                                        .shadow((20.dp * uiScale).coerceAtLeast(6.dp), RoundedCornerShape(showcaseCorner))
                                        .clip(RoundedCornerShape(showcaseCorner))
                                        .graphicsLayer {
                                            if (isVinylShowcase && isPlaying && !settings.veloceBatterySaverEnabled) rotationZ = vinylAngle
                                        },
                            ) {
                                if (showVideo && videoSurfaceSlot != null) {
                                    videoSurfaceSlot(Modifier.fillMaxSize(), showcaseCorner)
                                } else {
                                    AsyncImage(
                                        model = song.displayThumbnailUrl,
                                        contentDescription = song.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                if (isVinylShowcase) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .align(Alignment.Center)
                                                .size((showcaseHeight * 0.22f).coerceAtLeast(16.dp))
                                                .clip(CircleShape)
                                                .background(Color(0xFF0A0D12))
                                                .border(1.5.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp * uiScale))
                    Text(
                        text = song.title,
                        fontSize = (20f * uiScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                    Spacer(Modifier.height(4.dp * uiScale))
                    Text(
                        text = song.artists.joinToString(", ") { it.name }.ifBlank { "-" },
                        fontSize = (14f * uiScale).sp,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                    Spacer(Modifier.height(16.dp * uiScale))
                    // Ultra-thin minimal ambient progress line
                    Box(
                        modifier =
                            Modifier
                                .width((showcaseWidth * 0.78f).coerceAtLeast(110.dp))
                                .height((3.dp * uiScale).coerceAtLeast(2.dp))
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth(progressFrac.coerceIn(0.02f, 1f))
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(themeState.accentColor.copy(alpha = 0.9f)),
                        )
                    }
                }
            } else if (coverPlacement == VeloceFullscreenCoverPlacement.HIDDEN ||
                coverPlacement == VeloceFullscreenCoverPlacement.BACKGROUND
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment =
                        if (lyricsAlign == VeloceFullscreenLyricsAlign.CENTER) Alignment.CenterHorizontally else Alignment.Start,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp * uiScale),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp * uiScale),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                fontSize = (15f * uiScale).sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = song.artists.joinToString(", ") { it.name }.ifBlank { "-" },
                                fontSize = (12f * uiScale).sp,
                                color = Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    lyricsBlock(Modifier.weight(1f).fillMaxWidth())
                }
            } else if (effectiveSideBySide) {
                Row(
                    modifier = Modifier.fillMaxSize().animateContentSize(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp * uiScale),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.weight(0.42f).fillMaxHeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        mediaBlock((this@BoxWithConstraints.maxHeight * 0.46f).coerceIn(72.dp, 240.dp))
                    }
                    lyricsBlock(Modifier.weight(0.58f).fillMaxHeight())
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().animateContentSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp * uiScale),
                ) {
                    mediaBlock((this@BoxWithConstraints.maxHeight * 0.34f).coerceIn(96.dp, 248.dp))
                    lyricsBlock(Modifier.weight(1f).fillMaxWidth())
                }
            }

            // Floating Top Bar Overlay: Song | Video chip + Rotate/Exit buttons (never shifts cover or lyrics)
            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.92f),
                exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.92f),
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(),
            ) {
                val chipAlign =
                    if (isPreview || this@BoxWithConstraints.maxWidth < 350.dp) {
                        Alignment.CenterStart
                    } else {
                        Alignment.Center
                    }
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (hasMusicVideo || isVideoModeActive || isVideoModeResolving) {
                        VeloceVideoModeChipSwitch(
                            isVideoSelected = isVideoModeActive || isVideoModeResolving,
                            isResolving = isVideoModeResolving,
                            videoEnabled = hasMusicVideo,
                            themeState = themeState,
                            compact = isPreview,
                            onSelectVideo = onSelectVideoMode,
                            modifier = Modifier.align(chipAlign),
                        )
                    }
                    if (onRotateClick != null || onExitClick != null) {
                        Row(
                            modifier =
                                Modifier
                                    .align(Alignment.CenterEnd)
                                    .veloceSurface(shape = CircleShape, elevated = true, state = themeState)
                                    .padding(horizontal = 6.dp * uiScale, vertical = 4.dp * uiScale),
                            horizontalArrangement = Arrangement.spacedBy(4.dp * uiScale),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (onRotateClick != null) {
                                IconButton(
                                    onClick = onRotateClick,
                                    modifier = Modifier.size(36.dp * uiScale),
                                ) {
                                    Icon(
                                        imageVector = VeloceIcons.ScreenRotation,
                                        contentDescription = stringResource(Res.string.veloce_fs_rotate),
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp * uiScale),
                                    )
                                }
                            }
                            if (onExitClick != null) {
                                IconButton(
                                    onClick = onExitClick,
                                    modifier = Modifier.size(36.dp * uiScale),
                                ) {
                                    Icon(
                                        imageVector = VeloceIcons.FullscreenExit,
                                        contentDescription = stringResource(Res.string.veloce_fs_exit),
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp * uiScale),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Tap-to-reveal Floating Player Controls Dock (respects Left/Center/Right & Horizontal/Vertical without overlapping top buttons)
            val dockAlignment =
                when (controlsOrientation) {
                    VeloceFullscreenControlsOrientation.HORIZONTAL ->
                        when (controlsAlign) {
                            VeloceFullscreenControlsAlign.LEFT -> Alignment.BottomStart
                            VeloceFullscreenControlsAlign.CENTER -> Alignment.BottomCenter
                            VeloceFullscreenControlsAlign.RIGHT -> Alignment.BottomEnd
                        }
                    VeloceFullscreenControlsOrientation.VERTICAL ->
                        when (controlsAlign) {
                            VeloceFullscreenControlsAlign.LEFT -> Alignment.CenterStart
                            VeloceFullscreenControlsAlign.CENTER -> Alignment.BottomCenter
                            VeloceFullscreenControlsAlign.RIGHT -> Alignment.CenterEnd
                        }
                }
            val dockPadding =
                if (controlsOrientation == VeloceFullscreenControlsOrientation.VERTICAL) {
                    PaddingValues(top = 52.dp * uiScale, bottom = safeBottom)
                } else {
                    PaddingValues(bottom = safeBottom)
                }

            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.92f),
                exit = fadeOut(tween(220)) + scaleOut(targetScale = 0.92f),
                modifier = Modifier.align(dockAlignment).padding(dockPadding),
            ) {
                FullscreenControlsDock(
                    isPlaying = isPlaying,
                    isLiked = isLiked,
                    translateEnabled = translateEnabled,
                    isTranslating = isTranslating,
                    isTranslationDisabled = isTranslationDisabled,
                    orientation = controlsOrientation,
                    themeState = themeState,
                    uiScale = uiScale,
                    onSkipPrevious = onSkipPrevious,
                    onTogglePlayPause = onTogglePlayPause,
                    onSkipNext = onSkipNext,
                    onToggleLike = onToggleLike,
                    onToggleTranslate = onToggleTranslate,
                )
            }
        }
    }
}

@Composable
fun VeloceVideoModeChipSwitch(
    isVideoSelected: Boolean,
    isResolving: Boolean,
    themeState: VeloceThemeState,
    compact: Boolean = false,
    videoEnabled: Boolean = true,
    onSelectVideo: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hPad = if (compact) 8.dp else 10.dp
    val vPad = if (compact) 3.dp else 4.dp
    val fontSize = if (compact) 10.5.sp else 11.5.sp
    Row(
        modifier =
            modifier
                .veloceSurface(shape = CircleShape, elevated = true, state = themeState)
                .padding(2.5.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val songBg by animateColorAsState(
            targetValue = if (!isVideoSelected) themeState.accentColor else Color.Transparent,
            animationSpec = tween(180),
            label = "songChipBg",
        )
        val videoBg by animateColorAsState(
            targetValue = if (isVideoSelected) themeState.accentColor else Color.Transparent,
            animationSpec = tween(180),
            label = "videoChipBg",
        )
        Box(
            modifier =
                Modifier
                    .clip(CircleShape)
                    .background(songBg)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onSelectVideo(false) }
                    .padding(horizontal = hPad, vertical = vPad),
        ) {
            Text(
                text = stringResource(Res.string.veloce_mode_song),
                fontSize = fontSize,
                fontWeight = FontWeight.SemiBold,
                color = if (!isVideoSelected) themeState.onAccentColor else Color.White.copy(alpha = 0.85f),
            )
        }
        Row(
            modifier =
                Modifier
                    .clip(CircleShape)
                    .background(videoBg)
                    .alpha(if (videoEnabled || isVideoSelected || isResolving) 1f else 0.38f)
                    .clickable(
                        enabled = videoEnabled || isVideoSelected,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { onSelectVideo(true) }
                    .padding(horizontal = hPad, vertical = vPad),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isResolving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(11.dp),
                    strokeWidth = 1.6.dp,
                    color = if (isVideoSelected) themeState.onAccentColor else Color.White,
                )
            } else {
                Icon(
                    imageVector = VeloceIcons.Movie,
                    contentDescription = null,
                    tint = if (isVideoSelected) themeState.onAccentColor else Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(if (compact) 12.dp else 14.dp),
                )
            }
            Text(
                text = stringResource(Res.string.veloce_mode_video),
                fontSize = fontSize,
                fontWeight = FontWeight.SemiBold,
                color = if (isVideoSelected) themeState.onAccentColor else Color.White.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun FullscreenControlsDock(
    isPlaying: Boolean,
    isLiked: Boolean,
    translateEnabled: Boolean,
    isTranslating: Boolean,
    isTranslationDisabled: Boolean,
    orientation: VeloceFullscreenControlsOrientation,
    themeState: VeloceThemeState,
    uiScale: Float,
    onSkipPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleTranslate: () -> Unit,
) {
    val iconSize = (22.dp * uiScale).coerceAtLeast(14.dp)
    val playSize = (42.dp * uiScale).coerceAtLeast(26.dp)
    val btnSize = (38.dp * uiScale).coerceAtLeast(24.dp)
    val spacing = (6.dp * uiScale).coerceAtLeast(3.dp)

    val buttons: @Composable () -> Unit = {
        IconButton(onClick = onSkipPrevious, modifier = Modifier.size(btnSize)) {
            Icon(VeloceIcons.SkipPrevious, contentDescription = null, tint = Color.White, modifier = Modifier.size(iconSize))
        }
        Box(
            modifier =
                Modifier
                    .size(playSize)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(onClick = onTogglePlayPause),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isPlaying) VeloceIcons.Pause else VeloceIcons.Play,
                contentDescription = null,
                tint = Color(0xFF090C10),
                modifier = Modifier.size(iconSize),
            )
        }
        IconButton(onClick = onSkipNext, modifier = Modifier.size(btnSize)) {
            Icon(VeloceIcons.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(iconSize))
        }
        IconButton(onClick = onToggleLike, modifier = Modifier.size(btnSize)) {
            Icon(
                imageVector = if (isLiked) VeloceIcons.HeartFilled else VeloceIcons.Heart,
                contentDescription = null,
                tint = if (isLiked) themeState.accentColor else Color.White,
                modifier = Modifier.size(iconSize * 0.88f),
            )
        }
        IconButton(
            onClick = { if (!isTranslationDisabled) onToggleTranslate() },
            enabled = !isTranslationDisabled,
            modifier = Modifier.size(btnSize),
        ) {
            if (isTranslating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(iconSize * 0.72f),
                    strokeWidth = 1.8.dp,
                    color = themeState.accentColor,
                )
            } else {
                Icon(
                    imageVector = VeloceIcons.Translate,
                    contentDescription = stringResource(Res.string.veloce_translate_lyrics),
                    tint =
                        when {
                            isTranslationDisabled -> Color.White.copy(alpha = 0.35f)
                            translateEnabled -> themeState.accentColor
                            else -> Color.White
                        },
                    modifier = Modifier.size(iconSize * 0.85f),
                )
            }
        }
    }

    if (orientation == VeloceFullscreenControlsOrientation.HORIZONTAL) {
        Row(
            modifier =
                Modifier
                    .veloceSurface(shape = CircleShape, elevated = true, state = themeState)
                    .padding(horizontal = 10.dp * uiScale, vertical = 6.dp * uiScale),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            buttons()
        }
    } else {
        Column(
            modifier =
                Modifier
                    .veloceSurface(shape = RoundedCornerShape(28.dp * uiScale), elevated = true, state = themeState)
                    .padding(horizontal = 6.dp * uiScale, vertical = 10.dp * uiScale),
            verticalArrangement = Arrangement.spacedBy(spacing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            buttons()
        }
    }
}

@Composable
internal fun VeloceFullscreenLyricsList(
    lines: List<VeloceLyricLine>,
    translatedLines: List<String>?,
    isSynced: Boolean,
    currentPositionMs: Long,
    accentColor: Color,
    align: VeloceFullscreenLyricsAlign,
    fontScale: Float,
    textAnim: VeloceFullscreenTextAnim,
    glowIntensity: Float,
    inactiveAlpha: Float,
    spotlightOnly: Boolean,
    depthBlurEnabled: Boolean,
    lyricsFontStyle: VeloceLyricsFontStyle,
    isPreview: Boolean,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val listState = rememberLazyListState()
    var viewportHeightPx by remember { mutableIntStateOf(0) }
    val activeIdx =
        if (isSynced) {
            VeloceLyricsParser.activeLineIndex(lines, currentPositionMs)
        } else {
            -1
        }

    LaunchedEffect(activeIdx, isSynced, viewportHeightPx) {
        if (!isSynced || activeIdx < 0 || viewportHeightPx <= 0) return@LaunchedEffect
        val itemH =
            listState.layoutInfo.visibleItemsInfo
                .firstOrNull { it.index == activeIdx }
                ?.size
                ?: with(density) { 46.dp.roundToPx() }
        val edgePadPx = (viewportHeightPx * 0.34f).toInt()
        val scrollOffset = edgePadPx - ((viewportHeightPx - itemH) / 2)
        listState.animateScrollToItem(activeIdx, scrollOffset)
    }

    if (lines.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.veloce_no_lyrics),
                fontSize = (18f * fontScale).sp,
                color = Color.White.copy(alpha = 0.65f),
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    val textAlign = if (align == VeloceFullscreenLyricsAlign.CENTER) TextAlign.Center else TextAlign.Start
    val edgePadDp =
        if (viewportHeightPx > 0) {
            with(density) { (viewportHeightPx * 0.34f).toDp() }
        } else {
            90.dp
        }

    LazyColumn(
        state = listState,
        modifier = modifier.onSizeChanged { viewportHeightPx = it.height },
        contentPadding = PaddingValues(vertical = edgePadDp),
        verticalArrangement = Arrangement.spacedBy((16f * fontScale).dp),
    ) {
        itemsIndexed(lines, key = { i, line -> "${i}_${line.startMs ?: i}" }) { index, line ->
            val isActive = isSynced && index == activeIdx
            val distance = if (activeIdx >= 0) kotlin.math.abs(index - activeIdx) else 0
            val lineAlpha by animateFloatAsState(
                targetValue =
                    when {
                        !isSynced -> 0.88f
                        isActive -> 1f
                        spotlightOnly && distance > 1 -> (inactiveAlpha * 0.35f).coerceIn(0.05f, 0.25f)
                        else -> inactiveAlpha
                    },
                animationSpec = tween(260),
                label = "fsLineAlpha",
            )
            val lineScale by animateFloatAsState(
                targetValue =
                    when {
                        !isActive -> 1f
                        textAnim == VeloceFullscreenTextAnim.SCALE_POP -> 1.045f
                        textAnim == VeloceFullscreenTextAnim.KARAOKE_GLOW -> 1.03f
                        else -> 1f
                    },
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = 320f),
                label = "fsLineScale",
            )
            val slideOffset by animateDpAsState(
                targetValue =
                    if (isActive && textAnim == VeloceFullscreenTextAnim.FLUID_SLIDE && align == VeloceFullscreenLyricsAlign.START) {
                        10.dp
                    } else {
                        0.dp
                    },
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 300f),
                label = "fsLineSlide",
            )
            val isKaraoke = textAnim == VeloceFullscreenTextAnim.KARAOKE_GLOW
            val lineColor by animateColorAsState(
                targetValue =
                    when {
                        !isActive -> Color.White.copy(alpha = lineAlpha)
                        isKaraoke -> accentColor
                        else -> Color.White
                    },
                animationSpec = tween(260),
                label = "fsLineColor",
            )
            val blurDp by animateDpAsState(
                targetValue =
                    if (depthBlurEnabled && isSynced && !isActive) {
                        val factor = if (isPreview) 0.55f else 1f
                        ((distance.coerceAtMost(3) * 1.25f) * factor).dp
                    } else {
                        0.dp
                    },
                animationSpec = tween(260),
                label = "fsLineBlur",
            )
            val trans = translatedLines?.getOrNull(index)
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .then(if (blurDp > 0.1.dp) Modifier.blur(blurDp) else Modifier)
                        .graphicsLayer {
                            translationX = slideOffset.toPx()
                            scaleX = lineScale
                            scaleY = lineScale
                            alpha = if (isActive) 1f else lineAlpha
                        },
                horizontalAlignment = if (align == VeloceFullscreenLyricsAlign.CENTER) Alignment.CenterHorizontally else Alignment.Start,
            ) {
                VeloceKaraokeLineText(
                    line = line,
                    positionMs = currentPositionMs,
                    isActive = isActive,
                    isSelected = false,
                    isSynced = isSynced,
                    wordByWordEnabled = isKaraoke,
                    fontSize = ((if (isActive) 24f else 20f) * fontScale).sp,
                    lineHeight = ((if (isActive) 31f else 26f) * fontScale).sp,
                    fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                    activeColor = if (isKaraoke) accentColor else Color.White,
                    pastColor = if (isKaraoke) accentColor.copy(alpha = 0.94f) else Color.White,
                    upcomingColor = Color.White.copy(alpha = 0.34f),
                    inactiveColor = lineColor,
                    glowColor = accentColor,
                    glowIntensity = glowIntensity,
                    centered = align == VeloceFullscreenLyricsAlign.CENTER,
                    fontStyle = lyricsFontStyle,
                    onClick = { line.startMs?.let(onSeekTo) },
                )
                if (!trans.isNullOrBlank() && !trans.equals(line.text, ignoreCase = true)) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = trans,
                        fontSize = (14.5f * fontScale).sp,
                        color = if (isActive) accentColor.copy(alpha = 0.92f) else Color.White.copy(alpha = lineAlpha * 0.85f),
                        textAlign = textAlign,
                        modifier =
                            Modifier
                                .wrapContentWidth(
                                    align = if (align == VeloceFullscreenLyricsAlign.CENTER) Alignment.CenterHorizontally else Alignment.Start,
                                ).clickable(
                                    enabled = isSynced && line.startMs != null,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) { line.startMs?.let(onSeekTo) },
                    )
                }
            }
        }
    }
}

/**
 * Rich visual ambiance backdrop layered over the album-palette [VeloceBackdrop] for Full-Screen Mode.
 * Supports Classic, Aurora Mesh, Cosmic Starfield, Cinematic Grain, and Vinyl Turntable studio stage.
 */
@Composable
internal fun VeloceFullscreenVisualSceneBackdrop(
    scene: VeloceFullscreenVisualScene,
    artworkUrl: String?,
    isPlaying: Boolean,
    themeState: VeloceThemeState,
    isPreview: Boolean,
    modifier: Modifier = Modifier,
) {
    val batterySaver = Settings.shared.veloceBatterySaverEnabled
    val animate = isPlaying && !batterySaver

    Box(modifier = modifier) {
        VeloceBackdrop(
            artworkUrl = artworkUrl,
            isPlaying = isPlaying,
            state = themeState,
            modifier = Modifier.fillMaxSize(),
        )

        when (scene) {
            VeloceFullscreenVisualScene.CLASSIC -> Unit
            VeloceFullscreenVisualScene.AURORA_MESH -> {
                val infinite = rememberInfiniteTransition(label = "veloceAurora")
                val phase by infinite.animateFloat(
                    initialValue = 0f,
                    targetValue = (2.0 * PI).toFloat(),
                    animationSpec =
                        infiniteRepeatable(
                            animation = tween(durationMillis = 15_000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart,
                        ),
                    label = "auroraPhase",
                )
                val t = if (animate) phase else 1.2f
                val accent = themeState.accentColor
                val warmShift = lerp(accent, Color(0xFFFF72B6), 0.45f)
                val coolShift = lerp(accent, Color(0xFF34E5FF), 0.50f)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Deepen canvas slightly so aurora curtains glow luminously
                    drawRect(Color(0x5204070D))

                    // Three sweeping aurora light ribbons
                    val ribbonConfigs =
                        listOf(
                            Triple(accent.copy(alpha = 0.34f), 0.28f, 1.0f),
                            Triple(coolShift.copy(alpha = 0.28f), 0.52f, -0.8f),
                            Triple(warmShift.copy(alpha = 0.24f), 0.72f, 1.3f),
                        )
                    ribbonConfigs.forEachIndexed { idx, (color, baseYFrac, speed) ->
                        val path = Path()
                        val baseY = h * baseYFrac
                        val amp = h * (0.09f + idx * 0.025f)
                        val steps = 28
                        path.moveTo(0f, baseY + sin(t * speed + idx * 1.4f) * amp)
                        for (s in 1..steps) {
                            val frac = s.toFloat() / steps.toFloat()
                            val x = w * frac
                            val y =
                                baseY +
                                    sin(frac * 5.2f + t * speed + idx * 1.7f) * amp +
                                    cos(frac * 2.8f - t * 0.7f) * (amp * 0.45f)
                            path.lineTo(x, y)
                        }
                        path.lineTo(w, h)
                        path.lineTo(0f, h)
                        path.close()
                        drawPath(
                            path = path,
                            brush =
                                Brush.verticalGradient(
                                    colors = listOf(color, color.copy(alpha = 0.08f), Color.Transparent),
                                    startY = (baseY - amp * 1.3f).coerceAtLeast(0f),
                                    endY = (baseY + h * 0.36f).coerceAtMost(h),
                                ),
                        )
                    }

                    // Moving radial ambient bloom
                    val cx = w * (0.5f + 0.26f * cos(t * 0.6f))
                    val cy = h * (0.34f + 0.16f * sin(t * 0.8f))
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors = listOf(accent.copy(alpha = 0.30f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = maxOf(w, h) * 0.58f,
                            ),
                        radius = maxOf(w, h) * 0.58f,
                        center = Offset(cx, cy),
                    )
                }
            }

            VeloceFullscreenVisualScene.COSMIC_STARFIELD -> {
                val infinite = rememberInfiniteTransition(label = "veloceCosmic")
                val drift by infinite.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec =
                        infiniteRepeatable(
                            animation = tween(durationMillis = 22_000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart,
                        ),
                    label = "cosmicDrift",
                )
                val t = if (animate) drift else 0.25f
                val accent = themeState.accentColor
                val starCount = if (isPreview) 22 else 42

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x8804060D),
                                Color(0x64090C18),
                                Color(0x9403050A),
                            ),
                        ),
                    )
                    // Soft nebula haze
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                                center = Offset(w * 0.72f, h * 0.26f),
                                radius = maxOf(w, h) * 0.52f,
                            ),
                        radius = maxOf(w, h) * 0.52f,
                        center = Offset(w * 0.72f, h * 0.26f),
                    )
                    for (i in 0 until starCount) {
                        val seedA = ((i * 73 + 19) % 100) / 100f
                        val seedB = ((i * 41 + 37) % 100) / 100f
                        val depth = 0.45f + (i % 4) * 0.25f
                        val x = ((seedA + t * 0.14f * depth) % 1f) * w
                        val y = ((seedB - t * 0.22f * depth + 1f) % 1f) * h
                        val twinkle = 0.42f + 0.58f * ((sin((t * 6.283f * (1 + i % 3)) + i * 1.1f) + 1f) * 0.5f)
                        val r = (if (isPreview) 1.4f else 2.2f) * depth
                        val starColor = if (i % 5 == 0) accent else Color.White
                        if (i % 6 == 0) {
                            // Soft bokeh halo
                            drawCircle(
                                color = starColor.copy(alpha = 0.14f * twinkle),
                                radius = r * 4.4f,
                                center = Offset(x, y),
                            )
                        }
                        drawCircle(
                            color = starColor.copy(alpha = (0.78f * twinkle).coerceIn(0.15f, 0.92f)),
                            radius = r,
                            center = Offset(x, y),
                        )
                    }
                }
            }

            VeloceFullscreenVisualScene.CINEMATIC_GRAIN -> {
                val infinite = rememberInfiniteTransition(label = "veloceGrain")
                val tick by infinite.animateFloat(
                    initialValue = 0f,
                    targetValue = 60f,
                    animationSpec =
                        infiniteRepeatable(
                            animation = tween(durationMillis = 4_000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart,
                        ),
                    label = "grainTick",
                )
                val frameSeed = if (animate) tick.toInt() else 7
                val accent = themeState.accentColor
                val dotCount = if (isPreview) 55 else 150

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Warm cinema spotlight + dramatic edge vignette
                    drawRect(
                        Brush.radialGradient(
                            colors =
                                listOf(
                                    accent.copy(alpha = 0.14f),
                                    Color(0x4005060A),
                                    Color(0xB8030407),
                                ),
                            center = Offset(w * 0.5f, h * 0.42f),
                            radius = maxOf(w, h) * 0.78f,
                        ),
                    )
                    // Subtle top theater haze
                    drawRect(
                        Brush.verticalGradient(
                            colors = listOf(Color(0x48000000), Color.Transparent, Color(0x64000000)),
                        ),
                    )
                    // Fine film-grain dust specks
                    for (i in 0 until dotCount) {
                        val h1 = ((i * 97 + frameSeed * 31) % 997) / 997f
                        val h2 = ((i * 53 + frameSeed * 67) % 991) / 991f
                        val alpha = 0.045f + ((i * 17) % 10) * 0.008f
                        drawCircle(
                            color = Color.White.copy(alpha = alpha),
                            radius = if (i % 7 == 0) 1.7f else 1.0f,
                            center = Offset(h1 * w, h2 * h),
                        )
                    }
                }
            }

            VeloceFullscreenVisualScene.VINYL_TURNTABLE -> {
                val accent = themeState.accentColor
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        Brush.radialGradient(
                            colors =
                                listOf(
                                    accent.copy(alpha = 0.24f),
                                    Color(0x8A0A0A0E),
                                    Color(0xCC040508),
                                ),
                            center = Offset(w * 0.5f, h * 0.40f),
                            radius = maxOf(w, h) * 0.76f,
                        ),
                    )
                }
            }

            VeloceFullscreenVisualScene.RETRO_CASSETTE -> {
                val accent = themeState.accentColor
                val warmAmber = lerp(accent, Color(0xFFF59E0B), 0.48f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x9A0D0B0E),
                                warmAmber.copy(alpha = 0.16f),
                                Color(0xCC06070B),
                            ),
                        ),
                    )
                    // Subtle retro CRT scanlines
                    val step = if (isPreview) 6f else 8f
                    var y = 0f
                    while (y < h) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.025f),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1f,
                        )
                        y += step
                    }
                }
            }

            VeloceFullscreenVisualScene.LIQUID_LAVA -> {
                val infinite = rememberInfiniteTransition(label = "veloceLava")
                val phase by infinite.animateFloat(
                    initialValue = 0f,
                    targetValue = (2.0 * PI).toFloat(),
                    animationSpec =
                        infiniteRepeatable(
                            animation = tween(durationMillis = 18_000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart,
                        ),
                    label = "lavaPhase",
                )
                val t = if (animate) phase else 0.9f
                val accent = themeState.accentColor
                val c1 = lerp(accent, Color(0xFFFF5E3A), 0.45f)
                val c2 = lerp(accent, Color(0xFFC026D3), 0.45f)
                val c3 = lerp(accent, Color(0xFFFBBF24), 0.38f)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(Color(0x6E07050A))
                    val blobs =
                        listOf(
                            Triple(c1, Offset(w * (0.28f + 0.18f * sin(t)), h * (0.30f + 0.18f * cos(t * 0.8f))), maxOf(w, h) * 0.42f),
                            Triple(c2, Offset(w * (0.72f + 0.16f * cos(t * 0.9f)), h * (0.64f + 0.16f * sin(t * 1.1f))), maxOf(w, h) * 0.46f),
                            Triple(c3, Offset(w * (0.50f + 0.22f * sin(t * 1.2f + 1.5f)), h * (0.48f + 0.20f * cos(t * 0.7f))), maxOf(w, h) * 0.34f),
                        )
                    blobs.forEach { (col, center, r) ->
                        drawCircle(
                            brush =
                                Brush.radialGradient(
                                    colors = listOf(col.copy(alpha = 0.44f), col.copy(alpha = 0.14f), Color.Transparent),
                                    center = center,
                                    radius = r,
                                ),
                            radius = r,
                            center = center,
                        )
                    }
                }
            }

            VeloceFullscreenVisualScene.SOUNDWAVE_HORIZON -> {
                val infinite = rememberInfiniteTransition(label = "veloceSoundwave")
                val phase by infinite.animateFloat(
                    initialValue = 0f,
                    targetValue = (2.0 * PI).toFloat(),
                    animationSpec =
                        infiniteRepeatable(
                            animation = tween(durationMillis = 12_000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart,
                        ),
                    label = "wavePhase",
                )
                val breath by infinite.animateFloat(
                    initialValue = 0.72f,
                    targetValue = 1.18f,
                    animationSpec =
                        infiniteRepeatable(
                            animation = tween(durationMillis = 3_600, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse,
                        ),
                    label = "waveBreath",
                )
                val t = if (animate) phase else 1.25f
                val pulse = if (animate) breath else 0.92f
                val accent = themeState.accentColor
                val secondary = themeState.paletteColors.getOrElse(1) { accent }
                val tertiary = themeState.paletteColors.getOrElse(2) { Color(0xFF38BDF8) }
                val waveSteps = if (isPreview) 36 else 64

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val horizonY = h * 0.64f
                    drawRect(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x66050810),
                                Color(0x33080D18),
                                Color(0x8804060C),
                            ),
                        ),
                    )
                    // Soft luminous horizon bloom behind the waves
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors = listOf(accent.copy(alpha = 0.34f * pulse.coerceAtMost(1.1f)), secondary.copy(alpha = 0.14f), Color.Transparent),
                                center = Offset(w * 0.5f, horizonY),
                                radius = maxOf(w, h) * 0.62f,
                            ),
                        radius = maxOf(w, h) * 0.62f,
                        center = Offset(w * 0.5f, horizonY),
                    )

                    data class WaveLayer(
                        val yFrac: Float,
                        val ampFrac: Float,
                        val freq: Float,
                        val speedMul: Float,
                        val phaseOffset: Float,
                        val color: Color,
                        val fillAlpha: Float,
                        val strokeW: Float,
                    )

                    val layers =
                        listOf(
                            WaveLayer(0.58f, 0.068f, 1.35f, 1f, 0.0f, secondary, 0.16f, if (isPreview) 1.5f else 2.0f),
                            WaveLayer(0.63f, 0.056f, 2.05f, -1f, 1.4f, accent, 0.22f, if (isPreview) 2.0f else 2.6f),
                            WaveLayer(0.69f, 0.044f, 2.75f, 2f, 2.8f, tertiary, 0.14f, if (isPreview) 1.4f else 1.8f),
                            WaveLayer(0.75f, 0.032f, 1.65f, -2f, 4.1f, Color.White, 0.08f, if (isPreview) 1.1f else 1.4f),
                        )

                    layers.forEach { layer ->
                        val baseY = h * layer.yFrac
                        val amp = h * layer.ampFrac * pulse
                        val linePath = Path()
                        val fillPath = Path()
                        for (s in 0..waveSteps) {
                            val u = s.toFloat() / waveSteps.toFloat()
                            val x = u * w
                            // Envelope tapers gently at screen edges for a serene floating ribbon
                            val envelope = sin(u * PI).toFloat().let { it * it * 0.72f + 0.28f }
                            val primarySine = sin(u * layer.freq * 2.0 * PI + t * layer.speedMul + layer.phaseOffset).toFloat()
                            val harmonic = sin(u * (layer.freq * 2.15f) * 2.0 * PI - t * 1.5f + layer.phaseOffset).toFloat() * 0.32f
                            val y = baseY + (primarySine + harmonic) * amp * envelope
                            if (s == 0) {
                                linePath.moveTo(x, y)
                                fillPath.moveTo(x, h)
                                fillPath.lineTo(x, y)
                            } else {
                                linePath.lineTo(x, y)
                                fillPath.lineTo(x, y)
                            }
                        }
                        fillPath.lineTo(w, h)
                        fillPath.close()

                        drawPath(
                            path = fillPath,
                            brush =
                                Brush.verticalGradient(
                                    colors = listOf(layer.color.copy(alpha = layer.fillAlpha), Color.Transparent),
                                    startY = baseY - amp,
                                    endY = h,
                                ),
                        )
                        // Outer luminous ribbon aura
                        drawPath(
                            path = linePath,
                            color = layer.color.copy(alpha = 0.26f),
                            style = Stroke(width = layer.strokeW * 4.2f, cap = StrokeCap.Round),
                        )
                        // Crisp glowing silk crest
                        drawPath(
                            path = linePath,
                            color = lerp(layer.color, Color.White, 0.38f).copy(alpha = 0.82f),
                            style = Stroke(width = layer.strokeW, cap = StrokeCap.Round),
                        )
                    }
                }
            }

            VeloceFullscreenVisualScene.PRISM_RAYS -> {
                val infinite = rememberInfiniteTransition(label = "veloceRays")
                val sway by infinite.animateFloat(
                    initialValue = 0f,
                    targetValue = (2.0 * PI).toFloat(),
                    animationSpec =
                        infiniteRepeatable(
                            animation = tween(durationMillis = 14_000, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart,
                        ),
                    label = "raysSway",
                )
                val t = if (animate) sway else 0.7f
                val accent = themeState.accentColor
                val rayA = lerp(accent, Color.White, 0.35f)
                val rayB = lerp(accent, Color(0xFF38BDF8), 0.45f)
                val rayC = lerp(accent, Color(0xFFF472B6), 0.45f)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(Color(0x5A04060B))
                    val rays =
                        listOf(
                            Triple(rayA, 0.14f, 0.26f),
                            Triple(rayB, 0.46f, 0.30f),
                            Triple(rayC, 0.78f, 0.24f),
                        )
                    rays.forEachIndexed { idx, (color, startFrac, spread) ->
                        val driftX = sin(t + idx * 1.9f) * w * 0.07f
                        val topX = w * startFrac + driftX
                        val botLeft = (topX - w * spread * 0.35f + w * 0.12f)
                        val botRight = (topX + w * spread * 0.85f + w * 0.18f)
                        val path =
                            Path().apply {
                                moveTo(topX - w * 0.03f, 0f)
                                lineTo(topX + w * 0.05f, 0f)
                                lineTo(botRight, h)
                                lineTo(botLeft, h)
                                close()
                            }
                        drawPath(
                            path = path,
                            brush =
                                Brush.verticalGradient(
                                    colors = listOf(color.copy(alpha = 0.28f), color.copy(alpha = 0.08f), Color.Transparent),
                                    startY = 0f,
                                    endY = h * 0.92f,
                                ),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Realistic spinning grooved vinyl record with center artwork label, light sheen,
 * animated metallic tonearm, AND interactive DJ Turntable Easter Egg:
 * - Press & hold the vinyl to brake/pause the record and playback in place.
 * - Spin clockwise/counter-clockwise (or drag) to scrub forward/backward with a live timestamp pill.
 * - Release to smoothly resume playback from the new position.
 */
@Composable
internal fun VeloceVinylTurntableView(
    artworkUrl: String?,
    title: String,
    size: Dp,
    isPlaying: Boolean,
    rotationAngle: Float,
    accentColor: Color,
    showTonearm: Boolean,
    interactive: Boolean = false,
    currentPositionMs: Long = 0L,
    durationMs: Long = 0L,
    onPauseForScratch: () -> Unit = {},
    onResumeFromScratch: () -> Unit = {},
    onScrubPosition: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var isTouchingVinyl by remember { mutableStateOf(false) }
    var manualAngleOffset by remember { mutableFloatStateOf(0f) }
    var scratchPreviewMs by remember { mutableLongStateOf(currentPositionMs) }
    var didDragScrub by remember { mutableStateOf(false) }

    val latestIsPlaying by rememberUpdatedState(isPlaying)
    val latestPositionMs by rememberUpdatedState(currentPositionMs)
    val latestDurationMs by rememberUpdatedState(durationMs)
    val latestOnPause by rememberUpdatedState(onPauseForScratch)
    val latestOnResume by rememberUpdatedState(onResumeFromScratch)
    val latestOnScrub by rememberUpdatedState(onScrubPosition)

    // Keep track of accumulated spin angle while playing so pausing/scratching never jumps visually
    var frozenAngle by remember { mutableFloatStateOf(0f) }
    val effectiveSpin =
        if (isPlaying && !isTouchingVinyl) {
            (rotationAngle + manualAngleOffset).also { frozenAngle = it }
        } else {
            frozenAngle + manualAngleOffset
        }

    val armAngle by animateFloatAsState(
        targetValue = if (isPlaying || isTouchingVinyl) 24f else 4f,
        animationSpec = spring(dampingRatio = 0.76f, stiffness = 180f),
        label = "turntableTonearm",
    )
    val outerW = if (showTonearm) size * 1.14f else size

    Box(
        modifier = modifier.width(outerW).height(size),
        contentAlignment = Alignment.CenterStart,
    ) {
        // Spinning grooved vinyl platter (with interactive DJ scratch/hold gesture)
        Box(
            modifier =
                Modifier
                    .size(size)
                    .shadow(20.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color(0xFF0A0B0F))
                    .then(
                        if (interactive) {
                            Modifier.pointerInput(Unit) {
                                val piF = PI.toFloat()
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    down.consume()
                                    val wasPlaying = latestIsPlaying
                                    val totalDur = latestDurationMs.coerceAtLeast(1L)
                                    var curPos = latestPositionMs.coerceIn(0L, totalDur)
                                    scratchPreviewMs = curPos
                                    didDragScrub = false
                                    isTouchingVinyl = true
                                    if (wasPlaying) {
                                        latestOnPause()
                                    }
                                    val cx = this.size.width / 2f
                                    val cy = this.size.height / 2f
                                    var prevAngle = atan2(down.position.y - cy, down.position.x - cx)
                                    var prevX = down.position.x
                                    var lastSeekEmitMs = 0L

                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) {
                                            change.consume()
                                            break
                                        }
                                        val pos = change.position
                                        val distFromCenter = hypot(pos.x - cx, pos.y - cy)
                                        val deltaDeg: Float =
                                            if (distFromCenter > this.size.width * 0.12f) {
                                                val nowAngle = atan2(pos.y - cy, pos.x - cx)
                                                var dRad = nowAngle - prevAngle
                                                if (dRad > piF) dRad -= 2f * piF
                                                if (dRad < -piF) dRad += 2f * piF
                                                prevAngle = nowAngle
                                                prevX = pos.x
                                                (dRad * 180f / piF)
                                            } else {
                                                val dx = pos.x - prevX
                                                prevX = pos.x
                                                prevAngle = atan2(pos.y - cy, pos.x - cx)
                                                dx * 0.65f
                                            }
                                        if (abs(deltaDeg) > 0.35f) {
                                            change.consume()
                                            didDragScrub = true
                                            manualAngleOffset += deltaDeg
                                            // ~85ms per degree (~30s per full 360° spin)
                                            val deltaMs = (deltaDeg * 85f).toLong()
                                            curPos = (curPos + deltaMs).coerceIn(0L, totalDur)
                                            scratchPreviewMs = curPos
                                            val nowClock = android.os.SystemClock.elapsedRealtime()
                                            if (nowClock - lastSeekEmitMs > 65L) {
                                                latestOnScrub(curPos)
                                                lastSeekEmitMs = nowClock
                                            }
                                        }
                                    }

                                    if (didDragScrub) {
                                        latestOnScrub(curPos)
                                    }
                                    isTouchingVinyl = false
                                    if (wasPlaying) {
                                        latestOnResume()
                                    }
                                }
                            }
                        } else {
                            Modifier
                        },
                    )
                    .graphicsLayer {
                        rotationZ = effectiveSpin
                    },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = this.size.minDimension / 2f
                val center = Offset(r, r)
                // Dark vinyl sheen base
                drawCircle(
                    brush =
                        Brush.sweepGradient(
                            colors =
                                listOf(
                                    Color(0xFF15171D),
                                    Color(0xFF090A0D),
                                    Color(0xFF282B35),
                                    Color(0xFF0B0C10),
                                    Color(0xFF1F222B),
                                    Color(0xFF090A0D),
                                    Color(0xFF15171D),
                                ),
                            center = center,
                        ),
                    radius = r,
                    center = center,
                )
                // Concentric micro-grooves
                val grooveCount = 12
                for (g in 1..grooveCount) {
                    val frac = 0.44f + (g.toFloat() / grooveCount.toFloat()) * 0.51f
                    drawCircle(
                        color = Color.White.copy(alpha = if (g % 3 == 0) 0.09f else 0.045f),
                        radius = r * frac,
                        center = center,
                        style = Stroke(width = 1.1f),
                    )
                }
                // Outer rim highlight
                drawCircle(
                    color = accentColor.copy(alpha = 0.30f),
                    radius = r - 1.5f,
                    center = center,
                    style = Stroke(width = 2.2f),
                )
            }

            // Center album art label
            Box(
                modifier =
                    Modifier
                        .size(size * 0.44f)
                        .clip(CircleShape)
                        .border(2.dp, Color(0xFF0A0B0F), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = artworkUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                // Center metallic spindle pin
                Box(
                    modifier =
                        Modifier
                            .size((size * 0.085f).coerceAtLeast(8.dp))
                            .clip(CircleShape)
                            .background(Color(0xFF0D0F14))
                            .border(1.5.dp, Color(0xFFDCE2EC), CircleShape),
                )
            }
        }

        // Animated metallic tonearm anchored on the right side
        if (showTonearm) {
            Canvas(
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .width(size * 0.36f)
                        .height(size * 0.78f),
            ) {
                val pivot = Offset(this.size.width * 0.72f, this.size.height * 0.14f)
                val baseR = (this.size.width * 0.22f).coerceAtLeast(8f)
                // Tonearm pivot housing
                drawCircle(
                    color = Color(0xFF20242E),
                    radius = baseR * 1.25f,
                    center = pivot,
                )
                drawCircle(
                    color = Color(0xFFBFC8D6),
                    radius = baseR * 0.78f,
                    center = pivot,
                )
                rotate(degrees = armAngle, pivot = pivot) {
                    val armLength = this.size.height * 0.68f
                    val elbow = Offset(pivot.x, pivot.y + armLength * 0.78f)
                    val tip = Offset(pivot.x - this.size.width * 0.26f, pivot.y + armLength)
                    // Metallic tonearm shaft
                    drawLine(
                        color = Color(0xFFD5DCE8),
                        start = pivot,
                        end = elbow,
                        strokeWidth = (baseR * 0.34f).coerceAtLeast(2.8f),
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        color = Color(0xFFD5DCE8),
                        start = elbow,
                        end = tip,
                        strokeWidth = (baseR * 0.32f).coerceAtLeast(2.6f),
                        cap = StrokeCap.Round,
                    )
                    // Cartridge / headshell
                    drawLine(
                        color = accentColor,
                        start = Offset(tip.x + 2f, tip.y - 3f),
                        end = Offset(tip.x - 4f, tip.y + 8f),
                        strokeWidth = (baseR * 0.56f).coerceAtLeast(5.2f),
                        cap = StrokeCap.Round,
                    )
                }
            }
        }

        // Live scratch / hold timestamp pill when user is holding or spinning the vinyl
        AnimatedVisibility(
            visible = isTouchingVinyl,
            enter = fadeIn(tween(120)) + scaleIn(initialScale = 0.88f),
            exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.90f),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp),
        ) {
            val posSec = (scratchPreviewMs / 1000L).coerceAtLeast(0L)
            val durSec = (durationMs / 1000L).coerceAtLeast(0L)
            val label =
                if (didDragScrub && durSec > 0L) {
                    "%d:%02d / %d:%02d".format(posSec / 60L, posSec % 60L, durSec / 60L, durSec % 60L)
                } else {
                    "⏸ %d:%02d".format(posSec / 60L, posSec % 60L)
                }
            Box(
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(Color(0xD90B0E16))
                        .border(1.dp, accentColor.copy(alpha = 0.7f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = label,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
        }
    }
}

/**
 * Translucent retro cassette shell with dual spinning tape reels, magnetic tape window,
 * and album artwork label strip for the Retro Cassette visual scene.
 */
@Composable
internal fun VeloceRetroCassetteView(
    artworkUrl: String?,
    title: String,
    width: Dp,
    height: Dp,
    isPlaying: Boolean,
    rotationAngle: Float,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .width(width)
                .height(height)
                .shadow(18.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xE0181C26), Color(0xEB0E1017)),
                    ),
                ).border(1.2.dp, accentColor.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
                .padding(10.dp),
    ) {
        // Inner artwork label header
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.76f)
                    .align(Alignment.TopCenter)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF10131C)),
        ) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(0.92f),
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x14FFFFFF), Color(0x18080A10), Color(0x36080A10)),
                            ),
                        ),
            )
            // Center magnetic tape window with 2 spinning hubs
            Canvas(
                modifier =
                    Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(0.74f)
                        .fillMaxHeight(0.52f),
            ) {
                val w = this.size.width
                val h = this.size.height
                drawRoundRect(
                    color = Color(0xB8090B10),
                    cornerRadius = CornerRadius(h / 2f, h / 2f),
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.22f),
                    cornerRadius = CornerRadius(h / 2f, h / 2f),
                    style = Stroke(width = 1.4f),
                )
                val reelR = h * 0.36f
                val leftCenter = Offset(w * 0.25f, h * 0.5f)
                val rightCenter = Offset(w * 0.75f, h * 0.5f)
                // Tape ribbon between reels
                drawLine(
                    color = accentColor.copy(alpha = 0.55f),
                    start = Offset(leftCenter.x, leftCenter.y + reelR * 0.85f),
                    end = Offset(rightCenter.x, rightCenter.y + reelR * 0.85f),
                    strokeWidth = 2.2f,
                )
                listOf(leftCenter, rightCenter).forEach { c ->
                    // Tape spool mass
                    drawCircle(color = Color(0xFF222633), radius = reelR * 1.18f, center = c)
                    // Inner white gear hub
                    drawCircle(color = Color(0xFFE2E8F0), radius = reelR * 0.72f, center = c, style = Stroke(width = 2.2f))
                    val spin = if (isPlaying) rotationAngle else 0f
                    rotate(degrees = spin, pivot = c) {
                        for (k in 0 until 6) {
                            val a = (k * 60.0) * PI / 180.0
                            val sx = c.x + cos(a).toFloat() * reelR * 0.25f
                            val sy = c.y + sin(a).toFloat() * reelR * 0.25f
                            val ex = c.x + cos(a).toFloat() * reelR * 0.66f
                            val ey = c.y + sin(a).toFloat() * reelR * 0.66f
                            drawLine(
                                color = accentColor,
                                start = Offset(sx, sy),
                                end = Offset(ex, ey),
                                strokeWidth = 2.4f,
                                cap = StrokeCap.Round,
                            )
                        }
                    }
                    drawCircle(color = Color(0xFF0A0C12), radius = reelR * 0.28f, center = c)
                }
            }
        }
        // Bottom cassette trapezoid bay
        Row(
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(0.62f)
                    .height(height * 0.16f)
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .background(Color(0xFF0A0C11))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.35f)))
            Box(Modifier.width(24.dp).height(4.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.55f)))
            Box(Modifier.size(6.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.35f)))
        }
    }
}