package com.metrolist.android.veloce

import android.content.Context
import android.widget.Toast
import androidx.compose.material3.TextButton
import com.metrolist.shared.generated.resources.veloce_clear_all
import com.metrolist.shared.model.ArtistTiny
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.android.LocalPlaylistAdder
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.viewmodels.HomeViewModel
import com.metrolist.android.viewmodels.SearchViewModel
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.album
import com.metrolist.shared.generated.resources.artist
import com.metrolist.shared.generated.resources.playlist
import com.metrolist.shared.generated.resources.songs
import com.metrolist.shared.generated.resources.veloce_all
import com.metrolist.shared.generated.resources.veloce_browse_moods
import com.metrolist.shared.generated.resources.veloce_genre_banner_auto_hidden
import com.metrolist.shared.generated.resources.veloce_genre_banner_shortcut_hint
import com.metrolist.shared.generated.resources.veloce_genre_globe_banner_desc
import com.metrolist.shared.generated.resources.veloce_genre_globe_banner_title
import com.metrolist.shared.generated.resources.veloce_genre_swipe_to_dismiss
import com.metrolist.shared.generated.resources.veloce_nav_search
import com.metrolist.shared.generated.resources.veloce_recent_searches
import com.metrolist.shared.generated.resources.veloce_tablet_top_result
import com.metrolist.shared.generated.resources.veloce_search_placeholder
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.EpisodeItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.PodcastItem
import com.metrolist.shared.model.SearchFilter
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.model.toSongItem
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource

@Serializable
private enum class VeloceRecentSearchType {
    SONG,
    ARTIST,
    QUERY,
}

@Serializable
private data class VeloceRecentSearchEntry(
    val key: String,
    val type: VeloceRecentSearchType,
    val title: String,
    val subtitle: String = "",
    val itemId: String = "",
    val thumbnail: String? = null,
    val duration: Long? = null,
)

private object VeloceRecentSearchStore {
    private const val PREFS_NAME = "veloce_recent_searches"
    private const val KEY_ENTRIES = "entries_json"
    private const val MAX_ENTRIES = 20
    private val json = Json { ignoreUnknownKeys = true }

    fun load(context: Context): List<VeloceRecentSearchEntry> =
        runCatching {
            val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(KEY_ENTRIES, null)
            if (raw.isNullOrBlank()) return emptyList()
            json.decodeFromString<List<VeloceRecentSearchEntry>>(raw)
        }.getOrDefault(emptyList())

