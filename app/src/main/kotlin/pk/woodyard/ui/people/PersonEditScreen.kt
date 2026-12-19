package pk.woodyard.ui.people

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import pk.woodyard.domain.model.Person
import pk.woodyard.domain.model.PersonKind
import pk.woodyard.domain.rules.Inputs
import pk.woodyard.ui.common.YardConfirmDialog
import pk.woodyard.ui.common.YardMoneyField
import pk.woodyard.ui.common.YardSaveBar
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.error
import pk.woodyard.ui.common.label
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardSwitch
import pk.woodyard.ui.components.YardTextField
import pk.woodyard.ui.components.YardWarningNotice
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

enum class PersonField { NAME, PHONE, RATE }

data class PersonValues(
    val name: String = "",
    val phone: String = "",
    val city: String = "",
    val detail: String = "",
    val rate: String = "",
    val sendSlipsOnWhatsApp: Boolean = false,
)

internal fun validatePerson(values: PersonValues): Map<PersonField, UiText> = Validators.collect(
    PersonField.NAME to Validators.required(values.name),
    PersonField.PHONE to Validators.phone(values.phone),
    PersonField.RATE to Validators.optionalNumber(values.rate),
)

internal fun PersonValues.toPerson(id: String, kind: PersonKind, archived: Boolean): Person = Person(
    id = id,
    kind = kind,
    name = name.trim(),
    phone = phone.trim(),
    city = city.trim(),
    detail = detail.trim(),
    ratePerMunn = Inputs.rupees(rate)?.takeIf { it.isPositive },
    sendSlipsOnWhatsApp = sendSlipsOnWhatsApp && kind == PersonKind.RECEIVER,
    archived = archived,
)

class PersonEditViewModel(container: AppContainer, handle: SavedStateHandle) : SessionViewModel(container) {
    private val editingId: String? = handle.get<String>(Routes.ARG_ID)
    private val newId: String = repository.newId()
    private val executor = newExecutor()

    private val kindArg: PersonKind? = handle.get<String>(Routes.ARG_KIND)?.let { name ->
        PersonKind.entries.firstOrNull { it.name == name }
    }

    val form = FormController<PersonValues, PersonField>(
        initial = PersonValues(),
        validate = ::validatePerson,
        executor = executor,
    )

    /** The record being edited, once the ledger has loaded; null when adding. */
    var existing: Person? = null
        private set

    val kind: PersonKind get() = existing?.kind ?: kindArg ?: PersonKind.LABORER
    val isEditing: Boolean get() = editingId != null

    init {
        if (editingId != null) {
            viewModelScope.launch {
                val loaded = summary.mapNotNull { it.dataOrNull }.first()
                loaded.ledger.person(editingId)?.let { person ->
                    existing = person
                    form.load(
                        PersonValues(
                            name = person.name,
                            phone = person.phone,
                            city = person.city,
                            detail = person.detail,
                            rate = person.ratePerMunn?.rupees?.toString().orEmpty(),
                            sendSlipsOnWhatsApp = person.sendSlipsOnWhatsApp,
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
            val person = values.toPerson(editingId ?: newId, kind, existing?.archived ?: false)
            repository.savePerson(person)
        }
    }

    /** A person can be archived only when nothing is owed either way, so no balance disappears from view. */
    fun canArchive(summary: LedgerSummary): Boolean {
        val person = existing ?: return false
        return when (person.kind) {
            PersonKind.LABORER -> !summary.balances.laborer(person.id).due.isPositive
            PersonKind.RECEIVER -> summary.balances.receiver(person.id).let { !it.due.isPositive && !it.credit.isPositive }
            PersonKind.ARRI -> summary.balances.arri(person.id).balance.isZero
        }
    }

    fun archive(onDone: () -> Unit) {
        val person = existing ?: return
        executor.execute(onSuccess = {
            feedback.show(uiText(R.string.person_archived))
            onDone()
        }) { repository.savePerson(person.copy(archived = true)) }
    }
}

@Composable
fun PersonEditScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, handle -> PersonEditViewModel(app, handle) }
    val state by viewModel.form.state.collectAsStateWithLifecycle()
    val action by viewModel.form.action.collectAsStateWithLifecycle()
    val summaryState by viewModel.summary.collectAsStateWithLifecycle()
    var confirmArchive by rememberSaveable { mutableStateOf(false) }
    val kind = viewModel.kind
    val title = if (viewModel.isEditing) {
        stringResource(R.string.person_edit_title, kind.label())
    } else {
        stringResource(R.string.person_add, kind.label())
    }

    YardScreen(
        title = title,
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
            errorMessage = state.error(PersonField.NAME),
        )
        YardTextField(
            label = stringResource(R.string.field_phone),
            value = values.phone,
            onValueChange = { text -> viewModel.form.update { it.copy(phone = text) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            placeholder = stringResource(R.string.field_optional),
            errorMessage = state.error(PersonField.PHONE),
        )
        YardTextField(
            label = stringResource(R.string.field_city),
            value = values.city,
            onValueChange = { text -> viewModel.form.update { it.copy(city = text) } },
            placeholder = stringResource(R.string.field_optional),
        )
        YardTextField(
            label = stringResource(
                when (kind) {
                    PersonKind.LABORER -> R.string.field_detail_laborer
                    PersonKind.RECEIVER -> R.string.field_detail_receiver
                    PersonKind.ARRI -> R.string.field_detail_arri
                },
            ),
            value = values.detail,
            onValueChange = { text -> viewModel.form.update { it.copy(detail = text) } },
            placeholder = stringResource(R.string.field_optional),
        )
        if (kind == PersonKind.LABORER) {
            YardMoneyField(
                label = stringResource(R.string.field_usual_rate),
                value = values.rate,
                onValueChange = { text -> viewModel.form.update { it.copy(rate = text) } },
                errorMessage = state.error(PersonField.RATE),
            )
        }
        if (kind == PersonKind.RECEIVER) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
            ) {
                Text(
                    text = stringResource(R.string.person_send_slips),
                    style = YardTypeScale.body,
                    color = YardColors.Ink,
                    modifier = Modifier.weight(1f),
                )
                YardSwitch(
                    checked = values.sendSlipsOnWhatsApp,
                    onCheckedChange = { checked -> viewModel.form.update { it.copy(sendSlipsOnWhatsApp = checked) } },
                    contentDescription = stringResource(R.string.person_send_slips),
                )
            }
        }
        val summary = summaryState.dataOrNull
        if (viewModel.isEditing && summary != null) {
            if (viewModel.canArchive(summary)) {
                YardSecondaryButton(
                    text = stringResource(R.string.person_archive),
                    onClick = { confirmArchive = true },
                    leadingIcon = YardIcon.TRASH,
                )
            } else {
                YardWarningNotice(text = stringResource(R.string.person_archive_blocked))
            }
        }
    }
    if (confirmArchive) {
        YardConfirmDialog(
            title = stringResource(R.string.person_archive),
            message = stringResource(R.string.person_archive_message),
            confirmText = stringResource(R.string.person_archive),
            onConfirm = {
                confirmArchive = false
                viewModel.archive(onDone = { nav.back() })
            },
            onDismiss = { confirmArchive = false },
            destructive = true,
        )
    }
}
