package pk.woodyard.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pk.woodyard.R
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.ui.common.YardPasswordField
import pk.woodyard.ui.common.YardSaveBar
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.error
import pk.woodyard.ui.components.YardIconBadge
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardTextField
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

@Composable
fun WelcomeScreen(
    onSignIn: () -> Unit,
    onCreateAccount: () -> Unit,
    onVerifyInvoice: () -> Unit,
    onChangeLanguage: () -> Unit,
) {
    YardScreen(title = "", scrollable = true) {
        Spacer(modifier = Modifier.height(YardSpacing.lg))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(YardSpacing.sm),
        ) {
            YardIconBadge(
                icon = YardIcon.SAW,
                containerColor = YardColors.PositiveContainer,
                contentColor = YardColors.PositiveContent,
                size = BRAND_BADGE_SIZE,
            )
            Text(
                text = stringResource(R.string.app_name),
                style = YardTypeScale.display,
                color = YardColors.Ink,
            )
            Text(
                text = stringResource(R.string.welcome_tagline),
                style = YardTypeScale.body,
                color = YardColors.Muted,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(YardSpacing.lg))
        YardPrimaryButton(text = stringResource(R.string.auth_sign_in), onClick = onSignIn)
        YardSecondaryButton(text = stringResource(R.string.auth_create_account), onClick = onCreateAccount)
        YardSecondaryButton(
            text = stringResource(R.string.verify_title),
            onClick = onVerifyInvoice,
            leadingIcon = YardIcon.QR,
        )
        YardSecondaryButton(
            text = stringResource(R.string.language_change),
            onClick = onChangeLanguage,
            leadingIcon = YardIcon.GLOBE,
        )
    }
}

@Composable
fun SignInScreen(
    onBack: () -> Unit,
    onForgotPassword: () -> Unit,
) {
    val viewModel = appViewModel { app, _ -> SignInViewModel(checkNotNull(app.auth)) }
    val state by viewModel.form.state.collectAsStateWithLifecycle()
    val action by viewModel.form.action.collectAsStateWithLifecycle()
    YardScreen(
        title = stringResource(R.string.auth_sign_in),
        onBack = onBack,
        bottomBar = {
            YardSaveBar(
                text = stringResource(R.string.auth_sign_in),
                action = action,
                onClick = viewModel::submit,
            )
        },
    ) {
        YardTextField(
            label = stringResource(R.string.field_email),
            value = state.values.email,
            onValueChange = { text -> viewModel.form.update { it.copy(email = text) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            errorMessage = state.error(SignInField.EMAIL),
        )
        YardPasswordField(
            label = stringResource(R.string.field_password),
            value = state.values.password,
            onValueChange = { text -> viewModel.form.update { it.copy(password = text) } },
            errorMessage = state.error(SignInField.PASSWORD),
        )
        YardSecondaryButton(text = stringResource(R.string.auth_forgot_password), onClick = onForgotPassword)
    }
}

@Composable
fun CreateAccountScreen(onBack: () -> Unit) {
    val viewModel = appViewModel { app, _ -> CreateAccountViewModel(checkNotNull(app.auth)) }
    val state by viewModel.form.state.collectAsStateWithLifecycle()
    val action by viewModel.form.action.collectAsStateWithLifecycle()
    YardScreen(
        title = stringResource(R.string.auth_create_account),
        onBack = onBack,
        bottomBar = {
            YardSaveBar(
                text = stringResource(R.string.auth_create_account),
                action = action,
                onClick = viewModel::submit,
            )
        },
    ) {
        YardTextField(
            label = stringResource(R.string.field_your_name),
            value = state.values.name,
            onValueChange = { text -> viewModel.form.update { it.copy(name = text) } },
            errorMessage = state.error(CreateAccountField.NAME),
        )
        YardTextField(
            label = stringResource(R.string.field_email),
            value = state.values.email,
            onValueChange = { text -> viewModel.form.update { it.copy(email = text) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            errorMessage = state.error(CreateAccountField.EMAIL),
        )
        YardPasswordField(
            label = stringResource(R.string.field_password),
            value = state.values.password,
            onValueChange = { text -> viewModel.form.update { it.copy(password = text) } },
            errorMessage = state.error(CreateAccountField.PASSWORD),
        )
        YardPasswordField(
            label = stringResource(R.string.field_confirm_password),
            value = state.values.confirm,
            onValueChange = { text -> viewModel.form.update { it.copy(confirm = text) } },
            errorMessage = state.error(CreateAccountField.CONFIRM),
        )
    }
}

@Composable
fun ForgotPasswordScreen(onBack: () -> Unit) {
    val viewModel = appViewModel { app, _ -> ForgotPasswordViewModel(checkNotNull(app.auth), app.feedback) }
    val state by viewModel.form.state.collectAsStateWithLifecycle()
    val action by viewModel.form.action.collectAsStateWithLifecycle()
    YardScreen(
        title = stringResource(R.string.auth_forgot_password),
        onBack = onBack,
        bottomBar = {
            YardSaveBar(
                text = stringResource(R.string.auth_send_reset),
                action = action,
                onClick = { viewModel.submit(onSent = onBack) },
            )
        },
    ) {
        Text(
            text = stringResource(R.string.auth_reset_help),
            style = YardTypeScale.body,
            color = YardColors.Muted,
        )
        YardTextField(
            label = stringResource(R.string.field_email),
            value = state.values.email,
            onValueChange = { text -> viewModel.form.update { it.copy(email = text) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            errorMessage = state.error(ForgotField.EMAIL),
        )
    }
}

private val BRAND_BADGE_SIZE = 72.dp
