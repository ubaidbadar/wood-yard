package pk.woodyard.ui.woodin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import pk.woodyard.domain.calculateWoodInTotals
import pk.woodyard.ui.components.YardAmountRow
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardDashedPhotoPicker
import pk.woodyard.ui.components.YardInfoBanner
import pk.woodyard.ui.components.YardInputField
import pk.woodyard.ui.components.YardModalBottomSheet
import pk.woodyard.ui.components.YardPageHeader
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardStickyFooter
import pk.woodyard.ui.components.YardWoodArtwork
import pk.woodyard.ui.components.YardWoodType
import pk.woodyard.ui.components.formatAmount
import pk.woodyard.ui.components.formatRupees
import pk.woodyard.ui.forms.YardFormState
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing

@Composable
internal fun WoodInScreen(
    onBack: () -> Unit,
    onHistory: () -> Unit,
    onPhoto: () -> Unit,
    onSave: suspend (WoodInFormValues) -> Result<Unit>,
) {
    val form = rememberSaveable(saver = woodInFormSaver()) {
        YardFormState(WoodInFormValues(), ::validateWoodIn)
    }
    val scope = rememberCoroutineScope()
    var showMeasureSheet by rememberSaveable { mutableStateOf(false) }
    val values = form.values
    val volume = woodInVolume(values)
    val totals = calculateWoodInTotals(
        volumeCft = volume,
        buyingRatePerCft = values.buyingRate.toLongOrNull() ?: 0L,
        transportAndLoading = values.transportAndLoading.toLongOrNull() ?: 0L,
        supplierAdvance = values.supplierAdvance.toLongOrNull() ?: 0L,
        paidNow = values.paidNow.toLongOrNull() ?: 0L,
    )

    Column(
        modifier = Modifier.fillMaxSize().background(YardColors.Background),
    ) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = YardSpacing.Screen),
        ) {
            Spacer(Modifier.height(6.dp))
            YardPageHeader(
                title = "Wood in",
                onBack = onBack,
                trailing = {
                    TextButton(onClick = onHistory) {
                        Text("History", color = YardColors.Primary, style = MaterialTheme.typography.titleMedium)
                    }
                },
            )
            Spacer(Modifier.height(14.dp))
            SupplierCard(advance = values.supplierAdvance)
            Spacer(Modifier.height(12.dp))
            LogMeasurementCard(
                values = values,
                volumeCft = volume,
                onMeasure = { showMeasureSheet = true },
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                YardInputField(
                    label = "Buying rate per CFT",
                    value = values.buyingRate,
                    onValueChange = { form.update { current -> current.copy(buyingRate = it.digitsOnly()) } },
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    textStyle = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                    error = form.fieldErrors[WoodInField.BuyingRate],
                )
                YardInputField(
                    label = "Transport and loading",
                    value = values.transportAndLoading,
                    onValueChange = { form.update { current -> current.copy(transportAndLoading = it.digitsOnly()) } },
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    textStyle = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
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
                    textStyle = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp, fontWeight = FontWeight.Bold),
                )
                YardDashedPhotoPicker(
                    label = "Photo of load",
                    onClick = onPhoto,
                    modifier = Modifier.weight(1f).align(Alignment.Bottom),
                )
            }
            Spacer(Modifier.height(14.dp))
            YardCard(padding = 18.dp) {
                YardAmountRow(
                    "Wood · ${formatAmount(volume.toLong())} × ${formatAmount(values.buyingRate.toLongOrNull() ?: 0L)}",
                    formatRupees(totals.woodAmount),
                )
                Spacer(Modifier.height(10.dp))
                YardAmountRow("Advance adjusted", "– ${formatRupees(totals.advanceAdjusted)}")
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Paid now to supplier",
                        modifier = Modifier.weight(1f),
                        color = YardColors.Ink,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    YardInputField(
                        value = values.paidNow,
                        onValueChange = { form.update { current -> current.copy(paidNow = it.digitsOnly()) } },
                        modifier = Modifier.width(154.dp),
                        keyboardType = KeyboardType.Number,
                        textAlign = TextAlign.End,
                        textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        minHeight = 50.dp,
                        error = form.fieldErrors[WoodInField.PaidNow],
                    )
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(YardColors.Divider))
                Spacer(Modifier.height(12.dp))
                YardAmountRow(
                    label = "You still owe",
                    amount = formatRupees(totals.supplierBalance),
                    emphasized = true,
                    color = YardColors.Brown,
                )
            }
            Spacer(Modifier.height(12.dp))
            YardInfoBanner(
                text = "Real cost with transport: ${formatRupees(totals.landedCostPerCft)} per CFT",
            )
            if (form.formError != null) {
                Spacer(Modifier.height(8.dp))
                Text(form.formError.orEmpty(), color = YardColors.Red, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(20.dp))
        }
        YardStickyFooter {
            YardPrimaryButton(
                text = if (form.isSubmitting) "Adding to stock…" else "Save and add to stock",
                onClick = { scope.launch { form.submit(onSave) } },
                enabled = !form.isSubmitting,
                icon = Icons.Outlined.Check,
            )
        }
    }

    if (showMeasureSheet) {
        MeasurementSheet(
            values = values,
            errors = form.fieldErrors,
            onChange = form::update,
            onDismiss = { showMeasureSheet = false },
        )
    }
}

@Composable
private fun SupplierCard(advance: String) {
    YardCard(padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
                modifier = Modifier.size(68.dp),
                color = YardColors.Peach,
                shape = YardShapes.IconTile,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Store, contentDescription = null, tint = YardColors.Brown, modifier = Modifier.size(31.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text("Rashid Timber", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
                Text(
                    "Supplier · you gave ${formatRupees(advance.toLongOrNull() ?: 0L)} advance",
                    color = YardColors.Muted,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
private fun LogMeasurementCard(
    values: WoodInFormValues,
    volumeCft: Double,
    onMeasure: () -> Unit,
) {
    YardCard(padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            YardWoodArtwork(
                YardWoodType.Kikar,
                modifier = Modifier.size(84.dp),
                cornerRadius = 18.dp,
            )
            Column(Modifier.weight(1f)) {
                Text("Kikar logs", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${values.logCount} logs · ${values.lengthFeet} ft · girth ${values.girthInches} in",
                    color = YardColors.Muted,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${formatAmount(volumeCft.toLong())} CFT",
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
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = YardSpacing.Screen),
        ) {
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

private fun String.digitsOnly(): String = filter(Char::isDigit)
private fun String.decimalOnly(): String {
    val filtered = filter { it.isDigit() || it == '.' }
    val firstDot = filtered.indexOf('.')
    return if (firstDot < 0) filtered else filtered.take(firstDot + 1) + filtered.drop(firstDot + 1).replace(".", "")
}
