package pk.woodyard.ui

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
import pk.woodyard.ui.components.YardTab
import pk.woodyard.ui.entry.AddEntrySheet
import pk.woodyard.ui.entry.EntryAction
import pk.woodyard.ui.home.HomeAction
import pk.woodyard.ui.home.HomeScreen
import pk.woodyard.ui.sale.NewSaleScreen
import pk.woodyard.ui.sale.SaleSavedScreen

private enum class AppScreen {
    Home,
    NewSale,
    Calculator,
    SaleSaved,
}

@Composable
internal fun WoodYardApp() {
    var screenName by rememberSaveable { mutableStateOf(AppScreen.Home.name) }
    var calculatorReturnScreen by rememberSaveable { mutableStateOf(AppScreen.Home.name) }
    var showEntrySheet by rememberSaveable { mutableStateOf(false) }
    var quantityCft by rememberSaveable { mutableStateOf("20.67") }
    var paidNow by rememberSaveable { mutableStateOf("60000") }
    var savedTotal by rememberSaveable { mutableStateOf(110_500L) }
    var savedPaid by rememberSaveable { mutableStateOf(60_000L) }

    val screen = AppScreen.valueOf(screenName)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showMessage(message: String) {
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    Box(Modifier.fillMaxSize()) {
        when (screen) {
            AppScreen.Home -> HomeScreen(
                onAddEntry = { showEntrySheet = true },
                onAction = { action ->
                    when (action) {
                        HomeAction.NewSale -> screenName = AppScreen.NewSale.name
                        HomeAction.Calculate -> {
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
                quantityCft = quantityCft,
                paidNow = paidNow,
                onPaidNowChange = { paidNow = it.filter(Char::isDigit).take(12) },
                onBack = { screenName = AppScreen.Home.name },
                onCalculate = {
                    calculatorReturnScreen = AppScreen.NewSale.name
                    screenName = AppScreen.Calculator.name
                },
                onSaveSale = { total, paid ->
                    savedTotal = total
                    savedPaid = paid
                    screenName = AppScreen.SaleSaved.name
                },
            )

            AppScreen.Calculator -> CalculateWoodScreen(
                onBack = { screenName = calculatorReturnScreen },
                onUseInBill = { total ->
                    quantityCft = formatCft(total)
                    screenName = AppScreen.NewSale.name
                },
            )

            AppScreen.SaleSaved -> SaleSavedScreen(
                totalAmount = savedTotal,
                paidAmount = savedPaid,
                onShare = { showMessage("WhatsApp sharing is not connected in this UI prototype.") },
                onPrint = { showMessage("Printing is not connected in this UI prototype.") },
                onDone = { screenName = AppScreen.Home.name },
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
                    EntryAction.NewSale -> screenName = AppScreen.NewSale.name
                    EntryAction.CalculateWood -> {
                        calculatorReturnScreen = AppScreen.Home.name
                        screenName = AppScreen.Calculator.name
                    }
                    else -> showMessage(action.message())
                }
            },
        )
    }
}

private fun HomeAction.message(): String = when (this) {
    HomeAction.WoodIn -> "Wood in screen is not included in this UI set yet."
    HomeAction.Receive -> "Receive money screen is not included in this UI set yet."
    HomeAction.Stock -> "Stock screen is not included in this UI set yet."
    HomeAction.Rates -> "Rates screen is not included in this UI set yet."
    HomeAction.Labour -> "Labour screen is not included in this UI set yet."
    HomeAction.CloseDay -> "Close day screen is not included in this UI set yet."
    HomeAction.NewSale, HomeAction.Calculate -> ""
}

private fun EntryAction.message(): String = when (this) {
    EntryAction.WoodIn -> "Wood in screen is not included in this UI set yet."
    EntryAction.ReceiveMoney -> "Receive money screen is not included in this UI set yet."
    EntryAction.PayMoney -> "Pay money screen is not included in this UI set yet."
    EntryAction.Expense -> "Expense screen is not included in this UI set yet."
    EntryAction.NewSale, EntryAction.CalculateWood -> ""
}
