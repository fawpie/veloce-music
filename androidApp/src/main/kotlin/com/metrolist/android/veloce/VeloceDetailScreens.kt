package com.metrolist.android.veloce

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.metrolist.android.LocalMiniPlayerBottomInset
import com.metrolist.android.LocalPlaylistAdder
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.viewmodels.AlbumViewModel
import com.metrolist.android.viewmodels.ArtistViewModel
import com.metrolist.android.viewmodels.PlaylistViewModel
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.veloce_artist_latest_release
import com.metrolist.shared.generated.resources.veloce_collab_badge
import com.metrolist.shared.generated.resources.veloce_play_all
import com.metrolist.shared.generated.resources.veloce_podcast_episodes_empty
import com.metrolist.shared.generated.resources.veloce_search_in_album
import com.metrolist.shared.generated.resources.veloce_search_in_playlist
import com.metrolist.shared.generated.resources.veloce_shuffle_all
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.PodcastItem
import com.metrolist.shared.model.PodcastPage
import com.metrolist.shared.model.SearchFilter
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.toSongItem
import com.metrolist.shared.playback.QualityGuard
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.theme.VeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.random.Random

@Composable
fun VeloceAlbumScreen(
    albumId: String,
    themeState: VeloceThemeState,
    onBackClick: () -> Unit,
    onArtistClick: (String) -> Unit,
) {
    val viewModel: AlbumViewModel = koinViewModel(key = albumId, parameters = { parametersOf(albumId) })
    LaunchedEffect(albumId) {
        viewModel.shared.loadAlbum(albumId)
    }
    val albumInfo by viewModel.shared.albumInfo
    val songs by viewModel.shared.songs
    val isLoading by viewModel.shared.isLoading
    val isFavorite by viewModel.isFavorite.collectAsState()
    val fetchedPlayCounts = remember(albumId) { mutableStateMapOf<String, String>() }

    LaunchedEffect(albumId, songs) {
        val missing =
            songs
                .take(30)
                .filter { it.playCountText.isNullOrBlank() && !fetchedPlayCounts.containsKey(it.id) && it.id.isNotBlank() }
        if (missing.isNotEmpty()) {
            val resolved =
                withContext(Dispatchers.IO) {
                    coroutineScope {
                        missing
                            .map { track ->
                                async {
                                    track.id to QualityGuard.fetchCachedPlayCountText(track.id)
                                }
                            }.awaitAll()
                    }
                }
            resolved.forEach { (id, text) ->
                if (!text.isNullOrBlank()) fetchedPlayCounts[id] = text
            }
        }
    }
    val playerConnection = LocalPlayerConnection.current
    val openSongMenu = LocalVeloceOpenSongMenu.current
    val addToPlaylist = LocalPlaylistAdder.current
    val currentSong = playerConnection?.currentSong?.collectAsState()?.value
    val bottomInset = LocalMiniPlayerBottomInset.current

    var selectionMode by remember { mutableStateOf(false) }
    val selectedIds = remember { mutableStateListOf<String>() }
    var createWithSelected by remember { mutableStateOf<List<SongItem>?>(null) }
    var searchOpen by remember(albumId) { mutableStateOf(false) }
    var searchQuery by remember(albumId) { mutableStateOf("") }

    BackHandler(enabled = searchOpen) {
        searchOpen = false
        searchQuery = ""
    }

    val filteredSongs =
        remember(songs, searchQuery) {
            val q = searchQuery.trim()
            if (q.isEmpty()) {
                songs
            } else {
                songs.filter { song ->
                    song.title.contains(q, ignoreCase = true) ||
                        song.artists.any { it.name.contains(q, ignoreCase = true) }
                }
            }
        }

    fun toggleSelect(song: SongItem) {
        if (selectedIds.contains(song.id)) {
            selectedIds.remove(song.id)
            if (selectedIds.isEmpty()) selectionMode = false
        } else {
            selectedIds.add(song.id)
        }
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        VeloceDetailTopBar(
            title = albumInfo?.title.orEmpty(),
            onBackClick = onBackClick,
            trailing = {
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
                        tint = if (searchOpen) themeState.accentColor else MaterialTheme.colorScheme.onBackground,
                    )
                }
                albumInfo?.let { album ->
                    IconButton(onClick = { viewModel.toggleFavorite(album, songs) }) {
                        Icon(
                            imageVector = if (isFavorite) VeloceIcons.HeartFilled else VeloceIcons.Heart,
                            contentDescription = null,
                            tint = if (isFavorite) themeState.accentColor else MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            },
        )

        AnimatedVisibility(visible = searchOpen) {
            VeloceInlineSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(Res.string.veloce_search_in_album),
                themeState = themeState,
                onClose = {
                    searchOpen = false
                    searchQuery = ""
                },
            )
        }

        if (selectionMode) {
            val selectedSongs = songs.filter { selectedIds.contains(it.id) }
            VeloceMultiSelectBar(
                selectedCount = selectedIds.size,
                onSelectAll = {
                    selectedIds.clear()
                    selectedIds.addAll(songs.map { it.id })
                },
                onAddToPlaylist = { addToPlaylist(selectedSongs) },
                onCreatePlaylist = { createWithSelected = selectedSongs },
                onPlayNext = {
                    selectedSongs.asReversed().forEach { playerConnection?.playNext(it) }
                    selectionMode = false
                    selectedIds.clear()
                },
                onClose = {
                    selectionMode = false
                    selectedIds.clear()
                },
            )
        }

        if (isLoading && songs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = themeState.accentColor)
            }
        } else {
            val listState = rememberLazyListState()
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = bottomInset + 24.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (searchQuery.isBlank()) {
                        item {
                            val primaryArtistId = albumInfo?.artists?.firstOrNull()?.id
                            VeloceHeroHeader(
                                artworkUrl = albumInfo?.thumbnail,
                                title = albumInfo?.title ?: "Album",
                                subtitle = albumInfo?.artists?.joinToString(", ") { it.name }.orEmpty(),
                                meta = listOfNotNull(albumInfo?.year?.toString(), songs.size.takeIf { it > 0 }?.toString()).joinToString(" • "),
                                themeState = themeState,
                                onSubtitleClick = primaryArtistId?.let { id -> { onArtistClick(id) } },
                                onPlayAll = {
                                    if (songs.isNotEmpty()) {
                                        playerConnection?.playQueue(songs, startIndex = 0, queueTitle = albumInfo?.title)
                                    }
                                },
                                onShuffleAll = {
                                    if (songs.isNotEmpty()) {
                                        playerConnection?.playQueue(songs, startIndex = 0, queueTitle = albumInfo?.title, shuffleModeEnabled = true)
                                    }
                                },
                            )
                        }
                    }

                    itemsIndexed(filteredSongs, key = { idx, s -> "${s.id}_$idx" }) { _, song ->
                        val displaySong =
                            if (song.playCountText.isNullOrBlank()) {
                                fetchedPlayCounts[song.id]?.let { song.copy(playCountText = it) } ?: song
                            } else {
                                song
                            }
                        VeloceSongRow(
                            song = displaySong,
                            isPlayingNow = currentSong?.id == song.id,
                            isSelectionMode = selectionMode,
                            isSelected = selectedIds.contains(song.id),
                            showPlayCount = true,
                            onClick = {
                                if (selectionMode) {
                                    toggleSelect(song)
                                } else {
                                    val startIdx = songs.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
                                    playerConnection?.playQueue(songs, startIndex = startIdx, queueTitle = albumInfo?.title)
                                }
                            },
                            onLongClick = {
                                selectionMode = true
                                if (!selectedIds.contains(song.id)) selectedIds.add(song.id)
                            },
                            onMoreClick = { openSongMenu(displaySong) },
                            onSwipePlayNext = { playerConnection?.playNext(displaySong) },
                            onSwipeAddToPlaylist = { addToPlaylist(listOf(displaySong)) },
                        )
                    }
                }
                VeloceFastScrollbar(
                    listState = listState,
                    itemCount = filteredSongs.size + if (searchQuery.isBlank()) 1 else 0,
                    accentColor = themeState.accentColor,
                    onAccentColor = themeState.onAccentColor,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(bottom = bottomInset + 16.dp),
                )
            }
        }
    }

    createWithSelected?.let { initial ->
        VeloceCreatePlaylistDialog(
            initialSongs = initial,
            onDismiss = { createWithSelected = null },
            onCreated = {
                selectionMode = false
                selectedIds.clear()
            },
        )
    }
}

