package pk.woodyard.core.error

import pk.woodyard.R
import pk.woodyard.core.text.UiText
import pk.woodyard.core.text.uiText
import kotlinx.coroutines.CancellationException

/** A failure whose message is already safe and localized for the user. */
class AppException(val text: UiText, cause: Throwable? = null) : Exception(cause)

/** The one place that turns any throwable into text for the user. */
object ErrorMessages {
    fun from(throwable: Throwable): UiText = when (throwable) {
        is AppException -> throwable.text
        else -> uiText(R.string.error_unknown)
    }

    /** Rethrows coroutine cancellation so callers never report it as a failure. */
    fun rethrowIfCancelled(throwable: Throwable) {
        if (throwable is CancellationException) throw throwable
    }
}
