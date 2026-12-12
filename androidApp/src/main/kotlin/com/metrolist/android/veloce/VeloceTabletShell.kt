package com.metrolist.android.veloce

import android.view.TextureView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.metrolist.android.playback.PlayerConnection
import com.metrolist.shared.api.musicvideo.MusicVideoResolver
import com.metrolist.shared.api.musicvideo.MusicVideoResult
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.liked_songs
import com.metrolist.shared.generated.resources.settings
import com.metrolist.shared.generated.resources.veloce_genre_globe_title
import com.metrolist.shared.generated.resources.veloce_jam_title
import com.metrolist.shared.generated.resources.veloce_nav_home
import com.metrolist.shared.generated.resources.veloce_nav_library
import com.metrolist.shared.generated.resources.veloce_nav_search
import com.metrolist.shared.generated.resources.veloce_stats_title
import com.metrolist.shared.generated.resources.veloce_tab_lyrics
import com.metrolist.shared.generated.resources.veloce_tab_queue
import com.metrolist.shared.generated.resources.veloce_tablet_collapse_sidebar
import com.metrolist.shared.generated.resources.veloce_tablet_expand_sidebar
import com.metrolist.shared.generated.resources.veloce_tablet_now_playing
import com.metrolist.shared.generated.resources.veloce_tablet_open_player
import com.metrolist.shared.generated.resources.veloce_tablet_pinned_playlists
import com.metrolist.shared.generated.resources.veloce_tablet_toggle_panel
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.UserPlaylist
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.model.isVideoSong
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.components.isLikedAsState
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.VeloceColorSource
import com.metrolist.shared.ui.theme.VeloceFullscreenVisualScene
import com.metrolist.shared.ui.theme.VeloceNavBarStyle
import com.metrolist.shared.ui.theme.VeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import kotlin.math.abs

/**
 * Slim vertical navigation rail used in Phone Landscape mode so vertical space is never eaten by a stacked bottom bar.
 */
