package pk.woodyard.core.action

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pk.woodyard.core.error.ErrorMessages
import pk.woodyard.core.text.UiText

sealed interface ActionState {
    data object Idle : ActionState
    data object Running : ActionState
    data object Succeeded : ActionState
    data class Failed(val error: UiText) : ActionState
}

/**
 * Runs one user-initiated suspend operation at a time and owns its Idle -> Running -> Succeeded/Failed lifecycle.
 * Screens never toggle loading flags themselves. A second call while running is ignored, so double taps
 * cannot save a purchase twice.
 *
 * Kotlin analogy: a `useMutation` hook whose `mutate` is a no-op while `isPending`.
 */
class ActionExecutor(private val scope: CoroutineScope) {
    private val lock = Any()
    private val mutableState = MutableStateFlow<ActionState>(ActionState.Idle)
    val state: StateFlow<ActionState> = mutableState.asStateFlow()

    val isRunning: Boolean get() = mutableState.value == ActionState.Running

    /** Returns false when another run is still in progress and this call was ignored. */
    fun execute(onSuccess: () -> Unit = {}, block: suspend () -> Unit): Boolean {
        synchronized(lock) {
            if (mutableState.value == ActionState.Running) return false
            mutableState.value = ActionState.Running
        }
        scope.launch {
            try {
                block()
                mutableState.value = ActionState.Succeeded
            } catch (cancelled: CancellationException) {
                mutableState.value = ActionState.Idle
                throw cancelled
            } catch (failure: Throwable) {
                mutableState.value = ActionState.Failed(ErrorMessages.from(failure))
                return@launch
            }
            onSuccess()
        }
        return true
    }

    fun reset() {
        synchronized(lock) {
            if (mutableState.value != ActionState.Running) mutableState.value = ActionState.Idle
        }
    }
}
