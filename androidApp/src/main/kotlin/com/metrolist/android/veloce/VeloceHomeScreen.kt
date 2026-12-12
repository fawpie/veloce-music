@file:OptIn(ExperimentalMaterial3Api::class)

package com.metrolist.android.veloce

import android.content.Intent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.android.LocalPlaylistAdder
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.viewmodels.HomeViewModel
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.db.entities.toSongItem
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.album
import com.metrolist.shared.generated.resources.playlist
import com.metrolist.shared.generated.resources.retry
import com.metrolist.shared.generated.resources.veloce_podcast
import com.metrolist.shared.generated.resources.veloce_add_to_queue
import com.metrolist.shared.generated.resources.veloce_all
import com.metrolist.shared.generated.resources.veloce_discover_new_songs
import com.metrolist.shared.generated.resources.veloce_featured_artists
import com.metrolist.shared.generated.resources.veloce_forgotten_favorites
import com.metrolist.shared.generated.resources.veloce_greeting_afternoon
import com.metrolist.shared.generated.resources.veloce_greeting_evening
import com.metrolist.shared.generated.resources.veloce_greeting_morning
import com.metrolist.shared.generated.resources.veloce_greeting_night
import com.metrolist.shared.generated.resources.veloce_listen_again
import com.metrolist.shared.generated.resources.veloce_play_all
import com.metrolist.shared.generated.resources.veloce_quick_picks
import com.metrolist.shared.generated.resources.veloce_recommended_albums_playlists
import com.metrolist.shared.generated.resources.veloce_share
import com.metrolist.shared.generated.resources.veloce_speed_dial_title
import com.metrolist.shared.generated.resources.veloce_your_playlists
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.EpisodeItem
import com.metrolist.shared.model.HomeSection
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.PodcastItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.model.isLibrarySection
import com.metrolist.shared.model.toSongItem
import com.metrolist.shared.playback.QualityGuard
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.VeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import java.util.Calendar
import kotlin.random.Random

