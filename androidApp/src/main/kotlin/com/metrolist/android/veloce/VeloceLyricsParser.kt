package com.metrolist.android.veloce

import com.metrolist.shared.api.lyrics.LyricsUtils
import com.metrolist.shared.model.LyricsEntry
import com.metrolist.shared.model.MlxDocument
import com.metrolist.shared.model.WordTimestamp
import kotlin.math.roundToLong

data class VeloceLyricWord(
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val hasTrailingSpace: Boolean = true,
)

data class VeloceLyricLine(
    val startMs: Long?,
    val text: String,
    val endMs: Long? = null,
    val words: List<VeloceLyricWord> = emptyList(),
    val hasExactWordTiming: Boolean = false,
)

data class VeloceLyricsData(
    val lines: List<VeloceLyricLine>,
    val isSynced: Boolean,
    val hasExactWordTiming: Boolean = false,
    val isVideoRetimed: Boolean = false,
    val mlxDocument: MlxDocument? = null,
)

object VeloceLyricsParser {
    private const val MIN_WORD_ANIM_DURATION_MS = 120L
    private const val MIN_SYNTH_WORD_DURATION_MS = 175L
    private val inlineWordTagRegex = Regex("""<\d{1,2}:\d{2}(?:[.:]\d{1,3})?>""")
    private val multiSpaceRegex = Regex("""\s{2,}""")
    private val vowelRegex = Regex("""[aeiouyAEIOUYöüıİÖÜáéíóúàèìòùâêîôûäëïöü]""")
    private val nonAlphaNumRegex = Regex("""[^\p{L}\p{N}\s]""")

    // Strips credit / metadata junk lines commonly embedded in KuGou, NetEase, LRCLIB & community LRC files
    private val creditLineRegex =
        Regex(
            pattern =
                """^\s*(?:""" +
                    """(?:lyrics?|words?|written|produced|composed|arranged|mixed|mastered|music|vocals?|performed|sung|recorded|engineered|beats?|prod\.?|guitar|bass|drums|piano|synth|strings|chorus|background\s+vocals|synced|lrc|provided|copyright|source|title|artist|album|composer|lyricist|arranger|producer|mixer|recording|vocalist|performer)""" +
                    """(?:\s*(?:by|&|and|\/|,|\+))*\s*(?:[:：\-]|by\b)""" +
                    """|(?:söz|müzik|söz\s*[&\-/]\s*müzik|beste|düzenleme|aranje|aranjör|yapım|yapımcı|vokal|okuyan|kayıt|miks|mastering)\s*[:：\-]""" +
                    """|(?:作词|作曲|编曲|制作人?|演唱|歌手|词|曲|混音|母带|录音|监制|发行|出品|统筹|和声|吉他|贝斯|鼓|键盘|弦乐|企划|文案|封面|鸣谢|版权|翻译)\s*[:：\-]?""" +
                    """|(?:musixmatch|lyricfind|lrclib|qq音乐|网易云音乐|酷狗音乐|腾讯音乐)""" +
                    """)""",
            option = RegexOption.IGNORE_CASE,
        )

    private val lrcMetaTagRegex = Regex("""^\s*\[(?:ti|ar|al|by|offset|re|ve|length|au|lr):.*]\s*$""", RegexOption.IGNORE_CASE)

    fun parse(
        raw: String,
        songTitle: String? = null,
        artistName: String? = null,
    ): VeloceLyricsData {
        if (raw.isBlank()) return VeloceLyricsData(emptyList(), isSynced = false)

        val mlxDoc = runCatching { LyricsUtils.parseMlxDocument(raw) }.getOrNull()
        val entries =
            mlxDoc?.lines?.takeIf { it.isNotEmpty() }
                ?: runCatching { LyricsUtils.parseLyrics(raw) }.getOrDefault(emptyList())

        if (entries.isNotEmpty()) {
            return fromEntries(
                entries = entries,
                mlxDocument = mlxDoc,
                isVideoRetimed = false,
                songTitle = songTitle,
                artistName = artistName,
            )
        }

        // Fallback plain-text parser
        val plainLines =
            raw
                .replace("\r\n", "\n")
                .split('\n')
                .map { it.replace(inlineWordTagRegex, "").replace(multiSpaceRegex, " ").trim() }
                .filter { it.isNotEmpty() && !it.startsWith("[") && !lrcMetaTagRegex.matches(it) }
        val sanitized = sanitizePlainLines(plainLines, songTitle, artistName)
        return VeloceLyricsData(
            lines = sanitized.map { VeloceLyricLine(startMs = null, text = it) },
            isSynced = false,
        )
    }

