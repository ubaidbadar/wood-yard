package pk.woodyard.ui.labour

import pk.woodyard.ui.components.*
import pk.woodyard.ui.forms.YardFormState
import pk.woodyard.ui.forms.digitsOnly
import pk.woodyard.ui.forms.yardFormSaver
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private data class LabourWorkerPreview(
    val id: String,
    val name: String,
    val method: String,
    val earned: Long,
    val paid: Long,
    val balance: Long,
)

private val workers = listOf(
    LabourWorkerPreview("worker-1", "Akram", "Cutting · per batch", 28_000, 20_000, 8_000),
    LabourWorkerPreview("worker-2", "Nadeem", "Saw operator · daily", 18_000, 15_000, 3_000),
    LabourWorkerPreview("worker-3", "Shahid", "Loading · per load", 12_000, 12_000, 0),
)

internal data class LabourPaymentDraft(
    val amount: String = "8000",
    val method: String = "Cash",
    val note: String = "Cutting work",
    val autoSendReceipt: Boolean = true,
)

private enum class LabourPaymentField { Amount }

private fun validateLabourPayment(draft: LabourPaymentDraft): Map<LabourPaymentField, String> =
    if ((draft.amount.toLongOrNull() ?: 0L) <= 0L) {
        mapOf(LabourPaymentField.Amount to "Enter a payment amount.")
    } else {
        emptyMap()
    }

private fun labourPaymentSaver() = yardFormSaver<LabourPaymentDraft, LabourPaymentField>(
    saveValues = { listOf(it.amount, it.method, it.note, it.autoSendReceipt.toString()) },
    restoreValues = { values ->
        LabourPaymentDraft(
            amount = values.getOrElse(0) { "8000" },
            method = values.getOrElse(1) { "Cash" },
            note = values.getOrElse(2) { "" },
            autoSendReceipt = values.getOrElse(3) { "true" }.toBoolean(),
        )
    },
    validator = ::validateLabourPayment,
)

@Composable
internal fun LabourScreen(
    onBack: () -> Unit,
    onSavePayment: suspend (String, LabourPaymentDraft) -> Result<Unit>,
) {
    var selectedWorkerId by rememberSaveable { mutableStateOf<String?>(null) }
    val form = rememberSaveable(selectedWorkerId, saver = labourPaymentSaver()) {
        YardFormState(LabourPaymentDraft(), ::validateLabourPayment)
    }
    val scope = rememberCoroutineScope()
    val selectedWorker = workers.firstOrNull { it.id == selectedWorkerId }

    YardScreen {
        YardScrollBody {
            Spacer(Modifier.height(6.dp))
            YardPageHeader("Labour", onBack)
            Text("Workers, wages, advances and payment receipts", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LabourSummaryCard("Outstanding", "Rs 11,000", YardColors.Peach, YardColors.Brown, Modifier.weight(1f))
                LabourSummaryCard("Paid this month", "Rs 47,000", YardColors.Mint, YardColors.Primary, Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
            YardCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    YardIconTile(Icons.Outlined.Groups, YardColors.Primary, YardColors.PrimarySoft)
                    Column(Modifier.weight(1f)) {
                        Text("Wage methods", color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
                        Text("Daily, per piece, per CFT, per Munn or per cutting batch.", color = YardColors.Muted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            workers.forEach { worker ->
                YardCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        YardIconTile(Icons.Outlined.Groups, YardColors.Blue, YardColors.BlueSoft, size = 48.dp)
                        Column(Modifier.weight(1f)) {
                            Text(worker.name, color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
                            Text(worker.method, color = YardColors.Muted, style = MaterialTheme.typography.bodySmall)
                            Text("Earned Rs ${worker.earned} · Paid Rs ${worker.paid}", color = YardColors.Muted, style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(formatRupees(worker.balance), color = YardColors.Ink, style = MaterialTheme.typography.titleMedium)
                            YardStatusPill(
                                if (worker.balance > 0) "Due" else "Settled",
                                if (worker.balance > 0) YardStatusTone.Warning else YardStatusTone.Positive,
                            )
                            if (worker.balance > 0) {
                                TextButton(onClick = { selectedWorkerId = worker.id }) { Text("Pay") }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(9.dp))
            }
            YardInfoBanner("Every worker payment should create a separate receipt and update the worker ledger. It must not be treated as an unlinked cash expense.")
            Spacer(Modifier.height(18.dp))
        }
    }

    if (selectedWorker != null) {
        YardModalBottomSheet(onDismiss = { selectedWorkerId = null }) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("Pay ${selectedWorker.name}", color = YardColors.Ink, style = MaterialTheme.typography.headlineSmall)
                Text("Outstanding: ${formatRupees(selectedWorker.balance)}", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(14.dp))
                YardInputField(
                    label = "Payment amount",
                    value = form.values.amount,
                    onValueChange = { value -> form.update { it.copy(amount = value.digitsOnly()) } },
                    keyboardType = KeyboardType.Number,
                    error = form.fieldErrors[LabourPaymentField.Amount],
                )
                Spacer(Modifier.height(10.dp))
                YardUnitSelector(
                    label = "Paid from",
                    value = form.values.method,
                    options = listOf("Cash", "Bank transfer"),
                    onValueChange = { selected -> form.update { it.copy(method = selected) } },
                )
                Spacer(Modifier.height(10.dp))
                YardInputField(
                    label = "Note",
                    value = form.values.note,
                    onValueChange = { value -> form.update { it.copy(note = value) } },
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Send receipt automatically", color = YardColors.Ink, style = MaterialTheme.typography.titleSmall)
                        Text("After the payment is confirmed", color = YardColors.Muted, style = MaterialTheme.typography.bodySmall)
                    }
                    Switch(
                        checked = form.values.autoSendReceipt,
                        onCheckedChange = { checked -> form.update { it.copy(autoSendReceipt = checked) } },
                    )
                }
                Spacer(Modifier.height(14.dp))
                YardPrimaryButton(
                    text = if (form.isSubmitting) "Recording payment…" else "Record payment",
                    onClick = {
                        scope.launch {
                            val saved = form.submit { draft -> onSavePayment(selectedWorker.id, draft) }
                            if (saved) selectedWorkerId = null
                        }
                    },
                    enabled = !form.isSubmitting,
                    icon = Icons.Outlined.Payments,
                )
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun LabourSummaryCard(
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
