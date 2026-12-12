package com.metrolist.shared.playback

import com.metrolist.shared.api.ReturnYouTubeDislike
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.isNonMusicalVideo
import com.metrolist.shared.model.isOfficialMusicVideo
import com.metrolist.shared.model.isVideoSong
import com.metrolist.shared.settings.AiSlopBlocklist
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.GlobalYouTube
import com.metrolist.shared.state.GlobalYouTubeRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlin.time.Clock

enum class QualityGuardReason {
    UNOFFICIAL_UGC,
    TOO_SHORT,
    TOO_LONG,
    BLACKLISTED_KEYWORD,
    LOW_VIEWS,
    LOW_LIKES,
}

data class QualityGuardLogEntry(
    val songId: String,
    val title: String,
    val artist: String,
    val reason: QualityGuardReason,
    val detail: String,
    val timestampMs: Long,
)

data class SongPopularityStats(
    val viewCount: Long?,
    val likeCount: Long?,
)

object QualityGuard {
    private const val MAX_LOG_ENTRIES = 50
    private const val MAX_CACHE_ENTRIES = 512
    const val DEFAULT_BLACKLIST_KEYWORDS =
        "sped up, slowed, reverb, nightcore, karaoke, 8d, bass boosted, cover"

    private val _blockedLog = MutableStateFlow<List<QualityGuardLogEntry>>(emptyList())
    val blockedLog: StateFlow<List<QualityGuardLogEntry>> = _blockedLog.asStateFlow()

    private val logMutex = Mutex()
    private val cacheMutex = Mutex()
    private val statsCache = LinkedHashMap<String, SongPopularityStats>(64, 0.75f, true)
    private val networkSemaphore = Semaphore(3)

    fun clearLog() {
        _blockedLog.value = emptyList()
    }

    fun recordBlocked(
        song: SongItem,
        reason: QualityGuardReason,
        detail: String = "",
    ) {
        val entry =
            QualityGuardLogEntry(
                songId = song.id,
                title = song.title,
                artist = song.artists.joinToString(", ") { it.name }.ifBlank { "-" },
                reason = reason,
                detail = detail,
                timestampMs = Clock.System.now().toEpochMilliseconds(),
            )
        val current = _blockedLog.value
        val deduplicated = current.filterNot { it.songId == entry.songId && it.reason == entry.reason }
        _blockedLog.value = (listOf(entry) + deduplicated).take(MAX_LOG_ENTRIES)
    }

