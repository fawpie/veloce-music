package com.metrolist.android.veloce

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.android.LocalMiniPlayerBottomInset
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.db.entities.EventWithSong
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.settings
import com.metrolist.shared.generated.resources.veloce_stats_all_time
import com.metrolist.shared.generated.resources.veloce_stats_empty
import com.metrolist.shared.generated.resources.veloce_stats_month
import com.metrolist.shared.generated.resources.veloce_stats_paused_banner
import com.metrolist.shared.generated.resources.veloce_stats_plays_count
import com.metrolist.shared.generated.resources.veloce_stats_title
import com.metrolist.shared.generated.resources.veloce_stats_top_artists
import com.metrolist.shared.generated.resources.veloce_stats_top_songs
import com.metrolist.shared.generated.resources.veloce_stats_total_plays
import com.metrolist.shared.generated.resources.veloce_stats_total_time
import com.metrolist.shared.generated.resources.veloce_stats_unique_artists
import com.metrolist.shared.generated.resources.veloce_stats_week
import com.metrolist.shared.model.ArtistTiny
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

private enum class StatsRange(val days: Int?) {
    WEEK(7),
    MONTH(30),
    ALL_TIME(null),
}

private data class SongStatEntry(
    val song: SongItem,
    val playCount: Int,
    val playTimeMs: Long,
)

private data class ArtistStatEntry(
    val id: String?,
    val name: String,
    val thumbnailUrl: String?,
    val playCount: Int,
    val playTimeMs: Long,
)

