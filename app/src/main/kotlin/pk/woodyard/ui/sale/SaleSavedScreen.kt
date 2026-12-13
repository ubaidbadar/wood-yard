package pk.woodyard.ui.sale

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawLine
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.formatRupees
import pk.woodyard.ui.components.formatAmount
import pk.woodyard.ui.theme.YardColors

@Composable
internal fun SaleSavedScreen(
    totalAmount: Long,
    paidAmount: Long,
    onShare: () -> Unit,
    onPrint: () -> Unit,
    onDone: () -> Unit,
) {
    val remaining = (totalAmount - paidAmount).coerceAtLeast(0L)
    val totalBalance = remaining + 35_000L

    Column(
        modifier = Modifier.fillMaxSize().background(YardColors.Background),
    ) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .androidxVerticalScroll()
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(24.dp))
            Surface(
                modifier = Modifier.size(92.dp),
                color = YardColors.Primary,
                shape = androidx.compose.foundation.shape.CircleShape,
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(56.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("Sale saved", color = YardColors.Ink, style = MaterialTheme.typography.headlineLarge)
            Text(
                "Stock and khata are updated",
                color = YardColors.Muted,
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(Modifier.height(22.dp))
            YardCard(padding = 18.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Your Wood Yard", color = YardColors.Ink, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.weight(1f))
                    Text("Bill #1043", color = YardColors.Muted, style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.height(8.dp))
                Text("Aslam Furniture · 10 Dec 2026", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(12.dp))
                DashedDivider()
                Spacer(Modifier.height(12.dp))
                BillRow("Sheesham 20.67 CFT × 4,000", "82,680")
                BillRow("Kikar 15 CFT × 1,800", "27,000")
                BillRow("Loading and transport", "1,500")
                BillRow("Discount", "–680")
                Spacer(Modifier.height(10.dp))
                DashedDivider()
                Spacer(Modifier.height(10.dp))
                BillRow("Total", formatRupees(totalAmount), emphasized = true)
                BillRow("Paid (cash)", formatAmount(paidAmount))
                BillRow("This bill remaining", formatAmount(remaining))
                BillRow("Old balance", "35,000")
                BillRow("Total balance", formatRupees(totalBalance), emphasized = true, highlight = YardColors.Brown)
            }
            Spacer(Modifier.height(18.dp))
        }
        Surface(color = YardColors.Surface, shadowElevation = 4.dp) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                YardPrimaryButton("Send on WhatsApp", onShare, icon = Icons.Outlined.Chat)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    YardSecondaryButton("Print", onPrint, Modifier.weight(1f), icon = Icons.Outlined.Print)
                    YardSecondaryButton("Done", onDone, Modifier.weight(1f), icon = Icons.Outlined.Check)
                }
            }
        }
    }
}

@Composable
private fun BillRow(
    label: String,
    amount: String,
    emphasized: Boolean = false,
    highlight: Color = YardColors.Ink,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            color = highlight,
            style = if (emphasized) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyLarge,
            maxLines = 2,
        )
        Text(
            amount,
            color = highlight,
            style = if (emphasized) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun DashedDivider() {
    Canvas(Modifier.fillMaxWidth().height(1.dp)) {
        drawLine(
            color = YardColors.Border,
            start = Offset.Zero,
            end = Offset(size.width, 0f),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx())),
        )
    }
}

private fun Modifier.androidxVerticalScroll(): Modifier =
    this.then(androidx.compose.foundation.verticalScroll(androidx.compose.foundation.rememberScrollState()))