    fun parsedKeywords(raw: String): List<String> =
        raw
            .split(',', '\n')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }

    fun formatKeywords(list: List<String>): String =
        list
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }
            .joinToString(", ")

    /**
     * Greedily reorders radio tracks so the same artist (including features/collabs)
     * does not repeat within [minGap] consecutive tracks unless no other artists remain.
     */
    fun diversifyByArtist(
        songs: List<SongItem>,
        avoidLeadingArtists: Set<String> = emptySet(),
        minGap: Int = 2,
    ): List<SongItem> {
        if (songs.size <= 2) return songs
        val remaining = songs.toMutableList()
        val result = ArrayList<SongItem>(songs.size)
        val normalizedAvoid = avoidLeadingArtists.map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
        val lastSeenIndex = mutableMapOf<String, Int>()

        fun SongItem.artistKeys(): Set<String> =
            artists
                .map { it.name.trim().lowercase() }
                .filter { it.isNotEmpty() }
                .toSet()

        while (remaining.isNotEmpty()) {
            val pos = result.size
            val recentWindow = result.takeLast(minGap).flatMap { it.artistKeys() }.toSet()
            val candidateIndex =
                remaining.indexOfFirst { song ->
                    val keys = song.artistKeys()
                    val blockedByWindow = keys.any { it in recentWindow }
                    val blockedByLead = pos < minGap && keys.any { it in normalizedAvoid }
                    !blockedByWindow && !blockedByLead
                }
            val chosenIdx =
                if (candidateIndex >= 0) {
                    candidateIndex
                } else {
                    remaining.indices.minByOrNull { idx ->
                        val keys = remaining[idx].artistKeys()
                        keys.maxOfOrNull { lastSeenIndex[it] ?: -1 } ?: -1
                    } ?: 0
                }
            val chosen = remaining.removeAt(chosenIdx)
            chosen.artistKeys().forEach { lastSeenIndex[it] = pos }
            result.add(chosen)
        }
        return result
    }

    /**
     * Layer 1: 0 ms synchronous metadata filter.
     * Returns the rejection reason or null if the song passes.
     */
    fun evaluateFast(
        song: SongItem,
        settings: Settings = Settings.shared,
    ): QualityGuardReason? {
        if (!settings.qualityGuardEnabled) return null
        if (song.isLocal || song.isUploaded) return null

        if (settings.qualityGuardOfficialAtvOnly) {
            if (song.isNonMusicalVideo) return QualityGuardReason.UNOFFICIAL_UGC
            if (song.isVideoSong && !(settings.qualityGuardAllowOfficialVideos && song.isOfficialMusicVideo)) {
                return QualityGuardReason.UNOFFICIAL_UGC
            }
            if (song.musicVideoType.equals("MUSIC_VIDEO_TYPE_UGC", ignoreCase = true)) {
                return QualityGuardReason.UNOFFICIAL_UGC
            }
        }

        if (settings.qualityGuardDurationEnabled) {
            song.duration?.takeIf { it > 0L }?.let { sec ->
                if (settings.qualityGuardMinDurationSec > 0 && sec < settings.qualityGuardMinDurationSec) {
                    return QualityGuardReason.TOO_SHORT
                }
                if (settings.qualityGuardMaxDurationSec > 0 && sec > settings.qualityGuardMaxDurationSec) {
                    return QualityGuardReason.TOO_LONG
                }
            }
        }

        if (settings.qualityGuardBlacklistEnabled) {
            val keywords = parsedKeywords(settings.qualityGuardBlacklistKeywords)
            if (keywords.any { kw -> song.title.contains(kw, ignoreCase = true) }) {
                return QualityGuardReason.BLACKLISTED_KEYWORD
            }
        }

        return null
    }

    /**
     * Layer 2: Asynchronous cached popularity check.
     * Fails open when statistics are unavailable so legitimate tracks are never blocked by API errors.
     */
    suspend fun evaluatePopularity(
        song: SongItem,
        settings: Settings = Settings.shared,
    ): Pair<QualityGuardReason, String>? {
        if (!settings.qualityGuardEnabled) return null
        if (!settings.qualityGuardMinViewsEnabled && !settings.qualityGuardMinLikesEnabled) return null
        if (song.isLocal || song.isUploaded || song.id.isBlank()) return null

        val stats = fetchOrCachedStats(song.id, needLikes = settings.qualityGuardMinLikesEnabled) ?: return null

        val views = stats.viewCount?.takeIf { it > 0L }
        if (settings.qualityGuardMinViewsEnabled && views != null && views < settings.qualityGuardMinViews) {
            return QualityGuardReason.LOW_VIEWS to "${formatCompactCount(views)} < ${formatCompactCount(settings.qualityGuardMinViews)}"
        }

        val likes = stats.likeCount?.takeIf { it >= 0L }
        if (settings.qualityGuardMinLikesEnabled && likes != null && likes < settings.qualityGuardMinLikes) {
            return QualityGuardReason.LOW_LIKES to "${formatCompactCount(likes)} < ${formatCompactCount(settings.qualityGuardMinLikes)}"
        }

        return null
    }

    /**
     * Synchronous screen/list filter: strips AI-slop artists and Layer-1 metadata failures
     * (unofficial UGC, short/long outliers, blacklisted keywords).
     */
    fun filterDisplayFast(
        songs: List<SongItem>,
        settings: Settings = Settings.shared,
    ): List<SongItem> {
        if (songs.isEmpty()) return songs
        val aiBlock = AiSlopBlocklist.snapshot()
        return songs.filter { song ->
            !aiBlock.matches(song) && evaluateFast(song, settings) == null
        }
    }

    /**
     * Async discovery filter: runs Layer-1 fast checks and bounded concurrent popularity checks,
     * optionally enforcing a discovery quality floor (views >= 15K, likes >= 300 when available)
     * and artist diversification.
     */
    suspend fun filterVerified(
        songs: List<SongItem>,
        maxKeep: Int = 25,
        enforceDiscoveryFloor: Boolean = false,
        settings: Settings = Settings.shared,
    ): List<SongItem> {
        val fastPassed = filterDisplayFast(songs, settings).distinctBy { it.id }
        if (fastPassed.isEmpty()) return emptyList()
        val checkStats =
            enforceDiscoveryFloor ||
                (settings.qualityGuardEnabled && (settings.qualityGuardMinViewsEnabled || settings.qualityGuardMinLikesEnabled))
        val checked =
            if (!checkStats) {
                fastPassed
            } else {
                coroutineScope {
                    fastPassed
                        .take((maxKeep * 2).coerceAtMost(45))
                        .map { song ->
                            async {
                                val userRejected = evaluatePopularity(song, settings)
                                if (userRejected != null) {
                                    recordBlocked(song, userRejected.first, userRejected.second)
                                    return@async null
                                }
                                if (enforceDiscoveryFloor && !song.isLocal && !song.isUploaded && song.id.isNotBlank()) {
                                    val stats = fetchOrCachedStats(song.id, needLikes = true)
                                    val views = stats?.viewCount?.takeIf { it > 0L }
                                    val likes = stats?.likeCount?.takeIf { it >= 0L }
                                    if (views != null && views < 15_000L) {
                                        if (settings.qualityGuardEnabled) {
                                            recordBlocked(song, QualityGuardReason.LOW_VIEWS, "${formatCompactCount(views)} < 15K")
                                        }
                                        return@async null
                                    }
                                    if (likes != null && likes < 300L) {
                                        if (settings.qualityGuardEnabled) {
                                            recordBlocked(song, QualityGuardReason.LOW_LIKES, "${formatCompactCount(likes)} < 300")
                                        }
                                        return@async null
                                    }
                                }
                                song
                            }
                        }.awaitAll()
                        .filterNotNull()
                }
            }
        return diversifyByArtist(checked).take(maxKeep)
    }

    suspend fun fetchCachedPlayCountText(videoId: String): String? {
        if (videoId.isBlank()) return null
        val stats = fetchOrCachedStats(videoId, needLikes = false) ?: return null
        return stats.viewCount?.takeIf { it > 0L }?.let { formatCompactCount(it) }
    }

    private suspend fun fetchOrCachedStats(
        videoId: String,
        needLikes: Boolean,
    ): SongPopularityStats? {
        cacheMutex.withLock {
            statsCache[videoId]?.let { cached ->
                if (!needLikes || cached.likeCount != null) return cached
            }
        }

        val fetched =
            networkSemaphore.withPermit {
                try {
                    if (needLikes) {
                        val ryd = ReturnYouTubeDislike.votes(videoId)
                        if (ryd != null) {
                            SongPopularityStats(
                                viewCount = ryd.viewCount.takeIf { it > 0L },
                                likeCount = ryd.likes.takeIf { it >= 0L },
                            )
                        } else {
                            val watch =
                                GlobalYouTubeRepository.instance.getSongWatchInformation(
                                    videoId = videoId,
                                    languageTag = GlobalYouTube.contentLocale.hl,
                                )
                            watch?.let {
                                SongPopularityStats(
                                    viewCount = it.viewCount?.takeIf { v -> v > 0L },
                                    likeCount = it.likeCount?.takeIf { l -> l >= 0L },
                                )
                            }
                        }
                    } else {
                        val playerInfo = GlobalYouTubeRepository.instance.getSongPlayerInformation(videoId)
                        if (playerInfo?.viewCount != null) {
                            SongPopularityStats(
                                viewCount = playerInfo.viewCount.takeIf { it > 0L },
                                likeCount = null,
                            )
                        } else {
                            ReturnYouTubeDislike.votes(videoId)?.let { ryd ->
                                SongPopularityStats(
                                    viewCount = ryd.viewCount.takeIf { it > 0L },
                                    likeCount = ryd.likes.takeIf { it >= 0L },
                                )
                            }
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null
                }
            }

        if (fetched != null) {
            cacheMutex.withLock {
                if (statsCache.size >= MAX_CACHE_ENTRIES) {
                    val oldestKey = statsCache.keys.firstOrNull()
                    if (oldestKey != null) statsCache.remove(oldestKey)
                }
                statsCache[videoId] = fetched
            }
        }
        return fetched
    }

    fun formatCompactCount(count: Long): String =
        when {
            count >= 1_000_000L -> {
                val tenths = (count / 100_000L)
                val whole = tenths / 10
                val dec = tenths % 10
                if (dec == 0L) "${whole}M" else "${whole}.${dec}M"
            }
            count >= 1_000L -> {
                val tenths = (count / 100L)
                val whole = tenths / 10
                val dec = tenths % 10
                if (dec == 0L) "${whole}K" else "${whole}.${dec}K"
            }
            else -> count.toString()
        }
}
