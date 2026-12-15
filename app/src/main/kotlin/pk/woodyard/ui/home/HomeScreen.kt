package pk.woodyard.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import pk.woodyard.R
import pk.woodyard.ui.components.YardActionTile
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardEntryOptionCard
import pk.woodyard.ui.components.YardIconBadge
import pk.woodyard.ui.components.YardIconButton
import pk.woodyard.ui.components.YardMetricCard
import pk.woodyard.ui.components.YardSettingsRow
import pk.woodyard.ui.components.YardSurfaceCard
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = YardDimensions.pageHorizontalInset)
            .padding(top = YardSpacing.lg, bottom = YardSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(YardSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher),
                contentDescription = "Wood Yard",
                modifier = Modifier
                    .size(YardDimensions.header)
                    .clip(YardShapes.control),
            )
            Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs)) {
                Text(
                    text = "Wood Yard",
                    style = YardTypeScale.headingBold,
                    color = YardColors.Ink,
                )
                Text(
                    text = "UI foundation preview",
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs)) {
            Text(
                text = "COMPONENT SHOWCASE",
                style = YardTypeScale.label,
                color = YardColors.Muted,
            )
            Text(
                text = "Reusable UI pieces",
                style = YardTypeScale.title,
                color = YardColors.Ink,
            )
            Text(
                text = "Feature screens have been cleared. This page previews the retained components, icons and navigation.",
                style = YardTypeScale.small,
                color = YardColors.Muted,
            )
        }

        YardSurfaceCard(contentGap = YardSpacing.sm) {
            Text(
                text = "Icon buttons",
                style = YardTypeScale.bodySemibold,
                color = YardColors.Ink,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm)) {
                YardIconButton(
                    icon = YardIcon.SEARCH,
                    contentDescription = "Search icon button preview",
                    onClick = {},
                )
                YardIconButton(
                    icon = YardIcon.FILTER,
                    contentDescription = "Filter icon button preview",
                    onClick = {},
                )
                YardIconButton(
                    icon = YardIcon.BELL,
                    contentDescription = "Notifications icon button preview",
                    onClick = {},
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            Text(
                text = "Metric cards",
                style = YardTypeScale.heading,
                color = YardColors.Ink,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardMetricCard(
                    label = "Sales today",
                    value = "—",
                    modifier = Modifier.weight(1f),
                )
                YardMetricCard(
                    label = "Stock balance",
                    value = "—",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            Text(
                text = "Action tiles",
                style = YardTypeScale.heading,
                color = YardColors.Ink,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardActionTile(
                    title = "Wood in",
                    icon = YardIcon.TRUCK,
                    iconBackground = YardColors.PositiveContainer,
                    iconTint = YardColors.PositiveContent,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
                YardActionTile(
                    title = "New sale",
                    icon = YardIcon.TAG,
                    iconBackground = YardColors.AmberContainer,
                    iconTint = YardColors.AmberContent,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardActionTile(
                    title = "Pay labour",
                    icon = YardIcon.USERS,
                    iconBackground = YardColors.PositiveContainer,
                    iconTint = YardColors.PositiveContent,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
                YardActionTile(
                    title = "Expense",
                    icon = YardIcon.WALLET,
                    iconBackground = YardColors.NeutralContainer,
                    iconTint = YardColors.NeutralContent,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            Text(
                text = "Entry option cards",
                style = YardTypeScale.heading,
                color = YardColors.Ink,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardEntryOptionCard(
                    title = "Wood purchase",
                    description = "Supplier, weight and rate",
                    icon = YardIcon.TRUCK,
                    containerColor = YardColors.PositiveContainer,
                    iconTint = YardColors.PositiveContent,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
                YardEntryOptionCard(
                    title = "Wood calculation",
                    description = "Munn and kilogram conversion",
                    icon = YardIcon.SCALE,
                    containerColor = YardColors.NeutralContainer,
                    iconTint = YardColors.NeutralContent,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            Text(
                text = "Settings rows",
                style = YardTypeScale.heading,
                color = YardColors.Ink,
            )
            YardSurfaceCard(contentGap = YardSpacing.xs) {
                YardSettingsRow(
                    title = "Business profile",
                    subtitle = "Name, phone and logo",
                    icon = YardIcon.USER,
                    onClick = {},
                )
                HorizontalDivider(color = YardColors.CardBorder)
                YardSettingsRow(
                    title = "Invoices & receipts",
                    subtitle = "Print style and paper size",
                    icon = YardIcon.FILE,
                    onClick = {},
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            Text(
                text = "Empty state",
                style = YardTypeScale.heading,
                color = YardColors.Ink,
            )
            YardSurfaceCard {
                YardEmptyState(
                    title = "Nothing to display",
                    description = "This is the shared empty-state component preview.",
                    icon = YardIcon.FILE,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            Text(
                text = "Icon library · ${YardIcon.entries.size} icons",
                style = YardTypeScale.heading,
                color = YardColors.Ink,
            )
            YardSurfaceCard(contentGap = YardSpacing.xs) {
                YardIcon.entries.toList().chunked(4).forEach { iconRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
                    ) {
                        iconRow.forEach { icon ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = YardSpacing.xs),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs),
                            ) {
                                YardIconBadge(
                                    icon = icon,
                                    containerColor = YardColors.NeutralContainer,
                                    contentColor = YardColors.Ink,
                                )
                                Text(
                                    text = icon.accessibilityLabel,
                                    style = YardTypeScale.labelRegular,
                                    color = YardColors.Muted,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                )
                            }
                        }
                        repeat(4 - iconRow.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Text(
            text = "Preview only · navigation and component actions do not create or save business records.",
            style = YardTypeScale.small,
            color = YardColors.Muted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = YardSpacing.xs),
        )
    }
}