@Composable
fun VelocePlaylistScreen(
    playlistId: String,
    thumbnailHint: String? = null,
    themeState: VeloceThemeState,
    onBackClick: () -> Unit,
    onArtistClick: (String) -> Unit,
) {
    val viewModel: PlaylistViewModel = koinViewModel(key = playlistId, parameters = { parametersOf(playlistId, thumbnailHint) })
    val playlistInfo by viewModel.playlistInfo
    val songs by viewModel.songs
    val isLoading by viewModel.isLoading
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    val openSongMenu = LocalVeloceOpenSongMenu.current
    val addToPlaylist = LocalPlaylistAdder.current
    val currentSong = playerConnection?.currentSong?.collectAsState()?.value
    val bottomInset = LocalMiniPlayerBottomInset.current
    val collabVersion = VelocePlaylistCollaborationStore.version
    val isCollaborative =
        remember(playlistId, playlistInfo?.id, collabVersion) {
            VelocePlaylistCollaborationStore.isCollaborative(context, playlistId, playlistInfo?.id)
        }
    val collabBadgeLabel = stringResource(Res.string.veloce_collab_badge)

    var selectionMode by remember { mutableStateOf(false) }
    val selectedIds = remember { mutableStateListOf<String>() }
    var createWithSelected by remember { mutableStateOf<List<SongItem>?>(null) }
    var showPlaylistMenu by remember { mutableStateOf(false) }
    var searchOpen by remember(playlistId) { mutableStateOf(false) }
    var searchQuery by remember(playlistId) { mutableStateOf("") }

    BackHandler(enabled = searchOpen) {
        searchOpen = false
        searchQuery = ""
    }

    val filteredSongs =
        remember(songs, searchQuery) {
            val q = searchQuery.trim()
            if (q.isEmpty()) {
                songs
            } else {
                songs.filter { song ->
                    song.title.contains(q, ignoreCase = true) ||
                        song.artists.any { it.name.contains(q, ignoreCase = true) } ||
                        (song.album?.name?.contains(q, ignoreCase = true) == true)
                }
            }
        }

    fun toggleSelect(song: SongItem) {
        if (selectedIds.contains(song.id)) {
            selectedIds.remove(song.id)
            if (selectedIds.isEmpty()) selectionMode = false
        } else {
            selectedIds.add(song.id)
        }
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        VeloceDetailTopBar(
            title = playlistInfo?.title.orEmpty(),
            onBackClick = onBackClick,
            trailing = {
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
                        tint = if (searchOpen) themeState.accentColor else MaterialTheme.colorScheme.onBackground,
                    )
                }
                IconButton(onClick = { showPlaylistMenu = true }) {
                    Icon(
                        imageVector = VeloceIcons.MoreVert,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
            },
        )

        AnimatedVisibility(visible = searchOpen) {
            VeloceInlineSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(Res.string.veloce_search_in_playlist),
                themeState = themeState,
                onClose = {
                    searchOpen = false
                    searchQuery = ""
                },
            )
        }

        if (selectionMode) {
            val selectedSongs = songs.filter { selectedIds.contains(it.id) }
            VeloceMultiSelectBar(
                selectedCount = selectedIds.size,
                onSelectAll = {
                    selectedIds.clear()
                    selectedIds.addAll(songs.map { it.id })
                },
                onAddToPlaylist = { addToPlaylist(selectedSongs) },
                onCreatePlaylist = { createWithSelected = selectedSongs },
                onPlayNext = {
                    selectedSongs.asReversed().forEach { playerConnection?.playNext(it) }
                    selectionMode = false
                    selectedIds.clear()
                },
                onRemoveFromPlaylist = {
                    viewModel.removeSongs(selectedSongs)
                    selectionMode = false
                    selectedIds.clear()
                },
                onClose = {
                    selectionMode = false
                    selectedIds.clear()
                },
            )
        }

        if (isLoading && songs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = themeState.accentColor)
            }
        } else {
            val listState = rememberLazyListState()
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = bottomInset + 24.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (searchQuery.isBlank()) {
                        item {
                            val metaText =
                                if (isCollaborative) {
                                    "${songs.size} • $collabBadgeLabel"
                                } else {
                                    "${songs.size}"
                                }
                            VeloceHeroHeader(
                                artworkUrl = playlistInfo?.thumbnail ?: thumbnailHint ?: songs.firstOrNull()?.thumbnail,
                                title = playlistInfo?.title ?: "Playlist",
                                subtitle = playlistInfo?.author.orEmpty(),
                                meta = metaText,
                                themeState = themeState,
                                onSubtitleClick = null,
                                onPlayAll = {
                                    if (songs.isNotEmpty()) {
                                        playerConnection?.playQueue(songs, startIndex = 0, queueTitle = playlistInfo?.title)
                                    }
                                },
                                onShuffleAll = {
                                    if (songs.isNotEmpty()) {
                                        playerConnection?.playQueue(songs, startIndex = 0, queueTitle = playlistInfo?.title, shuffleModeEnabled = true)
                                    }
                                },
                            )
                        }
                    }

                    itemsIndexed(filteredSongs, key = { idx, s -> "${s.id}_$idx" }) { _, song ->
                        VeloceSongRow(
                            song = song,
                            isPlayingNow = currentSong?.id == song.id,
                            isSelectionMode = selectionMode,
                            isSelected = selectedIds.contains(song.id),
                            onClick = {
                                if (selectionMode) {
                                    toggleSelect(song)
                                } else {
                                    val startIdx = songs.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
                                    playerConnection?.playQueue(songs, startIndex = startIdx, queueTitle = playlistInfo?.title)
                                }
                            },
                            onLongClick = {
                                selectionMode = true
                                if (!selectedIds.contains(song.id)) selectedIds.add(song.id)
                            },
                            onMoreClick = { openSongMenu(song) },
                            onSwipePlayNext = { playerConnection?.playNext(song) },
                            onSwipeAddToPlaylist = { addToPlaylist(listOf(song)) },
                        )
                    }
                }
                VeloceFastScrollbar(
                    listState = listState,
                    itemCount = filteredSongs.size + if (searchQuery.isBlank()) 1 else 0,
                    accentColor = themeState.accentColor,
                    onAccentColor = themeState.onAccentColor,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(bottom = bottomInset + 16.dp),
                )
            }
        }
    }

    createWithSelected?.let { initial ->
        VeloceCreatePlaylistDialog(
            initialSongs = initial,
            onDismiss = { createWithSelected = null },
            onCreated = {
                selectionMode = false
                selectedIds.clear()
            },
        )
    }

    if (showPlaylistMenu) {
        VelocePlaylistMenuSheet(
            playlistId = playlistId,
            playlistInfo = playlistInfo,
            songs = songs,
            viewModel = viewModel,
            onDismiss = { showPlaylistMenu = false },
            onDeleted = onBackClick,
        )
    }
}

