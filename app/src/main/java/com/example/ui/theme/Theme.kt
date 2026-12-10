package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = OnTerracotta,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = AcaciaSecondary,
    onSecondary = OnAcacia,
    secondaryContainer = AcaciaContainer,
    onSecondaryContainer = OnAcaciaContainer,
    tertiary = OchreTertiary,
    onTertiary = OnOchre,
    tertiaryContainer = OchreContainer,
    onTertiaryContainer = OnOchreContainer,
    background = ParchmentBackground,
    onBackground = EspressoInk,
    surface = ParchmentBackground,
    onSurface = EspressoInk,
    surfaceVariant = SoapstoneSurfaceVariant,
    onSurfaceVariant = WarmStoneInk,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = ErrorLight,
    errorContainer = ErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaDark,
    onPrimary = OnTerracottaDark,
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = OnTerracottaContainerDark,
    secondary = AcaciaDark,
    onSecondary = OnAcaciaDark,
    secondaryContainer = AcaciaContainerDark,
    onSecondaryContainer = OnAcaciaContainerDark,
    tertiary = OchreDark,
    onTertiary = OnOchreDark,
    tertiaryContainer = OchreContainerDark,
    onTertiaryContainer = OnOchreContainerDark,
    background = BasaltBackground,
    onBackground = IvoryInk,
    surface = BasaltBackground,
    onSurface = IvoryInk,
    surfaceVariant = BasaltSurfaceVariant,
    onSurfaceVariant = WarmAshInk,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outline = BasaltOutline,
    outlineVariant = BasaltOutlineVariant,
    error = ErrorDark,
    errorContainer = ErrorContainerDark
)

val ShonaBridgeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShonaBridgeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ShonaBridgeTypography,
        shapes = ShonaBridgeShapes,
        content = content
    )
}
