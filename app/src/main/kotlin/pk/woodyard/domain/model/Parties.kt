package pk.woodyard.domain.model

enum class PersonKind { LABORER, RECEIVER, ARRI }

enum class PaymentMethod { CASH, BANK, EASYPAISA, JAZZCASH }

enum class ExpenseCategory { TRUCK_RENT, FUEL, LOADING, WAREHOUSE_RENT, OTHER }

/**
 * A laborer, receiver (factory, kiln, patha) or arri (sawmill / furniture shop that holds an advance).
 * [ratePerMunn] is only used for laborers; [detail] is a free description such as "Brick kiln · Kasur Road".
 */
data class Person(
    val id: String,
    val kind: PersonKind,
    val name: String,
    val phone: String,
    val city: String,
    val detail: String,
    val ratePerMunn: Money?,
    val sendSlipsOnWhatsApp: Boolean,
    val archived: Boolean,
)

data class Warehouse(
    val id: String,
    val name: String,
    val city: String,
    val address: String,
    val keeperName: String,
    val keeperPhone: String,
    val openingWeight: Weight,
    /** Cost of the opening stock per munn; zero when unknown. */
    val openingRatePerMunn: Money,
    val archived: Boolean,
)

data class BusinessProfile(
    val businessName: String,
    val city: String,
    val phone: String,
)
