package pk.woodyard.ui.entry

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.theme.YardShapes

internal enum class EntryAction {
    NewSale,
    WoodIn,
    ReceiveMoney,
    PayMoney,
    Expense,
    CalculateWood,
}

private data class EntryOption(
    val title: String,
    val subtitle: String,
    val action: EntryAction,
    val icon: ImageVector,
    val tint: Color,
    val background: Color,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AddEntrySheet(
    onDismiss: () -> Unit,
    onSelect: (EntryAction) -> Unit,
) {
    val options = listOf(
        EntryOption("New sale", "Wood to customer", EntryAction.NewSale, Icons.Outlined.ReceiptLong, YardColors.Primary, YardColors.Mint),
        EntryOption("Wood in", "From supplier", EntryAction.WoodIn, Icons.Outlined.LocalShipping, YardColors.Brown, YardColors.Peach),
        EntryOption("Receive money", "Customer pays you", EntryAction.ReceiveMoney, Icons.Outlined.ArrowDownward, YardColors.Blue, YardColors.BlueSoft),
        EntryOption("Pay money", "Supplier or labour", EntryAction.PayMoney, Icons.Outlined.ArrowUpward, YardColors.Red, YardColors.Pink),
        EntryOption("Expense", "Diesel, blade, bills", EntryAction.Expense, Icons.Outlined.LocalGasStation, YardColors.Brown, YardColors.Sand),
        EntryOption("Calculate wood", "Without a bill", EntryAction.CalculateWood, Icons.Outlined.Straighten, YardColors.Purple, YardColors.Lavender),
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = YardColors.Surface,
        contentColor = YardColors.Ink,
        shape = YardShapes.Sheet,
        scrimColor = YardColors.PrimaryDark.copy(alpha = 0.72f),
        dragHandle = { BottomSheetDefaults.DragHandle(color = YardColors.Border) },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
        ) {
            Text(
                "Add new entry",
                style = MaterialTheme.typography.headlineLarge,
                color = YardColors.Ink,
            )
            Spacer(Modifier.height(20.dp))
            options.chunked(2).forEachIndexed { rowIndex, row ->
                if (rowIndex > 0) Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { option ->
                        EntryOptionCard(option, Modifier.weight(1f)) { onSelect(option.action) }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Surface(
                modifier = Modifier.align(Alignment.CenterHorizontally).size(68.dp)
                    .clickable(onClick = onDismiss),
                color = YardColors.Ink,
                shape = CircleShape,
            ) {
                IconButton(onClick = onDismiss, modifier = Modifier.size(68.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(30.dp))
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun ColumnScope.EntryOptionCard(
    option: EntryOption,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier.height(154.dp).clickable(onClick = onClick),
        color = option.background,
        shape = YardShapes.LargeCard,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                color = Color.White.copy(alpha = 0.92f),
                shape = RoundedCornerShape(18.dp),
            ) {
                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                    Icon(option.icon, contentDescription = null, tint = option.tint, modifier = Modifier.size(29.dp))
                }
            }
            Column {
                Text(
                    option.title,
                    color = YardColors.Ink,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
                Text(
                    option.subtitle,
                    color = YardColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                )
            }
        }
    }
}
