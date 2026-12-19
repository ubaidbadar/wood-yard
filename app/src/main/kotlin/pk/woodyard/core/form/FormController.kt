package pk.woodyard.core.form

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import pk.woodyard.core.action.ActionExecutor
import pk.woodyard.core.action.ActionState
import pk.woodyard.core.text.UiText

/**
 * Immutable snapshot of a form.
 * [errors] is empty until the first submit attempt, then follows every edit so stale errors disappear.
 */
data class FormState<V, F : Enum<F>>(
    val values: V,
    val errors: Map<F, UiText>,
    val isDirty: Boolean,
) {
    fun errorOf(field: F): UiText? = errors[field]
}

/**
 * One controller per independently editable form, owned by the screen's ViewModel.
 * It owns values, validation, dirty tracking and submission; the submit operation runs through the shared
 * [ActionExecutor], so loading, failure and duplicate-submit protection are identical on every screen.
 *
 * Kotlin analogy: `react-hook-form` + `useMutation` combined, with typed field names instead of strings.
 */
class FormController<V, F : Enum<F>>(
    private val initial: V,
    private val validate: (V) -> Map<F, UiText>,
    private val executor: ActionExecutor,
) {
    private val mutableState = MutableStateFlow(FormState<V, F>(initial, emptyMap(), isDirty = false))
    val state: StateFlow<FormState<V, F>> = mutableState.asStateFlow()

    /** Mirrors the submit operation so buttons and notices read the same single state. */
    val action: StateFlow<ActionState> = executor.state

    private var submitAttempted = false

    val values: V get() = mutableState.value.values

    /** Applies [transform] to the current values. */
    fun update(transform: (V) -> V) {
        mutableState.update { current ->
            val next = transform(current.values)
            FormState(
                values = next,
                errors = if (submitAttempted) validate(next) else emptyMap(),
                isDirty = next != initial,
            )
        }
    }

    /** Replaces all values, for example when an edit screen finishes loading the record. Clears errors. */
    fun load(values: V) {
        submitAttempted = false
        executor.reset()
        mutableState.value = FormState(values, emptyMap(), isDirty = false)
    }

    /**
     * Validates a snapshot and, when valid, runs [block] with that same snapshot.
     * Returns false when validation failed or a previous submit is still running.
     */
    fun submit(onSuccess: () -> Unit = {}, block: suspend (V) -> Unit): Boolean {
        val snapshot = mutableState.value.values
        val errors = validate(snapshot)
        submitAttempted = true
        mutableState.update { it.copy(errors = errors) }
        if (errors.isNotEmpty()) return false
        return executor.execute(onSuccess = onSuccess) { block(snapshot) }
    }
}
