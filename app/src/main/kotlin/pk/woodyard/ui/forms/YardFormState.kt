package pk.woodyard.ui.forms

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import kotlinx.coroutines.CancellationException

/**
 * One typed owner for a form's values, field errors, validation and submission guard.
 * The form model is saved by a feature-specific saver; validation and in-flight work are transient.
 */
internal class YardFormState<T : Any, F : Enum<F>>(
    initialValues: T,
    private val validateValues: (T) -> Map<F, String>,
) {
    var values by mutableStateOf(initialValues)
        private set

    var fieldErrors by mutableStateOf(emptyMap<F, String>())
        private set

    var formError by mutableStateOf<String?>(null)
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    fun update(transform: (T) -> T) {
        values = transform(values)
        fieldErrors = emptyMap()
        formError = null
    }

    fun validate(): Boolean {
        fieldErrors = validateValues(values)
        formError = null
        return fieldErrors.isEmpty()
    }

    fun reset(initialValues: T) {
        values = initialValues
        fieldErrors = emptyMap()
        formError = null
        isSubmitting = false
    }

    suspend fun submit(operation: suspend (T) -> Result<Unit>): Boolean {
        if (isSubmitting || !validate()) return false
        isSubmitting = true
        return try {
            operation(values).fold(
                onSuccess = {
                    formError = null
                    true
                },
                onFailure = { error ->
                    formError = error.message ?: "Could not complete this action."
                    false
                },
            )
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            formError = error.message ?: "Could not complete this action."
            false
        } finally {
            isSubmitting = false
        }
    }
}

internal fun <T : Any, F : Enum<F>> yardFormSaver(
    saveValues: (T) -> List<String>,
    restoreValues: (List<String>) -> T,
    validator: (T) -> Map<F, String>,
): Saver<YardFormState<T, F>, List<String>> = listSaver(
    save = { form -> saveValues(form.values) },
    restore = { savedValues -> YardFormState(restoreValues(savedValues), validator) },
)