@Composable
fun VeloceLikedSongsScreen(
    themeState: VeloceThemeState,
    onBackClick: () -> Unit,
) {
    val songs by SongLikeState.likedSongs.collectAsState()
    val playerConnection = LocalPlayerConnection.current
    val openSongMenu = LocalVeloceOpenSongMenu.current
    val addToPlaylist = LocalPlaylistAdder.current
    val currentSong = playerConnection?.currentSong?.collectAsState()?.value
    val bottomInset = LocalMiniPlayerBottomInset.current

    var selectionMode by remember { mutableStateOf(false) }
    val selectedIds = remember { mutableStateListOf<String>() }
    var createWithSelected by remember { mutableStateOf<List<SongItem>?>(null) }

    fun toggleSelect(song: SongItem) {
        if (selectedIds.contains(song.id)) {
            selectedIds.remove(song.id)
            if (selectedIds.isEmpty()) selectionMode = false
        } else {
            selectedIds.add(song.id)
        }
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        VeloceDetailTopBar(
            title = "Liked Songs",
            onBackClick = onBackClick,
        )

        if (selectionMode) {
            val selectedSongs = songs.filter { selectedIds.contains(it.id) }
            VeloceMultiSelectBar(
                selectedCount = selectedIds.size,
                onSelectAll = {
                    selectedIds.clear()
                    selectedIds.addAll(songs.map { it.id })
                },
                onAddToPlaylist = { addToPlaylist(selectedSongs) },
                onCreatePlaylist = { createWithSelected = selectedSongs },
                onPlayNext = {
                    selectedSongs.asReversed().forEach { playerConnection?.playNext(it) }
                    selectionMode = false
                    selectedIds.clear()
                },
                onClose = {
                    selectionMode = false
                    selectedIds.clear()
                },
            )
        }

        val listState = rememberLazyListState()
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = bottomInset + 24.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                item {
                    VeloceHeroHeader(
                        artworkUrl = songs.firstOrNull()?.thumbnail,
                        title = "Liked Songs",
                        subtitle = "Veloce Library",
                        meta = "${songs.size}",
                        themeState = themeState,
                        onSubtitleClick = null,
                        onPlayAll = {
                            if (songs.isNotEmpty()) {
                                playerConnection?.playQueue(songs, startIndex = 0, queueTitle = "Liked Songs")
                            }
                        },
                        onShuffleAll = {
                            if (songs.isNotEmpty()) {
                                playerConnection?.playQueue(songs, startIndex = 0, queueTitle = "Liked Songs", shuffleModeEnabled = true)
                            }
                        },
                    )
                }

                itemsIndexed(songs, key = { idx, s -> "${s.id}_$idx" }) { index, song ->
                    VeloceSongRow(
                        song = song,
                        isPlayingNow = currentSong?.id == song.id,
                        isSelectionMode = selectionMode,
                        isSelected = selectedIds.contains(song.id),
                        onClick = {
                            if (selectionMode) {
                                toggleSelect(song)
                            } else {
                                playerConnection?.playQueue(songs, startIndex = index, queueTitle = "Liked Songs")
                            }
                        },
                        onLongClick = {
                            selectionMode = true
                            if (!selectedIds.contains(song.id)) selectedIds.add(song.id)
                        },
                        onMoreClick = { openSongMenu(song) },
                        onSwipePlayNext = { playerConnection?.playNext(song) },
                        onSwipeAddToPlaylist = { addToPlaylist(listOf(song)) },
                    )
                }
            }
            VeloceFastScrollbar(
                listState = listState,
                itemCount = songs.size + 1,
                accentColor = themeState.accentColor,
                onAccentColor = themeState.onAccentColor,
                modifier = Modifier.align(Alignment.CenterEnd).padding(bottom = bottomInset + 16.dp),
            )
        }
    }

    createWithSelected?.let { initial ->
        VeloceCreatePlaylistDialog(
            initialSongs = initial,
            onDismiss = { createWithSelected = null },
            onCreated = {
                selectionMode = false
                selectedIds.clear()
            },
        )
    }
}

