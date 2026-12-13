package pk.woodyard.ui.categories

import pk.woodyard.ui.theme.YardSizes
import pk.woodyard.ui.components.YardScrollBody
import pk.woodyard.ui.components.YardScreen
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import pk.woodyard.ui.components.YardInfoBanner
import pk.woodyard.ui.components.YardInputField
import pk.woodyard.ui.components.YardPageHeader
import pk.woodyard.ui.components.YardPhotoActionButton
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardStickyFooter
import pk.woodyard.ui.components.YardUnitSelector
import pk.woodyard.ui.components.YardWoodArtwork
import pk.woodyard.ui.components.YardWoodType
import pk.woodyard.ui.forms.YardFormState
import pk.woodyard.ui.model.CategoryFormValues
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing

@Composable
internal fun EditCategoryScreen(
    formKey: String,
    initialValues: CategoryFormValues,
    appearance: YardWoodType,
    onBack: () -> Unit,
    onPhoto: () -> Unit,
    onRateHistory: () -> Unit,
    onSave: suspend (CategoryFormValues) -> Result<Unit>,
) {
    val form = rememberSaveable(formKey, saver = categoryFormSaver()) {
        YardFormState(initialValues, ::validateCategory)
    }
    val scope = rememberCoroutineScope()
    val values = form.values

    YardScreen {
        YardScrollBody {
            Spacer(Modifier.height(6.dp))
            YardPageHeader(title = "Edit category", onBack = onBack)
            Spacer(Modifier.height(12.dp))
            Box {
                YardWoodArtwork(
                    type = appearance,
                    modifier = Modifier.fillMaxWidth().height(170.dp),
                    cornerRadius = 28.dp,
                )
                YardPhotoActionButton(
                    label = "Change photo",
                    onClick = onPhoto,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            YardInputField(
                label = "Name",
                value = values.name,
                onValueChange = { form.update { current -> current.copy(name = it) } },
                textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                minHeight = YardSizes.InputHeight,
                error = form.fieldErrors[CategoryField.Name],
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                YardUnitSelector(
                    label = "Unit",
                    value = values.unit,
                    options = listOf("CFT", "Maund", "Piece"),
                    onValueChange = { form.update { current -> current.copy(unit = it) } },
                    modifier = Modifier.weight(1f),
                )
                YardInputField(
                    label = "Low stock alert",
                    value = values.lowStockThreshold,
                    onValueChange = { form.update { current -> current.copy(lowStockThreshold = it.digitsAndDecimal()) } },
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Decimal,
                    textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    minHeight = YardSizes.InputHeight,
                    error = form.fieldErrors[CategoryField.LowStockThreshold],
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                YardInputField(
                    label = "Buying rate",
                    value = values.buyingRate,
                    onValueChange = { form.update { current -> current.copy(buyingRate = it.digitsOnly()) } },
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    minHeight = YardSizes.InputHeight,
                    error = form.fieldErrors[CategoryField.BuyingRate],
                )
                YardInputField(
                    label = "Selling rate",
                    value = values.sellingRate,
                    onValueChange = { form.update { current -> current.copy(sellingRate = it.digitsOnly()) } },
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    minHeight = YardSizes.InputHeight,
                    error = form.fieldErrors[CategoryField.SellingRate],
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                YardInputField(
                    label = "Wholesale rate",
                    value = values.wholesaleRate,
                    onValueChange = { form.update { current -> current.copy(wholesaleRate = it.digitsOnly()) } },
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    minHeight = YardSizes.InputHeight,
                    error = form.fieldErrors[CategoryField.WholesaleRate],
                )
                YardInputField(
                    label = "Lowest allowed",
                    value = values.lowestAllowedRate,
                    onValueChange = { form.update { current -> current.copy(lowestAllowedRate = it.digitsOnly()) } },
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    minHeight = YardSizes.InputHeight,
                    error = form.fieldErrors[CategoryField.LowestAllowedRate],
                )
            }
            Spacer(Modifier.height(14.dp))
            YardInfoBanner("New rates apply to new bills only. Old bills do not change.")
            Spacer(Modifier.height(12.dp))
            YardSecondaryButton(
                text = "See rate history",
                onClick = onRateHistory,
                icon = Icons.Outlined.History,
            )
            if (form.formError != null) {
                Spacer(Modifier.height(8.dp))
                Text(form.formError.orEmpty(), color = YardColors.Red, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(18.dp))
        }
        YardStickyFooter {
            YardPrimaryButton(
                text = if (form.isSubmitting) "Saving…" else "Save category",
                onClick = { scope.launch { form.submit(onSave) } },
                enabled = !form.isSubmitting,
                icon = Icons.Outlined.Save,
            )
        }
    }
}

private fun String.digitsOnly(): String = filter(Char::isDigit)
private fun String.digitsAndDecimal(): String {
    val filtered = filter { it.isDigit() || it == '.' }
    val firstDot = filtered.indexOf('.')
    return if (firstDot < 0) filtered else filtered.take(firstDot + 1) + filtered.drop(firstDot + 1).replace(".", "")
}
