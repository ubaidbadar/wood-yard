package pk.woodyard.ui.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import pk.woodyard.ui.theme.YardColors

internal enum class YardAction(
    val shortLabel: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val background: Color,
) {
    NewSale("New sale", "New sale", "Wood to customer", Icons.Outlined.ReceiptLong, YardColors.Primary, YardColors.Mint),
    WoodIn("Wood in", "Wood in", "From supplier", Icons.Outlined.LocalShipping, YardColors.Brown, YardColors.Peach),
    Receive("Receive", "Receive money", "Customer pays you", Icons.Outlined.ArrowDownward, YardColors.Blue, YardColors.BlueSoft),
    Calculate("Calculate", "Calculate wood", "Without a bill", Icons.Outlined.Straighten, YardColors.Purple, YardColors.Lavender),
    Stock("Stock", "Stock", "", Icons.Outlined.Layers, YardColors.Teal, YardColors.TealSoft),
    Rates("Rates", "Categories and rates", "", Icons.Outlined.LocalOffer, YardColors.Brown, YardColors.Sand),
    Labour("Labour", "Labour", "", Icons.Outlined.Groups, YardColors.Red, YardColors.Pink),
    CloseDay("Close day", "Close day", "", Icons.Outlined.Lock, YardColors.Ink, YardColors.GraySoft),
    Pay("Pay", "Pay money", "Supplier or labour", Icons.Outlined.ArrowUpward, YardColors.Red, YardColors.Pink),
    Expense("Expense", "Expense", "Diesel, blade, bills", Icons.Outlined.LocalGasStation, YardColors.Brown, YardColors.Sand);

    companion object {
        val home = listOf(NewSale, WoodIn, Receive, Calculate, Stock, Rates, Labour, CloseDay)
        val entries = listOf(NewSale, WoodIn, Receive, Pay, Expense, Calculate)
    }
}
