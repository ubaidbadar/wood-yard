package pk.woodyard.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import pk.woodyard.ui.components.YardBottomBar
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardIconTile
import pk.woodyard.ui.components.YardTab
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSizes
import pk.woodyard.ui.theme.YardType

internal enum class HomeAction {
    NewSale,
    WoodIn,
    Receive,
    Calculate,
    Stock,
    Rates,
    Labour,
    CloseDay,
}

@Composable
internal fun HomeScreen(
    onAddEntry: () -> Unit,
    onAction: (HomeAction) -> Unit,
    onTabSelected: (YardTab) -> Unit,
    onNotifications: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().background(YardColors.Background),
    ) {
        Column(
            modifier = Modifier.weight(1f).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            HomeHeader(onNotifications)
            Spacer(Modifier.height(14.dp))
            CashInHandCard()
            Spacer(Modifier.height(14.dp))
            QuickActionsCard(onAction)
            Spacer(Modifier.height(12.dp))
            FinancialSummary()
            Spacer(Modifier.height(12.dp))
            RecentActivityCard()
            Spacer(Modifier.height(16.dp))
        }
        YardBottomBar(
            selected = YardTab.Home,
            onSelect = onTabSelected,
            onAdd = onAddEntry,
        )
    }
}

@Composable
private fun HomeHeader(onNotifications: () -> Unit) {
    val today = remember { SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()) }
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WoodYardLogo()
        Spacer(Modifier.size(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Your Wood Yard",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 25.sp),
                color = YardColors.Ink,
            )
            Text(
                today,
                style = MaterialTheme.typography.bodyLarge,
                color = YardColors.Muted,
            )
        }
        Surface(
            modifier = Modifier.size(YardSizes.NotificationButton),
            color = YardColors.Surface,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 1.dp,
        ) {
            Box(contentAlignment = Alignment.Center) {
                IconButton(onClick = onNotifications) {
                    Icon(
                        Icons.Outlined.NotificationsNone,
                        contentDescription = "Notifications",
                        tint = YardColors.Ink,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Box(
                    Modifier.align(Alignment.TopEnd).padding(top = 12.dp, end = 12.dp)
                        .size(7.dp).background(YardColors.Orange, CircleShape),
                )
            }
        }
    }
}

@Composable
private fun WoodYardLogo() {
    Surface(
        modifier = Modifier.size(YardSizes.HomeLogo),
        color = YardColors.Primary,
        shape = RoundedCornerShape(18.dp),
    ) {
        Canvas(Modifier.fillMaxSize().padding(10.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val strokeWidth = 2.2.dp.toPx()
            listOf(0.18f, 0.34f, 0.50f).forEach { fraction ->
                drawCircle(
                    color = Color(0xFFE9D8A8),
                    radius = size.minDimension * fraction,
                    center = center,
                    style = Stroke(strokeWidth),
                )
            }
            drawCircle(
                color = Color(0xFFE9D8A8),
                radius = size.minDimension * 0.055f,
                center = center,
            )
        }
    }
}

@Composable
private fun CashInHandCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = YardColors.Primary,
        shape = YardShapes.LargeCard,
        shadowElevation = 3.dp,
    ) {
        Box {
            Canvas(Modifier.matchParentSize()) {
                val center = Offset(size.width * 0.88f, size.height * 0.16f)
                val stroke = Stroke(3.dp.toPx())
                for (index in 1..4) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.075f),
                        radius = size.height * (0.22f + index * 0.19f),
                        center = center,
                        style = stroke,
                    )
                }
            }
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.AccountBalanceWallet,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.86f),
                        modifier = Modifier.size(23.dp),
                    )
                    Spacer(Modifier.size(10.dp))
                    Text(
                        "Cash in hand",
                        color = Color.White.copy(alpha = 0.88f),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Rs 74,300",
                    color = Color.White,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CashMetric("Sales", "148,500", Modifier.weight(1f))
                    CashMetric("Collected", "98,000", Modifier.weight(1f))
                    CashMetric("Wood in", "120 CFT", Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CashMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = YardColors.PrimaryDark.copy(alpha = 0.72f),
        shape = RoundedCornerShape(18.dp),
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(label, color = Color.White.copy(alpha = 0.82f), style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(2.dp))
            Text(
                value,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold),
                maxLines = 1,
            )
        }
    }
}

