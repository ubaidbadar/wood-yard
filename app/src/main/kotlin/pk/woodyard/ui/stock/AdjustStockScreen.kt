package pk.woodyard.ui.stock

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.SavedStateHandle
import pk.woodyard.R
import pk.woodyard.app.AppContainer
import pk.woodyard.core.form.Validators
import pk.woodyard.core.text.UiText
import pk.woodyard.core.text.uiText
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.calc.LedgerSummary
import pk.woodyard.domain.calc.StockSnapshot
import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.Weight
import pk.woodyard.domain.rules.Inputs
import pk.woodyard.domain.rules.StockGuard
import pk.woodyard.ui.common.FieldHint
import pk.woodyard.ui.common.YardChoiceRow
import pk.woodyard.ui.common.YardWeightFields
import pk.woodyard.ui.common.error
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.components.YardTextField
import pk.woodyard.ui.entry.EntryCommonFields
import pk.woodyard.ui.entry.EntryContext
import pk.woodyard.ui.entry.EntryFormScaffold
import pk.woodyard.ui.entry.EntryFormViewModel
import pk.woodyard.ui.entry.insufficientStock
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes

enum class AdjustField { DATE, WEIGHT, REASON }

enum class AdjustDirection { ADD, REMOVE }

data class AdjustValues(
    val epochDay: Long,
    val warehouseId: String,
    val direction: AdjustDirection = AdjustDirection.REMOVE,
    val munn: String = "",
    val kg: String = "",
    val reason: String = "",
)

internal fun validateAdjust(values: AdjustValues, today: Long, stock: StockSnapshot?): Map<AdjustField, UiText> {
    val weightError = Validators.positiveWeight(values.munn, values.kg)
    val weight = Inputs.weight(values.munn, values.kg)
    val stockError = if (
        weightError == null && weight != null && values.direction == AdjustDirection.REMOVE && stock != null
    ) {
        if (StockGuard.shortage(stock, values.warehouseId, weight).isPositive) {
            insufficientStock(stock.weightIn(values.warehouseId))
        } else {
            null
        }
    } else {
        null
    }
    return Validators.collect(
        AdjustField.DATE to if (values.epochDay > today) uiText(R.string.error_date_future) else null,
        AdjustField.WEIGHT to (weightError ?: stockError),
        AdjustField.REASON to Validators.required(values.reason),
    )
}

internal fun AdjustValues.toEntry(context: EntryContext): Entry {
    val weight = requireNotNull(Inputs.weight(munn, kg))
    val signed = if (direction == AdjustDirection.REMOVE) Weight(-weight.kg) else weight
    return Entry(
        id = context.id,
        epochDay = epochDay,
        createdAt = context.createdAt,
        note = "",
        slipIds = emptyList(),
        voidedAt = null,
        body = EntryBody.Adjustment(warehouseId, signed, reason.trim()),
    )
}

/** A correction to the counted stock (shrinkage, a recount), kept in the history instead of silently editing totals. */
class AdjustStockViewModel(container: AppContainer, handle: SavedStateHandle) :
    EntryFormViewModel<AdjustValues, AdjustField>(
        container,
        AdjustValues(
            epochDay = container.clock.todayEpochDay(),
            warehouseId = checkNotNull(handle.get<String>(Routes.ARG_ID)),
        ),
    ) {
    override fun validateValues(values: AdjustValues, summary: LedgerSummary?) =
        validateAdjust(values, today, summary?.stock)

    override fun buildEntry(values: AdjustValues, context: EntryContext, summary: LedgerSummary): Entry =
        values.toEntry(context)
}

@Composable
fun AdjustStockScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, handle -> AdjustStockViewModel(app, handle) }
    val formats = rememberFormats()
    EntryFormScaffold(
        title = stringResource(R.string.entry_adjust),
        viewModel = viewModel,
        saveText = stringResource(R.string.adjust_save),
        onBack = nav::back,
        onSaved = { nav.finish() },
        showSlips = false,
    ) { summary, state ->
        val values = state.values
        val warehouse = summary.ledger.warehouse(values.warehouseId)
        FieldHint(
            stringResource(
                R.string.adjust_current,
                warehouse?.name.orEmpty(),
                formats.weight(summary.stock.weightIn(values.warehouseId)),
            ),
        )
        EntryCommonFields(
            epochDay = values.epochDay,
            today = viewModel.today,
            note = "",
            onDateChange = { day -> viewModel.form.update { it.copy(epochDay = day) } },
            onNoteChange = {},
            dateError = state.error(AdjustField.DATE),
            showNote = false,
        )
        YardChoiceRow(
            label = stringResource(R.string.adjust_direction),
            options = AdjustDirection.entries,
            selected = values.direction,
            optionLabel = { direction ->
                stringResource(if (direction == AdjustDirection.ADD) R.string.adjust_add else R.string.adjust_remove)
            },
            onSelect = { direction -> viewModel.form.update { it.copy(direction = direction) } },
        )
        YardWeightFields(
            munn = values.munn,
            kg = values.kg,
            onMunnChange = { text -> viewModel.form.update { it.copy(munn = text) } },
            onKgChange = { text -> viewModel.form.update { it.copy(kg = text) } },
            errorMessage = state.error(AdjustField.WEIGHT),
        )
        YardTextField(
            label = stringResource(R.string.adjust_reason),
            value = values.reason,
            onValueChange = { text -> viewModel.form.update { it.copy(reason = text) } },
            errorMessage = state.error(AdjustField.REASON),
        )
    }
}
