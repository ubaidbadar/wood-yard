package pk.woodyard.ui

import pk.woodyard.domain.formatCft
import pk.woodyard.ui.calculator.CalculateWoodScreen
import pk.woodyard.ui.categories.CategoriesScreen
import pk.woodyard.ui.categories.EditCategoryScreen
import pk.woodyard.ui.components.YardTab
import pk.woodyard.ui.components.YardWoodType
import pk.woodyard.ui.entry.AddEntrySheet
import pk.woodyard.ui.expenses.ExpenseDraft
import pk.woodyard.ui.expenses.ExpensesScreen
import pk.woodyard.ui.finance.ReportsScreen
import pk.woodyard.ui.finance.AccountsScreen
import pk.woodyard.ui.home.HomeScreen
import pk.woodyard.ui.labour.LabourPaymentDraft
import pk.woodyard.ui.labour.LabourScreen
import pk.woodyard.ui.more.MoreScreen
import pk.woodyard.ui.model.CategoryFormValues
import pk.woodyard.ui.model.WoodCategoryUi
import pk.woodyard.ui.model.WoodUnit
import pk.woodyard.ui.model.WoodYardPreviewData
import pk.woodyard.ui.model.YardAction
import pk.woodyard.ui.model.toFormValues
import pk.woodyard.ui.parties.PartiesScreen
import pk.woodyard.ui.parties.PartyLedgerScreen
import pk.woodyard.ui.processing.CuttingDraft
import pk.woodyard.ui.processing.CuttingScreen
import pk.woodyard.ui.sale.NewSaleScreen
import pk.woodyard.ui.sale.SaleDraft
import pk.woodyard.ui.sale.SaleField
import pk.woodyard.ui.sale.SaleReceipt
import pk.woodyard.ui.sale.SaleSavedScreen
import pk.woodyard.ui.sale.receipt
import pk.woodyard.ui.sale.saleFormSaver
import pk.woodyard.ui.sale.saleReceiptSaver
import pk.woodyard.ui.sale.validateSale
import pk.woodyard.ui.stock.StockScreen
import pk.woodyard.ui.transactions.InvoicePreviewScreen
import pk.woodyard.ui.transactions.TransactionsScreen
import pk.woodyard.ui.woodin.WoodInFormValues
import pk.woodyard.ui.woodin.WoodInPurchaseMode
import pk.woodyard.ui.woodin.WoodInScreen
import pk.woodyard.ui.woodin.woodInQuantityKg
import pk.woodyard.ui.woodin.woodInVolume
import pk.woodyard.ui.forms.YardFormState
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

private enum class AppScreen {
    Home,
    NewSale,
    Calculator,
    SaleSaved,
    WoodIn,
    Stock,
    Categories,
    EditCategory,
    Transactions,
    InvoicePreview,
    Parties,
    PartyLedger,
    Cutting,
    Labour,
    Expenses,
    More,
    Accounts,
    Reports,
}

