package pk.woodyard.ui.sale

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.util.Date
import pk.woodyard.domain.formatting.YardFormatters
import pk.woodyard.ui.components.YardAmountRow
import pk.woodyard.ui.components.YardBottomActionBar
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardIconBadge
import pk.woodyard.ui.components.YardIconTone
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardScrollablePage
import pk.woodyard.ui.components.YardDivider
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.model.SaleReceiptLineUiModel
import pk.woodyard.ui.model.SaleReceiptUiState
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

@Composable
fun SaleSavedScreen(
    state: SaleReceiptUiState,
    onShare: () -> Unit,
    onPrint: () -> Unit,
    onDone: () -> Unit,
    shareEnabled: Boolean = false,
    printEnabled: Boolean = false,
) {
    YardScrollablePage(
        bottomContent = {
            YardBottomActionBar {
                YardPrimaryButton(
                    text = "Send on WhatsApp",
                    onClick = onShare,
                    enabled = shareEnabled,
                    leadingIcon = YardIcon.SEND,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                    YardSecondaryButton(
                        text = "Print",
                        onClick = onPrint,
                        enabled = printEnabled,
                        leadingIcon = YardIcon.FILE,
                        modifier = Modifier.weight(1f),
                    )
                    YardSecondaryButton(
                        text = "Done",
                        onClick = onDone,
                        modifier = Modifier.weight(1f),
                        leadingIcon = YardIcon.CHECK,
                    )
                }
            }
        },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            YardIconBadge(
                icon = YardIcon.CHECK,
                tone = YardIconTone.POSITIVE,
                size = 64.dp,
                iconSize = pk.woodyard.ui.icons.YardIconSize.FLOATING_ACTION,
            )
            Text("Sale saved", style = YardTypeScale.title, color = YardColors.Ink)
            Text(
                "Stock and khata are updated",
                style = YardTypeScale.body,
                color = YardColors.Muted,
            )
        }

        YardCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(state.businessName, style = YardTypeScale.headingBold, color = YardColors.Ink)
                Text(state.billNumber, style = YardTypeScale.body, color = YardColors.Muted)
            }
            Text(
                state.customerName + " · " + YardFormatters.date(state.date),
                style = YardTypeScale.body,
                color = YardColors.Muted,
            )
            YardDivider()
            state.lines.forEach { line ->
                YardAmountRow(
                    label = line.description,
                    value = YardFormatters.money(line.amount),
                )
            }
            YardDivider()
            YardAmountRow(
                label = "Total",
                value = YardFormatters.money(state.total),
                emphasized = true,
            )
            YardAmountRow(
                label = "Paid (cash)",
                value = YardFormatters.money(state.paidCash),
            )
            YardAmountRow(
                label = "This bill remaining",
                value = YardFormatters.money(state.currentBillBalance),
            )
            YardAmountRow(
                label = "Old balance",
                value = YardFormatters.money(state.oldBalance),
            )
            YardAmountRow(
                label = "Total balance",
                value = YardFormatters.money(state.totalBalance),
                tone = pk.woodyard.ui.components.YardAmountTone.AMBER,
                emphasized = true,
            )
        }
    }
}

@Preview(name = "Small phone 320dp", showBackground = true, widthDp = 320, heightDp = 720)
@Preview(name = "Large text 360dp", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f)
@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SaleSavedScreenPreview() {
    SaleSavedScreen(
        state = SaleReceiptUiState(
            businessName = "Your Wood Yard",
            billNumber = "Bill #1043",
            customerName = "Aslam Furniture",
            date = Date(1_797_000_000_000L),
            lines = listOf(
                SaleReceiptLineUiModel("Sheesham 20.67 CFT × 4,000", BigDecimal("82680")),
                SaleReceiptLineUiModel("Kikar 15 CFT × 1,800", BigDecimal("27000")),
                SaleReceiptLineUiModel("Loading and transport", BigDecimal("1500")),
                SaleReceiptLineUiModel("Discount", BigDecimal("-680")),
            ),
            total = BigDecimal("110500"),
            paidCash = BigDecimal("60000"),
            currentBillBalance = BigDecimal("50500"),
            oldBalance = BigDecimal("35000"),
            totalBalance = BigDecimal("85500"),
        ),
        onShare = {},
        onPrint = {},
        onDone = {},
    )
}
