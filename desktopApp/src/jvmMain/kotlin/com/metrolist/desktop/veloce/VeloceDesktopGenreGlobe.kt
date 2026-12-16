/*
 * Veloce Music (GPL-3.0) — Built on Metrolist (MetrolistGroup/Metrolist)
 */

@file:OptIn(ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.metrolist.desktop.veloce

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import com.metrolist.desktop.state.playback.PlayerState
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.add_to_queue
import com.metrolist.shared.generated.resources.liked_songs
import com.metrolist.shared.generated.resources.play_next
import com.metrolist.shared.generated.resources.start_radio
import com.metrolist.shared.generated.resources.veloce_genre_custom_discovered
import com.metrolist.shared.generated.resources.veloce_genre_explore_songs
import com.metrolist.shared.generated.resources.veloce_genre_random_listen
import com.metrolist.shared.generated.resources.veloce_genre_related
import com.metrolist.shared.generated.resources.veloce_genre_search_hint
import com.metrolist.shared.generated.resources.veloce_genre_songs_loading
import com.metrolist.shared.generated.resources.veloce_genre_start_radio
import com.metrolist.shared.generated.resources.veloce_genre_style_galaxy
import com.metrolist.shared.generated.resources.veloce_genre_style_world
import com.metrolist.shared.generated.resources.veloce_genre_subgenres
import com.metrolist.shared.generated.resources.veloce_genre_theme_tip
import com.metrolist.shared.generated.resources.veloce_globe_blend_confirm
import com.metrolist.shared.generated.resources.veloce_globe_blend_loading
import com.metrolist.shared.generated.resources.veloce_globe_blend_pick_title
import com.metrolist.shared.generated.resources.veloce_globe_blend_playing
import com.metrolist.shared.generated.resources.veloce_globe_blend_playing_multi
import com.metrolist.shared.generated.resources.veloce_globe_blend_short
import com.metrolist.shared.generated.resources.veloce_globe_genre_count
import com.metrolist.shared.generated.resources.veloce_globe_search_no_results
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.SearchFilter
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.model.isNonMusicalVideo
import com.metrolist.shared.model.isVideoSong
import com.metrolist.shared.playback.QualityGuard
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.VeloceGenreGlobeStyle
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.skia.FontMgr
import org.jetbrains.skia.FontStyle
import org.jetbrains.skia.ImageFilter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt
import org.jetbrains.skia.Font as SkiaFont
import org.jetbrains.skia.Paint as SkiaPaint

private data class ProjectedGenreNode(
    val node: GenreNode,
    val x: Float,
    val y: Float,
    val z: Float,
    val color: Color,
)

private data class HitParcel(
    val node: GenreNode,
    val poly: List<Offset>,
)

private data class HitLandmass(
    val land: WorldLandmass,
    val poly: List<Offset>,
)

private data class Vec3(
    val x: Float,
    val y: Float,
    val z: Float,
)

/**
 * Clips a 3D unit-sphere polygon against the front hemisphere horizon (z >= 0)
 * and inserts great-circle horizon rim arc points when edges cross behind the sphere,
 * preventing back-face continents from bleeding across the front disc.
 */
private fun clipSpherePolygonFrontHemisphere(verts: List<Vec3>): List<Vec3> {
    if (verts.size < 3) return emptyList()
    val firstFront = verts.indexOfFirst { it.z >= 0f }
    if (firstFront < 0) return emptyList()
    if (verts.all { it.z >= 0f }) return verts

    fun horizonPoint(
        p1: Vec3,
        p2: Vec3,
    ): Vec3 {
        val denom = p1.z - p2.z
        val t = if (abs(denom) < 1e-6f) 0f else (p1.z / denom).coerceIn(0f, 1f)
        val ix = p1.x + (p2.x - p1.x) * t
        val iy = p1.y + (p2.y - p1.y) * t
        val len = hypot(ix, iy).coerceAtLeast(1e-5f)
        return Vec3(ix / len, iy / len, 0f)
    }

    fun appendHorizonArc(
        out: MutableList<Vec3>,
        from: Vec3,
        to: Vec3,
    ) {
        val a1 = atan2(from.y, from.x)
        val a2 = atan2(to.y, to.x)
        var delta = (a2 - a1) % (2f * PI.toFloat())
        if (delta > PI.toFloat()) delta -= 2f * PI.toFloat()
        if (delta < -PI.toFloat()) delta += 2f * PI.toFloat()
        val steps = (abs(delta) / 0.11f).toInt().coerceIn(0, 28)
        for (s in 1..steps) {
            val a = a1 + delta * (s.toFloat() / (steps + 1))
            out.add(Vec3(cos(a), sin(a), 0f))
        }
    }

    val ordered = List(verts.size) { i -> verts[(firstFront + i) % verts.size] }
    val out = ArrayList<Vec3>(ordered.size + 12)
    var prev = ordered[0]
    var prevIn = true
    var lastExit: Vec3? = null
    out.add(prev)

    for (i in 1..ordered.size) {
        val curr = ordered[i % ordered.size]
        val currIn = curr.z >= 0f
        if (currIn) {
            if (!prevIn) {
                val enterPt = horizonPoint(prev, curr)
                lastExit?.let { exitPt -> appendHorizonArc(out, exitPt, enterPt) }
                out.add(enterPt)
                lastExit = null
            }
            if (i < ordered.size) out.add(curr)
        } else if (prevIn) {
            val exitPt = horizonPoint(prev, curr)
            out.add(exitPt)
            lastExit = exitPt
        }
        prev = curr
        prevIn = currIn
    }
    return out
}

private fun pointInGeoPolygon(
    lon: Float,
    lat: Float,
    coastline: List<Pair<Float, Float>>,
): Boolean {
    if (coastline.size < 3) return true
    var inside = false
    var j = coastline.lastIndex
    for (i in coastline.indices) {
        val (yi, xi) = coastline[i]
        val (yj, xj) = coastline[j]
        val intersect = ((yi > lat) != (yj > lat)) &&
            (lon < (xj - xi) * (lat - yi) / ((yj - yi).let { if (abs(it) < 1e-6f) 1e-6f else it }) + xi)
        if (intersect) inside = !inside
        j = i
    }
    return inside
}

/**
 * Gently relaxes dense genre coordinates inside each landmass so dots and Voronoi parcels
 * do not pile on top of each other while staying strictly inside the coastline.
 */
private fun relaxGenreCoordinates(nodes: List<GenreNode>): List<GenreNode> {
    val landById = WorldLandmasses.associateBy { it.id }
    val mutable = nodes.toMutableList()
    val grouped = nodes.indices.groupBy { nodes[it].regionId }
    for ((regionId, indices) in grouped) {
        if (indices.size < 2) continue
        val land = landById[regionId] ?: continue
        val lats = land.coastline.map { it.first }
        val lons = land.coastline.map { it.second }
        val spanLat = (lats.maxOrNull()!! - lats.minOrNull()!!).coerceAtLeast(6f)
        val spanLon = (lons.maxOrNull()!! - lons.minOrNull()!!).coerceAtLeast(6f)
        val areaScale = sqrt((spanLat * spanLon) / indices.size.toFloat())
        val minDist = (areaScale * 0.74f).coerceIn(2.6f, 11.5f)
        repeat(14) {
            for (idxA in indices) {
                val a = mutable[idxA]
                var dLat = 0f
                var dLon = 0f
                for (idxB in indices) {
                    if (idxA == idxB) continue
                    val b = mutable[idxB]
                    val diffLat = a.latDeg - b.latDeg
                    val diffLon = a.lonDeg - b.lonDeg
                    val dist = hypot(diffLat, diffLon)
                    if (dist < minDist) {
                        val angle = if (dist < 1e-3f) (idxA * 1.7f) else 0f
                        val ux = if (dist < 1e-3f) cos(angle) else diffLon / dist
                        val uy = if (dist < 1e-3f) sin(angle) else diffLat / dist
                        val push = (minDist - dist) * 0.28f
                        dLon += ux * push
                        dLat += uy * push
                    }
                }
                if (abs(dLat) > 1e-4f || abs(dLon) > 1e-4f) {
                    val nextLat = a.latDeg + dLat.coerceIn(-2.2f, 2.2f)
                    val nextLon = a.lonDeg + dLon.coerceIn(-2.2f, 2.2f)
                    if (pointInGeoPolygon(nextLon, nextLat, land.coastline)) {
                        mutable[idxA] = a.copy(latDeg = nextLat, lonDeg = nextLon)
                    } else if (pointInGeoPolygon(a.lonDeg, nextLat, land.coastline)) {
                        mutable[idxA] = a.copy(latDeg = nextLat)
                    } else if (pointInGeoPolygon(nextLon, a.latDeg, land.coastline)) {
                        mutable[idxA] = a.copy(lonDeg = nextLon)
                    }
                }
            }
        }
    }
    return mutable
}

/**
 * Clips a convex polygon against a popularity-weighted power-Voronoi half-plane between site [a] and [b].
 * More popular genres (larger [weightA]) claim proportionally larger geographic territory inside a landmass.
 */
private fun clipPolygonHalfPlane(
    poly: List<Offset>,
    a: Offset,
    b: Offset,
    weightA: Float,
    weightB: Float,
): List<Offset> {
    if (poly.size < 3) return emptyList()
    val dx = b.x - a.x
    val dy = b.y - a.y
    val distSq = dx * dx + dy * dy
    if (distSq < 1e-4f) return poly
    val bias = (((weightA - weightB) / (weightA + weightB).coerceAtLeast(0.1f)) * 0.16f).coerceIn(-0.18f, 0.18f)
    val mx = (a.x + b.x) * 0.5f + dx * bias
    val my = (a.y + b.y) * 0.5f + dy * bias
    val c = mx * dx + my * dy

    fun isInside(p: Offset): Boolean = (p.x * dx + p.y * dy) <= c

    fun intersect(
        p1: Offset,
        p2: Offset,
    ): Offset {
        val d1 = p1.x * dx + p1.y * dy - c
        val d2 = p2.x * dx + p2.y * dy - c
        val denom = d1 - d2
        if (abs(denom) < 1e-5f) return p1
        val t = (d1 / denom).coerceIn(0f, 1f)
        return Offset(p1.x + (p2.x - p1.x) * t, p1.y + (p2.y - p1.y) * t)
    }

    val out = ArrayList<Offset>(poly.size + 2)
    var prev = poly.last()
    var prevIn = isInside(prev)
    for (curr in poly) {
        val currIn = isInside(curr)
        if (currIn) {
            if (!prevIn) out.add(intersect(prev, curr))
            out.add(curr)
        } else if (prevIn) {
            out.add(intersect(prev, curr))
        }
        prev = curr
        prevIn = currIn
    }
    return out
}

/**
 * Computes the area-weighted centroid of a polygon, falling back to vertex average
 * or nearest interior midpoint if the polygon is concave.
 */
private fun polygonVisualCenter(poly: List<Offset>): Offset {
    if (poly.isEmpty()) return Offset.Zero
    if (poly.size < 3) {
        return Offset(poly.map { it.x }.average().toFloat(), poly.map { it.y }.average().toFloat())
    }
    var area2 = 0f
    var cx = 0f
    var cy = 0f
    for (i in poly.indices) {
        val p0 = poly[i]
        val p1 = poly[(i + 1) % poly.size]
        val cross = p0.x * p1.y - p1.x * p0.y
        area2 += cross
        cx += (p0.x + p1.x) * cross
        cy += (p0.y + p1.y) * cross
    }
    val candidate =
        if (abs(area2) > 1e-3f) {
            Offset(cx / (3f * area2), cy / (3f * area2))
        } else {
            Offset(poly.map { it.x }.average().toFloat(), poly.map { it.y }.average().toFloat())
        }
    if (pointInPolygon(candidate, poly)) return candidate
    val avg = Offset(poly.map { it.x }.average().toFloat(), poly.map { it.y }.average().toFloat())
    if (pointInPolygon(avg, poly)) return avg
    val opp = poly[poly.size / 2]
    return Offset((poly[0].x + opp.x) * 0.5f, (poly[0].y + opp.y) * 0.5f)
}

@Composable
fun VeloceDesktopGenreGlobeScreen(modifier: Modifier = Modifier) {
    val themeState = LocalVeloceThemeState.current
    val currentSong = PlayerState.currentTrack
    val scope = rememberCoroutineScope()
    val isTurkish = remember(Settings.shared.appLanguage) { Locale.getDefault().language.equals("tr", ignoreCase = true) }

    var globeStyle by remember { mutableStateOf(Settings.shared.veloceGenreGlobeStyle) }
    var tipDismissed by remember { mutableStateOf(Settings.shared.veloceGenreTipDismissed) }
    var searchText by remember { mutableStateOf("") }
    val customGenres = remember { mutableStateListOf<GenreNode>() }
    val relaxedCoreGenres = remember { relaxGenreCoordinates(CoreGenres) }
    val allGenres = remember(customGenres.size) { relaxedCoreGenres + customGenres }

    // Camera state (starts centered near Europe / Mediterranean / Atlantic)
    var yaw by remember { mutableFloatStateOf(-0.30f) }
    var pitch by remember { mutableFloatStateOf(0.45f) }
    var zoom by remember { mutableFloatStateOf(1.12f) }

    var selectedNode by remember { mutableStateOf<GenreNode?>(null) }
    var selectedLandId by remember { mutableStateOf<String?>(null) }
    var genreSongs by remember { mutableStateOf<List<SongItem>>(emptyList()) }
    var loadingSongs by remember { mutableStateOf(false) }
    var showSongsDrawer by remember { mutableStateOf(false) }
    var customNotice by remember { mutableStateOf(false) }
    var showBlendPicker by remember { mutableStateOf(false) }
    var blendingInProgress by remember { mutableStateOf(false) }
    var randomPickingInProgress by remember { mutableStateOf(false) }
    var statusBannerMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(statusBannerMessage) {
        if (statusBannerMessage != null) {
            delay(3200L)
            statusBannerMessage = null
        }
    }

    val focusAnim = remember { Animatable(0f) }

    // Reusable Skia resources for high-FPS native label rendering
    val labelTypeface =
        remember {
            FontMgr.default.matchFamilyStyle(null, FontStyle.BOLD)
                ?: FontMgr.default.matchFamilyStyle("Sans", FontStyle.BOLD)
        }
    val labelShadowFilter = remember { ImageFilter.makeDropShadow(0f, 2f, 3f, 3f, Color.Black.toArgb()) }
    val labelFont = remember(labelTypeface) { SkiaFont(labelTypeface, 14f) }
    val labelPaint =
        remember(labelShadowFilter) {
            SkiaPaint().apply {
                isAntiAlias = true
                imageFilter = labelShadowFilter
            }
        }
    DisposableEffect(Unit) {
        onDispose {
            labelFont.close()
            labelPaint.close()
            labelShadowFilter.close()
            labelTypeface?.close()
        }
    }

    fun regionColor(regionId: String): Color =
        WorldLandmasses.firstOrNull { it.id == regionId }?.color ?: themeState.accentColor

    fun focusNode(
        node: GenreNode,
        targetZoom: Float =
            when {
                globeStyle == VeloceGenreGlobeStyle.GALAXY ->
                    when (node.tier) {
                        0 -> 1.55f
                        1 -> 2.35f
                        else -> 3.4f
                    }
                node.tier == 0 -> 1.48f
                node.tier == 1 -> 2.55f
                else -> 4.65f
            },
    ) {
        selectedNode = node
        selectedLandId = node.regionId
        showSongsDrawer = false
        genreSongs = emptyList()
        customNotice = node.id.startsWith("custom_")

        val (latTarget, lonTarget) =
            if (globeStyle == VeloceGenreGlobeStyle.GALAXY) {
                galaxyCoordsForNode(node)
            } else {
                node.latDeg to node.lonDeg
            }

        val startYaw = yaw
        val startPitch = pitch
        val startZoom = zoom
        val targetYaw = -(lonTarget * PI.toFloat() / 180f)
        val targetPitch = (latTarget * PI.toFloat() / 180f).coerceIn(-1.25f, 1.25f)
        var dYaw = (targetYaw - startYaw) % (2f * PI.toFloat())
        if (dYaw > PI.toFloat()) dYaw -= 2f * PI.toFloat()
        if (dYaw < -PI.toFloat()) dYaw += 2f * PI.toFloat()

        scope.launch {
            focusAnim.snapTo(0f)
            focusAnim.animateTo(1f, tween(520)) {
                val t = value
                yaw = startYaw + dYaw * t
                pitch = startPitch + (targetPitch - startPitch) * t
                zoom = startZoom + (targetZoom - startZoom) * t
            }
        }
    }

    fun searchOrDiscoverGenre(raw: String) {
        val q = raw.trim()
        if (q.isEmpty()) return
        val match =
            allGenres.firstOrNull {
                it.nameEn.equals(q, ignoreCase = true) ||
                    it.nameTr.equals(q, ignoreCase = true)
            } ?: allGenres.firstOrNull {
                it.nameEn.contains(q, ignoreCase = true) ||
                    it.nameTr.contains(q, ignoreCase = true)
            }
        if (match != null) {
            searchText = ""
            focusNode(match)
        } else {
            val hash = abs(q.lowercase().hashCode())
            val hub = WorldLandmasses.first { it.id == "atlantis" }
            val dLat = ((hash % 11) - 5).toFloat()
            val dLon = (((hash / 17) % 13) - 6).toFloat()
            val custom =
                GenreNode(
                    id = "custom_${q.lowercase().replace(' ', '_')}",
                    nameEn = q.replaceFirstChar { it.uppercase() },
                    nameTr = q.replaceFirstChar { it.uppercase() },
                    regionId = hub.id,
                    parentId = "atlantis_hub",
                    relatedIds = emptyList(),
                    latDeg = (hub.centerLatDeg + dLat).coerceIn(18f, 32f),
                    lonDeg = (hub.centerLonDeg + dLon).coerceIn(-48f, -32f),
                    tier = 2,
                    popularityWeight = 0.9f,
                    descEn = "Discovered borderless genre in Atlantis.",
                    descTr = "Atlantis bölgesinde keşfedilmiş tür düğümü.",
                    playlistQuery = "$q essentials",
                )
            customGenres.add(custom)
            searchText = ""
            focusNode(custom, targetZoom = 4.2f)
        }
    }

    val autocompleteMatches =
        remember(searchText, allGenres.size, isTurkish) {
            val q = searchText.trim()
            if (q.isEmpty()) {
                emptyList()
            } else {
                val starts =
                    allGenres.filter {
                        it.nameEn.startsWith(q, ignoreCase = true) ||
                            it.nameTr.startsWith(q, ignoreCase = true)
                    }
                val contains =
                    allGenres.filter {
                        it !in starts &&
                            (
                                it.nameEn.contains(q, ignoreCase = true) ||
                                    it.nameTr.contains(q, ignoreCase = true)
                            )
                    }
                (starts + contains).take(7)
            }
        }

    suspend fun fetchAuthenticGenreSongs(node: GenreNode): List<SongItem> =
        withContext(Dispatchers.IO) {
            runCatching {
                val repo = GlobalYouTubeRepository.instance
                val featured = repo.searchFiltered(node.playlistQuery, SearchFilter.FEATURED_PLAYLIST).items.filterIsInstance<PlaylistItem>()
                val community =
                    if (featured.size < 2) {
                        repo.searchFiltered(node.playlistQuery, SearchFilter.COMMUNITY_PLAYLIST).items.filterIsInstance<PlaylistItem>()
                    } else {
                        emptyList()
                    }
                val playlists = (featured + community).distinctBy { it.id }.take(2)
                val fromPlaylists =
                    playlists.flatMap { pl ->
                        repo.getPlaylist(pl.id).values.flatten().filterIsInstance<SongItem>().take(20)
                    }
                val artistBackup =
                    if (fromPlaylists.size < 12 && node.iconicArtists.isNotEmpty()) {
                        node.iconicArtists.take(3).flatMap { artistName ->
                            repo.searchFiltered(artistName, SearchFilter.SONG).items.filterIsInstance<SongItem>().take(6)
                        }
                    } else {
                        emptyList()
                    }
                val nonMusicTitleHints =
                    listOf(
                        "[ps3]", "[ps4]", "[ps5]", "[pc]", "gameplay", "walkthrough",
                        "no damage", "hard mode", "boss fight", "full game", "let's play",
                        "speedrun", "trailer", "unboxing", "review",
                    )
                val combined =
                    (fromPlaylists + artistBackup)
                        .distinctBy { it.id }
                        .filterNot { song ->
                            song.isNonMusicalVideo ||
                                nonMusicTitleHints.any { hint -> song.title.contains(hint, ignoreCase = true) }
                        }.sortedBy { if (it.isVideoSong) 1 else 0 }
                QualityGuard.filterVerified(
                    songs = combined,
                    maxKeep = 25,
                    enforceDiscoveryFloor = true,
                )
            }.getOrDefault(emptyList())
        }

    val stars =
        remember {
            List(130) { i ->
                val x = ((i * 73 + 19) % 1000) / 1000f
                val y = ((i * 137 + 41) % 1000) / 1000f
                val r = 0.7f + ((i * 29) % 18) / 10f
                val a = 0.20f + ((i * 53) % 65) / 100f
                Triple(x, y, r to a)
            }
        }

    var latestProjected by remember { mutableStateOf<List<ProjectedGenreNode>>(emptyList()) }
    var latestParcels by remember { mutableStateOf<List<HitParcel>>(emptyList()) }
    var latestLandmasses by remember { mutableStateOf<List<HitLandmass>>(emptyList()) }

    val panelState =
        themeState.copy(
            glassOpacity = (themeState.glassOpacity + 0.22f).coerceIn(0.56f, 0.90f),
        )

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors =
                            if (globeStyle == VeloceGenreGlobeStyle.GALAXY) {
                                listOf(
                                    themeState.accentColor.copy(alpha = 0.08f),
                                    themeState.backgroundColor.copy(alpha = 0.44f),
                                    Color(0xAA03040A),
                                )
                            } else {
                                listOf(
                                    themeState.accentColor.copy(alpha = 0.06f),
                                    themeState.backgroundColor.copy(alpha = 0.36f),
                                    Color(0x9903060C),
                                )
                            },
                    ),
                ),
    ) {
        // Dedicated Top Controls Header (strictly separated from the 3D canvas so zooming never merges with controls)
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xD6060A11))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier =
                        Modifier
                            .weight(1f)
                            .height(44.dp)
                            .veloceSurface(shape = CircleShape, elevated = true, state = themeState)
                            .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(VeloceDesktopIcons.Search, contentDescription = null, tint = themeState.secondaryTextColor, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchText.isEmpty()) {
                            Text(
                                text = stringResource(Res.string.veloce_genre_search_hint),
                                color = themeState.secondaryTextColor,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium),
                            cursorBrush = SolidColor(themeState.accentColor),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { searchOrDiscoverGenre(searchText) }),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (searchText.isNotEmpty()) {
                        IconButton(onClick = { searchText = "" }, modifier = Modifier.size(26.dp)) {
                            Icon(VeloceDesktopIcons.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val chipColors =
                    FilterChipDefaults.filterChipColors(
                        containerColor = Color(0xCC0D121B),
                        labelColor = Color.White.copy(alpha = 0.88f),
                        selectedContainerColor = themeState.accentColor.copy(alpha = 0.30f),
                        selectedLabelColor = Color.White,
                    )
                FilterChip(
                    selected = globeStyle == VeloceGenreGlobeStyle.WORLD_ATLAS,
                    onClick = {
                        globeStyle = VeloceGenreGlobeStyle.WORLD_ATLAS
                        Settings.shared.veloceGenreGlobeStyle = VeloceGenreGlobeStyle.WORLD_ATLAS
                    },
                    colors = chipColors,
                    label = { Text(stringResource(Res.string.veloce_genre_style_world), fontSize = 12.sp) },
                )
                FilterChip(
                    selected = globeStyle == VeloceGenreGlobeStyle.GALAXY,
                    onClick = {
                        globeStyle = VeloceGenreGlobeStyle.GALAXY
                        Settings.shared.veloceGenreGlobeStyle = VeloceGenreGlobeStyle.GALAXY
                    },
                    colors = chipColors,
                    label = { Text(stringResource(Res.string.veloce_genre_style_galaxy), fontSize = 12.sp) },
                )
                Row(
                    modifier =
                        Modifier
                            .veloceSurface(shape = CircleShape, elevated = true, state = panelState)
                            .background(themeState.accentColor.copy(alpha = 0.22f))
                            .border(1.dp, themeState.accentColor.copy(alpha = 0.55f), CircleShape)
                            .clickable(enabled = !randomPickingInProgress) {
                                val pool = allGenres.filterNot { it.id == selectedNode?.id }.ifEmpty { allGenres }
                                val picked = pool.randomOrNull() ?: return@clickable
                                focusNode(picked)
                                randomPickingInProgress = true
                                loadingSongs = true
                                showSongsDrawer = true
                                scope.launch {
                                    val songs = fetchAuthenticGenreSongs(picked)
                                    genreSongs = songs
                                    loadingSongs = false
                                    randomPickingInProgress = false
                                    if (songs.isNotEmpty()) {
                                        PlayerState.playTrack(
                                            track = songs.first(),
                                            list = songs,
                                            shuffleModeEnabled = true,
                                            startIndex = 0,
                                        )
                                    }
                                }
                            }.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (randomPickingInProgress) {
                        CircularProgressIndicator(
                            color = themeState.accentColor,
                            strokeWidth = 1.8.dp,
                            modifier = Modifier.size(14.dp),
                        )
                    } else {
                        Icon(
                            imageVector = VeloceDesktopIcons.Shuffle,
                            contentDescription = null,
                            tint = themeState.accentColor,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                    Text(
                        text = stringResource(Res.string.veloce_genre_random_listen),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                Box(
                    modifier =
                        Modifier
                            .veloceSurface(shape = CircleShape, elevated = false, state = panelState)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = stringResource(Res.string.veloce_globe_genre_count, allGenres.size),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeState.accentColor,
                    )
                }
            }

            if (!tipDismissed) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .veloceSurface(shape = RoundedCornerShape(12.dp), elevated = false, state = panelState)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.veloce_genre_theme_tip),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            tipDismissed = true
                            Settings.shared.veloceGenreTipDismissed = true
                        },
                        modifier = Modifier.size(24.dp),
                    ) {
                        Icon(VeloceDesktopIcons.Close, contentDescription = null, tint = Color.White.copy(alpha = 0.72f), modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.08f)))

        // Strictly clipped 3D Globe Viewport — zooming up to 12x stays cleanly inside this frame
        BoxWithConstraints(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds(),
        ) {
            val isWideLayout = maxWidth >= 760.dp

            // 3D Interactive Canvas: Mouse-wheel + trackpad/touch zoom up to 12.0x + drag-to-orbit + Point-in-Polygon tap
            Canvas(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .onPointerEvent(PointerEventType.Scroll) { ev ->
                            val deltaY = ev.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                            if (deltaY != 0f) {
                                val factor = if (deltaY < 0f) 1.16f else (1f / 1.16f)
                                zoom = (zoom * factor).coerceIn(0.75f, 12.0f)
                            }
                        }.pointerInput(Unit) {
                            detectTransformGestures { _, pan, gestureZoom, _ ->
                                if (gestureZoom != 1f) {
                                    zoom = (zoom * gestureZoom).coerceIn(0.75f, 12.0f)
                                }
                                val sensitivity = 0.0046f / zoom.coerceAtLeast(0.75f)
                                yaw += pan.x * sensitivity
                                pitch = (pitch + pan.y * sensitivity).coerceIn(-1.35f, 1.35f)
                            }
                        }.pointerInput(allGenres.size, zoom, globeStyle) {
                            detectTapGestures { tap ->
                                if (globeStyle == VeloceGenreGlobeStyle.WORLD_ATLAS) {
                                    // 1. When zoomed into parcels, check Point-in-Polygon against visible Voronoi parcels first!
                                    val parcelHit =
                                        if (zoom >= 1.70f) {
                                            latestParcels.lastOrNull { pointInPolygon(tap, it.poly) }
                                        } else {
                                            null
                                        }
                                    if (parcelHit != null) {
                                        focusNode(parcelHit.node, targetZoom = zoom.coerceAtLeast(2.2f))
                                        return@detectTapGestures
                                    }

                                    // 2. At macro zoom (or outside parcel border), check Point-in-Polygon against entire landmass!
                                    val landHit = latestLandmasses.lastOrNull { pointInPolygon(tap, it.poly) }
                                    if (landHit != null) {
                                        selectedLandId = landHit.land.id
                                        val macroNode =
                                            allGenres.firstOrNull { it.regionId == landHit.land.id && it.tier == 0 }
                                                ?: allGenres.firstOrNull { it.regionId == landHit.land.id }
                                        if (macroNode != null) {
                                            focusNode(macroNode, targetZoom = zoom.coerceAtLeast(1.35f))
                                            return@detectTapGestures
                                        }
                                    }
                                }

                                // 3. Fallback / Galaxy mode: nearest visible node within generous hit radius
                                val hit =
                                    latestProjected
                                        .filter { it.z > 0.02f }
                                        .minByOrNull { hypot(it.x - tap.x, it.y - tap.y) }
                                if (hit != null && hypot(hit.x - tap.x, hit.y - tap.y) <= 44.dp.toPx()) {
                                    focusNode(hit.node, targetZoom = zoom.coerceAtLeast(2.2f))
                                } else {
                                    selectedNode = null
                                    selectedLandId = null
                                    showSongsDrawer = false
                                }
                            }
                        },
            ) {
                val w = size.width
                val h = size.height
                val cx =
                    if (isWideLayout && selectedNode != null) {
                        w * 0.36f
                    } else {
                        w / 2f
                    }
                val cy = h * 0.50f
                val radius = (minOf(w, h) * (if (isWideLayout) 0.44f else 0.41f)) * zoom

                stars.forEach { (sx, sy, meta) ->
                    drawCircle(
                        color = Color.White.copy(alpha = meta.second),
                        radius = meta.first.dp.toPx(),
                        center = Offset(sx * w, sy * h),
                    )
                }

                fun projectUnit3D(
                    latDeg: Float,
                    lonDeg: Float,
                ): Vec3 {
                    val lat = latDeg * PI.toFloat() / 180f
                    val lon = lonDeg * PI.toFloat() / 180f + yaw
                    val cosLat = cos(lat)
                    val x0 = cosLat * sin(lon)
                    val y0 = sin(lat)
                    val z0 = cosLat * cos(lon)
                    val cosP = cos(pitch)
                    val sinP = sin(pitch)
                    val y1 = y0 * cosP - z0 * sinP
                    val z1 = y0 * sinP + z0 * cosP
                    return Vec3(x0, y1, z1)
                }

                fun project(
                    latDeg: Float,
                    lonDeg: Float,
                    radialScale: Float = 1f,
                ): Triple<Float, Float, Float> {
                    val v = projectUnit3D(latDeg, lonDeg)
                    val r = radius * radialScale
                    return Triple(cx + v.x * r, cy - v.y * r, v.z)
                }

                val isGalaxy = globeStyle == VeloceGenreGlobeStyle.GALAXY
                val radialMul = if (isGalaxy) 1.08f else 1f
                val projected =
                    allGenres.map { g ->
                        val (gLat, gLon) = if (isGalaxy) galaxyCoordsForNode(g) else (g.latDeg to g.lonDeg)
                        val (px, py, pz) = project(gLat, gLon, radialScale = radialMul)
                        ProjectedGenreNode(g, px, py, pz, regionColor(g.regionId))
                    }

                val frameParcels = ArrayList<HitParcel>(allGenres.size)
                val frameLandmasses = ArrayList<HitLandmass>(WorldLandmasses.size)
                val parcelCenterById = HashMap<String, Offset>(allGenres.size)

                // LOD thresholds scaled up for 12x zoom
                val activeBorderTier =
                    when {
                        zoom < 1.70f -> 0
                        zoom < 3.60f -> 1
                        else -> 2
                    }

                if (!isGalaxy) {
                    // Ocean Sphere + Atmosphere
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors = listOf(themeState.accentColor.copy(alpha = 0.16f), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = radius * 1.28f,
                            ),
                        radius = radius * 1.28f,
                        center = Offset(cx, cy),
                    )
                    drawCircle(
                        brush =
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF0E345E), Color(0xFF071D38), Color(0xFF030D1B)),
                                center = Offset(cx - radius * 0.25f, cy - radius * 0.25f),
                                radius = radius * 1.15f,
                            ),
                        radius = radius,
                        center = Offset(cx, cy),
                    )

                    // Latitude/Longitude Graticule
                    for (lat in listOf(-60f, -30f, 0f, 30f, 60f)) {
                        val p = Path()
                        var started = false
                        for (lon in -180..180 step 10) {
                            val (px, py, pz) = project(lat, lon.toFloat())
                            if (pz > 0f) {
                                if (!started) {
                                    p.moveTo(px, py)
                                    started = true
                                } else {
                                    p.lineTo(px, py)
                                }
                            } else {
                                started = false
                            }
                        }
                        drawPath(p, Color.White.copy(alpha = 0.06f), style = Stroke(width = 0.8.dp.toPx()))
                    }

                    // Real Geographic World Landmasses + 3D Horizon Clipping + Popularity-Weighted Voronoi Jigsaw Subdivisions
                    WorldLandmasses.forEach { land ->
                        val verts3d = land.coastline.map { (lat, lon) -> projectUnit3D(lat, lon) }
                        val clipped = clipSpherePolygonFrontHemisphere(verts3d)
                        if (clipped.size >= 3) {
                            val poly2d = clipped.map { Offset(cx + it.x * radius, cy - it.y * radius) }
                            frameLandmasses.add(HitLandmass(land, poly2d))
                            val landPath =
                                Path().apply {
                                    moveTo(poly2d[0].x, poly2d[0].y)
                                    for (i in 1 until poly2d.size) lineTo(poly2d[i].x, poly2d[i].y)
                                    close()
                                }
                            val isLandLit = selectedLandId == land.id && activeBorderTier == 0
                            drawPath(landPath, color = land.color.copy(alpha = if (isLandLit) 0.42f else 0.22f))

                            if (activeBorderTier >= 1) {
                                val sites =
                                    projected.filter { p ->
                                        p.node.regionId == land.id &&
                                            p.z > 0.02f &&
                                            p.node.tier <= activeBorderTier
                                    }
                                if (sites.size >= 2) {
                                    clipPath(landPath) {
                                        sites.forEachIndexed { i, site ->
                                            var cell = poly2d
                                            sites.forEachIndexed { j, other ->
                                                if (i != j && cell.size >= 3) {
                                                    cell =
                                                        clipPolygonHalfPlane(
                                                            poly = cell,
                                                            a = Offset(site.x, site.y),
                                                            b = Offset(other.x, other.y),
                                                            weightA = site.node.popularityWeight,
                                                            weightB = other.node.popularityWeight,
                                                        )
                                                }
                                            }
                                            if (cell.size >= 3) {
                                                frameParcels.add(HitParcel(site.node, cell))
                                                parcelCenterById[site.node.id] = polygonVisualCenter(cell)
                                                val cellPath =
                                                    Path().apply {
                                                        moveTo(cell[0].x, cell[0].y)
                                                        for (k in 1 until cell.size) lineTo(cell[k].x, cell[k].y)
                                                        close()
                                                    }
                                                val isSel = selectedNode?.id == site.node.id
                                                val fillAlpha = if (isSel) 0.44f else (0.07f + (i % 3) * 0.04f)
                                                drawPath(cellPath, color = land.color.copy(alpha = fillAlpha))
                                                drawPath(
                                                    cellPath,
                                                    color = if (isSel) Color.White.copy(alpha = 0.95f) else Color.White.copy(alpha = 0.36f),
                                                    style = Stroke(width = (if (isSel) 2.2.dp else 0.9.dp).toPx()),
                                                )
                                            }
                                        }
                                    }
                                } else if (sites.size == 1) {
                                    frameParcels.add(HitParcel(sites[0].node, poly2d))
                                    parcelCenterById[sites[0].node.id] = polygonVisualCenter(poly2d)
                                }
                            }

                            drawPath(
                                landPath,
                                color = if (isLandLit) Color.White.copy(alpha = 0.92f) else land.color.copy(alpha = 0.80f),
                                style = Stroke(width = (if (isLandLit) 2.4.dp else 1.6.dp).toPx()),
                            )
                        }
                    }

                    // Ocean globe horizon rim
                    drawCircle(
                        color = themeState.accentColor.copy(alpha = 0.40f),
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.6.dp.toPx()),
                    )
                } else {
                    // DECOUPLED 3D GALAXY MODE: Evenly distributed open-space spiral galaxies
                    WorldLandmasses.forEach { land ->
                        val (gx, gy, gz) = project(land.galaxyLatDeg, land.galaxyLonDeg, radialScale = 1.08f)
                        if (gz > -0.2f) {
                            val vis = ((gz + 0.2f) / 1.2f).coerceIn(0.1f, 1f)
                            val galR = radius * 0.28f * land.popularityWeight * (0.65f + 0.35f * gz.coerceAtLeast(0f))
                            drawCircle(
                                brush =
                                    Brush.radialGradient(
                                        colors = listOf(land.color.copy(alpha = 0.38f * vis), land.color.copy(alpha = 0.08f * vis), Color.Transparent),
                                        center = Offset(gx, gy),
                                        radius = galR,
                                    ),
                                radius = galR,
                                center = Offset(gx, gy),
                            )
                            for (arm in 0..1) {
                                val armPath = Path()
                                val baseRot = arm * PI.toFloat() + (land.galaxyLonDeg * 0.05f)
                                for (tStep in 0..18) {
                                    val t = tStep / 18f
                                    val theta = baseRot + t * 3.4f
                                    val rArm = t * galR * 0.88f
                                    val ax = gx + cos(theta) * rArm
                                    val ay = gy + sin(theta) * rArm * 0.56f
                                    if (tStep == 0) armPath.moveTo(ax, ay) else armPath.lineTo(ax, ay)
                                }
                                drawPath(
                                    path = armPath,
                                    color = land.color.copy(alpha = 0.30f * vis),
                                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
                                )
                            }
                        }
                    }
                }

                // Center every dot & label on its Voronoi parcel's geometric center when parcels are active
                val centeredProjected =
                    if (!isGalaxy && parcelCenterById.isNotEmpty()) {
                        projected.map { p ->
                            val c = parcelCenterById[p.node.id]
                            if (c != null) p.copy(x = c.x, y = c.y) else p
                        }
                    } else {
                        projected
                    }
                val centeredById = centeredProjected.associateBy { it.node.id }

                latestProjected = centeredProjected
                latestParcels = frameParcels
                latestLandmasses = frameLandmasses

                // Visible Tier Filter strictly matching zoom
                val maxVisibleTier =
                    when {
                        zoom < 1.55f -> 0
                        zoom < 3.10f -> 1
                        else -> 2
                    }

                val visibleNodes =
                    centeredProjected.filter { p ->
                        p.z > 0.02f &&
                            (p.node.tier <= maxVisibleTier || selectedNode?.id == p.node.id || p.node.parentId == selectedNode?.id)
                    }

                // Star-system constellation links
                visibleNodes.forEach { p ->
                    val parentId = p.node.parentId ?: return@forEach
                    val parentProj = centeredById[parentId] ?: return@forEach
                    if (parentProj.z > -0.15f) {
                        val alpha =
                            if (isGalaxy) {
                                ((p.z + 0.1f) * 0.32f).coerceIn(0.08f, 0.38f)
                            } else {
                                ((p.z + 0.1f) * 0.24f).coerceIn(0.06f, 0.28f)
                            }
                        drawLine(
                            color = p.color.copy(alpha = alpha),
                            start = Offset(parentProj.x, parentProj.y),
                            end = Offset(p.x, p.y),
                            strokeWidth = 1.0.dp.toPx(),
                        )
                    }
                }

                // Draw Genre Stars / Nodes
                visibleNodes
                    .sortedBy { it.z }
                    .forEach { p ->
                        val isSelected = selectedNode?.id == p.node.id
                        val depthScale = (0.65f + 0.35f * p.z.coerceIn(0f, 1f))
                        val baseR =
                            when (p.node.tier) {
                                0 -> 8.0f * p.node.popularityWeight.coerceIn(0.85f, 1.3f)
                                1 -> 5.8f * p.node.popularityWeight.coerceIn(0.85f, 1.2f)
                                else -> 4.4f
                            }.dp.toPx() * depthScale
                        val dotR = if (isSelected) baseR * 1.48f else baseR

                        if (isSelected || p.node.tier == 0 || isGalaxy) {
                            drawCircle(
                                brush =
                                    Brush.radialGradient(
                                        colors = listOf(p.color.copy(alpha = if (isSelected) 0.72f else 0.32f), Color.Transparent),
                                        center = Offset(p.x, p.y),
                                        radius = dotR * 2.5f,
                                    ),
                                radius = dotR * 2.5f,
                                center = Offset(p.x, p.y),
                            )
                        }
                        drawCircle(color = p.color, radius = dotR, center = Offset(p.x, p.y))
                        if (isSelected) {
                            drawCircle(color = Color.White, radius = dotR * 0.50f, center = Offset(p.x, p.y))
                        }
                    }

                // Collision-aware LOD labels rendered via native Skia Canvas for crisp 60+ FPS desktop text
                val placedBoxes = mutableListOf<Rect>()
                val screenMargin = 64.dp.toPx()
                val onScreenNodes =
                    visibleNodes.filter { p ->
                        p.x in -screenMargin..(w + screenMargin) && p.y in -screenMargin..(h + screenMargin)
                    }
                val skiaCanvas = drawContext.canvas.nativeCanvas
                onScreenNodes
                    .sortedByDescending {
                        (if (selectedNode?.id == it.node.id) 10f else 0f) + it.node.popularityWeight + it.z - it.node.tier * 0.4f
                    }.forEach { p ->
                        val isSelected = selectedNode?.id == p.node.id
                        val label = if (isTurkish) p.node.nameTr else p.node.nameEn
                        val baseTextSizePx =
                            when {
                                isSelected -> 15.sp.toPx()
                                p.node.tier == 0 -> 13.sp.toPx()
                                p.node.tier == 1 -> 11.5.sp.toPx()
                                else -> if (zoom >= 4.5f) 11.sp.toPx() else 10.sp.toPx()
                            }
                        labelFont.size = baseTextSizePx
                        var tw = labelFont.measureTextWidth(label)
                        val padX = (if (zoom >= 3.2f) 2.5.dp else 5.5.dp).toPx()
                        val padY = (if (zoom >= 3.2f) 1.5.dp else 3.dp).toPx()
                        val dotClear = 10.dp.toPx()

                        // Try above, below, right, left placements so labels are never needlessly hidden
                        val candidates =
                            listOf(
                                Offset(p.x, p.y - dotClear),
                                Offset(p.x, p.y + baseTextSizePx + dotClear * 0.85f),
                                Offset(p.x + tw * 0.5f + 10.dp.toPx(), p.y + baseTextSizePx * 0.35f),
                                Offset(p.x - tw * 0.5f - 10.dp.toPx(), p.y + baseTextSizePx * 0.35f),
                            )

                        var chosenPos: Offset? = null
                        var chosenBox: Rect? = null
                        for (cand in candidates) {
                            val b =
                                Rect(
                                    left = cand.x - tw / 2f - padX,
                                    top = cand.y - baseTextSizePx - padY,
                                    right = cand.x + tw / 2f + padX,
                                    bottom = cand.y + padY,
                                )
                            if (isSelected || placedBoxes.none { it.overlaps(b) }) {
                                chosenPos = cand
                                chosenBox = b
                                break
                            }
                        }

                        // When deeply zoomed in (>= 3.6x), force-draw with compact text so no zoomed parcel is ever nameless
                        if (chosenPos == null && zoom >= 3.6f) {
                            val compactSize = (baseTextSizePx * 0.86f).coerceAtLeast(9.sp.toPx())
                            labelFont.size = compactSize
                            tw = labelFont.measureTextWidth(label)
                            val fallback = Offset(p.x, p.y - 9.dp.toPx())
                            chosenPos = fallback
                            chosenBox =
                                Rect(
                                    left = fallback.x - tw / 2f,
                                    top = fallback.y - compactSize,
                                    right = fallback.x + tw / 2f,
                                    bottom = fallback.y,
                                )
                        }

                        if (chosenPos != null && chosenBox != null) {
                            placedBoxes.add(chosenBox)
                            val depthAlpha = ((p.z + 0.1f) / 1.1f).coerceIn(0.35f, 1f)
                            labelPaint.color =
                                if (isSelected) Color.White.toArgb() else Color.White.copy(alpha = depthAlpha * 0.96f).toArgb()
                            skiaCanvas.drawString(label, chosenPos.x - tw / 2f, chosenPos.y, labelFont, labelPaint)
                        }
                    }
            }

            // Live Search Autocomplete Dropdown (floats cleanly at top of viewport)
            if (searchText.isNotBlank()) {
                Column(
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .widthIn(max = 560.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .veloceSurface(shape = RoundedCornerShape(16.dp), elevated = true, state = panelState)
                            .padding(vertical = 4.dp),
                ) {
                    if (autocompleteMatches.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.veloce_globe_search_no_results),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    } else {
                        autocompleteMatches.forEach { match ->
                            val dotColor = regionColor(match.regionId)
                            val land = WorldLandmasses.firstOrNull { it.id == match.regionId }
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            searchText = ""
                                            focusNode(match)
                                        }.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(dotColor))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isTurkish) match.nameTr else match.nameEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = if (isTurkish) land?.nameTr.orEmpty() else land?.nameEn.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = dotColor,
                                        maxLines = 1,
                                    )
                                }
                                Icon(
                                    imageVector = VeloceDesktopIcons.Back,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.5f),
                                    modifier = Modifier.size(16.dp).scale(scaleX = -1f, scaleY = 1f),
                                )
                            }
                        }
                    }
                }
            }

            // Compact zoom-reset indicator when zoomed in
            if (zoom > 1.25f) {
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 12.dp, end = 16.dp)
                            .clip(CircleShape)
                            .background(Color(0xCC0D121B))
                            .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape)
                            .clickable { zoom = 1.0f }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1fx · 1x", zoom),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = themeState.accentColor,
                    )
                }
            }

            // Selected Genre Floating Glass Panel — side panel on wide desktop, bottom sheet on narrow windows
            androidx.compose.animation.AnimatedVisibility(
                visible = selectedNode != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier =
                    if (isWideLayout) {
                        Modifier.align(Alignment.CenterEnd)
                    } else {
                        Modifier.align(Alignment.BottomCenter)
                    },
            ) {
                selectedNode?.let { node ->
                    val accent = regionColor(node.regionId)
                    val landmass = WorldLandmasses.firstOrNull { it.id == node.regionId }
                    val subgenres = remember(node.id, allGenres.size) { allGenres.filter { it.parentId == node.id } }
                    val related = remember(node.id, allGenres.size) { node.relatedIds.mapNotNull { rid -> allGenres.firstOrNull { it.id == rid } } }
                    val parent = remember(node.parentId) { node.parentId?.let { pid -> allGenres.firstOrNull { it.id == pid } } }

                    Column(
                        modifier =
                            Modifier
                                .then(
                                    if (isWideLayout) {
                                        Modifier
                                            .width(360.dp)
                                            .padding(top = 12.dp, end = 16.dp, bottom = 16.dp)
                                    } else {
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 16.dp)
                                    },
                                ).veloceSurface(shape = RoundedCornerShape(22.dp), elevated = true, state = panelState)
                                .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(accent))
                                    Text(
                                        text = if (isTurkish) landmass?.nameTr.orEmpty() else landmass?.nameEn.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                    )
                                    if (customNotice) {
                                        Text(
                                            text = "• ${stringResource(Res.string.veloce_genre_custom_discovered)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.65f),
                                        )
                                    }
                                }
                                Text(
                                    text = if (isTurkish) node.nameTr else node.nameEn,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                )
                            }
                            if (parent != null) {
                                IconButton(onClick = { focusNode(parent) }, modifier = Modifier.size(34.dp)) {
                                    Icon(VeloceDesktopIcons.Back, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                                }
                            }
                            IconButton(
                                onClick = {
                                    selectedNode = null
                                    selectedLandId = null
                                    showSongsDrawer = false
                                },
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(VeloceDesktopIcons.Close, contentDescription = null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                            }
                        }

                        Text(
                            text = if (isTurkish) node.descTr else node.descEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f),
                        )

                        if (subgenres.isNotEmpty()) {
                            Text(
                                text = stringResource(Res.string.veloce_genre_subgenres),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.68f),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                subgenres.forEach { sub ->
                                    Box(
                                        modifier =
                                            Modifier
                                                .clip(CircleShape)
                                                .background(accent.copy(alpha = 0.18f))
                                                .border(1.dp, accent.copy(alpha = 0.45f), CircleShape)
                                                .clickable { focusNode(sub) }
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        Text(
                                            text = if (isTurkish) sub.nameTr else sub.nameEn,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
                        }

                        if (related.isNotEmpty()) {
                            Text(
                                text = stringResource(Res.string.veloce_genre_related),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.68f),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                related.forEach { rel ->
                                    Box(
                                        modifier =
                                            Modifier
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.1f))
                                                .clickable { focusNode(rel) }
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        Text(
                                            text = if (isTurkish) rel.nameTr else rel.nameEn,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White.copy(alpha = 0.9f),
                                        )
                                    }
                                }
                            }
                        }

                        if (showSongsDrawer) {
                            if (loadingSongs) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CircularProgressIndicator(color = accent, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(stringResource(Res.string.veloce_genre_songs_loading), color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.bodySmall)
                                }
                            } else if (genreSongs.isNotEmpty()) {
                                LazyColumn(
                                    modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    itemsIndexed(genreSongs, key = { idx, s -> "g_${s.id}_$idx" }) { index, song ->
                                        DesktopGenreSongRow(
                                            song = song,
                                            isPlayingNow = currentSong?.id == song.id,
                                            accentColor = accent,
                                            onClick = {
                                                PlayerState.playTrack(
                                                    track = song,
                                                    list = genreSongs,
                                                    startIndex = index,
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = {
                                    showSongsDrawer = true
                                    if (genreSongs.isEmpty() && !loadingSongs) {
                                        loadingSongs = true
                                        scope.launch {
                                            genreSongs = fetchAuthenticGenreSongs(node)
                                            loadingSongs = false
                                        }
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier.weight(1f).height(42.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.veloce_genre_explore_songs),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            OutlinedButton(
                                onClick = { showBlendPicker = true },
                                enabled = !blendingInProgress,
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier.height(42.dp),
                            ) {
                                if (blendingInProgress) {
                                    CircularProgressIndicator(color = accent, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(VeloceDesktopIcons.Sparkle, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = stringResource(Res.string.veloce_globe_blend_short),
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                    )
                                }
                            }

                            Box(
                                modifier =
                                    Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                        .clickable {
                                            scope.launch {
                                                val pool =
                                                    if (genreSongs.isNotEmpty()) {
                                                        genreSongs
                                                    } else {
                                                        loadingSongs = true
                                                        val fetched = fetchAuthenticGenreSongs(node)
                                                        genreSongs = fetched
                                                        loadingSongs = false
                                                        fetched
                                                    }
                                                if (pool.isNotEmpty()) {
                                                    val seed =
                                                        if (pool.size > 5) {
                                                            pool.drop(3).random()
                                                        } else {
                                                            pool.random()
                                                        }
                                                    PlayerState.playSongRadio(seed)
                                                }
                                            }
                                        },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = VeloceDesktopIcons.Play,
                                    contentDescription = stringResource(Res.string.veloce_genre_start_radio),
                                    tint = Color(0xFF090C10),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Subtle Desktop status banner (replaces Android Toast for blend progress / confirmation)
            androidx.compose.animation.AnimatedVisibility(
                visible = statusBannerMessage != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp),
            ) {
                statusBannerMessage?.let { msg ->
                    Row(
                        modifier =
                            Modifier
                                .veloceSurface(shape = CircleShape, elevated = true, state = panelState)
                                .border(1.dp, themeState.accentColor.copy(alpha = 0.45f), CircleShape)
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = VeloceDesktopIcons.Sparkle,
                            contentDescription = null,
                            tint = themeState.accentColor,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }

    if (showBlendPicker && selectedNode != null) {
        val primary = selectedNode!!
        VeloceDesktopGenreBlendPickerDialog(
            primary = primary,
            allGenres = allGenres,
            isTurkish = isTurkish,
            onDismiss = { showBlendPicker = false },
            onConfirmBlend = { secondaries ->
                showBlendPicker = false
                if (secondaries.isEmpty()) return@VeloceDesktopGenreBlendPickerDialog
                blendingInProgress = true
                scope.launch {
                    val allPicked = listOf(primary) + secondaries
                    val primaryName = if (isTurkish) primary.nameTr else primary.nameEn
                    statusBannerMessage = getString(Res.string.veloce_globe_blend_loading)

                    val lists =
                        coroutineScope {
                            allPicked.map { g -> async { fetchAuthenticGenreSongs(g) } }.awaitAll()
                        }
                    val interleaved = mutableListOf<SongItem>()
                    val maxLen = lists.maxOfOrNull { it.size } ?: 0
                    for (i in 0 until maxLen) {
                        lists.forEach { list -> list.getOrNull(i)?.let { interleaved.add(it) } }
                    }
                    val blended =
                        QualityGuard.filterVerified(
                            songs = interleaved.distinctBy { it.id },
                            maxKeep = (allPicked.size * 12).coerceIn(30, 60),
                            enforceDiscoveryFloor = false,
                        )
                    blendingInProgress = false
                    if (blended.isNotEmpty()) {
                        val firstSecName = if (isTurkish) secondaries.first().nameTr else secondaries.first().nameEn
                        PlayerState.playTrack(
                            track = blended.first(),
                            list = blended,
                            startIndex = 0,
                        )
                        statusBannerMessage =
                            if (secondaries.size == 1) {
                                getString(Res.string.veloce_globe_blend_playing, primaryName, firstSecName)
                            } else {
                                getString(Res.string.veloce_globe_blend_playing_multi, allPicked.size)
                            }
                    }
                }
            },
        )
    }
}

@Composable
private fun DesktopGenreSongRow(
    song: SongItem,
    isPlayingNow: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }
    val artistsText = song.artists.joinToString(", ") { it.name }

    Box {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isPlayingNow) accentColor.copy(alpha = 0.18f) else Color.Transparent)
                    .onPointerEvent(PointerEventType.Press) { ev ->
                        if (ev.buttons.isSecondaryPressed) showMenu = true
                    }.clickable(onClick = onClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AsyncImage(
                model = song.displayThumbnailUrl,
                contentDescription = song.title,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.08f)),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (isPlayingNow) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isPlayingNow) accentColor else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (artistsText.isNotBlank()) {
                    Text(
                        text = artistsText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(
                onClick = { showMenu = true },
                modifier = Modifier.size(28.dp),
            ) {
                Icon(
                    imageVector = VeloceDesktopIcons.Queue,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.65f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.play_next)) },
                onClick = {
                    PlayerState.playNext(song)
                    showMenu = false
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.add_to_queue)) },
                onClick = {
                    PlayerState.addToQueue(song)
                    showMenu = false
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.start_radio)) },
                onClick = {
                    PlayerState.playSongRadio(song)
                    showMenu = false
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(Res.string.liked_songs)) },
                onClick = {
                    PlayerState.toggleLike(song)
                    showMenu = false
                },
            )
        }
    }
}

