package pk.woodyard.ui

import pk.woodyard.ui.sale.SaleDraft
import pk.woodyard.ui.sale.SaleField
import pk.woodyard.ui.sale.SaleReceipt
import pk.woodyard.ui.sale.saleFormSaver
import pk.woodyard.ui.sale.saleReceiptSaver
import pk.woodyard.ui.sale.receipt
import pk.woodyard.ui.sale.validateSale
import pk.woodyard.ui.forms.YardFormState
import pk.woodyard.ui.model.YardAction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import pk.woodyard.domain.formatCft
import pk.woodyard.ui.calculator.CalculateWoodScreen
import pk.woodyard.ui.categories.CategoriesScreen
import pk.woodyard.ui.categories.EditCategoryScreen
import pk.woodyard.ui.components.YardTab
import pk.woodyard.ui.components.YardWoodType
import pk.woodyard.ui.entry.AddEntrySheet
import pk.woodyard.ui.home.HomeScreen
import pk.woodyard.ui.model.CategoryFormValues
import pk.woodyard.ui.model.WoodCategoryUi
import pk.woodyard.ui.model.WoodUnit
import pk.woodyard.ui.model.WoodYardPreviewData
import pk.woodyard.ui.model.toFormValues
import pk.woodyard.ui.sale.NewSaleScreen
import pk.woodyard.ui.sale.SaleSavedScreen
import pk.woodyard.ui.stock.StockScreen
import pk.woodyard.ui.woodin.WoodInScreen
import pk.woodyard.ui.woodin.WoodInFormValues
import pk.woodyard.ui.woodin.woodInVolume

private enum class AppScreen {
    Home,
    NewSale,
    Calculator,
    SaleSaved,
    WoodIn,
    Stock,
    Categories,
    EditCategory,
}