@Composable
fun VeloceArtistScreen(
    artistId: String,
    themeState: VeloceThemeState,
    onBackClick: () -> Unit,
    onNavigateToAlbum: (String, String?) -> Unit,
    onNavigateToPlaylist: (String, String?) -> Unit,
    onNavigateToArtist: (String) -> Unit,
) {
    val viewModel: ArtistViewModel = koinViewModel(key = artistId, parameters = { parametersOf(artistId) })
    val state by viewModel.shared.uiState.collectAsState()
    val playerConnection = LocalPlayerConnection.current
    val openSongMenu = LocalVeloceOpenSongMenu.current
    val addToPlaylist = LocalPlaylistAdder.current
    val currentSong = playerConnection?.currentSong?.collectAsState()?.value
    val bottomInset = LocalMiniPlayerBottomInset.current

    var selectionMode by remember { mutableStateOf(false) }
    val selectedIds = remember { mutableStateListOf<String>() }
    var createWithSelected by remember { mutableStateOf<List<SongItem>?>(null) }

    val allArtistSongs =
        remember(state.sections) {
            state.sections.values.flatten().filterIsInstance<SongItem>().distinctBy { it.id }
        }

    fun toggleSelect(song: SongItem) {
        if (selectedIds.contains(song.id)) {
            selectedIds.remove(song.id)
            if (selectedIds.isEmpty()) selectionMode = false
        } else {
            selectedIds.add(song.id)
        }
    }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        VeloceDetailTopBar(
            title = state.artistInfo?.title.orEmpty(),
            onBackClick = onBackClick,
        )

        if (selectionMode) {
            val selectedSongs = allArtistSongs.filter { selectedIds.contains(it.id) }
            VeloceMultiSelectBar(
                selectedCount = selectedIds.size,
                onSelectAll = {
                    selectedIds.clear()
                    selectedIds.addAll(allArtistSongs.map { it.id })
                },
                onAddToPlaylist = { addToPlaylist(selectedSongs) },
                onCreatePlaylist = { createWithSelected = selectedSongs },
                onPlayNext = {
                    selectedSongs.asReversed().forEach { playerConnection?.playNext(it) }
                    selectionMode = false
                    selectedIds.clear()
                },
                onClose = {
                    selectionMode = false
                    selectedIds.clear()
                },
            )
        }

        if (state.isLoading && state.sections.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = themeState.accentColor)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = bottomInset + 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    VeloceHeroHeader(
                        artworkUrl = state.artistInfo?.thumbnail,
                        title = state.artistInfo?.title ?: "Artist",
                        subtitle = "",
                        meta = "",
                        themeState = themeState,
                        isCircleArtwork = true,
                        onSubtitleClick = null,
                        onPlayAll = {
                            if (allArtistSongs.isNotEmpty()) {
                                playerConnection?.playQueue(allArtistSongs, startIndex = 0, queueTitle = state.artistInfo?.title)
                            }
                        },
                        onShuffleAll = {
                            if (allArtistSongs.isNotEmpty()) {
                                playerConnection?.playQueue(allArtistSongs, startIndex = 0, queueTitle = state.artistInfo?.title, shuffleModeEnabled = true)
                            }
                        },
                    )
                }

                state.sections.entries
                    .filter { it.key != "header" && it.value.isNotEmpty() }
                    .forEach { (sectionTitle, items) ->
                        item(key = "sec_$sectionTitle") {
                            val displayTitle =
                                if (sectionTitle.equals("latest_release", ignoreCase = true)) {
                                    stringResource(Res.string.veloce_artist_latest_release)
                                } else {
                                    sectionTitle
                                }
                            Text(
                                text = displayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 6.dp),
                            )
                        }

                        val songs = items.filterIsInstance<SongItem>()
                        if (songs.size == items.size) {
                            itemsIndexed(songs.take(12), key = { idx, s -> "${sectionTitle}_${s.id}_$idx" }) { idx, song ->
                                VeloceSongRow(
                                    song = song,
                                    isPlayingNow = currentSong?.id == song.id,
                                    isSelectionMode = selectionMode,
                                    isSelected = selectedIds.contains(song.id),
                                    showPlayCount = true,
                                    onClick = {
                                        if (selectionMode) {
                                            toggleSelect(song)
                                        } else {
                                            playerConnection?.playQueue(songs, startIndex = idx, queueTitle = sectionTitle)
                                        }
                                    },
                                    onLongClick = {
                                        selectionMode = true
                                        if (!selectedIds.contains(song.id)) selectedIds.add(song.id)
                                    },
                                    onMoreClick = { openSongMenu(song) },
                                    onSwipePlayNext = { playerConnection?.playNext(song) },
                                    onSwipeAddToPlaylist = { addToPlaylist(listOf(song)) },
                                )
                            }
                        } else {
                            item(key = "row_$sectionTitle") {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    items(items, key = { "${sectionTitle}_${it.id}" }) { ytItem ->
                                        Column(
                                            modifier =
                                                Modifier
                                                    .width(138.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable {
                                                        when (ytItem) {
                                                            is SongItem -> playerConnection?.playSong(ytItem, "")
                                                            is AlbumItem -> onNavigateToAlbum(ytItem.id, ytItem.thumbnail)
                                                            is PlaylistItem -> onNavigateToPlaylist(ytItem.id, ytItem.thumbnail)
                                                            is ArtistItem -> onNavigateToArtist(ytItem.id)
                                                            else -> Unit
                                                        }
                                                    }.padding(4.dp),
                                        ) {
                                            VeloceArtworkImage(
                                                url = ytItem.thumbnail,
                                                contentDescription = ytItem.title,
                                                shape = if (ytItem is ArtistItem) CircleShape else RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = ytItem.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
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

    createWithSelected?.let { initial ->
        VeloceCreatePlaylistDialog(
            initialSongs = initial,
            onDismiss = { createWithSelected = null },
            onCreated = {
                selectionMode = false
                selectedIds.clear()
            },
        )
    }
}

@Composable
private fun VeloceDetailTopBar(
    title: String,
    onBackClick: () -> Unit,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = VeloceIcons.ChevronLeft,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).veloceLimitedMarquee(enabled = true, iterations = 2),
        )
        trailing()
    }
}

@Composable
private fun VeloceHeroHeader(
    artworkUrl: String?,
    title: String,
    subtitle: String,
    meta: String,
    themeState: VeloceThemeState,
    isCircleArtwork: Boolean = false,
    onSubtitleClick: (() -> Unit)?,
    onPlayAll: () -> Unit,
    onShuffleAll: () -> Unit,
) {
    val layoutSpec = LocalVeloceLayoutSpec.current
    val wide = layoutSpec.isLandscape || layoutSpec.isTablet
    val artShape = if (isCircleArtwork) CircleShape else RoundedCornerShape(18.dp)

    if (wide) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .veloceSurface(shape = RoundedCornerShape(22.dp), elevated = true, state = themeState)
                    .padding(if (layoutSpec.isTablet) 20.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (layoutSpec.isTablet) 22.dp else 16.dp),
        ) {
            VeloceArtworkImage(
                url = artworkUrl,
                contentDescription = title,
                shape = artShape,
                modifier = Modifier.size(if (layoutSpec.isTablet) 168.dp else 128.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = title,
                    style = if (layoutSpec.isTablet) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = themeState.accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (onSubtitleClick != null) Modifier.clickable(onClick = onSubtitleClick) else Modifier,
                    )
                }
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.widthIn(max = 380.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier =
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(themeState.accentColor)
                                .clickable(onClick = onPlayAll)
                                .padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(VeloceIcons.Play, contentDescription = null, tint = themeState.onAccentColor, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            stringResource(Res.string.veloce_play_all),
                            color = themeState.onAccentColor,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        modifier =
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.12f))
                                .clickable(onClick = onShuffleAll)
                                .padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(VeloceIcons.Shuffle, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            stringResource(Res.string.veloce_shuffle_all),
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        return
    }

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .veloceSurface(shape = RoundedCornerShape(22.dp), elevated = true, state = themeState)
                .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        VeloceArtworkImage(
            url = artworkUrl,
            contentDescription = title,
            shape = artShape,
            modifier = Modifier.size(180.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = themeState.accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (onSubtitleClick != null) Modifier.clickable(onClick = onSubtitleClick) else Modifier,
            )
        }
        if (meta.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = meta,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier =
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(themeState.accentColor)
                        .clickable(onClick = onPlayAll)
                        .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(VeloceIcons.Play, contentDescription = null, tint = themeState.onAccentColor, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    stringResource(Res.string.veloce_play_all),
                    color = themeState.onAccentColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.veloceLimitedMarquee(enabled = true, iterations = 2),
                )
            }
            Row(
                modifier =
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable(onClick = onShuffleAll)
                        .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(VeloceIcons.Shuffle, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    stringResource(Res.string.veloce_shuffle_all),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.veloceLimitedMarquee(enabled = true, iterations = 2),
                )
            }
        }
    }
}

