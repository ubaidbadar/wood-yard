package pk.woodyard.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardRadii
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardShadows
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

/** White 20dp card: 16dp padding, 12dp content gap, reference border and shadow. */
@Composable
fun YardCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(YardDimensions.cardPadding),
    contentGap: Dp = YardSpacing.sm,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.shadow(
            elevation = YardShadows.cardElevation,
            shape = YardShapes.card,
            ambientColor = YardShadows.cardColor,
            spotColor = YardShadows.cardColor,
        ),
        shape = YardShapes.card,
        color = YardColors.Surface,
        contentColor = YardColors.Ink,
        border = BorderStroke(1.dp, YardColors.CardBorder),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(contentGap),
            content = content,
        )
    }
}

/** Dark 24dp hero card with the subtle diagonal stripe texture from DS_Cards. */
@Composable
fun YardHeroCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    supportingContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .shadow(
                elevation = YardShadows.cardElevation,
                shape = YardShapes.hero,
                ambientColor = YardShadows.cardColor,
                spotColor = YardShadows.cardColor,
            )
            .clip(YardShapes.hero)
            .drawBehind {
                drawRoundRect(
                    color = YardColors.Primary,
                    cornerRadius = CornerRadius(YardRadii.hero.toPx()),
                )
                val step = 14.dp.toPx()
                var x = -size.height
                while (x < size.width) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.04f),
                        start = Offset(x, 0f),
                        end = Offset(x + size.height * 0.18f, size.height),
                        strokeWidth = 2.dp.toPx(),
                    )
                    x += step
                }
            }
            .padding(YardDimensions.heroPadding),
        verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
    ) {
        Text(
            text = title,
            style = YardTypeScale.small,
            color = YardColors.HeroSupporting,
        )
        Text(
            text = value,
            style = YardTypeScale.display.copy(letterSpacing = 0.sp),
            color = YardColors.Surface,
        )
        if (supportingContent != null) supportingContent()
    }
}

/** Uppercase 12sp/600 section label with the reference's 0.06em tracking. */
@Composable
fun YardSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.uppercase(java.util.Locale.ROOT),
        modifier = modifier,
        style = YardTypeScale.label.copy(letterSpacing = 0.72.sp),
        color = YardColors.Muted,
    )
}

/** Compact white metric tile: 4dp label/value gap and 20sp bold amount. */
@Composable
fun YardMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    YardCard(
        modifier = modifier,
        contentGap = YardDimensions.metricTileGap,
    ) {
        Text(text = label, style = YardTypeScale.small, color = YardColors.Muted)
        Text(text = value, style = YardTypeScale.headingBold, color = YardColors.Ink)
    }
}

enum class YardAmountTone {
    NORMAL,
    POSITIVE,
    AMBER,
    NEGATIVE,
}

/** Tabular amount text with the reference's positive and destructive value colors. */
@Composable
fun YardAmountText(
    text: String,
    modifier: Modifier = Modifier,
    tone: YardAmountTone = YardAmountTone.NORMAL,
) {
    val color = when (tone) {
        YardAmountTone.NORMAL -> YardColors.Ink
        YardAmountTone.POSITIVE -> YardColors.PositiveValue
        YardAmountTone.AMBER -> YardColors.AmberContent
        YardAmountTone.NEGATIVE -> YardColors.DestructiveContent
    }
    Text(
        text = text,
        modifier = modifier,
        style = YardTypeScale.bodySemibold,
        color = color,
    )
}

/** Reusable tabular summary row for purchase, sale and receipt breakdowns. */
@Composable
fun YardAmountRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    tone: YardAmountTone = YardAmountTone.NORMAL,
    emphasized: Boolean = false,
) {
    val valueColor = when (tone) {
        YardAmountTone.NORMAL -> YardColors.Ink
        YardAmountTone.POSITIVE -> YardColors.PositiveValue
        YardAmountTone.AMBER -> YardColors.AmberContent
        YardAmountTone.NEGATIVE -> YardColors.DestructiveContent
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = if (emphasized) YardTypeScale.bodySemibold else YardTypeScale.body,
            color = YardColors.Ink,
        )
        Text(
            text = value,
            style = if (emphasized) YardTypeScale.headingBold else YardTypeScale.bodySemibold,
            color = valueColor,
        )
    }
}

