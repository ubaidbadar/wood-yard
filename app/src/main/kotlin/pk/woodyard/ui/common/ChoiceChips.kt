package pk.woodyard.ui.common

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import pk.woodyard.R
import pk.woodyard.domain.model.ExpenseCategory
import pk.woodyard.domain.model.PaymentMethod
import pk.woodyard.ui.components.YardChip
import pk.woodyard.ui.components.YardSectionLabel
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

/** A scrolling row of single-choice chips for a small fixed set of values. */
@Composable
fun <T> YardChoiceRow(
    label: String,
    options: List<T>,
    selected: T,
    optionLabel: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
        YardSectionLabel(text = label)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            options.forEach { option ->
                YardChip(text = optionLabel(option), selected = option == selected, onClick = { onSelect(option) })
            }
        }
    }
}

@Composable
fun YardPaymentMethodRow(selected: PaymentMethod, onSelect: (PaymentMethod) -> Unit) {
    YardChoiceRow(
        label = stringResource(R.string.field_payment_method),
        options = PaymentMethod.entries,
        selected = selected,
        optionLabel = { it.label() },
        onSelect = onSelect,
    )
}

@Composable
fun YardExpenseCategoryRow(selected: ExpenseCategory, onSelect: (ExpenseCategory) -> Unit) {
    YardChoiceRow(
        label = stringResource(R.string.field_expense_category),
        options = ExpenseCategory.entries,
        selected = selected,
        optionLabel = { it.label() },
        onSelect = onSelect,
    )
}

@Composable
fun FieldHint(text: String) {
    Text(
        text = text,
        style = YardTypeScale.small,
        color = YardColors.Muted,
    )
}
