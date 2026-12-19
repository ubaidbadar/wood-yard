package pk.woodyard.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import pk.woodyard.R
import pk.woodyard.core.action.ActionExecutor
import pk.woodyard.core.feedback.FeedbackBus
import pk.woodyard.core.form.FormController
import pk.woodyard.core.form.Validators
import pk.woodyard.core.text.UiText
import pk.woodyard.core.text.uiText
import pk.woodyard.data.AuthRepository

enum class SignInField { EMAIL, PASSWORD }

data class SignInValues(val email: String = "", val password: String = "")

class SignInViewModel(private val auth: AuthRepository) : ViewModel() {
    val form = FormController<SignInValues, SignInField>(
        initial = SignInValues(),
        validate = { values ->
            Validators.collect(
                SignInField.EMAIL to Validators.email(values.email),
                SignInField.PASSWORD to Validators.required(values.password),
            )
        },
        executor = ActionExecutor(viewModelScope),
    )

    /** Signing in changes the auth state, which swaps the whole app to the signed-in screens. */
    fun submit() {
        form.submit { values -> auth.signIn(values.email, values.password) }
    }
}

enum class CreateAccountField { NAME, EMAIL, PASSWORD, CONFIRM }

data class CreateAccountValues(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirm: String = "",
)

class CreateAccountViewModel(private val auth: AuthRepository) : ViewModel() {
    val form = FormController<CreateAccountValues, CreateAccountField>(
        initial = CreateAccountValues(),
        validate = { values -> validateCreateAccount(values) },
        executor = ActionExecutor(viewModelScope),
    )

    fun submit() {
        form.submit { values -> auth.createAccount(values.name, values.email, values.password) }
    }
}

internal fun validateCreateAccount(values: CreateAccountValues): Map<CreateAccountField, UiText> =
    Validators.collect(
        CreateAccountField.NAME to Validators.required(values.name),
        CreateAccountField.EMAIL to Validators.email(values.email),
        CreateAccountField.PASSWORD to Validators.password(values.password),
        CreateAccountField.CONFIRM to
            if (values.confirm != values.password) uiText(R.string.error_passwords_differ) else null,
    )

enum class ForgotField { EMAIL }

data class ForgotValues(val email: String = "")

class ForgotPasswordViewModel(
    private val auth: AuthRepository,
    private val feedback: FeedbackBus,
) : ViewModel() {
    val form = FormController<ForgotValues, ForgotField>(
        initial = ForgotValues(),
        validate = { values -> Validators.collect(ForgotField.EMAIL to Validators.email(values.email)) },
        executor = ActionExecutor(viewModelScope),
    )

    fun submit(onSent: () -> Unit) {
        form.submit(
            onSuccess = {
                feedback.show(uiText(R.string.auth_reset_sent))
                onSent()
            },
        ) { values -> auth.sendPasswordReset(values.email) }
    }
}