enum class YardIconTone {
    POSITIVE,
    AMBER,
    NEUTRAL,
    DESTRUCTIVE,
}

@Composable
fun YardIconBadge(
    icon: YardIcon,
    modifier: Modifier = Modifier,
    tone: YardIconTone = YardIconTone.POSITIVE,
    size: Dp = YardDimensions.listIconCircle,
    iconSize: YardIconSize = YardIconSize.STANDARD,
    contentDescription: String? = null,
) {
    val backgroundColor = when (tone) {
        YardIconTone.POSITIVE -> YardColors.PositiveContainer
        YardIconTone.AMBER -> YardColors.AmberContainer
        YardIconTone.NEUTRAL -> YardColors.NeutralContainer
        YardIconTone.DESTRUCTIVE -> YardColors.DestructiveContainer
    }
    val foregroundColor = when (tone) {
        YardIconTone.POSITIVE -> YardColors.Primary
        YardIconTone.AMBER -> YardColors.AmberContent
        YardIconTone.NEUTRAL -> YardColors.Ink
        YardIconTone.DESTRUCTIVE -> YardColors.DestructiveContent
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        WoodYardIcon(
            icon = icon,
            contentDescription = contentDescription,
            size = iconSize,
            tint = foregroundColor,
        )
    }
}

/** 40dp circular initial badge used for customer / supplier list rows. */
@Composable
fun YardInitialBadge(
    initial: String,
    modifier: Modifier = Modifier,
    tone: YardIconTone = YardIconTone.NEUTRAL,
    size: Dp = YardDimensions.listIconCircle,
) {
    val backgroundColor = when (tone) {
        YardIconTone.POSITIVE -> YardColors.PositiveContainer
        YardIconTone.AMBER -> YardColors.AmberContainer
        YardIconTone.NEUTRAL -> YardColors.NeutralContainer
        YardIconTone.DESTRUCTIVE -> YardColors.DestructiveContainer
    }
    val foregroundColor = when (tone) {
        YardIconTone.POSITIVE -> YardColors.Primary
        YardIconTone.AMBER -> YardColors.AmberContent
        YardIconTone.NEUTRAL -> YardColors.Ink
        YardIconTone.DESTRUCTIVE -> YardColors.DestructiveContent
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = initial, style = YardTypeScale.bodySemibold, color = foregroundColor)
    }
}

/** Reusable row pattern used inside list cards. */
@Composable
fun YardListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: YardIcon? = null,
    iconTone: YardIconTone = YardIconTone.POSITIVE,
    leadingContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    trailingContent: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
        ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        when {
            leadingContent != null -> leadingContent()
            icon != null -> YardIconBadge(icon = icon, tone = iconTone)
        }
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

@Composable
fun YardDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(YardColors.CardBorder),
    )
}

enum class YardStatusTone {
    POSITIVE,
    WARNING,
    AMBER,
    NEUTRAL,
    DESTRUCTIVE,
}

/** Compact 12sp status tag with an 8dp radius and 2x8dp inset. */
@Composable
fun YardStatusPill(
    text: String,
    tone: YardStatusTone,
    modifier: Modifier = Modifier,
) {
    val (backgroundColor, contentColor) = when (tone) {
        YardStatusTone.POSITIVE -> YardColors.PositiveContainer to YardColors.Primary
        YardStatusTone.WARNING -> YardColors.WarningContainer to YardColors.WarningContent
        YardStatusTone.AMBER -> YardColors.AmberContainer to YardColors.AmberContent
        YardStatusTone.NEUTRAL -> YardColors.NeutralContainer to YardColors.Ink
        YardStatusTone.DESTRUCTIVE -> YardColors.DestructiveContainer to YardColors.DestructiveContent
    }
    Box(
        modifier = modifier
            .clip(YardShapes.tag)
            .background(backgroundColor)
            .padding(
                horizontal = YardDimensions.statusPillHorizontalPadding,
                vertical = YardDimensions.statusPillVerticalPadding,
            ),
    ) {
        Text(text = text, style = YardTypeScale.label, color = contentColor)
    }
}

