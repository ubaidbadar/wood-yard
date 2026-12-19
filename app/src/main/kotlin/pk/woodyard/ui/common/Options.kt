package pk.woodyard.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import pk.woodyard.domain.calc.LedgerSummary
import pk.woodyard.domain.model.PersonKind

/** Warehouses as picker rows, each showing what it currently holds. */
@Composable
fun warehouseOptions(summary: LedgerSummary): List<PickerOption> {
    val formats = rememberFormats()
    return summary.ledger.activeWarehouses.map { warehouse ->
        PickerOption(
            id = warehouse.id,
            title = warehouse.name,
            subtitle = formats.weight(summary.stock.weightIn(warehouse.id)),
        )
    }
}

/** People of one kind as picker rows, each showing the balance that matters for that kind. */
@Composable
fun personOptions(summary: LedgerSummary, kind: PersonKind): List<PickerOption> =
    summary.ledger.peopleOf(kind).sortedBy { it.name.lowercase() }.map { person ->
        PickerOption(id = person.id, title = person.name, subtitle = balanceLabel(person, summary).text)
    }

/** When the business has exactly one warehouse there is nothing to choose, so it is picked for the user. */
@Composable
fun AutoSelectOnlyWarehouse(
    summary: LedgerSummary,
    selectedId: String?,
    onSelect: (String) -> Unit,
) {
    val only = summary.ledger.activeWarehouses.singleOrNull()?.id
    LaunchedEffect(only, selectedId) {
        if (only != null && selectedId == null) onSelect(only)
    }
}
