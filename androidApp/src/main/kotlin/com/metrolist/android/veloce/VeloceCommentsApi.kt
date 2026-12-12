package com.metrolist.android.veloce

import com.metrolist.innertubex.models.YouTubeClient
import com.metrolist.shared.api.ReturnYouTubeDislike
import com.metrolist.shared.state.GlobalYouTube
import com.metrolist.shared.state.GlobalYouTubeRepository
import io.ktor.client.call.body
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

data class VeloceTrackEngagement(
    val likeCount: Long? = null,
    val commentCountText: String? = null,
    val commentsToken: String? = null,
)

data class VeloceComment(
    val id: String,
    val author: String,
    val authorAvatar: String?,
    val text: String,
    val publishedTime: String,
    val likeCount: String,
)

object VeloceCommentsApi {
    private val mutex = Mutex()
    private val engagementCache = LinkedHashMap<String, VeloceTrackEngagement>(32, 0.75f, true)
    private val commentsCache = LinkedHashMap<String, List<VeloceComment>>(32, 0.75f, true)

    suspend fun fetchEngagement(videoId: String): VeloceTrackEngagement {
        mutex.withLock { engagementCache[videoId] }?.let { return it }

        var likeCount: Long? = null
        var commentCountText: String? = null
        var commentsToken: String? = null

        try {
            val tube = GlobalYouTube.innerTube.createIsolatedSession(true)
            val json = tube.next(YouTubeClient.WEB, videoId = videoId).body<JsonObject>()
            val watchInfo = runCatching { GlobalYouTubeRepository.instance.getSongWatchInformation(videoId, GlobalYouTube.contentLocale.hl) }.getOrNull()
            likeCount = watchInfo?.likeCount

            commentCountText = findCommentCountText(json)
            commentsToken = findCommentsContinuationToken(json)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }

        if (likeCount == null) {
            likeCount = runCatching { ReturnYouTubeDislike.votes(videoId)?.likes }.getOrNull()
        }

        val engagement =
            VeloceTrackEngagement(
                likeCount = likeCount,
                commentCountText = commentCountText,
                commentsToken = commentsToken,
            )
        mutex.withLock {
            if (engagementCache.size >= 64) engagementCache.remove(engagementCache.keys.first())
            engagementCache[videoId] = engagement
        }
        return engagement
    }

    suspend fun fetchComments(continuationToken: String): List<VeloceComment> {
        mutex.withLock { commentsCache[continuationToken] }?.let { return it }

        val result =
            try {
                val tube = GlobalYouTube.innerTube.createIsolatedSession(true)
                val json = tube.next(YouTubeClient.WEB, continuation = continuationToken).body<JsonObject>()
                val collected = mutableListOf<VeloceComment>()
                collectComments(json, collected)
                collected.distinctBy { it.id }.take(40)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                emptyList()
            }

        if (result.isNotEmpty()) {
            mutex.withLock {
                if (commentsCache.size >= 32) commentsCache.remove(commentsCache.keys.first())
                commentsCache[continuationToken] = result
            }
        }
        return result
    }

    private fun findCommentCountText(element: JsonElement): String? {
        when (element) {
            is JsonObject -> {
                element["commentsEntryPointHeaderRenderer"]?.jsonObject?.let { header ->
                    extractRunOrSimpleText(header["commentCount"])?.takeIf { it.isNotBlank() }?.let { return it }
                }
                element["engagementPanelSectionListRenderer"]?.jsonObject?.let { panel ->
                    val id = panel["panelIdentifier"]?.jsonPrimitive?.contentOrNull
                    if (id == "engagement-panel-comments-section") {
                        panel["header"]
                            ?.jsonObject
                            ?.get("engagementPanelTitleHeaderRenderer")
                            ?.jsonObject
                            ?.get("contextualInfo")
                            ?.let { extractRunOrSimpleText(it) }
                            ?.takeIf { it.isNotBlank() }
                            ?.let { return it }
                    }
                }
                for (value in element.values) {
                    findCommentCountText(value)?.let { return it }
                }
            }
            is JsonArray -> {
                for (item in element) {
                    findCommentCountText(item)?.let { return it }
                }
            }
            else -> Unit
        }
        return null
    }

