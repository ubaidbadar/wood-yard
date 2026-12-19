package pk.woodyard.ui.stock

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.SavedStateHandle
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
import pk.woodyard.domain.calc.LedgerSummary
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.Warehouse
import pk.woodyard.domain.model.Weight
import pk.woodyard.domain.rules.Inputs
import pk.woodyard.ui.common.FieldHint
import pk.woodyard.ui.common.YardConfirmDialog
import pk.woodyard.ui.common.YardMoneyField
import pk.woodyard.ui.common.YardSaveBar
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.YardWeightFields
import pk.woodyard.ui.common.error
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardSectionLabel
import pk.woodyard.ui.components.YardTextField
import pk.woodyard.ui.components.YardWarningNotice
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes

enum class WarehouseField { NAME, KEEPER_PHONE, OPENING_WEIGHT, OPENING_RATE }

data class WarehouseValues(
    val name: String = "",
    val city: String = "",
    val address: String = "",
    val keeperName: String = "",
    val keeperPhone: String = "",
    val openingMunn: String = "",
    val openingKg: String = "",
    val openingRate: String = "",
)

internal fun validateWarehouse(values: WarehouseValues): Map<WarehouseField, UiText> = Validators.collect(
    WarehouseField.NAME to Validators.required(values.name),
    WarehouseField.KEEPER_PHONE to Validators.phone(values.keeperPhone),
    WarehouseField.OPENING_WEIGHT to
        if (Inputs.weight(values.openingMunn, values.openingKg) == null) uiText(R.string.error_number_invalid) else null,
    WarehouseField.OPENING_RATE to Validators.optionalNumber(values.openingRate),
)

internal fun WarehouseValues.toWarehouse(id: String, archived: Boolean): Warehouse = Warehouse(
    id = id,
    name = name.trim(),
    city = city.trim(),
    address = address.trim(),
    keeperName = keeperName.trim(),
    keeperPhone = keeperPhone.trim(),
    openingWeight = Inputs.weight(openingMunn, openingKg) ?: Weight.ZERO,
    openingRatePerMunn = Inputs.rupees(openingRate) ?: Money.ZERO,
    archived = archived,
)

class WarehouseEditViewModel(container: AppContainer, handle: SavedStateHandle) : SessionViewModel(container) {
    private val editingId: String? = handle.get<String>(Routes.ARG_ID)
    private val newId: String = repository.newId()
    private val executor = newExecutor()

    val form = FormController<WarehouseValues, WarehouseField>(
        initial = WarehouseValues(),
        validate = ::validateWarehouse,
        executor = executor,
    )

    val isEditing: Boolean get() = editingId != null
    private var existing: Warehouse? = null

    init {
        if (editingId != null) {
            viewModelScope.launch {
                val loaded = summary.mapNotNull { it.dataOrNull }.first()
                loaded.ledger.warehouse(editingId)?.let { warehouse ->
                    existing = warehouse
                    form.load(
                        WarehouseValues(
                            name = warehouse.name,
                            city = warehouse.city,
                            address = warehouse.address,
                            keeperName = warehouse.keeperName,
                            keeperPhone = warehouse.keeperPhone,
                            openingMunn = warehouse.openingWeight.wholeMunn.takeIf { it > 0 }?.toString().orEmpty(),
                            openingKg = warehouse.openingWeight.remainderKg.takeIf { it > 0 }?.toString().orEmpty(),
                            openingRate = warehouse.openingRatePerMunn.rupees.takeIf { it > 0 }?.toString().orEmpty(),
                        ),
                    )
                }
            }
        }
    }

    fun save(onSaved: () -> Unit) {
        form.submit(onSuccess = {
            feedback.show(uiText(R.string.feedback_saved))
            onSaved()
        }) { values ->
            repository.saveWarehouse(values.toWarehouse(editingId ?: newId, existing?.archived ?: false))
        }
    }

    /** A warehouse can only be archived while it is empty, so no stock disappears from the totals. */
    fun canArchive(summary: LedgerSummary): Boolean {
        val id = existing?.id ?: return false
        return summary.stock.weightIn(id).kg == 0L
    }

