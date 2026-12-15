package pk.woodyard.ui.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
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
import pk.woodyard.ui.components.YardActionTile
import pk.woodyard.ui.components.YardBottomActionBar
import pk.woodyard.ui.components.YardAvatar
import pk.woodyard.ui.components.YardChip
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardEntryOptionCard
import pk.woodyard.ui.components.YardIconBadge
import pk.woodyard.ui.components.YardIconButton
import pk.woodyard.ui.components.YardFloatingActionButton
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

@Composable
fun DesignSystemPreview(
    modifier: Modifier = Modifier,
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

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = YardDimensions.pageHorizontalInset)
            .padding(top = YardDimensions.pageTopSpace, bottom = YardSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(YardSpacing.lg),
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
            YardSurfaceCard {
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
            YardSurfaceCard {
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
            YardSurfaceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
                ) {
                    YardTableCellField(
                        label = "Munn",
                        value = "40",
                        onValueChange = {},
                        modifier = Modifier.weight(1f),
                    )
                    YardTableCellField(
                        label = "Kg",
                        value = "30",
                        onValueChange = {},
                        modifier = Modifier.width(YardDimensions.tableColumnWidth),
                    )
                    YardTableCellField(
                        label = "Rate",
                        value = "1,850",
                        onValueChange = {},
                        modifier = Modifier.width(YardDimensions.tableColumnWidth),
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
                Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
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
                Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                    YardStatusTag("Positive", YardTagTone.POSITIVE)
                    YardStatusTag("Warning", YardTagTone.AMBER)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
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
            YardSectionLabel("Cards and metrics")
            Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardMetricCard(
                    label = "Metric label",
                    value = "—",
                    modifier = Modifier.weight(1f),
                )
                YardMetricCard(
                    label = "Another metric",
                    value = "—",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Action tiles")
            Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardActionTile(
                    title = "Primary tile",
                    icon = YardIcon.TRUCK,
                    iconBackground = YardColors.PositiveContainer,
                    iconTint = YardColors.PositiveContent,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
                YardActionTile(
                    title = "Secondary tile",
                    icon = YardIcon.TAG,
                    iconBackground = YardColors.AmberContainer,
                    iconTint = YardColors.AmberContent,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardActionTile(
                    title = "People tile",
                    icon = YardIcon.USERS,
                    iconBackground = YardColors.PositiveContainer,
                    iconTint = YardColors.PositiveContent,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
                YardActionTile(
                    title = "Neutral tile",
                    icon = YardIcon.WALLET,
                    iconBackground = YardColors.NeutralContainer,
                    iconTint = YardColors.NeutralContent,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSectionLabel("Entry option cards")
            Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardEntryOptionCard(
                    title = "Option title",
                    description = "Supporting description",
                    icon = YardIcon.TRUCK,
                    containerColor = YardColors.PositiveContainer,
                    iconTint = YardColors.PositiveContent,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
                YardEntryOptionCard(
                    title = "Another option",
                    description = "Supporting description",
                    icon = YardIcon.SCALE,
                    containerColor = YardColors.NeutralContainer,
                    iconTint = YardColors.NeutralContent,
                    onClick = {},
                    modifier = Modifier.weight(1f),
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
            text = "Preview only · no business records, navigation destinations or modal workflows are connected.",
            style = YardTypeScale.small,
            color = YardColors.Muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = YardSpacing.xs),
        )
    }
}
