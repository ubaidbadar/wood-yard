package pk.woodyard.ui.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pk.woodyard.ui.components.YardActionTile
import pk.woodyard.ui.components.YardAdaptiveGrid
import pk.woodyard.ui.components.YardBottomActionBar
import pk.woodyard.ui.components.YardAvatar
import pk.woodyard.ui.components.YardChip
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardEntryOptionCard
import pk.woodyard.ui.components.YardIconBadge
import pk.woodyard.ui.components.YardIconButton
import pk.woodyard.ui.components.YardFloatingActionButton
import pk.woodyard.ui.components.YardHeroCard
import pk.woodyard.ui.components.YardListRow
import pk.woodyard.ui.components.YardMessageBanner
import pk.woodyard.ui.components.YardMessageTone
import pk.woodyard.ui.components.YardProgressLegendRow
import pk.woodyard.ui.components.YardProgressSegment
import pk.woodyard.ui.components.YardSegmentedProgressBar
import pk.woodyard.ui.components.YardLargeNumberField
import pk.woodyard.ui.components.YardMetricCard
import pk.woodyard.ui.components.YardPageHeader
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardSectionLabel
import pk.woodyard.ui.components.YardSegmentedControl
import pk.woodyard.ui.components.YardSettingsRow
import pk.woodyard.ui.components.YardStatusTag
import pk.woodyard.ui.components.YardSurfaceCard
import pk.woodyard.ui.components.YardSwitch
import pk.woodyard.ui.components.YardTagTone
import pk.woodyard.ui.components.YardTextField
import pk.woodyard.ui.components.YardTableCellField
import pk.woodyard.ui.components.YardWarningNotice
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale
import pk.woodyard.ui.theme.YardResponsiveLayout
import pk.woodyard.ui.theme.YardResponsiveSpec

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesignSystemPreview(
    modifier: Modifier = Modifier,
    layout: YardResponsiveSpec = YardResponsiveLayout.compact,
) {
    var supplierValue by rememberSaveable { mutableStateOf("Chaudhry Timber Mart") }
    var rateValue by rememberSaveable { mutableStateOf("1,850") }
    var kgValue by rememberSaveable { mutableStateOf("0") }
    var largeValue by rememberSaveable { mutableStateOf("40") }
    var selectedSegment by rememberSaveable { mutableStateOf("Munn + kg") }
    var selectedChip by rememberSaveable { mutableStateOf("Kikar") }
    var switchOn by rememberSaveable { mutableStateOf(true) }
    var switchOff by rememberSaveable { mutableStateOf(false) }
    var selectedAvatar by rememberSaveable { mutableStateOf("Imran") }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = layout.contentMaxWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = layout.pageHorizontalInset)
                .padding(top = layout.pageTopInset, bottom = layout.sectionSpacing),
            verticalArrangement = Arrangement.spacedBy(layout.sectionSpacing),
        ) {
        YardPageHeader(title = "Wood Yard") {
            YardIconButton(
                icon = YardIcon.SEARCH,
                contentDescription = "Search preview",
                onClick = {},
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs)) {
            YardSectionLabel("Design system")
            Text(
                text = "Reusable UI components",
                style = YardTypeScale.title,
                color = YardColors.Ink,
            )
            Text(
                text = "A clean foundation preview. These controls are reusable building blocks, not product screens or connected workflows.",
                style = YardTypeScale.small,
                color = YardColors.Muted,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Buttons")
            YardSurfaceCard(
                modifier = Modifier
                    .widthIn(max = layout.formMaxWidth)
                    .align(Alignment.CenterHorizontally),
            ) {
                Text(
                    text = "Primary · press and hold to preview pressed state",
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                )
                YardPrimaryButton(
                    text = "Save & send invoice",
                    leadingIcon = YardIcon.SEND,
                    onClick = {},
                )
                YardPrimaryButton(
                    text = "Save & send invoice",
                    leadingIcon = YardIcon.SEND,
                    onClick = {},
                    enabled = false,
                )
                YardSecondaryButton(
                    text = "Share PDF",
                    leadingIcon = YardIcon.SHARE,
                    onClick = {},
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Inputs")
            YardSurfaceCard(
                modifier = Modifier
                    .widthIn(max = layout.formMaxWidth)
                    .align(Alignment.CenterHorizontally),
            ) {
                YardTextField(
                    label = "Supplier",
                    value = supplierValue,
                    onValueChange = { supplierValue = it },
                )
                YardTextField(
                    label = "Rate per munn (Rs)",
                    value = rateValue,
                    onValueChange = { rateValue = it },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                    ),
                )
                YardTextField(
                    label = "Kg",
                    value = kgValue,
                    onValueChange = { kgValue = it },
                    isError = true,
                    errorMessage = "Enter a weight above 0",
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
                    ),
                )
                YardTextField(
                    label = "Customer",
                    value = "Malik Furniture House",
                    onValueChange = {},
                    enabled = false,
                )
                YardTextField(
                    label = "Date",
                    value = "Today, 13 Dec",
                    onValueChange = {},
                    trailingContent = {
                        WoodYardIcon(
                            icon = YardIcon.CHEVRON,
                            contentDescription = null,
                            tint = YardColors.Ink,
                            size = YardIconSize.BUTTON,
                        )
                    },
                )
                YardLargeNumberField(
                    label = "Munn",
                    value = largeValue,
                    onValueChange = { largeValue = it },
                    placeholder = "0",
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal,
                    ),
                )
            }
            YardSurfaceCard(
                modifier = Modifier
                    .widthIn(max = layout.formMaxWidth)
                    .align(Alignment.CenterHorizontally),
            ) {
                YardAdaptiveGrid(
                    minItemWidth = YardDimensions.tableColumnWidth,
                    maxColumns = 3,
                    horizontalSpacing = YardSpacing.xs,
                ) { itemWidth ->
                    YardTableCellField(
                        label = "Munn",
                        value = "40",
                        onValueChange = {},
                        modifier = Modifier.width(itemWidth),
                    )
                    YardTableCellField(
                        label = "Kg",
                        value = "30",
                        onValueChange = {},
                        modifier = Modifier.width(itemWidth),
                    )
                    YardTableCellField(
                        label = "Rate",
                        value = "1,850",
                        onValueChange = {},
                        modifier = Modifier.width(itemWidth),
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Choosing")
            YardSurfaceCard {
                YardSegmentedControl(
                    options = listOf("Munn + kg", "Decimal munn", "Kg"),
                    selectedOption = selectedSegment,
                    onOptionSelected = { selectedSegment = it },
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                    listOf("Kikar", "Sheesham", "Poplar").forEach { option ->
                        YardChip(
                            text = option,
                            selected = selectedChip == option,
                            onClick = { selectedChip = option },
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Icon buttons, floating action and switch")
            YardSurfaceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
                ) {
                    YardIconButton(
                        icon = YardIcon.BACK,
                        contentDescription = "Back",
                        onClick = {},
                    )
                    YardIconButton(
                        icon = YardIcon.BELL,
                        contentDescription = "Notifications",
                        onClick = {},
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    YardFloatingActionButton(
                        onClick = {},
                        contentDescription = "New",
                    )
                }
                YardChip(
                    text = "Log cutting",
                    selected = true,
                    leadingIcon = YardIcon.LOG,
                    onClick = {},
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(YardSpacing.lg),
                ) {
                    YardSwitch(
                        checked = switchOn,
                        contentDescription = "Switch on preview",
                        onCheckedChange = { switchOn = it },
                    )
                    YardSwitch(
                        checked = switchOff,
                        contentDescription = "Switch off preview",
                        onCheckedChange = { switchOff = it },
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Tags and notices")
            YardSurfaceCard {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                    YardStatusTag("Positive", YardTagTone.POSITIVE)
                    YardStatusTag("Warning", YardTagTone.AMBER)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                    YardStatusTag("Neutral", YardTagTone.NEUTRAL)
                    YardStatusTag("Error", YardTagTone.DESTRUCTIVE)
                }
                YardWarningNotice(
                    text = "This is the shared warning notice style from the design reference.",
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Avatars")
            YardSurfaceCard {
                Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.md)) {
                    listOf("I" to "Imran", "B" to "Bilal").forEach { (initials, label) ->
                        YardAvatar(
                            initials = initials,
                            label = label,
                            selected = selectedAvatar == label,
                            onClick = { selectedAvatar = label },
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Cards, lists and messages")
            YardAdaptiveGrid(
                minItemWidth = YardDimensions.contentCardMinWidth,
                maxColumns = 2,
                horizontalSpacing = YardSpacing.xl,
                verticalSpacing = layout.gridSpacing,
            ) { itemWidth ->
                Column(
                    modifier = Modifier.width(itemWidth),
                    verticalArrangement = Arrangement.spacedBy(layout.gridSpacing),
                ) {
                    YardHeroCard(
                        label = "Profit today",
                        value = "Rs 122,200",
                    )
                    YardSurfaceCard(contentGap = 0.dp) {
                        YardListRow(
                            title = "Sale · Kikar planks",
                            subtitle = "Invoice sent · 4:12 pm",
                            leadingContent = {
                                YardIconBadge(
                                    icon = YardIcon.TRUCK,
                                    containerColor = YardColors.PositiveContainer,
                                    contentColor = YardColors.PositiveContent,
                                )
                            },
                        ) {
                            Text(
                                text = "+ Rs 75,000",
                                style = YardTypeScale.bodySemibold,
                                color = YardColors.Positive,
                            )
                        }
                        HorizontalDivider(color = YardColors.CardBorder)
                        YardListRow(
                            title = "Malik Furniture House",
                            subtitle = "Last sale 13 Dec",
                            leadingContent = {
                                YardIconBadge(
                                    icon = YardIcon.USER,
                                    containerColor = YardColors.NeutralContainer,
                                    contentColor = YardColors.NeutralContent,
                                )
                            },
                            trailingContent = {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Rs 25,000", style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                                    YardStatusTag("Partly paid", YardTagTone.AMBER)
                                }
                            },
                        )
                        HorizontalDivider(color = YardColors.CardBorder)
                        YardListRow(
                            title = "Staff & access",
                            subtitle = "Who can see profit",
                            leadingContent = {
                                YardIconBadge(
                                    icon = YardIcon.SHIELD,
                                    containerColor = YardColors.NeutralContainer,
                                    contentColor = YardColors.NeutralContent,
                                )
                            },
                        ) {
                            WoodYardIcon(
                                icon = YardIcon.CHEVRON,
                                contentDescription = null,
                                tint = YardColors.Muted,
                                size = YardIconSize.CHIP,
                            )
                        }
                        HorizontalDivider(color = YardColors.CardBorder)
                        YardListRow(
                            title = "Kikar beam 4×6",
                            subtitle = "12 munn 10 kg × Rs 2,300",
                        ) {
                            Text("28,175", style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                        }
                    }
                }
                Column(
                    modifier = Modifier.width(itemWidth),
                    verticalArrangement = Arrangement.spacedBy(layout.gridSpacing),
                ) {
                    YardSurfaceCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Kikar log · 2 Dec", style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                            Spacer(modifier = Modifier.weight(1f))
                            Text("1,630 kg", style = YardTypeScale.small, color = YardColors.Muted)
                        }
                        YardSegmentedProgressBar(
                            segments = listOf(
                                YardProgressSegment(600f, YardColors.Primary),
                                YardProgressSegment(700f, YardColors.Accent),
                                YardProgressSegment(330f, YardColors.Track),
                            ),
                        )
                        YardProgressLegendRow("Recorded cutting", "600 kg", YardColors.Primary)
                        YardProgressLegendRow("Estimated from sales", "700 kg", YardColors.Accent)
                    }
                    YardMessageBanner(
                        text = "Note: Firewood not cut yet, taken from oldest log.",
                        tone = YardMessageTone.WARNING,
                        leadingIcon = YardIcon.ALERT,
                    )
                    YardMessageBanner(
                        text = "3 customers overdue · Rs 96,000",
                        tone = YardMessageTone.WARNING,
                        leadingIcon = YardIcon.ALERT,
                        trailingIcon = YardIcon.CHEVRON,
                        onClick = {},
                    )
                    YardMessageBanner(
                        text = "Invoice sent on WhatsApp",
                        tone = YardMessageTone.SUCCESS,
                        leadingIcon = YardIcon.CHECK,
                    )
                    YardSurfaceCard(
                        contentPadding = PaddingValues(YardDimensions.emptyStatePadding),
                        contentGap = YardSpacing.sm,
                    ) {
                        YardEmptyState(
                            title = "No sales yet",
                            description = "Your first invoice will show here.",
                            icon = YardIcon.FILE,
                        )
                        YardPrimaryButton(
                            text = "New sale",
                            onClick = {},
                            modifier = Modifier.widthIn(max = YardDimensions.emptyStateActionMaxWidth),
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Cards and metrics")
            YardAdaptiveGrid(
                minItemWidth = YardDimensions.metricCardMinWidth,
                maxColumns = 3,
                horizontalSpacing = layout.gridSpacing,
                verticalSpacing = layout.gridSpacing,
            ) { itemWidth ->
                YardMetricCard(
                    label = "To receive",
                    value = "Rs 312,000",
                    modifier = Modifier.width(itemWidth),
                )
                YardMetricCard(
                    label = "Labor due",
                    value = "Rs 48,500",
                    modifier = Modifier.width(itemWidth),
                )
                YardMetricCard(
                    label = "Total stock",
                    value = "1,630 kg",
                    modifier = Modifier.width(itemWidth),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Action tiles")
            YardAdaptiveGrid(
                minItemWidth = YardDimensions.actionTileMinWidth,
                maxColumns = 4,
                horizontalSpacing = layout.gridSpacing,
                verticalSpacing = layout.gridSpacing,
            ) { itemWidth ->
                YardActionTile(
                    title = "Primary tile",
                    icon = YardIcon.TRUCK,
                    iconBackground = YardColors.PositiveContainer,
                    iconTint = YardColors.PositiveContent,
                    onClick = {},
                    modifier = Modifier.width(itemWidth),
                )
                YardActionTile(
                    title = "Secondary tile",
                    icon = YardIcon.TAG,
                    iconBackground = YardColors.AmberContainer,
                    iconTint = YardColors.AmberContent,
                    onClick = {},
                    modifier = Modifier.width(itemWidth),
                )
                YardActionTile(
                    title = "People tile",
                    icon = YardIcon.USERS,
                    iconBackground = YardColors.PositiveContainer,
                    iconTint = YardColors.PositiveContent,
                    onClick = {},
                    modifier = Modifier.width(itemWidth),
                )
                YardActionTile(
                    title = "Neutral tile",
                    icon = YardIcon.WALLET,
                    iconBackground = YardColors.NeutralContainer,
                    iconTint = YardColors.NeutralContent,
                    onClick = {},
                    modifier = Modifier.width(itemWidth),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Entry option cards")
            YardAdaptiveGrid(
                minItemWidth = YardDimensions.entryOptionMinWidth,
                maxColumns = 3,
                horizontalSpacing = layout.gridSpacing,
                verticalSpacing = layout.gridSpacing,
            ) { itemWidth ->
                YardEntryOptionCard(
                    title = "Option title",
                    description = "Supporting description",
                    icon = YardIcon.TRUCK,
                    containerColor = YardColors.PositiveContainer,
                    iconTint = YardColors.PositiveContent,
                    onClick = {},
                    modifier = Modifier.width(itemWidth),
                )
                YardEntryOptionCard(
                    title = "Another option",
                    description = "Supporting description",
                    icon = YardIcon.SCALE,
                    containerColor = YardColors.NeutralContainer,
                    iconTint = YardColors.NeutralContent,
                    onClick = {},
                    modifier = Modifier.width(itemWidth),
                )
                YardEntryOptionCard(
                    title = "Third option",
                    description = "Supporting description",
                    icon = YardIcon.FILE,
                    containerColor = YardColors.AmberContainer,
                    iconTint = YardColors.AmberContent,
                    onClick = {},
                    modifier = Modifier.width(itemWidth),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Sticky action footer")
            YardBottomActionBar(applyNavigationInsets = false) {
                YardPrimaryButton(text = "Save changes", onClick = {})
                YardSecondaryButton(text = "Cancel", onClick = {})
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Settings row and empty state")
            YardSurfaceCard(contentGap = YardSpacing.xs) {
                YardSettingsRow(
                    title = "Settings row",
                    subtitle = "Supporting text",
                    icon = YardIcon.SETTINGS,
                    onClick = {},
                )
                HorizontalDivider(color = YardColors.CardBorder)
                YardEmptyState(
                    title = "Nothing to display",
                    description = "Shared empty-state component preview.",
                    icon = YardIcon.FILE,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Icon library · ${YardIcon.entries.size} icons")
            YardSurfaceCard(contentGap = YardSpacing.xs) {
                YardAdaptiveGrid(
                    minItemWidth = YardDimensions.iconGalleryMinCellWidth,
                    maxColumns = 6,
                    horizontalSpacing = layout.gridSpacing,
                    verticalSpacing = layout.gridSpacing,
                ) { itemWidth ->
                    YardIcon.entries.forEach { icon ->
                        Column(
                            modifier = Modifier
                                .width(itemWidth)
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
                }
            }
        }

        Text(
            text = "Preview only · no business records, navigation destinations or modal workflows are connected.",
            style = YardTypeScale.small,
            color = YardColors.Muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = YardSpacing.xs),
        )
        }
    }
}
