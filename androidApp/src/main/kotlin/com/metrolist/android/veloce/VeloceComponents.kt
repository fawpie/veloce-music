package com.metrolist.android.veloce

import android.os.Build
import android.view.RoundedCorner
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import com.metrolist.android.R
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import kotlin.math.abs
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import coil3.compose.AsyncImage
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.veloce_nav_home
import com.metrolist.shared.generated.resources.veloce_nav_library
import com.metrolist.shared.generated.resources.veloce_nav_search
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.components.isLikedAsState
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.VeloceNavBarStyle
import com.metrolist.shared.ui.theme.VeloceOutlineStyle
import com.metrolist.shared.ui.theme.VeloceSurfaceStyle
import com.metrolist.shared.ui.theme.VeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

fun Modifier.veloceLimitedMarquee(
    enabled: Boolean = true,
    iterations: Int = 2,
): Modifier =
    if (enabled) {
        basicMarquee(
            iterations = iterations,
            initialDelayMillis = 1200,
            velocity = 34.dp,
        )
    } else {
        this
    }

/**
 * Invisible-capsule marquee text with soft horizontal edge fade while scrolling,
 * clean ellipsis (`...`) when resting, and tap-to-replay support.
 */
@Composable
fun VeloceMarqueeText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    enabled: Boolean = true,
) {
    var replayTick by remember(text) { mutableIntStateOf(0) }
    var isOverflowing by remember(text) { mutableStateOf(false) }
    var isScrolling by remember(text) { mutableStateOf(false) }

    LaunchedEffect(text, enabled, isOverflowing, replayTick) {
        if (!enabled || !isOverflowing) {
            isScrolling = false
            return@LaunchedEffect
        }
        isScrolling = true
        delay(13_500L)
        isScrolling = false
    }

    val capsuleMod =
        modifier
            .clip(CircleShape)
            .clickable(
                enabled = isOverflowing,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { replayTick++ }
            .then(
                if (isScrolling) {
                    Modifier
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                        .drawWithContent {
                            drawContent()
                            val fadePx = 18.dp.toPx().coerceAtMost(size.width * 0.14f)
                            if (fadePx > 1f) {
                                val edgeFrac = (fadePx / size.width).coerceIn(0.02f, 0.18f)
                                drawRect(
                                    brush =
                                        Brush.horizontalGradient(
                                            0f to Color.Transparent,
                                            edgeFrac to Color.Black,
                                            (1f - edgeFrac) to Color.Black,
                                            1f to Color.Transparent,
                                        ),
                                    blendMode = BlendMode.DstIn,
                                )
                            }
                        }
                        .basicMarquee(
                            iterations = Int.MAX_VALUE,
                            initialDelayMillis = 1_100,
                            velocity = 34.dp,
                        )
                } else {
                    Modifier
                },
            )

    Text(
        text = text,
        style = style,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = color,
        textAlign = textAlign,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { result ->
            if (!isScrolling) {
                isOverflowing = result.hasVisualOverflow
            }
        },
        modifier = capsuleMod,
    )
}

enum class VeloceTab {
    HOME,
    SEARCH,
    LIBRARY,
}

@Composable
fun VeloceBottomBar(
    selectedTab: VeloceTab,
    onSelectTab: (tab: VeloceTab, fromDrag: Boolean) -> Unit,
    onRetapCurrentTab: (VeloceTab) -> Unit = {},
    modifier: Modifier = Modifier,
    onGlassBoundsChanged: ((Rect) -> Unit)? = null,
) {
    val themeState = LocalVeloceThemeState.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val density = LocalDensity.current

    val isFloating = themeState.navBarStyle == VeloceNavBarStyle.FLOATING
    val floatingRadius =
        remember(view, density) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val px =
                    view.rootWindowInsets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT)?.radius
                        ?: view.rootWindowInsets?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT)?.radius
                        ?: 0
                if (px > 0) {
                    with(density) { px.toDp() }.coerceIn(22.dp, 34.dp)
                } else {
                    26.dp
                }
            } else {
                26.dp
            }
        }

    val tabs = VeloceTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember(selectedIndex) { mutableFloatStateOf(selectedIndex.toFloat()) }
    var lastHapticIndex by remember(selectedIndex) { mutableIntStateOf(selectedIndex) }
    var rowWidthPx by remember { mutableFloatStateOf(1f) }

    val isLiquidSurface =
        themeState.surfaceStyle == VeloceSurfaceStyle.LIQUID_GLASS ||
            themeState.surfaceStyle == VeloceSurfaceStyle.REAL_LIQUID_GLASS
    val animatedIndex by animateFloatAsState(
        targetValue = if (isDragging) dragFraction else selectedIndex.toFloat(),
        animationSpec =
            if (isLiquidSurface) {
                spring(dampingRatio = 0.64f, stiffness = 340f)
            } else {
                spring(dampingRatio = 0.90f, stiffness = 420f)
            },
        label = "navPillOffset",
    )
    val midTransition = (1f - kotlin.math.abs((animatedIndex % 1f) - 0.5f) * 2f).coerceIn(0f, 1f)
    val dragScaleX by animateFloatAsState(
        targetValue = if (isLiquidSurface) 1f + midTransition * 0.24f + (if (isDragging) 0.06f else 0f) else 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 360f),
        label = "navPillScaleX",
    )
    val dragScaleY by animateFloatAsState(
        targetValue = if (isLiquidSurface) 1f - midTransition * 0.15f + (if (isDragging) 0.03f else 0f) else 1f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 360f),
        label = "navPillScaleY",
    )

    val dockedBg =
        when (themeState.surfaceStyle) {
            VeloceSurfaceStyle.AMOLED_EDGE -> Color(0xFF050507)
            VeloceSurfaceStyle.SOLID_SPOTIFY -> themeState.cardColor
            VeloceSurfaceStyle.REAL_LIQUID_GLASS ->
                themeState.cardColor.copy(alpha = (themeState.glassOpacity + 0.14f).coerceIn(0.32f, 0.78f))
            else -> themeState.cardColor.copy(alpha = (themeState.glassOpacity + 0.36f).coerceIn(0.76f, 0.95f))
        }

    val containerModifier =
        if (isFloating) {
            modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .onGloballyPositioned { onGlassBoundsChanged?.invoke(it.boundsInRoot()) }
                .veloceSurface(shape = RoundedCornerShape(floatingRadius), elevated = true, state = themeState)
        } else {
            modifier
                .fillMaxWidth()
                .onGloballyPositioned { onGlassBoundsChanged?.invoke(it.boundsInRoot()) }
                .background(dockedBg)
                .navigationBarsPadding()
        }

    Column(modifier = containerModifier) {
        if (!isFloating && themeState.outlineEnabled) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(themeState.outlineWidthDp.coerceAtMost(1.5f).dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.04f),
                                    themeState.accentColor.copy(alpha = themeState.outlineOpacity * 0.7f),
                                    Color.White.copy(alpha = 0.04f),
                                ),
                            ),
                        ),
            )
        }

        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .padding(horizontal = 6.dp, vertical = 5.dp)
                    .onSizeChanged { rowWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(tabs.size) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                val slotW = (rowWidthPx / tabs.size).coerceAtLeast(1f)
                                val frac = (offset.x / slotW - 0.5f).coerceIn(0f, (tabs.size - 1).toFloat())
                                dragFraction = frac
                                lastHapticIndex = frac.roundToInt().coerceIn(0, tabs.lastIndex)
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val slotW = (rowWidthPx / tabs.size).coerceAtLeast(1f)
                                val frac = (change.position.x / slotW - 0.5f).coerceIn(0f, (tabs.size - 1).toFloat())
                                dragFraction = frac
                                val nearest = frac.roundToInt().coerceIn(0, tabs.lastIndex)
                                if (nearest != lastHapticIndex) {
                                    lastHapticIndex = nearest
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectTab(tabs[nearest], true)
                                }
                            },
                            onDragEnd = {
                                val target = dragFraction.roundToInt().coerceIn(0, tabs.lastIndex)
                                isDragging = false
                                onSelectTab(tabs[target], true)
                            },
                            onDragCancel = { isDragging = false },
                        )
                    },
        ) {
            val slotWidth = maxWidth / tabs.size
            val slotWidthPx = with(density) { slotWidth.toPx() }
            val pillShape = CircleShape

            // Surface-adapted sliding selection pill
            Box(
                modifier =
                    Modifier
                        .width(slotWidth)
                        .fillMaxHeight()
                        .offset { IntOffset((animatedIndex * slotWidthPx).roundToInt(), 0) }
                        .graphicsLayer {
                            scaleX = dragScaleX
                            scaleY = dragScaleY
                        }.navPillAppearance(themeState = themeState, shape = pillShape),
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val label =
                        when (tab) {
                            VeloceTab.HOME -> stringResource(Res.string.veloce_nav_home)
                            VeloceTab.SEARCH -> stringResource(Res.string.veloce_nav_search)
                            VeloceTab.LIBRARY -> stringResource(Res.string.veloce_nav_library)
                        }
                    val selectedIcon =
                        when (tab) {
                            VeloceTab.HOME -> VeloceIcons.HomeFilled
                            VeloceTab.SEARCH -> VeloceIcons.SearchFilled
                            VeloceTab.LIBRARY -> VeloceIcons.LibraryFilled
                        }
                    val unselectedIcon =
                        when (tab) {
                            VeloceTab.HOME -> VeloceIcons.Home
                            VeloceTab.SEARCH -> VeloceIcons.Search
                            VeloceTab.LIBRARY -> VeloceIcons.Library
                        }
                    VeloceBottomTabItem(
                        label = label,
                        selected = selectedTab == tab,
                        selectedIcon = selectedIcon,
                        unselectedIcon = unselectedIcon,
                        accentColor = themeState.accentColor,
                        onClick = {
                            if (selectedTab == tab) {
                                onRetapCurrentTab(tab)
                            } else {
                                onSelectTab(tab, false)
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

private fun Modifier.navPillAppearance(
    themeState: VeloceThemeState,
    shape: androidx.compose.ui.graphics.Shape,
): Modifier {
    val accent = themeState.accentColor
    val tint = themeState.surfaceTintIntensity
    val borderMod =
        if (!themeState.outlineEnabled || themeState.outlineOpacity <= 0.01f) {
            Modifier
        } else {
            val w = themeState.outlineWidthDp.dp
            val a = themeState.outlineOpacity
            when (themeState.outlineStyle) {
                VeloceOutlineStyle.ACCENT -> Modifier.border(w, accent.copy(alpha = a), shape)
                VeloceOutlineStyle.GLASS_WHITE -> Modifier.border(w, Color.White.copy(alpha = a), shape)
                VeloceOutlineStyle.GRADIENT ->
                    Modifier.border(
                        w,
                        Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = a),
                                accent.copy(alpha = a * 0.85f),
                                Color.White.copy(alpha = a * 0.24f),
                            ),
                        ),
                        shape,
                    )
            }
        }
    return when (themeState.surfaceStyle) {
        VeloceSurfaceStyle.SOLID_SPOTIFY,
        VeloceSurfaceStyle.VELVET_MATTE ->
            this
                .clip(shape)
                .background(accent.copy(alpha = 0.16f))
        VeloceSurfaceStyle.AMOLED_EDGE,
        VeloceSurfaceStyle.BRUSHED_TITANIUM,
        VeloceSurfaceStyle.SOFT_CLAY ->
            this
                .clip(shape)
                .background(accent.copy(alpha = 0.10f + tint * 0.12f))
                .then(borderMod)
        VeloceSurfaceStyle.FROSTED_GLASS ->
            this
                .clip(shape)
                .background(Color.White.copy(alpha = 0.11f + tint * 0.08f))
                .then(borderMod)
        VeloceSurfaceStyle.ACRYLIC ->
            this
                .clip(shape)
                .background(lerp(Color.White, accent, 0.45f).copy(alpha = 0.16f + tint * 0.14f))
                .then(borderMod)
        VeloceSurfaceStyle.LIQUID_GLASS,
        VeloceSurfaceStyle.REAL_LIQUID_GLASS,
        VeloceSurfaceStyle.PRISM_GLASS ->
            this
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.20f + tint * 0.10f),
                            accent.copy(alpha = 0.18f + tint * 0.16f),
                        ),
                    ),
                ).then(borderMod)
    }
}

