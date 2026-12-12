/*
 * Veloce Music (GPL-3.0) — Built on Metrolist (MetrolistGroup/Metrolist)
 */

@file:OptIn(ExperimentalComposeUiApi::class)

package com.metrolist.desktop.veloce

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.desktop.state.playback.PlayerState
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.veloce_genre_globe_banner_desc
import com.metrolist.shared.generated.resources.veloce_genre_globe_title
import com.metrolist.shared.generated.resources.veloce_genre_random_listen
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private data class DesktopGenreNode(
    val name: String,
    val query: String,
    val color: Color,
    val x: Float,
    val y: Float,
    val z: Float,
)

private val DESKTOP_GENRE_SEEDS =
    listOf(
        "Synthwave" to Color(0xFFEC4899),
        "Lo-Fi Beats" to Color(0xFF38BDF8),
        "Indie Rock" to Color(0xFFF59E0B),
        "Jazz" to Color(0xFFD97706),
        "Deep House" to Color(0xFF06B6D4),
        "Hip-Hop" to Color(0xFFEF4444),
        "Anatolian Rock" to Color(0xFFE11D48),
        "Classical" to Color(0xFFA78BFA),
        "Dream Pop" to Color(0xFFC084FC),
        "Ambient" to Color(0xFF2DD4BF),
        "Techno" to Color(0xFF6366F1),
        "Soul & Funk" to Color(0xFFFB923C),
        "Acoustic" to Color(0xFF34D399),
        "Metal" to Color(0xFF94A3B8),
        "Bossa Nova" to Color(0xFFFACC15),
        "K-Pop" to Color(0xFFF472B6),
        "Turkish Pop" to Color(0xFF14B8A6),
        "Blues" to Color(0xFF3B82F6),
        "Reggae" to Color(0xFF22C55E),
        "Phonk" to Color(0xFF8B5CF6),
        "Afrobeats" to Color(0xFFF97316),
        "Neo-Classical" to Color(0xFF818CF8),
        "Chillwave" to Color(0xFF67E8F9),
        "City Pop" to Color(0xFFFB7185),
        "Trap" to Color(0xFFDC2626),
        "Folk" to Color(0xFF84CC16),
        "Shoegaze" to Color(0xFFE879F9),
        "Drum & Bass" to Color(0xFF10B981),
        "R&B" to Color(0xFFA855F7),
        "Latin" to Color(0xFFEAB308),
        "Post-Rock" to Color(0xFF64748B),
        "Soundtracks" to Color(0xFF0EA5E9),
    )

/**
 * Interactive 3D Fibonacci Genre Globe for Veloce Desktop:
 * mouse drag to orbit, scroll wheel to zoom, click any parcel node or "Random Genre" to start playing.
 */
