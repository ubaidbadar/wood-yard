package pk.woodyard.ui.transactions

import pk.woodyard.ui.components.*
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardShapes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private data class TransactionPreview(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: Long,
    val kind: String,
    val status: String,
)

private val sampleTransactions = listOf(
    TransactionPreview("1043", "Aslam Furniture", "Sale invoice · Today, 10:42 AM", 24_500, "Sales", "Partially paid"),
    TransactionPreview("P-208", "Rashid Timber", "Wood purchase · Today, 09:15 AM", 86_000, "Purchases", "Partially paid"),
    TransactionPreview("L-071", "Cutting team", "Labour payment · Yesterday", 8_000, "Payments", "Paid"),
    TransactionPreview("E-031", "Diesel and fuel", "Expense · Yesterday", 3_200, "Expenses", "Paid"),
    TransactionPreview("1042", "Naveed Furniture", "Sale invoice · 11 Dec", 42_000, "Sales", "Paid"),
)

@Composable
internal fun TransactionsScreen(
    onOpenInvoice: (String) -> Unit,
    onNewSale: () -> Unit,
    onTabSelected: (YardTab) -> Unit,
    onAddEntry: () -> Unit,
) {
    var filter by rememberSaveable { mutableStateOf("All") }
    var search by rememberSaveable { mutableStateOf("") }
    val filtered = sampleTransactions.filter {
        (filter == "All" || it.kind == filter) &&
            (search.isBlank() || it.title.contains(search, true) || it.id.contains(search, true))
    }

    YardScreen {
        YardScrollBody {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Sales & activity", color = YardColors.Ink, style = MaterialTheme.typography.headlineLarge)
                    Text("Invoices, purchases, payments and expenses", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
                }
                TextButton(onClick = onNewSale) { Text("New sale") }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TransactionSummaryCard("Sales today", "Rs 85,000", YardColors.Mint, YardColors.Primary, Modifier.weight(1f))
                TransactionSummaryCard("Expenses today", "Rs 7,400", YardColors.Peach, YardColors.Brown, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            YardSearchField(search, { search = it }, placeholder = "Search invoice or party")
            Spacer(Modifier.height(12.dp))
            YardSegmentedControl(
                options = listOf("All", "Sales", "Purchases", "Payments", "Expenses"),
                selected = filter,
                onSelect = { filter = it },
            )
            Spacer(Modifier.height(12.dp))
            filtered.forEach { transaction ->
                TransactionRow(transaction) {
                    if (transaction.kind == "Sales") onOpenInvoice(transaction.id)
                }
                Spacer(Modifier.height(9.dp))
            }
            if (filtered.isEmpty()) {
                YardCard {
                    Text("No transactions found", color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
                    Text("Try another search or category.", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(18.dp))
        }
        YardBottomBar(selected = YardTab.Sales, onSelect = onTabSelected, onAdd = onAddEntry)
    }
}

@Composable
private fun TransactionSummaryCard(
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

@Composable
private fun TransactionRow(
    transaction: TransactionPreview,
    onClick: () -> Unit,
) {
    val icon = when (transaction.kind) {
        "Purchases" -> Icons.Outlined.LocalShipping
        "Payments" -> Icons.Outlined.AccountBalanceWallet
        "Expenses" -> Icons.Outlined.LocalGasStation
        else -> Icons.Outlined.ReceiptLong
    }
    YardCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            YardIconTile(icon, YardColors.Primary, YardColors.PrimarySoft, size = 48.dp)
            Column(Modifier.weight(1f)) {
                Text(transaction.title, color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
                Text("${transaction.id} · ${transaction.subtitle}", color = YardColors.Muted, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(5.dp))
                YardStatusPill(
                    transaction.status,
                    if (transaction.status == "Paid") YardStatusTone.Positive else YardStatusTone.Warning,
                )
            }
            Text(formatRupees(transaction.amount), color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
internal fun InvoicePreviewScreen(
    invoiceId: String,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onPrint: () -> Unit,
) {
    YardScreen {
        YardScrollBody {
            Spacer(Modifier.height(6.dp))
            YardPageHeader("Invoice #$invoiceId", onBack)
            Spacer(Modifier.height(12.dp))
            YardCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("WOOD YARD", color = YardColors.Primary, style = MaterialTheme.typography.titleLarge)
                        Text("Sales invoice", color = YardColors.Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    YardStatusPill("Sample invoice", YardStatusTone.Info)
                }
                Spacer(Modifier.height(12.dp))
                YardDivider(dashed = true)
                Spacer(Modifier.height(12.dp))
                YardAmountRow("Customer", "Aslam Furniture")
                YardAmountRow("Date", "13 Dec 2026")
                YardAmountRow("Payment", "Partially paid")
                Spacer(Modifier.height(12.dp))
                YardDivider()
                Spacer(Modifier.height(12.dp))
                YardAmountRow("Kikar planks · 10 CFT × Rs 1,900", "Rs 19,000")
                YardAmountRow("Sheesham · 1 CFT × Rs 4,200", "Rs 4,200")
                YardAmountRow("Loading and transport", "Rs 1,300")
                YardAmountRow("Discount", "– Rs 0")
                Spacer(Modifier.height(12.dp))
                YardDivider(dashed = true)
                Spacer(Modifier.height(12.dp))
                YardAmountRow("Invoice total", "Rs 24,500", emphasized = true)
                YardAmountRow("Paid", "Rs 10,000")
                YardAmountRow("Balance due", "Rs 14,500", emphasized = true, color = YardColors.Brown)
            }
            Spacer(Modifier.height(12.dp))
            YardCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    YardIconTile(Icons.Outlined.QrCode2, YardColors.Primary, YardColors.Mint, size = 52.dp)
                    Column(Modifier.weight(1f)) {
                        Text("Online verification", color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
                        Text("A signed QR link will confirm this invoice against the server record.", color = YardColors.Muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(10.dp))
                YardStatusPill("Preview only · not verified online", YardStatusTone.Warning)
            }
            Spacer(Modifier.height(12.dp))
            YardInfoBanner("Automatic WhatsApp delivery will run after the invoice is committed on the server. A failed message will not affect the invoice.")
            Spacer(Modifier.height(18.dp))
        }
        YardStickyFooter {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                YardSecondaryButton("Print", onPrint, Modifier.weight(1f))
                YardPrimaryButton("Share invoice", onShare, Modifier.weight(1.3f))
            }
        }
    }
}
