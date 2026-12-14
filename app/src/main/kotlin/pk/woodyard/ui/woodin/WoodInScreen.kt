package pk.woodyard.ui.woodin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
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
import pk.woodyard.ui.components.YardAdaptiveFieldPair
import pk.woodyard.ui.components.YardBottomActionBar
import pk.woodyard.ui.components.YardCard
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardIconTone
import pk.woodyard.ui.components.YardInfoBanner
import pk.woodyard.ui.components.YardInputField
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardScrollablePage
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardWoodArtwork
import pk.woodyard.ui.components.YardWoodArtworkType
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.model.WoodInScreenUiState
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

@Composable
fun WoodInScreen(
    state: WoodInScreenUiState,
    onBack: () -> Unit,
    onChooseSupplier: () -> Unit,
    onChooseWood: () -> Unit,
    onMeasureWood: () -> Unit,
    onPhotoRequested: () -> Unit,
    onSaveRequested: () -> Unit,
) {
    val buyingRateState = rememberTextFieldState(
        initialText = state.buyingRatePerCft?.toPlainString().orEmpty(),
    )
    val transportState = rememberTextFieldState(
        initialText = state.transportAndLoading?.toPlainString().orEmpty(),
    )
    val vehicleState = rememberTextFieldState(initialText = state.vehicleNumber.orEmpty())
    val paidState = rememberTextFieldState(initialText = state.paidNow?.toPlainString().orEmpty())

    YardScrollablePage(
        bottomContent = {
            YardBottomActionBar {
                YardPrimaryButton(
                    text = "Save and add to stock",
                    onClick = onSaveRequested,
                    enabled = state.canSubmit,
                    leadingIcon = YardIcon.CHECK,
                )
            }
        },
    ) {
        pk.woodyard.ui.components.YardBackHeader(
            title = "Wood in",
            onBack = onBack,
        )
        if (state.quantityCft != null) {
            YardInfoBanner(
                text = "Measurement ready: " + YardFormatters.cubicFeet(state.quantityCft),
                icon = YardIcon.SCALE,
            )
        }

        YardCard {
            if (state.supplierName == null) {
                Text("Supplier", style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                Text(
                    "Choose the supplier to record their advance and current balance.",
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                )
                YardSecondaryButton(
                    text = "Choose supplier",
                    onClick = onChooseSupplier,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
                ) {
                    YardIconBadgeForSupplier()
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.supplierName, style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                        Text(
                            "Supplier · advance " +
                                (state.supplierAdvance?.let(YardFormatters::money) ?: "—"),
                            style = YardTypeScale.small,
                            color = YardColors.Muted,
                        )
                    }
                    Text(
                        "Change",
                        modifier = Modifier.clickable(onClick = onChooseSupplier),
                        style = YardTypeScale.bodySemibold,
                        color = YardColors.Primary,
                    )
                }
            }
        }

        if (state.woodName == null || state.woodArtwork == null) {
            YardEmptyState(
                title = "Choose wood",
                message = "Select the type and log measurements for this delivery.",
                actionText = "Choose wood",
                onAction = onChooseWood,
                icon = YardIcon.LAYERS,
            )
        } else {
            YardCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
                ) {
                    YardWoodArtwork(
                        type = state.woodArtwork,
                        modifier = Modifier.size(width = 88.dp, height = 80.dp),
                        contentDescription = state.woodName,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(state.woodName, style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                        Text(
                            state.logDescription.orEmpty(),
                            style = YardTypeScale.small,
                            color = YardColors.Muted,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            state.quantityCft?.let(YardFormatters::cubicFeet) ?: "—",
                            style = YardTypeScale.headingBold,
                            color = YardColors.Ink,
                        )
                        Text(
                            "Measure",
                            modifier = Modifier.clickable(onClick = onMeasureWood),
                            style = YardTypeScale.smallMedium,
                            color = YardColors.Primary,
                        )
                    }
                }
            }
        }

        YardAdaptiveFieldPair(
            first = {
                YardInputField(
                    label = "Buying rate per CFT",
                    state = buyingRateState,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            },
            second = {
                YardInputField(
                    label = "Transport and loading",
                    state = transportState,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
            },
        )

        YardAdaptiveFieldPair(
            first = {
                YardInputField(
                    label = "Vehicle number",
                    state = vehicleState,
                )
            },
            second = {
                YardSecondaryButton(
                    text = "Photo of load",
                    onClick = onPhotoRequested,
                    enabled = false,
                    leadingIcon = YardIcon.FILE,
                )
            },
        )

        YardCard {
            YardAmountRow(
                label = "Wood · " +
                    (state.quantityCft?.let(YardFormatters::cubicFeet) ?: "—") +
                    " × " +
                    (state.buyingRatePerCft?.let(YardFormatters::money) ?: "—"),
                value = state.woodAmount?.let(YardFormatters::money) ?: "—",
            )
            YardAmountRow(
                label = "Advance adjusted",
                value = state.adjustedAdvance?.let { YardFormatters.money(it.negate()) } ?: "—",
                tone = pk.woodyard.ui.components.YardAmountTone.AMBER,
            )
            YardAmountRow(
                label = "Paid now to supplier",
                value = state.paidNow?.let { YardFormatters.money(it.negate()) } ?: "—",
            )
            androidx.compose.material3.HorizontalDivider(color = YardColors.CardBorder)
            YardAmountRow(
                label = "You still owe",
                value = state.outstanding?.let(YardFormatters::money) ?: "—",
                tone = pk.woodyard.ui.components.YardAmountTone.AMBER,
                emphasized = true,
            )
            YardInputField(
                label = "Paid now (Rs)",
                state = paidState,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        }

        if (state.landedRatePerCft != null) {
            YardInfoBanner(
                text = "Real cost with transport: " +
                    YardFormatters.money(state.landedRatePerCft) +
                    " per CFT",
                icon = YardIcon.SHIELD,
            )
        }
    }
}

@Composable
private fun YardIconBadgeForSupplier() {
    pk.woodyard.ui.components.YardIconBadge(
        icon = YardIcon.TRUCK,
        tone = YardIconTone.AMBER,
        size = 56.dp,
    )
}

@Preview(name = "Small phone 320dp", showBackground = true, widthDp = 320, heightDp = 720)
@Preview(name = "Large text 360dp", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f)
@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun WoodInScreenPreview() {
    WoodInScreen(
        state = WoodInScreenUiState(
            supplierName = "Rashid Timber",
            supplierAdvance = BigDecimal("20000"),
            woodName = "Kikar logs",
            woodArtwork = YardWoodArtworkType.KIKAR,
            logDescription = "12 logs · 10 ft · girth 48 in",
            quantityCft = BigDecimal("120"),
            buyingRatePerCft = BigDecimal("800"),
            transportAndLoading = BigDecimal("4000"),
            vehicleNumber = "FSD-4821",
            woodAmount = BigDecimal("96000"),
            adjustedAdvance = BigDecimal("20000"),
            paidNow = BigDecimal("50000"),
            outstanding = BigDecimal("26000"),
            landedRatePerCft = BigDecimal("833"),
            canSubmit = true,
        ),
        onBack = {},
        onChooseSupplier = {},
        onChooseWood = {},
        onMeasureWood = {},
        onPhotoRequested = {},
        onSaveRequested = {},
    )
}
