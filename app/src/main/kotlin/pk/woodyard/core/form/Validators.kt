package pk.woodyard.core.form

import pk.woodyard.R
import pk.woodyard.core.text.UiText
import pk.woodyard.core.text.uiText
import pk.woodyard.domain.calc.PhoneNumbers
import pk.woodyard.domain.rules.Inputs

/** Reusable field checks. Each returns an error text, or null when the value is acceptable. */
object Validators {
    fun required(value: String): UiText? =
        if (value.isBlank()) uiText(R.string.error_required) else null

    fun email(value: String): UiText? = when {
        value.isBlank() -> uiText(R.string.error_required)
        !EMAIL_PATTERN.matches(value.trim()) -> uiText(R.string.error_email_invalid)
        else -> null
    }

    fun password(value: String): UiText? = when {
        value.isEmpty() -> uiText(R.string.error_required)
        value.length < MIN_PASSWORD_LENGTH -> uiText(R.string.error_password_short, MIN_PASSWORD_LENGTH)
        else -> null
    }

    /** A phone number is optional unless [required] is set; when present it must look like a real number. */
    fun phone(value: String, required: Boolean = false): UiText? = when {
        value.isBlank() -> if (required) uiText(R.string.error_required) else null
        !PhoneNumbers.isValid(value) -> uiText(R.string.error_phone_invalid)
        else -> null
    }

    /** Whole number field that must be greater than zero (amounts, rates). */
    fun positiveNumber(value: String): UiText? {
        val parsed = Inputs.wholeNumber(value) ?: return uiText(R.string.error_number_invalid)
        return if (parsed <= 0L) uiText(R.string.error_must_be_positive) else null
    }

    /** Whole number field where empty means zero. */
    fun optionalNumber(value: String): UiText? =
        if (Inputs.wholeNumber(value) == null) uiText(R.string.error_number_invalid) else null

    /** Munn and kg fields together must form a weight above zero. */
    fun positiveWeight(munn: String, kg: String): UiText? {
        val weight = Inputs.weight(munn, kg) ?: return uiText(R.string.error_number_invalid)
        return if (weight.kg <= 0L) uiText(R.string.error_weight_required) else null
    }

    fun <F : Enum<F>> collect(vararg checks: Pair<F, UiText?>): Map<F, UiText> {
        val result = LinkedHashMap<F, UiText>()
        checks.forEach { (field, error) -> if (error != null) result[field] = error }
        return result
    }

    const val MIN_PASSWORD_LENGTH = 8
    private val EMAIL_PATTERN = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
}
