package pk.woodyard.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.theme.WoodYardTheme
import pk.woodyard.ui.theme.YardColors

/** A single 390dp gallery to compare every shared component with the supplied HTML. */
@Preview(name = "Lakri components · 390dp", showBackground = true, widthDp = 390)
@Composable
private fun YardComponentGalleryPreview() {
    WoodYardTheme {
        val supplier = rememberTextFieldState("Chaudhry Timber Mart")
        val errorWeight = rememberTextFieldState("0")
        val customer = rememberTextFieldState("Malik Furniture House")
        val munn = rememberTextFieldState("40")
        val date = rememberTextFieldState("Today, 13 Dec")
        val rate = rememberTextFieldState("1,850")
        val woodType = rememberTextFieldState("Kikar")
        val gridMunn = rememberTextFieldState("40")
        val gridKg = rememberTextFieldState("30")
        var selectedUnit by remember { mutableIntStateOf(0) }
        var selectedChip by remember { mutableStateOf("Kikar") }
        var selectedAvatar by remember { mutableStateOf("Imran") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(YardColors.Background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            YardHomeHeader(
                dateText = "Sunday, 13 Dec",
                title = "Today",
                onNotifications = {},
            )
            YardBackHeader(title = "Buy wood", onBack = {})
            YardPageHeader(title = "Stock") {
                YardChip(
                    text = "Log cutting",
                    selected = true,
                    onClick = {},
                    leadingIcon = YardIcon.FILTER,
                )
            }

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

            YardInputField(
                label = "Supplier",
                state = supplier,
            )
            YardInputField(
                label = "Kg",
                state = errorWeight,
                isError = true,
                supportingText = "Enter a weight above 0",
            )
            YardInputField(
                label = "Customer",
                state = customer,
                enabled = false,
            )
            YardInputField(
                label = "Munn",
                state = munn,
                largeNumber = true,
                readOnly = true,
            )
            YardInputField(
                label = "Date",
                state = date,
                readOnly = true,
                trailingIcon = YardIcon.CHEVRON,
            )
            YardInputField(
                label = "Rate per munn (Rs)",
                state = rate,
                compact = true,
            )
            YardInputGrid(
                first = {
                    YardInputField(
                        label = "Wood type",
                        state = woodType,
                        compact = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                second = {
                    YardInputField(
                        label = "Munn",
                        state = gridMunn,
                        compact = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                third = {
                    YardInputField(
                        label = "Kg",
                        state = gridKg,
                        compact = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
            )

            YardSegmentedControl(
                options = listOf("Munn + kg", "Decimal munn", "Kg"),
                selectedIndex = selectedUnit,
                onSelectedIndexChange = { selectedUnit = it },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Kikar", "Sheesham", "Poplar").forEach { label ->
                    YardChip(
                        text = label,
                        selected = selectedChip == label,
                        onClick = { selectedChip = label },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                YardIconButton(icon = YardIcon.BACK, onClick = {})
                YardIconButton(icon = YardIcon.BELL, onClick = {})
                YardFloatingActionButton(onClick = {})
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                YardAvatar(
                    name = "Imran",
                    initials = "I",
                    selected = selectedAvatar == "Imran",
                    onClick = { selectedAvatar = "Imran" },
                )
                YardAvatar(
                    name = "Bilal",
                    initials = "B",
                    selected = selectedAvatar == "Bilal",
                    onClick = { selectedAvatar = "Bilal" },
                )
            }

            YardSectionLabel("Overview")
            YardHeroCard(title = "Profit today", value = "Rs 122,200")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                YardMetricTile(
                    label = "To receive",
                    value = "Rs 312,000",
                    modifier = Modifier.weight(1f),
                )
                YardMetricTile(
                    label = "Labor due",
                    value = "Rs 48,500",
                    modifier = Modifier.weight(1f),
                )
            }
            YardCard {
                YardSectionLabel("List rows")
                YardListRow(
                    title = "Sale · Kikar planks",
                    subtitle = "Invoice sent · 4:12 pm",
                    icon = YardIcon.UP,
                    trailingContent = {
                        YardAmountText("+ Rs 75,000", tone = YardAmountTone.POSITIVE)
                    },
                )
                YardDivider()
                YardListRow(
                    title = "Malik Furniture House",
                    subtitle = "Last sale 13 Dec",
                    leadingContent = {
                        YardInitialBadge("M", tone = YardIconTone.NEUTRAL)
                    },
                    trailingContent = {
                        Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                            YardAmountText("Rs 25,000")
                            YardStatusPill("Partly paid", YardStatusTone.AMBER)
                        }
                    },
                )
                YardDivider()
                YardListRow(
                    title = "Staff & access",
                    subtitle = "Who can see profit",
                    icon = YardIcon.LOCK,
                    trailingContent = {
                        pk.woodyard.ui.icons.WoodYardIcon(
                            icon = YardIcon.CHEVRON,
                            contentDescription = null,
                            size = pk.woodyard.ui.icons.YardIconSize.BUTTON,
                            tint = YardColors.Ink,
                        )
                    },
                )
                YardDivider()
                YardListRow(
                    title = "Kikar beam 4×6",
                    subtitle = "12 munn 10 kg × Rs 2,300",
                    trailingContent = {
                        YardAmountText("Rs 28,175")
                    },
                )
            }
            YardCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Text("Kikar log · 2 Dec", style = pk.woodyard.ui.theme.YardTypeScale.bodySemibold)
                    Text("1,630 kg", style = pk.woodyard.ui.theme.YardTypeScale.small, color = YardColors.Muted)
                }
                YardProgressBar(
                    segments = listOf(
                        YardProgressSegment(0.37f, YardColors.Primary),
                        YardProgressSegment(0.43f, YardColors.ProgressAmber),
                        YardProgressSegment(0.20f, YardColors.ProgressTrack),
                    ),
                )
                YardProgressLegendRow(
                    label = "Recorded cutting",
                    value = "600 kg",
                    color = YardColors.Primary,
                )
                YardProgressLegendRow(
                    label = "Estimated from sales",
                    value = "700 kg",
                    color = YardColors.ProgressAmber,
                )
            }
            YardNotice(text = "Note: Firewood not cut yet, taken from oldest log.")
            YardNotice(
                text = "3 customers overdue · Rs 96,000",
                icon = YardIcon.ALERT,
                emphasized = true,
                trailingContent = {
                    pk.woodyard.ui.icons.WoodYardIcon(
                        icon = YardIcon.CHEVRON,
                        contentDescription = null,
                        size = pk.woodyard.ui.icons.YardIconSize.BUTTON,
                        tint = YardColors.WarningContent,
                    )
                },
            )
            YardSuccessToast(text = "Invoice sent on WhatsApp")
            YardEmptyState(
                title = "No sales yet",
                message = "Your first invoice will show here.",
                actionText = "New sale",
                onAction = {},
            )

            YardBottomActionBar(
                helperContent = {
                    YardActionHelper(
                        text = "Imran gets a slip on WhatsApp",
                        icon = YardIcon.SHIELD,
                    )
                },
            ) {
                YardPrimaryButton(
                    text = "Pay & send slip",
                    leadingIcon = YardIcon.SEND,
                    onClick = {},
                )
                YardSecondaryButton(
                    text = "Skip for now",
                    onClick = {},
                )
            }
            YardBottomActionBar {
                YardPrimaryButton(
                    text = "Receive payment",
                    leadingIcon = YardIcon.WALLET,
                    onClick = {},
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    YardSecondaryButton(
                        text = "Share PDF",
                        leadingIcon = YardIcon.SHARE,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                    YardSecondaryButton(
                        text = "Copy link",
                        leadingIcon = YardIcon.COPY,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            YardBottomNavigation(
                selected = YardTab.HOME,
                onSelected = {},
                onCreate = {},
            )
        }
    }
}
