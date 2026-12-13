package pk.woodyard.ui.more

import pk.woodyard.ui.components.*
import pk.woodyard.ui.model.YardAction
import pk.woodyard.ui.theme.YardColors
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun MoreScreen(
    onAction: (YardAction) -> Unit,
    onTabSelected: (YardTab) -> Unit,
    onAddEntry: () -> Unit,
) {
    val operations = listOf(YardAction.Stock, YardAction.Cutting, YardAction.Labour, YardAction.Expense, YardAction.Rates)
    val records = listOf(YardAction.Invoices, YardAction.Parties, YardAction.Accounts, YardAction.Reports, YardAction.Settings)

    YardScreen {
        YardScrollBody {
            Spacer(Modifier.height(8.dp))
            Text("More", color = YardColors.Ink, style = MaterialTheme.typography.headlineLarge)
            Text("Manage your yard and business records", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(18.dp))
            Text("Yard operations", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            operations.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { action ->
                        ModuleCard(action, Modifier.weight(1f)) { onAction(action) }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text("Money and records", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(10.dp))
            records.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { action ->
                        ModuleCard(action, Modifier.weight(1f)) { onAction(action) }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(18.dp))
        }
        YardBottomBar(selected = YardTab.More, onSelect = onTabSelected, onAdd = onAddEntry)
    }
}

@Composable
private fun ModuleCard(
    action: YardAction,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    YardCard(modifier = modifier.clickable(onClick = onClick)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            YardIconTile(action.icon, action.tint, action.background, size = 46.dp)
            Column(Modifier.weight(1f)) {
                Text(action.title, color = YardColors.Ink, style = MaterialTheme.typography.titleSmall)
                Text(action.subtitle, color = YardColors.Muted, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
