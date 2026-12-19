package pk.woodyard.ui.entry

import pk.woodyard.R
import pk.woodyard.app.AppContainer
import pk.woodyard.core.error.AppException
import pk.woodyard.core.form.FormController
import pk.woodyard.core.form.SlipDrafts
import pk.woodyard.core.text.UiText
import pk.woodyard.core.text.uiText
import pk.woodyard.core.viewmodel.SessionViewModel
import pk.woodyard.data.PublishedInvoice
import pk.woodyard.domain.calc.LedgerSummary
import pk.woodyard.domain.model.Entry

/** Ids and time handed to an entry as it is created. Generated once per save attempt so a retry cannot duplicate it. */
class EntryContext(val id: String, val createdAt: Long, val slipIds: List<String>)

/**
 * Everything the eight entry forms share: validation through [FormController], photo attachments, building the
 * ledger entry and writing it once. Each form only describes its own fields and rules.
 *
 * Kotlin analogy: a generic `useEntryForm(schema, toPayload)` hook.
 */
abstract class EntryFormViewModel<V, F : Enum<F>>(
    container: AppContainer,
    initial: V,
) : SessionViewModel(container) {

    val slips = SlipDrafts()

    val form = FormController<V, F>(
        initial = initial,
        validate = { values -> validateValues(values, currentSummary()) },
        executor = newExecutor(),
    )

    /** Field errors for [values]; [summary] is null only while the ledger is still loading. */
    protected abstract fun validateValues(values: V, summary: LedgerSummary?): Map<F, UiText>

    /** Builds the entry to store. Values are already validated. */
    protected abstract fun buildEntry(values: V, context: EntryContext, summary: LedgerSummary): Entry

    /** Deliveries also publish a public invoice record; other entries do not. */
    protected open fun publishedInvoice(entry: Entry, values: V, summary: LedgerSummary): PublishedInvoice? = null

    private var savedEntry: Entry? = null

    /** A date typed or picked in the future is rejected, because the ledger is a record of what happened. */
    protected fun dateError(epochDay: Long): UiText? =
        if (epochDay > clock.todayEpochDay()) uiText(R.string.error_date_future) else null

    fun submit(onSaved: (Entry) -> Unit) {
        form.submit(onSuccess = { savedEntry?.let(onSaved) }) { values ->
            val summary = currentSummary() ?: throw AppException(uiText(R.string.error_not_ready))
            val drafts = slips.items.value
            val context = EntryContext(
                id = repository.newId(),
                createdAt = clock.nowMillis(),
                slipIds = drafts.map { it.id },
            )
            val entry = buildEntry(values, context, summary)
            repository.saveEntry(entry, drafts, publishedInvoice(entry, values, summary))
            savedEntry = entry
            feedback.show(uiText(R.string.feedback_saved))
        }
    }

    fun onSlipFailure() {
        feedback.show(uiText(R.string.error_photo))
    }
}
