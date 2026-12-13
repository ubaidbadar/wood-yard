package pk.woodyard.ui.woodin

import java.math.BigDecimal
import pk.woodyard.domain.WeightRateBasis
import pk.woodyard.domain.calculateWoodInTotals
import pk.woodyard.domain.formatCft
import pk.woodyard.domain.kilogramsToMunn
import pk.woodyard.ui.forms.digitsOnly
import pk.woodyard.ui.forms.decimalOnly
import pk.woodyard.ui.components.*
import pk.woodyard.ui.forms.YardFormState
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSizes
import pk.woodyard.ui.theme.YardSpacing
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
internal fun WoodInScreen(
    onBack: () -> Unit,
    onHistory: () -> Unit,
    onPhoto: () -> Unit,
    onChangeSupplier: () -> Unit,
    onSave: suspend (WoodInFormValues) -> Result<Unit>,
) {
    val form = rememberSaveable(saver = woodInFormSaver()) {
        YardFormState(WoodInFormValues(), ::validateWoodIn)
    }
    val scope = rememberCoroutineScope()
    var showMeasureSheet by rememberSaveable { mutableStateOf(false) }
    val values = form.values
    val purchaseMode = runCatching { WoodInPurchaseMode.valueOf(values.purchaseMode) }
        .getOrDefault(WoodInPurchaseMode.Weight)
    val quantityMode = runCatching { WoodInQuantityMode.valueOf(values.quantityMode) }
        .getOrDefault(WoodInQuantityMode.Mixed)
    val rateBasis = runCatching { WeightRateBasis.valueOf(values.rateBasis) }
        .getOrDefault(WeightRateBasis.PerMunn)
    val weightTotals = woodInWeightTotals(values)
    val logTotals = calculateWoodInTotals(
        volumeCft = woodInVolume(values),
        buyingRatePerCft = values.buyingRate.toLongOrNull() ?: 0L,
        transportAndLoading = values.transportAndLoading.toLongOrNull() ?: 0L,
        supplierAdvance = values.supplierAdvance.toLongOrNull() ?: 0L,
        paidNow = values.paidNow.toLongOrNull() ?: 0L,
    )
    val woodAmount = if (purchaseMode == WoodInPurchaseMode.Weight) weightTotals?.woodAmount ?: 0L else logTotals.woodAmount
    val advanceApplied = if (purchaseMode == WoodInPurchaseMode.Weight) weightTotals?.advanceApplied ?: 0L else logTotals.advanceAdjusted
    val supplierBalance = if (purchaseMode == WoodInPurchaseMode.Weight) weightTotals?.supplierBalance ?: 0L else logTotals.supplierBalance
    val quantitySummary = if (purchaseMode == WoodInPurchaseMode.Weight) {
        val kg = weightTotals?.quantityKg ?: BigDecimal.ZERO
        "${kg.stripTrailingZeros().toPlainString()} kg · ${weightTotals?.quantityMunn?.stripTrailingZeros()?.toPlainString() ?: "0"} Munn"
    } else {
        "${formatCft(woodInVolume(values))} CFT"
    }

    YardScreen {
        YardScrollBody {
            Spacer(Modifier.height(6.dp))
            YardPageHeader(
                title = "Wood purchase",
                onBack = onBack,
                trailing = {
                    TextButton(onClick = onHistory) {
                        Text("History", color = YardColors.Primary, style = MaterialTheme.typography.titleMedium)
                    }
                },
            )
            Spacer(Modifier.height(12.dp))
            SupplierCard(
                advance = values.supplierAdvance,
                onChangeSupplier = onChangeSupplier,
            )
            Spacer(Modifier.height(12.dp))
            YardUnitSelector(
                label = "Wood type",
                value = values.woodType,
                options = listOf("Kikar", "Sheesham", "Deodar", "Pine", "Other"),
                onValueChange = { selected -> form.update { it.copy(woodType = selected) } },
            )
            Spacer(Modifier.height(14.dp))
            Text("How are you measuring this purchase?", color = YardColors.Muted, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(7.dp))
            YardSegmentedControl(
                options = WoodInPurchaseMode.entries.map { it.label },
                selected = purchaseMode.label,
                onSelect = { selected ->
                    val mode = WoodInPurchaseMode.entries.first { it.label == selected }
                    form.update { it.copy(purchaseMode = mode.name) }
                },
            )
            Spacer(Modifier.height(14.dp))

            if (purchaseMode == WoodInPurchaseMode.Weight) {
                WeightQuantityCard(
                    values = values,
                    quantityMode = quantityMode,
                    onChange = form::update,
                    errors = form.fieldErrors,
                )
                Spacer(Modifier.height(12.dp))
                YardUnitSelector(
                    label = "Rate basis",
                    value = rateBasis.label,
                    options = WeightRateBasis.entries.map { it.label },
                    onValueChange = { label ->
                        val basis = WeightRateBasis.entries.first { it.label == label }
                        form.update { it.copy(rateBasis = basis.name) }
                    },
                )
            } else {
                LogMeasurementCard(
                    values = values,
                    volumeCft = woodInVolume(values),
                    onMeasure = { showMeasureSheet = true },
                )
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                YardInputField(
                    label = if (purchaseMode == WoodInPurchaseMode.Weight) "Buying rate · ${rateBasis.label}" else "Buying rate per CFT",
                    value = values.buyingRate,
                    onValueChange = { form.update { current -> current.copy(buyingRate = it.digitsOnly().take(10)) } },
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    textStyle = MaterialTheme.typography.titleLarge,
                    error = form.fieldErrors[WoodInField.BuyingRate],
                )
                YardInputField(
                    label = "Transport and loading",
                    value = values.transportAndLoading,
                    onValueChange = { form.update { current -> current.copy(transportAndLoading = it.digitsOnly().take(12)) } },
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    textStyle = MaterialTheme.typography.titleLarge,
                    error = form.fieldErrors[WoodInField.TransportAndLoading],
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                YardInputField(
                    label = "Vehicle number",
                    value = values.vehicleNumber,
                    onValueChange = { form.update { current -> current.copy(vehicleNumber = it.uppercase().take(16)) } },
                    modifier = Modifier.weight(1f),
                    textStyle = MaterialTheme.typography.titleLarge,
                )
                YardDashedPhotoPicker(
                    label = "Photo of load",
                    onClick = onPhoto,
                    modifier = Modifier.weight(1f).align(Alignment.Bottom),
                )
            }
            Spacer(Modifier.height(14.dp))
            YardCard {
                Text("Supplier settlement", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(10.dp))
                YardAmountRow(
                    label = "Wood · $quantitySummary",
                    amount = formatRupees(woodAmount),
                )
                Spacer(Modifier.height(10.dp))
                YardInputField(
                    label = "Supplier advance available",
                    value = values.supplierAdvance,
                    onValueChange = { form.update { current -> current.copy(supplierAdvance = it.digitsOnly().take(12)) } },
                    keyboardType = KeyboardType.Number,
                    error = form.fieldErrors[WoodInField.SupplierAdvance],
                )
                Spacer(Modifier.height(8.dp))
                YardAmountRow("Advance applied", "– ${formatRupees(advanceApplied)}")
                if ((weightTotals?.advanceRemaining ?: 0L) > 0L) {
                    Spacer(Modifier.height(6.dp))
                    YardAmountRow("Advance remaining", formatRupees(weightTotals?.advanceRemaining ?: 0L), color = YardColors.Primary)
                }
                Spacer(Modifier.height(10.dp))
                YardInputField(
                    label = "Paid now to supplier",
                    value = values.paidNow,
                    onValueChange = { form.update { current -> current.copy(paidNow = it.digitsOnly().take(12)) } },
                    keyboardType = KeyboardType.Number,
                    textAlign = TextAlign.End,
                    textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    error = form.fieldErrors[WoodInField.PaidNow],
                )
                Spacer(Modifier.height(12.dp))
                YardDivider()
                Spacer(Modifier.height(12.dp))
                YardAmountRow(
                    label = "Outstanding supplier balance",
                    amount = formatRupees(supplierBalance),
                    emphasized = true,
                    color = YardColors.Brown,
                )
            }
            Spacer(Modifier.height(12.dp))
            YardInfoBanner(
                text = if (purchaseMode == WoodInPurchaseMode.Weight) {
                    "Landed cost: ${formatRupees(weightTotals?.landedCost ?: 0L)} · ${formatRupees(weightTotals?.landedRatePerMunn ?: 0L)} per Munn"
                } else {
                    "Landed cost: ${formatRupees(logTotals.landedCostPerCft)} per CFT"
                },
            )
            if (form.formError != null) {
                Spacer(Modifier.height(8.dp))
                Text(form.formError.orEmpty(), color = YardColors.Red, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(20.dp))
        }
        YardStickyFooter {
            YardPrimaryButton(
                text = if (form.isSubmitting) "Saving purchase…" else "Save purchase",
                onClick = {
                    scope.launch {
                        val saved = form.submit(onSave)
                        if (saved) form.update { WoodInFormValues() }
                    }
                },
                enabled = !form.isSubmitting,
                icon = Icons.Outlined.Check,
            )
        }
    }

    if (showMeasureSheet && purchaseMode == WoodInPurchaseMode.Logs) {
        MeasurementSheet(
            values = values,
            errors = form.fieldErrors,
            onChange = form::update,
            onDismiss = { showMeasureSheet = false },
        )
    }
}

@Composable
private fun WeightQuantityCard(
    values: WoodInFormValues,
    quantityMode: WoodInQuantityMode,
    onChange: ((WoodInFormValues) -> WoodInFormValues) -> Unit,
    errors: Map<WoodInField, String>,
) {
    YardCard {
        Text("Purchase quantity", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(10.dp))
        YardSegmentedControl(
            options = WoodInQuantityMode.entries.map { it.label },
            selected = quantityMode.label,
            onSelect = { label ->
                val mode = WoodInQuantityMode.entries.first { it.label == label }
                onChange { it.copy(quantityMode = mode.name) }
            },
        )
        Spacer(Modifier.height(12.dp))
        when (quantityMode) {
            WoodInQuantityMode.Mixed -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                YardInputField(
                    label = "Munn",
                    value = values.munn,
                    onValueChange = { onChange { current -> current.copy(munn = it.decimalOnly().take(10)) } },
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Decimal,
                    textStyle = MaterialTheme.typography.titleLarge,
                    error = errors[WoodInField.Munn],
                )
                YardInputField(
                    label = "Extra kg",
                    value = values.extraKg,
                    onValueChange = { onChange { current -> current.copy(extraKg = it.decimalOnly().take(10)) } },
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Decimal,
                    textStyle = MaterialTheme.typography.titleLarge,
                    error = errors[WoodInField.ExtraKg],
                )
            }
            WoodInQuantityMode.Munn -> YardInputField(
                label = "Quantity in Munn",
                value = values.munn,
                onValueChange = { onChange { current -> current.copy(munn = it.decimalOnly().take(10)) } },
                keyboardType = KeyboardType.Decimal,
                textStyle = MaterialTheme.typography.titleLarge,
                error = errors[WoodInField.Munn],
            )
            WoodInQuantityMode.Kilograms -> YardInputField(
                label = "Quantity in kg",
                value = values.kilograms,
                onValueChange = { onChange { current -> current.copy(kilograms = it.decimalOnly().take(12)) } },
                keyboardType = KeyboardType.Decimal,
                textStyle = MaterialTheme.typography.titleLarge,
                error = errors[WoodInField.Kilograms],
            )
        }
        Spacer(Modifier.height(10.dp))
        val quantityKg = woodInQuantityKg(values)
        val quantityMunn = quantityKg?.let(::kilogramsToMunn)
        YardInfoBanner(
            text = if (quantityKg != null) {
                "${quantityKg.stripTrailingZeros().toPlainString()} kg · ${quantityMunn?.stripTrailingZeros()?.toPlainString() ?: "0"} Munn"
            } else {
                "Enter the purchase quantity to see its converted weight."
            },
        )
    }
}

@Composable
private fun SupplierCard(
    advance: String,
    onChangeSupplier: () -> Unit,
) {
    YardPartyCard(
        title = "Rashid Timber",
        subtitle = "Supplier · advance balance ${formatRupees(advance.toLongOrNull() ?: 0L)}",
        leading = {
            YardIconTile(Icons.Outlined.Store, YardColors.Brown, YardColors.Peach, size = 48.dp, iconSize = YardSizes.Icon)
        },
        trailing = {
            TextButton(onClick = onChangeSupplier) {
                Text("Change", color = YardColors.Primary)
            }
        },
    )
}

@Composable
private fun LogMeasurementCard(
    values: WoodInFormValues,
    volumeCft: Double,
    onMeasure: () -> Unit,
) {
    YardCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            YardWoodArtwork(
                YardWoodType.fromName(values.woodType),
                modifier = Modifier.size(84.dp),
                cornerRadius = 18.dp,
            )
            Column(Modifier.weight(1f)) {
                Text("${values.woodType} logs", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${values.logCount} logs · ${values.lengthFeet} ft · girth ${values.girthInches} in",
                    color = YardColors.Muted,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${formatCft(volumeCft)} CFT",
                    color = YardColors.Ink,
                    style = MaterialTheme.typography.headlineSmall,
                )
                TextButton(onClick = onMeasure) {
                    Text("Measure", color = YardColors.Primary, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun MeasurementSheet(
    values: WoodInFormValues,
    errors: Map<WoodInField, String>,
    onChange: ((WoodInFormValues) -> WoodInFormValues) -> Unit,
    onDismiss: () -> Unit,
) {
    YardModalBottomSheet(onDismiss = onDismiss) {
        Column(Modifier.fillMaxWidth().padding(horizontal = YardSpacing.Screen)) {
            Text("Measure Kikar logs", color = YardColors.Ink, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                YardInputField(
                    label = "Number of logs",
                    value = values.logCount,
                    onValueChange = { onChange { current -> current.copy(logCount = it.digitsOnly()) } },
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    error = errors[WoodInField.LogCount],
                )
                YardInputField(
                    label = "Length (ft)",
                    value = values.lengthFeet,
                    onValueChange = { onChange { current -> current.copy(lengthFeet = it.decimalOnly()) } },
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Decimal,
                    error = errors[WoodInField.LengthFeet],
                )
                YardInputField(
                    label = "Girth (in)",
                    value = values.girthInches,
                    onValueChange = { onChange { current -> current.copy(girthInches = it.decimalOnly()) } },
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Decimal,
                    error = errors[WoodInField.GirthInches],
                )
            }
            Spacer(Modifier.height(16.dp))
            YardPrimaryButton("Apply measurement", onClick = onDismiss)
            Spacer(Modifier.height(16.dp))
        }
    }
}