@Composable
fun VeloceDesktopGenreGlobeScreen(modifier: Modifier = Modifier) {
    val themeState = LocalVeloceThemeState.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val nodes =
        remember {
            val n = DESKTOP_GENRE_SEEDS.size
            val goldenAngle = PI * (3.0 - sqrt(5.0))
            DESKTOP_GENRE_SEEDS.mapIndexed { idx, (name, color) ->
                val y = 1.0 - (idx.toDouble() / (n - 1).coerceAtLeast(1)) * 2.0
                val radiusAtY = sqrt((1.0 - y * y).coerceAtLeast(0.0))
                val theta = goldenAngle * idx
                DesktopGenreNode(
                    name = name,
                    query = "$name official audio music",
                    color = color,
                    x = (cos(theta) * radiusAtY).toFloat(),
                    y = y.toFloat(),
                    z = (sin(theta) * radiusAtY).toFloat(),
                )
            }
        }

    var rotY by remember { mutableFloatStateOf(0.4f) }
    var rotX by remember { mutableFloatStateOf(0.22f) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var isDragging by remember { mutableStateOf(false) }
    var canvasSize by remember { mutableStateOf(IntSize(600, 500)) }
    var loadingGenre by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(isDragging) {
        while (!isDragging) {
            delay(32L)
            rotY += 0.0045f
        }
    }

    fun playGenre(node: DesktopGenreNode) {
        if (loadingGenre != null) return
        loadingGenre = node.name
        scope.launch {
            val song =
                withContext(Dispatchers.IO) {
                    runCatching {
                        GlobalYouTubeRepository.instance
                            .search(node.query, recordSearchHistory = false)
                            .filterIsInstance<SongItem>()
                            .shuffled()
                            .firstOrNull()
                    }.getOrNull()
                }
            loadingGenre = null
            if (song != null) {
                PlayerState.playSongRadio(song)
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Dedicated header separated cleanly from the globe canvas
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .veloceSurface(shape = RoundedCornerShape(18.dp), elevated = true, state = themeState)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.veloce_genre_globe_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                )
                Text(
                    text = stringResource(Res.string.veloce_genre_globe_banner_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                )
            }
            Button(
                onClick = { playGenre(nodes[Random.nextInt(nodes.size)]) },
                enabled = loadingGenre == null,
                colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                shape = CircleShape,
            ) {
                if (loadingGenre != null) {
                    CircularProgressIndicator(color = themeState.onAccentColor, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(loadingGenre.orEmpty(), color = themeState.onAccentColor, fontWeight = FontWeight.Bold)
                } else {
                    Icon(VeloceDesktopIcons.Sparkle, contentDescription = null, tint = themeState.onAccentColor, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.veloce_genre_random_listen), color = themeState.onAccentColor, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Clipped 3D Globe Viewport (never overlaps header!)
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clipToBounds()
                    .veloceSurface(shape = RoundedCornerShape(22.dp), elevated = false, state = themeState)
                    .onSizeChanged { canvasSize = it }
                    .onPointerEvent(PointerEventType.Scroll) { ev ->
                        val delta = ev.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                        zoom = (zoom - delta * 0.08f).coerceIn(0.75f, 1.85f)
                    }.pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { isDragging = true },
                            onDragEnd = { isDragging = false },
                            onDragCancel = { isDragging = false },
                        ) { change, dragAmount ->
                            change.consume()
                            rotY += dragAmount.x * 0.0065f
                            rotX = (rotX + dragAmount.y * 0.0065f).coerceIn(-1.25f, 1.25f)
                        }
                    },
        ) {
            val w = canvasSize.width.toFloat().coerceAtLeast(1f)
            val h = canvasSize.height.toFloat().coerceAtLeast(1f)
            val cx = w / 2f
            val cy = h / 2f
            val baseRadius = (minOf(w, h) * 0.36f) * zoom

            val projected =
                remember(nodes, rotX, rotY, baseRadius, cx, cy) {
                    val cosY = cos(rotY)
                    val sinY = sin(rotY)
                    val cosX = cos(rotX)
                    val sinX = sin(rotX)
                    nodes
                        .map { n ->
                            val x1 = n.x * cosY - n.z * sinY
                            val z1 = n.x * sinY + n.z * cosY
                            val y2 = n.y * cosX - z1 * sinX
                            val z2 = n.y * sinX + z1 * cosX
                            val persp = 2.6f / (2.6f - z2 * 0.65f)
                            val sx = cx + x1 * baseRadius * persp
                            val sy = cy + y2 * baseRadius * persp
                            Triple(n, Offset(sx, sy), z2)
                        }.sortedBy { it.third }
                }

            Canvas(modifier = Modifier.fillMaxSize()) {
                // Soft globe halo
                drawCircle(
                    brush = Brush.radialGradient(listOf(themeState.accentColor.copy(alpha = 0.22f), Color.Transparent), Offset(cx, cy), baseRadius * 1.35f),
                    radius = baseRadius * 1.35f,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = baseRadius,
                    center = Offset(cx, cy),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2f),
                )
                // Draw subtle geodesic edges between nearby parcel centroids
                for (i in projected.indices) {
                    val (nA, pA, zA) = projected[i]
                    if (zA < -0.35f) continue
                    for (j in i + 1 until projected.size) {
                        val (nB, pB, zB) = projected[j]
                        if (zB < -0.35f) continue
                        val dot = nA.x * nB.x + nA.y * nB.y + nA.z * nB.z
                        if (dot > 0.74f) {
                            val edgeAlpha = (((zA + zB) * 0.5f + 0.5f) * 0.16f).coerceIn(0.03f, 0.22f)
                            drawLine(Color.White.copy(alpha = edgeAlpha), pA, pB, strokeWidth = 1f)
                        }
                    }
                }
                // Draw glowing node dots at parcel centroids
                projected.forEach { (node, pos, z) ->
                    val depth = ((z + 1f) * 0.5f).coerceIn(0.15f, 1f)
                    drawCircle(
                        color = node.color.copy(alpha = depth * 0.92f),
                        radius = (3.5f + depth * 4.5f) * zoom.coerceAtMost(1.3f),
                        center = pos,
                    )
                }
            }

            // Crisp interactive genre pills anchored cleanly at front-hemisphere centroids
            projected.forEach { (node, pos, z) ->
                if (z >= -0.08f) {
                    val depth = ((z + 0.1f) / 1.1f).coerceIn(0.28f, 1f)
                    val offsetX = (pos.x - with(density) { 42.dp.toPx() }).roundToInt()
                    val offsetY = (pos.y - with(density) { 26.dp.toPx() }).roundToInt()
                    Box(
                        modifier =
                            Modifier
                                .offset { IntOffset(offsetX, offsetY) }
                                .clip(CircleShape)
                                .background(Color(0xD80A0E16))
                                .border(1.dp, node.color.copy(alpha = 0.72f * depth), CircleShape)
                                .clickable { playGenre(node) }
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = node.name,
                            fontSize = (10.5f + depth * 2f).sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = (0.55f + depth * 0.45f).coerceAtMost(1f)),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