    fun archive(onDone: () -> Unit) {
        val warehouse = existing ?: return
        executor.execute(onSuccess = {
            feedback.show(uiText(R.string.warehouse_archived))
            onDone()
        }) { repository.saveWarehouse(warehouse.copy(archived = true)) }
    }
}

@Composable
fun WarehouseEditScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, handle -> WarehouseEditViewModel(app, handle) }
    val state by viewModel.form.state.collectAsStateWithLifecycle()
    val action by viewModel.form.action.collectAsStateWithLifecycle()
    val summaryState by viewModel.summary.collectAsStateWithLifecycle()
    var confirmArchive by rememberSaveable { mutableStateOf(false) }

    YardScreen(
        title = stringResource(if (viewModel.isEditing) R.string.warehouse_edit_title else R.string.warehouse_add),
        onBack = nav::back,
        bottomBar = {
            YardSaveBar(
                text = stringResource(R.string.action_save),
                action = action,
                onClick = { viewModel.save(onSaved = nav::finish) },
            )
        },
    ) {
        val values = state.values
        YardTextField(
            label = stringResource(R.string.field_name),
            value = values.name,
            onValueChange = { text -> viewModel.form.update { it.copy(name = text) } },
            errorMessage = state.error(WarehouseField.NAME),
        )
        YardTextField(
            label = stringResource(R.string.field_city),
            value = values.city,
            onValueChange = { text -> viewModel.form.update { it.copy(city = text) } },
            placeholder = stringResource(R.string.field_optional),
        )
        YardTextField(
            label = stringResource(R.string.field_address),
            value = values.address,
            onValueChange = { text -> viewModel.form.update { it.copy(address = text) } },
            placeholder = stringResource(R.string.field_optional),
        )
        YardTextField(
            label = stringResource(R.string.warehouse_keeper_name),
            value = values.keeperName,
            onValueChange = { text -> viewModel.form.update { it.copy(keeperName = text) } },
            placeholder = stringResource(R.string.field_optional),
        )
        YardTextField(
            label = stringResource(R.string.warehouse_keeper_phone),
            value = values.keeperPhone,
            onValueChange = { text -> viewModel.form.update { it.copy(keeperPhone = text) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            placeholder = stringResource(R.string.field_optional),
            errorMessage = state.error(WarehouseField.KEEPER_PHONE),
        )
        YardSectionLabel(text = stringResource(R.string.warehouse_opening_title))
        FieldHint(stringResource(R.string.warehouse_opening_hint))
        YardWeightFields(
            munn = values.openingMunn,
            kg = values.openingKg,
            onMunnChange = { text -> viewModel.form.update { it.copy(openingMunn = text) } },
            onKgChange = { text -> viewModel.form.update { it.copy(openingKg = text) } },
            errorMessage = state.error(WarehouseField.OPENING_WEIGHT),
        )
        YardMoneyField(
            label = stringResource(R.string.warehouse_opening_rate),
            value = values.openingRate,
            onValueChange = { text -> viewModel.form.update { it.copy(openingRate = text) } },
            errorMessage = state.error(WarehouseField.OPENING_RATE),
        )
        val summary = summaryState.dataOrNull
        if (viewModel.isEditing && summary != null) {
            if (viewModel.canArchive(summary)) {
                YardSecondaryButton(
                    text = stringResource(R.string.warehouse_archive),
                    onClick = { confirmArchive = true },
                    leadingIcon = YardIcon.TRASH,
                )
            } else {
                YardWarningNotice(text = stringResource(R.string.warehouse_archive_blocked))
            }
        }
    }
    if (confirmArchive) {
        YardConfirmDialog(
            title = stringResource(R.string.warehouse_archive),
            message = stringResource(R.string.warehouse_archive_message),
            confirmText = stringResource(R.string.warehouse_archive),
            onConfirm = {
                confirmArchive = false
                viewModel.archive(onDone = { nav.back() })
            },
            onDismiss = { confirmArchive = false },
            destructive = true,
        )
    }
}
