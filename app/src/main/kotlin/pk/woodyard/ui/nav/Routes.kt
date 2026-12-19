package pk.woodyard.ui.nav

/**
 * Every screen address in one place. Route strings with arguments are built only through these helpers, so a
 * typo can never send the user to a screen that does not exist.
 */
object Routes {
    // Signed out
    const val WELCOME = "welcome"
    const val SIGN_IN = "sign_in"
    const val CREATE_ACCOUNT = "create_account"
    const val FORGOT_PASSWORD = "forgot_password"
    const val VERIFY = "verify"

    // Tabs
    const val HOME = "home"
    const val STOCK = "stock"
    const val PEOPLE = "people"
    const val MORE = "more"

    // Entries
    const val NEW_ENTRY = "new_entry"
    const val BUY = "buy"
    const val COLLECT = "collect"
    const val DELIVER = "deliver"
    const val TRANSFER = "transfer"
    const val EXPENSE = "expense"

    const val ADVANCE = "advance?personId={personId}"
    const val PAY_LABORER = "pay_laborer?personId={personId}"
    const val RECEIVE = "receive?personId={personId}&deliveryId={deliveryId}"

    // Records
    const val PERSON = "person/{id}"
    const val PERSON_EDIT = "person_edit?kind={kind}&id={id}"
    const val WAREHOUSE = "warehouse/{id}"
    const val WAREHOUSE_EDIT = "warehouse_edit?id={id}"
    const val ADJUST = "adjust/{id}"
    const val ENTRY = "entry/{id}"
    const val INVOICE = "invoice/{id}"
    const val STATEMENT = "statement/{id}"
    const val SLIP = "slip/{id}"
    const val ACTIVITY = "activity?warehouseId={warehouseId}&personId={personId}"

    // Insights and settings
    const val REPORTS = "reports"
    const val DUES = "dues"
    const val SETTINGS_PROFILE = "settings_profile"
    const val SETTINGS_DATA = "settings_data"
    const val SETTINGS_ACCOUNT = "settings_account"
    const val DELETE_ACCOUNT = "delete_account"

    // Argument names
    const val ARG_ID = "id"
    const val ARG_PERSON_ID = "personId"
    const val ARG_DELIVERY_ID = "deliveryId"
    const val ARG_WAREHOUSE_ID = "warehouseId"
    const val ARG_KIND = "kind"

    val TABS: Set<String> = setOf(HOME, STOCK, PEOPLE, MORE)

    /** Screens that keep the bottom bar visible: the four tabs plus the pages reached from More. */
    val WITH_BOTTOM_BAR: Set<String> = TABS + setOf(REPORTS, DUES, SETTINGS_PROFILE, SETTINGS_DATA, SETTINGS_ACCOUNT)

    fun advance(personId: String? = null) = optional("advance", ARG_PERSON_ID to personId)
    fun payLaborer(personId: String? = null) = optional("pay_laborer", ARG_PERSON_ID to personId)
    fun receive(personId: String? = null, deliveryId: String? = null) =
        optional("receive", ARG_PERSON_ID to personId, ARG_DELIVERY_ID to deliveryId)

    fun person(id: String) = "person/$id"
    fun personEdit(kind: String? = null, id: String? = null) = optional("person_edit", ARG_KIND to kind, ARG_ID to id)
    fun warehouse(id: String) = "warehouse/$id"
    fun warehouseEdit(id: String? = null) = optional("warehouse_edit", ARG_ID to id)
    fun adjust(id: String) = "adjust/$id"
    fun entry(id: String) = "entry/$id"
    fun invoice(id: String) = "invoice/$id"
    fun statement(id: String) = "statement/$id"
    fun slip(id: String) = "slip/$id"
    fun activity(warehouseId: String? = null, personId: String? = null) =
        optional("activity", ARG_WAREHOUSE_ID to warehouseId, ARG_PERSON_ID to personId)

    private fun optional(base: String, vararg args: Pair<String, String?>): String {
        val present = args.filter { it.second != null }
        if (present.isEmpty()) return base
        return base + "?" + present.joinToString("&") { (name, value) -> "$name=$value" }
    }
}