private data class QuickActionItem(
    val label: String,
    val action: HomeAction,
    val icon: ImageVector,
    val tint: Color,
    val background: Color,
)

@Composable
private fun QuickActionsCard(onAction: (HomeAction) -> Unit) {
    val actions = listOf(
        QuickActionItem("New sale", HomeAction.NewSale, Icons.AutoMirrored.Outlined.ReceiptLong, YardColors.Primary, YardColors.Mint),
        QuickActionItem("Wood in", HomeAction.WoodIn, Icons.Outlined.LocalShipping, YardColors.Brown, YardColors.Peach),
        QuickActionItem("Receive", HomeAction.Receive, Icons.Outlined.ArrowDownward, YardColors.Blue, YardColors.BlueSoft),
        QuickActionItem("Calculate", HomeAction.Calculate, Icons.Outlined.Straighten, YardColors.Purple, YardColors.Lavender),
        QuickActionItem("Stock", HomeAction.Stock, Icons.Outlined.Layers, YardColors.Teal, YardColors.TealSoft),
        QuickActionItem("Rates", HomeAction.Rates, Icons.Outlined.LocalOffer, YardColors.Brown, YardColors.Sand),
        QuickActionItem("Labour", HomeAction.Labour, Icons.Outlined.Groups, YardColors.Red, YardColors.Pink),
        QuickActionItem("Close day", HomeAction.CloseDay, Icons.Outlined.Lock, YardColors.Ink, YardColors.GraySoft),
    )

    YardCard(padding = 10.dp) {
        actions.chunked(4).forEachIndexed { rowIndex, row ->
            if (rowIndex > 0) Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { item ->
                    Column(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(18.dp))
                            .clickable { onAction(item.action) }
                            .padding(vertical = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        YardIconTile(
                            icon = item.icon,
                            tint = item.tint,
                            background = item.background,
                            size = YardSizes.QuickActionTile,
                            iconSize = 26.dp,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            item.label,
                            color = YardColors.Ink,
                            style = YardType.actionLabel(),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FinancialSummary() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FinancialSummaryCard(
            title = "You will receive",
            amount = "Rs 285,500",
            icon = Icons.Outlined.ArrowDownward,
            foreground = YardColors.Primary,
            background = YardColors.Mint,
            modifier = Modifier.weight(1f),
        )
        FinancialSummaryCard(
            title = "You have to pay",
            amount = "Rs 142,000",
            icon = Icons.Outlined.ArrowUpward,
            foreground = YardColors.Brown,
            background = YardColors.Sand,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun FinancialSummaryCard(
    title: String,
    amount: String,
    icon: ImageVector,
    foreground: Color,
    background: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = background,
        shape = YardShapes.Card,
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = foreground, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text(
                    title,
                    color = foreground,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp),
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                amount,
                color = foreground,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp, fontWeight = FontWeight.ExtraBold),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RecentActivityCard() {
    YardCard(padding = 14.dp) {
        Text("Recent", style = MaterialTheme.typography.titleLarge, color = YardColors.Ink)
        Spacer(Modifier.height(8.dp))
        RecentActivityRow(
            title = "Aslam Furniture",
            subtitle = "Sale · Sheesham, Kikar",
            amount = "110,500",
            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
            tint = YardColors.Primary,
            background = YardColors.Mint,
        )
        RecentActivityRow(
            title = "Rashid Timber",
            subtitle = "Wood in · 120 CFT Kikar",
            amount = "96,000",
            icon = Icons.Outlined.LocalShipping,
            tint = YardColors.Brown,
            background = YardColors.Peach,
        )
        RecentActivityRow(
            title = "Sajid",
            subtitle = "Labour payment",
            amount = "4,000",
            icon = Icons.Outlined.ArrowUpward,
            tint = YardColors.Red,
            background = YardColors.Pink,
        )
    }
}

@Composable
private fun RecentActivityRow(
    title: String,
    subtitle: String,
    amount: String,
    icon: ImageVector,
    tint: Color,
    background: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        YardIconTile(icon, tint, background, size = 48.dp, iconSize = 24.dp)
        Column(Modifier.weight(1f)) {
            Text(title, color = YardColors.Ink, style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp), maxLines = 1)
            Text(subtitle, color = YardColors.Muted, style = MaterialTheme.typography.bodySmall.copy(fontSize = 14.sp), maxLines = 1)
        }
        Text(
            amount,
            color = YardColors.Ink,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
        )
    }
}
