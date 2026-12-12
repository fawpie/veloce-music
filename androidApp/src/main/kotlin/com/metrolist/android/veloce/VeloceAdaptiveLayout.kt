package com.metrolist.android.veloce

import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.size.Size
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.VeloceLayoutModeOverride
import java.util.Collections

enum class VeloceDeviceLayoutMode {
    PHONE_PORTRAIT,
    PHONE_LANDSCAPE,
    TABLET_PORTRAIT,
    TABLET_LANDSCAPE,
}

data class VeloceLayoutSpec(
    val mode: VeloceDeviceLayoutMode,
    val widthDp: Dp,
    val heightDp: Dp,
    val smallestWidthDp: Int,
) {
    val isTablet: Boolean
        get() = mode == VeloceDeviceLayoutMode.TABLET_PORTRAIT || mode == VeloceDeviceLayoutMode.TABLET_LANDSCAPE

    val isLandscape: Boolean
        get() = mode == VeloceDeviceLayoutMode.PHONE_LANDSCAPE || mode == VeloceDeviceLayoutMode.TABLET_LANDSCAPE

    val isPhoneLandscape: Boolean
        get() = mode == VeloceDeviceLayoutMode.PHONE_LANDSCAPE

    val isTabletLandscape: Boolean
        get() = mode == VeloceDeviceLayoutMode.TABLET_LANDSCAPE

    val isTabletPortrait: Boolean
        get() = mode == VeloceDeviceLayoutMode.TABLET_PORTRAIT

    val useSideNavigation: Boolean
        get() = mode != VeloceDeviceLayoutMode.PHONE_PORTRAIT

    val useExpandedSidebar: Boolean
        get() = isTabletLandscape && widthDp >= 820.dp

    val useTabletPlayerBar: Boolean
        get() = isTablet

    val gridColumns: Int
        get() =
            when (mode) {
                VeloceDeviceLayoutMode.PHONE_PORTRAIT -> 2
                VeloceDeviceLayoutMode.PHONE_LANDSCAPE -> 3
                VeloceDeviceLayoutMode.TABLET_PORTRAIT -> 3
                VeloceDeviceLayoutMode.TABLET_LANDSCAPE -> if (widthDp >= 1100.dp) 5 else 4
            }

    val speedDialColumns: Int
        get() =
            when (mode) {
                VeloceDeviceLayoutMode.PHONE_PORTRAIT -> 3
                VeloceDeviceLayoutMode.PHONE_LANDSCAPE -> 4
                VeloceDeviceLayoutMode.TABLET_PORTRAIT -> 4
                VeloceDeviceLayoutMode.TABLET_LANDSCAPE -> 5
            }

    val songGridColumns: Int
        get() =
            when (mode) {
                VeloceDeviceLayoutMode.PHONE_PORTRAIT -> 1
                VeloceDeviceLayoutMode.PHONE_LANDSCAPE -> 2
                VeloceDeviceLayoutMode.TABLET_PORTRAIT -> 2
                VeloceDeviceLayoutMode.TABLET_LANDSCAPE -> 2
            }

    val horizontalPadding: Dp
        get() =
            when (mode) {
                VeloceDeviceLayoutMode.PHONE_PORTRAIT -> 16.dp
                VeloceDeviceLayoutMode.PHONE_LANDSCAPE -> 18.dp
                VeloceDeviceLayoutMode.TABLET_PORTRAIT -> 22.dp
                VeloceDeviceLayoutMode.TABLET_LANDSCAPE -> 26.dp
            }
}

val LocalVeloceLayoutSpec =
    compositionLocalOf {
        VeloceLayoutSpec(
            mode = VeloceDeviceLayoutMode.PHONE_PORTRAIT,
            widthDp = 412.dp,
            heightDp = 915.dp,
            smallestWidthDp = 412,
        )
    }

@Composable
fun rememberVeloceLayoutSpec(
    maxWidth: Dp? = null,
    maxHeight: Dp? = null,
): VeloceLayoutSpec {
    val config = LocalConfiguration.current
    val widthDp = maxWidth ?: config.screenWidthDp.dp
    val heightDp = maxHeight ?: config.screenHeightDp.dp
    val sw =
        if (maxWidth != null && maxHeight != null) {
            minOf(maxWidth.value, maxHeight.value).toInt()
        } else {
            config.smallestScreenWidthDp.takeIf { it > 0 } ?: minOf(config.screenWidthDp, config.screenHeightDp)
        }
    val isLandscape =
        if (maxWidth != null && maxHeight != null) {
            maxWidth > maxHeight
        } else {
            config.orientation == Configuration.ORIENTATION_LANDSCAPE || widthDp > heightDp
        }
    val layoutOverride = Settings.shared.veloceLayoutModeOverride
    val effectiveIsTablet =
        when (layoutOverride) {
            VeloceLayoutModeOverride.AUTO -> sw >= 600
            VeloceLayoutModeOverride.PHONE -> false
            VeloceLayoutModeOverride.TABLET -> true
        }
    val mode =
        when {
            effectiveIsTablet && isLandscape -> VeloceDeviceLayoutMode.TABLET_LANDSCAPE
            effectiveIsTablet -> VeloceDeviceLayoutMode.TABLET_PORTRAIT
            isLandscape -> VeloceDeviceLayoutMode.PHONE_LANDSCAPE
            else -> VeloceDeviceLayoutMode.PHONE_PORTRAIT
        }
    return remember(mode, widthDp, heightDp, sw) {
        VeloceLayoutSpec(
            mode = mode,
            widthDp = widthDp,
            heightDp = heightDp,
            smallestWidthDp = sw,
        )
    }
}

