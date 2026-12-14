package pk.woodyard.ui.entry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pk.woodyard.ui.components.YardEntryActionCard
import pk.woodyard.ui.components.YardIconTone
import pk.woodyard.ui.icons.YardIcon
import pk.woodyard.ui.icons.YardIconSize
import pk.woodyard.ui.icons.WoodYardIcon
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardSpacing
import pk.woodyard.ui.theme.YardTypeScale

enum class EntryActionId {
    NEW_SALE,
    WOOD_IN,
    RECEIVE_MONEY,
    PAY_MONEY,
    EXPENSE,
    CALCULATE_WOOD,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEntrySheet(
    onDismiss: () -> Unit,
    onAction: (EntryActionId) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val actions = listOf(
        EntryActionId.NEW_SALE to Triple("New sale", "Wood to customer", YardIcon.FILE),
        EntryActionId.WOOD_IN to Triple("Wood in", "From supplier", YardIcon.TRUCK),
        EntryActionId.RECEIVE_MONEY to Triple("Receive money", "Customer pays you", YardIcon.DOWN),
        EntryActionId.PAY_MONEY to Triple("Pay money", "Supplier or labour", YardIcon.UP),
        EntryActionId.EXPENSE to Triple("Expense", "Diesel, blade, bills", YardIcon.WALLET),
        EntryActionId.CALCULATE_WOOD to Triple("Calculate wood", "Without a bill", YardIcon.SCALE),
    )
    val tones = listOf(
        YardIconTone.POSITIVE,
        YardIconTone.AMBER,
        YardIconTone.NEUTRAL,
        YardIconTone.DESTRUCTIVE,
        YardIconTone.AMBER,
        YardIconTone.NEUTRAL,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = YardColors.Surface,
        contentColor = YardColors.Ink,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { BottomSheetDefaults.DragHandle(color = YardColors.ControlBorder) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = YardSpacing.md)
                .padding(bottom = YardSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(YardSpacing.md),
        ) {
            Text(
                text = "Add new entry",
                style = YardTypeScale.title,
                color = YardColors.Ink,
            )
            actions.chunked(2).forEachIndexed { rowIndex, rowActions ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(YardSpacing.sm),
                ) {
                    rowActions.forEachIndexed { columnIndex, (id, action) ->
                        val index = rowIndex * 2 + columnIndex
                        YardEntryActionCard(
                            title = action.first,
                            subtitle = action.second,
                            icon = action.third,
                            tone = tones[index],
                            onClick = {
                                onDismiss()
                                onAction(id)
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (rowActions.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    onClick = onDismiss,
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    color = YardColors.Ink,
                    contentColor = YardColors.Surface,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        WoodYardIcon(
                            icon = YardIcon.CLOSE,
                            contentDescription = "Close add entry",
                            size = YardIconSize.FLOATING_ACTION,
                            tint = YardColors.Surface,
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Small phone 320dp", showBackground = true, widthDp = 320, heightDp = 720)
@Preview(name = "Large text 360dp", showBackground = true, widthDp = 360, heightDp = 800, fontScale = 1.3f)
@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun AddEntrySheetPreview() {
    AddEntrySheet(onDismiss = {}, onAction = {})
}
