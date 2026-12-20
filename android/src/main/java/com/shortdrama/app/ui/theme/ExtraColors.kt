package com.shortdrama.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class ExtraColors(
    val cardFill: Color,
    val iconBox: Color,
    val mutedText: Color,
    val mutedIcon: Color,
    val accentRed: Color,
    val searchSurface: Color,
    val searchSurfaceTop: Color,
    val searchActivePill: Color,
    val searchActiveLabel: Color,
)

val LocalExtraColors = staticCompositionLocalOf {
    ExtraColors(
        cardFill = CardFillLight,
        iconBox = IconBoxLight,
        mutedText = MutedTextLight,
        mutedIcon = MutedIconLight,
        accentRed = BrandLogoRed,
        searchSurface = SearchSurfaceColor,
        searchSurfaceTop = SearchSurfaceTopColor,
        searchActivePill = SearchActivePill,
        searchActiveLabel = SearchActiveLabel,
    )
}

val LightExtraColors = ExtraColors(
    cardFill = CardFillLight,
    iconBox = IconBoxLight,
    mutedText = MutedTextLight,
    mutedIcon = MutedIconLight,
    accentRed = BrandLogoRed,
    searchSurface = SearchSurfaceColor,
    searchSurfaceTop = SearchSurfaceTopColor,
    searchActivePill = SearchActivePill,
    searchActiveLabel = SearchActiveLabel,
)

val DarkExtraColors = ExtraColors(
    cardFill = CardFillDark,
    iconBox = IconBoxDark,
    mutedText = MutedTextDark,
    mutedIcon = MutedIconDark,
    accentRed = DarkAccentRed,
    searchSurface = DarkSearchSurface,
    searchSurfaceTop = DarkSearchSurfaceTop,
    searchActivePill = DarkSearchActivePill,
    searchActiveLabel = DarkSearchActiveLabel,
)

object ExtraColorsProvider {
    val current: ExtraColors
        @Composable get() = LocalExtraColors.current
}
