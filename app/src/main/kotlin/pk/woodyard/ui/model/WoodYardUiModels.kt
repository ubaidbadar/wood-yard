package pk.woodyard.ui.model

import java.math.BigDecimal
import java.util.Date
import pk.woodyard.ui.components.YardIconTone
import pk.woodyard.ui.components.YardWoodArtworkType
import pk.woodyard.ui.icons.YardIcon

data class HomeTransactionUiModel(
    val title: String,
    val subtitle: String,
    val amount: BigDecimal,
    val icon: YardIcon,
    val tone: YardIconTone = YardIconTone.POSITIVE,
)

data class HomeDashboardUiState(
    val cashInHand: BigDecimal? = null,
    val sales: BigDecimal? = null,
    val collected: BigDecimal? = null,
    val woodInCft: BigDecimal? = null,
    val receivable: BigDecimal? = null,
    val payable: BigDecimal? = null,
    val recentTransactions: List<HomeTransactionUiModel> = emptyList(),
)

data class WoodCategoryUiModel(
    val id: String,
    val name: String,
    val artwork: YardWoodArtworkType,
    val unit: String,
    val buyingRate: BigDecimal? = null,
    val wholesaleRate: BigDecimal? = null,
    val sellingRate: BigDecimal? = null,
    val stockQuantity: BigDecimal? = null,
    val lowStock: Boolean = false,
)

data class StockScreenUiState(
    val stockValueAtBuyingRate: BigDecimal? = null,
    val categories: List<WoodCategoryUiModel> = emptyList(),
)

data class CategoriesScreenUiState(
    val categories: List<WoodCategoryUiModel> = emptyList(),
)

data class WoodInScreenUiState(
    val supplierName: String? = null,
    val supplierAdvance: BigDecimal? = null,
    val woodName: String? = null,
    val woodArtwork: YardWoodArtworkType? = null,
    val logDescription: String? = null,
    val quantityCft: BigDecimal? = null,
    val buyingRatePerCft: BigDecimal? = null,
    val transportAndLoading: BigDecimal? = null,
    val vehicleNumber: String? = null,
    val woodAmount: BigDecimal? = null,
    val adjustedAdvance: BigDecimal? = null,
    val paidNow: BigDecimal? = null,
    val outstanding: BigDecimal? = null,
    val landedRatePerCft: BigDecimal? = null,
    val canSubmit: Boolean = false,
)

data class SaleLineUiModel(
    val name: String,
    val quantityCft: BigDecimal,
    val ratePerCft: BigDecimal,
    val amount: BigDecimal,
)

data class NewSaleScreenUiState(
    val customerName: String? = null,
    val customerInitials: String? = null,
    val customerOldBalance: BigDecimal? = null,
    val measurementCft: BigDecimal? = null,
    val categories: List<WoodCategoryUiModel> = emptyList(),
    val selectedCategory: WoodCategoryUiModel? = null,
    val selectedQuantityCft: BigDecimal? = null,
    val selectedRatePerCft: BigDecimal? = null,
    val previousRatePerCft: BigDecimal? = null,
    val otherLines: List<SaleLineUiModel> = emptyList(),
    val woodSubtotal: BigDecimal? = null,
    val total: BigDecimal? = null,
    val transport: BigDecimal? = null,
    val discount: BigDecimal? = null,
    val cashPaid: BigDecimal? = null,
    val khataAmount: BigDecimal? = null,
    val canSubmit: Boolean = false,
)

data class CategoryEditorUiState(
    val category: WoodCategoryUiModel? = null,
    val lowStockThreshold: BigDecimal? = null,
    val lowestAllowedRate: BigDecimal? = null,
    val hasRateHistory: Boolean = false,
)

data class SaleReceiptLineUiModel(
    val description: String,
    val amount: BigDecimal,
)

data class SaleReceiptUiState(
    val businessName: String,
    val billNumber: String,
    val customerName: String,
    val date: Date,
    val lines: List<SaleReceiptLineUiModel>,
    val total: BigDecimal,
    val paidCash: BigDecimal,
    val currentBillBalance: BigDecimal,
    val oldBalance: BigDecimal,
    val totalBalance: BigDecimal,
)
