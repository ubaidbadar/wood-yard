package pk.woodyard

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import pk.woodyard.ui.calculator.CalculateWoodScreen
import pk.woodyard.domain.formatting.YardFormatters
import pk.woodyard.ui.categories.CategoriesScreen
import pk.woodyard.ui.categories.EditCategoryScreen
import pk.woodyard.ui.entry.AddEntrySheet
import pk.woodyard.ui.entry.EntryActionId
import pk.woodyard.ui.home.HomeActionId
import pk.woodyard.ui.home.HomeScreen
import pk.woodyard.ui.model.CategoriesScreenUiState
import pk.woodyard.ui.model.CategoryEditorUiState
import pk.woodyard.ui.model.HomeDashboardUiState
import pk.woodyard.ui.model.NewSaleScreenUiState
import pk.woodyard.ui.model.StockScreenUiState
import pk.woodyard.ui.model.WoodInScreenUiState
import pk.woodyard.ui.sale.NewSaleScreen
import pk.woodyard.ui.stock.StockScreen
import pk.woodyard.ui.theme.YardColors
import pk.woodyard.ui.woodin.WoodInScreen
import pk.woodyard.ui.components.YardTab

private enum class WoodYardRoute {
    HOME,
    NEW_SALE,
    WOOD_IN,
    CALCULATOR,
    STOCK,
    CATEGORIES,
    EDIT_CATEGORY,
}