    fun fromMlxDocument(
        doc: MlxDocument,
        isVideoRetimed: Boolean = false,
        songTitle: String? = null,
        artistName: String? = null,
    ): VeloceLyricsData =
        fromEntries(
            entries = doc.lines,
            mlxDocument = doc,
            isVideoRetimed = isVideoRetimed,
            songTitle = songTitle,
            artistName = artistName,
        )

    private fun normalizeForMatch(s: String): String =
        nonAlphaNumRegex
            .replace(s.lowercase(), " ")
            .replace(multiSpaceRegex, " ")
            .trim()

    private fun isTitleOrArtistHeaderLine(
        text: String,
        songTitle: String?,
        artistName: String?,
    ): Boolean {
        val normLine = normalizeForMatch(text)
        if (normLine.isEmpty()) return true
        val normTitle = songTitle?.let(::normalizeForMatch).orEmpty()
        val normArtist = artistName?.let(::normalizeForMatch).orEmpty()
        val primaryArtist =
            artistName
                ?.split(',', '&', '×', '/')
                ?.firstOrNull()
                ?.let(::normalizeForMatch)
                .orEmpty()

        // Match "Title - Artist", "Artist - Title", "Title — Artist", "Title (feat. ...)" etc.
        if (normTitle.isNotEmpty()) {
            if (normLine == normTitle) return true
            if (normArtist.isNotEmpty() && (normLine == "$normTitle $normArtist" || normLine == "$normArtist $normTitle")) {
                return true
            }
            if (primaryArtist.isNotEmpty() && (normLine == "$normTitle $primaryArtist" || normLine == "$primaryArtist $normTitle")) {
                return true
            }
            if (text.contains(" - ") || text.contains(" – ") || text.contains(" — ")) {
                val parts = text.split(" - ", " – ", " — ").map(::normalizeForMatch).filter { it.isNotEmpty() }
                if (parts.size == 2) {
                    val hasTitle = parts.any { it == normTitle || normTitle.startsWith(it) || it.startsWith(normTitle) }
                    val hasArtist =
                        (normArtist.isNotEmpty() && parts.any { it == normArtist || normArtist.contains(it) || it.contains(normArtist) }) ||
                            (primaryArtist.isNotEmpty() && parts.any { it == primaryArtist || primaryArtist.contains(it) || it.contains(primaryArtist) })
                    if (hasTitle && hasArtist) return true
                }
            }
        }
        if (normArtist.isNotEmpty() && normLine == normArtist) return true
        if (primaryArtist.isNotEmpty() && normLine == primaryArtist) return true
        return false
    }

    private fun isMetadataOrCreditLine(
        text: String,
        indexFromStart: Int,
        totalLines: Int,
        songTitle: String?,
        artistName: String?,
    ): Boolean {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return true
        if (lrcMetaTagRegex.matches(trimmed)) return true
        // Explicit credit tags anywhere near the start (first 8 lines) or tail (last 3 lines)
        val nearEdge = indexFromStart < 8 || indexFromStart >= totalLines - 3
        if (creditLineRegex.containsMatchIn(trimmed) && (nearEdge || trimmed.length <= 72)) {
            return true
        }
        // Title/Artist header lines only within the intro block (first 5 lines)
        if (indexFromStart < 5 && isTitleOrArtistHeaderLine(trimmed, songTitle, artistName)) {
            return true
        }
        return false
    }

    private fun sanitizePlainLines(
        lines: List<String>,
        songTitle: String?,
        artistName: String?,
    ): List<String> {
        if (lines.size <= 2) return lines
        val cleaned =
            lines.filterIndexed { idx, line ->
                !isMetadataOrCreditLine(line, idx, lines.size, songTitle, artistName)
            }
        return cleaned.ifEmpty { lines }
    }

