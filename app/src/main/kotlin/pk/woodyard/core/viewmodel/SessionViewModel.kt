package pk.woodyard.core.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import pk.woodyard.app.AppContainer
import pk.woodyard.app.Session
import pk.woodyard.core.action.ActionExecutor
import pk.woodyard.core.query.QueryState
import pk.woodyard.core.query.dataOrNull
import pk.woodyard.core.time.Clock
import pk.woodyard.data.LedgerRepository
import pk.woodyard.domain.calc.LedgerSummary

/**
 * Base for ViewModels of signed-in screens. It exposes the shared ledger summary and the few services
 * every screen needs, so a screen's ViewModel contains only that screen's own rules.
 */
abstract class SessionViewModel(container: AppContainer) : ViewModel() {
    protected val session: Session = container.requireSession()
    protected val repository: LedgerRepository = session.ledger
    protected val clock: Clock = container.clock
    protected val random = container.random
    protected val feedback = container.feedback

    /** Today as a stored calendar day; the latest date an entry may carry. */
    val today: Long get() = clock.todayEpochDay()

    val summary: StateFlow<QueryState<LedgerSummary>> = session.summary

    /** The latest calculated ledger, or null while it is still loading. Used by validators that need stock. */
    protected fun currentSummary(): LedgerSummary? = summary.value.dataOrNull

    protected fun newExecutor(): ActionExecutor = ActionExecutor(viewModelScope)

    fun retry() = repository.retry()
}
