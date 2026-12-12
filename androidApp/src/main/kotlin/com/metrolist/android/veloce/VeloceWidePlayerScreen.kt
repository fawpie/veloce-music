package com.metrolist.android.veloce

import android.view.TextureView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.metrolist.android.playback.PlayerConnection
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.veloce_blocked_count_badge
import com.metrolist.shared.generated.resources.veloce_comments_empty
import com.metrolist.shared.generated.resources.veloce_comments_title
import com.metrolist.shared.generated.resources.veloce_fs_enter
import com.metrolist.shared.generated.resources.veloce_queue_tracks_count
import com.metrolist.shared.generated.resources.veloce_save_queue_playlist
import com.metrolist.shared.generated.resources.veloce_tab_lyrics
import com.metrolist.shared.generated.resources.veloce_tab_queue
import com.metrolist.shared.generated.resources.veloce_tablet_focus_mode
import com.metrolist.shared.generated.resources.veloce_tablet_split_mode
import com.metrolist.shared.generated.resources.veloce_translate_lyrics
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.playback.QualityGuardLogEntry
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.theme.VelocePlayerSwipeUpAction
import com.metrolist.shared.ui.theme.VeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

enum class VeloceWidePlayerTab {
    LYRICS,
    QUEUE,
    COMMENTS,
}

/**
 * Dedicated two-column landscape & tablet full-screen player.
 * - Phone Landscape: zero-overlap split layout (artwork/video left, controls or Lyrics/Queue/Comments right).
 * - Tablet: defaults to always-open 2-column Split View (artwork+controls left, Lyrics/Queue/Comments right)
 *   with a one-tap Split <-> Focus mode toggle in the top bar.
 */