@Composable
fun VeloceStatsScreen(
    onBackClick: () -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val database: MusicDatabase = koinInject()
    val playerConnection = LocalPlayerConnection.current
    val themeState = LocalVeloceThemeState.current
    val bottomInset = LocalMiniPlayerBottomInset.current
    val allEvents: List<EventWithSong> by database.dao().events().collectAsState(initial = emptyList())
    var selectedRange by remember { mutableStateOf(StatsRange.MONTH) }
    val statsEnabled = Settings.shared.veloceLocalStatsEnabled

    val filteredEvents =
        remember(allEvents, selectedRange) {
            val days = selectedRange.days
            if (days == null) {
                allEvents
            } else {
                val cutoffMs = System.currentTimeMillis() - days.toLong() * 86_400_000L
                val tz = TimeZone.currentSystemDefault()
                allEvents.filter { ev ->
                    runCatching { ev.event.timestamp.toInstant(tz).toEpochMilliseconds() >= cutoffMs }.getOrDefault(false)
                }
            }
        }

    val totalPlayTimeMs =
        remember(filteredEvents) {
            filteredEvents.sumOf { ev ->
                val raw = ev.event.playTime
                if (raw > 0L) {
                    raw
                } else {
                    val durSec = ev.songs.lastOrNull()?.song?.duration ?: 0
                    if (durSec > 0) durSec * 1000L else 0L
                }
            }
        }

    val topSongs =
        remember(filteredEvents) {
            filteredEvents
                .filter { it.songs.isNotEmpty() }
                .groupBy { it.event.songId }
                .values
                .map { group ->
                    val latest = group.first()
                    val dbSong = latest.song
                    val artists =
                        dbSong.artists.map { ArtistTiny(id = it.id, name = it.name) }.ifEmpty {
                            val snapNames = latest.snapshot?.artists
                            if (!snapNames.isNullOrBlank()) listOf(ArtistTiny(id = null, name = snapNames)) else emptyList()
                        }
                    val item =
                        SongItem(
                            id = dbSong.song.id,
                            title = latest.snapshot?.title ?: dbSong.song.title,
                            artists = artists,
                            album = null,
                            duration = dbSong.song.duration.toLong().takeIf { it > 0L },
                            thumbnail = latest.snapshot?.thumbnailUrl ?: dbSong.song.thumbnailUrl,
                        )
                    val ms =
                        group.sumOf { ev ->
                            if (ev.event.playTime > 0L) ev.event.playTime else (dbSong.song.duration.coerceAtLeast(0) * 1000L)
                        }
                    SongStatEntry(song = item, playCount = group.size, playTimeMs = ms)
                }.sortedWith(compareByDescending<SongStatEntry> { it.playCount }.thenByDescending { it.playTimeMs })
                .take(15)
        }

    val topArtists =
        remember(filteredEvents) {
            val map = linkedMapOf<String, ArtistStatEntry>()
            for (ev in filteredEvents) {
                val dbSong = ev.songs.lastOrNull() ?: continue
                val firstArtist = dbSong.artists.firstOrNull()
                val name = firstArtist?.name ?: ev.snapshot?.artists?.split(",")?.firstOrNull()?.trim()
                if (name.isNullOrBlank()) continue
                val key = firstArtist?.id ?: name.lowercase()
                val addMs =
                    if (ev.event.playTime > 0L) ev.event.playTime else (dbSong.song.duration.coerceAtLeast(0) * 1000L)
                val prev = map[key]
                if (prev == null) {
                    map[key] =
                        ArtistStatEntry(
                            id = firstArtist?.id,
                            name = name,
                            thumbnailUrl = firstArtist?.thumbnailUrl ?: dbSong.song.thumbnailUrl,
                            playCount = 1,
                            playTimeMs = addMs,
                        )
                } else {
                    map[key] =
                        prev.copy(
                            playCount = prev.playCount + 1,
                            playTimeMs = prev.playTimeMs + addMs,
                        )
                }
            }
            map.values
                .sortedWith(compareByDescending<ArtistStatEntry> { it.playCount }.thenByDescending { it.playTimeMs })
                .take(12)
        }

    val uniqueArtistsCount =
        remember(filteredEvents) {
            filteredEvents
                .mapNotNull { ev ->
                    val dbSong = ev.songs.lastOrNull()
                    dbSong?.artists?.firstOrNull()?.id
                        ?: dbSong?.artists?.firstOrNull()?.name?.lowercase()
                        ?: ev.snapshot?.artists?.split(",")?.firstOrNull()?.trim()?.lowercase()
                }.distinct()
                .size
        }

    Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(onClick = onBackClick) {
                Icon(VeloceIcons.ChevronLeft, contentDescription = null, tint = Color.White)
            }
            Text(
                text = stringResource(Res.string.veloce_stats_title),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f),
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = bottomInset + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "range_chips") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = selectedRange == StatsRange.WEEK,
                        onClick = { selectedRange = StatsRange.WEEK },
                        label = { Text(stringResource(Res.string.veloce_stats_week)) },
                    )
                    FilterChip(
                        selected = selectedRange == StatsRange.MONTH,
                        onClick = { selectedRange = StatsRange.MONTH },
                        label = { Text(stringResource(Res.string.veloce_stats_month)) },
                    )
                    FilterChip(
                        selected = selectedRange == StatsRange.ALL_TIME,
                        onClick = { selectedRange = StatsRange.ALL_TIME },
                        label = { Text(stringResource(Res.string.veloce_stats_all_time)) },
                    )
                }
            }

            if (!statsEnabled) {
                item(key = "paused_banner") {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .veloceSurface(shape = RoundedCornerShape(14.dp), elevated = false, state = themeState)
                                .border(1.dp, themeState.accentColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenSettings)
                                .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = stringResource(Res.string.veloce_stats_paused_banner),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = stringResource(Res.string.settings),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = themeState.accentColor,
                        )
                    }
                }
            }

            item(key = "summary_cards") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatSummaryCard(
                        label = stringResource(Res.string.veloce_stats_total_time),
                        value = formatDurationSummary(totalPlayTimeMs),
                        accentColor = themeState.accentColor,
                        modifier = Modifier.weight(1.25f),
                    )
                    StatSummaryCard(
                        label = stringResource(Res.string.veloce_stats_total_plays),
                        value = filteredEvents.size.toString(),
                        accentColor = themeState.accentColor,
                        modifier = Modifier.weight(0.9f),
                    )
                    StatSummaryCard(
                        label = stringResource(Res.string.veloce_stats_unique_artists),
                        value = uniqueArtistsCount.toString(),
                        accentColor = themeState.accentColor,
                        modifier = Modifier.weight(0.9f),
                    )
                }
            }

            if (filteredEvents.isEmpty()) {
                item(key = "empty") {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(Res.string.veloce_stats_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = themeState.secondaryTextColor,
                        )
                    }
                }
            } else {
                if (topSongs.isNotEmpty()) {
                    item(key = "top_songs_header") {
                        Text(
                            text = stringResource(Res.string.veloce_stats_top_songs),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    itemsIndexed(topSongs, key = { idx, item -> "stat_song_${item.song.id}_$idx" }) { idx, entry ->
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .veloceSurface(shape = RoundedCornerShape(12.dp), elevated = false, state = themeState)
                                    .clickable {
                                        val list = topSongs.map { it.song }
                                        playerConnection?.playQueue(list, startIndex = idx, queueTitle = entry.song.title)
                                    }.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (idx < 3) themeState.accentColor else themeState.secondaryTextColor,
                                modifier = Modifier.width(28.dp),
                            )
                            VeloceArtworkImage(
                                url = entry.song.thumbnail,
                                contentDescription = entry.song.title,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.size(44.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.song.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = entry.song.artists.joinToString(", ") { it.name }.ifBlank { "-" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = themeState.secondaryTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = stringResource(Res.string.veloce_stats_plays_count, entry.playCount),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = themeState.accentColor,
                            )
                        }
                    }
                }

                if (topArtists.isNotEmpty()) {
                    item(key = "top_artists_header") {
                        Text(
                            text = stringResource(Res.string.veloce_stats_top_artists),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                    }
                    itemsIndexed(topArtists, key = { idx, item -> "stat_art_${item.name}_$idx" }) { idx, entry ->
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .veloceSurface(shape = RoundedCornerShape(12.dp), elevated = false, state = themeState)
                                    .then(
                                        if (!entry.id.isNullOrBlank()) {
                                            Modifier.clickable { onOpenArtist(entry.id) }
                                        } else {
                                            Modifier
                                        },
                                    ).padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (idx < 3) themeState.accentColor else themeState.secondaryTextColor,
                                modifier = Modifier.width(28.dp),
                            )
                            VeloceArtworkImage(
                                url = entry.thumbnailUrl,
                                contentDescription = entry.name,
                                shape = CircleShape,
                                modifier = Modifier.size(44.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = formatDurationSummary(entry.playTimeMs),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = themeState.secondaryTextColor,
                                    maxLines = 1,
                                )
                            }
                            Text(
                                text = stringResource(Res.string.veloce_stats_plays_count, entry.playCount),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = themeState.accentColor,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatSummaryCard(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val themeState = LocalVeloceThemeState.current
    Column(
        modifier =
            modifier
                .veloceSurface(shape = RoundedCornerShape(14.dp), elevated = false, state = themeState)
                .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = themeState.secondaryTextColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun formatDurationSummary(ms: Long): String {
    val totalMin = (ms / 60_000L).coerceAtLeast(0L)
    val hours = totalMin / 60L
    val mins = totalMin % 60L
    return if (hours > 0L) "${hours}h ${mins}m" else "${mins}m"
}
