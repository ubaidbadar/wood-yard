package pk.woodyard.ui.stock

import pk.woodyard.ui.components.YardStickyFooter
import pk.woodyard.ui.components.YardScreen
import pk.woodyard.ui.theme.YardType
import pk.woodyard.ui.theme.YardSizes
import pk.woodyard.ui.theme.YardSpacing
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToLong
import pk.woodyard.domain.stockValueAtBuyingRate
import pk.woodyard.ui.components.YardPageHeader
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardWoodArtwork
import pk.woodyard.ui.model.WoodCategoryUi
import pk.woodyard.ui.components.formatAmount
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes

@Composable
internal fun StockScreen(
    categories: List<WoodCategoryUi>,
    onBack: () -> Unit,
    onCategorySelected: (WoodCategoryUi) -> Unit,
    onRecordCutting: () -> Unit,
    onAdjustStock: () -> Unit,
) {
    val stockValue = stockValueAtBuyingRate(categories.map(WoodCategoryUi::valuationLine))

    YardScreen {
    LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(horizontal = YardSpacing.Screen, vertical = YardSpacing.Item),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "stock-header") {
            YardPageHeader(title = "Stock", onBack = onBack)
        }
        item(key = "stock-value") {
            StockValueCard(stockValue)
        }
        items(
            items = categories.chunked(2),
            key = { row -> row.first().id },
        ) { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                row.forEach { category ->
                    StockCategoryCard(
                        category = category,
                        modifier = Modifier.weight(1f),
                        onClick = { onCategorySelected(category) },
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
        YardStickyFooter {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                YardSecondaryButton(
                    text = "Record cutting",
                    onClick = onRecordCutting,
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.ContentCut,
                    contentColor = YardColors.Primary,
                    borderColor = YardColors.Primary,
                )
                YardSecondaryButton(
                    text = "Adjust stock",
                    onClick = onAdjustStock,
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Tune,
                )
            }
        }
    }
}
@Composable
private fun StockValueCard(value: Long) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = YardColors.Primary,
        shape = YardShapes.LargeCard,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Stock value at buying rate",
                    color = Color.White.copy(alpha = 0.82f),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "Rs ${formatAmount(value)}",
                    color = Color.White,
                    style = YardType.totalAmount(),
                    maxLines = 1,
                )
            }
            Surface(
                modifier = Modifier.size(76.dp),
                color = YardColors.PrimaryDark,
                shape = RoundedCornerShape(24.dp),
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Outlined.Layers,
                        contentDescription = null,
                        tint = YardColors.WoodAccent,
                        modifier = Modifier.size(38.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun StockCategoryCard(
    category: WoodCategoryUi,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        color = if (category.isLowStock) YardColors.LowStockSurface else YardColors.Surface,
        shape = YardShapes.Card,
        shadowElevation = 1.dp,
    ) {
        Column(Modifier.padding(8.dp)) {
            YardWoodArtwork(
                type = category.appearance,
                modifier = Modifier.fillMaxWidth().height(80.dp),
                cornerRadius = 14.dp,
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    category.name,
                    color = YardColors.Ink,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                )
                if (category.isLowStock) {
                    Text(
                        " · low",
                        color = YardColors.LowStockText,
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
            Text(
                "${pk.woodyard.domain.formatCft(category.stockQuantity).removeSuffix(".00")} ${category.unit.suffix}",
                color = YardColors.Ink,
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp),
                maxLines = 1,
            )
        }
    }
}
