package com.metrolist.android.veloce

import android.content.Context
import com.metrolist.shared.model.ArtistTiny
import com.metrolist.shared.model.SongItem
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
private data class CachedPreviewSong(
    val id: String,
    val title: String,
    val artist: String,
    val thumbnail: String? = null,
    val duration: Long? = null,
)

@Serializable
private data class CachedPreviewCollection(
    val key: String,
    val isOwned: Boolean,
    val hitCount: Int = 1,
    val lastAccessMs: Long = 0L,
    val songs: List<CachedPreviewSong> = emptyList(),
)

@Serializable
private data class HomePreviewCacheSnapshot(
    val entries: List<CachedPreviewCollection> = emptyList(),
)

object VeloceHomePreviewCache {
    private const val FILE_NAME = "veloce_home_previews.json"
    private const val MAX_EXTERNAL_COLLECTIONS = 12
    private val json = Json { ignoreUnknownKeys = true }
    private val lock = Any()

    private fun readSnapshot(context: Context): MutableMap<String, CachedPreviewCollection> =
        runCatching {
            val file = File(context.cacheDir, FILE_NAME)
            if (!file.exists()) return mutableMapOf()
            val decoded = json.decodeFromString<HomePreviewCacheSnapshot>(file.readText())
            decoded.entries.associateBy { it.key }.toMutableMap()
        }.getOrDefault(mutableMapOf())

    private fun writeSnapshot(
        context: Context,
        map: Map<String, CachedPreviewCollection>,
    ) {
        runCatching {
            val owned = map.values.filter { it.isOwned }
            val external =
                map.values
                    .filterNot { it.isOwned }
                    .sortedByDescending { it.hitCount * 10_000_000L + (it.lastAccessMs / 1000L) }
                    .take(MAX_EXTERNAL_COLLECTIONS)
            val file = File(context.cacheDir, FILE_NAME)
            file.writeText(json.encodeToString(HomePreviewCacheSnapshot(owned + external)))
        }
    }

    fun get(
        context: Context,
        key: String,
    ): List<SongItem>? =
        synchronized(lock) {
            val map = readSnapshot(context)
            val entry = map[key] ?: return null
            map[key] = entry.copy(hitCount = entry.hitCount + 1, lastAccessMs = System.currentTimeMillis())
            writeSnapshot(context, map)
            entry.songs.map {
                SongItem(
                    id = it.id,
                    title = it.title,
                    artists = if (it.artist.isNotBlank()) listOf(ArtistTiny(name = it.artist, id = null)) else emptyList(),
                    album = null,
                    thumbnail = it.thumbnail,
                    duration = it.duration,
                )
            }
        }

    fun put(
        context: Context,
        key: String,
        isOwned: Boolean,
        songs: List<SongItem>,
    ) {
        if (songs.isEmpty()) return
        synchronized(lock) {
            val map = readSnapshot(context)
            val prev = map[key]
            map[key] =
                CachedPreviewCollection(
                    key = key,
                    isOwned = isOwned,
                    hitCount = (prev?.hitCount ?: 0) + 1,
                    lastAccessMs = System.currentTimeMillis(),
                    songs =
                        songs.take(3).map { s ->
                            CachedPreviewSong(
                                id = s.id,
                                title = s.title,
                                artist = s.artists.joinToString(", ") { it.name },
                                thumbnail = s.thumbnail,
                                duration = s.duration,
                            )
                        },
                )
            writeSnapshot(context, map)
        }
    }
}
