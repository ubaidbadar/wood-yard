package pk.woodyard.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val YardLightColorScheme = lightColorScheme(
    primary = YardColors.Primary,
    onPrimary = YardColors.Surface,
    primaryContainer = YardColors.PositiveContainer,
    onPrimaryContainer = YardColors.PositiveContent,
    secondary = YardColors.Muted,
    onSecondary = YardColors.Surface,
    secondaryContainer = YardColors.NeutralContainer,
    onSecondaryContainer = YardColors.NeutralContent,
    tertiary = YardColors.Accent,
    onTertiary = YardColors.Ink,
    tertiaryContainer = YardColors.AmberContainer,
    onTertiaryContainer = YardColors.AmberContent,
    background = YardColors.Background,
    onBackground = YardColors.Ink,
    surface = YardColors.Surface,
    onSurface = YardColors.Ink,
    surfaceVariant = YardColors.NeutralContainer,
    onSurfaceVariant = YardColors.Muted,
    surfaceTint = YardColors.Primary,
    inverseSurface = YardColors.Ink,
    inverseOnSurface = YardColors.Background,
    inversePrimary = YardColors.PositiveContainer,
    error = YardColors.DestructiveContent,
    onError = YardColors.Surface,
    errorContainer = YardColors.DestructiveContainer,
    onErrorContainer = YardColors.DestructiveContent,
    outline = YardColors.FieldBorder,
    outlineVariant = YardColors.CardBorder,
    scrim = Color(0x52000000),
    surfaceBright = YardColors.Surface,
    surfaceDim = YardColors.Background,
    surfaceContainer = YardColors.Surface,
    surfaceContainerHigh = YardColors.Surface,
    surfaceContainerHighest = YardColors.Surface,
    surfaceContainerLow = YardColors.Surface,
    surfaceContainerLowest = YardColors.Surface,
    primaryFixed = YardColors.PositiveContainer,
    primaryFixedDim = YardColors.Primary,
    onPrimaryFixed = YardColors.Primary,
    onPrimaryFixedVariant = YardColors.Muted,
    secondaryFixed = YardColors.NeutralContainer,
    secondaryFixedDim = YardColors.Muted,
    onSecondaryFixed = YardColors.Ink,
    onSecondaryFixedVariant = YardColors.Muted,
    tertiaryFixed = YardColors.AmberContainer,
    tertiaryFixedDim = YardColors.WarningContent,
    onTertiaryFixed = YardColors.WarningContent,
    onTertiaryFixedVariant = YardColors.WarningContent,
)

private val YardMaterialShapes = Shapes(
    extraSmall = YardShapes.tag,
    small = YardShapes.segment,
    medium = YardShapes.control,
    large = YardShapes.card,
    extraLarge = YardShapes.hero,
)

/**
 * Wood Yard uses the supplied light Lakri design system. The proposed dark palette is kept
 * as tokens only; the product remains light-theme-only until dark mode is explicitly requested.
 * Dynamic color is intentionally disabled so device wallpaper cannot alter the brand.
 */
@Composable
fun WoodYardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = YardLightColorScheme,
        typography = YardTypography,
        shapes = YardMaterialShapes,
        content = content,
    )
}