    private fun save(
        context: Context,
        list: List<VeloceRecentSearchEntry>,
    ) {
        val trimmed = list.take(MAX_ENTRIES)
        context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ENTRIES, json.encodeToString(trimmed))
            .apply()
    }

    fun seedQueriesIfEmpty(
        context: Context,
        queries: List<String>,
    ): List<VeloceRecentSearchEntry> {
        val current = load(context)
        if (current.isNotEmpty() || queries.isEmpty()) return current
        val seeded =
            queries
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinctBy { it.lowercase() }
                .take(10)
                .map { q ->
                    VeloceRecentSearchEntry(
                        key = "query_${q.lowercase()}",
                        type = VeloceRecentSearchType.QUERY,
                        title = q,
                    )
                }
        save(context, seeded)
        return seeded
    }

    fun recordQuery(
        context: Context,
        query: String,
    ): List<VeloceRecentSearchEntry> {
        val clean = query.trim()
        if (clean.isEmpty()) return load(context)
        val entry =
            VeloceRecentSearchEntry(
                key = "query_${clean.lowercase()}",
                type = VeloceRecentSearchType.QUERY,
                title = clean,
            )
        val next = listOf(entry) + load(context).filterNot { it.key == entry.key }
        save(context, next)
        return next.take(MAX_ENTRIES)
    }

    fun recordSong(
        context: Context,
        song: SongItem,
        activeQuery: String,
    ): List<VeloceRecentSearchEntry> {
        val entry =
            VeloceRecentSearchEntry(
                key = "song_${song.id}",
                type = VeloceRecentSearchType.SONG,
                title = song.title,
                subtitle = song.artists.joinToString(", ") { it.name },
                itemId = song.id,
                thumbnail = song.thumbnail,
                duration = song.duration,
            )
        val queryKey = "query_${activeQuery.trim().lowercase()}"
        val next =
            listOf(entry) +
                load(context).filterNot {
                    it.key == entry.key || (activeQuery.isNotBlank() && it.key == queryKey)
                }
        save(context, next)
        return next.take(MAX_ENTRIES)
    }

    fun recordArtist(
        context: Context,
        artist: ArtistItem,
        activeQuery: String,
    ): List<VeloceRecentSearchEntry> {
        val entry =
            VeloceRecentSearchEntry(
                key = "artist_${artist.id}",
                type = VeloceRecentSearchType.ARTIST,
                title = artist.title,
                itemId = artist.id,
                thumbnail = artist.thumbnail,
            )
        val queryKey = "query_${activeQuery.trim().lowercase()}"
        val next =
            listOf(entry) +
                load(context).filterNot {
                    it.key == entry.key || (activeQuery.isNotBlank() && it.key == queryKey)
                }
        save(context, next)
        return next.take(MAX_ENTRIES)
    }

    fun remove(
        context: Context,
        key: String,
    ): List<VeloceRecentSearchEntry> {
        val next = load(context).filterNot { it.key == key }
        save(context, next)
        return next
    }

    fun clear(context: Context): List<VeloceRecentSearchEntry> {
        save(context, emptyList())
        return emptyList()
    }
}

private val MoodGradients =
    listOf(
        Color(0xFF0F766E) to Color(0xFF134E4A),
        Color(0xFF4338CA) to Color(0xFF1E1B4B),
        Color(0xFFBE185D) to Color(0xFF500724),
        Color(0xFFB45309) to Color(0xFF451A03),
        Color(0xFF15803D) to Color(0xFF052E16),
        Color(0xFF6D28D9) to Color(0xFF2E1065),
    )