    private fun findCommentsContinuationToken(element: JsonElement): String? {
        when (element) {
            is JsonObject -> {
                element["engagementPanelSectionListRenderer"]?.jsonObject?.let { panel ->
                    val id = panel["panelIdentifier"]?.jsonPrimitive?.contentOrNull
                    if (id == "engagement-panel-comments-section" || id == "comment-item-section") {
                        findFirstContinuationToken(panel)?.let { return it }
                    }
                }
                element["itemSectionRenderer"]?.jsonObject?.let { section ->
                    if (section["sectionIdentifier"]?.jsonPrimitive?.contentOrNull == "comment-item-section") {
                        findFirstContinuationToken(section)?.let { return it }
                    }
                }
                for (value in element.values) {
                    findCommentsContinuationToken(value)?.let { return it }
                }
            }
            is JsonArray -> {
                for (item in element) {
                    findCommentsContinuationToken(item)?.let { return it }
                }
            }
            else -> Unit
        }
        return null
    }

    private fun findFirstContinuationToken(element: JsonElement): String? {
        when (element) {
            is JsonObject -> {
                element["continuationCommand"]
                    ?.jsonObject
                    ?.get("token")
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?.takeIf { it.isNotBlank() }
                    ?.let { return it }
                element["nextContinuationData"]
                    ?.jsonObject
                    ?.get("continuation")
                    ?.jsonPrimitive
                    ?.contentOrNull
                    ?.takeIf { it.isNotBlank() }
                    ?.let { return it }
                for (value in element.values) {
                    findFirstContinuationToken(value)?.let { return it }
                }
            }
            is JsonArray -> {
                for (item in element) {
                    findFirstContinuationToken(item)?.let { return it }
                }
            }
            else -> Unit
        }
        return null
    }

    private fun collectComments(
        element: JsonElement,
        out: MutableList<VeloceComment>,
    ) {
        when (element) {
            is JsonObject -> {
                element["commentEntityPayload"]?.jsonObject?.let { payload ->
                    val props = payload["properties"]?.jsonObject
                    val authorObj = payload["author"]?.jsonObject
                    val toolbar = payload["toolbar"]?.jsonObject
                    val text = props?.get("content")?.jsonObject?.get("content")?.jsonPrimitive?.contentOrNull
                    val author = authorObj?.get("displayName")?.jsonPrimitive?.contentOrNull
                    if (!text.isNullOrBlank() && !author.isNullOrBlank()) {
                        out.add(
                            VeloceComment(
                                id = props["commentId"]?.jsonPrimitive?.contentOrNull ?: "${author}_${text.hashCode()}",
                                author = author,
                                authorAvatar = authorObj["avatarThumbnailUrl"]?.jsonPrimitive?.contentOrNull,
                                text = text,
                                publishedTime = props["publishedTime"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                                likeCount = toolbar?.get("likeCountNotliked")?.jsonPrimitive?.contentOrNull.orEmpty(),
                            ),
                        )
                    }
                }
                element["commentRenderer"]?.jsonObject?.let { renderer ->
                    val text = extractRunOrSimpleText(renderer["contentText"])
                    val author = extractRunOrSimpleText(renderer["authorText"])
                    if (!text.isNullOrBlank() && !author.isNullOrBlank()) {
                        val avatar =
                            renderer["authorThumbnail"]
                                ?.jsonObject
                                ?.get("thumbnails")
                                ?.jsonArray
                                ?.lastOrNull()
                                ?.jsonObject
                                ?.get("url")
                                ?.jsonPrimitive
                                ?.contentOrNull
                        out.add(
                            VeloceComment(
                                id = renderer["commentId"]?.jsonPrimitive?.contentOrNull ?: "${author}_${text.hashCode()}",
                                author = author,
                                authorAvatar = avatar,
                                text = text,
                                publishedTime = extractRunOrSimpleText(renderer["publishedTimeText"]).orEmpty(),
                                likeCount = extractRunOrSimpleText(renderer["voteCount"]).orEmpty(),
                            ),
                        )
                    }
                }
                for (value in element.values) {
                    collectComments(value, out)
                }
            }
            is JsonArray -> {
                for (item in element) {
                    collectComments(item, out)
                }
            }
            else -> Unit
        }
    }

    private fun extractRunOrSimpleText(element: JsonElement?): String? {
        val obj = element as? JsonObject ?: return null
        obj["simpleText"]?.jsonPrimitive?.contentOrNull?.let { return it }
        obj["runs"]?.jsonArray?.let { runs ->
            val joined = runs.mapNotNull { it.jsonObject["text"]?.jsonPrimitive?.contentOrNull }.joinToString("")
            if (joined.isNotBlank()) return joined
        }
        return obj["content"]?.jsonPrimitive?.contentOrNull
    }
}
