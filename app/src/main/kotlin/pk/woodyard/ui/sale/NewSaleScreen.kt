package pk.woodyard.ui.sale

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import pk.woodyard.domain.formatting.YardFormatters
import pk.woodyard.ui.components.YardAmountRow
import pk.woodyard.ui.components.YardAmountTone
import pk.woodyard.ui.components.YardAdaptiveFieldPair
import pk.woodyard.ui.components.YardBottomActionBar
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardDivider
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardIconTone
import pk.woodyard.ui.components.YardInputField
import pk.woodyard.ui.components.YardInfoBanner
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardScrollablePage
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardWoodArtwork
import pk.woodyard.ui.components.YardWoodArtworkType
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.model.NewSaleScreenUiState
import pk.woodyard.ui.model.SaleLineUiModel
import pk.woodyard.ui.model.WoodCategoryUiModel
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

@Composable
fun NewSaleScreen(
    state: NewSaleScreenUiState,
    onBack: () -> Unit,
    onChooseCustomer: () -> Unit,
    onOpenCategories: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenCalculator: () -> Unit,
    onSaveRequested: () -> Unit,
) {
    val quantityState = rememberTextFieldState(
        initialText = (state.selectedQuantityCft ?: state.measurementCft)?.toPlainString().orEmpty(),
    )
    val rateState = rememberTextFieldState(
        initialText = state.selectedRatePerCft?.toPlainString().orEmpty(),
    )
    val paidState = rememberTextFieldState(
        initialText = state.cashPaid?.toPlainString().orEmpty(),
    )

    YardScrollablePage(
        bottomContent = {
            YardBottomActionBar {
                YardPrimaryButton(
                    text = state.total?.let { "Save sale · " + YardFormatters.money(it) } ?: "Save sale",
                    onClick = onSaveRequested,
                    enabled = state.canSubmit,
                )
            }
        },
    ) {
        pk.woodyard.ui.components.YardBackHeader(
            title = "New sale",
            onBack = onBack,
        )

        if (state.measurementCft != null) {
            YardInfoBanner(
                text = "Measurement ready: " + YardFormatters.cubicFeet(state.measurementCft),
                icon = YardIcon.SCALE,
            )
        }

        YardCard {
            if (state.customerName == null) {
                Text("Customer", style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                Text(
                    "Choose a customer to see their current balance.",
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                )
                YardSecondaryButton(
                    text = "Choose customer",
                    onClick = onChooseCustomer,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
                ) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = RoundedCornerShape(28.dp),
                        color = YardColors.PositiveContainer,
                        contentColor = YardColors.Primary,
                    ) {
                        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = state.customerInitials.orEmpty(),
                                style = YardTypeScale.headingBold,
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.customerName, style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                        Text(
                            "Old balance " + (state.customerOldBalance?.let(YardFormatters::money) ?: "—"),
                            style = YardTypeScale.small,
                            color = YardColors.Muted,
                        )
                    }
                    Text(
                        text = "Change",
                        style = YardTypeScale.bodySemibold,
                        color = YardColors.Primary,
                        modifier = Modifier
                            .padding(start = YardSpacing.xs)
                            .clickable(onClick = onChooseCustomer),
                    )
                }
            }
        }

        if (state.categories.isEmpty()) {
            YardEmptyState(
                title = "No wood categories yet",
                message = "Add your wood types and rates before creating a sale.",
                actionText = "Categories",
                onAction = onOpenCategories,
                icon = YardIcon.LAYERS,
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
            ) {
                state.categories.forEach { category ->
                    CategoryChoiceCard(
                        category = category,
                        selected = category.id == state.selectedCategory?.id,
                        onClick = { onSelectCategory(category.id) },
                    )
                }
            }
        }

        if (state.selectedCategory != null) {
            YardCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(state.selectedCategory.name, style = YardTypeScale.headingBold, color = YardColors.Ink)
                    Text(
                        state.selectedQuantityCft?.multiply(state.selectedRatePerCft ?: BigDecimal.ZERO)
                            ?.let(YardFormatters::money) ?: "—",
                        style = YardTypeScale.headingBold,
                        color = YardColors.Ink,
                    )
                }
                YardAdaptiveFieldPair(
                    first = {
                        YardInputField(
                            label = "Quantity (measure)",
                            state = quantityState,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            trailingIcon = YardIcon.SCALE,
                            onTrailingIconClick = onOpenCalculator,
                        )
                    },
                    second = {
                        YardInputField(
                            label = "Rate per " + state.selectedCategory.unit,
                            state = rateState,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        )
                    },
                )
                Text(
                    text = "Last rate to this customer: " +
                        (state.previousRatePerCft?.let(YardFormatters::money) ?: "—") +
                        " · normal " +
                        (state.selectedCategory.sellingRate?.let(YardFormatters::money) ?: "—"),
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                )
            }
        } else if (state.categories.isNotEmpty()) {
            Text(
                text = "Select a wood type to add it to this bill.",
                style = YardTypeScale.small,
                color = YardColors.Muted,
            )
        }

        state.otherLines.forEach { line ->
            SaleLineCard(line)
        }

        YardCard {
            YardAmountRow(
                label = "Wood",
                value = state.woodSubtotal?.let(YardFormatters::money) ?: "—",
                emphasized = true,
            )
            if (state.transport != null) {
                YardAmountRow(
                    label = "Loading and transport",
                    value = YardFormatters.money(state.transport),
                )
            }
            if (state.discount != null) {
                YardAmountRow(
                    label = "Discount",
                    value = YardFormatters.money(state.discount.negate()),
                    tone = YardAmountTone.AMBER,
                )
            }
            YardDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Paid now (cash)",
                    modifier = Modifier.weight(1f),
                    style = YardTypeScale.bodySemibold,
                    color = YardColors.Ink,
                )
                YardInputField(
                    label = "Amount (Rs)",
                    state = paidState,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f),
                )
            }
            YardAmountRow(
                label = "Goes to khata",
                value = state.khataAmount?.let(YardFormatters::money) ?: "—",
                emphasized = true,
                tone = YardIconTone.AMBER.toAmountTone(),
            )
        }
    }
}

