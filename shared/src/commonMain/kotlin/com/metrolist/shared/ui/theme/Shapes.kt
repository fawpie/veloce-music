/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.constants.ThumbnailCornerRadius
import com.metrolist.shared.settings.Settings

val MetrolistShapes: Shapes
    get() =
        if (Settings.shared.veloceSpotifyUiEnabled) {
            Shapes(
                extraSmall = RoundedCornerShape(8.dp),
                small = RoundedCornerShape(10.dp),
                medium = RoundedCornerShape(14.dp),
                large = RoundedCornerShape(18.dp),
                extraLarge = RoundedCornerShape(22.dp),
            )
        } else {
            Shapes(
                extraSmall = RoundedCornerShape(16.dp),
                small = RoundedCornerShape(20.dp),
                medium = RoundedCornerShape(24.dp),
                large = RoundedCornerShape(28.dp),
                extraLarge = RoundedCornerShape(32.dp),
            )
        }

object ComponentShapes {
    val CardShape get() = RoundedCornerShape(if (Settings.shared.veloceSpotifyUiEnabled) 12.dp else 20.dp)
    val BottomSheetShape get() = RoundedCornerShape(topStart = if (Settings.shared.veloceSpotifyUiEnabled) 20.dp else 32.dp, topEnd = if (Settings.shared.veloceSpotifyUiEnabled) 20.dp else 32.dp)
    val SmallThumbnailShape get() = RoundedCornerShape(if (Settings.shared.veloceSpotifyUiEnabled) 6.dp else uiEnhanced(4.dp, 8.dp))
    val ThumbnailShape get() = RoundedCornerShape(if (Settings.shared.veloceSpotifyUiEnabled) 8.dp else uiEnhanced(6.dp, 12.dp))
    val AlbumArtShape get() = RoundedCornerShape(if (Settings.shared.veloceSpotifyUiEnabled) 12.dp else uiEnhanced(16.dp, 32.dp))
    val MenuExteriorShape get() = RoundedCornerShape(if (Settings.shared.veloceSpotifyUiEnabled) 18.dp else 28.dp)
    val MenuGroupShape get() = RoundedCornerShape(if (Settings.shared.veloceSpotifyUiEnabled) 12.dp else 20.dp)
    val MenuItemShape get() = RoundedCornerShape(8.dp)
    val SearchExteriorCornerRadius = 24.dp
    val SearchItemCornerRadius = 6.dp
}

fun <T> uiEnhanced(
    legacy: T,
    enhanced: T,
): T = if (Settings.shared.uiEnhancements) enhanced else legacy

fun gridCellShape(): RoundedCornerShape = RoundedCornerShape(uiEnhanced(ThumbnailCornerRadius, 12.dp))

fun gridCellInset(): Dp = uiEnhanced(1.dp, 4.dp)
