package pk.woodyard.ui.common

import androidx.compose.runtime.Composable
import pk.woodyard.core.form.FormState
import pk.woodyard.core.text.asString

/** The error text of one field, resolved to the current language, or null when the field is valid. */
@Composable
fun <V, F : Enum<F>> FormState<V, F>.error(field: F): String? = errorOf(field)?.asString()
