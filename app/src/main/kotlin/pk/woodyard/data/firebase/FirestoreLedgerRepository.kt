package pk.woodyard.data.firebase

import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.WriteBatch
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import pk.woodyard.core.error.ErrorMessages
import pk.woodyard.core.query.QueryState
import pk.woodyard.data.LedgerRepository
import pk.woodyard.data.PublishedInvoice
import pk.woodyard.data.SlipDraft
import pk.woodyard.domain.model.BusinessProfile
import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody
import pk.woodyard.domain.model.Ledger
import pk.woodyard.domain.model.Person
import pk.woodyard.domain.model.Warehouse

/**
 * Firestore-backed ledger for one signed-in user.
 *
 * Firestore applies a write to its local cache immediately and sends it when the network allows. A save
 * therefore waits briefly for the server and, if the device is offline, reports success as "queued":
 * [Ledger.hasPendingWrites] stays true until the server confirms, and a later server rejection is
 * published through [onLateFailure] instead of being lost.
 */
class FirestoreLedgerRepository(
    private val firestore: FirebaseFirestore,
    private val uid: String,
    scope: CoroutineScope,
    private val clock: () -> Long,
    private val onLateFailure: (Throwable) -> Unit,
) : LedgerRepository {

    private val userDoc: DocumentReference = firestore.collection(USERS).document(uid)
    private val warehouses: CollectionReference = userDoc.collection(WAREHOUSES)
    private val people: CollectionReference = userDoc.collection(PEOPLE)
    private val entries: CollectionReference = userDoc.collection(ENTRIES)
    private val slips: CollectionReference = userDoc.collection(SLIPS)
    private val publicInvoices: CollectionReference = firestore.collection(PUBLIC_INVOICES)

    private class Snap<T>(val items: List<T>, val pending: Boolean)

    private val retryCount = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    override val ledger: StateFlow<QueryState<Ledger>> = retryCount
        .flatMapLatest { observeLedger() }
        .stateIn(scope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), QueryState.Loading)

    override fun retry() {
        retryCount.update { it + 1 }
    }

    private fun observeLedger(): Flow<QueryState<Ledger>> = combine(
        profileFlow(),
        collectionFlow(warehouses) { id, data -> LedgerMappers.warehouseFromMap(id, data) },
        collectionFlow(people) { id, data -> LedgerMappers.personFromMap(id, data) },
        collectionFlow(entries) { id, data -> LedgerMappers.entryFromMap(id, data) },
    ) { profile, warehouseSnap, peopleSnap, entrySnap ->
        val state: QueryState<Ledger> = QueryState.Success(
            Ledger(
                profile = profile.items.firstOrNull(),
                warehouses = warehouseSnap.items,
                people = peopleSnap.items,
                entries = entrySnap.items,
                hasPendingWrites = profile.pending || warehouseSnap.pending || peopleSnap.pending || entrySnap.pending,
            ),
        )
        state
    }.catch { failure ->
        ErrorMessages.rethrowIfCancelled(failure)
        val failed: QueryState<Ledger> = QueryState.Failure(ErrorMessages.from(FirebaseErrors.wrap(failure)))
        emit(failed)
    }.onStart {
        val loading: QueryState<Ledger> = QueryState.Loading
        emit(loading)
    }

    override fun newId(): String = entries.document().id

    override suspend fun saveProfile(profile: BusinessProfile) {
        val batch = firestore.batch()
        batch.set(userDoc, mapOf("profile" to LedgerMappers.profileToMap(profile)), SetOptions.merge())
        commit(batch)
    }

    override suspend fun saveWarehouse(warehouse: Warehouse) {
        val batch = firestore.batch()
        batch.set(warehouses.document(warehouse.id), LedgerMappers.warehouseToMap(warehouse))
        commit(batch)
    }

    override suspend fun savePerson(person: Person) {
        val batch = firestore.batch()
        batch.set(people.document(person.id), LedgerMappers.personToMap(person))
        commit(batch)
    }

    override suspend fun saveEntry(entry: Entry, slips: List<SlipDraft>, invoice: PublishedInvoice?) {
        val batch = firestore.batch()
        slips.forEach { slip ->
            batch.set(
                this.slips.document(slip.id),
                mapOf("bytes" to Blob.fromBytes(slip.bytes), "createdAt" to clock(), "entryId" to entry.id),
            )
        }
        batch.set(entries.document(entry.id), LedgerMappers.entryToMap(entry))
        if (invoice != null) {
            batch.set(publicInvoices.document(invoice.code), invoiceToMap(invoice))
        }
        commit(batch)
    }

    override suspend fun voidEntry(entry: Entry) {
        val batch = firestore.batch()
        batch.set(entries.document(entry.id), mapOf("voidedAt" to clock()), SetOptions.merge())
        val body = entry.body
        if (body is EntryBody.Delivery && body.verifyCode.isNotBlank()) {
            batch.set(publicInvoices.document(body.verifyCode), mapOf("isVoided" to true), SetOptions.merge())
        }
        commit(batch)
    }

    private fun invoiceToMap(invoice: PublishedInvoice): Map<String, Any?> = mapOf(
        "ownerUid" to uid,
        "invoiceNumber" to invoice.invoiceNumber.toLong(),
        "businessName" to invoice.businessName,
        "businessCity" to invoice.businessCity,
        "receiverName" to invoice.receiverName,
        "weightKg" to invoice.weightKg,
        "trucks" to invoice.trucks,
        "totalPaisa" to invoice.totalPaisa,
        "paidPaisa" to invoice.paidPaisa,
        "issuedEpochDay" to invoice.issuedEpochDay,
        "isVoided" to invoice.isVoided,
    )

    /** Waits briefly for the server; an offline device keeps the write queued locally and reports success. */
    private suspend fun commit(batch: WriteBatch) {
        val task: Task<Void> = batch.commit()
        val acknowledged: Boolean = try {
            withTimeoutOrNull(ACK_TIMEOUT_MS) {
                task.await()
                true
            } ?: false
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            throw FirebaseErrors.wrap(failure)
        }
        if (!acknowledged) {
            task.addOnFailureListener { failure -> onLateFailure(FirebaseErrors.wrap(failure)) }
        }
    }

    private fun profileFlow(): Flow<Snap<BusinessProfile>> = callbackFlow {
        val registration = userDoc.addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                @Suppress("UNCHECKED_CAST")
                val raw = snapshot.get("profile") as? Map<String, Any?>
                val profile = LedgerMappers.profileFromMap(raw)
                trySend(Snap(listOfNotNull(profile), snapshot.metadata.hasPendingWrites()))
            }
        }
        awaitClose { registration.remove() }
    }

    private fun <T> collectionFlow(
        collection: CollectionReference,
        map: (String, Map<String, Any?>) -> T?,
    ): Flow<Snap<T>> = callbackFlow {
        val registration = collection.addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val items = snapshot.documents.mapNotNull { document ->
                    document.data?.let { data -> map(document.id, data) }
                }
                trySend(Snap(items, snapshot.metadata.hasPendingWrites()))
            }
        }
        awaitClose { registration.remove() }
    }

    private companion object {
        const val ACK_TIMEOUT_MS = 3_000L
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
