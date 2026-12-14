package pk.woodyard.ui.categories

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import pk.woodyard.ui.components.YardAdaptiveFieldPair
import pk.woodyard.ui.components.YardBottomActionBar
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardInfoBanner
import pk.woodyard.ui.components.YardInputField
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardScrollablePage
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardSegmentedControl
import pk.woodyard.ui.components.YardWoodArtwork
import pk.woodyard.ui.components.YardWoodArtworkType
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.model.CategoryEditorUiState
import pk.woodyard.ui.model.WoodCategoryUiModel
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardTypeScale

@Composable
fun EditCategoryScreen(
    state: CategoryEditorUiState,
    onBack: () -> Unit,
    onPhotoRequested: () -> Unit,
    onRateHistoryRequested: () -> Unit,
    onSaveRequested: () -> Unit,
) {
    val category = state.category
    val nameState = rememberTextFieldState(initialText = category?.name.orEmpty())
    val lowStockState = rememberTextFieldState(initialText = state.lowStockThreshold?.toPlainString().orEmpty())
    val buyingRateState = rememberTextFieldState(initialText = category?.buyingRate?.toPlainString().orEmpty())
    val sellingRateState = rememberTextFieldState(initialText = category?.sellingRate?.toPlainString().orEmpty())
    val wholesaleRateState = rememberTextFieldState(initialText = category?.wholesaleRate?.toPlainString().orEmpty())
    val lowestAllowedState = rememberTextFieldState(initialText = state.lowestAllowedRate?.toPlainString().orEmpty())
    var selectedUnitIndex by remember(category?.unit) {
        mutableIntStateOf(
            when (category?.unit?.lowercase()) {
                "munn", "maund" -> 1
                "kg" -> 2
                else -> 0
            },
        )
    }
    var showRateHistory by remember { mutableStateOf(false) }

    YardScrollablePage(
        bottomContent = {
            YardBottomActionBar {
                YardPrimaryButton(
                    text = "Save category",
                    onClick = onSaveRequested,
                    enabled = nameState.text.isNotBlank(),
                    leadingIcon = YardIcon.CHECK,
                )
            }
        },
    ) {
        pk.woodyard.ui.components.YardBackHeader(
            title = if (category == null) "New category" else "Edit category",
            onBack = onBack,
        )

        YardCard {
            if (category?.artwork != null) {
                YardWoodArtwork(
                    type = category.artwork,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp),
                    contentDescription = category.name,
                )
            } else {
                YardWoodArtwork(
                    type = YardWoodArtworkType.GENERIC,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp),
                    contentDescription = "Wood category preview",
                )
            }
            YardSecondaryButton(
                text = "Change photo",
                onClick = onPhotoRequested,
                enabled = false,
                leadingIcon = YardIcon.FILE,
            )
            YardInputField(
                label = "Name",
                state = nameState,
            )
            YardAdaptiveFieldPair(
                first = {
                    Column {
                        Text("Unit", style = YardTypeScale.smallMedium, color = YardColors.Muted)
                        YardSegmentedControl(
                            options = listOf("CFT", "Munn", "Kg"),
                            selectedIndex = selectedUnitIndex,
                            onSelectedIndexChange = { selectedUnitIndex = it },
                        )
                    }
                },
                second = {
                    YardInputField(
                        label = "Low stock alert",
                        state = lowStockState,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                },
            )
            YardAdaptiveFieldPair(
                first = {
                    YardInputField(
                        label = "Buying rate",
                        state = buyingRateState,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                },
                second = {
                    YardInputField(
                        label = "Selling rate",
                        state = sellingRateState,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                },
            )
            YardAdaptiveFieldPair(
                first = {
                    YardInputField(
                        label = "Wholesale rate",
                        state = wholesaleRateState,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                },
                second = {
                    YardInputField(
                        label = "Lowest allowed",
                        state = lowestAllowedState,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                },
            )
        }

        YardInfoBanner(
            text = "New rates apply to new bills only. Old bills do not change.",
            icon = YardIcon.SHIELD,
        )
        YardSecondaryButton(
            text = "See rate history",
            onClick = {
                showRateHistory = true
                onRateHistoryRequested()
            },
            leadingIcon = YardIcon.CLOCK,
        )
    }

    if (showRateHistory) {
        AlertDialog(
            onDismissRequest = { showRateHistory = false },
            title = { Text("Rate history", style = YardTypeScale.headingBold) },
            text = {
                Text(
                    if (state.hasRateHistory) {
                        "Rate history is available from the connected records."
                    } else {
                        "No saved rate changes are available yet.",
                    },
                    style = YardTypeScale.body,
                )
            },
            confirmButton = {
                TextButton(onClick = { showRateHistory = false }) {
                    Text("Done")
                }
            },
        )
    }
}

@Preview(name = "Small phone 320dp", showBackground = true, widthDp = 320, heightDp = 720)
@Preview(name = "Large text 360dp", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f)
@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun EditCategoryScreenPreview() {
    EditCategoryScreen(
        state = CategoryEditorUiState(
            category = WoodCategoryUiModel(
                id = "sheesham",
                name = "Sheesham planks",
                artwork = YardWoodArtworkType.SHEESHAM,
                unit = "CFT",
                buyingRate = BigDecimal("2900"),
                wholesaleRate = BigDecimal("4000"),
                sellingRate = BigDecimal("4200"),
            ),
            lowStockThreshold = BigDecimal("50"),
            lowestAllowedRate = BigDecimal("3800"),
        ),
        onBack = {},
        onPhotoRequested = {},
        onRateHistoryRequested = {},
        onSaveRequested = {},
    )
}
