package pk.woodyard.ui.stock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import pk.woodyard.domain.formatting.YardFormatters
import pk.woodyard.ui.components.YardBottomNavigation
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardHeroCard
import pk.woodyard.ui.components.YardIconTone
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardScrollablePage
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardStatusPill
import pk.woodyard.ui.components.YardStatusTone
import pk.woodyard.ui.components.YardTab
import pk.woodyard.ui.components.YardWoodArtwork
import pk.woodyard.ui.model.StockScreenUiState
import pk.woodyard.ui.model.WoodCategoryUiModel
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardDimensions
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

@Composable
fun StockScreen(
    state: StockScreenUiState,
    onBack: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onRecordCutting: () -> Unit,
    onAdjustStock: () -> Unit,
    onTabSelected: (YardTab) -> Unit,
    onCreate: () -> Unit,
) {
    YardScrollablePage(
        bottomContent = {
            YardBottomNavigation(
                selected = YardTab.STOCK,
                onSelected = onTabSelected,
                onCreate = onCreate,
            )
        },
    ) {
        pk.woodyard.ui.components.YardBackHeader(
            title = "Stock",
            onBack = onBack,
        )
        YardHeroCard(
            title = "Stock value at buying rate",
            value = state.stockValueAtBuyingRate?.let(YardFormatters::money) ?: "—",
        )

        if (state.categories.isEmpty()) {
            YardEmptyState(
                title = "No stock recorded yet",
                message = "Your wood categories and available quantities will appear here after a purchase is recorded.",
                actionText = "View categories",
                onAction = onBack,
                icon = pk.woodyard.ui.icons.YardIcon.LAYERS,
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns = if (maxWidth >= 600.dp) 3 else 2
                Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                    state.categories.chunked(columns).forEach { rowCategories ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
                        ) {
                            rowCategories.forEach { category ->
                                StockCategoryCard(
                                    category = category,
                                    onClick = { onCategorySelected(category.id) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(columns - rowCategories.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
            YardSecondaryButton(
                text = "Record cutting",
                onClick = onRecordCutting,
                leadingIcon = pk.woodyard.ui.icons.YardIcon.SAW,
                modifier = Modifier.weight(1f),
            )
            YardSecondaryButton(
                text = "Adjust stock",
                onClick = onAdjustStock,
                leadingIcon = pk.woodyard.ui.icons.YardIcon.SETTINGS,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StockCategoryCard(
    category: WoodCategoryUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    YardCard(
        modifier = modifier,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(YardSpacing.xs),
        contentGap = YardSpacing.xs,
    ) {
        YardWoodArtwork(
            type = category.artwork,
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp),
            contentDescription = category.name,
        )
        Column(
            modifier = Modifier.padding(horizontal = YardSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = category.name,
                    style = YardTypeScale.bodySemibold,
                    color = YardColors.Ink,
                )
                if (category.lowStock) {
                    YardStatusPill("Low", YardStatusTone.AMBER)
                }
            }
            Text(
                text = category.stockQuantity?.let {
                    if (category.unit.equals("CFT", ignoreCase = true)) {
                        YardFormatters.cubicFeet(it)
                    } else {
                        YardFormatters.money(it) + " / " + category.unit
                    }
                } ?: "—",
                style = YardTypeScale.headingBold,
                color = YardColors.Ink,
            )
        }
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .padding(top = 0.dp),
        )
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(YardColors.CardBorder),
        )
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clickable(onClick = onClick),
        ) {
            Text(
                text = "View category",
                modifier = Modifier.align(androidx.compose.ui.Alignment.Center),
                style = YardTypeScale.smallMedium,
                color = YardColors.Primary,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun StockScreenPreview() {
    StockScreen(
        state = StockScreenUiState(
            stockValueAtBuyingRate = BigDecimal("1543400"),
            categories = listOf(
                WoodCategoryUiModel("sheesham", "Sheesham", pk.woodyard.ui.components.YardWoodArtworkType.SHEESHAM, "CFT", stockQuantity = BigDecimal("212")),
                WoodCategoryUiModel("kikar", "Kikar", pk.woodyard.ui.components.YardWoodArtworkType.KIKAR, "CFT", stockQuantity = BigDecimal("465")),
                WoodCategoryUiModel("deodar", "Deodar", pk.woodyard.ui.components.YardWoodArtworkType.DEODAR, "CFT", stockQuantity = BigDecimal("38"), lowStock = true),
                WoodCategoryUiModel("poplar", "Poplar", pk.woodyard.ui.components.YardWoodArtworkType.POPLAR, "CFT", stockQuantity = BigDecimal("320")),
                WoodCategoryUiModel("safeda", "Safeda", pk.woodyard.ui.components.YardWoodArtworkType.SAFEDA, "CFT", stockQuantity = BigDecimal("180")),
                WoodCategoryUiModel("bura", "Bura (sawdust)", pk.woodyard.ui.components.YardWoodArtworkType.SAWDUST, "maund", stockQuantity = BigDecimal("90")),
            ),
        ),
        onBack = {},
        onCategorySelected = {},
        onRecordCutting = {},
        onAdjustStock = {},
        onTabSelected = {},
        onCreate = {},
    )
}
