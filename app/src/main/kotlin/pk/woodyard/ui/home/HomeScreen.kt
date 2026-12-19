package pk.woodyard.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pk.woodyard.R
import pk.woodyard.core.query.QueryState
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.calc.ActivityFeed
import pk.woodyard.domain.calc.DayRange
import pk.woodyard.domain.calc.SlipAudit
import pk.woodyard.ui.common.ActivityRow
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.components.YardActionTile
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardIconButton
import pk.woodyard.ui.components.YardMetricCard
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardSectionLabel
import pk.woodyard.ui.components.YardStatusTag
import pk.woodyard.ui.components.YardTagTone
import pk.woodyard.ui.components.YardWarningNotice
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing

private const val RECENT_COUNT = 5
private const val SLIP_AUDIT_DAYS = 7L

@Composable
fun HomeScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, _ -> LedgerViewModel(app) }
    val state by viewModel.summary.collectAsStateWithLifecycle()
    val formats = rememberFormats()

    YardScreen(
        title = (state as? QueryState.Success)?.data?.ledger?.profile?.businessName
            ?: stringResource(R.string.app_name),
        actions = {
            YardIconButton(
                icon = YardIcon.BELL,
                contentDescription = stringResource(R.string.dues_title),
                onClick = nav::dues,
            )
        },
    ) {
        QueryContent(state = state, onRetry = viewModel::retry) { summary ->
            val ledger = summary.ledger
            if (ledger.hasPendingWrites) {
                YardStatusTag(text = stringResource(R.string.sync_pending), tone = YardTagTone.AMBER)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardMetricCard(
                    label = stringResource(R.string.home_all_stock),
                    value = formats.weight(summary.totalStock),
                    modifier = Modifier.weight(1f),
                )
                YardMetricCard(
                    label = stringResource(R.string.home_advance_out),
                    value = formats.money(summary.advanceOut),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardMetricCard(
                    label = stringResource(R.string.home_receivable),
                    value = formats.money(summary.receivable),
                    modifier = Modifier.weight(1f),
                )
                YardMetricCard(
                    label = stringResource(R.string.home_laborers_due),
                    value = formats.money(summary.laborersDue),
                    modifier = Modifier.weight(1f),
                )
            }

            val missingSlips = remember(ledger) {
                val today = viewModel.today
                SlipAudit.entriesWithoutSlip(ledger.entries, DayRange(today - SLIP_AUDIT_DAYS + 1L, today)).size
            }
            if (missingSlips > 0) {
                YardWarningNotice(
                    text = stringResource(R.string.home_missing_slips, missingSlips),
                    modifier = Modifier.clickable(onClick = { nav.activity() }),
                )
            }

            YardSectionLabel(text = stringResource(R.string.home_quick_actions))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardActionTile(
                    title = stringResource(R.string.entry_buy),
                    icon = YardIcon.TAG,
                    iconBackground = YardColors.PositiveContainer,
                    iconTint = YardColors.PositiveContent,
                    onClick = nav::buy,
                    modifier = Modifier.weight(1f),
                )
                YardActionTile(
                    title = stringResource(R.string.entry_collect),
                    icon = YardIcon.SAW,
                    iconBackground = YardColors.AmberContainer,
                    iconTint = YardColors.AmberContent,
                    onClick = nav::collect,
                    modifier = Modifier.weight(1f),
                )
                YardActionTile(
                    title = stringResource(R.string.entry_deliver),
                    icon = YardIcon.TRUCK,
                    iconBackground = YardColors.PositiveContainer,
                    iconTint = YardColors.PositiveContent,
                    onClick = nav::deliver,
                    modifier = Modifier.weight(1f),
                )
            }

            YardSectionLabel(text = stringResource(R.string.home_recent))
            val recent = remember(ledger) { ActivityFeed.build(ledger).take(RECENT_COUNT) }
            if (recent.isEmpty()) {
                YardEmptyState(
                    title = stringResource(R.string.home_empty_title),
                    description = stringResource(R.string.home_empty_description),
                    icon = YardIcon.LOG,
                )
            } else {
                recent.forEach { item -> ActivityRow(item = item, onClick = { nav.entry(item.entryId) }) }
                YardSecondaryButton(text = stringResource(R.string.action_see_all), onClick = { nav.activity() })
            }
        }
    }
}
