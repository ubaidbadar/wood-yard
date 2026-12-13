package pk.woodyard.ui.sale

import pk.woodyard.ui.forms.digitsOnly
import pk.woodyard.ui.forms.decimalOnly
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pk.woodyard.ui.components.*
import pk.woodyard.ui.forms.YardFormState
import pk.woodyard.ui.model.WoodCategoryUi
import pk.woodyard.ui.model.WoodUnit
import pk.woodyard.ui.theme.*

@Composable
internal fun NewSaleScreen(
    categories: List<WoodCategoryUi>,
    form: YardFormState<SaleDraft, SaleField>,
    onBack: () -> Unit,
    onCalculate: (String) -> Unit,
    onChangeCustomer: () -> Unit,
    onSaveSale: () -> Unit,
) {
    val draft = form.values
    val receipt = draft.receipt(categories)
    YardScreen {
        YardScrollBody {
            Spacer(Modifier.height(YardSpacing.Compact))
            YardPageHeader("New sale", onBack)
            Spacer(Modifier.height(YardSpacing.Section))
            YardPartyCard(
                title = "Aslam Furniture",
                subtitle = "Wholesale · old balance ${formatRupees(receipt.oldBalance)}",
                leading = {
                    Surface(modifier = Modifier.size(YardSizes.TouchTarget), color = YardColors.Mint, shape = CircleShape) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("AF", color = YardColors.Primary, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                },
                trailing = { TextButton(onClick = onChangeCustomer) { Text("Change") } },
            )
            Spacer(Modifier.height(YardSpacing.Item))
            categories.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.Compact)) {
                    row.forEach { category ->
                        val selected = category.id in draft.quantities
                        Surface(
                            modifier = Modifier.weight(1f).clickable {
                                form.update { current ->
                                    current.copy(quantities = if (selected) current.quantities - category.id
                                        else current.quantities + (category.id to "1"))
                                }
                            },
                            color = if (category.isLowStock) YardColors.LowStockSurface else YardColors.Surface,
                            shape = YardShapes.Card,
                            border = if (selected) BorderStroke(2.dp, YardColors.Primary) else null,
                        ) {
                            Column(Modifier.padding(YardSpacing.Compact), horizontalAlignment = Alignment.CenterHorizontally) {
                                YardWoodArtwork(category.appearance, Modifier.fillMaxWidth().height(48.dp))
                                Text(category.name, style = YardType.actionLabel(), textAlign = TextAlign.Center)
                                if (category.isLowStock) Text("Low stock", color = YardColors.LowStockText, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(YardSpacing.Compact))
            }
            categories.filter { it.id in draft.quantities }.forEach { category ->
                val quantity = draft.quantities.getValue(category.id)
                val line = SaleLine(category.name, quantity, category.unit.suffix, category.wholesaleRate)
                YardCard {
                    YardAmountRow(category.name, formatRupees(line.amount), emphasized = true)
                    Spacer(Modifier.height(YardSpacing.Item))
                    Row(horizontalArrangement = Arrangement.spacedBy(YardSpacing.Compact)) {
                        YardInputField(
                            label = "Quantity (${category.unit.suffix})",
                            value = quantity,
                            onValueChange = { value ->
                                val normalized = value.decimalOnly().take(10)
                                if (normalized.count { it == '.' } <= 1) {
                                    form.update { it.copy(quantities = it.quantities + (category.id to normalized)) }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            keyboardType = KeyboardType.Decimal,
                        )
                        YardReadOnlyField("Rate per ${category.unit.suffix}", formatAmount(line.rate), Modifier.weight(1f))
                    }
                    if (category.unit == WoodUnit.Cft) {
                        TextButton(onClick = { onCalculate(category.id) }) {
                            Icon(Icons.Outlined.Straighten, contentDescription = null)
                            Spacer(Modifier.width(YardSpacing.Compact))
                            Text("Measure")
                        }
                    }
                    Text("Normal rate: ${formatRupees(category.sellingRate)}", color = YardColors.Muted, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(YardSpacing.Item))
            }
            YardCard {
                YardAmountRow("Wood", formatRupees(receipt.subtotal))
                Spacer(Modifier.height(YardSpacing.Compact))
                YardAmountRow("Loading and transport", "+ ${formatRupees(receipt.transport)}", icon = Icons.Outlined.LocalShipping)
                Spacer(Modifier.height(YardSpacing.Compact))
                YardAmountRow("Discount", "– ${formatRupees(receipt.discount)}", icon = Icons.Outlined.LocalOffer)
                Spacer(Modifier.height(YardSpacing.Item))
                YardDivider()
                Spacer(Modifier.height(YardSpacing.Item))
                YardInputField(
                    label = "Paid now (cash)", value = draft.paid,
                    onValueChange = { input -> form.update { it.copy(paid = input.digitsOnly().take(12)) } },
                    keyboardType = KeyboardType.Number, error = form.fieldErrors[SaleField.Paid],
                )
                Spacer(Modifier.height(YardSpacing.Item))
                YardAmountRow("Goes to khata", formatRupees(receipt.remaining.coerceAtLeast(0)), emphasized = true, color = YardColors.Brown)
                form.fieldErrors[SaleField.Quantity]?.let { Text(it, color = YardColors.Red, style = MaterialTheme.typography.bodyMedium) }
                form.formError?.let { Text(it, color = YardColors.Red, style = MaterialTheme.typography.bodyMedium) }
            }
            Spacer(Modifier.height(YardSpacing.Section))
        }
        YardStickyFooter {
            YardPrimaryButton("Save sale · ${formatRupees(receipt.total)}", onSaveSale, icon = Icons.Outlined.Check,
                enabled = !form.isSubmitting && draft.quantities.isNotEmpty())
        }
    }
}