private var discoverRefreshCycle = 0

internal suspend fun fetchFreshDiscoverSongs(
    seedPool: List<SongItem>,
    currentDisplayed: List<SongItem>,
    seenSongIds: MutableSet<String>,
    recentSeedIds: MutableSet<String>,
    targetCount: Int = 20,
): List<SongItem> =
    withContext(Dispatchers.IO) {
        runCatching {
            val cycle = discoverRefreshCycle++
            val rng = Random(System.nanoTime() + cycle * 9973L)
            val allSeeds = (seedPool + currentDisplayed + SongLikeState.likedSongs.value).distinctBy { it.id }
            if (allSeeds.isEmpty()) return@runCatching emptyList()

            var pool = allSeeds.filterNot { it.id in recentSeedIds }
            if (pool.size < 4) {
                recentSeedIds.clear()
                pool = allSeeds
            }

            val pickedSeeds = mutableListOf<SongItem>()
            val seedArtists = mutableSetOf<String>()
            for (s in pool.shuffled(rng)) {
                val key = s.artists.firstOrNull()?.name?.trim()?.lowercase().orEmpty()
                if (key.isBlank() || seedArtists.add(key)) {
                    pickedSeeds.add(s)
                    if (pickedSeeds.size >= 4) break
                }
            }
            if (pickedSeeds.isEmpty()) pickedSeeds.addAll(pool.shuffled(rng).take(3))
            val seedIds = pickedSeeds.mapTo(mutableSetOf()) { it.id }
            recentSeedIds.addAll(seedIds)

            val sourceLists =
                coroutineScope {
                    val radioJobs =
                        pickedSeeds.take(3).map { seed ->
                            async {
                                withTimeoutOrNull(4500L) {
                                    runCatching {
                                        GlobalYouTubeRepository.instance.startRadio(seed.id)
                                    }.getOrDefault(emptyList())
                                }.orEmpty()
                            }
                        }
                    val artistJobs =
                        pickedSeeds
                            .mapNotNull { it.artists.firstOrNull()?.id }
                            .distinct()
                            .take(2)
                            .map { artistId ->
                                async {
                                    withTimeoutOrNull(4000L) {
                                        runCatching {
                                            GlobalYouTubeRepository.instance
                                                .getArtist(artistId)
                                                .sections
                                                .values
                                                .flatten()
                                                .filterIsInstance<SongItem>()
                                        }.getOrDefault(emptyList())
                                    }.orEmpty()
                                }
                            }
                    val searchJobs =
                        pickedSeeds.take(2).map { seed ->
                            async {
                                val artistName = seed.artists.firstOrNull()?.name?.trim().orEmpty()
                                val query = artistName.ifBlank { seed.title }
                                withTimeoutOrNull(4000L) {
                                    runCatching {
                                        GlobalYouTubeRepository.instance
                                            .searchFiltered(query, SearchFilter.SONG)
                                            .items
                                            .filterIsInstance<SongItem>()
                                    }.getOrDefault(emptyList())
                                }.orEmpty()
                            }
                        }
                    (radioJobs + artistJobs + searchJobs).awaitAll()
                }.filter { it.isNotEmpty() }

            val interleaved = mutableListOf<SongItem>()
            val maxLen = sourceLists.maxOfOrNull { it.size } ?: 0
            for (i in 0 until maxLen) {
                for (list in sourceLists) {
                    list.getOrNull(i)?.let { interleaved.add(it) }
                }
            }

            // Lightly shuffle within small windows so each refresh feels fresh while keeping relevance
            val windowed =
                interleaved
                    .distinctBy { it.id }
                    .chunked(5)
                    .flatMap { it.shuffled(rng) }

            val fastFiltered = QualityGuard.filterDisplayFast(windowed)

            fun pickDiverse(excludedIds: Set<String>): List<SongItem> {
                val usedArtists = mutableSetOf<String>()
                return fastFiltered.filter { candidate ->
                    if (candidate.id in excludedIds) return@filter false
                    val artistKey =
                        candidate.artists
                            .firstOrNull()
                            ?.name
                            ?.trim()
                            ?.lowercase()
                            .orEmpty()
                    artistKey.isBlank() || usedArtists.add(artistKey)
                }
            }

            val currentIds = currentDisplayed.mapTo(mutableSetOf()) { it.id }
            var diverseCandidates = pickDiverse(seenSongIds + currentIds + seedIds)
            if (diverseCandidates.size < 10) {
                diverseCandidates = pickDiverse(currentIds + seedIds)
            }
            if (diverseCandidates.isEmpty()) return@runCatching emptyList()

            val verified =
                withTimeoutOrNull(3000L) {
                    QualityGuard.filterVerified(
                        diverseCandidates.take(18),
                        maxKeep = targetCount,
                        enforceDiscoveryFloor = false,
                    )
                }.orEmpty()

            val strictUsedArtists = mutableSetOf<String>()
            val strictVerified =
                verified.filter { candidate ->
                    val artistKey =
                        candidate.artists
                            .firstOrNull()
                            ?.name
                            ?.trim()
                            ?.lowercase()
                            .orEmpty()
                    artistKey.isBlank() || strictUsedArtists.add(artistKey)
                }

            val result =
                if (strictVerified.size >= 10) {
                    strictVerified
                } else {
                    val existingIds = strictVerified.mapTo(mutableSetOf()) { it.id }
                    val supplement =
                        diverseCandidates.filter { candidate ->
                            if (candidate.id in existingIds) return@filter false
                            val artistKey =
                                candidate.artists
                                    .firstOrNull()
                                    ?.name
                                    ?.trim()
                                    ?.lowercase()
                                    .orEmpty()
                            artistKey.isBlank() || strictUsedArtists.add(artistKey)
                        }.take(targetCount - strictVerified.size)
                    strictVerified + supplement
                }

            if (result.isNotEmpty()) {
                if (seenSongIds.size > 200) {
                    val keep = currentDisplayed.take(30).mapTo(mutableSetOf()) { it.id }
                    seenSongIds.clear()
                    seenSongIds.addAll(keep)
                }
                seenSongIds.addAll(result.map { it.id })
            }
            result
        }.getOrDefault(emptyList())
    }

