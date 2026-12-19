package pk.woodyard.ui.setup

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pk.woodyard.R
import pk.woodyard.app.AppContainer
import pk.woodyard.core.form.FormController
import pk.woodyard.core.form.Validators
import pk.woodyard.core.text.UiText
import pk.woodyard.core.viewmodel.SessionViewModel
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.model.BusinessProfile
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.Warehouse
import pk.woodyard.domain.model.Weight
import pk.woodyard.ui.common.YardSaveBar
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.error
import pk.woodyard.ui.components.YardSectionLabel
import pk.woodyard.ui.components.YardTextField
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardTypeScale

enum class SetupField { BUSINESS_NAME, PHONE, WAREHOUSE_NAME }

data class SetupValues(
    val businessName: String = "",
    val city: String = "",
    val phone: String = "",
    val warehouseName: String = "",
)

internal fun validateSetup(values: SetupValues): Map<SetupField, UiText> = Validators.collect(
    SetupField.BUSINESS_NAME to Validators.required(values.businessName),
    SetupField.PHONE to Validators.phone(values.phone),
    SetupField.WAREHOUSE_NAME to Validators.required(values.warehouseName),
)

/** First-run setup: the business profile and the first warehouse, so every entry has somewhere to put stock. */
class SetupViewModel(container: AppContainer) : SessionViewModel(container) {
    // Created once so that retrying after a failed save cannot create a second warehouse.
    private val firstWarehouseId: String = repository.newId()

    val form = FormController<SetupValues, SetupField>(
        initial = SetupValues(),
        validate = ::validateSetup,
        executor = newExecutor(),
    )

    fun save() {
        form.submit { values ->
            repository.saveProfile(
                BusinessProfile(
                    businessName = values.businessName.trim(),
                    city = values.city.trim(),
                    phone = values.phone.trim(),
                ),
            )
            repository.saveWarehouse(
                Warehouse(
                    id = firstWarehouseId,
                    name = values.warehouseName.trim(),
                    city = values.city.trim(),
                    address = "",
                    keeperName = "",
                    keeperPhone = "",
                    openingWeight = Weight.ZERO,
                    openingRatePerMunn = Money.ZERO,
                    archived = false,
                ),
            )
        }
    }
}

@Composable
fun SetupScreen() {
    val viewModel = appViewModel { app, _ -> SetupViewModel(app) }
    val state by viewModel.form.state.collectAsStateWithLifecycle()
    val action by viewModel.form.action.collectAsStateWithLifecycle()
    YardScreen(
        title = stringResource(R.string.setup_title),
        bottomBar = {
            YardSaveBar(
                text = stringResource(R.string.setup_finish),
                action = action,
                onClick = viewModel::save,
            )
        },
    ) {
        Text(text = stringResource(R.string.setup_intro), style = YardTypeScale.body, color = YardColors.Muted)
        YardSectionLabel(text = stringResource(R.string.setup_business))
        YardTextField(
            label = stringResource(R.string.field_business_name),
            value = state.values.businessName,
            onValueChange = { text -> viewModel.form.update { it.copy(businessName = text) } },
            errorMessage = state.error(SetupField.BUSINESS_NAME),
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
            errorMessage = state.error(SetupField.PHONE),
        )
        YardSectionLabel(text = stringResource(R.string.setup_first_warehouse))
        YardTextField(
            label = stringResource(R.string.field_name),
            value = state.values.warehouseName,
            onValueChange = { text -> viewModel.form.update { it.copy(warehouseName = text) } },
            errorMessage = state.error(SetupField.WAREHOUSE_NAME),
        )
    }
}
