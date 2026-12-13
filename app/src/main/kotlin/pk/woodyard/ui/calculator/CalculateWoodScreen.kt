package pk.woodyard.ui.calculator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pk.woodyard.domain.SawnSizeInput
import pk.woodyard.domain.formatCft
import pk.woodyard.domain.totalSawnPieces
import pk.woodyard.domain.totalSawnVolumeCft
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardIconTile
import pk.woodyard.ui.components.YardNumberField
import pk.woodyard.ui.components.YardPageHeader
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.theme.YardColors

private val initialSizes = listOf(
    SawnSizeInput("8", "6", "2", "10"),
    SawnSizeInput("10", "8", "1.5", "12"),
    SawnSizeInput("6", "4", "3", "8"),
)

private val sawnSizesSaver = listSaver<List<SawnSizeInput>, String>(
    save = { sizes ->
        sizes.flatMap { listOf(it.lengthFeet, it.widthInches, it.thicknessInches, it.pieces) }
    },
    restore = { saved ->
        saved.chunked(4).mapNotNull { values ->
            if (values.size == 4) SawnSizeInput(values[0], values[1], values[2], values[3]) else null
        }
    },
)

@Composable
internal fun CalculateWoodScreen(
    onBack: () -> Unit,
    onUseInBill: (Double) -> Unit,
) {
    var mode by rememberSaveable { mutableStateOf("Sawn") }
    var sizes by rememberSaveable(stateSaver = sawnSizesSaver) { mutableStateOf(initialSizes) }
    val totalCft = totalSawnVolumeCft(sizes)
    val pieces = totalSawnPieces(sizes)

    Column(
        modifier = Modifier.fillMaxSize().background(YardColors.Background),
    ) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
        ) {
            Spacer(Modifier.height(6.dp))
            YardPageHeader(
                title = "Calculate wood",
                onBack = onBack,
                trailing = {
                    YardIconTile(
                        icon = Icons.Outlined.Straighten,
                        tint = YardColors.Purple,
                        background = YardColors.Lavender,
                        size = 54.dp,
                        iconSize = 27.dp,
                    )
                },
            )
            Spacer(Modifier.height(14.dp))
            CalculationModeSelector(mode = mode, onSelect = { mode = it })
            Spacer(Modifier.height(14.dp))

            if (mode == "Sawn") {
                sizes.forEachIndexed { index, input ->
                    SawnSizeCard(
                        index = index,
                        input = input,
                        onChange = { updated ->
                            sizes = sizes.toMutableList().also { it[index] = updated }
                        },
                    )
                    Spacer(Modifier.height(12.dp))
                }
                Surface(
                    modifier = Modifier.fillMaxWidth()
                        .border(
                            BorderStroke(1.5.dp, YardColors.Primary.copy(alpha = 0.55f)),
                            RoundedCornerShape(20.dp),
                        )
                        .clickable {
                            sizes = sizes + SawnSizeInput("", "", "", "")
                        },
                    color = YardColors.Background,
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 17.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, tint = YardColors.Primary)
                        Spacer(Modifier.size(8.dp))
                        Text(
                            "Add another size",
                            color = YardColors.Primary,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Length × width × thickness × pieces ÷ 144",
                    color = YardColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                YardCard(padding = 20.dp) {
                    Text(
                        "$mode calculator",
                        color = YardColors.Ink,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "This calculation mode is not included in the current screen design yet.",
                        color = YardColors.Muted,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
        }

        Surface(color = YardColors.Surface, shadowElevation = 4.dp) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (mode == "Sawn") "$pieces pieces" else mode,
                        color = YardColors.Muted,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (mode == "Sawn") "${formatCft(totalCft)} CFT" else "—",
                        color = YardColors.Ink,
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp, fontWeight = FontWeight.ExtraBold),
                    )
                }
                Spacer(Modifier.height(10.dp))
                YardPrimaryButton(
                    text = "Use in bill",
                    onClick = { onUseInBill(totalCft) },
                    icon = Icons.Outlined.Check,
                    enabled = mode == "Sawn" && totalCft > 0.0,
                )
            }
        }
    }
}

@Composable
private fun CalculationModeSelector(
    mode: String,
    onSelect: (String) -> Unit,
) {
    val modes = listOf("Sawn", "Round log", "Weight", "Pieces")
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Color(0xFFE2E7E2)).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        modes.forEach { item ->
            val selected = item == mode
            Box(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(17.dp))
                    .background(if (selected) YardColors.Surface else Color.Transparent)
                    .clickable { onSelect(item) }
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    item,
                    color = if (selected) YardColors.Ink else YardColors.Muted,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SawnSizeCard(
    index: Int,
    input: SawnSizeInput,
    onChange: (SawnSizeInput) -> Unit,
) {
    val volume = pk.woodyard.domain.sawnVolumeCft(input)
    YardCard(padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Inventory2, contentDescription = null, tint = YardColors.Ink, modifier = Modifier.size(23.dp))
            Spacer(Modifier.size(8.dp))
            Text("Size ${index + 1}", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f))
            Text(
                "${formatCft(volume)} CFT",
                color = YardColors.Primary,
                style = MaterialTheme.typography.titleLarge,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            YardNumberField(
                label = "Length ft",
                value = input.lengthFeet,
                onValueChange = { onChange(input.copy(lengthFeet = it)) },
                modifier = Modifier.weight(1f),
            )
            YardNumberField(
                label = "Width in",
                value = input.widthInches,
                onValueChange = { onChange(input.copy(widthInches = it)) },
                modifier = Modifier.weight(1f),
            )
            YardNumberField(
                label = "Thick in",
                value = input.thicknessInches,
                onValueChange = { onChange(input.copy(thicknessInches = it)) },
                modifier = Modifier.weight(1f),
            )
            YardNumberField(
                label = "Pieces",
                value = input.pieces,
                onValueChange = { onChange(input.copy(pieces = it)) },
                modifier = Modifier.weight(1f),
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
            )
        }
    }
}
