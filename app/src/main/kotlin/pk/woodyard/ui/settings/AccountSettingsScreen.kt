package pk.woodyard.ui.settings

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import pk.woodyard.R
import pk.woodyard.core.action.ActionExecutor
import pk.woodyard.core.form.FormController
import pk.woodyard.core.form.Validators
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.data.AuthRepository
import pk.woodyard.data.AuthState
import pk.woodyard.ui.common.YardConfirmDialog
import pk.woodyard.ui.common.YardPasswordField
import pk.woodyard.ui.common.YardSaveBar
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.error
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardSurfaceCard
import pk.woodyard.ui.components.YardWarningNotice
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardTypeScale

class AccountViewModel(private val auth: AuthRepository) : ViewModel() {
    val authState = auth.state
    private val executor = ActionExecutor(viewModelScope)

    /** Signing out flips the auth state, which swaps the app back to the signed-out screens. */
    fun signOut() {
        executor.execute { auth.signOut() }
    }
}

@Composable
fun AccountSettingsScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, _ -> AccountViewModel(checkNotNull(app.auth)) }
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    var confirmSignOut by rememberSaveable { mutableStateOf(false) }

    YardScreen(title = stringResource(R.string.settings_account_title), onBack = nav::back) {
        val signedIn = authState as? AuthState.SignedIn
        YardSurfaceCard {
            Text(text = signedIn?.displayName.orEmpty(), style = YardTypeScale.bodySemibold, color = YardColors.Ink)
            Text(text = signedIn?.email.orEmpty(), style = YardTypeScale.small, color = YardColors.Muted)
        }
        YardSecondaryButton(
            text = stringResource(R.string.account_sign_out),
            onClick = { confirmSignOut = true },
            leadingIcon = YardIcon.LOCK,
        )
        YardSecondaryButton(
            text = stringResource(R.string.account_delete),
            onClick = nav::deleteAccount,
            leadingIcon = YardIcon.TRASH,
        )
    }
    if (confirmSignOut) {
        YardConfirmDialog(
            title = stringResource(R.string.account_sign_out_title),
            message = stringResource(R.string.account_sign_out_message),
            confirmText = stringResource(R.string.account_sign_out),
            onConfirm = {
                confirmSignOut = false
                viewModel.signOut()
            },
            onDismiss = { confirmSignOut = false },
        )
    }
}

enum class DeleteField { PASSWORD }

data class DeleteValues(val password: String = "")

class DeleteAccountViewModel(private val auth: AuthRepository) : ViewModel() {
    val form = FormController<DeleteValues, DeleteField>(
        initial = DeleteValues(),
        validate = { values -> Validators.collect<DeleteField>(DeleteField.PASSWORD to Validators.required(values.password)) },
        executor = ActionExecutor(viewModelScope),
    )

    /** On success the account no longer exists, so the auth state changes and the app returns to sign-in. */
    fun delete() {
        form.submit { values -> auth.deleteAccount(values.password) }
    }
}

@Composable
fun DeleteAccountScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, _ -> DeleteAccountViewModel(checkNotNull(app.auth)) }
    val state by viewModel.form.state.collectAsStateWithLifecycle()
    val action by viewModel.form.action.collectAsStateWithLifecycle()
    var confirm by rememberSaveable { mutableStateOf(false) }

    YardScreen(
        title = stringResource(R.string.account_delete),
        onBack = nav::back,
        bottomBar = {
            YardSaveBar(
                text = stringResource(R.string.account_delete_action),
                action = action,
                onClick = { confirm = true },
                leadingIcon = YardIcon.TRASH,
            )
        },
    ) {
        YardWarningNotice(text = stringResource(R.string.account_delete_warning))
        YardPasswordField(
            label = stringResource(R.string.field_password),
            value = state.values.password,
            onValueChange = { text -> viewModel.form.update { it.copy(password = text) } },
            errorMessage = state.error(DeleteField.PASSWORD),
        )
    }
    if (confirm) {
        YardConfirmDialog(
            title = stringResource(R.string.account_delete_confirm_title),
            message = stringResource(R.string.account_delete_confirm_message),
            confirmText = stringResource(R.string.account_delete_action),
            destructive = true,
            onConfirm = {
                confirm = false
                viewModel.delete()
            },
            onDismiss = { confirm = false },
        )
    }
}
