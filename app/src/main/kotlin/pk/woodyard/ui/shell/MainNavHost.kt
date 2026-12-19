package pk.woodyard.ui.shell

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import pk.woodyard.ui.activity.ActivityScreen
import pk.woodyard.ui.activity.EntryDetailScreen
import pk.woodyard.ui.activity.SlipViewerScreen
import pk.woodyard.ui.dues.DuesScreen
import pk.woodyard.ui.entry.AdvanceScreen
import pk.woodyard.ui.entry.BuyScreen
import pk.woodyard.ui.entry.CollectScreen
import pk.woodyard.ui.entry.DeliverScreen
import pk.woodyard.ui.entry.ExpenseScreen
import pk.woodyard.ui.entry.NewEntryScreen
import pk.woodyard.ui.entry.PayLaborerScreen
import pk.woodyard.ui.entry.ReceiveScreen
import pk.woodyard.ui.entry.TransferScreen
import pk.woodyard.ui.home.HomeScreen
import pk.woodyard.ui.invoice.InvoiceScreen
import pk.woodyard.ui.more.MoreScreen
import pk.woodyard.ui.nav.AppNavigator
import pk.woodyard.ui.nav.Routes
import pk.woodyard.ui.people.PeopleScreen
import pk.woodyard.ui.people.PersonEditScreen
import pk.woodyard.ui.people.PersonProfileScreen
import pk.woodyard.ui.reports.ReportsScreen
import pk.woodyard.ui.settings.AccountSettingsScreen
import pk.woodyard.ui.settings.DataSettingsScreen
import pk.woodyard.ui.settings.DeleteAccountScreen
import pk.woodyard.ui.settings.ProfileSettingsScreen
import pk.woodyard.ui.statement.StatementScreen
import pk.woodyard.ui.stock.AdjustStockScreen
import pk.woodyard.ui.stock.StockScreen
import pk.woodyard.ui.stock.WarehouseDetailScreen
import pk.woodyard.ui.stock.WarehouseEditScreen
import pk.woodyard.ui.verify.VerifyInvoiceScreen

private fun stringArg(name: String) = navArgument(name) { type = NavType.StringType }

private fun optionalStringArg(name: String) = navArgument(name) {
    type = NavType.StringType
    nullable = true
    defaultValue = null
}

/** Every screen of the signed-in app and its arguments. Screens receive only [AppNavigator], never route strings. */
@Composable
fun MainNavHost(
    controller: NavHostController,
    onChangeLanguage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val nav = AppNavigator(controller)
    NavHost(navController = controller, startDestination = Routes.HOME, modifier = modifier) {
        composable(Routes.HOME) { HomeScreen(nav) }
        composable(Routes.STOCK) { StockScreen(nav) }
        composable(Routes.PEOPLE) { PeopleScreen(nav) }
        composable(Routes.MORE) { MoreScreen(nav, onChangeLanguage) }

        composable(Routes.NEW_ENTRY) { NewEntryScreen(nav) }
        composable(Routes.BUY) { BuyScreen(nav) }
        composable(Routes.COLLECT) { CollectScreen(nav) }
        composable(Routes.DELIVER) { DeliverScreen(nav) }
        composable(Routes.TRANSFER) { TransferScreen(nav) }
        composable(Routes.EXPENSE) { ExpenseScreen(nav) }
        composable(Routes.ADVANCE, arguments = listOf(optionalStringArg(Routes.ARG_PERSON_ID))) { AdvanceScreen(nav) }
        composable(Routes.PAY_LABORER, arguments = listOf(optionalStringArg(Routes.ARG_PERSON_ID))) { PayLaborerScreen(nav) }
        composable(
            Routes.RECEIVE,
            arguments = listOf(optionalStringArg(Routes.ARG_PERSON_ID), optionalStringArg(Routes.ARG_DELIVERY_ID)),
        ) { ReceiveScreen(nav) }

        composable(Routes.PERSON, arguments = listOf(stringArg(Routes.ARG_ID))) { PersonProfileScreen(nav) }
        composable(
            Routes.PERSON_EDIT,
            arguments = listOf(optionalStringArg(Routes.ARG_KIND), optionalStringArg(Routes.ARG_ID)),
        ) { PersonEditScreen(nav) }
        composable(Routes.WAREHOUSE, arguments = listOf(stringArg(Routes.ARG_ID))) { WarehouseDetailScreen(nav) }
        composable(Routes.WAREHOUSE_EDIT, arguments = listOf(optionalStringArg(Routes.ARG_ID))) { WarehouseEditScreen(nav) }
        composable(Routes.ADJUST, arguments = listOf(stringArg(Routes.ARG_ID))) { AdjustStockScreen(nav) }
        composable(Routes.ENTRY, arguments = listOf(stringArg(Routes.ARG_ID))) { EntryDetailScreen(nav) }
        composable(Routes.INVOICE, arguments = listOf(stringArg(Routes.ARG_ID))) { InvoiceScreen(nav) }
        composable(Routes.STATEMENT, arguments = listOf(stringArg(Routes.ARG_ID))) { StatementScreen(nav) }
        composable(Routes.SLIP, arguments = listOf(stringArg(Routes.ARG_ID))) { SlipViewerScreen(nav) }
        composable(
            Routes.ACTIVITY,
            arguments = listOf(optionalStringArg(Routes.ARG_WAREHOUSE_ID), optionalStringArg(Routes.ARG_PERSON_ID)),
        ) { ActivityScreen(nav) }

        composable(Routes.REPORTS) { ReportsScreen() }
        composable(Routes.DUES) { DuesScreen(nav) }
        composable(Routes.SETTINGS_PROFILE) { ProfileSettingsScreen(nav) }
        composable(Routes.SETTINGS_DATA) { DataSettingsScreen(nav) }
        composable(Routes.SETTINGS_ACCOUNT) { AccountSettingsScreen(nav) }
        composable(Routes.DELETE_ACCOUNT) { DeleteAccountScreen(nav) }
        composable(Routes.VERIFY) { VerifyInvoiceScreen(onBack = nav::back) }
    }
}
