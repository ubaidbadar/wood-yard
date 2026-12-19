package pk.woodyard.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import pk.woodyard.R
import pk.woodyard.domain.rules.Inputs
import pk.woodyard.ui.components.YardLargeNumberField
import pk.woodyard.ui.components.YardTextField
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

private val NumberKeyboard = KeyboardOptions(keyboardType = KeyboardType.Number)

/** Whole-rupee amount with thousands separators. The value held by the form stays plain digits. */
@Composable
fun YardMoneyField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    large: Boolean = false,
    enabled: Boolean = true,
) {
    if (large) {
        YardLargeNumberField(
            label = label,
            value = value,
            onValueChange = { onValueChange(Inputs.digitsOnly(it)) },
            modifier = modifier,
            placeholder = "0",
            keyboardOptions = NumberKeyboard,
            errorMessage = errorMessage,
            enabled = enabled,
            visualTransformation = ThousandsTransformation,
        )
    } else {
        YardTextField(
            label = label,
            value = value,
            onValueChange = { onValueChange(Inputs.digitsOnly(it)) },
            modifier = modifier,
            placeholder = "0",
            keyboardOptions = NumberKeyboard,
            errorMessage = errorMessage,
            enabled = enabled,
            visualTransformation = ThousandsTransformation,
        )
    }
}

/** Weight typed as whole munn plus loose kg, matching how sawdust is actually weighed and quoted. */
@Composable
fun YardWeightFields(
    munn: String,
    kg: String,
    onMunnChange: (String) -> Unit,
    onKgChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    enabled: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(YardSpacing.xs),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            YardTextField(
                label = stringResource(R.string.field_munn),
                value = munn,
                onValueChange = { onMunnChange(Inputs.digitsOnly(it)) },
                modifier = Modifier.weight(1f),
                placeholder = "0",
                keyboardOptions = NumberKeyboard,
                isError = errorMessage != null,
                enabled = enabled,
                visualTransformation = ThousandsTransformation,
            )
            YardTextField(
                label = stringResource(R.string.field_kg),
                value = kg,
                onValueChange = { onKgChange(Inputs.digitsOnly(it)) },
                modifier = Modifier.weight(1f),
                placeholder = "0",
                keyboardOptions = NumberKeyboard,
                isError = errorMessage != null,
                enabled = enabled,
            )
        }
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = YardTypeScale.notice,
                color = YardColors.DestructiveContent,
            )
        }
    }
}
