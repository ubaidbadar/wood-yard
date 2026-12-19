package pk.woodyard.ui.entry

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pk.woodyard.R
import pk.woodyard.core.form.FormState
import pk.woodyard.core.query.QueryState
import pk.woodyard.domain.calc.LedgerSummary
import pk.woodyard.domain.model.Entry
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.SlipSection
import pk.woodyard.ui.common.YardDateField
import pk.woodyard.ui.common.YardSaveBar
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.components.YardTextField
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardTypeScale

/**
 * The page every entry form sits in: loading and error handling for the ledger, the photo section and the save
 * bar are identical for all eight forms, so a form passes only its own fields as [content].
 */
@Composable
fun <V, F : Enum<F>> EntryFormScaffold(
    title: String,
    viewModel: EntryFormViewModel<V, F>,
    saveText: String,
    onBack: () -> Unit,
    onSaved: (Entry) -> Unit,
    showSlips: Boolean = true,
    content: @Composable ColumnScope.(LedgerSummary, FormState<V, F>) -> Unit,
) {
    val summaryState by viewModel.summary.collectAsStateWithLifecycle()
    val formState by viewModel.form.state.collectAsStateWithLifecycle()
    val action by viewModel.form.action.collectAsStateWithLifecycle()
    val slips by viewModel.slips.items.collectAsStateWithLifecycle()

    YardScreen(
        title = title,
        onBack = onBack,
        bottomBar = {
            YardSaveBar(
                text = saveText,
                action = action,
                onClick = { viewModel.submit(onSaved) },
                enabled = summaryState is QueryState.Success,
            )
        },
    ) {
        QueryContent(state = summaryState, onRetry = viewModel::retry) { summary ->
            content(summary, formState)
            if (showSlips) {
                SlipSection(
                    slips = slips,
                    onAdd = viewModel.slips::add,
                    onRemove = viewModel.slips::remove,
                    onFailure = { viewModel.onSlipFailure() },
                )
            }
        }
    }
}

/** Date and optional note: the two fields every entry has. */
@Composable
fun EntryCommonFields(
    epochDay: Long,
    today: Long,
    note: String,
    onDateChange: (Long) -> Unit,
    onNoteChange: (String) -> Unit,
    dateError: String? = null,
    showNote: Boolean = true,
) {
    YardDateField(
        label = stringResource(R.string.field_date),
        epochDay = epochDay,
        maxEpochDay = today,
        onChange = onDateChange,
    )
    if (dateError != null) {
        Text(
            text = dateError,
            style = YardTypeScale.notice,
            color = YardColors.DestructiveContent,
        )
    }
    if (showNote) {
        YardTextField(
            label = stringResource(R.string.field_note),
            value = note,
            onValueChange = onNoteChange,
            placeholder = stringResource(R.string.field_optional),
        )
    }
}
