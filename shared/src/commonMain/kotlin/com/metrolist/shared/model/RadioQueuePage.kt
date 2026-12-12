package com.metrolist.shared.model

import com.metrolist.shared.playback.QualityGuard
import com.metrolist.shared.settings.Settings
import kotlin.random.Random

data class RadioQueuePage(
    val songs: List<SongItem>,
    val chips: List<RadioQueueChip>,
    val continuation: String? = null,
)

data class RadioQueueChip(
    val id: String,
    val title: String,
    val playlistId: String,
    val params: String?,
    val isSelected: Boolean,
)

fun List<RadioQueueChip>.selectRadioQueueChip(selectedChipId: String): List<RadioQueueChip> =
    map { chip -> chip.copy(isSelected = chip.id == selectedChipId) }

fun varyRadioRecommendations(
    songs: List<SongItem>,
    classic: Boolean,
    random: Random = Random.Default,
): List<SongItem> = if (classic) songs else songs.shuffled(random)

fun buildRadioQueueRecommendations(
    songs: List<SongItem>,
    queuedSongIds: Set<String>,
    generatedQueueSourceTitle: String,
    isBlocked: (SongItem) -> Boolean,
    songsOnly: Boolean = false,
): List<SongItem> {
    val filtered =
        songs
            .asSequence()
            .filter { it.id.isNotBlank() }
            .filterNot { songsOnly && (it.isVideoSong || it.isPodcast) }
            .filterNot(isBlocked)
            .filter { song ->
                val reason = QualityGuard.evaluateFast(song)
                if (reason != null) {
                    QualityGuard.recordBlocked(song, reason)
                    false
                } else {
                    true
                }
            }
            .filterNot { it.id in queuedSongIds }
            .distinctBy(SongItem::id)
            .map { song ->
                if (song.queueSourceTitle == null) {
                    song.copy(queueSourceTitle = generatedQueueSourceTitle)
                } else {
                    song
                }
            }.toList()
    // Preserve YouTube Music's exact native recommendation ordering; QualityGuard only filters low-quality tracks.
    return filtered
}
