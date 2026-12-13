package pk.woodyard.ui.categories

import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.components.YardScreen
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardPageHeader
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardSearchField
import pk.woodyard.ui.components.YardStickyFooter
import pk.woodyard.ui.components.YardWoodArtwork
import pk.woodyard.ui.components.formatAmount
import pk.woodyard.ui.components.formatRupees
import pk.woodyard.ui.model.WoodCategoryUi
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSizes

@Composable
internal fun CategoriesScreen(
    categories: List<WoodCategoryUi>,
    onBack: () -> Unit,
    onEditCategory: (WoodCategoryUi) -> Unit,
    onNewCategory: () -> Unit,
) {
    var search by rememberSaveable { mutableStateOf("") }
    val filteredCategories = remember(categories, search) {
        if (search.isBlank()) categories
        else categories.filter { it.name.contains(search.trim(), ignoreCase = true) }
    }

    YardScreen {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = YardSpacing.Screen, vertical = YardSpacing.Item),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "categories-header") {
                YardPageHeader(title = "Categories and rates", onBack = onBack)
            }
            item(key = "categories-search") {
                YardSearchField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = "Search category",
                )
            }
            if (filteredCategories.isEmpty()) {
                item(key = "categories-empty") {
                    Text(
                        "No categories found",
                        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
                        color = YardColors.Muted,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                items(filteredCategories, key = WoodCategoryUi::id) { category ->
                    CategoryRateRow(category) { onEditCategory(category) }
                }
            }
            item(key = "categories-bottom-space") { Spacer(Modifier.height(8.dp)) }
        }
        YardStickyFooter {
            YardPrimaryButton(
                text = "New category",
                onClick = onNewCategory,
                icon = Icons.Outlined.Add,
            )
        }
    }
}

@Composable
private fun CategoryRateRow(
    category: WoodCategoryUi,
    onClick: () -> Unit,
) {
    YardCard(
        modifier = Modifier.clickable(onClick = onClick),
        padding = YardSpacing.Compact,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            YardWoodArtwork(
                type = category.appearance,
                modifier = Modifier.size(YardSizes.Thumbnail),
                cornerRadius = 14.dp,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    category.name,
                    color = YardColors.Ink,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                )
                Text(
                    "Buy ${formatAmount(category.buyingRate)} · wholesale ${formatAmount(category.wholesaleRate)}",
                    color = YardColors.Muted,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    formatRupees(category.sellingRate),
                    color = YardColors.Ink,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                )
                Text(
                    "per ${category.unit.suffix}",
                    color = YardColors.Muted,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}
