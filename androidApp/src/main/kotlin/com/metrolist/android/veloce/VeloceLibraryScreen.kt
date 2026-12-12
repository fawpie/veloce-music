@file:OptIn(ExperimentalMaterial3Api::class)

package com.metrolist.android.veloce

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.android.LocalPlaylistAdder
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.viewmodels.LibraryViewModel
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.album
import com.metrolist.shared.generated.resources.artist
import com.metrolist.shared.generated.resources.playlist
import com.metrolist.shared.generated.resources.search_library
import com.metrolist.shared.generated.resources.veloce_account_sign_in
import com.metrolist.shared.generated.resources.veloce_account_sign_in_desc
import com.metrolist.shared.generated.resources.veloce_all
import com.metrolist.shared.generated.resources.veloce_collab_join_title
import com.metrolist.shared.generated.resources.veloce_your_library
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.EpisodeItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.PodcastItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.model.toSongItem
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.stringResource

object VeloceLibraryUsageStore {
    private const val PREFS_NAME = "veloce_library_usage"
    private const val KEY_MAP = "last_opened_json"
    private const val MAX_ENTRIES = 200
    private val json = Json { ignoreUnknownKeys = true }
    var version by mutableIntStateOf(0)
        private set

    fun loadTimestamps(context: Context): Map<String, Long> =
        runCatching {
            val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_MAP, null)
            if (raw.isNullOrBlank()) return emptyMap()
            json.decodeFromString<Map<String, Long>>(raw)
        }.getOrDefault(emptyMap())

    fun recordOpen(
        context: Context,
        rawId: String,
    ) {
        val clean = rawId.removePrefix("VL").trim()
        if (clean.isBlank()) return
        val map = loadTimestamps(context).toMutableMap()
        map[clean] = System.currentTimeMillis()
        val trimmed =
            if (map.size > MAX_ENTRIES) {
                map.entries.sortedByDescending { it.value }.take(MAX_ENTRIES).associate { it.key to it.value }
            } else {
                map
            }
        context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MAP, json.encodeToString(trimmed))
            .apply()
        version++
    }
}

private enum class VeloceLibraryTab {
    ALL,
    PLAYLISTS,
    ALBUMS,
    ARTISTS,
}

