package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AdventureColorScheme = darkColorScheme(
    primary = StormCyan,
    onPrimary = VoidNight,
    primaryContainer = StormCyanDark,
    onPrimaryContainer = IceWhite,
    secondary = EmberGold,
    onSecondary = VoidNight,
    secondaryContainer = EmberOrange,
    onSecondaryContainer = VoidNight,
    tertiary = MysticViolet,
    onTertiary = IceWhite,
    tertiaryContainer = MysticVioletDark,
    onTertiaryContainer = IceWhite,
    background = VoidNight,
    onBackground = IceWhite,
    surface = DeepSlate,
    onSurface = IceWhite,
    surfaceVariant = PanelSlate,
    onSurfaceVariant = MistGray,
    outline = PanelBorder,
    error = CrimsonHp,
    onError = IceWhite
)

private val AdventureShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(16.dp)
)

@Composable
fun YourAdventureTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AdventureColorScheme,
        typography = AppTypography,
        shapes = AdventureShapes,
        content = content
    )
}