@Composable
fun VeloceFastScrollbar(
    listState: LazyListState,
    itemCount: Int,
    accentColor: Color,
    onAccentColor: Color,
    modifier: Modifier = Modifier,
) {
    if (itemCount <= 12) return
    val scope = rememberCoroutineScope()
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }
    var trackHeightPx by remember { mutableFloatStateOf(1f) }

    val scrollFraction by remember(itemCount) {
        derivedStateOf {
            val first = listState.firstVisibleItemIndex.toFloat()
            val maxIdx = (itemCount - 1).coerceAtLeast(1).toFloat()
            (first / maxIdx).coerceIn(0f, 1f)
        }
    }
    val activeFraction = if (isDragging) dragFraction else scrollFraction
    val currentItemNumber = (activeFraction * (itemCount - 1)).roundToInt().coerceIn(0, itemCount - 1) + 1
    var keepVisible by remember { mutableStateOf(false) }
    LaunchedEffect(listState.isScrollInProgress, isDragging) {
        if (listState.isScrollInProgress || isDragging) {
            keepVisible = true
        } else {
            delay(1200L)
            keepVisible = false
        }
    }
    val showThumb = isDragging || listState.isScrollInProgress || keepVisible

    Box(
        modifier =
            modifier
                .fillMaxHeight()
                .width(18.dp)
                .onSizeChanged { trackHeightPx = it.height.toFloat().coerceAtLeast(1f) },
    ) {
        val thumbHeightPx = with(LocalDensity.current) { 56.dp.toPx() }
        val usablePx = (trackHeightPx - thumbHeightPx).coerceAtLeast(1f)
        val thumbTopPx = (activeFraction * usablePx).roundToInt()

        // Subtle rail indicator + draggable pill only when thumb is visible so idle taps on ⋮ pass through
        AnimatedVisibility(
            visible = showThumb,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier =
                Modifier
                    .align(Alignment.TopEnd)
                    .offset { IntOffset(0, thumbTopPx) }
                    .padding(end = 2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier =
                    Modifier
                        .height(56.dp)
                        .pointerInput(itemCount, usablePx) {
                            detectVerticalDragGestures(
                                onDragStart = {
                                    isDragging = true
                                    dragFraction = scrollFraction
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    dragFraction = (dragFraction + dragAmount / usablePx).coerceIn(0f, 1f)
                                    val idx = (dragFraction * (itemCount - 1)).roundToInt().coerceIn(0, itemCount - 1)
                                    scope.launch { listState.scrollToItem(idx) }
                                },
                                onDragEnd = { isDragging = false },
                                onDragCancel = { isDragging = false },
                            )
                        },
            ) {
                if (isDragging) {
                    Box(
                        modifier =
                            Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(accentColor)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "$currentItemNumber / $itemCount",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = onAccentColor,
                        )
                    }
                }
                Box(
                    modifier =
                        Modifier
                            .width(28.dp)
                            .height(56.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Box(
                        modifier =
                            Modifier
                                .width(if (isDragging) 7.dp else 5.dp)
                                .height(46.dp)
                                .clip(CircleShape)
                                .background(if (isDragging) accentColor else Color.White.copy(alpha = 0.55f)),
                    )
                }
            }
        }
    }
}

