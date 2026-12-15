package pk.woodyard.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardShadows
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardResponsiveGrid
import pk.woodyard.ui.theme.YardTypeScale

enum class YardTab {
    HOME,
    STOCK,
    LEDGER,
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
        modifier = modifier.yardCardShadow(),
        shape = YardShapes.card,
        colors = CardDefaults.cardColors(containerColor = YardColors.Surface),
        border = BorderStroke(YardDimensions.hairlineBorder, YardColors.CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(contentGap),
            content = content,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YardAdaptiveGrid(
    minItemWidth: Dp,
    maxColumns: Int,
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = YardSpacing.md,
    verticalSpacing: Dp = horizontalSpacing,
    content: @Composable (itemWidth: Dp) -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val columns = YardResponsiveGrid.columnsFor(maxWidth, minItemWidth, horizontalSpacing, maxColumns)
        val itemWidth = with(LocalDensity.current) {
            ((maxWidth.roundToPx() - horizontalSpacing.roundToPx() * (columns - 1))
                / columns).coerceAtLeast(0).toDp()
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            maxItemsInEachRow = columns,
            horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        ) {
            content(itemWidth)
        }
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

/** A 44dp circular visual control inside a 48dp Android touch target. */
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
                .clip(CircleShape)
                .background(YardColors.Surface)
                .border(YardDimensions.hairlineBorder, YardColors.FieldBorder, CircleShape),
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

/**
 * Reusable raised circular action from the controls reference.
 * The same component is used by bottom navigation to keep FAB styling canonical.
 */
@Composable
fun YardFloatingActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: YardIcon = YardIcon.PLUS,
    contentDescription: String = icon.accessibilityLabel,
) {
    FloatingActionButton(
        onClick = onClick,
        modifier = modifier
            .size(YardDimensions.bottomNavFab)
            .dropShadow(
                shape = CircleShape,
                shadow = Shadow(
                    radius = YardShadows.raisedActionBlurRadius,
                    color = YardShadows.raisedActionColor,
                    offset = DpOffset(
                        YardShadows.raisedActionOffsetX,
                        YardShadows.raisedActionOffsetY,
                    ),
                ),
            )
            .border(YardDimensions.bottomNavFabBorder, YardColors.Surface, CircleShape),
        shape = CircleShape,
        containerColor = YardColors.Primary,
        contentColor = YardColors.Surface,
        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp),
    ) {
        WoodYardIcon(
            icon = icon,
            contentDescription = contentDescription,
            tint = YardColors.Surface,
            size = YardIconSize.FLOATING_ACTION,
        )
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
            .yardCardShadow()
            .heightIn(min = YardDimensions.actionTileMinHeight)
            .clip(YardShapes.card)
            .clickable(onClick = onClick),
        shape = YardShapes.card,
        colors = CardDefaults.cardColors(containerColor = YardColors.Surface),
        border = BorderStroke(YardDimensions.hairlineBorder, YardColors.CardBorder),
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
            .yardCardShadow()
            .heightIn(min = YardDimensions.entryOptionMinHeight)
            .clip(YardShapes.card)
            .clickable(onClick = onClick),
        shape = YardShapes.card,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(YardDimensions.hairlineBorder, YardColors.CardBorder),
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
        contentPadding = androidx.compose.foundation.layout.PaddingValues(YardSpacing.md),
        contentGap = YardSpacing.xxs,
    ) {
        Text(text = label, style = YardTypeScale.small, color = YardColors.Muted)
        Text(
            text = value,
            style = YardTypeScale.headingBold,
            color = YardColors.Ink,
            maxLines = 2,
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
        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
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
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        YardIconBadge(
            icon = icon,
            containerColor = YardColors.NeutralContainer,
            contentColor = YardColors.Muted,
            size = YardDimensions.emptyStateIcon,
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
    onStockSelected: () -> Unit,
    onLedgerSelected: () -> Unit,
    onMoreSelected: () -> Unit,
    onAddSelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(YardColors.Surface),
    ) {
        HorizontalDivider(color = YardColors.CardBorder, thickness = YardDimensions.hairlineBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = YardDimensions.bottomTabContentHeight),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomTabItem(
                label = "Home",
                icon = YardIcon.HOME,
                selected = selectedTab == YardTab.HOME,
                onClick = onHomeSelected,
            )
            BottomTabItem(
                label = "Stock",
                icon = YardIcon.LAYERS,
                selected = selectedTab == YardTab.STOCK,
                onClick = onStockSelected,
            )
            Box(
                modifier = Modifier.weight(1f).heightIn(min = YardDimensions.bottomNavActionSlot),
                contentAlignment = Alignment.Center,
            ) {
                YardFloatingActionButton(
                    onClick = onAddSelected,
                    contentDescription = "Add",
                    modifier = Modifier.offset(y = -YardDimensions.bottomNavFabLift),
                )
            }
            BottomTabItem(
                label = "Ledger",
                icon = YardIcon.BOOK,
                selected = selectedTab == YardTab.LEDGER,
                onClick = onLedgerSelected,
            )
            BottomTabItem(
                label = "More",
                icon = YardIcon.GRID,
                selected = selectedTab == YardTab.MORE,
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
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .heightIn(min = YardDimensions.bottomNavItemHeight),
        contentAlignment = Alignment.Center,
    ) {
        YardNavigationItem(
            label = label,
            icon = icon,
            selected = selected,
            onClick = onClick,
            modifier = Modifier
                .widthIn(max = YardDimensions.bottomNavItemWidth)
                .fillMaxWidth()
                .heightIn(min = YardDimensions.bottomNavItemHeight),
        )
    }
}

@Composable
private fun YardNavigationItem(
    label: String,
    icon: YardIcon,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            YardDimensions.bottomNavItemGap,
            Alignment.CenterVertically,
        ),
    ) {
        WoodYardIcon(
            icon = icon,
            contentDescription = null,
            tint = if (selected) YardColors.Primary else YardColors.Muted,
            size = YardIconSize.STANDARD,
        )
        Text(
            text = label,
            style = if (selected) YardTypeScale.navigationSelected else YardTypeScale.navigation,
            color = if (selected) YardColors.Primary else YardColors.Muted,
        )
    }
}

@Composable
fun YardNavigationRail(
    selectedTab: YardTab,
    onHomeSelected: () -> Unit,
    onStockSelected: () -> Unit,
    onLedgerSelected: () -> Unit,
    onMoreSelected: () -> Unit,
    onAddSelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .width(YardDimensions.navigationRailWidth)
            .fillMaxHeight()
            .background(YardColors.Surface),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(vertical = YardSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
        ) {
            YardFloatingActionButton(
                onClick = onAddSelected,
                contentDescription = "Add",
            )
            Spacer(modifier = Modifier.height(YardSpacing.xs))
            YardNavigationItem(
                label = "Home",
                icon = YardIcon.HOME,
                selected = selectedTab == YardTab.HOME,
                onClick = onHomeSelected,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = YardDimensions.navigationRailItemMinHeight)
                    .padding(horizontal = YardSpacing.xs),
            )
            YardNavigationItem(
                label = "Stock",
                icon = YardIcon.LAYERS,
                selected = selectedTab == YardTab.STOCK,
                onClick = onStockSelected,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = YardDimensions.navigationRailItemMinHeight)
                    .padding(horizontal = YardSpacing.xs),
            )
            YardNavigationItem(
                label = "Ledger",
                icon = YardIcon.BOOK,
                selected = selectedTab == YardTab.LEDGER,
                onClick = onLedgerSelected,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = YardDimensions.navigationRailItemMinHeight)
                    .padding(horizontal = YardSpacing.xs),
            )
            YardNavigationItem(
                label = "More",
                icon = YardIcon.GRID,
                selected = selectedTab == YardTab.MORE,
                onClick = onMoreSelected,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = YardDimensions.navigationRailItemMinHeight)
                    .padding(horizontal = YardSpacing.xs),
            )
        }
        VerticalDivider(color = YardColors.CardBorder, thickness = YardDimensions.hairlineBorder)
    }
}

internal fun Modifier.yardCardShadow(
    shape: androidx.compose.ui.graphics.Shape = YardShapes.card,
): Modifier = dropShadow(
    shape = shape,
    shadow = Shadow(
        radius = YardShadows.cardBlurRadius,
        color = YardShadows.cardColor,
        offset = DpOffset(YardShadows.cardOffsetX, YardShadows.cardOffsetY),
    ),
)