@Composable
fun WoodYardApp() {
    var routeName by rememberSaveable { mutableStateOf(WoodYardRoute.HOME.name) }
    var previousRouteName by rememberSaveable { mutableStateOf(WoodYardRoute.HOME.name) }
    var entrySheetOpen by rememberSaveable { mutableStateOf(false) }
    var pendingCft by rememberSaveable { mutableStateOf<String?>(null) }
    val route = WoodYardRoute.valueOf(routeName)
    val previousRoute = WoodYardRoute.valueOf(previousRouteName)
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    fun showMessage(message: String) {
        coroutineScope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    fun openCategories(from: WoodYardRoute) {
        previousRouteName = from.name
        routeName = WoodYardRoute.CATEGORIES.name
    }

    fun handleTab(tab: YardTab) {
        when (tab) {
            YardTab.HOME -> routeName = WoodYardRoute.HOME.name
            YardTab.STOCK -> routeName = WoodYardRoute.STOCK.name
            YardTab.LEDGER -> showMessage("Ledger screens are not part of this screen set yet.")
            YardTab.MORE -> showMessage("More screens will be added in a later pass.")
        }
    }

    fun openCalculator(from: WoodYardRoute) {
        previousRouteName = from.name
        routeName = WoodYardRoute.CALCULATOR.name
    }

    fun handleEntryAction(action: EntryActionId) {
        when (action) {
            EntryActionId.NEW_SALE -> {
                previousRouteName = route.name
                routeName = WoodYardRoute.NEW_SALE.name
            }
            EntryActionId.WOOD_IN -> {
                previousRouteName = route.name
                routeName = WoodYardRoute.WOOD_IN.name
            }
            EntryActionId.CALCULATE_WOOD -> openCalculator(route)
            EntryActionId.RECEIVE_MONEY,
            EntryActionId.PAY_MONEY,
            EntryActionId.EXPENSE -> showMessage("This entry screen has not been implemented yet.")
        }
    }

    BackHandler(enabled = route != WoodYardRoute.HOME || entrySheetOpen) {
        if (entrySheetOpen) {
            entrySheetOpen = false
        } else {
            routeName = when (route) {
                WoodYardRoute.HOME -> WoodYardRoute.HOME.name
                WoodYardRoute.EDIT_CATEGORY -> WoodYardRoute.CATEGORIES.name
                WoodYardRoute.CATEGORIES -> previousRoute.name
                WoodYardRoute.STOCK -> WoodYardRoute.HOME.name
                else -> previousRoute.name
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = YardColors.Background,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (route) {
                WoodYardRoute.HOME -> HomeScreen(
                    state = HomeDashboardUiState(),
                    onAction = { action ->
                        when (action) {
                            HomeActionId.NEW_SALE -> {
                                previousRouteName = WoodYardRoute.HOME.name
                                routeName = WoodYardRoute.NEW_SALE.name
                            }
                            HomeActionId.WOOD_IN -> {
                                previousRouteName = WoodYardRoute.HOME.name
                                routeName = WoodYardRoute.WOOD_IN.name
                            }
                            HomeActionId.RECEIVE_MONEY,
                            HomeActionId.LABOUR,
                            HomeActionId.CLOSE_DAY -> showMessage("This screen has not been implemented yet.")
                            HomeActionId.CALCULATE_WOOD -> openCalculator(WoodYardRoute.HOME)
                            HomeActionId.STOCK -> routeName = WoodYardRoute.STOCK.name
                            HomeActionId.CATEGORIES -> openCategories(WoodYardRoute.HOME)
                        }
                    },
                    onTabSelected = ::handleTab,
                    onCreate = { entrySheetOpen = true },
                    onNotifications = { showMessage("Notifications are not connected yet.") },
                )

                WoodYardRoute.NEW_SALE -> NewSaleScreen(
                    state = NewSaleScreenUiState(
                        measurementCft = pendingCft?.toBigDecimalOrNull(),
                    ),
                    onBack = {
                        pendingCft = null
                        routeName = previousRoute.name
                    },
                    onChooseCustomer = { showMessage("Customer records are not connected yet.") },
                    onOpenCategories = { openCategories(WoodYardRoute.NEW_SALE) },
                    onSelectCategory = {},
                    onOpenCalculator = { openCalculator(WoodYardRoute.NEW_SALE) },
                    onSaveRequested = {
                        showMessage("Sales storage is not connected. Nothing was saved.")
                    },
                )

                WoodYardRoute.WOOD_IN -> WoodInScreen(
                    state = WoodInScreenUiState(
                        quantityCft = pendingCft?.toBigDecimalOrNull(),
                    ),
                    onBack = {
                        pendingCft = null
                        routeName = previousRoute.name
                    },
                    onChooseSupplier = { showMessage("Supplier records are not connected yet.") },
                    onChooseWood = { openCategories(WoodYardRoute.WOOD_IN) },
                    onMeasureWood = { openCalculator(WoodYardRoute.WOOD_IN) },
                    onPhotoRequested = { showMessage("Photo upload is not configured yet.") },
                    onSaveRequested = {
                        showMessage("Purchase storage is not connected. Nothing was saved.")
                    },
                )

                WoodYardRoute.CALCULATOR -> CalculateWoodScreen(
                    onBack = { routeName = previousRoute.name },
                    onUseWeightInBill = { kilograms ->
                        showMessage("Weight calculated: " + YardFormatters.kilograms(kilograms.toLong()) + ". The sale form currently accepts CFT.")
                    },
                    onUseInBill = { cft ->
                        pendingCft = cft.toPlainString()
                        when (previousRoute) {
                            WoodYardRoute.WOOD_IN -> {
                                routeName = WoodYardRoute.WOOD_IN.name
                                showMessage("Measurement added to the purchase form.")
                            }
                            WoodYardRoute.STOCK -> {
                                pendingCft = null
                                routeName = WoodYardRoute.STOCK.name
                                showMessage("Cutting measurement calculated.")
                            }
                            else -> {
                                routeName = WoodYardRoute.NEW_SALE.name
                                showMessage("Measurement added to the sale form.")
                            }
                        }
                    },
                )

                WoodYardRoute.STOCK -> StockScreen(
                    state = StockScreenUiState(),
                    onCategorySelected = { openCategories(WoodYardRoute.STOCK) },
                    onOpenCategories = { openCategories(WoodYardRoute.STOCK) },
                    onRecordCutting = { openCalculator(WoodYardRoute.STOCK) },
                    onAdjustStock = { showMessage("Stock adjustments require a connected stock record.") },
                    onTabSelected = ::handleTab,
                    onCreate = { entrySheetOpen = true },
                )

                WoodYardRoute.CATEGORIES -> CategoriesScreen(
                    state = CategoriesScreenUiState(),
                    onBack = { routeName = previousRoute.name },
                    onEditCategory = { routeName = WoodYardRoute.EDIT_CATEGORY.name },
                    onNewCategory = { routeName = WoodYardRoute.EDIT_CATEGORY.name },
                )

                WoodYardRoute.EDIT_CATEGORY -> EditCategoryScreen(
                    state = CategoryEditorUiState(),
                    onBack = { routeName = WoodYardRoute.CATEGORIES.name },
                    onPhotoRequested = { showMessage("Photo upload is not configured yet.") },
                    onRateHistoryRequested = { },
                    onSaveRequested = {
                        showMessage("Category storage is not connected. Nothing was saved.")
                    },
                )
            }

            if (entrySheetOpen) {
                AddEntrySheet(
                    onDismiss = { entrySheetOpen = false },
                    onAction = ::handleEntryAction,
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
            )
        }
    }
}
