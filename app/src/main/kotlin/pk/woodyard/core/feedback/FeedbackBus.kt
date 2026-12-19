package pk.woodyard.core.feedback

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import pk.woodyard.core.text.UiText

/**
 * App-wide one-time messages (snackbars). ViewModels publish; the root screen is the only subscriber,
 * so a message survives the navigation that follows a save and is never replayed after rotation.
 */
class FeedbackBus {
    private val mutableMessages = MutableSharedFlow<UiText>(
        replay = 0,
        extraBufferCapacity = 8,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val messages: SharedFlow<UiText> = mutableMessages.asSharedFlow()

    fun show(message: UiText) {
        mutableMessages.tryEmit(message)
    }
}
