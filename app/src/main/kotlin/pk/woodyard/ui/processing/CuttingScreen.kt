package pk.woodyard.ui.processing

import java.math.BigDecimal
import pk.woodyard.domain.kilogramsToMunn
import pk.woodyard.domain.mixedMunnAndKgToKilograms
import pk.woodyard.ui.components.*
import pk.woodyard.ui.forms.YardFormState
import pk.woodyard.ui.forms.decimalOnly
import pk.woodyard.ui.forms.digitsOnly
import pk.woodyard.ui.forms.yardFormSaver
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

internal data class CuttingDraft(
    val inputMunn: String = "40",
    val inputKg: String = "0",
    val planksCft: String = "220",
    val beamsCft: String = "90",
    val sawdustMunn: String = "4.5",
    val labourCost: String = "8000",
    val machineCost: String = "2500",
    val otherCost: String = "0",
    val allocationMethod: String = "By sales value",
)

private enum class CuttingField {
    Input,
    Planks,
    Beams,
    Sawdust,
    Labour,
}

private fun validateCutting(draft: CuttingDraft): Map<CuttingField, String> = buildMap {
    val input = mixedMunnAndKgToKilograms(draft.inputMunn, draft.inputKg)
    if (input == null || input.signum() <= 0) put(CuttingField.Input, "Enter a valid raw wood quantity.")
    if ((draft.planksCft.toBigDecimalOrNull() ?: BigDecimal.ZERO).signum() < 0) put(CuttingField.Planks, "Enter a valid quantity.")
    if ((draft.beamsCft.toBigDecimalOrNull() ?: BigDecimal.ZERO).signum() < 0) put(CuttingField.Beams, "Enter a valid quantity.")
    if ((draft.sawdustMunn.toBigDecimalOrNull() ?: BigDecimal.ZERO).signum() < 0) put(CuttingField.Sawdust, "Enter a valid quantity.")
    if ((draft.labourCost.toLongOrNull() ?: -1L) < 0L) put(CuttingField.Labour, "Enter a valid labour cost.")
    if ((draft.machineCost.toLongOrNull() ?: -1L) < 0L || (draft.otherCost.toLongOrNull() ?: -1L) < 0L) {
        put(CuttingField.Labour, "Enter valid processing costs.")
    }
    val hasOutput = listOf(draft.planksCft, draft.beamsCft, draft.sawdustMunn)
        .any { (it.toBigDecimalOrNull() ?: BigDecimal.ZERO).signum() > 0 }
    if (!hasOutput) put(CuttingField.Planks, "Record at least one finished category or by-product.")
}

private fun cuttingFormSaver() = yardFormSaver<CuttingDraft, CuttingField>(
    saveValues = { listOf(it.inputMunn, it.inputKg, it.planksCft, it.beamsCft, it.sawdustMunn, it.labourCost, it.machineCost, it.otherCost, it.allocationMethod) },
    restoreValues = { values ->
        CuttingDraft(
            inputMunn = values.getOrElse(0) { "40" },
            inputKg = values.getOrElse(1) { "0" },
            planksCft = values.getOrElse(2) { "220" },
            beamsCft = values.getOrElse(3) { "90" },
            sawdustMunn = values.getOrElse(4) { "4.5" },
            labourCost = values.getOrElse(5) { "8000" },
            machineCost = values.getOrElse(6) { "2500" },
            otherCost = values.getOrElse(7) { "0" },
            allocationMethod = values.getOrElse(8) { "By sales value" },
        )
    },
    validator = ::validateCutting,
)