@Composable
fun VeloceSongFeedScreen(
    title: String,
    songs: List<SongItem>,
    themeState: VeloceThemeState,
    onBackClick: () -> Unit,
) {
    val playerConnection = LocalPlayerConnection.current
    val openSongMenu = LocalVeloceOpenSongMenu.current
    val addToPlaylist = LocalPlaylistAdder.current
    val currentSong = playerConnection?.currentSong?.collectAsState()?.value
    val bottomInset = LocalMiniPlayerBottomInset.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var displayedSongs by remember(title) { mutableStateOf(QualityGuard.filterDisplayFast(songs)) }
    val seenSongIds = remember(title) { songs.mapTo(mutableSetOf()) { it.id } }
    val recentSeedIds = remember(title) { mutableSetOf<String>() }
    var refreshing by remember { mutableStateOf(false) }
    val spinAngle by rememberInfiniteTransition(label = "feedSpin").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(800, easing = LinearEasing), RepeatMode.Restart),
        label = "spinDeg",
    )

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        VeloceDetailTopBar(
            title = title,
            onBackClick = onBackClick,
            trailing = {
                if (displayedSongs.isNotEmpty()) {
                    IconButton(onClick = { playerConnection?.playQueue(displayedSongs, startIndex = 0, queueTitle = title) }) {
                        Icon(
                            imageVector = VeloceIcons.Play,
                            contentDescription = null,
                            tint = themeState.accentColor,
                        )
                    }
                }
            },
        )

        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = bottomInset + 84.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                itemsIndexed(displayedSongs, key = { idx, s -> "feed_${s.id}_$idx" }) { index, song ->
                    VeloceSongRow(
                        song = song,
                        isPlayingNow = currentSong?.id == song.id,
                        onClick = { playerConnection?.playQueue(displayedSongs, startIndex = index, queueTitle = title) },
                        onMoreClick = { openSongMenu(song) },
                        onSwipePlayNext = { playerConnection?.playNext(song) },
                        onSwipeAddToPlaylist = { addToPlaylist(listOf(song)) },
                    )
                }
            }
            VeloceFastScrollbar(
                listState = listState,
                itemCount = displayedSongs.size,
                accentColor = themeState.accentColor,
                onAccentColor = themeState.onAccentColor,
                modifier = Modifier.align(Alignment.CenterEnd).padding(bottom = bottomInset + 72.dp),
            )

            // Floating theme-matched Refresh button cleanly above MiniPlayer
            Box(
                modifier =
                    Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 18.dp, bottom = bottomInset + 18.dp)
                        .size(52.dp)
                        .veloceSurface(shape = CircleShape, elevated = true, state = themeState)
                        .background(themeState.accentColor.copy(alpha = 0.22f))
                        .clickable(enabled = !refreshing) {
                            refreshing = true
                            scope.launch {
                                val fresh =
                                    fetchFreshDiscoverSongs(
                                        seedPool = songs,
                                        currentDisplayed = displayedSongs,
                                        seenSongIds = seenSongIds,
                                        recentSeedIds = recentSeedIds,
                                        targetCount = 24,
                                    )
                                if (fresh.isNotEmpty()) {
                                    displayedSongs = fresh
                                    listState.animateScrollToItem(0)
                                }
                                refreshing = false
                            }
                        },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = VeloceIcons.Refresh,
                    contentDescription = null,
                    tint = themeState.accentColor,
                    modifier =
                        Modifier
                            .size(24.dp)
                            .then(if (refreshing) Modifier.rotate(spinAngle) else Modifier),
                )
            }
        }
    }
}