@Composable
fun VeloceLibraryScreen(
    libraryViewModel: LibraryViewModel,
    bottomPadding: Dp,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenPlaylist: (String, String?) -> Unit,
    onOpenPodcast: (String, String?, String?) -> Unit = { _, _, _ -> },
    @Suppress("UNUSED_PARAMETER") onOpenLikedSongs: () -> Unit,
    onOpenLogin: () -> Unit = {},
    onOpenStats: () -> Unit = {},
) {
    val libraryState by libraryViewModel.shared.uiState.collectAsState()
    val playerConnection = LocalPlayerConnection.current
    val openSongMenu = LocalVeloceOpenSongMenu.current
    val addToPlaylist = LocalPlaylistAdder.current
    var showCreatePlaylist by remember { mutableStateOf(false) }
    var showJoinCollabDialog by remember { mutableStateOf(false) }
    var menuItem by remember { mutableStateOf<YTItem?>(null) }
    var searchOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = searchOpen) {
        searchOpen = false
        searchQuery = ""
    }
    val context = LocalContext.current
    val layoutSpec = LocalVeloceLayoutSpec.current
    val currentSong by playerConnection?.currentSong?.collectAsState() ?: remember { mutableStateOf(null) }
    val themeState = LocalVeloceThemeState.current
    var selectedTab by remember {
        mutableStateOf(
            VeloceLibraryTab.entries.firstOrNull { it.name == Settings.shared.veloceLibraryLastTab }
                ?: VeloceLibraryTab.ALL,
        )
    }
    val listState = rememberLazyListState()
    val pinnedRaw = Settings.shared.velocePinnedPlaylistIds
    val usageVersion = VeloceLibraryUsageStore.version

    LaunchedEffect(Unit) {
        libraryViewModel.shared.setActive(true)
        if (libraryState.items.isEmpty() && !libraryState.isLoading) {
            libraryViewModel.shared.refresh(force = true)
        }
    }

    val filteredItems =
        remember(libraryState.items, libraryState.albums, selectedTab, pinnedRaw, usageVersion, searchQuery) {
            val base =
                when (selectedTab) {
                    VeloceLibraryTab.ALL -> (libraryState.items.filterNot { it is SongItem } + libraryState.albums).distinctBy { it.id }
                    VeloceLibraryTab.PLAYLISTS -> libraryState.items.filterIsInstance<PlaylistItem>()
                    VeloceLibraryTab.ALBUMS -> (libraryState.items.filterIsInstance<AlbumItem>() + libraryState.albums).distinctBy { it.id }
                    VeloceLibraryTab.ARTISTS -> libraryState.items.filterIsInstance<ArtistItem>()
                }
            val pinnedOrder = Settings.shared.getVelocePinnedPlaylistIds()
            val usageMap = VeloceLibraryUsageStore.loadTimestamps(context)

            val (pinned, restAfterPin) =
                if (pinnedOrder.isEmpty()) {
                    emptyList<YTItem>() to base
                } else {
                    base.partition { it.id.removePrefix("VL") in pinnedOrder }
                }
            val sortedPinned =
                pinned.sortedBy { pinnedOrder.indexOf(it.id.removePrefix("VL")) }

            val (recentlyOpened, unvisited) =
                restAfterPin.partition { usageMap.containsKey(it.id.removePrefix("VL")) }
            val sortedRecent =
                recentlyOpened.sortedByDescending { usageMap[it.id.removePrefix("VL")] ?: 0L }

            val sortedUnvisited =
                if (selectedTab == VeloceLibraryTab.ALL) {
                    val playlists =
                        unvisited
                            .filterIsInstance<PlaylistItem>()
                            .sortedByDescending { it.libraryUpdatedAt ?: it.libraryAddedAt ?: 0L }
                    val albums =
                        unvisited
                            .filterIsInstance<AlbumItem>()
                            .sortedByDescending { it.libraryUpdatedAt ?: it.libraryAddedAt ?: 0L }
                    val artists =
                        unvisited
                            .filterIsInstance<ArtistItem>()
                            .sortedByDescending { it.libraryUpdatedAt ?: it.libraryAddedAt ?: 0L }
                    val others =
                        unvisited.filter { it !is PlaylistItem && it !is AlbumItem && it !is ArtistItem }
                    val buckets = listOf(playlists, albums, artists).filter { it.isNotEmpty() }
                    val maxLen = buckets.maxOfOrNull { it.size } ?: 0
                    val mixed = ArrayList<YTItem>(unvisited.size)
                    for (i in 0 until maxLen) {
                        buckets.forEach { bucket -> bucket.getOrNull(i)?.let { mixed.add(it) } }
                    }
                    mixed + others
                } else {
                    unvisited.sortedByDescending { it.libraryUpdatedAt ?: it.libraryAddedAt ?: 0L }
                }

            val sorted = sortedPinned + sortedRecent + sortedUnvisited
            val q = searchQuery.trim()
            if (q.isEmpty()) {
                sorted
            } else {
                sorted.filter { item ->
                    item.title.contains(q, ignoreCase = true) ||
                        (item is AlbumItem && item.artists.any { it.name.contains(q, ignoreCase = true) }) ||
                        (item is PlaylistItem && item.author?.contains(q, ignoreCase = true) == true)
                }
            }
        }

    fun openItem(item: YTItem) {
        VeloceLibraryUsageStore.recordOpen(context, item.id)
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

    VelocePrefetchImages(
        urls = remember(filteredItems) { filteredItems.take(24).map { it.displayThumbnailUrl } },
        sizePx = 512,
        maxBatch = 24,
    )

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(Res.string.veloce_your_library),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (searchOpen) {
                            searchOpen = false
                            searchQuery = ""
                        } else {
                            searchOpen = true
                        }
                    },
                ) {
                    Icon(
                        imageVector = VeloceIcons.Search,
                        contentDescription = null,
                        tint = if (searchOpen) themeState.accentColor else Color.White,
                    )
                }
                IconButton(onClick = onOpenStats) {
                    Icon(
                        imageVector = VeloceIcons.BarChart,
                        contentDescription = null,
                        tint = Color.White,
                    )
                }
                IconButton(onClick = { showJoinCollabDialog = true }) {
                    Icon(
                        imageVector = VeloceIcons.Group,
                        contentDescription = stringResource(Res.string.veloce_collab_join_title),
                        tint = Color.White,
                    )
                }
                IconButton(onClick = { showCreatePlaylist = true }) {
                    Icon(
                        imageVector = VeloceIcons.Add,
                        contentDescription = null,
                        tint = Color.White,
                    )
                }
                IconButton(onClick = { libraryViewModel.shared.refresh(force = true) }) {
                    Icon(
                        imageVector = VeloceIcons.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                    )
                }
            }
        }

        AnimatedVisibility(visible = searchOpen) {
            VeloceInlineSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(Res.string.search_library),
                themeState = themeState,
                onClose = {
                    searchOpen = false
                    searchQuery = ""
                },
            )
        }

        val tabs =
            listOf(
                VeloceLibraryTab.ALL to stringResource(Res.string.veloce_all),
                VeloceLibraryTab.PLAYLISTS to stringResource(Res.string.playlist),
                VeloceLibraryTab.ALBUMS to stringResource(Res.string.album),
                VeloceLibraryTab.ARTISTS to stringResource(Res.string.artist),
            )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(tabs, key = { it.first.name }) { (tab, label) ->
                val selected = selectedTab == tab
                VeloceThemeChip(
                    label = label,
                    selected = selected,
                    themeState = themeState,
                    onClick = {
                        selectedTab = tab
                        Settings.shared.veloceLibraryLastTab = tab.name
                    },
                )
            }
        }

        PullToRefreshBox(
            isRefreshing = libraryState.isRefreshing,
            onRefresh = { libraryViewModel.shared.refresh(force = true) },
            modifier = Modifier.fillMaxSize(),
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val adaptiveGridCols = ((maxWidth - layoutSpec.horizontalPadding * 2) / 168.dp).toInt().coerceIn(2, 5)
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = bottomPadding + 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                if (!libraryState.isLoading && filteredItems.isEmpty() && Settings.shared.innerTubeCookie.isBlank()) {
                    item(key = "lib_signin_hint") {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .veloceSurface(shape = RoundedCornerShape(12.dp), state = themeState)
                                    .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.veloce_account_sign_in_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = themeState.secondaryTextColor,
                            )
                            Button(
                                onClick = onOpenLogin,
                                colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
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
            if (libraryState.isLoading && filteredItems.isEmpty()) {
                item(key = "lib_loading") {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = themeState.accentColor)
                    }
                }
            }

            if (layoutSpec.isTablet || layoutSpec.isPhoneLandscape) {
                val cols = adaptiveGridCols
                val gridRows = filteredItems.chunked(cols)
                items(gridRows.size, key = { rowIdx -> "lib_grid_row_${cols}_$rowIdx" }) { rowIdx ->
                    val rowItems = gridRows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = layoutSpec.horizontalPadding, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        rowItems.forEach { item ->
                            val isPinnedItem = Settings.shared.isVelocePlaylistPinned(item.id)
                            val subtitle =
                                when (item) {
                                    is AlbumItem -> item.artists.joinToString(", ") { it.name }.ifBlank { stringResource(Res.string.album) }
                                    is ArtistItem -> stringResource(Res.string.artist)
                                    is PlaylistItem -> item.author ?: stringResource(Res.string.playlist)
                                    is SongItem -> item.artists.joinToString(", ") { it.name }
                                    else -> ""
                                }
                            val thumbUrl = item.displayThumbnailUrl?.takeIf { it.isNotBlank() }
                            val artShape = if (item is ArtistItem) CircleShape else RoundedCornerShape(12.dp)
                            Column(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .veloceSurface(shape = RoundedCornerShape(16.dp), elevated = false, state = themeState)
                                        .clickable { openItem(item) }
                                        .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                                    if (thumbUrl != null) {
                                        VeloceArtworkImage(
                                            url = thumbUrl,
                                            contentDescription = item.title,
                                            shape = artShape,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    } else {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxSize()
                                                    .clip(artShape)
                                                    .background(themeState.accentColor.copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            val initial = item.title.trim().firstOrNull()?.uppercaseChar()?.toString()
                                            if (initial != null) {
                                                Text(
                                                    text = initial,
                                                    fontSize = 32.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = themeState.accentColor,
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = VeloceIcons.MusicNote,
                                                    contentDescription = null,
                                                    tint = themeState.accentColor,
                                                    modifier = Modifier.size(34.dp),
                                                )
                                            }
                                        }
                                    }
                                    if (isPinnedItem) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(6.dp)
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.Black.copy(alpha = 0.65f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(VeloceIcons.Pin, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                    Box(
                                        modifier =
                                            Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.62f))
                                                .clickable {
                                                    if (item is SongItem) openSongMenu(item) else menuItem = item
                                                },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(VeloceIcons.MoreVert, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                    }
                                }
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
                        repeat(cols - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
            items(filteredItems, key = { "lib_${it::class.simpleName}_${it.id}" }) { item ->
                if (item is SongItem) {
                    VeloceSongRow(
                        song = item,
                        isPlayingNow = currentSong?.id == item.id,
                        onClick = { openItem(item) },
                        onMoreClick = { openSongMenu(item) },
                        onSwipePlayNext = { playerConnection?.playNext(item) },
                        onSwipeAddToPlaylist = { addToPlaylist(listOf(item)) },
                    )
                } else {
                    val isPinnedItem = Settings.shared.isVelocePlaylistPinned(item.id)
                    val subtitle =
                        when (item) {
                            is AlbumItem -> item.artists.joinToString(", ") { it.name }.ifBlank { stringResource(Res.string.album) }
                            is ArtistItem -> stringResource(Res.string.artist)
                            is PlaylistItem -> item.author ?: stringResource(Res.string.playlist)
                            else -> ""
                        }
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { openItem(item) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        VeloceArtworkImage(
                            url = item.displayThumbnailUrl,
                            contentDescription = item.title,
                            shape = if (item is ArtistItem) CircleShape else RoundedCornerShape(6.dp),
                            modifier = Modifier.size(50.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                if (isPinnedItem) {
                                    Icon(
                                        imageVector = VeloceIcons.Pin,
                                        contentDescription = null,
                                        tint = themeState.accentColor,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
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
                        IconButton(
                            onClick = { menuItem = item },
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                imageVector = VeloceIcons.MoreVert,
                                contentDescription = null,
                                tint = themeState.secondaryTextColor,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
            }
        }
            VeloceFastScrollbar(
                listState = listState,
                itemCount = filteredItems.size + 1,
                accentColor = themeState.accentColor,
                onAccentColor = themeState.onAccentColor,
                modifier = Modifier.align(Alignment.CenterEnd).padding(bottom = bottomPadding + 8.dp),
            )
            }
        }
    }

    if (showCreatePlaylist) {
        VeloceCreatePlaylistDialog(
            onDismiss = { showCreatePlaylist = false },
            onCreated = { libraryViewModel.shared.refresh(force = true) },
        )
    }

    if (showJoinCollabDialog) {
        VeloceJoinCollaborativePlaylistDialog(
            onDismiss = { showJoinCollabDialog = false },
            onJoined = { joinedId ->
                libraryViewModel.shared.refresh(force = true)
                onOpenPlaylist(joinedId, null)
            },
        )
    }

    menuItem?.let { target ->
        VeloceLibraryItemActionSheet(
            item = target,
            isPinned = Settings.shared.isVelocePlaylistPinned(target.id),
            onTogglePin = { Settings.shared.toggleVelocePlaylistPin(target.id) },
            onDismiss = { menuItem = null },
        )
    }
}
