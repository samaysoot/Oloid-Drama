package com.shortdrama.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

private val ShortDramaColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = BrandOnPrimary,
    primaryContainer = BrandPrimaryContainer,
    onPrimaryContainer = BrandOnPrimaryContainer,
    secondary = BrandSecondary,
    onSecondary = BrandOnPrimary,
    background = BrandBackground,
    onBackground = BrandOnBackground,
    surface = BrandSurface,
    onSurface = BrandOnSurface,
    surfaceVariant = BrandSurfaceVariant,
    onSurfaceVariant = BrandOnSurfaceVariant,
    outline = BrandOutline,
    error = BrandLogoRed,
    onError = BrandOnPrimary,
)

private val ShortDramaDarkColorScheme = darkColorScheme(
    primary = DarkBrandPrimary,
    onPrimary = DarkBackground,
    primaryContainer = DarkIconBox,
    onPrimaryContainer = DarkOnBackground,
    secondary = DarkAccentRed,
    onSecondary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkIconBox,
    onSurfaceVariant = DarkSecondaryText,
    outline = DarkOutline,
    error = DarkAccentRed,
    onError = DarkBackground,
)

val ShortDramaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun ShortDramaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalExtraColors provides if (darkTheme) DarkExtraColors else LightExtraColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) ShortDramaDarkColorScheme else ShortDramaColorScheme,
            typography = ShortDramaTypography,
            shapes = ShortDramaShapes,
            content = content,
        )
    }
}