@Composable
internal fun VeloceWidePlayerContent(
    playerConnection: PlayerConnection,
    song: SongItem,
    isPlaying: Boolean,
    liked: Boolean,
    currentPosition: Long,
    duration: Long,
    repeatMode: Int,
    shuffleEnabled: Boolean,
    queue: List<SongItem>,
    currentIndex: Int,
    queueTitle: String?,
    blockedLog: List<QualityGuardLogEntry>,
    primaryColor: Color,
    seekThumbColor: Color,
    playerThemeState: VeloceThemeState,
    hasMusicVideo: Boolean,
    isVideoModeActive: Boolean,
    isVideoModeResolving: Boolean,
    videoAspectRatio: Float,
    isFullscreenLyrics: Boolean,
    translateLyricsEnabled: Boolean,
    isTranslatingLyrics: Boolean,
    isLyricsTranslationDisabled: Boolean,
    onToggleTranslate: () -> Unit,
    onTranslatingChanged: (Boolean) -> Unit,
    onTranslationDisabledChanged: (Boolean) -> Unit,
    onSelectVideoMode: (Boolean) -> Unit,
    onVideoTextureViewChanged: (TextureView?) -> Unit,
    onVideoAspectRatioChanged: (Float) -> Unit,
    onCollapse: () -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenQualityGuard: () -> Unit,
    onOpenFullscreenLyrics: () -> Unit,
    onOpenPlayerMenu: () -> Unit,
    onOpenSaveQueue: () -> Unit,
    jamParticipantCount: Int = 0,
    onOpenListenTogether: () -> Unit = {},
) {
    val layoutSpec = LocalVeloceLayoutSpec.current
    val settings = Settings.shared
    val openSongMenu = LocalVeloceOpenSongMenu.current

    val isTablet = layoutSpec.isTablet
    var tabletSplitMode by remember { mutableStateOf(settings.veloceTabletPlayerSplitMode) }
    var activeRightTab by remember { mutableStateOf(VeloceWidePlayerTab.LYRICS) }
    // On Phone Landscape, right side starts with controls (null) and switches to Lyrics/Queue/Comments on tap
    var phoneLandscapeSideTab by remember { mutableStateOf<VeloceWidePlayerTab?>(null) }
    var heartBurstCount by remember(song.id) { mutableIntStateOf(0) }

    val allowCollapseGesture = settings.effectiveGestureCollapsePlayer(isTablet)
    val allowArtworkSwipeSkip = settings.effectiveGestureArtworkSwipeSkip(isTablet)
    val allowDoubleTapLike = settings.effectiveGestureDoubleTapLike(isTablet)
    val swipeUpAction = settings.effectiveGestureSwipeUpAction(isTablet)

    fun triggerSwipeUpAction() {
        if (isTablet) return
        when (swipeUpAction) {
            VelocePlayerSwipeUpAction.QUEUE -> phoneLandscapeSideTab = VeloceWidePlayerTab.QUEUE
            VelocePlayerSwipeUpAction.LYRICS -> phoneLandscapeSideTab = VeloceWidePlayerTab.LYRICS
            VelocePlayerSwipeUpAction.OFF -> Unit
        }
    }

    val safeDuration = duration.coerceAtLeast(1L)
    var scrubFraction by remember(song.id) { mutableStateOf<Float?>(null) }
    val progress = scrubFraction ?: (currentPosition.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    val displayPosMs = scrubFraction?.let { (it * safeDuration).toLong() } ?: currentPosition

    val showVideo = isVideoModeActive && !isFullscreenLyrics && !settings.veloceDataSaverDisableVideo
    val animatedMediaRatio by animateFloatAsState(
        targetValue = if (isVideoModeActive) videoAspectRatio.coerceIn(0.65f, 1.95f) else 1f,
        animationSpec = spring(dampingRatio = 0.84f, stiffness = 240f),
        label = "wideMediaRatio",
    )

    // Preload comments when user opens the Comments tab
    var commentsToken by remember(song.id) { mutableStateOf<String?>(null) }
    var comments by remember(song.id) { mutableStateOf<List<VeloceComment>>(emptyList()) }
    var commentsLoading by remember(song.id) { mutableStateOf(false) }
    val needComments =
        (isTablet && tabletSplitMode && activeRightTab == VeloceWidePlayerTab.COMMENTS) ||
            (!isTablet && phoneLandscapeSideTab == VeloceWidePlayerTab.COMMENTS)

    LaunchedEffect(song.id, needComments) {
        if (needComments && comments.isEmpty() && !commentsLoading) {
            commentsLoading = true
            val eng = VeloceCommentsApi.fetchEngagement(song.id)
            commentsToken = eng?.commentsToken
            comments =
                if (!commentsToken.isNullOrBlank()) {
                    VeloceCommentsApi.fetchComments(commentsToken!!)
                } else {
                    emptyList()
                }
            commentsLoading = false
        }
    }

    @Composable
    fun MediaCard(
        maxW: Dp,
        maxH: Dp,
        corner: Dp = 18.dp,
    ) {
        val targetW = minOf(maxW, maxH * animatedMediaRatio).coerceAtLeast(96.dp)
        val targetH = (targetW / animatedMediaRatio).coerceAtMost(maxH).coerceAtLeast(96.dp)
        val shape = RoundedCornerShape(corner)
        Box(
            modifier =
                Modifier
                    .width(targetW)
                    .height(targetH)
                    .shadow(18.dp, shape)
                    .clip(shape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .pointerInput(song.id, allowDoubleTapLike) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (allowDoubleTapLike) {
                                    SongLikeState.toggleLike(song)
                                    heartBurstCount += 1
                                }
                            },
                        )
                    }.pointerInput(song.id, allowArtworkSwipeSkip) {
                        if (!allowArtworkSwipeSkip) return@pointerInput
                        var dragX = 0f
                        detectHorizontalDragGestures(
                            onDragStart = { dragX = 0f },
                            onHorizontalDrag = { change, amount ->
                                dragX += amount
                                if (abs(dragX) > 24f) change.consume()
                            },
                            onDragEnd = {
                                if (dragX < -64f) {
                                    playerConnection.skipToNext()
                                } else if (dragX > 64f) {
                                    playerConnection.skipToPrevious()
                                }
                                dragX = 0f
                            },
                            onDragCancel = { dragX = 0f },
                        )
                    }.pointerInput(song.id, allowCollapseGesture, swipeUpAction, isTablet) {
                        if (!allowCollapseGesture && swipeUpAction == VelocePlayerSwipeUpAction.OFF) return@pointerInput
                        var dragY = 0f
                        detectVerticalDragGestures(
                            onDragStart = { dragY = 0f },
                            onVerticalDrag = { change, amount ->
                                dragY += amount
                                if (abs(dragY) > 28f) change.consume()
                            },
                            onDragEnd = {
                                if (dragY > 88f && allowCollapseGesture) {
                                    onCollapse()
                                } else if (dragY < -72f && swipeUpAction != VelocePlayerSwipeUpAction.OFF) {
                                    triggerSwipeUpAction()
                                }
                                dragY = 0f
                            },
                            onDragCancel = { dragY = 0f },
                        )
                    },
            contentAlignment = Alignment.Center,
        ) {
            if (showVideo) {
                VeloceVideoSurface(
                    player = playerConnection.videoPlayer,
                    artworkUrl = song.displayThumbnailUrl,
                    cornerRadius = corner,
                    cropToFill = true,
                    rebindKey = Triple(song.id, isVideoModeActive, "wide"),
                    onTextureViewChanged = onVideoTextureViewChanged,
                    onVideoAspectRatioChanged = { ratio ->
                        if (ratio != null && ratio.isFinite() && ratio > 0.2f) {
                            onVideoAspectRatioChanged(ratio)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                VeloceArtworkImage(
                    url = song.displayThumbnailUrl,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (heartBurstCount > 0) {
                var showBurst by remember(heartBurstCount) { mutableStateOf(true) }
                LaunchedEffect(heartBurstCount) {
                    delay(520)
                    showBurst = false
                }
                AnimatedVisibility(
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

    @Composable
    fun TransportBlock(
        compact: Boolean,
        modifier: Modifier = Modifier,
    ) {
        val artistText = song.artists.joinToString(", ") { it.name }.ifBlank { "-" }
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        fontSize = if (compact) 16.sp else 21.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = artistText,
                        fontSize = if (compact) 12.5.sp else 15.sp,
                        color = Color.White.copy(alpha = 0.74f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier =
                            Modifier.clickable(enabled = song.artists.firstOrNull()?.id != null) {
                                song.artists.firstOrNull()?.id?.let { id ->
                                    onCollapse()
                                    onOpenArtist(id)
                                }
                            },
                    )
                }
                IconButton(
                    onClick = { SongLikeState.toggleLike(song) },
                    modifier = Modifier.size(if (compact) 36.dp else 42.dp),
                ) {
                    Icon(
                        imageVector = if (liked) VeloceIcons.HeartFilled else VeloceIcons.Heart,
                        contentDescription = null,
                        tint = if (liked) primaryColor else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(if (compact) 21.dp else 24.dp),
                    )
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                VeloceSeekBar(
                    progress = progress,
                    accentColor = primaryColor,
                    thumbColor = seekThumbColor,
                    seekBarStyle = settings.veloceSeekBarStyle,
                    gradientMode = settings.veloceSeekBarGradientMode,
                    shimmerEnabled = !settings.veloceBatterySaverEnabled && settings.veloceSeekBarShimmer,
                    onScrub = { scrubFraction = it },
                    onScrubFinished = { frac ->
                        scrubFraction = null
                        playerConnection.seekTo((frac * safeDuration).toLong())
                    },
                    onScrubCancel = { scrubFraction = null },
                    modifier = Modifier.fillMaxWidth().height(if (compact) 22.dp else 28.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatWideTimeMs(displayPosMs),
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.70f),
                    )
                    Text(
                        text = formatWideTimeMs(duration),
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.70f),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = { playerConnection.toggleShuffle() },
                    modifier = Modifier.size(if (compact) 34.dp else 42.dp),
                ) {
                    Icon(
                        imageVector = VeloceIcons.Shuffle,
                        contentDescription = null,
                        tint = if (shuffleEnabled) primaryColor else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(if (compact) 18.dp else 22.dp),
                    )
                }
                IconButton(
                    onClick = { playerConnection.skipToPrevious() },
                    modifier = Modifier.size(if (compact) 38.dp else 46.dp),
                ) {
                    Icon(
                        imageVector = VeloceIcons.SkipPrevious,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(if (compact) 26.dp else 32.dp),
                    )
                }
                Box(
                    modifier =
                        Modifier
                            .size(if (compact) 46.dp else 60.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { playerConnection.togglePlayPause() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isPlaying) VeloceIcons.Pause else VeloceIcons.Play,
                        contentDescription = null,
                        tint = Color(0xFF0A0D12),
                        modifier = Modifier.size(if (compact) 26.dp else 32.dp),
                    )
                }
                IconButton(
                    onClick = { playerConnection.skipToNext() },
                    modifier = Modifier.size(if (compact) 38.dp else 46.dp),
                ) {
                    Icon(
                        imageVector = VeloceIcons.SkipNext,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(if (compact) 26.dp else 32.dp),
                    )
                }
                IconButton(
                    onClick = { playerConnection.cycleRepeatMode() },
                    modifier = Modifier.size(if (compact) 34.dp else 42.dp),
                ) {
                    Icon(
                        imageVector = if (repeatMode == Player.REPEAT_MODE_ONE) VeloceIcons.RepeatOne else VeloceIcons.Repeat,
                        contentDescription = null,
                        tint = if (repeatMode != Player.REPEAT_MODE_OFF) primaryColor else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(if (compact) 18.dp else 22.dp),
                    )
                }
            }
        }
    }

    @Composable
    fun RightTabbedPanel(
        selectedTab: VeloceWidePlayerTab,
        onSelectTab: (VeloceWidePlayerTab) -> Unit,
        showCloseButton: Boolean,
        onClosePanel: () -> Unit,
        modifier: Modifier = Modifier,
    ) {
        Column(
            modifier =
                modifier
                    .fillMaxHeight()
                    .veloceSurface(shape = RoundedCornerShape(22.dp), elevated = false, state = playerThemeState)
                    .background(Color(0x550A0E15))
                    .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(
                    Triple(VeloceWidePlayerTab.LYRICS, stringResource(Res.string.veloce_tab_lyrics), VeloceIcons.Lyrics),
                    Triple(VeloceWidePlayerTab.QUEUE, stringResource(Res.string.veloce_tab_queue), VeloceIcons.Queue),
                    Triple(VeloceWidePlayerTab.COMMENTS, stringResource(Res.string.veloce_comments_title), VeloceIcons.Comment),
                ).forEach { (tab, label, icon) ->
                    val active = selectedTab == tab
                    Row(
                        modifier =
                            Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) primaryColor.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.06f))
                                .border(
                                    width = 1.dp,
                                    color = if (active) primaryColor.copy(alpha = 0.6f) else Color.Transparent,
                                    shape = CircleShape,
                                ).clickable { onSelectTab(tab) }
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (active) primaryColor else Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) primaryColor else Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (showCloseButton) {
                    IconButton(onClick = onClosePanel, modifier = Modifier.size(32.dp)) {
                        Icon(VeloceIcons.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    VeloceWidePlayerTab.LYRICS -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            VeloceIntegratedLyricsView(
                                song = song,
                                isPlaying = isPlaying,
                                isVideoModeActive = isVideoModeActive,
                                currentPositionMs = currentPosition,
                                primaryCoverColor = primaryColor,
                                playerThemeState = playerThemeState,
                                horizontalPadding = 0.dp,
                                translateEnabled = translateLyricsEnabled && !isLyricsTranslationDisabled,
                                onTranslatingChanged = onTranslatingChanged,
                                onTranslationDisabledChanged = onTranslationDisabledChanged,
                                onSeekTo = { ms -> playerConnection.seekTo(ms) },
                            )
                            val translateActive = translateLyricsEnabled && !isLyricsTranslationDisabled
                            Box(
                                modifier =
                                    Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(bottom = 12.dp, end = 12.dp)
                                        .size(38.dp)
                                        .graphicsLayer { alpha = if (isLyricsTranslationDisabled) 0.35f else 1f }
                                        .veloceSurface(shape = CircleShape, elevated = true, state = playerThemeState)
                                        .background(if (translateActive) primaryColor.copy(alpha = 0.28f) else Color(0xCC0C1018))
                                        .border(
                                            width = 1.dp,
                                            color = if (translateActive) primaryColor else Color.White.copy(alpha = 0.22f),
                                            shape = CircleShape,
                                        ).clickable(enabled = !isLyricsTranslationDisabled, onClick = onToggleTranslate),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = VeloceIcons.Translate,
                                    contentDescription = stringResource(Res.string.veloce_translate_lyrics),
                                    tint = if (translateActive) primaryColor else Color.White,
                                    modifier = Modifier.size(17.dp),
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

                    VeloceWidePlayerTab.QUEUE -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = queueTitle?.takeIf { it.isNotBlank() } ?: stringResource(Res.string.veloce_queue_tracks_count, queue.size),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (queue.isNotEmpty()) {
                                    Row(
                                        modifier =
                                            Modifier
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.10f))
                                                .clickable(onClick = onOpenSaveQueue)
                                                .padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(VeloceIcons.PlaylistAdd, contentDescription = null, tint = primaryColor, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = stringResource(Res.string.veloce_save_queue_playlist),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
                            LazyColumn(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                contentPadding = PaddingValues(bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                itemsIndexed(queue, key = { idx, item -> "wq_${idx}_${item.id}" }) { idx, item ->
                                    VeloceSongRow(
                                        song = item,
                                        isPlayingNow = idx == currentIndex || item.id == song.id,
                                        onClick = { playerConnection.skipToQueueItem(idx) },
                                        onMoreClick = { openSongMenu(item) },
                                        swipeEnabled = false,
                                    )
                                }
                            }
                        }
                    }

                    VeloceWidePlayerTab.COMMENTS -> {
                        when {
                            commentsLoading -> {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = primaryColor)
                                }
                            }
                            comments.isEmpty() -> {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = stringResource(Res.string.veloce_comments_empty),
                                        color = Color.White.copy(alpha = 0.65f),
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                            else -> {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    items(comments, key = { "${it.author}_${it.text.hashCode()}" }) { c ->
                                        Column(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color.White.copy(alpha = 0.06f))
                                                    .padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Text(
                                                    text = c.author,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = primaryColor,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                if (c.publishedTime.isNotBlank()) {
                                                    Text(
                                                        text = c.publishedTime,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White.copy(alpha = 0.55f),
                                                    )
                                                }
                                            }
                                            Text(
                                                text = c.text,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.92f),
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

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .displayCutoutPadding()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = if (isTablet) 20.dp else 14.dp, vertical = if (isTablet) 10.dp else 4.dp),
        verticalArrangement = Arrangement.spacedBy(if (isTablet) 12.dp else 6.dp),
    ) {
        // Top Header Bar (also supports swipe-down-to-collapse when enabled)
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .pointerInput(allowCollapseGesture) {
                        if (!allowCollapseGesture) return@pointerInput
                        var dragY = 0f
                        detectVerticalDragGestures(
                            onDragStart = { dragY = 0f },
                            onVerticalDrag = { _, amount -> dragY += amount },
                            onDragEnd = {
                                if (dragY > 56f) onCollapse()
                                dragY = 0f
                            },
                            onDragCancel = { dragY = 0f },
                        )
                    },
        ) {
            Row(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(onClick = onCollapse, modifier = Modifier.size(38.dp)) {
                    Icon(VeloceIcons.ChevronDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                }
                if (blockedLog.isNotEmpty()) {
                    Row(
                        modifier =
                            Modifier
                                .clip(CircleShape)
                                .background(primaryColor.copy(alpha = 0.18f))
                                .clickable(onClick = onOpenQualityGuard)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(VeloceIcons.Shield, contentDescription = null, tint = primaryColor, modifier = Modifier.size(13.dp))
                        Text(
                            text = stringResource(Res.string.veloce_blocked_count_badge, blockedLog.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = primaryColor,
                        )
                    }
                }
            }

            VeloceVideoModeChipSwitch(
                isVideoSelected = (isVideoModeActive || isVideoModeResolving) && !settings.veloceDataSaverDisableVideo,
                isResolving = isVideoModeResolving,
                videoEnabled = hasMusicVideo && !settings.veloceDataSaverDisableVideo,
                themeState = playerThemeState,
                compact = !isTablet,
                onSelectVideo = onSelectVideoMode,
                modifier = Modifier.align(Alignment.Center),
            )

            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (isTablet) {
                    val compactToggle = layoutSpec.widthDp < 900.dp
                    Row(
                        modifier =
                            Modifier
                                .veloceSurface(shape = CircleShape, elevated = false, state = playerThemeState)
                                .padding(3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .clip(CircleShape)
                                    .background(if (tabletSplitMode) primaryColor.copy(alpha = 0.28f) else Color.Transparent)
                                    .clickable {
                                        tabletSplitMode = true
                                        settings.veloceTabletPlayerSplitMode = true
                                    }.padding(horizontal = if (compactToggle) 8.dp else 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.veloce_tablet_split_mode).substringBefore(' '),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (tabletSplitMode) primaryColor else Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                            )
                        }
                        Box(
                            modifier =
                                Modifier
                                    .clip(CircleShape)
                                    .background(if (!tabletSplitMode) primaryColor.copy(alpha = 0.28f) else Color.Transparent)
                                    .clickable {
                                        tabletSplitMode = false
                                        settings.veloceTabletPlayerSplitMode = false
                                    }.padding(horizontal = if (compactToggle) 8.dp else 10.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.veloce_tablet_focus_mode).substringBefore(' '),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (!tabletSplitMode) primaryColor else Color.White.copy(alpha = 0.72f),
                                maxLines = 1,
                            )
                        }
                    }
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
                    IconButton(onClick = onOpenListenTogether, modifier = Modifier.size(36.dp)) {
                        Icon(VeloceIcons.Group, contentDescription = null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(20.dp))
                    }
                }
                IconButton(onClick = onOpenFullscreenLyrics, modifier = Modifier.size(36.dp)) {
                    Icon(VeloceIcons.Fullscreen, contentDescription = null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { playerConnection.startRadio(song) }, modifier = Modifier.size(36.dp)) {
                    Icon(VeloceIcons.Radio, contentDescription = null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onOpenPlayerMenu, modifier = Modifier.size(36.dp)) {
                    Icon(VeloceIcons.MoreVert, contentDescription = null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(20.dp))
                }
            }
        }

        // Main Responsive Body
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val bodyW = maxWidth
            val bodyH = maxHeight

            if (isTablet && !tabletSplitMode) {
                // Tablet Focus Mode: centered cinematic cover/video + wide controls
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    val coverMaxH = (bodyH - 220.dp).coerceAtLeast(180.dp)
                    val coverMaxW = (bodyW * 0.70f).coerceAtMost(560.dp)
                    MediaCard(maxW = coverMaxW, maxH = coverMaxH, corner = 22.dp)
                    TransportBlock(
                        compact = false,
                        modifier = Modifier.widthIn(max = 620.dp),
                    )
                }
            } else if (isTablet) {
                // Tablet Split Mode (default always-open): Left artwork + controls, Right Lyrics/Queue/Comments
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(0.47f).fillMaxHeight().padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        val colMaxW = (bodyW * 0.45f - 20.dp).coerceAtLeast(180.dp)
                        val coverMaxH = (bodyH - 210.dp).coerceAtLeast(140.dp)
                        MediaCard(maxW = colMaxW, maxH = coverMaxH, corner = 20.dp)
                        TransportBlock(compact = bodyH < 560.dp)
                    }
                    RightTabbedPanel(
                        selectedTab = activeRightTab,
                        onSelectTab = { activeRightTab = it },
                        showCloseButton = false,
                        onClosePanel = {},
                        modifier = Modifier.weight(0.53f),
                    )
                }
            } else {
                // Phone Landscape: Zero-overlap 2-column layout
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val sideOpen = phoneLandscapeSideTab != null
                    if (!sideOpen) {
                        // Left: Artwork/Video sized strictly to available height
                        Box(
                            modifier = Modifier.weight(0.44f).fillMaxHeight(),
                            contentAlignment = Alignment.Center,
                        ) {
                            MediaCard(
                                maxW = (bodyW * 0.42f).coerceAtLeast(120.dp),
                                maxH = (bodyH - 12.dp).coerceAtLeast(120.dp),
                                corner = 16.dp,
                            )
                        }
                        // Right: Compact controls + Queue/Lyrics/Comments pills
                        Column(
                            modifier = Modifier.weight(0.56f).fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            TransportBlock(compact = true)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf(
                                    Triple(VeloceWidePlayerTab.QUEUE, stringResource(Res.string.veloce_tab_queue), VeloceIcons.Queue),
                                    Triple(VeloceWidePlayerTab.LYRICS, stringResource(Res.string.veloce_tab_lyrics), VeloceIcons.Lyrics),
                                    Triple(VeloceWidePlayerTab.COMMENTS, stringResource(Res.string.veloce_comments_title), VeloceIcons.Comment),
                                ).forEach { (tab, label, icon) ->
                                    Row(
                                        modifier =
                                            Modifier
                                                .weight(1f)
                                                .height(34.dp)
                                                .veloceSurface(shape = CircleShape, elevated = false, state = playerThemeState)
                                                .clickable { phoneLandscapeSideTab = tab }
                                                .padding(horizontal = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = label,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Phone Landscape with Lyrics/Queue/Comments open on right, artwork + mini transport on left
                        Column(
                            modifier = Modifier.weight(0.36f).fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            MediaCard(
                                maxW = (bodyW * 0.34f).coerceAtLeast(100.dp),
                                maxH = (bodyH - 120.dp).coerceAtLeast(96.dp),
                                corner = 14.dp,
                            )
                            Text(
                                text = song.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(onClick = { playerConnection.skipToPrevious() }, modifier = Modifier.size(34.dp)) {
                                    Icon(VeloceIcons.SkipPrevious, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                                Box(
                                    modifier =
                                        Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                            .clickable { playerConnection.togglePlayPause() },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) VeloceIcons.Pause else VeloceIcons.Play,
                                        contentDescription = null,
                                        tint = Color(0xFF0A0D12),
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                IconButton(onClick = { playerConnection.skipToNext() }, modifier = Modifier.size(34.dp)) {
                                    Icon(VeloceIcons.SkipNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                            }
                        }
                        AnimatedContent(
                            targetState = phoneLandscapeSideTab ?: VeloceWidePlayerTab.LYRICS,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
                            label = "phoneLandSideTab",
                            modifier = Modifier.weight(0.64f),
                        ) { tab ->
                            RightTabbedPanel(
                                selectedTab = tab,
                                onSelectTab = { phoneLandscapeSideTab = it },
                                showCloseButton = true,
                                onClosePanel = { phoneLandscapeSideTab = null },
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatWideTimeMs(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val m = totalSec / 60
    val s = totalSec % 60
    return "$m:${s.toString().padStart(2, '0')}"
}
