package pk.woodyard.ui.parties

import pk.woodyard.ui.components.*
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSizes
import pk.woodyard.ui.theme.YardSpacing
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal data class YardPartyPreview(
    val id: String,
    val name: String,
    val role: String,
    val phone: String,
    val balance: Long,
    val direction: String,
)

internal object YardPartyPreviewData {
    val parties = listOf(
        YardPartyPreview("aslam", "Aslam Furniture", "Customer", "03•• ••• 2810", 35_000, "Receive"),
        YardPartyPreview("rashid", "Rashid Timber", "Supplier", "03•• ••• 7412", 45_000, "Pay"),
        YardPartyPreview("cutting", "Cutting Team", "Labour", "03•• ••• 1904", 8_000, "Pay"),
        YardPartyPreview("naveed", "Naveed Furniture", "Customer", "03•• ••• 6721", 18_500, "Receive"),
        YardPartyPreview("bilal", "Bilal Wood Supply", "Supplier", "03•• ••• 3380", 12_000, "Pay"),
    )
}

@Composable
internal fun PartiesScreen(
    onOpenParty: (String) -> Unit,
    onTabSelected: (YardTab) -> Unit,
    onAddEntry: () -> Unit,
) {
    var search by rememberSaveable { mutableStateOf("") }
    var selectedRole by rememberSaveable { mutableStateOf("All") }
    val filtered = YardPartyPreviewData.parties.filter { party ->
        (selectedRole == "All" || party.role == selectedRole) &&
            (search.isBlank() || party.name.contains(search, true) || party.phone.contains(search, true))
    }

    YardScreen {
        YardScrollBody {
            Spacer(Modifier.height(8.dp))
            Text("Khata", color = YardColors.Ink, style = MaterialTheme.typography.headlineLarge)
            Text("Customers, suppliers and workers", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryBalanceCard("To receive", "Rs 2,45,000", YardColors.Mint, YardColors.Primary, Modifier.weight(1f))
                SummaryBalanceCard("To pay", "Rs 1,20,000", YardColors.Peach, YardColors.Brown, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            YardSearchField(search, { search = it }, placeholder = "Search name or phone")
            Spacer(Modifier.height(12.dp))
            YardSegmentedControl(
                options = listOf("All", "Customer", "Supplier", "Labour"),
                selected = selectedRole,
                onSelect = { selectedRole = it },
            )
            Spacer(Modifier.height(12.dp))
            filtered.forEach { party ->
                PartyRow(party = party, onClick = { onOpenParty(party.id) })
                Spacer(Modifier.height(10.dp))
            }
            if (filtered.isEmpty()) {
                YardCard {
                    Text("No parties found", color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
                    Text("Try another name or role.", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(Modifier.height(18.dp))
        }
        YardBottomBar(selected = YardTab.Khata, onSelect = onTabSelected, onAdd = onAddEntry)
    }
}

@Composable
private fun SummaryBalanceCard(
    label: String,
    value: String,
    background: Color,
    foreground: Color,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, color = background, shape = YardShapes.Card) {
        Column(Modifier.padding(14.dp)) {
            Text(label, color = foreground.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(5.dp))
            Text(value, color = foreground, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun PartyRow(party: YardPartyPreview, onClick: () -> Unit) {
    val icon = when (party.role) {
        "Supplier" -> Icons.Outlined.Store
        "Labour" -> Icons.Outlined.Groups
        else -> Icons.Outlined.Person
    }
    YardCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            YardIconTile(icon, YardColors.Primary, YardColors.PrimarySoft, size = 50.dp, iconSize = YardSizes.Icon)
            Column(Modifier.weight(1f)) {
                Text(party.name, color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
                Text("${party.role} · ${party.phone}", color = YardColors.Muted, style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatRupees(party.balance), color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
                YardStatusPill(if (party.direction == "Receive") "To receive" else "To pay",
                    if (party.direction == "Receive") YardStatusTone.Positive else YardStatusTone.Warning)
            }
        }
    }
}

@Composable
internal fun PartyLedgerScreen(
    partyId: String,
    onBack: () -> Unit,
    onNewSale: () -> Unit,
    onReceive: () -> Unit,
    onPay: () -> Unit,
) {
    val party = YardPartyPreviewData.parties.firstOrNull { it.id == partyId } ?: YardPartyPreviewData.parties.first()
    val entries = listOf(
        Triple("Invoice #1043", "10 Dec · Sale", 24_500L),
        Triple("Payment received", "09 Dec · Cash", -15_000L),
        Triple("Invoice #1037", "06 Dec · Sale", 25_500L),
    )
    YardScreen {
        YardScrollBody {
            Spacer(Modifier.height(6.dp))
            YardPageHeader(party.name, onBack)
            Text("${party.role} · ${party.phone}", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(14.dp))
            YardCard {
                Text(if (party.direction == "Receive") "Outstanding receivable" else "Outstanding payable",
                    color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text(formatRupees(party.balance), color = YardColors.Ink, style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(8.dp))
                YardStatusPill(if (party.direction == "Receive") "Customer balance" else "Supplier / labour balance",
                    if (party.direction == "Receive") YardStatusTone.Positive else YardStatusTone.Warning)
            }
            Spacer(Modifier.height(14.dp))
            Text("Recent ledger", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            entries.forEach { (title, subtitle, amount) ->
                YardCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(title, color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
                            Text(subtitle, color = YardColors.Muted, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            (if (amount < 0) "– " else "+ ") + formatRupees(kotlin.math.abs(amount)),
                            color = if (amount < 0) YardColors.Primary else YardColors.Ink,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            YardInfoBanner("A party can have multiple roles. Customer receivables and supplier payables remain separate ledgers.")
            Spacer(Modifier.height(18.dp))
        }
        YardStickyFooter {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                YardSecondaryButton("Pay", onPay, Modifier.weight(1f))
                YardSecondaryButton("Receive", onReceive, Modifier.weight(1f))
                YardPrimaryButton("New sale", onNewSale, Modifier.weight(1.2f))
            }
        }
    }
}
