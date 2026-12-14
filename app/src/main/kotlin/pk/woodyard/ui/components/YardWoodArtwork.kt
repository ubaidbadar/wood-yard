package pk.woodyard.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardRadii
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

enum class YardWoodArtworkType {
    SHEESHAM,
    KIKAR,
    DEODAR,
    POPLAR,
    SAFEDA,
    SAWDUST,
    GENERIC,
}

private data class WoodArtworkPalette(
    val base: Color,
    val ring: Color,
    val highlight: Color,
)

private fun paletteFor(type: YardWoodArtworkType) = when (type) {
    YardWoodArtworkType.SHEESHAM -> WoodArtworkPalette(Color(0xFF92502E), Color(0xFF5C2C19), Color(0xFFB9774D))
    YardWoodArtworkType.KIKAR -> WoodArtworkPalette(Color(0xFFA96C36), Color(0xFF74401F), Color(0xFFC18A52))
    YardWoodArtworkType.DEODAR -> WoodArtworkPalette(Color(0xFFC99D5A), Color(0xFF956D35), Color(0xFFE0BC7A))
    YardWoodArtworkType.POPLAR -> WoodArtworkPalette(Color(0xFFE8D6AD), Color(0xFFB99C69), Color(0xFFF0E2C5))
    YardWoodArtworkType.SAFEDA -> WoodArtworkPalette(Color(0xFFCBAF96), Color(0xFF9B7D63), Color(0xFFDEC5AD))
    YardWoodArtworkType.SAWDUST -> WoodArtworkPalette(Color(0xFFD8B46C), Color(0xFFA57A37), Color(0xFFE6C98D))
    YardWoodArtworkType.GENERIC -> WoodArtworkPalette(Color(0xFFE2D2B6), Color(0xFFB69B75), Color(0xFFF1E4CF))
}

/** Lightweight vector-style wood grain artwork; no raster thumbnails or image dependencies. */
@Composable
fun YardWoodArtwork(
    type: YardWoodArtworkType,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val palette = paletteFor(type)
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(YardRadii.control))
            .background(palette.base)
            .semantics(mergeDescendants = true) {
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                }
            },
    ) {
        drawRect(palette.base)
        if (type == YardWoodArtworkType.SAWDUST) {
            val dots = listOf(
                Offset(0.16f, 0.24f), Offset(0.42f, 0.18f), Offset(0.74f, 0.31f),
                Offset(0.29f, 0.58f), Offset(0.61f, 0.66f), Offset(0.84f, 0.78f),
                Offset(0.12f, 0.84f), Offset(0.48f, 0.42f),
            )
            dots.forEachIndexed { index, point ->
                drawCircle(
                    color = if (index % 2 == 0) palette.ring else palette.highlight,
                    radius = size.minDimension * if (index % 3 == 0) 0.035f else 0.024f,
                    center = Offset(size.width * point.x, size.height * point.y),
                )
            }
        } else {
            val center = Offset(size.width * 0.48f, size.height * 0.52f)
            val radii = listOf(0.13f, 0.27f, 0.42f, 0.58f, 0.76f, 0.96f)
            radii.forEachIndexed { index, fraction ->
                drawCircle(
                    color = if (index % 2 == 0) palette.ring else palette.highlight,
                    radius = size.minDimension * fraction,
                    center = center,
                    style = Stroke(width = if (index == 0) 2.2.dp.toPx() else 1.7.dp.toPx()),
                )
            }
        }
    }
}

private fun actionColors(tone: YardIconTone): Pair<Color, Color> = when (tone) {
    YardIconTone.POSITIVE -> YardColors.PositiveContainer to YardColors.Primary
    YardIconTone.AMBER -> YardColors.AmberContainer to YardColors.AmberContent
    YardIconTone.NEUTRAL -> YardColors.NeutralContainer to YardColors.Ink
    YardIconTone.DESTRUCTIVE -> YardColors.DestructiveContainer to YardColors.DestructiveContent
}

/** Compact dashboard action used in the four-column quick-action grid. */
@Composable
fun YardQuickAction(
    title: String,
    icon: YardIcon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: YardIconTone = YardIconTone.POSITIVE,
    enabled: Boolean = true,
) {
    val (container, content) = actionColors(tone)
    Surface(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(YardRadii.control),
        color = Color.Transparent,
        contentColor = YardColors.Ink,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(vertical = YardSpacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(if (enabled) container else YardColors.NeutralContainer),
                contentAlignment = Alignment.Center,
            ) {
                WoodYardIcon(
                    icon = icon,
                    contentDescription = null,
                    size = YardIconSize.STANDARD,
                    tint = if (enabled) content else YardColors.Muted,
                )
            }
            Text(
                text = title,
                style = YardTypeScale.bodySemibold,
                color = if (enabled) YardColors.Ink else YardColors.Muted,
            )
        }
    }
}

/** Large tinted tile used by the Add new entry sheet. */
@Composable
fun YardEntryActionCard(
    title: String,
    subtitle: String,
    icon: YardIcon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: YardIconTone = YardIconTone.POSITIVE,
    enabled: Boolean = true,
) {
    val (container, content) = actionColors(tone)
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 152.dp),
        enabled = enabled,
        shape = RoundedCornerShape(YardRadii.hero),
        color = if (enabled) container else YardColors.NeutralContainer,
        contentColor = YardColors.Ink,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(YardRadii.control))
                    .background(YardColors.Surface),
                contentAlignment = Alignment.Center,
            ) {
                WoodYardIcon(
                    icon = icon,
                    contentDescription = null,
                    size = YardIconSize.STANDARD,
                    tint = if (enabled) content else YardColors.Muted,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs)) {
                Text(
                    text = title,
                    style = YardTypeScale.headingBold,
                    color = YardColors.Ink,
                )
                Text(
                    text = subtitle,
                    style = YardTypeScale.smallMedium,
                    color = YardColors.Muted,
                )
            }
        }
    }
}