    private fun fromEntries(
        entries: List<LyricsEntry>,
        mlxDocument: MlxDocument?,
        isVideoRetimed: Boolean,
        songTitle: String?,
        artistName: String?,
    ): VeloceLyricsData {
        val rawVisible = entries.filter { !it.isBackground && it.text.isNotBlank() }
        val hasSynced = rawVisible.any { it.time > 0L || (it.endTime != null && it.endTime!! > 0L) || !it.words.isNullOrEmpty() }
        val rawSorted = if (hasSynced) rawVisible.sortedBy { it.time } else rawVisible

        // Strip intro/outro title & credit lines while preserving real lyrics (guard against stripping an entire tiny track)
        val filtered =
            if (rawSorted.size > 3) {
                rawSorted.filterIndexed { idx, entry ->
                    val cleanedText =
                        entry.text
                            .replace(inlineWordTagRegex, "")
                            .replace(multiSpaceRegex, " ")
                            .trim()
                    !isMetadataOrCreditLine(cleanedText, idx, rawSorted.size, songTitle, artistName)
                }.ifEmpty { rawSorted }
            } else {
                rawSorted
            }

        // Always keep a clean MlxDocument even for LRC sources so MusicVideoLyricsRetimer can retime ALL synced lyrics!
        val effectiveDoc =
            if (mlxDocument != null) {
                mlxDocument.copy(lines = filtered)
            } else if (hasSynced) {
                MlxDocument(lines = filtered)
            } else {
                null
            }

        var anyExactWord = false
        val built =
            filtered.mapIndexed { idx, entry ->
                val cleanText =
                    entry.text
                        .replace(inlineWordTagRegex, "")
                        .replace(multiSpaceRegex, " ")
                        .trim()
                val startMs = if (hasSynced) entry.time.coerceAtLeast(0L) else null
                val nextStartMs = filtered.getOrNull(idx + 1)?.time?.takeIf { hasSynced && it > (startMs ?: 0L) }
                val explicitEndMs = entry.endTime?.takeIf { startMs != null && it > startMs }
                val naturalVocalSpanMs = (cleanText.length.coerceIn(8, 72) * 82L).coerceIn(1_800L, 4_800L)
                val endMs =
                    if (startMs == null) {
                        null
                    } else {
                        explicitEndMs
                            ?: nextStartMs?.let { next ->
                                val gap = next - startMs
                                if (gap <= 5_200L) next else startMs + naturalVocalSpanMs
                            }
                            ?: (startMs + naturalVocalSpanMs)
                    }

                val exactWords = buildExactWords(entry.words, startMs, endMs)
                val finalWords =
                    when {
                        exactWords.isNotEmpty() -> {
                            anyExactWord = true
                            exactWords
                        }
                        startMs != null && endMs != null && endMs > startMs -> {
                            synthesizeWordTimings(cleanText, startMs, endMs)
                        }
                        else -> emptyList()
                    }
                VeloceLyricLine(
                    startMs = startMs,
                    endMs = endMs,
                    text = cleanText,
                    words = finalWords,
                    hasExactWordTiming = exactWords.isNotEmpty(),
                )
            }

        return VeloceLyricsData(
            lines = built,
            isSynced = hasSynced,
            hasExactWordTiming = anyExactWord,
            isVideoRetimed = isVideoRetimed,
            mlxDocument = effectiveDoc,
        )
    }

