package pk.woodyard.ui.expenses

import pk.woodyard.ui.components.*
import pk.woodyard.ui.forms.YardFormState
import pk.woodyard.ui.forms.digitsOnly
import pk.woodyard.ui.forms.yardFormSaver
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

internal data class ExpenseDraft(
    val category: String = "Transport",
    val amount: String = "2500",
    val costType: String = "Operating",
    val paidFrom: String = "Cash",
    val note: String = "",
)

private enum class ExpenseField { Amount }

private fun validateExpense(draft: ExpenseDraft): Map<ExpenseField, String> =
    if ((draft.amount.toLongOrNull() ?: 0L) <= 0L) {
        mapOf(ExpenseField.Amount to "Enter an expense amount.")
    } else {
        emptyMap()
    }

private fun expenseFormSaver() = yardFormSaver<ExpenseDraft, ExpenseField>(
    saveValues = { listOf(it.category, it.amount, it.costType, it.paidFrom, it.note) },
    restoreValues = { values ->
        ExpenseDraft(
            category = values.getOrElse(0) { "Transport" },
            amount = values.getOrElse(1) { "2500" },
            costType = values.getOrElse(2) { "Operating" },
            paidFrom = values.getOrElse(3) { "Cash" },
            note = values.getOrElse(4) { "" },
        )
    },
    validator = ::validateExpense,
)

@Composable
internal fun ExpensesScreen(
    onBack: () -> Unit,
    onSaveExpense: suspend (ExpenseDraft) -> Result<Unit>,
) {
    var showSheet by rememberSaveable { mutableStateOf(false) }
    val form = rememberSaveable(showSheet, saver = expenseFormSaver()) {
        YardFormState(ExpenseDraft(), ::validateExpense)
    }
    val scope = rememberCoroutineScope()

    YardScreen {
        YardScrollBody {
            Spacer(Modifier.height(6.dp))
            YardPageHeader("Expenses", onBack)
            Text("Track daily costs without losing sight of production costs.", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ExpenseSummaryCard("This month", "Rs 1,28,400", YardColors.Peach, YardColors.Brown, Modifier.weight(1f))
                ExpenseSummaryCard("Today", "Rs 7,400", YardColors.Mint, YardColors.Primary, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            YardCard {
                Text("Cost classification", color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text("Production costs are attached to a purchase or cutting batch and allocated to stock. Operating costs stay in the profit and loss report.", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(14.dp))
            Text("Recent expenses", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            listOf(
                Triple("Diesel and fuel", "Today · Production", 3_200L),
                Triple("Electricity", "Yesterday · Operating", 2_800L),
                Triple("Blade sharpening", "11 Dec · Production", 1_400L),
                Triple("Yard rent", "01 Dec · Operating", 35_000L),
            ).forEach { (title, subtitle, amount) ->
                YardCard {
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        YardIconTile(Icons.Outlined.ReceiptLong, YardColors.Brown, YardColors.Peach, size = 46.dp)
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text(title, color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
                            Text(subtitle, color = YardColors.Muted, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(formatRupees(amount), color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(18.dp))
        }
        YardStickyFooter {
            YardPrimaryButton("Add expense", { showSheet = true }, icon = Icons.Outlined.Add)
        }
    }

    if (showSheet) {
        YardModalBottomSheet(onDismiss = { showSheet = false }) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("New expense", color = YardColors.Ink, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(14.dp))
                YardUnitSelector(
                    label = "Category",
                    value = form.values.category,
                    options = listOf("Transport", "Loading", "Fuel", "Electricity", "Rent", "Repairs", "Tools", "Other"),
                    onValueChange = { selected -> form.update { it.copy(category = selected) } },
                )
                Spacer(Modifier.height(10.dp))
                YardInputField(
                    label = "Amount",
                    value = form.values.amount,
                    onValueChange = { value -> form.update { it.copy(amount = value.digitsOnly()) } },
                    keyboardType = KeyboardType.Number,
                    error = form.fieldErrors[ExpenseField.Amount],
                )
                Spacer(Modifier.height(10.dp))
                YardUnitSelector(
                    label = "Cost type",
                    value = form.values.costType,
                    options = listOf("Operating", "Production"),
                    onValueChange = { selected -> form.update { it.copy(costType = selected) } },
                )
                Spacer(Modifier.height(10.dp))
                YardUnitSelector(
                    label = "Paid from",
                    value = form.values.paidFrom,
                    options = listOf("Cash", "Bank transfer"),
                    onValueChange = { selected -> form.update { it.copy(paidFrom = selected) } },
                )
                Spacer(Modifier.height(10.dp))
                YardInputField(
                    label = "Note (optional)",
                    value = form.values.note,
                    onValueChange = { value -> form.update { it.copy(note = value) } },
                )
                Spacer(Modifier.height(12.dp))
                YardInfoBanner("Production expenses should be linked to a batch so the finished wood cost stays accurate.")
                Spacer(Modifier.height(14.dp))
                YardPrimaryButton(
                    text = if (form.isSubmitting) "Saving expense…" else "Save expense",
                    onClick = {
                        scope.launch {
                            val saved = form.submit(onSaveExpense)
                            if (saved) showSheet = false
                        }
                    },
                    enabled = !form.isSubmitting,
                )
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun ExpenseSummaryCard(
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
