package pk.woodyard.ui.stock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pk.woodyard.R
import pk.woodyard.app.AppContainer
import pk.woodyard.core.query.QueryState
import pk.woodyard.core.share.Sharing
import pk.woodyard.core.viewmodel.SessionViewModel
import pk.woodyard.core.viewmodel.appViewModel
import pk.woodyard.domain.calc.ActivityFeed
import pk.woodyard.domain.calc.ActivityScope
import pk.woodyard.domain.calc.PhoneNumbers
import pk.woodyard.ui.common.ActivityRow
import pk.woodyard.ui.common.QueryContent
import pk.woodyard.ui.common.YardScreen
import pk.woodyard.ui.common.rememberFormats
import pk.woodyard.ui.components.YardEmptyState
import pk.woodyard.ui.components.YardIconButton
import pk.woodyard.ui.components.YardMetricCard
import pk.woodyard.ui.components.YardPrimaryButton
import pk.woodyard.ui.components.YardSecondaryButton
import pk.woodyard.ui.components.YardSectionLabel
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

private const val DETAIL_ACTIVITY_COUNT = 10

class WarehouseDetailViewModel(container: AppContainer, handle: SavedStateHandle) : SessionViewModel(container) {
    val warehouseId: String = checkNotNull(handle.get<String>(Routes.ARG_ID))
}

@Composable
fun WarehouseDetailScreen(nav: AppNavigator) {
    val viewModel = appViewModel { app, handle -> WarehouseDetailViewModel(app, handle) }
    val state by viewModel.summary.collectAsStateWithLifecycle()
    val formats = rememberFormats()
    val context = LocalContext.current
    val id = viewModel.warehouseId
    val title = (state as? QueryState.Success)?.data?.ledger?.warehouse(id)?.name ?: stringResource(R.string.stock_title)

    YardScreen(
        title = title,
        onBack = nav::back,
        actions = {
            YardIconButton(
                icon = YardIcon.EDIT,
                contentDescription = stringResource(R.string.action_edit),
                onClick = { nav.editWarehouse(id) },
            )
        },
    ) {
        QueryContent(state = state, onRetry = viewModel::retry) { summary ->
            val warehouse = summary.ledger.warehouse(id)
            if (warehouse == null) {
                YardEmptyState(
                    title = stringResource(R.string.not_found_title),
                    description = stringResource(R.string.not_found_description),
                    icon = YardIcon.ALERT,
                )
                return@QueryContent
            }
            val position = summary.stock.positionIn(id)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardMetricCard(
                    label = stringResource(R.string.warehouse_in_stock),
                    value = formats.weight(position.weight),
                    modifier = Modifier.weight(1f),
                )
                YardMetricCard(
                    label = stringResource(R.string.stock_value),
                    value = formats.money(position.cost),
                    modifier = Modifier.weight(1f),
                )
            }
            val place = listOf(warehouse.city, warehouse.address).filter { it.isNotBlank() }.joinToString(", ")
            if (place.isNotEmpty()) {
                Text(text = place, style = YardTypeScale.body, color = YardColors.Muted)
            }
            if (warehouse.keeperName.isNotBlank() || warehouse.keeperPhone.isNotBlank()) {
                Text(
                    text = stringResource(
                        R.string.warehouse_keeper_line,
                        warehouse.keeperName.ifBlank { stringResource(R.string.warehouse_keeper_name) },
                        warehouse.keeperPhone,
                    ),
                    style = YardTypeScale.body,
                    color = YardColors.Muted,
                )
                val link = PhoneNumbers.whatsAppLink(warehouse.keeperPhone, null)
                if (link != null) {
                    YardSecondaryButton(
                        text = stringResource(R.string.warehouse_message_keeper),
                        onClick = { Sharing.openLink(context, link) },
                        leadingIcon = YardIcon.PHONE,
                    )
                }
            }
            YardPrimaryButton(
                text = stringResource(R.string.entry_buy),
                onClick = nav::buy,
                leadingIcon = YardIcon.TAG,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(YardSpacing.xs)) {
                YardSecondaryButton(
                    text = stringResource(R.string.entry_transfer),
                    onClick = nav::transfer,
                    modifier = Modifier.weight(1f),
                )
                YardSecondaryButton(
                    text = stringResource(R.string.entry_adjust),
                    onClick = { nav.adjust(id) },
                    modifier = Modifier.weight(1f),
                    leadingIcon = YardIcon.SCALE,
                )
            }
            YardSectionLabel(text = stringResource(R.string.activity_title))
            val items = remember(summary.ledger, id) { ActivityFeed.build(summary.ledger, ActivityScope.InWarehouse(id)) }
            if (items.isEmpty()) {
                YardEmptyState(
                    title = stringResource(R.string.activity_empty_title),
                    description = stringResource(R.string.activity_empty_description),
                    icon = YardIcon.LOG,
                )
            } else {
                items.take(DETAIL_ACTIVITY_COUNT).forEach { item ->
                    ActivityRow(item = item, onClick = { nav.entry(item.entryId) })
                }
                if (items.size > DETAIL_ACTIVITY_COUNT) {
                    YardSecondaryButton(
                        text = stringResource(R.string.action_see_all),
                        onClick = { nav.activity(warehouseId = id) },
                    )
                }
            }
        }
    }
}