@Composable
private fun CategoryChoiceCard(
    category: WoodCategoryUiModel,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = YardShapes.control,
        color = YardColors.Surface,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) YardColors.Primary else YardColors.CardBorder,
        ),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(YardSpacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(YardSpacing.xxs),
        ) {
            YardWoodArtwork(
                type = category.artwork,
                modifier = Modifier.size(width = 80.dp, height = 64.dp),
                contentDescription = category.name,
            )
            Text(
                text = category.name,
                style = YardTypeScale.smallMedium,
                color = if (selected) YardColors.Primary else YardColors.Ink,
            )
        }
    }
}

@Composable
private fun SaleLineCard(line: SaleLineUiModel) {
    YardCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(line.name, style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                Text(
                    YardFormatters.cubicFeet(line.quantityCft) + " × " +
                        YardFormatters.money(line.ratePerCft),
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                )
            }
            Text(
                YardFormatters.money(line.amount),
                style = YardTypeScale.bodySemibold,
                color = YardColors.Ink,
            )
        }
    }
}

private fun YardIconTone.toAmountTone() = when (this) {
    YardIconTone.POSITIVE -> pk.woodyard.ui.components.YardAmountTone.POSITIVE
    YardIconTone.AMBER -> YardAmountTone.AMBER
    YardIconTone.NEUTRAL -> pk.woodyard.ui.components.YardAmountTone.NORMAL
    YardIconTone.DESTRUCTIVE -> pk.woodyard.ui.components.YardAmountTone.NEGATIVE
}

@Preview(name = "Small phone 320dp", showBackground = true, widthDp = 320, heightDp = 720)
@Preview(name = "Large text 360dp", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f)
@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun NewSaleScreenPreview() {
    val sheesham = WoodCategoryUiModel(
        id = "sheesham",
        name = "Sheesham",
        artwork = YardWoodArtworkType.SHEESHAM,
        unit = "CFT",
        buyingRate = BigDecimal("2900"),
        wholesaleRate = BigDecimal("4000"),
        sellingRate = BigDecimal("4200"),
    )
    val kikar = WoodCategoryUiModel(
        id = "kikar",
        name = "Kikar",
        artwork = YardWoodArtworkType.KIKAR,
        unit = "CFT",
        buyingRate = BigDecimal("800"),
        wholesaleRate = BigDecimal("1800"),
        sellingRate = BigDecimal("1900"),
    )
    NewSaleScreen(
        state = NewSaleScreenUiState(
            customerName = "Aslam Furniture",
            customerInitials = "AF",
            customerOldBalance = BigDecimal("35000"),
            categories = listOf(
                sheesham,
                kikar,
                sheesham.copy(id = "deodar", name = "Deodar", artwork = YardWoodArtworkType.DEODAR),
                sheesham.copy(id = "poplar", name = "Poplar", artwork = YardWoodArtworkType.POPLAR),
            ),
            selectedCategory = sheesham,
            selectedQuantityCft = BigDecimal("20.67"),
            selectedRatePerCft = BigDecimal("4000"),
            previousRatePerCft = BigDecimal("4000"),
            otherLines = listOf(
                SaleLineUiModel("Kikar", BigDecimal("15"), BigDecimal("1800"), BigDecimal("27000")),
            ),
            woodSubtotal = BigDecimal("109680"),
            total = BigDecimal("110500"),
            transport = BigDecimal("1500"),
            discount = BigDecimal("680"),
            cashPaid = BigDecimal("60000"),
            khataAmount = BigDecimal("50500"),
            canSubmit = true,
        ),
        onBack = {},
        onChooseCustomer = {},
        onOpenCategories = {},
        onSelectCategory = {},
        onOpenCalculator = {},
        onSaveRequested = {},
    )
}