@Composable
fun VelocePodcastScreen(
    podcastId: String,
    titleHint: String? = null,
    thumbnailHint: String? = null,
    themeState: VeloceThemeState,
    onBackClick: () -> Unit,
) {
    val playerConnection = LocalPlayerConnection.current
    val openSongMenu = LocalVeloceOpenSongMenu.current
    val addToPlaylist = LocalPlaylistAdder.current
    val currentSong = playerConnection?.currentSong?.collectAsState()?.value
    val bottomInset = LocalMiniPlayerBottomInset.current

    var page by remember(podcastId) { mutableStateOf<PodcastPage?>(null) }
    var isLoading by remember(podcastId) { mutableStateOf(true) }
    var searchOpen by remember(podcastId) { mutableStateOf(false) }
    var searchQuery by remember(podcastId) { mutableStateOf("") }

    BackHandler(enabled = searchOpen) {
        searchOpen = false
        searchQuery = ""
    }

    LaunchedEffect(podcastId) {
        isLoading = true
        page =
            withContext(Dispatchers.IO) {
                runCatching {
                    GlobalYouTubeRepository.instance.getPodcast(podcastId)
                }.getOrNull()
            }
        isLoading = false
    }

    val podcastTitle = page?.podcast?.title ?: titleHint.orEmpty()
    val episodeSongs =
        remember(page, podcastTitle) {
            page?.episodes?.map { it.toSongItem(podcastTitle = podcastTitle.takeIf(String::isNotBlank)) }.orEmpty()
        }
    val filteredEpisodes =
        remember(episodeSongs, searchQuery) {
            val q = searchQuery.trim()
            if (q.isEmpty()) {
                episodeSongs
            } else {
                episodeSongs.filter { ep ->
                    ep.title.contains(q, ignoreCase = true) ||
                        ep.artists.any { it.name.contains(q, ignoreCase = true) }
                }
            }
        }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        VeloceDetailTopBar(
            title = podcastTitle,
            onBackClick = onBackClick,
            trailing = {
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
                        tint = if (searchOpen) themeState.accentColor else MaterialTheme.colorScheme.onBackground,
                    )
                }
            },
        )

        AnimatedVisibility(visible = searchOpen) {
            VeloceInlineSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = stringResource(Res.string.veloce_search_in_playlist),
                themeState = themeState,
                onClose = {
                    searchOpen = false
                    searchQuery = ""
                },
            )
        }

        if (isLoading && episodeSongs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = themeState.accentColor)
            }
        } else if (episodeSongs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(Res.string.veloce_podcast_episodes_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = themeState.secondaryTextColor,
                )
            }
        } else {
            val listState = rememberLazyListState()
            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = bottomInset + 24.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (searchQuery.isBlank()) {
                        item {
                            VeloceHeroHeader(
                                artworkUrl = page?.podcast?.thumbnail ?: thumbnailHint,
                                title = podcastTitle.ifBlank { "Podcast" },
                                subtitle = page?.podcast?.author.orEmpty(),
                                meta = "${episodeSongs.size}",
                                themeState = themeState,
                                onSubtitleClick = null,
                                onPlayAll = {
                                    if (episodeSongs.isNotEmpty()) {
                                        playerConnection?.playQueue(episodeSongs, startIndex = 0, queueTitle = podcastTitle)
                                    }
                                },
                                onShuffleAll = {
                                    if (episodeSongs.isNotEmpty()) {
                                        playerConnection?.playQueue(episodeSongs, startIndex = 0, queueTitle = podcastTitle, shuffleModeEnabled = true)
                                    }
                                },
                            )
                        }
                    }

                    itemsIndexed(filteredEpisodes, key = { idx, ep -> "pod_${ep.id}_$idx" }) { _, ep ->
                        VeloceSongRow(
                            song = ep,
                            isPlayingNow = currentSong?.id == ep.id,
                            onClick = {
                                val startIdx = episodeSongs.indexOfFirst { it.id == ep.id }.coerceAtLeast(0)
                                playerConnection?.playQueue(episodeSongs, startIndex = startIdx, queueTitle = podcastTitle)
                            },
                            onMoreClick = { openSongMenu(ep) },
                            onSwipePlayNext = { playerConnection?.playNext(ep) },
                            onSwipeAddToPlaylist = { addToPlaylist(listOf(ep)) },
                        )
                    }
                }
                VeloceFastScrollbar(
                    listState = listState,
                    itemCount = filteredEpisodes.size + if (searchQuery.isBlank()) 1 else 0,
                    accentColor = themeState.accentColor,
                    onAccentColor = themeState.onAccentColor,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(bottom = bottomInset + 16.dp),
                )
            }
        }
    }
}
