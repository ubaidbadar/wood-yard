package pk.woodyard.ui.stock

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pk.woodyard.R
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.calc.LedgerSummary
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.Pricing
import pk.woodyard.domain.model.Warehouse
import pk.woodyard.domain.model.Weight
import pk.woodyard.ui.common.Formats
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardIconBadge
import pk.woodyard.ui.components.YardIconButton
import pk.woodyard.ui.components.YardMetricCard
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardSurfaceCard
import pk.woodyard.ui.home.LedgerViewModel
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

@Composable
fun StockScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, _ -> LedgerViewModel(app) }
    val state by viewModel.summary.collectAsStateWithLifecycle()
    val formats = rememberFormats()

    YardScreen(
        title = stringResource(R.string.stock_title),
        actions = {
            YardIconButton(
                icon = YardIcon.PLUS,
                contentDescription = stringResource(R.string.warehouse_add),
                onClick = nav::addWarehouse,
            )
        },
    ) {
        QueryContent(state = state, onRetry = viewModel::retry) { summary ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardMetricCard(
                    label = stringResource(R.string.home_all_stock),
                    value = formats.weight(summary.totalStock),
                    modifier = Modifier.weight(1f),
                )
                YardMetricCard(
                    label = stringResource(R.string.stock_value),
                    value = formats.money(summary.totalStockCost),
                    modifier = Modifier.weight(1f),
                )
            }
            val warehouses = summary.ledger.activeWarehouses
            if (warehouses.isEmpty()) {
                YardEmptyState(
                    title = stringResource(R.string.stock_empty_title),
                    description = stringResource(R.string.stock_empty_description),
                    icon = YardIcon.LAYERS,
                )
                YardSecondaryButton(text = stringResource(R.string.warehouse_add), onClick = nav::addWarehouse)
            } else {
                warehouses.forEach { warehouse ->
                    WarehouseCard(
                        warehouse = warehouse,
                        summary = summary,
                        formats = formats,
                        onClick = { nav.warehouse(warehouse.id) },
                    )
                }
                if (warehouses.size > 1) {
                    YardSecondaryButton(
                        text = stringResource(R.string.entry_transfer),
                        onClick = nav::transfer,
                        leadingIcon = YardIcon.LAYERS,
                    )
                }
            }
        }
    }
}

@Composable
fun WarehouseCard(
    warehouse: Warehouse,
    summary: LedgerSummary,
    formats: Formats,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val position = summary.stock.positionIn(warehouse.id)
    YardSurfaceCard(modifier = modifier.clickable(onClick = onClick)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs),
        ) {
            YardIconBadge(
                icon = YardIcon.LAYERS,
                containerColor = YardColors.PositiveContainer,
                contentColor = YardColors.PositiveContent,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = warehouse.name, style = YardTypeScale.bodySemibold, color = YardColors.Ink)
                if (warehouse.city.isNotBlank()) {
                    Text(text = warehouse.city, style = YardTypeScale.small, color = YardColors.Muted)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formats.weight(position.weight),
                    style = YardTypeScale.bodySemibold,
                    color = YardColors.Ink,
                    textAlign = TextAlign.End,
                )
                if (position.weight.isPositive) {
                    Text(
                        text = stringResource(R.string.stock_average_cost, formats.money(averageCostPerMunn(position.cost, position.weight))),
                        style = YardTypeScale.small,
                        color = YardColors.Muted,
                        textAlign = TextAlign.End,
                    )
                }
            }
        }
    }
}

/** Average cost of one munn in stock: total cost spread over the munn held. */
internal fun averageCostPerMunn(cost: Money, weight: Weight): Money =
    Pricing.proportion(cost, Weight(Weight.KG_PER_MUNN), weight)