@Composable
private fun VeloceBottomTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = if (selected) accentColor else Color.White.copy(alpha = 0.62f)
    Column(
        modifier =
            modifier
                .fillMaxHeight()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 11.sp,
            lineHeight = 12.sp,
            style = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false)),
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            modifier = Modifier.veloceLimitedMarquee(enabled = true, iterations = 2),
        )
    }
}

@Composable
fun VeloceMiniPlayer(
    song: SongItem,
    isPlaying: Boolean,
    progress: Float,
    coverSeedColor: Color?,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
    onGlassBoundsChanged: ((Rect) -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
) {
    val themeState = LocalVeloceThemeState.current
    val liked = SongLikeState.isLikedAsState(song.id)
    val miniCardColor =
        if (coverSeedColor != null) {
            lerp(themeState.cardColor, coverSeedColor, 0.24f)
        } else {
            themeState.cardColor
        }
    val miniGlassOpacity =
        if (themeState.surfaceStyle == VeloceSurfaceStyle.REAL_LIQUID_GLASS) {
            themeState.glassOpacity
        } else {
            (themeState.glassOpacity + 0.28f).coerceIn(0.72f, 0.94f)
        }
    val miniState = themeState.copy(cardColor = miniCardColor, glassOpacity = miniGlassOpacity)
    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }
    var dragAxis by remember { mutableIntStateOf(0) } // 0 = undecided, 1 = horizontal, 2 = vertical

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .height(60.dp)
                .graphicsLayer {
                    translationY = if (dragAxis == 2) (dragAccumY * 0.35f).coerceIn(-36f, 44f) else 0f
                }
                .onGloballyPositioned { onGlassBoundsChanged?.invoke(it.boundsInRoot()) }
                .veloceSurface(shape = RoundedCornerShape(12.dp), elevated = true, state = miniState)
                .pointerInput(song.id, onDismiss != null) {
                    detectDragGestures(
                        onDragStart = {
                            dragAccumX = 0f
                            dragAccumY = 0f
                            dragAxis = 0
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragAccumX += dragAmount.x
                            dragAccumY += dragAmount.y
                            if (dragAxis == 0) {
                                if (abs(dragAccumX) > 16f || abs(dragAccumY) > 16f) {
                                    dragAxis = if (abs(dragAccumX) >= abs(dragAccumY)) 1 else 2
                                }
                            }
                        },
                        onDragEnd = {
                            when (dragAxis) {
                                1 -> {
                                    if (dragAccumX < -90f) {
                                        onSkipNext()
                                    } else if (dragAccumX > 90f) {
                                        onSkipPrevious()
                                    }
                                }
                                2 -> {
                                    if (dragAccumY < -55f) {
                                        onExpand()
                                    } else if (dragAccumY > 65f) {
                                        onDismiss?.invoke()
                                    }
                                }
                            }
                            dragAccumX = 0f
                            dragAccumY = 0f
                            dragAxis = 0
                        },
                        onDragCancel = {
                            dragAccumX = 0f
                            dragAccumY = 0f
                            dragAxis = 0
                        },
                    )
                }.clickable(onClick = onExpand),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            VeloceArtworkImage(
                url = song.displayThumbnailUrl,
                contentDescription = song.title,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.size(44.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.veloceLimitedMarquee(enabled = isPlaying, iterations = 2),
                )
                Text(
                    text = song.artists.joinToString(", ") { it.name }.ifBlank { "-" },
                    style = MaterialTheme.typography.bodySmall,
                    color = themeState.secondaryTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = { SongLikeState.toggleLike(song) },
                modifier = Modifier.size(38.dp),
            ) {
                Icon(
                    imageVector = if (liked) VeloceIcons.HeartFilled else VeloceIcons.Heart,
                    contentDescription = null,
                    tint = if (liked) themeState.accentColor else Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(
                onClick = onTogglePlayPause,
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = if (isPlaying) VeloceIcons.Pause else VeloceIcons.Play,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        // Razor-thin bottom progress hairline
        Box(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Color.White.copy(alpha = 0.10f)),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .background(themeState.accentColor),
            )
        }
    }
}

@Composable
fun VeloceQuickGridTile(
    item: YTItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val themeState = LocalVeloceThemeState.current
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(54.dp)
                .veloceSurface(shape = RoundedCornerShape(8.dp), elevated = false, state = themeState)
                .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        VeloceArtworkImage(
            url = item.displayThumbnailUrl,
            contentDescription = item.title,
            modifier = Modifier.size(54.dp),
        )
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
fun VeloceSquareCard(
    item: YTItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val themeState = LocalVeloceThemeState.current
    val isArtist = item is ArtistItem
    val subtitle =
        when (item) {
            is SongItem -> item.artists.joinToString(", ") { it.name }
            is AlbumItem -> item.artists.joinToString(", ") { it.name }.ifBlank { item.year.orEmpty() }
            is PlaylistItem -> item.author.orEmpty()
            is ArtistItem -> item.subscribers.orEmpty()
            else -> ""
        }

    Column(
        modifier =
            modifier
                .width(148.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onClick)
                .padding(4.dp),
    ) {
        VeloceArtworkImage(
            url = item.displayThumbnailUrl,
            contentDescription = item.title,
            shape = if (isArtist) CircleShape else RoundedCornerShape(8.dp),
            modifier = Modifier.size(140.dp),
        )
        Spacer(Modifier.height(7.dp))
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun VeloceSongRow(
    song: SongItem,
    isPlayingNow: Boolean = false,
    onClick: () -> Unit,
    onMoreClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    isSelectionMode: Boolean = false,
    isSelected: Boolean = false,
    onSwipePlayNext: (() -> Unit)? = null,
    onSwipeAddToPlaylist: (() -> Unit)? = null,
    swipeEnabled: Boolean = true,
    showPlayCount: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val themeState = LocalVeloceThemeState.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val swipeOffset = remember { Animatable(0f) }
    val density = LocalDensity.current
    val swipeThresholdPx = with(density) { 78.dp.toPx() }
    val rightDeadZonePx = with(density) { 68.dp.toPx() }
    val leftDeadZonePx = with(density) { 18.dp.toPx() }
    val layoutSpec = LocalVeloceLayoutSpec.current
    val allowSwipe =
        swipeEnabled &&
            !isSelectionMode &&
            Settings.shared.effectiveGestureSongRowSwipe(layoutSpec.isTablet) &&
            (onSwipePlayNext != null || onSwipeAddToPlaylist != null)

    val titleColor = if (isPlayingNow) themeState.accentColor else Color.White
    val artistText = song.artists.joinToString(", ") { it.name }.ifBlank { "-" }
    val playCountSegment = song.playCountText?.takeIf { showPlayCount && it.isNotBlank() }
    val durationText =
        song.duration?.takeIf { it > 0L }?.let { sec ->
            val m = sec / 60
            val s = sec % 60
            "$m:${s.toString().padStart(2, '0')}"
        }
    val subtitle = listOfNotNull(artistText, playCountSegment, durationText).joinToString(" • ")

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(62.dp)
                .clip(RoundedCornerShape(10.dp)),
    ) {
        if (allowSwipe && abs(swipeOffset.value) > 4f) {
            val isRight = swipeOffset.value > 0f
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            if (isRight) {
                                themeState.accentColor.copy(alpha = 0.24f)
                            } else {
                                Color(0xFF38BDF8).copy(alpha = 0.24f)
                            },
                        ).padding(horizontal = 20.dp),
                contentAlignment = if (isRight) Alignment.CenterStart else Alignment.CenterEnd,
            ) {
                Icon(
                    imageVector = if (isRight) VeloceIcons.QueueNext else VeloceIcons.PlaylistAdd,
                    contentDescription = null,
                    tint = if (isRight) themeState.accentColor else Color(0xFF38BDF8),
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .offset { IntOffset(swipeOffset.value.roundToInt(), 0) }
                    .background(if (isSelected) themeState.accentColor.copy(alpha = 0.16f) else Color.Transparent)
                    .then(
                        if (allowSwipe) {
                            Modifier.pointerInput(song.id, onSwipePlayNext, onSwipeAddToPlaylist) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    val startX = down.position.x
                                    // Dead-zone near outer left edge and right-side ⋮ menu area
                                    if (startX < leftDeadZonePx || startX > size.width - rightDeadZonePx) {
                                        return@awaitEachGesture
                                    }
                                    val slop = viewConfiguration.touchSlop * 1.45f
                                    var accX = 0f
                                    var accY = 0f
                                    var horizontalLocked = false

                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) {
                                            if (horizontalLocked) {
                                                val final = swipeOffset.value
                                                scope.launch {
                                                    if (final >= swipeThresholdPx && onSwipePlayNext != null) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        onSwipePlayNext()
                                                    } else if (final <= -swipeThresholdPx && onSwipeAddToPlaylist != null) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        onSwipeAddToPlaylist()
                                                    }
                                                    swipeOffset.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                                                }
                                            }
                                            break
                                        }
                                        val delta = change.positionChange()
                                        if (!horizontalLocked) {
                                            accX += delta.x
                                            accY += delta.y
                                            if (abs(accY) > slop * 0.75f && abs(accY) > abs(accX)) {
                                                break
                                            }
                                            if (abs(accX) > slop && abs(accX) > abs(accY) * 1.35f) {
                                                horizontalLocked = true
                                                change.consume()
                                                val next =
                                                    (swipeOffset.value + accX).coerceIn(
                                                        -swipeThresholdPx * 1.35f,
                                                        swipeThresholdPx * 1.35f,
                                                    )
                                                scope.launch { swipeOffset.snapTo(next) }
                                            }
                                        } else {
                                            change.consume()
                                            val next =
                                                (swipeOffset.value + delta.x).coerceIn(
                                                    -swipeThresholdPx * 1.35f,
                                                    swipeThresholdPx * 1.35f,
                                                )
                                            scope.launch { swipeOffset.snapTo(next) }
                                        }
                                    }
                                    if (horizontalLocked && swipeOffset.value != 0f) {
                                        scope.launch { swipeOffset.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
                                    }
                                }
                            }
                        } else {
                            Modifier
                        },
                    ).combinedClickable(
                        onClick = onClick,
                        onLongClick = {
                            if (onLongClick != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onLongClick()
                            }
                        },
                    ).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isSelectionMode) {
                Icon(
                    imageVector = VeloceIcons.CheckCircle,
                    contentDescription = null,
                    tint = if (isSelected) themeState.accentColor else Color.White.copy(alpha = 0.35f),
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(10.dp))
            }
            VeloceArtworkImage(
                url = song.displayThumbnailUrl,
                contentDescription = song.title,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.size(48.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.veloceLimitedMarquee(enabled = isPlayingNow, iterations = 2),
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = themeState.secondaryTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (onMoreClick != null && !isSelectionMode) {
                IconButton(
                    onClick = onMoreClick,
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = VeloceIcons.MoreVert,
                        contentDescription = null,
                        tint = themeState.secondaryTextColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun VeloceThemeChip(
    label: String,
    selected: Boolean,
    themeState: VeloceThemeState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .veloceSurface(shape = CircleShape, elevated = selected, state = themeState)
                .then(
                    if (selected) {
                        Modifier
                            .background(themeState.accentColor.copy(alpha = if (themeState.isGlassSurface) 0.82f else 1f))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                    } else {
                        Modifier
                    },
                ).clickable(onClick = onClick)
                .padding(horizontal = 15.dp, vertical = 7.5.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) themeState.onAccentColor else Color.White.copy(alpha = 0.92f),
            maxLines = 1,
        )
    }
}

@Composable
fun VeloceInlineSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    themeState: VeloceThemeState,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .height(46.dp)
                .veloceSurface(shape = CircleShape, elevated = true, state = themeState)
                .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = VeloceIcons.Search,
            contentDescription = null,
            tint = themeState.accentColor,
            modifier = Modifier.size(18.dp),
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = themeState.secondaryTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                cursorBrush = SolidColor(themeState.accentColor),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            )
        }
        IconButton(
            onClick = {
                if (query.isNotEmpty()) {
                    onQueryChange("")
                } else {
                    onClose()
                }
            },
            modifier = Modifier.size(30.dp),
        ) {
            Icon(
                imageVector = VeloceIcons.Close,
                contentDescription = null,
                tint = themeState.secondaryTextColor,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Official Veloce brand emblem rendering the exact sculptural V + acoustic play-prism launcher icon
 * inside a sleek obsidian squircle badge.
 */
@Composable
fun VeloceBrandLogo(
    size: Dp = 32.dp,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape((size * 0.28f).coerceAtLeast(7.dp))
    Box(
        modifier =
            modifier
                .size(size)
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF070C17), Color(0xFF10192D), Color(0xFF0B1020)),
                    ),
                )
                .border(1.dp, Color.White.copy(alpha = 0.16f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = "Veloce",
            modifier =
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = 1.44f
                        scaleY = 1.44f
                    },
        )
    }
}
