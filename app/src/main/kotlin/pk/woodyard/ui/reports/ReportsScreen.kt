package pk.woodyard.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pk.woodyard.R
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.calc.ProfitReport
import pk.woodyard.domain.calc.ReportCalculator
import pk.woodyard.domain.calc.ReportPeriod
import pk.woodyard.domain.calc.ReportRanges
import pk.woodyard.domain.calc.SlipAudit
import pk.woodyard.ui.common.Formats
import pk.woodyard.ui.common.PickerOption
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.YardChoiceRow
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.YardSelectField
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.components.YardMetricCard
import pk.woodyard.ui.components.YardSurfaceCard
import pk.woodyard.ui.components.YardWarningNotice
import pk.woodyard.ui.home.LedgerViewModel
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

private const val ALL_WAREHOUSES = "all"

@Composable
fun ReportsScreen() {
    val viewModel = appViewModel { app, _ -> LedgerViewModel(app) }
    val state by viewModel.summary.collectAsStateWithLifecycle()
    val formats = rememberFormats()
    var period by rememberSaveable { mutableStateOf(ReportPeriod.TODAY) }
    var warehouseId by rememberSaveable { mutableStateOf(ALL_WAREHOUSES) }

    YardScreen(title = stringResource(R.string.reports_title)) {
        YardChoiceRow(
            label = stringResource(R.string.reports_period),
            options = ReportPeriod.entries,
            selected = period,
            optionLabel = { option ->
                stringResource(
                    when (option) {
                        ReportPeriod.TODAY -> R.string.period_today
                        ReportPeriod.WEEK -> R.string.period_week
                        ReportPeriod.MONTH -> R.string.period_month
                    },
                )
            },
            onSelect = { chosen -> period = chosen },
        )
        QueryContent(state = state, onRetry = viewModel::retry) { summary ->
            val ledger = summary.ledger
            if (ledger.activeWarehouses.size > 1) {
                YardSelectField(
                    label = stringResource(R.string.field_warehouse),
                    placeholder = stringResource(R.string.reports_all_warehouses),
                    options = listOf(PickerOption(ALL_WAREHOUSES, stringResource(R.string.reports_all_warehouses))) +
                        ledger.activeWarehouses.map { PickerOption(it.id, it.name) },
                    selectedId = warehouseId,
                    onSelect = { id -> warehouseId = id },
                )
            }
            val range = remember(period) { ReportRanges.rangeFor(period, viewModel.today) }
            val filter = warehouseId.takeUnless { it == ALL_WAREHOUSES }?.takeIf { ledger.warehouse(it) != null }
            val report = remember(ledger, range, filter) { ReportCalculator.profit(ledger, range, filter) }

            ProfitCard(report = report, formats = formats)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardMetricCard(
                    label = stringResource(R.string.reports_sold),
                    value = formats.weight(report.soldWeight),
                    modifier = Modifier.weight(1f),
                )
                YardMetricCard(
                    label = stringResource(R.string.reports_bought),
                    value = formats.weight(report.boughtWeight),
                    modifier = Modifier.weight(1f),
                )
            }
            if (filter != null) {
                Text(
                    text = stringResource(R.string.reports_warehouse_note),
                    style = YardTypeScale.small,
                    color = YardColors.Muted,
                )
            }
            Text(
                text = stringResource(R.string.reports_cost_note),
                style = YardTypeScale.small,
                color = YardColors.Muted,
            )
            val missing = remember(ledger, range) { SlipAudit.entriesWithoutSlip(ledger.entries, range).size }
            if (missing > 0) {
                YardWarningNotice(text = stringResource(R.string.home_missing_slips, missing))
            }
        }
    }
}

@Composable
private fun ProfitCard(report: ProfitReport, formats: Formats) {
    YardSurfaceCard {
        Line(stringResource(R.string.reports_sales), formats.money(report.sales))
        Line(stringResource(R.string.reports_cost_of_sawdust), formats.money(-report.costOfSawdust))
        Line(stringResource(R.string.reports_laborers), formats.money(-report.laborers))
        Line(stringResource(R.string.reports_expenses), formats.money(-report.expenses))
        if (!report.stockLoss.isZero) {
            Line(stringResource(R.string.reports_stock_loss), formats.money(-report.stockLoss))
        }
        HorizontalDivider(color = YardColors.CardBorder)
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.reports_profit),
                style = YardTypeScale.headingBold,
                color = YardColors.Ink,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = formats.money(report.profit),
                style = YardTypeScale.headingBold,
                color = if (report.profit.isNegative) YardColors.DestructiveContent else YardColors.PositiveContent,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
private fun Line(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, style = YardTypeScale.body, color = YardColors.Muted, modifier = Modifier.weight(1f))
        Text(text = value, style = YardTypeScale.bodyMedium, color = YardColors.Ink, textAlign = TextAlign.End)
    }
}
