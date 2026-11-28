package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SwopnoDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = EmeraldDeepest,
    primaryContainer = EmeraldVelvet,
    onPrimaryContainer = ChampagneBright,
    secondary = EmeraldSoft,
    onSecondary = TextPrimaryLight,
    secondaryContainer = EmeraldRich,
    onSecondaryContainer = ChampagneBright,
    tertiary = ChampagneBright,
    onTertiary = EmeraldDeepest,
    background = EmeraldDeepest,
    onBackground = TextPrimaryLight,
    surface = EmeraldDeep,
    onSurface = TextPrimaryLight,
    surfaceVariant = GlassSurfaceDark,
    onSurfaceVariant = TextSecondaryLight,
    outline = GlassBorderLight,
    outlineVariant = GlassBorderSubtle,
    error = StatusDanger,
    onError = Color.White
)

private val SwopnoLightColorScheme = lightColorScheme(
    primary = EmeraldVelvet,
    onPrimary = Color.White,
    primaryContainer = ChampagneSoft,
    onPrimaryContainer = EmeraldDeepest,
    secondary = ChampagneMuted,
    onSecondary = Color.White,
    secondaryContainer = EmeraldRich,
    onSecondaryContainer = ChampagneBright,
    background = IvoryBackground,
    onBackground = TextPrimaryDark,
    surface = IvorySurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = IvoryGlass,
    onSurfaceVariant = TextSecondaryDark,
    outline = ChampagneMuted.copy(alpha = 0.45f),
    outlineVariant = EmeraldDeep.copy(alpha = 0.14f),
    error = Color(0xFFDC2626),
    onError = Color.White
)

val SwopnoShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun SwopnoTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SwopnoDarkColorScheme else SwopnoLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = SwopnoTypography,
        shapes = SwopnoShapes,
        content = content
    )
}
