package pk.woodyard.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

/** Forest hero card from the supplied cards reference. */
@Composable
fun YardHeroCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.yardCardShadow(YardShapes.hero),
        shape = YardShapes.hero,
        colors = CardDefaults.cardColors(containerColor = YardColors.Primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(YardShapes.hero)
                .background(YardColors.Primary),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val stripeSpacing = YardDimensions.heroStripePeriod.toPx()
                val stripeWidth = YardDimensions.heroStripeWidth.toPx()
                val slant = size.height * 0.1763f
                var x = -slant
                while (x < size.width + stripeSpacing) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.04f),
                        start = Offset(x, 0f),
                        end = Offset(x + slant, size.height),
                        strokeWidth = stripeWidth,
                    )
                    x += stripeSpacing
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(YardDimensions.heroCardPadding),
                verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
            ) {
                Text(text = label, style = YardTypeScale.small, color = YardColors.OnPrimaryMuted)
                Text(text = value, style = YardTypeScale.display, color = YardColors.Surface)
            }
        }
    }
}

/**
 * Reusable two-line list row. The caller owns data and supplies any domain-specific trailing UI.
 * A row is clickable only when an action is explicitly supplied.
 */
@Composable
fun YardListRow(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    leadingContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    trailingContent: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = YardDimensions.minimumTouchTarget)
            .clip(YardShapes.control)
            .then(
                if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick)
                else Modifier,
            )
            .padding(vertical = YardSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        leadingContent?.invoke()
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            Text(text = title, style = YardTypeScale.bodyMedium, color = YardColors.Ink)
            if (subtitle != null) {
                Text(text = subtitle, style = YardTypeScale.small, color = YardColors.Muted)
            }
        }
        trailingContent()
    }
}

data class YardProgressSegment(
    val value: Float,
    val color: Color,
)

/**
 * Returns proportional weights for positive finite values. Invalid values are ignored and
 * Double precision is used for the sum so large Float totals cannot overflow before division.
 */
internal fun normalizeProgressValues(values: List<Float>): List<Float> {
    val validValues = values.filter { it.isFinite() && it > 0f }
    val total = validValues.sumOf { it.toDouble() }
    if (total <= 0.0) return emptyList()
    return validValues.map { (it.toDouble() / total).toFloat() }
}

/** Values are normalized to the available width; zero, negative and non-finite values are ignored. */
@Composable
fun YardSegmentedProgressBar(
    segments: List<YardProgressSegment>,
    modifier: Modifier = Modifier,
) {
    val visibleSegments = segments.filter { it.value.isFinite() && it.value > 0f }
    val weights = normalizeProgressValues(visibleSegments.map { it.value })

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(YardDimensions.progressBarHeight)
            .clip(RoundedCornerShape(YardDimensions.progressBarRadius))
            .background(YardColors.Track),
        horizontalArrangement = Arrangement.spacedBy(YardDimensions.progressSegmentGap),
    ) {
        if (weights.isNotEmpty()) {
            visibleSegments.forEachIndexed { index, segment ->
                Box(
                    modifier = Modifier
                        .weight(weights[index].coerceAtLeast(Float.MIN_VALUE))
                        .fillMaxHeight()
                        .background(segment.color),
                )
            }
        }
    }
}

@Composable
fun YardProgressLegendRow(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            Box(
                modifier = Modifier
                    .size(YardDimensions.progressLegendDot)
                    .clip(RoundedCornerShape(YardDimensions.progressLegendRadius))
                    .background(color),
            )
            Text(text = label, style = YardTypeScale.small, color = YardColors.Ink)
        }
        Text(text = value, style = YardTypeScale.bodySemibold, color = YardColors.Ink)
    }
}

enum class YardMessageTone {
    WARNING,
    SUCCESS,
    POSITIVE,
    DESTRUCTIVE,
}

/** Shared inline notice, action banner and success confirmation surface. */
@Composable
fun YardMessageBanner(
    text: String,
    tone: YardMessageTone,
    modifier: Modifier = Modifier,
    leadingIcon: YardIcon? = null,
    trailingIcon: YardIcon? = null,
    onClick: (() -> Unit)? = null,
) {
    val (container, content) = when (tone) {
        YardMessageTone.WARNING -> YardColors.WarningContainer to YardColors.WarningContent
        YardMessageTone.SUCCESS -> YardColors.Ink to YardColors.Surface
        YardMessageTone.POSITIVE -> YardColors.PositiveContainer to YardColors.PositiveContent
        YardMessageTone.DESTRUCTIVE -> YardColors.DestructiveContainer to YardColors.DestructiveContent
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = YardDimensions.minimumTouchTarget)
            .clip(YardShapes.control)
            .background(container)
            .then(
                if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick)
                else Modifier,
            )
            .padding(horizontal = YardSpacing.md, vertical = YardSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        if (leadingIcon != null) {
            WoodYardIcon(
                icon = leadingIcon,
                contentDescription = null,
                tint = content,
                size = YardIconSize.BUTTON,
            )
        }
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = when {
                onClick != null -> YardTypeScale.smallMedium
                tone == YardMessageTone.SUCCESS -> YardTypeScale.bodyMedium
                else -> YardTypeScale.notice
            },
            color = content,
        )
        if (trailingIcon != null) {
            WoodYardIcon(
                icon = trailingIcon,
                contentDescription = null,
                tint = content,
                size = YardIconSize.BUTTON,
            )
        }
    }
}
