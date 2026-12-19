package pk.woodyard.ui.common

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import pk.woodyard.R
import pk.woodyard.ui.components.YardIconButton
import pk.woodyard.ui.components.YardTextField
import pk.woodyard.ui.icons.YardIcon

/** Password input with a show/hide button, so a mistyped password can be spotted before submitting. */
@Composable
fun YardPasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    YardTextField(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        errorMessage = errorMessage,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingContent = {
            YardIconButton(
                icon = if (visible) YardIcon.LOCK else YardIcon.SHIELD,
                contentDescription = stringResource(if (visible) R.string.action_hide_password else R.string.action_show_password),
                onClick = { visible = !visible },
            )
        },
    )
}