@Composable
fun VeloceHomeScreen(
    homeViewModel: HomeViewModel,
    bottomPadding: Dp,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenPlaylist: (String, String?) -> Unit,
    onOpenPodcast: (String, String?, String?) -> Unit = { _, _, _ -> },
    onOpenSongFeed: (String, List<SongItem>, String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAccount: () -> Unit,
) {
    val homeState by homeViewModel.shared.uiState.collectAsState()
    val layoutSpec = LocalVeloceLayoutSpec.current
    val hPad = layoutSpec.horizontalPadding
    val playerConnection = LocalPlayerConnection.current
    val openSongMenu = LocalVeloceOpenSongMenu.current
    val addToPlaylist = LocalPlaylistAdder.current
    val database: MusicDatabase = koinInject()
    val context = LocalContext.current
    val currentSong by playerConnection?.currentSong?.collectAsState() ?: remember { mutableStateOf(null) }
    val likedSongs by SongLikeState.likedSongs.collectAsState()
    val themeState = LocalVeloceThemeState.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var speedDialMenuItem by remember { mutableStateOf<YTItem?>(null) }
    val previewTracks = remember { mutableStateMapOf<String, List<SongItem>>() }

    val greeting =
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> stringResource(Res.string.veloce_greeting_morning)
            in 12..16 -> stringResource(Res.string.veloce_greeting_afternoon)
            in 17..21 -> stringResource(Res.string.veloce_greeting_evening)
            else -> stringResource(Res.string.veloce_greeting_night)
        }

    fun openItem(item: YTItem) {
        when (item) {
            is SongItem -> playerConnection?.playSong(item, "")
            is EpisodeItem -> playerConnection?.playSong(item.toSongItem(), "")
            is AlbumItem -> onOpenAlbum(item.id)
            is ArtistItem -> onOpenArtist(item.id)
            is PlaylistItem -> onOpenPlaylist(item.id, item.thumbnail)
            is PodcastItem -> onOpenPodcast(item.id, item.title, item.thumbnail)
            else -> Unit
        }
    }

    val isChipFiltered = homeState.selectedChip != null

    // Speed Dial directly from YouTube Music's own algorithm (adaptive grid size per screen)
    val speedDialCols = layoutSpec.speedDialColumns
    val speedDialRowsPerPage = if (layoutSpec.isPhoneLandscape || layoutSpec.isTablet) 2 else 3
    val speedDialPageSize = speedDialCols * speedDialRowsPerPage
    val speedDialPages =
        remember(homeState.speedDialItems, homeState.recentlyPlayed, speedDialPageSize, isChipFiltered) {
            if (isChipFiltered) {
                emptyList()
            } else {
                val base = homeState.speedDialItems.ifEmpty { homeState.recentlyPlayed }
                val filtered =
                    base.filter { item ->
                        when (item) {
                            is SongItem -> QualityGuard.evaluateFast(item) == null
                            else -> true
                        }
                    }.distinctBy { it.id }
                filtered.take(speedDialPageSize * 3).chunked(speedDialPageSize).take(3)
            }
        }

    // Native YouTube Music Quick Picks + QualityGuard (Layer 1 fast + Layer 2 async popularity verification)
    val rawQuickPicks =
        remember(homeState.quickPicks, isChipFiltered) {
            if (isChipFiltered) emptyList() else QualityGuard.filterDisplayFast(homeState.quickPicks.distinctBy { it.id })
        }
    var verifiedQuickPicks by remember(rawQuickPicks) { mutableStateOf(rawQuickPicks) }
    LaunchedEffect(rawQuickPicks) {
        if (rawQuickPicks.isNotEmpty() && Settings.shared.qualityGuardEnabled &&
            (Settings.shared.qualityGuardMinViewsEnabled || Settings.shared.qualityGuardMinLikesEnabled)
        ) {
            val verified =
                withContext(Dispatchers.IO) {
                    QualityGuard.filterVerified(
                        songs = rawQuickPicks.take(20),
                        maxKeep = 20,
                        enforceDiscoveryFloor = false,
                    )
                }
            if (verified.isNotEmpty()) {
                verifiedQuickPicks = (verified + rawQuickPicks.drop(20)).distinctBy { it.id }
            }
        }
    }
    val quickPickSongs = verifiedQuickPicks

    // Native YouTube Music Keep Listening / Listen Again
    val listenAgainSongs =
        remember(homeState.keepListening, homeState.recentlyPlayed, isChipFiltered) {
            if (isChipFiltered) {
                emptyList()
            } else {
                QualityGuard.filterDisplayFast((homeState.keepListening + homeState.recentlyPlayed).distinctBy { it.id })
            }
        }

    // Native YouTube Music Forgotten Favorites
    val forgottenFavorites =
        remember(homeState.forgottenFavorites, isChipFiltered) {
            if (isChipFiltered) {
                emptyList()
            } else {
                QualityGuard.filterDisplayFast(homeState.forgottenFavorites.distinctBy { it.id })
            }
        }

    // Native YouTube Music dynamic home sections in their exact algorithm order (filtered only by QualityGuard)
    val nativeHomeSections =
        remember(
            homeState.sections,
            homeState.data,
            homeState.discoverySections,
            homeState.trending,
            homeState.newReleases,
            homeState.communityPlaylist,
            homeState.podcasts,
            homeState.similarRecommendations,
            isChipFiltered,
        ) {
            val baseSections =
                (homeState.sections.ifEmpty { homeState.data.orEmpty() } + homeState.discoverySections)
                    .filterNot { it.isLibrarySection() }
                    .distinctBy { it.title.trim().lowercase() }
                    .mapNotNull { sec ->
                        val cleaned =
                            sec.items
                                .filter { item ->
                                    when (item) {
                                        is SongItem -> QualityGuard.evaluateFast(item) == null
                                        else -> true
                                    }
                                }.distinctBy { it.id }
                        if (cleaned.isEmpty()) null else sec.copy(items = cleaned)
                    }
            baseSections
        }

    val trendingSongs =
        remember(homeState.trending, isChipFiltered) {
            if (isChipFiltered) emptyList() else QualityGuard.filterDisplayFast(homeState.trending.distinctBy { it.id })
        }

    val similarRecommendations =
        remember(homeState.similarRecommendations, isChipFiltered) {
            if (isChipFiltered) emptyList() else homeState.similarRecommendations
        }

    val newReleases =
        remember(homeState.newReleases, isChipFiltered) {
            if (isChipFiltered) emptyList() else homeState.newReleases.distinctBy { it.id }
        }

    val communityPlaylists =
        remember(homeState.communityPlaylist, isChipFiltered) {
            if (isChipFiltered) emptyList() else homeState.communityPlaylist.distinctBy { it.id }
        }

    val yourPlaylists =
        remember(homeState.userPlaylists, isChipFiltered) {
            if (isChipFiltered) emptyList() else homeState.userPlaylists.distinctBy { it.id }.take(12)
        }

    // Proactively prefetch visible home artwork so tiles render without black boxes
    val prefetchUrls =
        remember(speedDialPages, quickPickSongs, listenAgainSongs, nativeHomeSections, newReleases, yourPlaylists) {
            buildList {
                speedDialPages.firstOrNull()?.forEach { add(it.displayThumbnailUrl) }
                quickPickSongs.take(10).forEach { add(it.displayThumbnailUrl) }
                listenAgainSongs.take(8).forEach { add(it.displayThumbnailUrl) }
                nativeHomeSections.take(4).forEach { sec ->
                    sec.items.take(6).forEach { add(it.displayThumbnailUrl) }
                }
                newReleases.take(6).forEach { add(it.displayThumbnailUrl) }
                yourPlaylists.take(6).forEach { add(it.thumbnailUrl) }
            }
        }
    VelocePrefetchImages(urls = prefetchUrls, sizePx = 512, maxBatch = 28)

    // Auto-load YouTube Music home continuation when scrolling near the end
    LaunchedEffect(listState, homeState.continuation, homeState.isLoadingMore) {
        snapshotFlow {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible >= (info.totalItemsCount - 3).coerceAtLeast(1)
        }.collect { nearEnd ->
            if (nearEnd && homeState.continuation != null && !homeState.isLoadingMore) {
                homeViewModel.shared.loadMoreSections()
            }
        }
    }

    val listenAgainTitle = stringResource(Res.string.veloce_listen_again)
    val forgottenTitle = stringResource(Res.string.veloce_forgotten_favorites)
    val quickPicksTitle = stringResource(Res.string.veloce_quick_picks)
    val trendingTitle = stringResource(Res.string.veloce_discover_new_songs)
    val recommendedCollectionsTitle = stringResource(Res.string.veloce_recommended_albums_playlists)

    val hasAnyContent =
        speedDialPages.isNotEmpty() ||
            quickPickSongs.isNotEmpty() ||
            listenAgainSongs.isNotEmpty() ||
            forgottenFavorites.isNotEmpty() ||
            nativeHomeSections.isNotEmpty() ||
            trendingSongs.isNotEmpty() ||
            newReleases.isNotEmpty() ||
            communityPlaylists.isNotEmpty()

    PullToRefreshBox(
        isRefreshing = homeState.isRefreshing,
        onRefresh = { homeViewModel.shared.refresh { } },
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = bottomPadding + 20.dp),
            verticalArrangement = Arrangement.spacedBy(if (layoutSpec.isPhoneLandscape) 14.dp else 18.dp),
        ) {
            // Top Greeting + Avatar + Settings Header
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = hPad),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = greeting,
                        fontSize = if (layoutSpec.isTablet) 28.sp else if (layoutSpec.isPhoneLandscape) 20.sp else 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val accountThumb = Settings.shared.accountThumbnail.trim()
                        val accountInitial = Settings.shared.accountName.trim().firstOrNull()?.uppercaseChar()?.toString()
                        Box(
                            modifier =
                                Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .border(1.dp, Color.White.copy(alpha = 0.20f), CircleShape)
                                    .clickable(onClick = onOpenAccount),
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                accountThumb.isNotBlank() -> {
                                    AsyncImage(
                                        model = accountThumb,
                                        contentDescription = Settings.shared.accountName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    )
                                }
                                accountInitial != null -> {
                                    Text(
                                        text = accountInitial,
                                        color = themeState.accentColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                    )
                                }
                                else -> {
                                    Icon(
                                        imageVector = VeloceIcons.Person,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                        if (!layoutSpec.useExpandedSidebar) {
                            IconButton(onClick = onOpenSettings, modifier = Modifier.size(38.dp)) {
                                Icon(
                                    imageVector = VeloceIcons.Settings,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Native YouTube Music Mood/Activity Filter Pills
            if (homeState.chips.isNotEmpty()) {
                item(key = "chips") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = hPad),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item(key = "chip_all") {
                            val selected = homeState.selectedChip == null
                            HomeFilterPill(
                                label = stringResource(Res.string.veloce_all),
                                selected = selected,
                                accentColor = themeState.accentColor,
                                onAccentColor = themeState.onAccentColor,
                                onClick = { homeViewModel.shared.toggleChip(null) },
                            )
                        }
                        items(homeState.chips, key = { it.title }) { chip ->
                            val selected = homeState.selectedChip?.title == chip.title
                            HomeFilterPill(
                                label = chip.title,
                                selected = selected,
                                accentColor = themeState.accentColor,
                                onAccentColor = themeState.onAccentColor,
                                onClick = { homeViewModel.shared.toggleChip(if (selected) null else chip) },
                            )
                        }
                    }
                }
            }

            if (homeState.isLoading && !hasAnyContent) {
                item(key = "loading") {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = themeState.accentColor)
                    }
                }
            } else if (homeState.error != null && !hasAnyContent) {
                item(key = "error") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Connection error",
                            color = themeState.secondaryTextColor,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Button(
                            onClick = { homeViewModel.shared.refresh { } },
                            colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                        ) {
                            Text(stringResource(Res.string.retry), color = themeState.onAccentColor)
                        }
                    }
                }
            }

            // Tier 1: Adaptive Swipeable Speed Dial Grid (3x3 phone portrait, 4x2 phone landscape/tablet portrait, 5x2 tablet landscape)
            if (speedDialPages.isNotEmpty()) {
                item(key = "speed_dial_pager") {
                    val pagerState = rememberPagerState(pageCount = { speedDialPages.size })
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.veloce_speed_dial_title),
                            fontSize = if (layoutSpec.isTablet) 20.sp else 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = hPad),
                        )
                        HorizontalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(0.dp),
                            pageSpacing = 0.dp,
                            modifier = Modifier.fillMaxWidth(),
                        ) { pageIndex ->
                            val pageItems = speedDialPages[pageIndex]
                            val rows = pageItems.chunked(speedDialCols)
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = hPad),
                                verticalArrangement = Arrangement.spacedBy(if (layoutSpec.isTablet) 10.dp else 8.dp),
                            ) {
                                rows.forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(if (layoutSpec.isTablet) 10.dp else 8.dp),
                                    ) {
                                        rowItems.forEach { item ->
                                            SpeedDialSquareTile(
                                                item = item,
                                                onClick = { openItem(item) },
                                                onLongClick = {
                                                    when (item) {
                                                        is SongItem -> openSongMenu(item)
                                                        is EpisodeItem -> openSongMenu(item.toSongItem())
                                                        else -> speedDialMenuItem = item
                                                    }
                                                },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        repeat(speedDialCols - rowItems.size) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                        if (speedDialPages.size > 1) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                repeat(speedDialPages.size) { idx ->
                                    val selected = pagerState.currentPage == idx
                                    Box(
                                        modifier =
                                            Modifier
                                                .padding(horizontal = 3.dp)
                                                .width(if (selected) 18.dp else 6.dp)
                                                .height(6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (selected) themeState.accentColor else Color.White.copy(alpha = 0.28f),
                                                ),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Helper lambda to emit a native YouTube Music song section (clicking a song starts native YT Music song radio!)
            fun emitSongSection(
                keyPrefix: String,
                title: String,
                songs: List<SongItem>,
                feedKey: String,
            ) {
                if (songs.isEmpty()) return
                val visibleCount = if (layoutSpec.songGridColumns > 1) 8 else 5
                val displaySongs = songs.take(visibleCount)
                item(key = "hdr_$keyPrefix") {
                    HomeSectionHeaderWithArrow(
                        title = title,
                        accentColor = themeState.accentColor,
                        horizontalPadding = hPad,
                        onShuffle = {
                            playerConnection?.playQueue(songs, startIndex = 0, queueTitle = title, shuffleModeEnabled = true)
                        },
                        onRadio = {
                            songs.firstOrNull()?.let { playerConnection?.startRadio(it) }
                        },
                        onClick = { onOpenSongFeed(title, songs, feedKey) },
                    )
                }
                if (layoutSpec.songGridColumns > 1) {
                    val pairs = displaySongs.chunked(2)
                    item(key = "${keyPrefix}_grid") {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = (hPad - 12.dp).coerceAtLeast(4.dp)),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            pairs.forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    pair.forEach { song ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            VeloceSongRow(
                                                song = song,
                                                isPlayingNow = currentSong?.id == song.id,
                                                onClick = { playerConnection?.playSong(song, "") },
                                                onMoreClick = { openSongMenu(song) },
                                                onSwipePlayNext = { playerConnection?.playNext(song) },
                                                onSwipeAddToPlaylist = { addToPlaylist(listOf(song)) },
                                            )
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    items(displaySongs, key = { "${keyPrefix}_${it.id}" }) { song ->
                        VeloceSongRow(
                            song = song,
                            isPlayingNow = currentSong?.id == song.id,
                            onClick = { playerConnection?.playSong(song, "") },
                            onMoreClick = { openSongMenu(song) },
                            onSwipePlayNext = { playerConnection?.playNext(song) },
                            onSwipeAddToPlaylist = { addToPlaylist(listOf(song)) },
                        )
                    }
                }
            }

            // Tier 2: Native YouTube Music Quick Picks -> Keep Listening -> Forgotten Favorites
            emitSongSection("qp", quickPicksTitle, quickPickSongs, "quick_picks")
            emitSongSection("la", listenAgainTitle, listenAgainSongs, "listen_again")
            emitSongSection("fg", forgottenTitle, forgottenFavorites, "forgotten")

            // Tier 3: YouTube Music's own personalized Home Sections in their exact native order
            nativeHomeSections.forEachIndexed { secIndex, section ->
                val secSongs = section.items.filterIsInstance<SongItem>()
                val secKey = "ytsec_${secIndex}_${section.title.hashCode()}"
                if (secSongs.size >= section.items.size / 2 && secSongs.isNotEmpty()) {
                    emitSongSection(secKey, section.title, secSongs, secKey)
                } else {
                    item(key = secKey) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = section.title,
                                fontSize = if (layoutSpec.isTablet) 20.sp else 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = hPad),
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = hPad),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(section.items.take(12), key = { "${secKey}_${it.id}" }) { ytItem ->
                                    when (ytItem) {
                                        is AlbumItem, is PlaylistItem -> {
                                            val cacheKey = "col_${ytItem.id}"
                                            LaunchedEffect(cacheKey) {
                                                if (!previewTracks.containsKey(cacheKey)) {
                                                    val cached = withContext(Dispatchers.IO) { VeloceHomePreviewCache.get(context, cacheKey) }
                                                    if (!cached.isNullOrEmpty()) previewTracks[cacheKey] = cached
                                                    val loaded =
                                                        withContext(Dispatchers.IO) {
                                                            runCatching {
                                                                when (ytItem) {
                                                                    is AlbumItem ->
                                                                        GlobalYouTubeRepository.instance
                                                                            .getAlbum(ytItem.id, loadAllPages = false)
                                                                            ?.songs
                                                                            ?.take(3)
                                                                            .orEmpty()
                                                                    is PlaylistItem ->
                                                                        GlobalYouTubeRepository.instance
                                                                            .getPlaylist(ytItem.id)
                                                                            .values
                                                                            .flatten()
                                                                            .filterIsInstance<SongItem>()
                                                                            .take(3)
                                                                    else -> emptyList()
                                                                }
                                                            }.getOrDefault(emptyList())
                                                        }
                                                    if (loaded.isNotEmpty()) {
                                                        previewTracks[cacheKey] = loaded
                                                        withContext(Dispatchers.IO) {
                                                            VeloceHomePreviewCache.put(context, cacheKey, isOwned = false, songs = loaded)
                                                        }
                                                    } else if (cached.isNullOrEmpty()) {
                                                        previewTracks[cacheKey] = emptyList()
                                                    }
                                                }
                                            }
                                            val subtitle =
                                                when (ytItem) {
                                                    is AlbumItem -> ytItem.artists.joinToString(", ") { it.name }
                                                    is PlaylistItem -> ytItem.author ?: ""
                                                    else -> ""
                                                }
                                            val shareUrl =
                                                when (ytItem) {
                                                    is AlbumItem -> "https://music.youtube.com/browse/${ytItem.id}"
                                                    is PlaylistItem -> "https://music.youtube.com/playlist?list=${ytItem.id.removePrefix("VL")}"
                                                    else -> "https://music.youtube.com"
                                                }
                                            CollectionPreviewCard(
                                                title = ytItem.title,
                                                subtitle = subtitle,
                                                thumbnailUrl = ytItem.displayThumbnailUrl,
                                                isCircularAvatar = false,
                                                tracks = previewTracks[cacheKey],
                                                currentSongId = currentSong?.id,
                                                shareUrl = shareUrl,
                                                themeState = themeState,
                                                onOpenCollection = { openItem(ytItem) },
                                                onPlayTrack = { track, all ->
                                                    playerConnection?.playQueue(all, startIndex = all.indexOf(track).coerceAtLeast(0), queueTitle = ytItem.title)
                                                },
                                                onMoreTrack = { openSongMenu(it) },
                                                onSwipePlayNext = { playerConnection?.playNext(it) },
                                                onSwipeAddToPlaylist = { addToPlaylist(listOf(it)) },
                                            )
                                        }
                                        is ArtistItem -> {
                                            HomeCompactMediaCard(
                                                item = ytItem,
                                                isCircular = true,
                                                themeState = themeState,
                                                onClick = { onOpenArtist(ytItem.id) },
                                            )
                                        }
                                        else -> {
                                            HomeCompactMediaCard(
                                                item = ytItem,
                                                isCircular = false,
                                                themeState = themeState,
                                                onClick = { openItem(ytItem) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Native YouTube Music Similar Artist Recommendations ("Because you listened to...")
            similarRecommendations.take(4).forEachIndexed { idx, rec ->
                if (rec.items.isNotEmpty()) {
                    item(key = "sim_${idx}_${rec.artist.id}") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenArtist(rec.artist.id) }
                                        .padding(horizontal = hPad),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                VeloceArtworkImage(
                                    url = rec.artist.thumbnail,
                                    contentDescription = rec.artist.title,
                                    shape = CircleShape,
                                    modifier = Modifier.size(34.dp),
                                )
                                Text(
                                    text = rec.artist.title,
                                    fontSize = if (layoutSpec.isTablet) 20.sp else 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = hPad),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(rec.items.take(12), key = { "sim_${rec.artist.id}_${it.id}" }) { item ->
                                    HomeCompactMediaCard(
                                        item = item,
                                        isCircular = item is ArtistItem,
                                        themeState = themeState,
                                        onClick = { openItem(item) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Native New Releases & Community Playlists
            val extraCollections = (newReleases + communityPlaylists).distinctBy { it.id }.take(12)
            if (extraCollections.isNotEmpty()) {
                item(key = "blk_rec_collections") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = recommendedCollectionsTitle,
                            fontSize = if (layoutSpec.isTablet) 20.sp else 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = hPad),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = hPad),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(extraCollections, key = { "ecol_${it.id}" }) { col ->
                                HomeCompactMediaCard(
                                    item = col,
                                    isCircular = false,
                                    themeState = themeState,
                                    onClick = { openItem(col) },
                                )
                            }
                        }
                    }
                }
            }

            // Native Trending Songs (if present and not already shown)
            if (trendingSongs.isNotEmpty()) {
                emitSongSection("trend", trendingTitle, trendingSongs, "trending")
            }

            // Your Playlists
            if (yourPlaylists.isNotEmpty()) {
                item(key = "blk_your_playlists") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(Res.string.veloce_your_playlists),
                            fontSize = if (layoutSpec.isTablet) 20.sp else 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = hPad),
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = hPad),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(yourPlaylists, key = { "yp_${it.id}" }) { pl ->
                                val cleanId = pl.id.removePrefix("VL")
                                val isLikedAuto = cleanId.equals("LM", ignoreCase = true) || pl.id.equals("liked", ignoreCase = true)
                                val cacheKey = "yp_${pl.id}"
                                if (!isLikedAuto) {
                                    LaunchedEffect(cacheKey) {
                                        if (!previewTracks.containsKey(cacheKey)) {
                                            val cached = withContext(Dispatchers.IO) { VeloceHomePreviewCache.get(context, cacheKey) }
                                            if (!cached.isNullOrEmpty()) previewTracks[cacheKey] = cached
                                            val loaded =
                                                withContext(Dispatchers.IO) {
                                                    runCatching {
                                                        val local = database.dao().findPlaylistEntity(pl.id)
                                                        val localSongs =
                                                            if (local != null) {
                                                                database.dao().playlistSongs(local.id).first().take(3).map { it.toSongItem() }
                                                            } else {
                                                                emptyList()
                                                            }
                                                        localSongs.ifEmpty {
                                                            GlobalYouTubeRepository.instance
                                                                .getPlaylist(pl.id)
                                                                .values
                                                                .flatten()
                                                                .filterIsInstance<SongItem>()
                                                                .take(3)
                                                        }
                                                    }.getOrDefault(emptyList())
                                                }
                                            if (loaded.isNotEmpty()) {
                                                previewTracks[cacheKey] = loaded
                                                withContext(Dispatchers.IO) {
                                                    VeloceHomePreviewCache.put(context, cacheKey, isOwned = true, songs = loaded)
                                                }
                                            } else if (cached.isNullOrEmpty()) {
                                                previewTracks[cacheKey] = emptyList()
                                            }
                                        }
                                    }
                                }
                                val cardTracks = if (isLikedAuto) likedSongs.take(3) else previewTracks[cacheKey]
                                val cardThumb =
                                    if (isLikedAuto) {
                                        pl.thumbnailUrl ?: likedSongs.firstOrNull()?.displayThumbnailUrl
                                    } else {
                                        pl.thumbnailUrl
                                    }
                                CollectionPreviewCard(
                                    title = pl.name,
                                    subtitle = pl.author ?: Settings.shared.accountName.ifBlank { "Veloce" },
                                    thumbnailUrl = cardThumb,
                                    isCircularAvatar = false,
                                    tracks = cardTracks,
                                    currentSongId = currentSong?.id,
                                    shareUrl = "https://music.youtube.com/playlist?list=$cleanId",
                                    themeState = themeState,
                                    onOpenCollection = { onOpenPlaylist(if (isLikedAuto) "liked" else pl.id, cardThumb) },
                                    onPlayTrack = { track, all ->
                                        playerConnection?.playQueue(all, startIndex = all.indexOf(track).coerceAtLeast(0), queueTitle = pl.name)
                                    },
                                    onMoreTrack = { openSongMenu(it) },
                                    onSwipePlayNext = { playerConnection?.playNext(it) },
                                    onSwipeAddToPlaylist = { addToPlaylist(listOf(it)) },
                                )
                            }
                        }
                    }
                }
            }

            if (homeState.isLoadingMore) {
                item(key = "home_loading_more") {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            color = themeState.accentColor,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
        }
    }

    speedDialMenuItem?.let { target ->
        val canQueueTracks = target is AlbumItem || target is PlaylistItem || target is PodcastItem
        VeloceLibraryItemActionSheet(
            item = target,
            isPinned = Settings.shared.isVelocePlaylistPinned(target.id),
            onTogglePin = { Settings.shared.toggleVelocePlaylistPin(target.id) },
            onPlay =
                if (canQueueTracks) {
                    {
                        scope.launch {
                            val tracks =
                                withContext(Dispatchers.IO) {
                                    runCatching {
                                        when (target) {
                                            is AlbumItem -> GlobalYouTubeRepository.instance.getAlbum(target.id)?.songs.orEmpty()
                                            is PlaylistItem -> GlobalYouTubeRepository.instance.getPlaylist(target.id).values.flatten().filterIsInstance<SongItem>()
                                            is PodcastItem ->
                                                GlobalYouTubeRepository.instance
                                                    .getPodcast(target.id)
                                                    ?.episodes
                                                    ?.map { it.toSongItem(target.title) }
                                                    .orEmpty()
                                            else -> emptyList()
                                        }
                                    }.getOrDefault(emptyList())
                                }
                            if (tracks.isNotEmpty()) {
                                playerConnection?.playQueue(tracks, startIndex = 0, queueTitle = target.title)
                            }
                        }
                    }
                } else {
                    null
                },
            onShuffle =
                if (canQueueTracks) {
                    {
                        scope.launch {
                            val tracks =
                                withContext(Dispatchers.IO) {
                                    runCatching {
                                        when (target) {
                                            is AlbumItem -> GlobalYouTubeRepository.instance.getAlbum(target.id)?.songs.orEmpty()
                                            is PlaylistItem -> GlobalYouTubeRepository.instance.getPlaylist(target.id).values.flatten().filterIsInstance<SongItem>()
                                            is PodcastItem ->
                                                GlobalYouTubeRepository.instance
                                                    .getPodcast(target.id)
                                                    ?.episodes
                                                    ?.map { it.toSongItem(target.title) }
                                                    .orEmpty()
                                            else -> emptyList()
                                        }
                                    }.getOrDefault(emptyList())
                                }
                            if (tracks.isNotEmpty()) {
                                playerConnection?.playQueue(tracks, startIndex = 0, queueTitle = target.title, shuffleModeEnabled = true)
                            }
                        }
                    }
                } else {
                    null
                },
            onDismiss = { speedDialMenuItem = null },
        )
    }
}

@Composable
private fun HomeSectionHeaderWithArrow(
    title: String,
    accentColor: Color,
    horizontalPadding: Dp = 16.dp,
    onRefresh: (() -> Unit)? = null,
    isRefreshing: Boolean = false,
    onShuffle: (() -> Unit)? = null,
    onRadio: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = horizontalPadding, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.weight(1f).veloceLimitedMarquee(enabled = true, iterations = 2),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (onShuffle != null) {
                Box(
                    modifier =
                        Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable(onClick = onShuffle),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = VeloceIcons.Shuffle,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
            if (onRadio != null) {
                Box(
                    modifier =
                        Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable(onClick = onRadio),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = VeloceIcons.Radio,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
            if (onRefresh != null) {
                val spin by rememberInfiniteTransition(label = "hdrRefreshSpin").animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Restart),
                    label = "hdrSpinDeg",
                )
                Box(
                    modifier =
                        Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable(enabled = !isRefreshing, onClick = onRefresh),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = VeloceIcons.Refresh,
                        contentDescription = null,
                        tint = accentColor,
                        modifier =
                            Modifier
                                .size(16.dp)
                                .then(if (isRefreshing) Modifier.rotate(spin) else Modifier),
                    )
                }
            }
            Box(
                modifier =
                    Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = VeloceIcons.ChevronRight,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun CollectionPreviewCard(
    title: String,
    subtitle: String,
    thumbnailUrl: String?,
    isCircularAvatar: Boolean,
    tracks: List<SongItem>?,
    currentSongId: String?,
    shareUrl: String,
    themeState: VeloceThemeState,
    onOpenCollection: () -> Unit,
    onPlayTrack: (SongItem, List<SongItem>) -> Unit,
    onMoreTrack: (SongItem) -> Unit,
    onSwipePlayNext: (SongItem) -> Unit,
    onSwipeAddToPlaylist: (SongItem) -> Unit,
) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    var showMenu by remember { mutableStateOf(false) }

    Column(
        modifier =
            Modifier
                .width(308.dp)
                .veloceSurface(shape = RoundedCornerShape(18.dp), elevated = true, state = themeState)
                .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenCollection),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VeloceArtworkImage(
                url = thumbnailUrl,
                contentDescription = title,
                shape = if (isCircularAvatar) CircleShape else RoundedCornerShape(10.dp),
                modifier = Modifier.size(62.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = themeState.secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Box {
                IconButton(onClick = { showMenu = true }, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = VeloceIcons.MoreVert,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp),
                    )
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    if (!tracks.isNullOrEmpty()) {
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.veloce_play_all)) },
                            onClick = {
                                showMenu = false
                                playerConnection?.playQueue(tracks, startIndex = 0, queueTitle = title)
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(Res.string.veloce_add_to_queue)) },
                            onClick = {
                                showMenu = false
                                playerConnection?.addToQueue(tracks)
                            },
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.veloce_share)) },
                        onClick = {
                            showMenu = false
                            val intent =
                                Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "$title\n$shareUrl")
                                }
                            context.startActivity(Intent.createChooser(intent, title))
                        },
                    )
                }
            }
        }

        when {
            tracks == null -> {
                val shimmer by rememberInfiniteTransition(label = "cardShimmer").animateFloat(
                    initialValue = 0.06f,
                    targetValue = 0.16f,
                    animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
                    label = "shimmerAlpha",
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = shimmer)),
                        )
                    }
                }
            }
            tracks.isNotEmpty() -> {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    tracks.take(3).forEach { track ->
                        VeloceSongRow(
                            song = track,
                            isPlayingNow = currentSongId == track.id,
                            onClick = { onPlayTrack(track, tracks) },
                            onMoreClick = { onMoreTrack(track) },
                            onSwipePlayNext = { onSwipePlayNext(track) },
                            onSwipeAddToPlaylist = { onSwipeAddToPlaylist(track) },
                            swipeEnabled = false,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SpeedDialSquareTile(
    item: YTItem,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val typeBadge =
        when (item) {
            is AlbumItem -> stringResource(Res.string.album)
            is PlaylistItem -> stringResource(Res.string.playlist)
            is PodcastItem, is EpisodeItem -> stringResource(Res.string.veloce_podcast)
            else -> null
        }
    Box(
        modifier =
            modifier
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.08f))
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    },
                ),
    ) {
        VeloceArtworkImage(
            url = item.displayThumbnailUrl,
            contentDescription = item.title,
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
                                    0.45f to Color.Transparent,
                                    1.0f to Color.Black.copy(alpha = 0.78f),
                                ),
                        ),
                    ),
        )
        if (typeBadge != null) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.62f))
                        .border(0.6.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = typeBadge,
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 1,
                )
            }
        }
        Text(
            text = item.title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.BottomStart).padding(7.dp),
        )
    }
}

@Composable
private fun HomeCompactMediaCard(
    item: YTItem,
    isCircular: Boolean,
    themeState: VeloceThemeState,
    onClick: () -> Unit,
) {
    val subtitle =
        when (item) {
            is AlbumItem -> item.artists.joinToString(", ") { it.name }
            is PlaylistItem -> item.author.orEmpty()
            is SongItem -> item.artists.joinToString(", ") { it.name }
            is PodcastItem -> item.author.orEmpty()
            else -> ""
        }
    Column(
        modifier =
            Modifier
                .width(142.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
                .padding(4.dp),
        horizontalAlignment = if (isCircular) Alignment.CenterHorizontally else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        VeloceArtworkImage(
            url = item.displayThumbnailUrl,
            contentDescription = item.title,
            shape = if (isCircular) CircleShape else RoundedCornerShape(12.dp),
            modifier = Modifier.size(134.dp),
        )
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = themeState.secondaryTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HomeFilterPill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onAccentColor: Color,
    onClick: () -> Unit,
) {
    val themeState = LocalVeloceThemeState.current.copy(accentColor = accentColor, onAccentColor = onAccentColor)
    VeloceThemeChip(
        label = label,
        selected = selected,
        themeState = themeState,
        onClick = onClick,
    )
}