/**
 * Proactive Coil disk + memory prefetcher so artwork tiles appear instantly without black boxes.
 */
object VeloceImagePrefetcher {
    private val prefetched = Collections.synchronizedSet(LinkedHashSet<String>())
    private const val MAX_TRACKED = 400

    fun prefetchUrls(
        context: Context,
        urls: Iterable<String?>,
        sizePx: Int = 512,
        maxBatch: Int = 24,
    ) {
        val settings = Settings.shared
        val limit =
            when {
                settings.veloceDataSaverEnabled -> minOf(maxBatch, 6)
                settings.veloceBatterySaverEnabled -> minOf(maxBatch, 10)
                else -> maxBatch
            }
        val effectiveSize = if (settings.veloceDataSaverEnabled) minOf(sizePx, 320) else sizePx
        val loader = SingletonImageLoader.get(context.applicationContext)
        var count = 0
        for (raw in urls) {
            if (count >= limit) break
            val url = raw?.trim()?.takeIf { it.startsWith("http") } ?: continue
            val cacheKey = "$url@$effectiveSize"
            val added =
                synchronized(prefetched) {
                    if (prefetched.size >= MAX_TRACKED) {
                        val iter = prefetched.iterator()
                        repeat(60) {
                            if (iter.hasNext()) {
                                iter.next()
                                iter.remove()
                            }
                        }
                    }
                    prefetched.add(cacheKey)
                }
            if (!added) continue
            val req =
                ImageRequest
                    .Builder(context.applicationContext)
                    .data(url)
                    .size(Size(effectiveSize, effectiveSize))
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .build()
            loader.enqueue(req)
            count++
        }
    }
}

@Composable
fun VelocePrefetchImages(
    urls: List<String?>,
    sizePx: Int = 512,
    maxBatch: Int = 24,
) {
    val context = LocalContext.current
    val key = remember(urls) { urls.take(maxBatch).joinToString("|") }
    LaunchedEffect(key) {
        if (urls.isNotEmpty()) {
            VeloceImagePrefetcher.prefetchUrls(context, urls, sizePx = sizePx, maxBatch = maxBatch)
        }
    }
}

/**
 * Smooth artwork image with themed shimmer placeholder (no harsh black boxes) and crossfade.
 */
@Composable
fun VeloceArtworkImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: Shape? = null,
    contentScale: ContentScale = ContentScale.Crop,
    crossfadeMs: Int = 180,
) {
    val context = LocalContext.current
    val themeState = LocalVeloceThemeState.current
    val batterySaver = Settings.shared.veloceBatterySaverEnabled
    var loaded by remember(url) { mutableStateOf(false) }

    val baseTone = themeState.accentColor.copy(alpha = 0.16f)
    val midTone = Color.White.copy(alpha = 0.08f)
    val shimmerShift =
        if (!loaded && !batterySaver) {
            val transition = rememberInfiniteTransition(label = "veloceArtShimmer")
            val v by transition.animateFloat(
                initialValue = -0.5f,
                targetValue = 1.5f,
                animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
                label = "veloceArtShimmerShift",
            )
            v
        } else {
            0.5f
        }

    val placeholderBrush =
        if (!loaded) {
            Brush.linearGradient(
                colors = listOf(Color(0xFF1A1F28), baseTone, midTone, Color(0xFF161B23)),
                start = Offset(shimmerShift * 260f - 140f, 0f),
                end = Offset(shimmerShift * 260f + 140f, 260f),
            )
        } else {
            null
        }

    val request =
        remember(url, crossfadeMs) {
            ImageRequest
                .Builder(context)
                .data(url)
                .crossfade(if (batterySaver) 0 else crossfadeMs)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .build()
        }

    Box(
        modifier =
            modifier
                .then(if (shape != null) Modifier.clip(shape) else Modifier)
                .then(if (placeholderBrush != null) Modifier.background(placeholderBrush) else Modifier),
    ) {
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            contentScale = contentScale,
            onSuccess = { loaded = true },
            onError = { loaded = true },
            modifier = Modifier.fillMaxSize(),
        )
    }
}
