package pk.woodyard.core.text

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * Text produced outside the UI (ViewModels, domain rules) that still has to follow the app language.
 * Kotlin analogy: an i18n message key plus its parameters, resolved only when it is rendered.
 */
sealed interface UiText {
    data class Resource(@StringRes val id: Int, val args: List<Any> = emptyList()) : UiText
    data class Plain(val value: String) : UiText
}

fun uiText(@StringRes id: Int, vararg args: Any): UiText = UiText.Resource(id, args.toList())

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Plain -> value
    is UiText.Resource -> stringResource(id, *args.toTypedArray())
}

fun UiText.resolve(context: Context): String = when (this) {
    is UiText.Plain -> value
    is UiText.Resource -> context.getString(id, *args.toTypedArray())
}