@Composable
fun VelocePhoneLandscapeRail(
    selectedTab: VeloceTab,
    isAtRoot: Boolean,
    onSelectTab: (VeloceTab) -> Unit,
    onRetapCurrentTab: (VeloceTab) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val themeState = LocalVeloceThemeState.current
    Column(
        modifier =
            modifier
                .fillMaxHeight()
                .displayCutoutPadding()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = 8.dp, top = 8.dp, bottom = 8.dp, end = 4.dp)
                .width(62.dp)
                .veloceSurface(shape = RoundedCornerShape(22.dp), elevated = true, state = themeState)
                .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                Triple(VeloceTab.HOME, VeloceIcons.Home, VeloceIcons.HomeFilled),
                Triple(VeloceTab.SEARCH, VeloceIcons.Search, VeloceIcons.SearchFilled),
                Triple(VeloceTab.LIBRARY, VeloceIcons.Library, VeloceIcons.LibraryFilled),
            ).forEach { (tab, icon, iconFilled) ->
                val active = isAtRoot && selectedTab == tab
                Box(
                    modifier =
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (active) themeState.accentColor.copy(alpha = 0.24f) else Color.Transparent)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                if (active) onRetapCurrentTab(tab) else onSelectTab(tab)
                            },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (active) iconFilled else icon,
                        contentDescription = null,
                        tint = if (active) themeState.accentColor else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
        IconButton(onClick = onOpenSettings, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = VeloceIcons.Settings,
                contentDescription = stringResource(Res.string.settings),
                tint = Color.White.copy(alpha = 0.78f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Dedicated Tablet Sidebar (collapsible on Tablet Landscape, slim rail on Tablet Portrait).
 * Provides instant access to main tabs, Genre Globe, Stats, Settings, Liked Songs, and Pinned Playlists.
 */
@Composable
fun VeloceTabletSidebar(
    selectedTab: VeloceTab,
    topRoute: VeloceRoute?,
    collapsed: Boolean,
    allowExpandToggle: Boolean,
    pinnedPlaylists: List<UserPlaylist>,
    jamParticipantCount: Int = 0,
    onToggleCollapse: () -> Unit,
    onSelectTab: (VeloceTab) -> Unit,
    onRetapCurrentTab: (VeloceTab) -> Unit,
    onOpenGenreGlobe: () -> Unit,
    onOpenListenTogether: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLikedSongs: () -> Unit,
    onOpenPlaylist: (String, String?) -> Unit,
    onGlassBoundsChanged: (Rect) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val themeState = LocalVeloceThemeState.current
    val isFloating = Settings.shared.veloceNavBarStyle == VeloceNavBarStyle.FLOATING
    val effectiveCollapsed = collapsed || !allowExpandToggle
    val targetWidth by animateDpAsState(
        targetValue = if (effectiveCollapsed) 72.dp else 232.dp,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 360f),
        label = "tabletSidebarW",
    )
    val panelCorner = themeState.cornerStyle.panelDp.dp
    val floatingRadius by animateDpAsState(
        targetValue = if (effectiveCollapsed) 36.dp else panelCorner,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 360f),
        label = "tabletSidebarRadius",
    )
    val sidebarShape =
        if (isFloating) {
            RoundedCornerShape(floatingRadius)
        } else {
            RoundedCornerShape(topStart = 0.dp, bottomStart = 0.dp, topEnd = panelCorner, bottomEnd = panelCorner)
        }

    Column(
        modifier =
            modifier
                .fillMaxHeight()
                .then(
                    if (isFloating) {
                        Modifier
                            .statusBarsPadding()
                            .padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 6.dp)
                            .width(targetWidth)
                            .onGloballyPositioned { onGlassBoundsChanged(it.boundsInRoot()) }
                            .shadow(
                                elevation = 14.dp,
                                shape = sidebarShape,
                                ambientColor = themeState.accentColor.copy(alpha = 0.24f),
                                spotColor = Color.Black.copy(alpha = 0.55f),
                            )
                            .veloceSurface(shape = sidebarShape, elevated = true, state = themeState)
                            .padding(horizontal = if (effectiveCollapsed) 8.dp else 12.dp, vertical = 12.dp)
                    } else {
                        Modifier
                            .padding(end = 6.dp)
                            .width(targetWidth)
                            .onGloballyPositioned { onGlassBoundsChanged(it.boundsInRoot()) }
                            .veloceSurface(shape = sidebarShape, elevated = true, state = themeState)
                            .statusBarsPadding()
                            .padding(horizontal = if (effectiveCollapsed) 8.dp else 12.dp, vertical = 12.dp)
                    },
                ),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Animated panel expand/collapse toggle (sleek dock partition + morphing chevron)
        if (allowExpandToggle) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = if (effectiveCollapsed) 0.dp else 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = if (effectiveCollapsed) Arrangement.Center else Arrangement.End,
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(10.dp))
                            .clickable(onClick = onToggleCollapse),
                    contentAlignment = Alignment.Center,
                ) {
                    VeloceAnimatedSidebarToggleIcon(
                        collapsed = effectiveCollapsed,
                        tint = Color.White.copy(alpha = 0.88f),
                        accent = themeState.accentColor,
                    )
                }
            }
        }

            SidebarNavItem(
                label = stringResource(Res.string.veloce_nav_home),
                icon = if (topRoute == null && selectedTab == VeloceTab.HOME) VeloceIcons.HomeFilled else VeloceIcons.Home,
                selected = topRoute == null && selectedTab == VeloceTab.HOME,
                collapsed = effectiveCollapsed,
                isFloating = isFloating,
                accentColor = themeState.accentColor,
                onClick = {
                    if (topRoute == null && selectedTab == VeloceTab.HOME) {
                        onRetapCurrentTab(VeloceTab.HOME)
                    } else {
                        onSelectTab(VeloceTab.HOME)
                    }
                },
            )
            SidebarNavItem(
                label = stringResource(Res.string.veloce_nav_search),
                icon = if (topRoute == null && selectedTab == VeloceTab.SEARCH) VeloceIcons.SearchFilled else VeloceIcons.Search,
                selected = topRoute == null && selectedTab == VeloceTab.SEARCH,
                collapsed = effectiveCollapsed,
                isFloating = isFloating,
                accentColor = themeState.accentColor,
                onClick = {
                    if (topRoute == null && selectedTab == VeloceTab.SEARCH) {
                        onRetapCurrentTab(VeloceTab.SEARCH)
                    } else {
                        onSelectTab(VeloceTab.SEARCH)
                    }
                },
            )
            SidebarNavItem(
                label = stringResource(Res.string.veloce_nav_library),
                icon = if (topRoute == null && selectedTab == VeloceTab.LIBRARY) VeloceIcons.LibraryFilled else VeloceIcons.Library,
                selected = topRoute == null && selectedTab == VeloceTab.LIBRARY,
                collapsed = effectiveCollapsed,
                isFloating = isFloating,
                accentColor = themeState.accentColor,
                onClick = {
                    if (topRoute == null && selectedTab == VeloceTab.LIBRARY) {
                        onRetapCurrentTab(VeloceTab.LIBRARY)
                    } else {
                        onSelectTab(VeloceTab.LIBRARY)
                    }
                },
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                color = Color.White.copy(alpha = 0.10f),
            )

            // Direct quick shortcuts: Genre Globe, Listen Together (Jam), Stats, Settings
            SidebarNavItem(
                label = stringResource(Res.string.veloce_genre_globe_title),
                icon = VeloceIcons.Globe,
                selected = topRoute is VeloceRoute.GenreGlobe,
                collapsed = effectiveCollapsed,
                isFloating = isFloating,
                accentColor = themeState.accentColor,
                onClick = onOpenGenreGlobe,
            )
            SidebarNavItem(
                label = stringResource(Res.string.veloce_jam_title),
                icon = VeloceIcons.Group,
                selected = topRoute is VeloceRoute.ListenTogether,
                collapsed = effectiveCollapsed,
                isFloating = isFloating,
                accentColor = themeState.accentColor,
                badgeCount = jamParticipantCount,
                onClick = onOpenListenTogether,
            )
            SidebarNavItem(
                label = stringResource(Res.string.veloce_stats_title),
                icon = VeloceIcons.BarChart,
                selected = topRoute is VeloceRoute.Stats,
                collapsed = effectiveCollapsed,
                isFloating = isFloating,
                accentColor = themeState.accentColor,
                onClick = onOpenStats,
            )
            SidebarNavItem(
                label = stringResource(Res.string.settings),
                icon = VeloceIcons.Settings,
                selected = topRoute is VeloceRoute.SettingsPage,
                collapsed = effectiveCollapsed,
                isFloating = isFloating,
                accentColor = themeState.accentColor,
                onClick = onOpenSettings,
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp),
                color = Color.White.copy(alpha = 0.10f),
            )

            // Scrollable Liked Songs & Pinned Playlists section
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (!effectiveCollapsed) {
                    Text(
                        text = stringResource(Res.string.veloce_tablet_pinned_playlists),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeState.secondaryTextColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                    )
                }
                SidebarNavItem(
                    label = stringResource(Res.string.liked_songs),
                    icon = VeloceIcons.HeartFilled,
                    selected = topRoute is VeloceRoute.AutoPlaylist,
                    collapsed = effectiveCollapsed,
                    isFloating = isFloating,
                    accentColor = themeState.accentColor,
                    onClick = onOpenLikedSongs,
                )
            pinnedPlaylists.take(10).forEach { pl ->
                val isSelected = topRoute is VeloceRoute.Playlist && topRoute.id == pl.id
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) themeState.accentColor.copy(alpha = 0.20f) else Color.Transparent)
                            .clickable { onOpenPlaylist(pl.id, pl.thumbnailUrl) }
                            .padding(horizontal = if (effectiveCollapsed) 6.dp else 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (effectiveCollapsed) Arrangement.Center else Arrangement.spacedBy(10.dp),
                ) {
                    VeloceArtworkImage(
                        url = pl.thumbnailUrl,
                        contentDescription = pl.name,
                        shape = RoundedCornerShape(7.dp),
                        modifier = Modifier.size(30.dp),
                    )
                    if (!effectiveCollapsed) {
                        Text(
                            text = pl.name,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.84f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    collapsed: Boolean,
    isFloating: Boolean,
    accentColor: Color,
    badgeCount: Int = 0,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(
        targetValue =
            when {
                selected && isFloating -> accentColor.copy(alpha = 0.30f)
                selected -> accentColor.copy(alpha = 0.20f)
                else -> Color.Transparent
            },
        animationSpec = tween(200),
        label = "sidebarItemBg",
    )
    val bubbleScale by animateFloatAsState(
        targetValue = if (selected && isFloating) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "sidebarBubbleScale",
    )
    val itemShape = if (isFloating) CircleShape else RoundedCornerShape(12.dp)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = bubbleScale
                    scaleY = bubbleScale
                }
                .clip(itemShape)
                .background(bg)
                .then(
                    if (selected && isFloating) {
                        Modifier.border(1.dp, accentColor.copy(alpha = 0.55f), itemShape)
                    } else {
                        Modifier
                    },
                )
                .clickable(onClick = onClick)
                .padding(horizontal = if (collapsed) 0.dp else 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (collapsed) Arrangement.Center else Arrangement.spacedBy(12.dp),
    ) {
        if (selected && !isFloating && !collapsed) {
            Box(
                modifier =
                    Modifier
                        .width(3.dp)
                        .height(18.dp)
                        .clip(CircleShape)
                        .background(accentColor),
            )
        }
        Box(contentAlignment = Alignment.TopEnd) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected || badgeCount > 0) accentColor else Color.White.copy(alpha = 0.78f),
                modifier = Modifier.size(21.dp),
            )
            if (collapsed && badgeCount > 0) {
                Box(
                    modifier =
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E)),
                )
            }
        }
        if (!collapsed) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else Color.White.copy(alpha = 0.84f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (badgeCount > 0) {
                Box(
                    modifier =
                        Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E).copy(alpha = 0.24f))
                            .border(1.dp, Color(0xFF22C55E).copy(alpha = 0.65f), CircleShape)
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "$badgeCount",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4ADE80),
                    )
                }
            }
        }
    }
}