@Composable
internal fun WoodYardApp() {
    var screenName by rememberSaveable { mutableStateOf(AppScreen.Home.name) }
    var calculatorReturnScreen by rememberSaveable { mutableStateOf(AppScreen.Home.name) }
    var categoryReturnScreen by rememberSaveable { mutableStateOf(AppScreen.Categories.name) }
    var selectedCategoryId by rememberSaveable { mutableStateOf("new") }
    var showEntrySheet by rememberSaveable { mutableStateOf(false) }
    var categories by remember { mutableStateOf(WoodYardPreviewData.categories) }
    val saleForm = rememberSaveable(saver = saleFormSaver { categories }) {
        YardFormState<SaleDraft, SaleField>(SaleDraft()) { validateSale(it, categories) }
    }
    var savedReceipt by rememberSaveable(stateSaver = saleReceiptSaver) {
        mutableStateOf(SaleDraft().receipt(categories))
    }
    var calculatorTarget by rememberSaveable { mutableStateOf("sheesham") }

    val screen = AppScreen.valueOf(screenName)
    val selectedCategory = categories.firstOrNull { it.id == selectedCategoryId }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showMessage(message: String) {
        if (message.isNotBlank()) scope.launch { snackbarHostState.showSnackbar(message) }
    }

    fun openCategory(category: WoodCategoryUi, returnTo: AppScreen) {
        selectedCategoryId = category.id
        categoryReturnScreen = returnTo.name
        screenName = AppScreen.EditCategory.name
    }

    fun openNewCategory() {
        selectedCategoryId = "new"
        categoryReturnScreen = AppScreen.Categories.name
        screenName = AppScreen.EditCategory.name
    }

    Box(Modifier.fillMaxSize()) {
        when (screen) {
            AppScreen.Home -> HomeScreen(
                onAddEntry = { showEntrySheet = true },
                onAction = { action ->
                    when (action) {
                        YardAction.NewSale -> screenName = AppScreen.NewSale.name
                        YardAction.WoodIn -> screenName = AppScreen.WoodIn.name
                        YardAction.Stock -> screenName = AppScreen.Stock.name
                        YardAction.Rates -> screenName = AppScreen.Categories.name
                        YardAction.Calculate -> {
                            calculatorReturnScreen = AppScreen.Home.name
                            screenName = AppScreen.Calculator.name
                        }
                        else -> showMessage(action.message())
                    }
                },
                onTabSelected = { tab ->
                    if (tab != YardTab.Home) showMessage("${tab.label} is not part of this screen set yet.")
                },
                onNotifications = { showMessage("Notifications will be connected when account data is added.") },
            )

            AppScreen.NewSale -> NewSaleScreen(
                categories = categories,
                form = saleForm,
                onBack = { screenName = AppScreen.Home.name },
                onCalculate = { categoryId ->
                    calculatorTarget = categoryId
                    calculatorReturnScreen = AppScreen.NewSale.name
                    screenName = AppScreen.Calculator.name
                },
                onChangeCustomer = { showMessage("Customer selection is not connected in this preview.") },
                onSaveSale = {
                    scope.launch {
                        saleForm.submit { draft ->
                            savedReceipt = draft.receipt(categories)
                            screenName = AppScreen.SaleSaved.name
                            Result.success(Unit)
                        }
                    }
                },
            )

            AppScreen.Calculator -> CalculateWoodScreen(
                onBack = { screenName = calculatorReturnScreen },
                onUseInBill = { total ->
                    saleForm.update { it.copy(quantities = it.quantities + (calculatorTarget to formatCft(total))) }
                    screenName = AppScreen.NewSale.name
                },
            )

            AppScreen.SaleSaved -> SaleSavedScreen(
                receipt = savedReceipt,
                onShare = { showMessage("WhatsApp sharing is not connected in this UI prototype.") },
                onPrint = { showMessage("Printing is not connected in this UI prototype.") },
                onDone = { screenName = AppScreen.Home.name },
            )

            AppScreen.WoodIn -> WoodInScreen(
                onBack = { screenName = AppScreen.Home.name },
                onHistory = { showMessage("Wood-in history will be added with its list screen.") },
                onPhoto = { showMessage("Load-photo selection will be connected with file storage.") },
                onSave = { values: WoodInFormValues ->
                    val volume = woodInVolume(values)
                    categories = categories.map { category ->
                        if (category.id == "kikar") category.copy(stockQuantity = category.stockQuantity + volume)
                        else category
                    }
                    screenName = AppScreen.Stock.name
                    showMessage("Added ${formatCft(volume)} CFT to preview stock. Database persistence is not connected.")
                    Result.success(Unit)
                },
            )

            AppScreen.Stock -> StockScreen(
                categories = categories,
                onBack = { screenName = AppScreen.Home.name },
                onCategorySelected = { category -> openCategory(category, AppScreen.Stock) },
                onRecordCutting = { showMessage("The cutting workflow will be added with its screen design.") },
                onAdjustStock = { showMessage("The stock-adjustment workflow will be added with its screen design.") },
            )

            AppScreen.Categories -> CategoriesScreen(
                categories = categories,
                onBack = { screenName = AppScreen.Home.name },
                onEditCategory = { category -> openCategory(category, AppScreen.Categories) },
                onNewCategory = ::openNewCategory,
            )

            AppScreen.EditCategory -> EditCategoryScreen(
                formKey = selectedCategoryId,
                initialValues = selectedCategory?.toFormValues() ?: CategoryFormValues(),
                appearance = selectedCategory?.appearance ?: YardWoodType.Kikar,
                onBack = { screenName = categoryReturnScreen },
                onPhoto = { showMessage("Category-photo selection will be connected with file storage.") },
                onRateHistory = { showMessage("Rate history will be added with the history screen.") },
                onSave = { values ->
                    val id = selectedCategory?.id ?: "category-${categories.size + 1}"
                    val updated = WoodCategoryUi(
                        id = id,
                        name = values.name.trim(),
                        appearance = YardWoodType.fromName(values.name),
                        unit = WoodUnit.fromLabel(values.unit),
                        stockQuantity = selectedCategory?.stockQuantity ?: 0.0,
                        buyingRate = values.buyingRate.toLong(),
                        sellingRate = values.sellingRate.toLong(),
                        wholesaleRate = values.wholesaleRate.toLong(),
                        lowestAllowedRate = values.lowestAllowedRate.toLong(),
                        lowStockThreshold = values.lowStockThreshold.toDouble(),
                    )
                    categories = if (selectedCategory == null) {
                        categories + updated
                    } else {
                        categories.map { if (it.id == id) updated else it }
                    }
                    screenName = categoryReturnScreen
                    showMessage("Category updated in this preview only. Database persistence is not connected.")
                    Result.success(Unit)
                },
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(bottom = if (screen == AppScreen.Home) 94.dp else 12.dp),
        )
    }

    if (showEntrySheet) {
        AddEntrySheet(
            onDismiss = { showEntrySheet = false },
            onSelect = { action ->
                showEntrySheet = false
                when (action) {
                    YardAction.NewSale -> screenName = AppScreen.NewSale.name
                    YardAction.WoodIn -> screenName = AppScreen.WoodIn.name
                    YardAction.Calculate -> {
                        calculatorReturnScreen = AppScreen.Home.name
                        screenName = AppScreen.Calculator.name
                    }
                    else -> showMessage(action.message())
                }
            },
        )
    }
}

private fun YardAction.message(): String = when (this) {
    YardAction.Receive -> "Receive money screen is not included in this screen set yet."
    YardAction.Labour -> "Labour screen is not included in this screen set yet."
    YardAction.CloseDay -> "Close day screen is not included in this screen set yet."
    YardAction.NewSale, YardAction.WoodIn, YardAction.Calculate,
    YardAction.Stock, YardAction.Rates -> ""
}

private fun YardAction.message(): String = when (this) {
    YardAction.Receive -> "Receive money screen is not included in this screen set yet."
    YardAction.Pay -> "Pay money screen is not included in this screen set yet."
    YardAction.Expense -> "Expense screen is not included in this screen set yet."
    YardAction.NewSale, YardAction.WoodIn, YardAction.Calculate -> ""
}
