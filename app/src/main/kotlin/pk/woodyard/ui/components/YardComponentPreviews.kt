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

@Preview(name = "Lakri components · 390dp", showBackground = true, widthDp = 390)
@Composable
private fun YardComponentGalleryPreview() {
    WoodYardTheme {
        var supplier by remember { mutableStateOf("Chaudhry Timber Mart") }
        var selectedUnit by remember { mutableIntStateOf(0) }
        var selectedChip by remember { mutableStateOf("Kikar") }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(YardColors.Background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            YardPrimaryButton(
                text = "Save & send invoice",
                leadingIcon = YardIcon.SEND,
                onClick = {},
            )
            YardSecondaryButton(
                text = "Share PDF",
                leadingIcon = YardIcon.SHARE,
                onClick = {},
            )
            YardInputField(
                label = "Supplier",
                value = supplier,
                onValueChange = { supplier = it },
            )
            YardInputField(
                label = "Munn",
                value = "40",
                onValueChange = {},
                largeNumber = true,
                readOnly = true,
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
                    icon = YardIcon.USER,
                    iconTone = YardIconTone.NEUTRAL,
                    trailingContent = {
                        YardStatusPill("Partly paid", YardStatusTone.AMBER)
                    },
                )
            }
            YardNotice(
                text = "3 customers overdue · Rs 96,000",
                icon = YardIcon.ALERT,
            )
            YardSuccessToast(text = "Invoice sent on WhatsApp")
            YardEmptyState(
                title = "No sales yet",
                message = "Your first invoice will show here.",
                actionText = "New sale",
                onAction = {},
            )
            YardBottomNavigation(
                selected = YardTab.HOME,
                onSelected = {},
                onCreate = {},
            )
        }
    }
}