@Composable
internal fun CuttingScreen(
    onBack: () -> Unit,
    onSave: suspend (CuttingDraft) -> Result<Unit>,
) {
    val form = rememberSaveable(saver = cuttingFormSaver()) {
        YardFormState(CuttingDraft(), ::validateCutting)
    }
    val scope = rememberCoroutineScope()
    val draft = form.values
    val inputKg = mixedMunnAndKgToKilograms(draft.inputMunn, draft.inputKg) ?: BigDecimal.ZERO
    val inputMunn = kilogramsToMunn(inputKg)
    val processingCost = (draft.labourCost.toLongOrNull() ?: 0L) +
        (draft.machineCost.toLongOrNull() ?: 0L) +
        (draft.otherCost.toLongOrNull() ?: 0L)

    YardScreen {
        YardScrollBody {
            Spacer(Modifier.height(6.dp))
            YardPageHeader("Cutting batch", onBack)
            Spacer(Modifier.height(8.dp))
            YardInfoBanner("Choose the raw stock lot first in the connected inventory. This screen uses sample values for layout preview.")
            Spacer(Modifier.height(14.dp))
            YardCard {
                Text("Raw wood consumed", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
                Text("Kikar · sample raw lot RAW-001 · available 2,400 kg", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    YardInputField(
                        label = "Munn",
                        value = draft.inputMunn,
                        onValueChange = { value -> form.update { it.copy(inputMunn = value.decimalOnly()) } },
                        modifier = Modifier.weight(1f),
                        keyboardType = KeyboardType.Decimal,
                        error = form.fieldErrors[CuttingField.Input],
                    )
                    YardInputField(
                        label = "Extra kg",
                        value = draft.inputKg,
                        onValueChange = { value -> form.update { it.copy(inputKg = value.decimalOnly()) } },
                        modifier = Modifier.weight(1f),
                        keyboardType = KeyboardType.Decimal,
                    )
                }
                Spacer(Modifier.height(8.dp))
                YardAmountRow(
                    "Total input weight",
                    "${inputKg.stripTrailingZeros().toPlainString()} kg · ${inputMunn.stripTrailingZeros().toPlainString()} Munn",
                    emphasized = true,
                )
            }
            Spacer(Modifier.height(12.dp))
            YardCard {
                Text("Finished categories", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
                Text("Record each output in its own unit.", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                YardInputField(
                    label = "Kikar planks · CFT",
                    value = draft.planksCft,
                    onValueChange = { value -> form.update { it.copy(planksCft = value.decimalOnly()) } },
                    keyboardType = KeyboardType.Decimal,
                    error = form.fieldErrors[CuttingField.Planks],
                )
                Spacer(Modifier.height(10.dp))
                YardInputField(
                    label = "Kikar beams · CFT",
                    value = draft.beamsCft,
                    onValueChange = { value -> form.update { it.copy(beamsCft = value.decimalOnly()) } },
                    keyboardType = KeyboardType.Decimal,
                    error = form.fieldErrors[CuttingField.Beams],
                )
                Spacer(Modifier.height(10.dp))
                YardInputField(
                    label = "Sawdust / Bura · Munn",
                    value = draft.sawdustMunn,
                    onValueChange = { value -> form.update { it.copy(sawdustMunn = value.decimalOnly()) } },
                    keyboardType = KeyboardType.Decimal,
                    error = form.fieldErrors[CuttingField.Sawdust],
                )
                Spacer(Modifier.height(10.dp))
                YardStatusPill("By-products are tracked as saleable stock")
            }
            Spacer(Modifier.height(12.dp))
            YardCard {
                Text("Processing costs", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                YardInputField(
                    label = "Labour cost",
                    value = draft.labourCost,
                    onValueChange = { value -> form.update { it.copy(labourCost = value.digitsOnly()) } },
                    keyboardType = KeyboardType.Number,
                    error = form.fieldErrors[CuttingField.Labour],
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    YardInputField(
                        label = "Machine / fuel",
                        value = draft.machineCost,
                        onValueChange = { value -> form.update { it.copy(machineCost = value.digitsOnly()) } },
                        modifier = Modifier.weight(1f),
                        keyboardType = KeyboardType.Number,
                    )
                    YardInputField(
                        label = "Other",
                        value = draft.otherCost,
                        onValueChange = { value -> form.update { it.copy(otherCost = value.digitsOnly()) } },
                        modifier = Modifier.weight(1f),
                        keyboardType = KeyboardType.Number,
                    )
                }
                Spacer(Modifier.height(12.dp))
                YardDivider()
                Spacer(Modifier.height(10.dp))
                YardAmountRow("Processing cost", formatRupees(processingCost), emphasized = true)
                Spacer(Modifier.height(12.dp))
                YardUnitSelector(
                    label = "Allocate batch cost",
                    value = draft.allocationMethod,
                    options = listOf("By sales value", "Manual allocation"),
                    onValueChange = { selected -> form.update { it.copy(allocationMethod = selected) } },
                )
            }
            Spacer(Modifier.height(12.dp))
            YardInfoBanner("CFT output and kg input remain separate measurements. Batch costing allocates the raw material and processing costs; it does not invent a kg-to-CFT conversion.")
            if (form.formError != null) {
                Spacer(Modifier.height(8.dp))
                Text(form.formError.orEmpty(), color = YardColors.Red, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(18.dp))
        }
        YardStickyFooter {
            YardPrimaryButton(
                text = if (form.isSubmitting) "Saving batch…" else "Save cutting batch",
                onClick = {
                    scope.launch {
                        val saved = form.submit(onSave)
                        if (saved) form.update { CuttingDraft() }
                    }
                },
                enabled = !form.isSubmitting,
                icon = Icons.Outlined.Check,
            )
        }
    }
}
