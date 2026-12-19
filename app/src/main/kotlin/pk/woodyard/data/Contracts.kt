package pk.woodyard.data

import kotlinx.coroutines.flow.StateFlow
import pk.woodyard.core.query.QueryState
import pk.woodyard.domain.model.BusinessProfile
import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.Ledger
import pk.woodyard.domain.model.Person
import pk.woodyard.domain.model.Warehouse

/** A compressed photo waiting to be stored together with the entry it belongs to. */
class SlipDraft(val id: String, val bytes: ByteArray)

/** The public face of a delivery invoice, readable by anyone who knows the verify code. */
data class PublishedInvoice(
    val code: String,
    val invoiceNumber: Int,
    val businessName: String,
    val businessCity: String,
    val receiverName: String,
    val weightKg: Long,
    val trucks: String,
    val totalPaisa: Long,
    val paidPaisa: Long,
    val issuedEpochDay: Long,
    val isVoided: Boolean,
)

/**
 * The signed-in business's records. This is the single source of truth: every screen derives what it shows
 * from [ledger] and writes through the functions below.
 *
 * Writes are accepted locally first and synced when the device is online; [Ledger.hasPendingWrites] tells the
 * UI when something is still waiting, so a save is never presented as server-confirmed when it is not.
 */
interface LedgerRepository {
    val ledger: StateFlow<QueryState<Ledger>>

    /** Restarts reading after a failure such as a permission or network error. */
    fun retry()

    /** A new unique id that works offline. */
    fun newId(): String

    suspend fun saveProfile(profile: BusinessProfile)
    suspend fun saveWarehouse(warehouse: Warehouse)
    suspend fun savePerson(person: Person)

    /** Stores the entry, its photos and, for deliveries, the public invoice in one atomic write. */
    suspend fun saveEntry(entry: Entry, slips: List<SlipDraft>, invoice: PublishedInvoice? = null)

    /** Marks an entry as voided; it stops counting everywhere but stays visible in the history. */
    suspend fun voidEntry(entry: Entry)
}

interface SlipRepository {
    /** The stored JPEG bytes of a slip, or null when it cannot be found. */
    suspend fun load(slipId: String): ByteArray?
}

interface InvoiceVerifier {
    /** Returns the published invoice for a normalized code, or null when no such invoice exists. */
    suspend fun verify(code: String): PublishedInvoice?
}

sealed interface AuthState {
    data object Loading : AuthState
    data object SignedOut : AuthState
    data class SignedIn(val uid: String, val email: String, val displayName: String) : AuthState
}

interface AuthRepository {
    val state: StateFlow<AuthState>
    suspend fun signIn(email: String, password: String)
    suspend fun createAccount(name: String, email: String, password: String)
    suspend fun sendPasswordReset(email: String)
    suspend fun signOut()

    /** Re-checks the password, erases the business data and the account itself. Needs a connection. */
    suspend fun deleteAccount(password: String)
}