    /**
     * Converts provider word/syllable timestamps (BetterLyrics TTML, Paxsenix, Lyprio, KuGou, SimpMusic)
     * into cohesive display words so syllables never wrap mid-word, while preserving exact start/end timings
     * and enforcing a calm minimum duration floor so short syllables never flicker.
     */
    private fun buildExactWords(
        rawWords: List<WordTimestamp>?,
        lineStartMs: Long?,
        lineEndMs: Long?,
    ): List<VeloceLyricWord> {
        if (rawWords.isNullOrEmpty()) return emptyList()
        val main = rawWords.filter { !it.isBackground && !it.isLineTimed && it.text.isNotBlank() }
        if (main.size < 2) return emptyList()

        val out = ArrayList<VeloceLyricWord>(main.size)
        val mergedText = StringBuilder()
        var groupStartMs = -1L
        var groupEndMs = -1L

        fun flushGroup(hasTrailingSpace: Boolean) {
            val text = mergedText.toString().trim()
            if (text.isNotEmpty() && groupStartMs >= 0L) {
                val safeEnd =
                    when {
                        groupEndMs >= groupStartMs + MIN_WORD_ANIM_DURATION_MS -> groupEndMs
                        lineEndMs != null && lineEndMs > groupStartMs + MIN_WORD_ANIM_DURATION_MS ->
                            minOf(lineEndMs, groupStartMs + 340L)
                        else -> groupStartMs + 300L
                    }
                out.add(
                    VeloceLyricWord(
                        text = text,
                        startMs = groupStartMs,
                        endMs = safeEnd,
                        hasTrailingSpace = hasTrailingSpace,
                    ),
                )
            }
            mergedText.clear()
            groupStartMs = -1L
            groupEndMs = -1L
        }

        for (i in main.indices) {
            val w = main[i]
            val wStart = (w.startTime * 1000.0).roundToLong().coerceAtLeast(lineStartMs ?: 0L)
            val wEnd = (w.endTime * 1000.0).roundToLong()
            if (groupStartMs < 0L) {
                groupStartMs = wStart
            }
            mergedText.append(w.text)
            if (wEnd > groupEndMs) {
                groupEndMs = wEnd
            }
            val isWordBoundary = w.hasTrailingSpace || w.text.endsWith(' ') || i == main.lastIndex
            if (isWordBoundary) {
                flushGroup(hasTrailingSpace = i != main.lastIndex)
            }
        }
        flushGroup(hasTrailingSpace = false)

        if (out.size < 2) return emptyList()

        // Smooth out inverted/zero end times without cutting valid overlapping vocals
        for (i in 0 until out.lastIndex) {
            val cur = out[i]
            val next = out[i + 1]
            if (cur.endMs < cur.startMs + MIN_WORD_ANIM_DURATION_MS) {
                val clampedEnd = next.startMs.coerceAtLeast(cur.startMs + MIN_WORD_ANIM_DURATION_MS)
                out[i] = cur.copy(endMs = clampedEnd)
            }
        }
        return out
    }

    /**
     * Smooth, natural-tempo word timing synthesizer for line-synced LRC:
     * ensures even pacing with calm minimum durations so short words never snap or race ahead.
     */
    private fun synthesizeWordTimings(
        lineText: String,
        startMs: Long,
        endMs: Long,
    ): List<VeloceLyricWord> {
        val tokens = lineText.split(' ').filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return emptyList()
        val totalSpan = (endMs - startMs).coerceAtLeast(450L)
        // Smooth 92% vocal window so the last word finishes right as the vocal cadence lands
        val activeSpan = (totalSpan * 0.92f).roundToLong().coerceAtLeast(380L)

        val weights =
            tokens.mapIndexed { idx, token ->
                val vowelCount = vowelRegex.findAll(token).count().coerceAtLeast(1)
                val baseWeight = (token.length * 0.45f) + (vowelCount * 1.10f) + 1.35f
                val pauseBonus =
                    when {
                        idx == tokens.lastIndex -> 0.45f
                        token.endsWith(",") || token.endsWith(";") -> 0.90f
                        token.endsWith(".") || token.endsWith("!") || token.endsWith("?") -> 1.25f
                        else -> 0f
                    }
                baseWeight + pauseBonus
            }
        val totalWeight = weights.sum().coerceAtLeast(1f)

        val result = ArrayList<VeloceLyricWord>(tokens.size)
        var cursorMs = startMs
        tokens.forEachIndexed { idx, token ->
            val fraction = weights[idx] / totalWeight
            val rawDur = (activeSpan * fraction).roundToLong()
            val wordDuration = rawDur.coerceAtLeast(MIN_SYNTH_WORD_DURATION_MS)
            val wordEnd =
                if (idx == tokens.lastIndex) {
                    (startMs + activeSpan).coerceAtLeast(cursorMs + MIN_SYNTH_WORD_DURATION_MS)
                } else {
                    (cursorMs + wordDuration).coerceAtMost(endMs)
                }
            result.add(
                VeloceLyricWord(
                    text = token,
                    startMs = cursorMs,
                    endMs = wordEnd.coerceAtLeast(cursorMs + MIN_WORD_ANIM_DURATION_MS),
                    hasTrailingSpace = idx != tokens.lastIndex,
                ),
            )
            cursorMs = wordEnd
        }
        return result
    }

    fun activeLineIndex(
        lines: List<VeloceLyricLine>,
        positionMs: Long,
    ): Int {
        if (lines.isEmpty()) return -1
        var active = -1
        for (i in lines.indices) {
            val start = lines[i].startMs ?: continue
            if (start <= positionMs + 40L) {
                active = i
            } else {
                break
            }
        }
        return active
    }
}
