package pk.woodyard.ui.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import java.math.RoundingMode
import pk.woodyard.domain.calculations.RoundLogSize
import pk.woodyard.domain.calculations.SawnWoodSize
import pk.woodyard.domain.calculations.WoodWeight
import pk.woodyard.domain.calculations.calculateNetWeightKg
import pk.woodyard.domain.calculations.calculatePiecesCft
import pk.woodyard.domain.calculations.calculateRoundLogCft
import pk.woodyard.domain.calculations.calculateSawnCft
import pk.woodyard.domain.calculations.kilogramsToMunn
import pk.woodyard.domain.formatting.YardFormatters
import pk.woodyard.ui.components.YardBottomActionBar
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardInputField
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardScrollablePage
import pk.woodyard.ui.components.YardSegmentedControl
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardTypeScale
import pk.woodyard.ui.components.YardDivider
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing

private enum class MeasureMode(val label: String) {
    SAWN("Sawn"),
    ROUND_LOG("Round log"),
    WEIGHT("Weight"),
    PIECES("Pieces"),
}

data class SawnSizeInput(
    val lengthFeet: String = "",
    val widthInches: String = "",
    val thicknessInches: String = "",
    val pieces: String = "",
)

@Composable
fun CalculateWoodScreen(
    onBack: () -> Unit,
    onUseInBill: (BigDecimal) -> Unit,
    onUseWeightInBill: (Double) -> Unit,
    initialSawnSizes: List<SawnSizeInput> = listOf(SawnSizeInput()),
) {
    var selectedModeIndex by rememberSaveable { mutableIntStateOf(0) }
    val mode = MeasureMode.entries[selectedModeIndex]
    val sizeCount = rememberSaveable { mutableIntStateOf(initialSawnSizes.size.coerceAtLeast(1)) }
    val sizeResults = remember { mutableStateListOf<Double>().apply {
        repeat(initialSawnSizes.size.coerceAtLeast(1)) { add(0.0) }
    } }
    val sizePieceCounts = remember { mutableStateListOf<Int>().apply {
        repeat(initialSawnSizes.size.coerceAtLeast(1)) { add(0) }
    } }

    val roundLength = rememberTextFieldState()
    val roundGirth = rememberTextFieldState()
    val roundPieces = rememberTextFieldState()
    val loadedKg = rememberTextFieldState()
    val emptyKg = rememberTextFieldState()
    val deductionKg = rememberTextFieldState()
    val cftPerPiece = rememberTextFieldState()
    val piecesCount = rememberTextFieldState()

    val sawnTotal = sizeResults.sum()
    val roundTotal = calculateRoundLogCft(
        RoundLogSize(
            lengthFeet = roundLength.number(),
            girthInches = roundGirth.number(),
            pieces = roundPieces.text.toString().toIntOrNull() ?: 0,
        ),
    )
    val netKg = calculateNetWeightKg(
        WoodWeight(
            loadedKg = loadedKg.number(),
            emptyKg = emptyKg.number(),
            deductionKg = deductionKg.number(),
        ),
    )
    val piecesTotal = calculatePiecesCft(
        cftPerPiece.number(),
        piecesCount.text.toString().toIntOrNull() ?: 0,
    )
    val totalCft = when (mode) {
        MeasureMode.SAWN -> sawnTotal
        MeasureMode.ROUND_LOG -> roundTotal
        MeasureMode.WEIGHT -> 0.0
        MeasureMode.PIECES -> piecesTotal
    }
    val totalPieces = when (mode) {
        MeasureMode.SAWN -> sizePieceCounts.sum()
        MeasureMode.ROUND_LOG -> roundPieces.text.toString().toIntOrNull() ?: 0
        MeasureMode.WEIGHT -> 0
        MeasureMode.PIECES -> piecesCount.text.toString().toIntOrNull() ?: 0
    }
    val canUseInBill = totalCft > 0.0

    YardScrollablePage(
        bottomContent = {
            YardBottomActionBar {
                if (mode == MeasureMode.WEIGHT) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Net weight", style = YardTypeScale.smallMedium, color = YardColors.Muted)
                            Text(
                                YardFormatters.kilograms(netKg.toLong()),
                                style = YardTypeScale.headingBold,
                                color = YardColors.Ink,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Munn", style = YardTypeScale.smallMedium, color = YardColors.Muted)
                            Text(
                                String.format(java.util.Locale.US, "%.2f munn", kilogramsToMunn(netKg)),
                                style = YardTypeScale.headingBold,
                                color = YardColors.Ink,
                            )
                        }
                    }
                    YardPrimaryButton(
                        text = "Use weight in bill",
                        onClick = { onUseWeightInBill(netKg) },
                        enabled = netKg > 0.0,
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "$totalPieces pieces",
                            style = YardTypeScale.bodySemibold,
                            color = YardColors.Muted,
                        )
                        Text(
                            YardFormatters.cubicFeet(totalCft.toBigDecimal().setScale(2, RoundingMode.HALF_UP)),
                            style = YardTypeScale.display,
                            color = YardColors.Ink,
                        )
                    }
                    YardPrimaryButton(
                        text = "Use in bill",
                        onClick = {
                            onUseInBill(totalCft.toBigDecimal().setScale(2, RoundingMode.HALF_UP))
                        },
                        enabled = canUseInBill,
                        leadingIcon = pk.woodyard.ui.icons.YardIcon.CHECK,
                    )
                }
            }
        },
    ) {
        pk.woodyard.ui.components.YardBackHeader(
            title = "Calculate wood",
            onBack = onBack,
        )
        YardSegmentedControl(
            options = MeasureMode.entries.map(MeasureMode::label),
            selectedIndex = selectedModeIndex,
            onSelectedIndexChange = { selectedModeIndex = it },
        )

        when (mode) {
            MeasureMode.SAWN -> {
                repeat(sizeCount.intValue) { index ->
                    val initial = initialSawnSizes.getOrNull(index) ?: SawnSizeInput()
                    SawnSizeEditor(
                        index = index,
                        initial = initial,
                        onResult = { result, pieceCount ->
                            while (sizeResults.size <= index) {
                                sizeResults.add(0.0)
                                sizePieceCounts.add(0)
                            }
                            sizeResults[index] = result
                            sizePieceCounts[index] = pieceCount
                        },
                    )
                }
                YardSecondaryButton(
                    text = "Add another size",
                    onClick = {
                        sizeCount.intValue += 1
                        sizeResults.add(0f)
                        sizePieceCounts.add(0)
                    },
                    leadingIcon = pk.woodyard.ui.icons.YardIcon.PLUS,
                )
                Text(
                    "Length × width × thickness × pieces ÷ 144",
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                )
            }

            MeasureMode.ROUND_LOG -> {
                YardCard {
                    Text("Round log", style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                    Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                        YardInputField(
                            label = "Length ft",
                            state = roundLength,
                            compact = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                        YardInputField(
                            label = "Girth in",
                            state = roundGirth,
                            compact = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                        )
                        YardInputField(
                            label = "Logs",
                            state = roundPieces,
                            compact = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Text(
                        "Hoppus formula: girth² × length × logs ÷ 2304",
                        style = YardTypeScale.small,
                        color = YardColors.Muted,
                    )
                }
            }

            MeasureMode.WEIGHT -> {
                YardCard {
                    Text("Weight measurement", style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                    YardInputField(
                        label = "Loaded weight (kg)",
                        state = loadedKg,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                    YardInputField(
                        label = "Vehicle / empty weight (kg)",
                        state = emptyKg,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                    YardInputField(
                        label = "Deduction (kg)",
                        state = deductionKg,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                    YardDivider()
                    Text(
                        "Net weight = loaded − empty − deduction · 1 munn = 40 kg",
                        style = YardTypeScale.small,
                        color = YardColors.Muted,
                    )
                }
            }

            MeasureMode.PIECES -> {
                YardCard {
                    Text("Piece quantity", style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                    YardInputField(
                        label = "CFT per piece",
                        state = cftPerPiece,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                    YardInputField(
                        label = "Number of pieces",
                        state = piecesCount,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    Text(
                        "CFT per piece × number of pieces",
                        style = YardTypeScale.small,
                        color = YardColors.Muted,
                    )
                }
            }
        }
    }
}

@Composable
private fun SawnSizeEditor(
    index: Int,
    initial: SawnSizeInput,
    onResult: (Double, Int) -> Unit,
) {
    val length = rememberTextFieldState(initialText = initial.lengthFeet)
    val width = rememberTextFieldState(initialText = initial.widthInches)
    val thickness = rememberTextFieldState(initialText = initial.thicknessInches)
    val pieces = rememberTextFieldState(initialText = initial.pieces)
    val cft = calculateSawnCft(
        SawnWoodSize(
            lengthFeet = length.number(),
            widthInches = width.number(),
            thicknessInches = thickness.number(),
            pieces = pieces.text.toString().toIntOrNull() ?: 0,
        ),
    )
    val pieceCount = pieces.text.toString().toIntOrNull() ?: 0
    LaunchedEffect(length.text, width.text, thickness.text, pieces.text) {
        onResult(cft, pieceCount)
    }

    YardCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Size " + (index + 1), style = YardTypeScale.bodySemibold, color = YardColors.Ink)
            Text(
                if (cft > 0.0) YardFormatters.cubicFeet(cft.toBigDecimal().setScale(2, RoundingMode.HALF_UP)) else "—",
                style = YardTypeScale.bodySemibold,
                color = YardColors.Primary,
            )
        }
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth < 340.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                    YardInputField(
                        label = "Length ft",
                        state = length,
                        compact = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    YardInputField(
                        label = "Width in",
                        state = width,
                        compact = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                    YardInputField(
                        label = "Thick in",
                        state = thickness,
                        compact = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    YardInputField(
                        label = "Pieces",
                        state = pieces,
                        compact = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                    YardInputField(
                        label = "Length ft",
                        state = length,
                        compact = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    YardInputField(
                        label = "Width in",
                        state = width,
                        compact = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    YardInputField(
                        label = "Thick in",
                        state = thickness,
                        compact = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f),
                    )
                    YardInputField(
                        label = "Pieces",
                        state = pieces,
                        compact = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

private fun TextFieldState.number(): Double =
    text.toString().toDoubleOrNull() ?: 0.0

@Preview(name = "Small phone 320dp", showBackground = true, widthDp = 320, heightDp = 720)
@Preview(name = "Large text 360dp", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f)
@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalculateWoodScreenPreview() {
    CalculateWoodScreen(
        onBack = {},
        onUseInBill = {},
        onUseWeightInBill = {},
        initialSawnSizes = listOf(
            SawnSizeInput("8", "6", "2", "10"),
            SawnSizeInput("10", "8", "1.5", "12"),
            SawnSizeInput("6", "4", "3", "8"),
        ),
    )
}
