package pk.woodyard.ui.categories

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import pk.woodyard.domain.formatting.YardFormatters
import pk.woodyard.ui.components.YardBottomActionBar
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardSearchField
import pk.woodyard.ui.components.YardScrollablePage
import pk.woodyard.ui.components.YardWoodArtwork
import pk.woodyard.ui.components.YardWoodArtworkType
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.model.CategoriesScreenUiState
import pk.woodyard.ui.model.WoodCategoryUiModel
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

@Composable
fun CategoriesScreen(
    state: CategoriesScreenUiState,
    onBack: () -> Unit,
    onEditCategory: (String) -> Unit,
    onNewCategory: () -> Unit,
) {
    val searchState = rememberTextFieldState()
    val query = searchState.text.toString()
    val filteredCategories = state.categories.filter {
        it.name.contains(query, ignoreCase = true)
    }

    YardScrollablePage(
        bottomContent = {
            YardBottomActionBar {
                YardPrimaryButton(
                    text = "New category",
                    onClick = onNewCategory,
                    leadingIcon = YardIcon.PLUS,
                )
            }
        },
    ) {
        pk.woodyard.ui.components.YardBackHeader(
            title = "Categories and rates",
            onBack = onBack,
        )
        YardSearchField(
            state = searchState,
            placeholder = "Search category",
        )

        if (filteredCategories.isEmpty()) {
            YardEmptyState(
                title = if (state.categories.isEmpty()) "No categories yet" else "No matching category",
                message = if (state.categories.isEmpty()) {
                    "Create your first wood category and set its buying and selling rates."
                } else {
                    "Try another category name."
                },
                actionText = if (state.categories.isEmpty()) "New category" else "Clear search",
                onAction = if (state.categories.isEmpty()) onNewCategory else {
                    { searchState.edit { replace(0, length, "") } }
                },
                icon = YardIcon.TAG,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                filteredCategories.forEach { category ->
                    CategoryRateRow(
                        category = category,
                        onClick = { onEditCategory(category.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryRateRow(
    category: WoodCategoryUiModel,
    onClick: () -> Unit,
) {
    YardCard(
        modifier = Modifier.clickable(onClick = onClick),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(YardSpacing.sm),
        contentGap = 0.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
        ) {
            YardWoodArtwork(
                type = category.artwork,
                modifier = Modifier.size(64.dp),
                contentDescription = category.name,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs),
            ) {
                Text(
                    category.name,
                    style = YardTypeScale.bodySemibold,
                    color = YardColors.Ink,
                )
                Text(
                    "Buy " + (category.buyingRate?.let(YardFormatters::money) ?: "—") +
                        " · wholesale " +
                        (category.wholesaleRate?.let(YardFormatters::money) ?: "—"),
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    category.sellingRate?.let(YardFormatters::money) ?: "—",
                    style = YardTypeScale.headingBold,
                    color = YardColors.Ink,
                )
                Text(
                    "per " + category.unit,
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                )
            }
        }
    }
}

@Preview(name = "Small phone 320dp", showBackground = true, widthDp = 320, heightDp = 720)
@Preview(name = "Large text 360dp", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f)
@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CategoriesScreenPreview() {
    CategoriesScreen(
        state = CategoriesScreenUiState(
            categories = listOf(
                WoodCategoryUiModel("sheesham", "Sheesham planks", YardWoodArtworkType.SHEESHAM, "CFT", BigDecimal("2900"), BigDecimal("4000"), BigDecimal("4200")),
                WoodCategoryUiModel("kikar", "Kikar", YardWoodArtworkType.KIKAR, "CFT", BigDecimal("800"), BigDecimal("1800"), BigDecimal("1900")),
                WoodCategoryUiModel("deodar", "Deodar", YardWoodArtworkType.DEODAR, "CFT", BigDecimal("5200"), BigDecimal("6300"), BigDecimal("6500")),
                WoodCategoryUiModel("poplar", "Poplar", YardWoodArtworkType.POPLAR, "CFT", BigDecimal("700"), BigDecimal("1050"), BigDecimal("1100")),
                WoodCategoryUiModel("safeda", "Safeda", YardWoodArtworkType.SAFEDA, "CFT", BigDecimal("600"), BigDecimal("900"), BigDecimal("950")),
                WoodCategoryUiModel("bura", "Bura (sawdust)", YardWoodArtworkType.SAWDUST, "maund", BigDecimal("300"), BigDecimal("420"), BigDecimal("450")),
            ),
        ),
        onBack = {},
        onEditCategory = {},
        onNewCategory = {},
    )
}
