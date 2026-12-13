package pk.woodyard.ui.sale

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToLong
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardNumberField
import pk.woodyard.ui.components.YardPageHeader
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardReadOnlyField
import pk.woodyard.ui.components.formatAmount
import pk.woodyard.ui.components.formatRupees
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes

private data class WoodType(
    val name: String,
    val tone: Color,
)

private val woodTypes = listOf(
    WoodType("Sheesham", Color(0xFF9B5737)),
    WoodType("Kikar", Color(0xFFB77736)),
    WoodType("Deodar", Color(0xFFD4A65D)),
    WoodType("Poplar", Color(0xFFE9D8AF)),
)

@Composable
internal fun NewSaleScreen(
    quantityCft: String,
    paidNow: String,
    onPaidNowChange: (String) -> Unit,
    onBack: () -> Unit,
    onCalculate: () -> Unit,
    onSaveSale: (total: Long, paid: Long) -> Unit,
) {
    var selectedWoods by rememberSaveable { mutableStateOf("Sheesham,Kikar") }
    val selected = remember(selectedWoods) { selectedWoods.split(",").toSet() }
    val quantity = quantityCft.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 20.67
    val sheeshamAmount = (quantity * 4_000).roundToLong()
    val kikarAmount = 27_000L
    val woodSubtotal = sheeshamAmount + kikarAmount
    val total = woodSubtotal + 1_500L - 680L
    val paid = paidNow.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
    val goesToKhata = (total - paid).coerceAtLeast(0L)

    Column(
        modifier = Modifier.fillMaxSize().background(YardColors.Background),
    ) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
        ) {
            Spacer(Modifier.height(6.dp))
            YardPageHeader("New sale", onBack)
            Spacer(Modifier.height(14.dp))
            CustomerCard()
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                woodTypes.forEach { wood ->
                    WoodTypeCard(
                        wood = wood,
                        selected = wood.name in selected,
                        onClick = {
                            val next = selected.toMutableSet()
                            if (wood.name in next) next.remove(wood.name) else next.add(wood.name)
                            selectedWoods = next.joinToString(",")
                        },
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            SheeshamSaleCard(
                quantityCft = quantityCft,
                amount = sheeshamAmount,
                onCalculate = onCalculate,
            )
            Spacer(Modifier.height(12.dp))
            KikarSaleCard()
            Spacer(Modifier.height(12.dp))
            SaleSummaryCard(
                woodSubtotal = woodSubtotal,
                paidNow = paidNow,
                onPaidNowChange = onPaidNowChange,
                goesToKhata = goesToKhata,
            )
            Spacer(Modifier.height(18.dp))
        }
        Surface(
            color = YardColors.Surface,
            shadowElevation = 4.dp,
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp)) {
                YardPrimaryButton(
                    text = "Save sale · ${formatRupees(total)}",
                    onClick = { onSaveSale(total, paid) },
                    icon = Icons.Outlined.Check,
                )
            }
        }
    }
}

@Composable
private fun CustomerCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = YardColors.Surface,
        shape = YardShapes.Card,
        shadowElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(58.dp),
                color = YardColors.Mint,
                shape = CircleShape,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("AF", color = YardColors.Primary, style = MaterialTheme.typography.titleLarge)
                }
            }
            Column(Modifier.weight(1f)) {
                Text("Aslam Furniture", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
                Text("Wholesale · old balance Rs 35,000", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
            }
            Text("Change", color = YardColors.Primary, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun WoodTypeCard(
    wood: WoodType,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.width(100.dp).height(118.dp).clickable(onClick = onClick),
        color = YardColors.Surface,
        shape = YardShapes.Card,
        border = if (selected) BorderStroke(2.dp, YardColors.Primary) else null,
        shadowElevation = if (selected) 1.dp else 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            WoodGrain(wood.tone, Modifier.fillMaxWidth().height(70.dp))
            Text(
                wood.name,
                color = YardColors.Ink,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WoodGrain(tone: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.clip(RoundedCornerShape(14.dp)).background(tone),
    ) {
        Canvas(Modifier.fillMaxSize().padding(5.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val line = Stroke(2.5.dp.toPx())
            for (index in 1..4) {
                drawCircle(
                    color = Color.Black.copy(alpha = 0.18f),
                    radius = size.minDimension * (index * 0.13f),
                    center = center,
                    style = line,
                )
            }
        }
    }
}

@Composable
private fun SheeshamSaleCard(
    quantityCft: String,
    amount: Long,
    onCalculate: () -> Unit,
) {
    YardCard(padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Sheesham planks", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.weight(1f))
            Text(formatRupees(amount), color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            YardReadOnlyField(
                label = "Quantity (measure)",
                value = "$quantityCft CFT",
                icon = Icons.Outlined.Straighten,
                modifier = Modifier.weight(1f),
                onClick = onCalculate,
            )
            YardReadOnlyField(
                label = "Rate per CFT",
                value = "4,000",
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Last rate to him: Rs 4,000 · normal Rs 4,200",
            color = YardColors.Muted,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun KikarSaleCard() {
    YardCard(padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Kikar", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
                Text("15 CFT × Rs 1,800", color = YardColors.Muted, style = MaterialTheme.typography.bodyLarge)
            }
            Text("Rs 27,000", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun SaleSummaryCard(
    woodSubtotal: Long,
    paidNow: String,
    onPaidNowChange: (String) -> Unit,
    goesToKhata: Long,
) {
    YardCard(padding = 16.dp) {
        SummaryAmountRow("Wood", formatRupees(woodSubtotal), emphasized = true)
        Spacer(Modifier.height(10.dp))
        SummaryAmountRow("Loading and transport", "+ Rs 1,500", icon = Icons.Outlined.LocalShipping)
        Spacer(Modifier.height(8.dp))
        SummaryAmountRow("Discount", "– Rs 680", icon = Icons.Outlined.LocalOffer)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(YardColors.Divider))
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = YardColors.Ink, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "Paid now (cash)",
                modifier = Modifier.weight(1f),
                color = YardColors.Ink,
                style = MaterialTheme.typography.titleMedium,
            )
            YardNumberField(
                value = paidNow,
                onValueChange = onPaidNowChange,
                modifier = Modifier.width(132.dp),
                textAlign = TextAlign.End,
                minHeight = 48.dp,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.AccountBalanceWallet,
                contentDescription = null,
                tint = YardColors.Brown,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "Goes to khata",
                modifier = Modifier.weight(1f),
                color = YardColors.Brown,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(formatRupees(goesToKhata), color = YardColors.Brown, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun SummaryAmountRow(
    label: String,
    amount: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    emphasized: Boolean = false,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = YardColors.Ink, modifier = Modifier.size(21.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            label,
            modifier = Modifier.weight(1f),
            color = YardColors.Ink,
            style = if (emphasized) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
        )
        Text(
            amount,
            color = YardColors.Ink,
            style = if (emphasized) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
        )
    }
}
