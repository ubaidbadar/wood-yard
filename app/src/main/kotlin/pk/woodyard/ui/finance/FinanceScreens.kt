package pk.woodyard.ui.finance

import pk.woodyard.ui.components.*
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun AccountsScreen(
    onBack: () -> Unit,
    onCloseDay: () -> Unit,
) {
    YardScreen {
        YardScrollBody {
            Spacer(Modifier.height(6.dp))
            YardPageHeader("Accounts", onBack)
            Text("Cash, bank balances and daily movement", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(14.dp))
            YardCard {
                Text("Total available balance", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text("Rs 3,65,800", color = YardColors.Ink, style = MaterialTheme.typography.headlineLarge)
                Text("Sample figures · not connected to live accounts", color = YardColors.Muted, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AccountCard("Cash in hand", "Rs 2,45,800", Icons.Outlined.AccountBalanceWallet, Modifier.weight(1f))
                AccountCard("Bank", "Rs 1,20,000", Icons.Outlined.AccountBalance, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            Text("Today's cashbook", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            listOf(
                Triple("Opening balance", "Opening", 220_000L),
                Triple("Customer collections", "Money received", 85_000L),
                Triple("Supplier payment", "Money paid", -45_000L),
                Triple("Labour and expenses", "Money paid", -14_200L),
            ).forEach { (label, subtitle, amount) ->
                YardCard {
                    YardAmountRow(
                        label = "$label · $subtitle",
                        amount = (if (amount < 0) "– " else "+ ") + formatRupees(kotlin.math.abs(amount)),
                        color = if (amount < 0) YardColors.Brown else YardColors.Primary,
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
            YardInfoBanner("Transfers between cash and bank accounts must not be counted as income or expenses.")
            Spacer(Modifier.height(18.dp))
        }
        YardStickyFooter {
            YardPrimaryButton("Review and close day", onCloseDay)
        }
    }
}

@Composable
private fun AccountCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    YardCard(modifier = modifier) {
        YardIconTile(icon, YardColors.Primary, YardColors.PrimarySoft)
        Spacer(Modifier.height(10.dp))
        Text(label, color = YardColors.Muted, style = MaterialTheme.typography.bodySmall)
        Text(value, color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
internal fun ReportsScreen(onBack: () -> Unit) {
    var period by rememberSaveable { mutableStateOf("This month") }
    YardScreen {
        YardScrollBody {
            Spacer(Modifier.height(6.dp))
            YardPageHeader("Reports", onBack)
            Text("Understand performance, not just cash movement", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(14.dp))
            YardUnitSelector(
                label = "Reporting period",
                value = period,
                options = listOf("Today", "This week", "This month", "This year"),
                onValueChange = { period = it },
            )
            Spacer(Modifier.height(12.dp))
            YardCard {
                Text("Estimated net profit", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text("Rs 1,84,500", color = YardColors.Primary, style = MaterialTheme.typography.headlineLarge)
                YardStatusPill("Sample report", YardStatusTone.Info)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ReportMetric("Sales", "Rs 8.4 lac", YardColors.Mint, YardColors.Primary, Modifier.weight(1f))
                ReportMetric("Purchases", "Rs 4.9 lac", YardColors.Peach, YardColors.Brown, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ReportMetric("Expenses", "Rs 82,000", YardColors.BlueSoft, YardColors.Blue, Modifier.weight(1f))
                ReportMetric("Labour", "Rs 64,000", YardColors.Lavender, YardColors.Purple, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            Text("Operational insights", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            YardCard {
                YardAmountRow("Finished stock valuation", "Rs 12,40,000")
                YardAmountRow("Customer receivables", "Rs 2,45,000")
                YardAmountRow("Supplier payables", "Rs 1,20,000")
                YardAmountRow("Cutting and wastage review", "View batches")
            }
            Spacer(Modifier.height(12.dp))
            YardInfoBanner("Profit must use the cost allocated to finished stock and account for returns, by-products, labour and direct production costs.")
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun ReportMetric(
    label: String,
    value: String,
    background: androidx.compose.ui.graphics.Color,
    foreground: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    androidx.compose.material3.Surface(modifier = modifier, color = background, shape = YardShapes.Card) {
        Column(Modifier.padding(14.dp)) {
            Text(label, color = foreground.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(5.dp))
            Text(value, color = foreground, style = MaterialTheme.typography.titleLarge)
        }
    }
}
