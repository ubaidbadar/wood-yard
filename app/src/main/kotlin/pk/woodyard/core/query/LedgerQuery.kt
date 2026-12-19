package pk.woodyard.core.query

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import pk.woodyard.data.LedgerRepository
import pk.woodyard.domain.calc.LedgerSummary

/**
 * The ledger together with everything derived from it (stock, balances), calculated once per change off the
 * main thread and shared by every screen, so no two screens can show different totals.
 *
 * Kotlin analogy: one shared `useQuery` cache entry with a `select` that all pages read from.
 */
fun LedgerRepository.summaries(scope: CoroutineScope): StateFlow<QueryState<LedgerSummary>> = ledger
    .map { state -> state.map { ledger -> LedgerSummary(ledger).also { it.warmUp() } } }
    .flowOn(Dispatchers.Default)
    .stateIn(scope, SharingStarted.WhileSubscribed(5_000), QueryState.Loading)
