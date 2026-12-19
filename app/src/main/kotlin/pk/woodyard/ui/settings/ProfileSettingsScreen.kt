package pk.woodyard.ui.settings

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import pk.woodyard.R
import pk.woodyard.app.AppContainer
import pk.woodyard.core.form.FormController
import pk.woodyard.core.form.Validators
import pk.woodyard.core.query.dataOrNull
import pk.woodyard.core.text.UiText
import pk.woodyard.core.text.uiText
import pk.woodyard.core.viewmodel.SessionViewModel
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.model.BusinessProfile
import pk.woodyard.ui.common.YardSaveBar
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.error
import pk.woodyard.ui.components.YardTextField
import pk.woodyard.ui.nav.AppNavigator

enum class ProfileField { BUSINESS_NAME, PHONE }

data class ProfileValues(val businessName: String = "", val city: String = "", val phone: String = "")

internal fun validateProfile(values: ProfileValues): Map<ProfileField, UiText> = Validators.collect(
    ProfileField.BUSINESS_NAME to Validators.required(values.businessName),
    ProfileField.PHONE to Validators.phone(values.phone),
)

class ProfileSettingsViewModel(container: AppContainer) : SessionViewModel(container) {
    val form = FormController<ProfileValues, ProfileField>(
        initial = ProfileValues(),
        validate = ::validateProfile,
        executor = newExecutor(),
    )

    init {
        viewModelScope.launch {
            val profile = summary.mapNotNull { it.dataOrNull }.first().ledger.profile
            if (profile != null) form.load(ProfileValues(profile.businessName, profile.city, profile.phone))
        }
    }

    fun save(onSaved: () -> Unit) {
        form.submit(onSuccess = {
            feedback.show(uiText(R.string.feedback_saved))
            onSaved()
        }) { values ->
            repository.saveProfile(BusinessProfile(values.businessName.trim(), values.city.trim(), values.phone.trim()))
        }
    }
}

@Composable
fun ProfileSettingsScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, _ -> ProfileSettingsViewModel(app) }
    val state by viewModel.form.state.collectAsStateWithLifecycle()
    val action by viewModel.form.action.collectAsStateWithLifecycle()
    YardScreen(
        title = stringResource(R.string.settings_profile_title),
        onBack = nav::back,
        bottomBar = {
            YardSaveBar(
                text = stringResource(R.string.action_save),
                action = action,
                onClick = { viewModel.save(onSaved = nav::back) },
            )
        },
    ) {
        YardTextField(
            label = stringResource(R.string.field_business_name),
            value = state.values.businessName,
            onValueChange = { text -> viewModel.form.update { it.copy(businessName = text) } },
            errorMessage = state.error(ProfileField.BUSINESS_NAME),
        )
        YardTextField(
            label = stringResource(R.string.field_city),
            value = state.values.city,
            onValueChange = { text -> viewModel.form.update { it.copy(city = text) } },
            placeholder = stringResource(R.string.field_optional),
        )
        YardTextField(
            label = stringResource(R.string.field_phone),
            value = state.values.phone,
            onValueChange = { text -> viewModel.form.update { it.copy(phone = text) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            placeholder = stringResource(R.string.field_optional),
            errorMessage = state.error(ProfileField.PHONE),
        )
    }
}