data class YardProgressSegment(
    val fraction: Float,
    val color: Color,
)

@Composable
fun YardProgressBar(
    segments: List<YardProgressSegment>,
    modifier: Modifier = Modifier,
    trackColor: Color = YardColors.ProgressTrack,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(trackColor),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        segments.filter { it.fraction > 0f }.forEach { segment ->
            Box(
                modifier = Modifier
                    .weight(segment.fraction)
                    .fillMaxHeight()
                    .background(segment.color),
            )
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
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color),
        )
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = YardTypeScale.body,
            color = YardColors.Ink,
        )
        Text(text = value, style = YardTypeScale.bodySemibold, color = YardColors.Ink)
    }
}

/** Positive inline information banner for calculated costs and verified details. */
@Composable
fun YardInfoBanner(
    text: String,
    modifier: Modifier = Modifier,
    icon: YardIcon = YardIcon.SHIELD,
) {
    Row(
        modifier = modifier
            .clip(YardShapes.notice)
            .background(YardColors.PositiveContainer)
            .padding(YardSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        WoodYardIcon(
            icon = icon,
            contentDescription = null,
            size = YardIconSize.BUTTON,
            tint = YardColors.Primary,
        )
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = YardTypeScale.smallMedium,
            color = YardColors.Primary,
        )
    }
}

/** Pale amber inline notice from DS_Cards / DS_Controls. */
@Composable
fun YardNotice(
    text: String,
    modifier: Modifier = Modifier,
    icon: YardIcon? = null,
    emphasized: Boolean = false,
    trailingContent: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .clip(YardShapes.notice)
            .background(YardColors.WarningContainer)
            .padding(YardSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        if (icon != null) {
            WoodYardIcon(
                icon = icon,
                contentDescription = null,
                size = YardIconSize.BUTTON,
                tint = YardColors.WarningContent,
            )
        }
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = if (emphasized) YardTypeScale.smallMedium else YardTypeScale.small,
            color = YardColors.WarningContent,
        )
        trailingContent()
    }
}

/** Dark confirmation message from DS_Cards. */
@Composable
fun YardSuccessToast(
    text: String,
    modifier: Modifier = Modifier,
    icon: YardIcon = YardIcon.CHECK,
) {
    Row(
        modifier = modifier
            .clip(YardShapes.toast)
            .background(YardColors.Ink)
            .padding(horizontal = YardSpacing.md, vertical = YardSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        WoodYardIcon(
            icon = icon,
            contentDescription = null,
            size = YardIconSize.BUTTON,
            tint = YardColors.Surface,
        )
        Text(text = text, style = YardTypeScale.small, color = YardColors.Surface)
    }
}

/** Empty state card: 24dp inset, 56dp icon, centered title/copy and a named action. */
@Composable
fun YardEmptyState(
    title: String,
    message: String,
    actionText: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    icon: YardIcon = YardIcon.FILE,
) {
    YardCard(
        modifier = modifier,
        contentPadding = PaddingValues(YardSpacing.lg),
        contentGap = YardSpacing.sm,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
        ) {
            YardIconBadge(
                icon = icon,
                size = YardDimensions.avatar,
                iconSize = YardIconSize.FLOATING_ACTION,
            )
            Text(
                text = title,
                style = YardTypeScale.bodySemibold,
                color = YardColors.Ink,
            )
            Text(
                text = message,
                style = YardTypeScale.small,
                color = YardColors.Muted,
            )
            YardPrimaryButton(
                text = actionText,
                onClick = onAction,
                fillMaxWidth = false,
                modifier = Modifier.widthIn(min = 120.dp),
                leadingIcon = YardIcon.PLUS,
                contentHorizontalPadding = 24.dp,
            )
        }
    }
}