@Composable
private fun VeloceDesktopGenreBlendPickerDialog(
    primary: GenreNode,
    allGenres: List<GenreNode>,
    isTurkish: Boolean,
    onDismiss: () -> Unit,
    onConfirmBlend: (List<GenreNode>) -> Unit,
) {
    val themeState = LocalVeloceThemeState.current
    var query by remember { mutableStateOf("") }
    var selectedIds by remember(primary.id) { mutableStateOf<Set<String>>(emptySet()) }
    val primaryName = if (isTurkish) primary.nameTr else primary.nameEn
    val filtered =
        remember(query, allGenres.size) {
            val q = query.trim()
            allGenres
                .filter { it.id != primary.id }
                .filter {
                    q.isEmpty() ||
                        it.nameEn.contains(q, ignoreCase = true) ||
                        it.nameTr.contains(q, ignoreCase = true)
                }
        }
    val sheetBg =
        if (themeState.isDark) {
            lerp(themeState.cardColor, themeState.backgroundColor, 0.45f)
        } else {
            Color(0xFFF6F7FB)
        }
    val contentColor = if (themeState.isDark) Color.White else Color(0xFF0F172A)
    val subColor = if (themeState.isDark) themeState.secondaryTextColor else Color(0xFF475569)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier =
                Modifier
                    .widthIn(min = 360.dp, max = 500.dp)
                    .heightIn(min = 380.dp, max = 600.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(sheetBg)
                    .border(1.dp, Color.White.copy(alpha = if (themeState.isDark) 0.14f else 0.08f), RoundedCornerShape(24.dp))
                    .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.veloce_globe_blend_pick_title, primaryName),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                    Icon(VeloceDesktopIcons.Close, contentDescription = null, tint = subColor, modifier = Modifier.size(16.dp))
                }
            }

            // Selected genres summary chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier =
                        Modifier
                            .clip(CircleShape)
                            .background(themeState.accentColor.copy(alpha = 0.24f))
                            .border(1.dp, themeState.accentColor.copy(alpha = 0.55f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = primaryName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                    )
                }
                allGenres.filter { it.id in selectedIds }.forEach { picked ->
                    val name = if (isTurkish) picked.nameTr else picked.nameEn
                    Row(
                        modifier =
                            Modifier
                                .clip(CircleShape)
                                .background(contentColor.copy(alpha = 0.12f))
                                .clickable { selectedIds = selectedIds - picked.id }
                                .padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                        )
                        Icon(
                            imageVector = VeloceDesktopIcons.Close,
                            contentDescription = null,
                            tint = subColor,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .veloceSurface(shape = CircleShape, elevated = false, state = themeState)
                        .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(VeloceDesktopIcons.Search, contentDescription = null, tint = subColor, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.veloce_genre_search_hint),
                            color = subColor,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = contentColor, fontSize = 14.sp),
                        cursorBrush = SolidColor(themeState.accentColor),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(filtered, key = { it.id }) { item ->
                    val dotColor = WorldLandmasses.firstOrNull { it.id == item.regionId }?.color ?: themeState.accentColor
                    val land = WorldLandmasses.firstOrNull { it.id == item.regionId }
                    val isSelected = item.id in selectedIds
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) themeState.accentColor.copy(alpha = 0.16f) else Color.Transparent,
                                ).clickable {
                                    selectedIds = if (isSelected) selectedIds - item.id else selectedIds + item.id
                                }.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(dotColor))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isTurkish) item.nameTr else item.nameEn,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = contentColor,
                            )
                            Text(
                                text = if (isTurkish) land?.nameTr.orEmpty() else land?.nameEn.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = dotColor,
                            )
                        }
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { checked ->
                                selectedIds = if (checked) selectedIds + item.id else selectedIds - item.id
                            },
                            colors =
                                CheckboxDefaults.colors(
                                    checkedColor = themeState.accentColor,
                                    checkmarkColor = themeState.onAccentColor,
                                    uncheckedColor = subColor,
                                ),
                        )
                    }
                }
            }

            Button(
                enabled = selectedIds.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                modifier = Modifier.fillMaxWidth().height(46.dp),
                onClick = {
                    val chosen = allGenres.filter { it.id in selectedIds }
                    onConfirmBlend(chosen)
                },
            ) {
                Text(
                    text = stringResource(Res.string.veloce_globe_blend_confirm, selectedIds.size + 1),
                    color = themeState.onAccentColor,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