/**
 * Full-width Desktop/Tablet bottom player dock with live interactive seek bar,
 * transport controls, like button, right-panel toggle, and fullscreen player button.
 */
@Composable
fun VeloceTabletBottomPlayerBar(
    playerConnection: PlayerConnection,
    song: SongItem,
    isPlaying: Boolean,
    rightPaneOpen: Boolean,
    showRightPaneToggle: Boolean,
    onToggleRightPane: () -> Unit,
    onExpandPlayer: () -> Unit,
    onOpenArtist: (String) -> Unit,
    onGlassBoundsChanged: (Rect) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val themeState = LocalVeloceThemeState.current
    val currentPosition by playerConnection.currentPosition.collectAsState()
    val duration by playerConnection.duration.collectAsState()
    val shuffleEnabled by playerConnection.shuffleModeEnabled.collectAsState()
    val repeatMode by playerConnection.repeatMode.collectAsState()
    val liked = SongLikeState.isLikedAsState(song.id)

    val safeDuration = duration.coerceAtLeast(1L)
    var scrubFraction by remember(song.id) { mutableStateOf<Float?>(null) }
    val progress = scrubFraction ?: (currentPosition.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    val displayPosMs = scrubFraction?.let { (it * safeDuration).toLong() } ?: currentPosition

    val allowBarSwipeSkip = Settings.shared.veloceTabletGestureBottomBarSwipeSkip
    val allowBarSwipeExpand = Settings.shared.veloceTabletGestureBottomBarSwipeUpExpand

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .height(86.dp)
                .onGloballyPositioned { onGlassBoundsChanged(it.boundsInRoot()) }
                .veloceSurface(shape = RoundedCornerShape(20.dp), elevated = true, state = themeState)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onExpandPlayer,
                )
                .pointerInput(allowBarSwipeExpand) {
                    if (!allowBarSwipeExpand) return@pointerInput
                    val expandThresholdPx = 46.dp.toPx()
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        var totalDx = 0f
                        var totalDy = 0f
                        var fired = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: break
                            if (!change.pressed) break
                            val delta = change.positionChange()
                            totalDx += delta.x
                            totalDy += delta.y
                            if (!fired && totalDy < -expandThresholdPx && abs(totalDy) > abs(totalDx) * 1.35f) {
                                change.consume()
                                fired = true
                                onExpandPlayer()
                            }
                        }
                    }
                }
                .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Left: Artwork + Title/Artist + Like — tap ALWAYS opens full player; horizontal swipe skips track (no ripple box!)
        Row(
            modifier =
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onExpandPlayer,
                    )
                    .pointerInput(song.id, allowBarSwipeSkip) {
                        if (!allowBarSwipeSkip) return@pointerInput
                        val skipThresholdPx = 56.dp.toPx()
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            var totalDx = 0f
                            var totalDy = 0f
                            var swiped = false
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull() ?: break
                                if (!change.pressed) break
                                val delta = change.positionChange()
                                totalDx += delta.x
                                totalDy += delta.y
                                if (!swiped && abs(totalDx) > skipThresholdPx && abs(totalDx) > abs(totalDy) * 1.4f) {
                                    change.consume()
                                    swiped = true
                                    if (totalDx < 0f) {
                                        playerConnection.skipToNext()
                                    } else {
                                        playerConnection.skipToPrevious()
                                    }
                                }
                            }
                        }
                    }
                    .padding(end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            VeloceArtworkImage(
                url = song.displayThumbnailUrl,
                contentDescription = song.title,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(54.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val artistLabel = song.artists.joinToString(", ") { it.name }.ifBlank { "-" }
                Text(
                    text = artistLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = themeState.secondaryTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = { SongLikeState.toggleLike(song) },
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = if (liked) VeloceIcons.HeartFilled else VeloceIcons.Heart,
                    contentDescription = null,
                    tint = if (liked) themeState.accentColor else Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        // Center: Transport buttons + live seek bar
        Column(
            modifier = Modifier.weight(1.45f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                IconButton(
                    onClick = { playerConnection.toggleShuffle() },
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = VeloceIcons.Shuffle,
                        contentDescription = null,
                        tint = if (shuffleEnabled) themeState.accentColor else Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(
                    onClick = { playerConnection.skipToPrevious() },
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = VeloceIcons.SkipPrevious,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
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
                        tint = Color(0xFF0A0D12),
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(
                    onClick = { playerConnection.skipToNext() },
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = VeloceIcons.SkipNext,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
                IconButton(
                    onClick = { playerConnection.cycleRepeatMode() },
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = if (repeatMode == Player.REPEAT_MODE_ONE) VeloceIcons.RepeatOne else VeloceIcons.Repeat,
                        contentDescription = null,
                        tint = if (repeatMode != Player.REPEAT_MODE_OFF) themeState.accentColor else Color.White.copy(alpha = 0.65f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = formatTabletTimeMs(displayPosMs),
                    fontSize = 10.5.sp,
                    color = themeState.secondaryTextColor,
                )
                VeloceSeekBar(
                    progress = progress,
                    accentColor = themeState.accentColor,
                    thumbColor = Color.White,
                    seekBarStyle = Settings.shared.veloceSeekBarStyle,
                    gradientMode = Settings.shared.veloceSeekBarGradientMode,
                    shimmerEnabled = false,
                    onScrub = { scrubFraction = it },
                    onScrubFinished = { frac ->
                        scrubFraction = null
                        playerConnection.seekTo((frac * safeDuration).toLong())
                    },
                    onScrubCancel = { scrubFraction = null },
                    modifier = Modifier.weight(1f).height(20.dp),
                )
                Text(
                    text = formatTabletTimeMs(duration),
                    fontSize = 10.5.sp,
                    color = themeState.secondaryTextColor,
                )
            }
        }

        // Right: Now Playing Panel toggle + Fullscreen Player button
        Row(
            modifier = Modifier.weight(0.65f),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showRightPaneToggle) {
                Box(
                    modifier =
                        Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (rightPaneOpen) themeState.accentColor.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.08f))
                            .clickable(onClick = onToggleRightPane),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = VeloceIcons.Lyrics,
                        contentDescription = stringResource(Res.string.veloce_tablet_toggle_panel),
                        tint = if (rightPaneOpen) themeState.accentColor else Color.White.copy(alpha = 0.86f),
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            Box(
                modifier =
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable(onClick = onExpandPlayer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = VeloceIcons.Fullscreen,
                    contentDescription = stringResource(Res.string.veloce_tablet_open_player),
                    tint = Color.White,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

/**
 * Spotify-style sleek right-edge sliver tab shown when the Tablet Right Now-Playing panel is closed,
 * allowing one-tap or leftward-swipe expansion anytime.
 */
@Composable
fun VeloceTabletRightPaneEdgeHandle(
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val themeState = LocalVeloceThemeState.current
    val shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)
    Box(
        modifier =
            modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .padding(vertical = 10.dp)
                .width(24.dp)
                .pointerInput(Unit) {
                    val thresholdPx = 28.dp.toPx()
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        var totalDx = 0f
                        var opened = false
                        while (true) {
                            val ev = awaitPointerEvent()
                            val c = ev.changes.firstOrNull() ?: break
                            if (!c.pressed) break
                            totalDx += c.positionChange().x
                            if (!opened && totalDx < -thresholdPx) {
                                c.consume()
                                opened = true
                                onOpen()
                            }
                        }
                    }
                },
        contentAlignment = Alignment.CenterEnd,
    ) {
        Box(
            modifier =
                Modifier
                    .width(22.dp)
                    .height(84.dp)
                    .veloceSurface(shape = shape, elevated = true, state = themeState)
                    .background(Color(0x99121620), shape)
                    .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
                    .clickable(onClick = onOpen),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = VeloceIcons.ChevronLeft,
                contentDescription = stringResource(Res.string.veloce_tablet_toggle_panel),
                tint = themeState.accentColor,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

/**
 * Spotify-style collapsible right-side "Now Playing" panel for Tablet Landscape:
 * Top compact Song|Video toggle + Medium Square Cover/Live Video player (tap opens full player) +
 * Track/Artist/Like row + Lyrics | Queue card underneath.
 */
@Composable
fun VeloceTabletRightNowPlayingPane(
    playerConnection: PlayerConnection,
    song: SongItem,
    isPlaying: Boolean,
    allowInlineVideo: Boolean = true,
    onExpandPlayer: () -> Unit,
    onClose: () -> Unit,
    onOpenArtist: (String) -> Unit,
    onGlassBoundsChanged: (Rect) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val themeState = LocalVeloceThemeState.current
    val settings = Settings.shared
    val stageThemeState = resolveFullscreenLyricsTheme(themeState, settings)
    val visualScene = settings.veloceFullscreenVisualScene
    val queue by playerConnection.queueSongs.collectAsState()
    val currentIndex by playerConnection.currentMediaItemIndex.collectAsState()
    val currentPosition by playerConnection.currentPosition.collectAsState()
    val duration by playerConnection.duration.collectAsState()
    val isVideoModeActive by playerConnection.isVideoModeActive.collectAsState()
    val isVideoModeResolving by playerConnection.isVideoModeResolving.collectAsState()
    val liked = SongLikeState.isLikedAsState(song.id)
    val musicVideoResolver: MusicVideoResolver = koinInject()
    val openSongMenu = LocalVeloceOpenSongMenu.current
    var activeTab by remember { mutableIntStateOf(1) } // Default to Lyrics (Vertical Full-Screen Stage!)
    var translateEnabled by remember(song.id) { mutableStateOf(false) }
    var isTranslationDisabled by remember(song.id) { mutableStateOf(false) }
    var hasMusicVideo by remember(song.id) { mutableStateOf(song.isVideoSong || isVideoModeActive) }
    var videoAspectRatio by remember(song.id) { mutableFloatStateOf(16f / 9f) }

    LaunchedEffect(song.id, settings.veloceDataSaverDisableVideo) {
        if (settings.veloceDataSaverDisableVideo) {
            hasMusicVideo = false
            return@LaunchedEffect
        }
        if (song.isVideoSong || isVideoModeActive) {
            hasMusicVideo = true
            return@LaunchedEffect
        }
        val resolved =
            withContext(Dispatchers.IO) {
                runCatching { musicVideoResolver.resolveMusicVideo(song) is MusicVideoResult.Found }.getOrDefault(false)
            }
        hasMusicVideo = resolved
    }

    val showInlineVideo = allowInlineVideo && isVideoModeActive && !settings.veloceDataSaverDisableVideo
    var rightPaneVideoTexture by remember(song.id) { mutableStateOf<TextureView?>(null) }
    if (allowInlineVideo) {
        rememberVeloceVideoPaletteState(
            songId = song.id,
            textureView = rightPaneVideoTexture,
            enabled =
                !settings.veloceBatterySaverEnabled &&
                    settings.veloceVideoColorAutoEnabled &&
                    themeState.colorSource == VeloceColorSource.ALBUM_ART_AUTO,
            isVideoActive = showInlineVideo,
            isPlaying = isPlaying,
            useLearnedInAudio = settings.veloceVideoColorUseLearnedInAudio,
            engineMode = settings.veloceVideoColorEngineMode,
            samplingMode = settings.veloceVideoColorSamplingMode,
            memoryMode = settings.veloceVideoColorMemoryMode,
        )
    }
    val useTurntable = visualScene == VeloceFullscreenVisualScene.VINYL_TURNTABLE && !showInlineVideo
    val useCassette = visualScene == VeloceFullscreenVisualScene.RETRO_CASSETTE && !showInlineVideo
    val spinTransition = rememberInfiniteTransition(label = "rightPaneVinylSpin")
    val spinAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(durationMillis = 14_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
        label = "rightPaneSpinAngle",
    )

    val panelCorner = themeState.cornerStyle.panelDp.dp
    val cardCorner = themeState.cornerStyle.cardDp.dp
    val panelShape = RoundedCornerShape(panelCorner)

    Box(
        modifier =
            modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .padding(start = 6.dp, top = 10.dp, bottom = 10.dp, end = 10.dp)
                .width(348.dp)
                .onGloballyPositioned { onGlassBoundsChanged(it.boundsInRoot()) }
                .clip(panelShape)
                .veloceSurface(shape = panelShape, elevated = true, state = themeState),
    ) {
        // Live Vertical Full-Screen Visual Scene Backdrop behind BOTH Lyrics and Queue tabs!
        VeloceFullscreenVisualSceneBackdrop(
            scene = visualScene,
            artworkUrl = song.displayThumbnailUrl,
            isPlaying = isPlaying,
            themeState = stageThemeState,
            isPreview = false,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (activeTab == 0) 0.44f else 0.24f)),
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Panel Header: Song|Video chip + Fullscreen + Collapse '>'
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                VeloceVideoModeChipSwitch(
                    isVideoSelected = (isVideoModeActive || isVideoModeResolving) && !settings.veloceDataSaverDisableVideo,
                    isResolving = isVideoModeResolving,
                    videoEnabled = hasMusicVideo && !settings.veloceDataSaverDisableVideo,
                    themeState = stageThemeState,
                    compact = true,
                    onSelectVideo = { wantVideo ->
                        if (!settings.veloceDataSaverDisableVideo) {
                            playerConnection.setVideoMode(wantVideo)
                        }
                    },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onExpandPlayer, modifier = Modifier.size(30.dp)) {
                        Icon(VeloceIcons.Fullscreen, contentDescription = null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(30.dp)) {
                        Icon(VeloceIcons.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(19.dp))
                    }
                }
            }

            // Vertical Full-Screen Stage Media (Live Video / Interactive Vinyl Turntable / Retro Cassette / Square Cover)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    showInlineVideo -> {
                        val mediaShape = RoundedCornerShape(cardCorner)
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(182.dp)
                                    .shadow(14.dp, mediaShape)
                                    .clip(mediaShape)
                                    .background(Color.Black.copy(alpha = 0.25f))
                                    .clickable(onClick = onExpandPlayer),
                            contentAlignment = Alignment.Center,
                        ) {
                            VeloceVideoSurface(
                                player = playerConnection.videoPlayer,
                                artworkUrl = song.displayThumbnailUrl,
                                cornerRadius = cardCorner,
                                cropToFill = true,
                                rebindKey = Triple(song.id, isVideoModeActive, "right_pane"),
                                onTextureViewChanged = { rightPaneVideoTexture = it },
                                onVideoAspectRatioChanged = { ratio ->
                                    if (ratio != null && ratio.isFinite() && ratio > 0.2f) {
                                        videoAspectRatio = ratio
                                    }
                                },
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    useTurntable -> {
                        VeloceVinylTurntableView(
                            artworkUrl = song.displayThumbnailUrl,
                            title = song.title,
                            size = 192.dp,
                            isPlaying = isPlaying && !settings.veloceBatterySaverEnabled,
                            rotationAngle = spinAngle,
                            accentColor = stageThemeState.accentColor,
                            showTonearm = true,
                            interactive = true,
                            currentPositionMs = currentPosition,
                            durationMs = duration,
                            onPauseForScratch = {
                                if (playerConnection.isPlaying.value) {
                                    playerConnection.togglePlayPause()
                                }
                            },
                            onResumeFromScratch = { playerConnection.play() },
                            onScrubPosition = { ms -> playerConnection.seekTo(ms) },
                        )
                    }

                    useCassette -> {
                        Box(modifier = Modifier.clickable(onClick = onExpandPlayer)) {
                            VeloceRetroCassetteView(
                                artworkUrl = song.displayThumbnailUrl,
                                title = song.title,
                                width = 264.dp,
                                height = 166.dp,
                                isPlaying = isPlaying && !settings.veloceBatterySaverEnabled,
                                rotationAngle = spinAngle * 1.6f,
                                accentColor = stageThemeState.accentColor,
                            )
                        }
                    }

                    else -> {
                        val mediaShape = RoundedCornerShape(cardCorner)
                        Box(
                            modifier =
                                Modifier
                                    .size(204.dp)
                                    .shadow(16.dp, mediaShape)
                                    .clip(mediaShape)
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .clickable(onClick = onExpandPlayer),
                            contentAlignment = Alignment.Center,
                        ) {
                            VeloceArtworkImage(
                                url = song.displayThumbnailUrl,
                                contentDescription = song.title,
                                shape = mediaShape,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }

            // Track Title + Artist + Like Button
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f).clickable(onClick = onExpandPlayer),
                ) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = song.artists.joinToString(", ") { it.name }.ifBlank { "-" },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.76f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier =
                            Modifier.clickable(enabled = song.artists.firstOrNull()?.id != null) {
                                song.artists.firstOrNull()?.id?.let(onOpenArtist)
                            },
                    )
                }
                IconButton(
                    onClick = { SongLikeState.toggleLike(song) },
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = if (liked) VeloceIcons.HeartFilled else VeloceIcons.Heart,
                        contentDescription = null,
                        tint = if (liked) stageThemeState.accentColor else Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            // Lyrics | Queue Segmented Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    1 to stringResource(Res.string.veloce_tab_lyrics),
                    0 to stringResource(Res.string.veloce_tab_queue),
                ).forEach { (idx, label) ->
                    val selected = activeTab == idx
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (selected) stageThemeState.accentColor.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.24f))
                                .border(
                                    width = 1.dp,
                                    color = if (selected) stageThemeState.accentColor.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.14f),
                                    shape = CircleShape,
                                ).clickable { activeTab = idx }
                                .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.76f),
                        )
                    }
                }
            }

            // Active Tab Body (Transparent over live Full-Screen Visual Scene!)
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (activeTab == 0) {
                    LazyColumn(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black.copy(alpha = 0.22f)),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        itemsIndexed(queue, key = { idx, item -> "tp_${idx}_${item.id}" }) { idx, item ->
                            VeloceSongRow(
                                song = item,
                                isPlayingNow = idx == currentIndex || item.id == song.id,
                                onClick = { playerConnection.skipToQueueItem(idx) },
                                onMoreClick = { openSongMenu(item) },
                                swipeEnabled = false,
                            )
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize()) {
                        VeloceIntegratedLyricsView(
                            song = song,
                            isPlaying = isPlaying,
                            isVideoModeActive = isVideoModeActive,
                            currentPositionMs = currentPosition,
                            primaryCoverColor = stageThemeState.accentColor,
                            playerThemeState = stageThemeState,
                            horizontalPadding = 0.dp,
                            transparentCard = true,
                            translateEnabled = translateEnabled && !isTranslationDisabled,
                            onTranslationDisabledChanged = { isTranslationDisabled = it },
                            onSeekTo = { ms -> playerConnection.seekTo(ms) },
                        )
                        if (!isTranslationDisabled) {
                            Box(
                                modifier =
                                    Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(10.dp)
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (translateEnabled) stageThemeState.accentColor.copy(alpha = 0.34f) else Color(0xCC0D1119),
                                        ).border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                                        .clickable { translateEnabled = !translateEnabled },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = VeloceIcons.Translate,
                                    contentDescription = null,
                                    tint = if (translateEnabled) stageThemeState.accentColor else Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Sleek animated dock-partition + chevron icon for collapsing/expanding the tablet sidebar.
 */
@Composable
private fun VeloceAnimatedSidebarToggleIcon(
    collapsed: Boolean,
    tint: Color,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val progress by animateFloatAsState(
        targetValue = if (collapsed) 0f else 1f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 340f),
        label = "sidebarToggleIcon",
    )
    Canvas(modifier = modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val strokeW = 1.7.dp.toPx()
        // Outer rounded dock rectangle
        drawRoundRect(
            color = tint.copy(alpha = 0.85f),
            topLeft = Offset(strokeW / 2f, strokeW / 2f),
            size = Size(w - strokeW, h - strokeW),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = Stroke(width = strokeW),
        )
        // Animated vertical sidebar partition line
        val dividerX = w * (0.33f + 0.12f * progress)
        drawLine(
            color = if (progress > 0.5f) accent else tint.copy(alpha = 0.85f),
            start = Offset(dividerX, strokeW * 1.1f),
            end = Offset(dividerX, h - strokeW * 1.1f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round,
        )
        // Tiny morphing directional chevron inside the right side
        val cx = w * 0.69f
        val cy = h * 0.5f
        val dir = 1f - 2f * progress // +1 = pointing right (expand), -1 = pointing left (collapse)
        val chevW = w * 0.11f * dir
        val chevH = h * 0.16f
        val path =
            Path().apply {
                moveTo(cx - chevW, cy - chevH)
                lineTo(cx + chevW, cy)
                lineTo(cx - chevW, cy + chevH)
            }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = strokeW * 0.92f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

private fun formatTabletTimeMs(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0L) / 1000L).toInt()
    val m = totalSec / 60
    val s = totalSec % 60
    return "$m:${s.toString().padStart(2, '0')}"
}
