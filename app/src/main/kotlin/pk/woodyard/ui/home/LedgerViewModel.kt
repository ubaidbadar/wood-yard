package pk.woodyard.ui.home

import pk.woodyard.app.AppContainer
import pk.woodyard.core.text.UiText
import pk.woodyard.core.viewmodel.SessionViewModel

/** For screens that mostly read the ledger (Home, Stock, People, More, Dues, Reports, Data). */
class LedgerViewModel(container: AppContainer) : SessionViewModel(container) {
    /** Shows a one-time message such as a failed share. */
    fun showMessage(message: UiText) {
        feedback.show(message)
    }
}
