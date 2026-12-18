package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val KrushiLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = SoftMintContainer,
    onPrimaryContainer = ForestGreen,
    secondary = LeafGreen,
    onSecondary = Color.White,
    secondaryContainer = PaleMintSurface,
    onSecondaryContainer = DeepLeafGreen,
    tertiary = SoftYellow,
    onTertiary = DarkCharcoal,
    tertiaryContainer = WarmGoldContainer,
    onTertiaryContainer = DarkCharcoal,
    background = LightCream,
    onBackground = DarkCharcoal,
    surface = CardWhite,
    onSurface = DarkCharcoal,
    surfaceVariant = SoftSageSurface,
    onSurfaceVariant = MutedGrey,
    outline = OutlineSage,
    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedContainer,
    onErrorContainer = AlertRed
)

private val KrushiDarkColorScheme = darkColorScheme(
    primary = DarkPrimaryGreen,
    onPrimary = Color(0xFF0A290D),
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkSecondaryGreen,
    secondary = DarkSecondaryGreen,
    onSecondary = Color(0xFF0D2B10),
    secondaryContainer = DarkFieldSurfaceVariant,
    onSecondaryContainer = DarkOnSurface,
    tertiary = DarkAccentYellow,
    onTertiary = Color(0xFF2B2000),
    tertiaryContainer = DarkAccentContainer,
    onTertiaryContainer = DarkAccentYellow,
    background = DarkFieldBackground,
    onBackground = DarkOnSurface,
    surface = DarkFieldSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkFieldSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = Color(0xFFEF9A9A),
    onError = Color(0xFF4A0A0A),
    errorContainer = Color(0xFF5D1717),
    onErrorContainer = Color(0xFFFFCDD2)
)

val KrushiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KrushiSahayakTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useDevanagari: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) KrushiDarkColorScheme else KrushiLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = if (useDevanagari) KrushiDevanagariTypography else KrushiTypography,
        shapes = KrushiShapes,
        content = content
    )
}
