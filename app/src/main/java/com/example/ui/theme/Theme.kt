package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ChianSemanticColors(
    val success: Color,
    val heroScrimTop: Color,
    val heroScrimBottom: Color,
    val goldAccent: Color,
    val oliveAccent: Color,
)

val LocalChianColors = staticCompositionLocalOf {
    ChianSemanticColors(
        success = SuccessOlive,
        heroScrimTop = HeroOverlayTop,
        heroScrimBottom = HeroOverlayBottom,
        goldAccent = WarmGoldAccent,
        oliveAccent = OliveTertiary,
    )
}

private val LightColorScheme = lightColorScheme(
    primary = EspressoPrimary,
    onPrimary = EspressoOnPrimary,
    primaryContainer = EspressoContainer,
    onPrimaryContainer = EspressoOnContainer,
    secondary = TerracottaSecondary,
    onSecondary = TerracottaOnSecondary,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = TerracottaOnContainer,
    tertiary = OliveTertiary,
    onTertiary = OliveOnTertiary,
    tertiaryContainer = OliveContainer,
    onTertiaryContainer = OliveOnContainer,
    background = BeigeBackground,
    onBackground = BeigeOnBackground,
    surface = BeigeSurface,
    onSurface = BeigeOnSurface,
    surfaceVariant = BeigeSurfaceVariant,
    onSurfaceVariant = BeigeOnSurfaceVariant,
    surfaceContainerLow = BeigeSurfaceContainerLow,
    surfaceContainer = BeigeSurfaceContainer,
    surfaceContainerHigh = BeigeSurfaceContainerHigh,
    outline = BeigeOutline,
    outlineVariant = BeigeOutlineVariant,
    error = ErrorRed,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkSandPrimary,
    onPrimary = DarkSandOnPrimary,
    primaryContainer = DarkSandContainer,
    onPrimaryContainer = DarkSandOnContainer,
    secondary = DarkTerracottaSecondary,
    onSecondary = DarkTerracottaOnSecondary,
    secondaryContainer = DarkTerracottaContainer,
    onSecondaryContainer = DarkTerracottaOnContainer,
    tertiary = DarkOliveTertiary,
    onTertiary = DarkOliveOnTertiary,
    tertiaryContainer = DarkOliveContainer,
    onTertiaryContainer = DarkOliveOnContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainerHigh,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkErrorRed,
)

val ChianShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun ChianHomesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) {
        ChianSemanticColors(
            success = DarkSuccessOlive,
            heroScrimTop = HeroOverlayTop,
            heroScrimBottom = HeroOverlayBottom,
            goldAccent = DarkWarmGoldAccent,
            oliveAccent = DarkOliveTertiary,
        )
    } else {
        ChianSemanticColors(
            success = SuccessOlive,
            heroScrimTop = HeroOverlayTop,
            heroScrimBottom = HeroOverlayBottom,
            goldAccent = WarmGoldAccent,
            oliveAccent = OliveTertiary,
        )
    }

    CompositionLocalProvider(LocalChianColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ChianTypography,
            shapes = ChianShapes,
            content = content,
        )
    }
}