@Composable
internal fun WoodYardApp() {
    var screenName by rememberSaveable { mutableStateOf(AppScreen.Home.name) }
    var calculatorReturnScreen by rememberSaveable { mutableStateOf(AppScreen.Home.name) }
    var categoryReturnScreen by rememberSaveable { mutableStateOf(AppScreen.Categories.name) }
    var selectedCategoryId by rememberSaveable { mutableStateOf("new") }
    var selectedPartyId by rememberSaveable { mutableStateOf("aslam") }
    var selectedInvoiceId by rememberSaveable { mutableStateOf("1043") }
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

    fun openAction(action: YardAction) {
        when (action) {
            YardAction.NewSale -> screenName = AppScreen.NewSale.name
            YardAction.WoodIn -> screenName = AppScreen.WoodIn.name
            YardAction.Stock -> screenName = AppScreen.Stock.name
            YardAction.Rates -> screenName = AppScreen.Categories.name
            YardAction.Calculate -> {
                calculatorTarget = "sheesham"
                calculatorReturnScreen = screenName
                screenName = AppScreen.Calculator.name
            }
            YardAction.Cutting -> screenName = AppScreen.Cutting.name
            YardAction.Labour -> screenName = AppScreen.Labour.name
            YardAction.Expense -> screenName = AppScreen.Expenses.name
            YardAction.Invoices -> screenName = AppScreen.Transactions.name
            YardAction.Parties, YardAction.Receive, YardAction.Pay -> screenName = AppScreen.Parties.name
            YardAction.Accounts, YardAction.CloseDay -> screenName = AppScreen.Accounts.name
            YardAction.Reports -> screenName = AppScreen.Reports.name
            YardAction.Settings -> showMessage("Business settings will be connected with the backend and account setup.")
        }
    }

    fun selectTab(tab: YardTab) {
        screenName = when (tab) {
            YardTab.Home -> AppScreen.Home.name
            YardTab.Sales -> AppScreen.Transactions.name
            YardTab.Khata -> AppScreen.Parties.name
            YardTab.More -> AppScreen.More.name
        }
    }

    Box(Modifier.fillMaxSize()) {
        when (screen) {
            AppScreen.Home -> HomeScreen(
                onAddEntry = { showEntrySheet = true },
                onAction = ::openAction,
                onTabSelected = ::selectTab,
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
                onChangeCustomer = { showMessage("Customer selection is shown as sample data until party records are connected.") },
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
                onShare = { showMessage("WhatsApp delivery is a planned server integration, not connected in this preview.") },
                onPrint = { showMessage("Printing is not connected in this UI prototype.") },
                onDone = { screenName = AppScreen.Home.name },
            )

            AppScreen.WoodIn -> WoodInScreen(
                onBack = { screenName = AppScreen.Home.name },
                onHistory = { showMessage("Purchase history will be connected to saved purchase records.") },
                onPhoto = { showMessage("Load-photo selection will be connected with file storage.") },
                onChangeSupplier = { showMessage("Supplier selection will use the shared party directory.") },
                onSave = { values: WoodInFormValues ->
                    val purchaseMode = runCatching { WoodInPurchaseMode.valueOf(values.purchaseMode) }
                        .getOrDefault(WoodInPurchaseMode.Weight)
                    val quantity = if (purchaseMode == WoodInPurchaseMode.Weight) {
                        val kg = woodInQuantityKg(values)
                        kg?.stripTrailingZeros()?.toPlainString()?.plus(" kg") ?: "weight not entered"
                    } else {
                        "${formatCft(woodInVolume(values))} CFT"
                    }
                    screenName = AppScreen.Home.name
                    showMessage("Purchase preview for ${values.woodType}: $quantity. Raw stock and supplier ledger persistence are not connected.")
                    Result.success(Unit)
                },
            )

            AppScreen.Stock -> StockScreen(
                categories = categories,
                onBack = { screenName = AppScreen.Home.name },
                onCategorySelected = { category -> openCategory(category, AppScreen.Stock) },
                onRecordCutting = { screenName = AppScreen.Cutting.name },
                onAdjustStock = { showMessage("Stock adjustment will require a reason and audit record.") },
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

            AppScreen.Transactions -> TransactionsScreen(
                onOpenInvoice = { id ->
                    selectedInvoiceId = id
                    screenName = AppScreen.InvoicePreview.name
                },
                onNewSale = { screenName = AppScreen.NewSale.name },
                onTabSelected = ::selectTab,
                onAddEntry = { showEntrySheet = true },
            )

            AppScreen.InvoicePreview -> InvoicePreviewScreen(
                invoiceId = selectedInvoiceId,
                onBack = { screenName = AppScreen.Transactions.name },
                onShare = { showMessage("Invoice sharing will use the generated online verification link when connected.") },
                onPrint = { showMessage("Invoice printing is not connected in this preview.") },
            )

            AppScreen.Parties -> PartiesScreen(
                onOpenParty = { id ->
                    selectedPartyId = id
                    screenName = AppScreen.PartyLedger.name
                },
                onTabSelected = ::selectTab,
                onAddEntry = { showEntrySheet = true },
            )

            AppScreen.PartyLedger -> PartyLedgerScreen(
                partyId = selectedPartyId,
                onBack = { screenName = AppScreen.Parties.name },
                onNewSale = { screenName = AppScreen.NewSale.name },
                onReceive = { showMessage("Payment receipt will be generated after a real ledger transaction is saved.") },
                onPay = { screenName = AppScreen.Labour.name },
            )

            AppScreen.Cutting -> CuttingScreen(
                onBack = { screenName = AppScreen.Stock.name },
                onSave = { draft: CuttingDraft ->
                    showMessage("Cutting batch preview saved. Stock movements and cost allocation are not persisted.")
                    Result.success(Unit)
                },
            )

            AppScreen.Labour -> LabourScreen(
                onBack = { screenName = AppScreen.More.name },
                onSavePayment = { workerId: String, draft: LabourPaymentDraft ->
                    showMessage("Payment preview for $workerId: Rs ${draft.amount}. Receipt delivery is not connected.")
                    Result.success(Unit)
                },
            )

            AppScreen.Expenses -> ExpensesScreen(
                onBack = { screenName = AppScreen.More.name },
                onSaveExpense = { draft: ExpenseDraft ->
                    showMessage("Expense preview: ${draft.category} · Rs ${draft.amount}. Accounting is not connected.")
                    Result.success(Unit)
                },
            )

            AppScreen.More -> MoreScreen(
                onAction = ::openAction,
                onTabSelected = ::selectTab,
                onAddEntry = { showEntrySheet = true },
            )

            AppScreen.Accounts -> AccountsScreen(
                onBack = { screenName = AppScreen.More.name },
                onCloseDay = { showMessage("Cash and bank reconciliation will be available when transactions are persisted.") },
            )

            AppScreen.Reports -> ReportsScreen(
                onBack = { screenName = AppScreen.More.name },
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(bottom = if (screen in setOf(AppScreen.Home, AppScreen.Transactions, AppScreen.Parties, AppScreen.More)) 94.dp else 12.dp),
        )
    }

    if (showEntrySheet) {
        AddEntrySheet(
            onDismiss = { showEntrySheet = false },
            onSelect = { action ->
                showEntrySheet = false
                openAction(action)
            },
        )
    }
}
