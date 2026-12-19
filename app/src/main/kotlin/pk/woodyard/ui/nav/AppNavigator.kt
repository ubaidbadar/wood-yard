package pk.woodyard.ui.nav

import androidx.navigation.NavHostController

/**
 * What screens are allowed to ask for. Screens call these named actions and never touch route strings, so
 * moving a screen or changing its arguments is a change in this file only.
 */
class AppNavigator(private val controller: NavHostController) {
    fun back() {
        controller.popBackStack()
    }

    fun openTab(route: String) {
        controller.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    /** Leaves a finished form: back to where the user came from. */
    fun finish() = back()

    fun newEntryMenu() = go(Routes.NEW_ENTRY)

    /** Starts an entry form from the menu; the menu itself is removed so back returns to the page before it. */
    fun startEntry(route: String) {
        controller.navigate(route) {
            popUpTo(Routes.NEW_ENTRY) { inclusive = true }
            launchSingleTop = true
        }
    }

    fun buy() = go(Routes.BUY)
    fun collect() = go(Routes.COLLECT)
    fun deliver() = go(Routes.DELIVER)
    fun transfer() = go(Routes.TRANSFER)
    fun expense() = go(Routes.EXPENSE)
    fun advance(personId: String? = null) = go(Routes.advance(personId))
    fun payLaborer(personId: String? = null) = go(Routes.payLaborer(personId))
    fun receive(personId: String? = null, deliveryId: String? = null) = go(Routes.receive(personId, deliveryId))

    fun person(id: String) = go(Routes.person(id))
    fun addPerson(kind: String) = go(Routes.personEdit(kind = kind))
    fun editPerson(id: String) = go(Routes.personEdit(id = id))
    fun warehouse(id: String) = go(Routes.warehouse(id))
    fun addWarehouse() = go(Routes.warehouseEdit())
    fun editWarehouse(id: String) = go(Routes.warehouseEdit(id))
    fun adjust(warehouseId: String) = go(Routes.adjust(warehouseId))
    fun entry(id: String) = go(Routes.entry(id))
    fun invoice(entryId: String) = go(Routes.invoice(entryId))
    fun statement(personId: String) = go(Routes.statement(personId))
    fun slip(id: String) = go(Routes.slip(id))
    fun activity(warehouseId: String? = null, personId: String? = null) = go(Routes.activity(warehouseId, personId))

    fun reports() = go(Routes.REPORTS)
    fun dues() = go(Routes.DUES)
    fun settingsProfile() = go(Routes.SETTINGS_PROFILE)
    fun settingsData() = go(Routes.SETTINGS_DATA)
    fun settingsAccount() = go(Routes.SETTINGS_ACCOUNT)
    fun deleteAccount() = go(Routes.DELETE_ACCOUNT)
    fun verify() = go(Routes.VERIFY)

    /** After a delivery is saved: show its invoice and drop the form from the back stack. */
    fun replaceWithInvoice(entryId: String) {
        controller.navigate(Routes.invoice(entryId)) {
            popUpTo(Routes.DELIVER) { inclusive = true }
            launchSingleTop = true
        }
    }

    private fun go(route: String) {
        controller.navigate(route) { launchSingleTop = true }
    }
}
