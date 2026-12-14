package pk.woodyard.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardShadows
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

enum class YardTab {
    HOME,
    MORE,
}

@Composable
fun YardSurfaceCard(
    modifier: Modifier = Modifier,
    contentPadding: androidx.compose.foundation.layout.PaddingValues =
        androidx.compose.foundation.layout.PaddingValues(YardSpacing.md),
    contentGap: Dp = YardSpacing.sm,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier,
        shape = YardShapes.card,
        colors = CardDefaults.cardColors(containerColor = YardColors.Surface),
        border = BorderStroke(1.dp, YardColors.CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = YardShadows.cardElevation),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(contentGap),
            content = content,
        )
    }
}

@Composable
fun YardIconBadge(
    icon: YardIcon,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    size: Dp = YardDimensions.listIconCircle,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        WoodYardIcon(
            icon = icon,
            contentDescription = null,
            tint = contentColor,
            size = YardIconSize.STANDARD,
        )
    }
}

@Composable
fun YardIconButton(
    icon: YardIcon,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(YardDimensions.interactiveTarget),
    ) {
        Box(
            modifier = Modifier
                .size(YardDimensions.iconButton)
                .clip(YardShapes.control)
                .background(YardColors.Surface)
                .border(1.dp, YardColors.FieldBorder, YardShapes.control),
            contentAlignment = Alignment.Center,
        ) {
            WoodYardIcon(
                icon = icon,
                contentDescription = contentDescription,
                tint = YardColors.Ink,
                size = YardIconSize.STANDARD,
            )
        }
    }
}

@Composable
fun YardActionTile(
    title: String,
    icon: YardIcon,
    iconBackground: androidx.compose.ui.graphics.Color,
    iconTint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .heightIn(min = YardDimensions.actionTileMinHeight)
            .clip(YardShapes.card)
            .clickable(onClick = onClick),
        shape = YardShapes.card,
        colors = CardDefaults.cardColors(containerColor = YardColors.Surface),
        border = BorderStroke(1.dp, YardColors.CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = YardSpacing.xxs, vertical = YardSpacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            YardIconBadge(
                icon = icon,
                containerColor = iconBackground,
                contentColor = iconTint,
            )
            Text(
                text = title,
                style = YardTypeScale.smallMedium,
                color = YardColors.Ink,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}

@Composable
fun YardEntryOptionCard(
    title: String,
    description: String,
    icon: YardIcon,
    containerColor: androidx.compose.ui.graphics.Color,
    iconTint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .heightIn(min = YardDimensions.entryOptionMinHeight)
            .clip(YardShapes.card)
            .clickable(onClick = onClick),
        shape = YardShapes.card,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, YardColors.CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(YardSpacing.md),
            verticalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            Box(
                modifier = Modifier
                    .size(YardDimensions.entryIcon)
                    .clip(YardShapes.control)
                    .background(YardColors.Surface),
                contentAlignment = Alignment.Center,
            ) {
                WoodYardIcon(
                    icon = icon,
                    contentDescription = null,
                    tint = iconTint,
                    size = YardIconSize.STANDARD,
                )
            }
            Spacer(modifier = Modifier.height(YardSpacing.xxs))
            Text(text = title, style = YardTypeScale.bodySemibold, color = YardColors.Ink)
            Text(text = description, style = YardTypeScale.small, color = YardColors.Muted)
        }
    }
}

@Composable
fun YardMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    YardSurfaceCard(
        modifier = modifier,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(YardSpacing.sm),
        contentGap = YardSpacing.xxs,
    ) {
        Text(text = label, style = YardTypeScale.small, color = YardColors.Muted)
        Text(
            text = value,
            style = YardTypeScale.headingBold,
            color = YardColors.Ink,
            maxLines = 1,
        )
    }
}

@Composable
fun YardSettingsRow(
    title: String,
    subtitle: String,
    icon: YardIcon,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = YardDimensions.settingsRowMinHeight)
            .clip(YardShapes.control)
            .clickable(onClick = onClick)
            .padding(vertical = YardSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
    ) {
        YardIconBadge(
            icon = icon,
            containerColor = YardColors.PositiveContainer,
            contentColor = YardColors.PositiveContent,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs),
        ) {
            Text(text = title, style = YardTypeScale.bodyMedium, color = YardColors.Ink)
            Text(text = subtitle, style = YardTypeScale.small, color = YardColors.Muted)
        }
        WoodYardIcon(
            icon = YardIcon.CHEVRON,
            contentDescription = null,
            tint = YardColors.Muted,
            size = YardIconSize.CHIP,
        )
    }
}

@Composable
fun YardEmptyState(
    title: String,
    description: String,
    icon: YardIcon,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = YardSpacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        YardIconBadge(
            icon = icon,
            containerColor = YardColors.NeutralContainer,
            contentColor = YardColors.Muted,
            size = YardDimensions.entryIcon,
        )
        Text(text = title, style = YardTypeScale.bodyMedium, color = YardColors.Ink)
        Text(
            text = description,
            style = YardTypeScale.small,
            color = YardColors.Muted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun YardBottomNavigation(
    selectedTab: YardTab,
    onHomeSelected: () -> Unit,
    onMoreSelected: () -> Unit,
    onAddSelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(YardColors.Surface),
    ) {
        HorizontalDivider(color = YardColors.CardBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(YardDimensions.bottomTabContentHeight)
                .padding(horizontal = YardSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomTabItem(
                label = "Home",
                icon = YardIcon.HOME,
                selected = selectedTab == YardTab.HOME,
                enabled = true,
                onClick = onHomeSelected,
            )
            BottomTabItem(
                label = "Stock",
                icon = YardIcon.LAYERS,
                selected = false,
                enabled = false,
                onClick = {},
            )
            Box(
                modifier = Modifier
                    .width(YardDimensions.bottomNavActionSlot)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                FloatingActionButton(
                    onClick = onAddSelected,
                    modifier = Modifier
                        .offset(y = (-8).dp)
                        .size(YardDimensions.button)
                        .border(4.dp, YardColors.Surface, CircleShape),
                    shape = CircleShape,
                    containerColor = YardColors.Primary,
                    contentColor = YardColors.Surface,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = YardShadows.raisedActionElevation,
                    ),
                ) {
                    WoodYardIcon(
                        icon = YardIcon.PLUS,
                        contentDescription = "Add new entry",
                        tint = YardColors.Surface,
                        size = YardIconSize.FLOATING_ACTION,
                    )
                }
            }
            BottomTabItem(
                label = "Ledger",
                icon = YardIcon.BOOK,
                selected = false,
                enabled = false,
                onClick = {},
            )
            BottomTabItem(
                label = "More",
                icon = YardIcon.GRID,
                selected = selectedTab == YardTab.MORE,
                enabled = true,
                onClick = onMoreSelected,
            )
        }
        Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

@Composable
private fun RowScope.BottomTabItem(
    label: String,
    icon: YardIcon,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val tint = when {
        !enabled -> YardColors.Muted.copy(alpha = 0.55f)
        selected -> YardColors.Primary
        else -> YardColors.Muted
    }

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(enabled = enabled, onClick = onClick)
            .semantics {
                if (!enabled) stateDescription = "Coming soon"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        WoodYardIcon(
            icon = icon,
            contentDescription = if (enabled) label else "$label, coming soon",
            tint = tint,
            size = YardIconSize.STANDARD,
        )
        Text(
            text = label,
            style = YardTypeScale.labelRegular,
            color = tint,
        )
    }
}