@Composable
fun VeloceSearchScreen(
    searchViewModel: SearchViewModel,
    homeViewModel: HomeViewModel,
    bottomPadding: Dp,
    keyboardEvents: SharedFlow<Unit> = remember { MutableSharedFlow() },
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenPlaylist: (String, String?) -> Unit,
    onOpenPodcast: (String, String?, String?) -> Unit = { _, _, _ -> },
    onOpenGenreGlobe: () -> Unit = {},
) {
    val searchState by searchViewModel.shared.uiState.collectAsState()
    val homeState by homeViewModel.shared.uiState.collectAsState()
    val layoutSpec = LocalVeloceLayoutSpec.current
    val playerConnection = LocalPlayerConnection.current
    val openSongMenu = LocalVeloceOpenSongMenu.current
    val addToPlaylist = LocalPlaylistAdder.current
    val currentSong by playerConnection?.currentSong?.collectAsState() ?: remember { androidx.compose.runtime.mutableStateOf(null) }
    val themeState = LocalVeloceThemeState.current
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val autoHiddenMsg = stringResource(Res.string.veloce_genre_banner_auto_hidden)
    var recentEntries by remember { mutableStateOf(VeloceRecentSearchStore.load(context)) }

    LaunchedEffect(searchState.searchHistory) {
        if (recentEntries.isEmpty() && searchState.searchHistory.isNotEmpty()) {
            recentEntries = VeloceRecentSearchStore.seedQueriesIfEmpty(context, searchState.searchHistory)
        }
    }

    fun submitQuery(rawQuery: String) {
        val clean = rawQuery.trim()
        if (clean.isEmpty()) return
        recentEntries = VeloceRecentSearchStore.recordQuery(context, clean)
        keyboard?.hide()
        searchViewModel.shared.searchQuery(clean)
    }

    fun launchGenreExplorer() {
        keyboard?.hide()
        val nextCount = Settings.shared.veloceGenreGlobeOpenCount + 1
        Settings.shared.veloceGenreGlobeOpenCount = nextCount
        if (nextCount >= 2 && !Settings.shared.veloceGenreBannerDismissed) {
            Settings.shared.veloceGenreBannerDismissed = true
            Toast.makeText(context, autoHiddenMsg, Toast.LENGTH_LONG).show()
        }
        onOpenGenreGlobe()
    }

    LaunchedEffect(keyboardEvents) {
        keyboardEvents.collectLatest {
            delay(50L)
            runCatching { focusRequester.requestFocus() }
            keyboard?.show()
        }
    }

    fun openItem(item: YTItem) {
        when (item) {
            is SongItem -> {
                recentEntries = VeloceRecentSearchStore.recordSong(context, item, searchState.query)
                playerConnection?.playSong(item, "")
            }
            is EpisodeItem -> {
                val asSong = item.toSongItem()
                recentEntries = VeloceRecentSearchStore.recordSong(context, asSong, searchState.query)
                playerConnection?.playSong(asSong, "")
            }
            is AlbumItem -> onOpenAlbum(item.id)
            is ArtistItem -> {
                recentEntries = VeloceRecentSearchStore.recordArtist(context, item, searchState.query)
                onOpenArtist(item.id)
            }
            is PlaylistItem -> onOpenPlaylist(item.id, item.thumbnail)
            is PodcastItem -> onOpenPodcast(item.id, item.title, item.thumbnail)
            else -> Unit
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
    ) {
        // Header + Search Bar
        Text(
            text = stringResource(Res.string.veloce_nav_search),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(46.dp)
                    .veloceSurface(shape = RoundedCornerShape(10.dp), elevated = true, state = themeState)
                    .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = VeloceIcons.Search,
                contentDescription = null,
                tint = themeState.secondaryTextColor,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (searchState.query.isEmpty()) {
                    Text(
                        text = stringResource(Res.string.veloce_search_placeholder),
                        color = themeState.secondaryTextColor,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                BasicTextField(
                    value = searchState.query,
                    onValueChange = { searchViewModel.shared.onQueryChange(it) },
                    singleLine = true,
                    textStyle =
                        TextStyle(
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                    cursorBrush = SolidColor(themeState.accentColor),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions =
                        KeyboardActions(
                            onSearch = {
                                submitQuery(searchState.query)
                            },
                        ),
                    modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                )
            }
            if (searchState.query.isNotEmpty()) {
                IconButton(
                    onClick = { searchViewModel.shared.resetSearch() },
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = VeloceIcons.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            IconButton(
                onClick = { launchGenreExplorer() },
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = VeloceIcons.Globe,
                    contentDescription = null,
                    tint = themeState.accentColor,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        val showingSubmittedResults = searchState.hasSearched && searchState.isQuerySubmitted

        // Filter pills when search has been submitted
        if (showingSubmittedResults) {
            val filters =
                listOf(
                    null to stringResource(Res.string.veloce_all),
                    SearchFilter.SONG to stringResource(Res.string.songs),
                    SearchFilter.ALBUM to stringResource(Res.string.album),
                    SearchFilter.ARTIST to stringResource(Res.string.artist),
                    SearchFilter.FEATURED_PLAYLIST to stringResource(Res.string.playlist),
                )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filters, key = { it.first?.name ?: "ALL" }) { (filter, label) ->
                    val selected = searchState.selectedFilter == filter
                    VeloceThemeChip(
                        label = label,
                        selected = selected,
                        themeState = themeState,
                        onClick = {
                            if (filter == null) {
                                searchViewModel.shared.clearFilter()
                            } else {
                                searchViewModel.shared.searchFiltered(filter)
                            }
                        },
                    )
                }
            }
        }

        val likedList by SongLikeState.likedSongs.collectAsState()
        val typedQuery = searchState.query.trim()
        val combinedSuggestionItems =
            remember(typedQuery, likedList, searchState.searchSuggestions?.recommendedItems, recentEntries) {
                if (typedQuery.isEmpty()) {
                    emptyList()
                } else {
                    val likedIds = likedList.mapTo(mutableSetOf()) { it.id }
                    val likedArtists =
                        likedList.flatMap { it.artists }.mapTo(mutableSetOf()) { it.name.trim().lowercase() }
                    val recentIds = recentEntries.mapNotNull { it.itemId.takeIf(String::isNotBlank) }.toSet()
                    val recentArtists =
                        recentEntries
                            .filter { it.type == VeloceRecentSearchType.ARTIST }
                            .mapTo(mutableSetOf()) { it.title.trim().lowercase() }
                    val localLikedMatches =
                        if (typedQuery.length < 2) {
                            emptyList()
                        } else {
                            likedList.filter { s ->
                                s.title.contains(typedQuery, ignoreCase = true) ||
                                    s.artists.any { it.name.contains(typedQuery, ignoreCase = true) }
                            }.take(3)
                        }
                    val remoteRecs = searchState.searchSuggestions?.recommendedItems.orEmpty()
                    (localLikedMatches + remoteRecs)
                        .distinctBy { it.id }
                        .sortedByDescending { item ->
                            var score = 0
                            if (item.title.startsWith(typedQuery, ignoreCase = true)) {
                                score += 60
                            } else if (item.title.contains(typedQuery, ignoreCase = true)) {
                                score += 25
                            }
                            when (item) {
                                is SongItem -> {
                                    score += 30
                                    if (item.id in likedIds) score += 120
                                    if (item.id in recentIds) score += 90
                                    if (item.artists.any { it.name.trim().lowercase() in likedArtists }) score += 55
                                    if (item.artists.any { it.name.trim().lowercase() in recentArtists }) score += 40
                                }
                                is ArtistItem -> {
                                    score += 35
                                    if (item.id in recentIds) score += 95
                                    if (item.title.trim().lowercase() in likedArtists) score += 70
                                    if (item.title.trim().lowercase() in recentArtists) score += 60
                                }
                                else -> Unit
                            }
                            score
                        }
                }
            }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 6.dp, bottom = bottomPadding + 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            when {
                searchState.isSearching -> {
                    item(key = "searching") {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = themeState.accentColor)
                        }
                    }
                }

                // Submitted filtered results
                showingSubmittedResults && searchState.selectedFilter != null -> {
                    val items = searchState.filteredResults?.items.orEmpty()
                    items(items, key = { "f_${it.id}_${it.title}" }) { item ->
                        VeloceSearchResultItem(
                            item = item,
                            isPlayingNow = (item as? SongItem)?.id == currentSong?.id,
                            onClick = { openItem(item) },
                            onMoreClick = (item as? SongItem)?.let { song -> { openSongMenu(song) } },
                            onSwipePlayNext = (item as? SongItem)?.let { song -> { playerConnection?.playNext(song) } },
                            onSwipeAddToPlaylist = (item as? SongItem)?.let { song -> { addToPlaylist(listOf(song)) } },
                        )
                    }
                }

                // Submitted summary results
                showingSubmittedResults -> {
                    val summaries = searchState.searchSummary?.summaries.orEmpty()
                    val topResult = summaries.firstOrNull()?.items?.firstOrNull()
                    val topSongs = summaries.flatMap { it.items }.filterIsInstance<SongItem>().distinctBy { it.id }.take(4)
                    if (layoutSpec.isTablet && topResult != null && topSongs.isNotEmpty()) {
                        item(key = "tablet_top_result_split") {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = layoutSpec.horizontalPadding, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                // Left: Spotify Desktop/Tablet style Top Result Showcase Card
                                Column(
                                    modifier =
                                        Modifier
                                            .weight(0.42f)
                                            .veloceSurface(shape = RoundedCornerShape(20.dp), elevated = true, state = themeState)
                                            .clickable { openItem(topResult) }
                                            .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.veloce_tablet_top_result),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = themeState.accentColor,
                                    )
                                    VeloceArtworkImage(
                                        url = topResult.displayThumbnailUrl,
                                        contentDescription = topResult.title,
                                        shape = if (topResult is ArtistItem) CircleShape else RoundedCornerShape(14.dp),
                                        modifier = Modifier.size(104.dp),
                                    )
                                    Text(
                                        text = topResult.title,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val sub =
                                        when (topResult) {
                                            is SongItem -> topResult.artists.joinToString(", ") { it.name }
                                            is AlbumItem -> topResult.artists.joinToString(", ") { it.name }
                                            is PlaylistItem -> topResult.author.orEmpty()
                                            is ArtistItem -> topResult.subscribers.orEmpty()
                                            else -> ""
                                        }
                                    if (sub.isNotBlank()) {
                                        Text(
                                            text = sub,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = themeState.secondaryTextColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                // Right: Top Songs List
                                Column(
                                    modifier = Modifier.weight(0.58f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    topSongs.forEach { s ->
                                        VeloceSongRow(
                                            song = s,
                                            isPlayingNow = currentSong?.id == s.id,
                                            onClick = { openItem(s) },
                                            onMoreClick = { openSongMenu(s) },
                                            onSwipePlayNext = { playerConnection?.playNext(s) },
                                            onSwipeAddToPlaylist = { addToPlaylist(listOf(s)) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                    summaries.forEach { summary ->
                        if (summary.items.isNotEmpty()) {
                            item(key = "sum_hdr_${summary.title}") {
                                Text(
                                    text = summary.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = layoutSpec.horizontalPadding, vertical = 6.dp),
                                )
                            }
                            items(summary.items, key = { "sum_${summary.title}_${it.id}_${it.title}" }) { item ->
                                VeloceSearchResultItem(
                                    item = item,
                                    isPlayingNow = (item as? SongItem)?.id == currentSong?.id,
                                    onClick = { openItem(item) },
                                    onMoreClick = (item as? SongItem)?.let { song -> { openSongMenu(song) } },
                                    onSwipePlayNext = (item as? SongItem)?.let { song -> { playerConnection?.playNext(song) } },
                                    onSwipeAddToPlaylist = (item as? SongItem)?.let { song -> { addToPlaylist(listOf(song)) } },
                                )
                            }
                        }
                    }
                }

                // Typing suggestions: Songs & Artists FIRST (personalized by liked/recent), then text queries
                searchState.query.isNotBlank() -> {
                    items(combinedSuggestionItems, key = { "sug_item_${it.id}_${it.title}" }) { item ->
                        VeloceSearchResultItem(
                            item = item,
                            isPlayingNow = (item as? SongItem)?.id == currentSong?.id,
                            onClick = { openItem(item) },
                            onMoreClick = (item as? SongItem)?.let { song -> { openSongMenu(song) } },
                            onSwipePlayNext = (item as? SongItem)?.let { song -> { playerConnection?.playNext(song) } },
                            onSwipeAddToPlaylist = (item as? SongItem)?.let { song -> { addToPlaylist(listOf(song)) } },
                        )
                    }
                    val queries = searchState.searchSuggestions?.queries.orEmpty()
                    items(queries, key = { "sug_$it" }) { suggestion ->
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        submitQuery(suggestion)
                                    }.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = VeloceIcons.Search,
                                contentDescription = null,
                                tint = themeState.secondaryTextColor,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = suggestion,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Idle state: 3D Genre Globe Banner + Recent searches + Moods & Genres browse grid
                else -> {
                    val showGenreBanner = !Settings.shared.veloceGenreBannerDismissed
                    val canSwipeDismiss = Settings.shared.veloceGenreGlobeOpenCount >= 1
                    if (showGenreBanner) {
                        item(key = "genre_globe_banner") {
                            var dragOffsetX by remember { mutableFloatStateOf(0f) }
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .offset { IntOffset(dragOffsetX.roundToInt(), 0) }
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                        .veloceSurface(shape = RoundedCornerShape(16.dp), elevated = true, state = themeState)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    themeState.accentColor.copy(alpha = 0.22f),
                                                    Color.Transparent,
                                                ),
                                            ),
                                        ).then(
                                            if (canSwipeDismiss) {
                                                Modifier.pointerInput(Unit) {
                                                    detectHorizontalDragGestures(
                                                        onDragEnd = {
                                                            if (abs(dragOffsetX) > 150f) {
                                                                Settings.shared.veloceGenreBannerDismissed = true
                                                            } else {
                                                                dragOffsetX = 0f
                                                            }
                                                        },
                                                        onDragCancel = { dragOffsetX = 0f },
                                                        onHorizontalDrag = { _, dx -> dragOffsetX += dx },
                                                    )
                                                }
                                            } else {
                                                Modifier
                                            },
                                        ).clickable { launchGenreExplorer() }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(themeState.accentColor.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = VeloceIcons.Globe,
                                        contentDescription = null,
                                        tint = themeState.accentColor,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = stringResource(Res.string.veloce_genre_globe_banner_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = stringResource(Res.string.veloce_genre_globe_banner_desc),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = themeState.secondaryTextColor,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text =
                                            if (canSwipeDismiss) {
                                                "${stringResource(Res.string.veloce_genre_banner_shortcut_hint)} • ${stringResource(Res.string.veloce_genre_swipe_to_dismiss)}"
                                            } else {
                                                stringResource(Res.string.veloce_genre_banner_shortcut_hint)
                                            },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = themeState.accentColor.copy(alpha = 0.9f),
                                        maxLines = 2,
                                    )
                                }
                                Icon(
                                    imageVector = VeloceIcons.ChevronRight,
                                    contentDescription = null,
                                    tint = themeState.accentColor,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    if (recentEntries.isNotEmpty()) {
                        item(key = "recent_hdr") {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(Res.string.veloce_recent_searches),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                TextButton(
                                    onClick = {
                                        recentEntries = VeloceRecentSearchStore.clear(context)
                                    },
                                ) {
                                    Text(
                                        text = stringResource(Res.string.veloce_clear_all),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = themeState.accentColor,
                                    )
                                }
                            }
                        }
                        items(recentEntries.take(12), key = { "rec_${it.key}" }) { entry ->
                            when (entry.type) {
                                VeloceRecentSearchType.SONG -> {
                                    val isPlayingNow = currentSong?.id == entry.itemId
                                    val songObj =
                                        SongItem(
                                            id = entry.itemId,
                                            title = entry.title,
                                            thumbnail = entry.thumbnail,
                                            artists =
                                                if (entry.subtitle.isNotBlank()) {
                                                    listOf(ArtistTiny(name = entry.subtitle, id = null))
                                                } else {
                                                    emptyList()
                                                },
                                            album = null,
                                            duration = entry.duration,
                                        )
                                    Row(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .height(60.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    recentEntries = VeloceRecentSearchStore.recordSong(context, songObj, "")
                                                    playerConnection?.playSong(songObj, "")
                                                }.padding(horizontal = 16.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        VeloceArtworkImage(
                                            url = songObj.displayThumbnailUrl,
                                            contentDescription = entry.title,
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.size(46.dp),
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entry.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isPlayingNow) themeState.accentColor else Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.veloceLimitedMarquee(enabled = isPlayingNow, iterations = 2),
                                            )
                                            if (entry.subtitle.isNotBlank()) {
                                                Text(
                                                    text = entry.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = themeState.secondaryTextColor,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { recentEntries = VeloceRecentSearchStore.remove(context, entry.key) },
                                            modifier = Modifier.size(32.dp),
                                        ) {
                                            Icon(
                                                imageVector = VeloceIcons.Close,
                                                contentDescription = null,
                                                tint = themeState.secondaryTextColor,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }

                                VeloceRecentSearchType.ARTIST -> {
                                    val artistObj =
                                        ArtistItem(
                                            id = entry.itemId,
                                            title = entry.title,
                                            thumbnail = entry.thumbnail,
                                        )
                                    Row(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .height(60.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    recentEntries = VeloceRecentSearchStore.recordArtist(context, artistObj, "")
                                                    onOpenArtist(entry.itemId)
                                                }.padding(horizontal = 16.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        VeloceArtworkImage(
                                            url = artistObj.displayThumbnailUrl,
                                            contentDescription = entry.title,
                                            shape = CircleShape,
                                            modifier = Modifier.size(46.dp),
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entry.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = stringResource(Res.string.artist),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = themeState.secondaryTextColor,
                                                maxLines = 1,
                                            )
                                        }
                                        IconButton(
                                            onClick = { recentEntries = VeloceRecentSearchStore.remove(context, entry.key) },
                                            modifier = Modifier.size(32.dp),
                                        ) {
                                            Icon(
                                                imageVector = VeloceIcons.Close,
                                                contentDescription = null,
                                                tint = themeState.secondaryTextColor,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }

                                VeloceRecentSearchType.QUERY -> {
                                    Row(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { submitQuery(entry.title) }
                                                .padding(horizontal = 16.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.08f)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = VeloceIcons.Search,
                                                contentDescription = null,
                                                tint = themeState.secondaryTextColor,
                                                modifier = Modifier.size(17.dp),
                                            )
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        IconButton(
                                            onClick = {
                                                recentEntries = VeloceRecentSearchStore.remove(context, entry.key)
                                                searchViewModel.shared.removeSearchHistoryItem(entry.title)
                                            },
                                            modifier = Modifier.size(32.dp),
                                        ) {
                                            Icon(
                                                imageVector = VeloceIcons.Close,
                                                contentDescription = null,
                                                tint = themeState.secondaryTextColor,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (homeState.moodsAndGenres.isNotEmpty()) {
                        item(key = "moods_hdr") {
                            Text(
                                text = stringResource(Res.string.veloce_browse_moods),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
                            )
                        }
                        val moodCols = layoutSpec.gridColumns
                        val rows = homeState.moodsAndGenres.take(if (layoutSpec.isTablet) 20 else 12).chunked(moodCols)
                        items(rows.size, key = { "mood_row_$it" }) { rowIdx ->
                            val rowItems = rows[rowIdx]
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = layoutSpec.horizontalPadding, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                rowItems.forEachIndexed { colIdx, genre ->
                                    val grad = MoodGradients[(rowIdx * moodCols + colIdx) % MoodGradients.size]
                                    Box(
                                        modifier =
                                            Modifier
                                                .weight(1f)
                                                .height(if (layoutSpec.isTablet) 86.dp else 74.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Brush.linearGradient(listOf(grad.first, grad.second)))
                                                .clickable {
                                                    submitQuery(genre.name)
                                                }.padding(12.dp),
                                        contentAlignment = Alignment.TopStart,
                                    ) {
                                        Text(
                                            text = genre.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                repeat(moodCols - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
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
private fun VeloceSearchResultItem(
    item: YTItem,
    isPlayingNow: Boolean,
    onClick: () -> Unit,
    onMoreClick: (() -> Unit)?,
    onSwipePlayNext: (() -> Unit)? = null,
    onSwipeAddToPlaylist: (() -> Unit)? = null,
) {
    if (item is SongItem) {
        VeloceSongRow(
            song = item,
            isPlayingNow = isPlayingNow,
            onClick = onClick,
            onMoreClick = onMoreClick,
            onSwipePlayNext = onSwipePlayNext,
            onSwipeAddToPlaylist = onSwipeAddToPlaylist,
        )
        return
    }
    val themeState = LocalVeloceThemeState.current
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
                .height(62.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VeloceArtworkImage(
            url = item.displayThumbnailUrl,
            contentDescription = item.title,
            shape = if (item is ArtistItem) CircleShape else RoundedCornerShape(6.dp),
            modifier = Modifier.size(48.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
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
                    style = MaterialTheme.typography.bodySmall,
                    color = themeState.secondaryTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
