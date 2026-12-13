package pk.woodyard.ui.sale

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToLong
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardWoodArtwork
import pk.woodyard.ui.components.YardWoodType
import pk.woodyard.ui.components.YardNumberField
import pk.woodyard.ui.components.YardPageHeader
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardReadOnlyField
import pk.woodyard.ui.components.YardStickyFooter
import pk.woodyard.ui.components.formatAmount
import pk.woodyard.ui.components.formatRupees
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.forms.YardThousandsSeparatorTransformation

private val woodTypes = listOf(
    YardWoodType.Sheesham,
    YardWoodType.Kikar,
    YardWoodType.Deodar,
    YardWoodType.Poplar,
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
            Spacer(Modifier.height(4.dp))
            YardPageHeader("New sale", onBack)
            Spacer(Modifier.height(10.dp))
            CustomerCard()
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                woodTypes.forEach { wood ->
                    WoodTypeCard(
                        modifier = Modifier.weight(1f),
                        wood = wood,
                        selected = wood.label in selected,
                        onClick = {
                            val next = selected.toMutableSet()
                            if (wood.label in next) next.remove(wood.label) else next.add(wood.label)
                            selectedWoods = next.joinToString(",")
                        },
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            SheeshamSaleCard(
                quantityCft = quantityCft,
                amount = sheeshamAmount,
                onCalculate = onCalculate,
            )
            Spacer(Modifier.height(8.dp))
            KikarSaleCard()
            Spacer(Modifier.height(8.dp))
            SaleSummaryCard(
                woodSubtotal = woodSubtotal,
                paidNow = paidNow,
                onPaidNowChange = onPaidNowChange,
                goesToKhata = goesToKhata,
            )
            Spacer(Modifier.height(12.dp))
        }
        YardStickyFooter {
            YardPrimaryButton(
                text = "Save sale · ${formatRupees(total)}",
                onClick = { onSaveSale(total, paid) },
                icon = Icons.Outlined.Check,
            )
        }
    }
}

@Composable
private fun CustomerCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = YardColors.Surface,
        shape = YardShapes.Card,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                color = YardColors.Mint,
                shape = CircleShape,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("AF", color = YardColors.Primary, style = MaterialTheme.typography.titleLarge)
                }
            }
            Column(Modifier.weight(1f)) {
                Text("Aslam Furniture", color = YardColors.Ink, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp), maxLines = 1)
                Text("Wholesale · old balance Rs 35,000", color = YardColors.Muted, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), maxLines = 1)
            }
            Text("Change", color = YardColors.Primary, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
private fun WoodTypeCard(
    modifier: Modifier = Modifier,
    wood: YardWoodType,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier.height(96.dp).clickable(onClick = onClick),
        color = YardColors.Surface,
        shape = YardShapes.Card,
        border = if (selected) BorderStroke(2.dp, YardColors.Primary) else null,
        shadowElevation = if (selected) 1.dp else 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            YardWoodArtwork(wood, Modifier.fillMaxWidth().height(52.dp))
            Text(
                wood.label,
                color = YardColors.Ink,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SheeshamSaleCard(
    quantityCft: String,
    amount: Long,
    onCalculate: () -> Unit,
) {
    YardCard(padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Sheesham planks", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp))
            Spacer(Modifier.weight(1f))
            Text(formatRupees(amount), color = YardColors.Ink, style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            YardReadOnlyField(
                label = "Quantity (measure)",
                value = "$quantityCft CFT",
                icon = Icons.Outlined.Straighten,
                modifier = Modifier.weight(1f),
                onClick = onCalculate,
                compact = true,
            )
            YardReadOnlyField(
                label = "Rate per CFT",
                value = "4,000",
                modifier = Modifier.weight(1f),
                compact = true,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Last rate to him: Rs 4,000 · normal Rs 4,200",
            color = YardColors.Muted,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
        )
    }
}

@Composable
private fun KikarSaleCard() {
    YardCard(padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Kikar", color = YardColors.Ink, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp))
                Text("15 CFT × Rs 1,800", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
            }
            Text("Rs 27,000", color = YardColors.Ink, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp))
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
    YardCard(padding = 14.dp) {
        SummaryAmountRow("Wood", formatRupees(woodSubtotal), emphasized = true)
        Spacer(Modifier.height(6.dp))
        SummaryAmountRow("Loading and transport", "+ Rs 1,500", icon = Icons.Outlined.LocalShipping)
        Spacer(Modifier.height(6.dp))
        SummaryAmountRow("Discount", "– Rs 680", icon = Icons.Outlined.LocalOffer)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(YardColors.Divider))
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = YardColors.Ink, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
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
                visualTransformation = YardThousandsSeparatorTransformation,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.MenuBook,
                contentDescription = null,
                tint = YardColors.Brown,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(6.dp))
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
            style = if (emphasized) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
        )
        Text(
            amount,
            color = YardColors.Ink,
            style = if (emphasized) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
        )
    }
}
