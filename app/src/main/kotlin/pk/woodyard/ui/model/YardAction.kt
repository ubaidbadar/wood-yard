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
    WoodIn("Wood in", "Wood purchase", "From supplier", Icons.Outlined.LocalShipping, YardColors.Brown, YardColors.Peach),
    Receive("Receive", "Receive money", "Customer pays you", Icons.Outlined.ArrowDownward, YardColors.Blue, YardColors.BlueSoft),
    Calculate("Calculate", "Calculate wood", "Measure CFT", Icons.Outlined.Straighten, YardColors.Purple, YardColors.Lavender),
    Stock("Stock", "Stock", "Raw and finished wood", Icons.Outlined.Layers, YardColors.Teal, YardColors.TealSoft),
    Rates("Rates", "Categories and rates", "Products and price lists", Icons.Outlined.LocalOffer, YardColors.Brown, YardColors.Sand),
    Labour("Labour", "Labour", "Workers and wages", Icons.Outlined.Groups, YardColors.Red, YardColors.Pink),
    CloseDay("Close day", "Close day", "Reconcile cash and bank", Icons.Outlined.Lock, YardColors.Ink, YardColors.GraySoft),
    Pay("Pay", "Pay money", "Supplier or labour", Icons.Outlined.ArrowUpward, YardColors.Red, YardColors.Pink),
    Expense("Expense", "Expense", "Production or operating cost", Icons.Outlined.LocalGasStation, YardColors.Brown, YardColors.Sand),
    Cutting("Cutting", "Cut wood", "Create a processing batch", Icons.Outlined.ContentCut, YardColors.Blue, YardColors.BlueSoft),
    Invoices("Invoices", "Invoices", "Sales and payment documents", Icons.Outlined.ReceiptLong, YardColors.Primary, YardColors.Mint),
    Parties("Parties", "Parties and khata", "Customers and suppliers", Icons.Outlined.Groups, YardColors.Teal, YardColors.TealSoft),
    Accounts("Accounts", "Cash and bank", "Balances and day closing", Icons.Outlined.AccountBalanceWallet, YardColors.Blue, YardColors.BlueSoft),
    Reports("Reports", "Business reports", "Profit, stock and performance", Icons.Outlined.Assessment, YardColors.Purple, YardColors.Lavender),
    Settings("Settings", "Settings", "Business and invoice setup", Icons.Outlined.Settings, YardColors.Ink, YardColors.GraySoft);

    companion object {
        val home = listOf(NewSale, WoodIn, Receive, Calculate, Stock, Rates, Cutting, Labour)
        val entries = listOf(NewSale, WoodIn, Receive, Pay, Expense, Cutting, Calculate)
        val more = listOf(Stock, Cutting, Labour, Expense, Accounts, Reports, Rates, Invoices, Parties, Settings)
    }
}
