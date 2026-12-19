package pk.woodyard.ui.activity

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pk.woodyard.R
import pk.woodyard.app.AppContainer
import pk.woodyard.core.viewmodel.SessionViewModel
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.calc.ActivityFeed
import pk.woodyard.domain.calc.ActivityItem
import pk.woodyard.domain.calc.ActivityScope
import pk.woodyard.domain.model.EntryType
import pk.woodyard.ui.common.ActivityRow
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.YardChoiceRow
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes

enum class ActivityFilter { ALL, NO_SLIP, VOIDED }

class ActivityViewModel(container: AppContainer, handle: SavedStateHandle) : SessionViewModel(container) {
    val scope: ActivityScope = handle.get<String>(Routes.ARG_PERSON_ID)?.let { ActivityScope.ForPerson(it) }
        ?: handle.get<String>(Routes.ARG_WAREHOUSE_ID)?.let { ActivityScope.InWarehouse(it) }
        ?: ActivityScope.All
}

internal fun List<ActivityItem>.filteredBy(filter: ActivityFilter): List<ActivityItem> = when (filter) {
    ActivityFilter.ALL -> filter { !it.isVoided }
    ActivityFilter.NO_SLIP -> filter { !it.isVoided && !it.hasSlip && it.type != EntryType.ADJUSTMENT }
    ActivityFilter.VOIDED -> filter { it.isVoided }
}

/** The full history, newest first. Long histories scroll lazily so thousands of entries stay smooth. */
@Composable
fun ActivityScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, handle -> ActivityViewModel(app, handle) }
    val state by viewModel.summary.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableStateOf(ActivityFilter.ALL) }

    YardScreen(title = stringResource(R.string.activity_title), onBack = nav::back, scrollable = false) {
        YardChoiceRow(
            label = stringResource(R.string.activity_filter),
            options = ActivityFilter.entries,
            selected = filter,
            optionLabel = { option ->
                stringResource(
                    when (option) {
                        ActivityFilter.ALL -> R.string.filter_all
                        ActivityFilter.NO_SLIP -> R.string.filter_no_slip
                        ActivityFilter.VOIDED -> R.string.filter_voided
                    },
                )
            },
            onSelect = { chosen -> filter = chosen },
        )
        QueryContent(state = state, onRetry = viewModel::retry) { summary ->
            val items = remember(summary.ledger, filter) {
                ActivityFeed.build(summary.ledger, viewModel.scope, includeVoided = true).filteredBy(filter)
            }
            if (items.isEmpty()) {
                YardEmptyState(
                    title = stringResource(R.string.activity_empty_title),
                    description = stringResource(R.string.activity_empty_description),
                    icon = YardIcon.LOG,
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(items, key = { it.entryId }) { item ->
                        ActivityRow(item = item, onClick = { nav.entry(item.entryId) })
                    }
                }
            }
        }
    }
}
