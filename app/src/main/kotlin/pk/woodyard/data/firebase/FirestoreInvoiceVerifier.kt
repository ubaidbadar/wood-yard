package pk.woodyard.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import pk.woodyard.data.InvoiceVerifier
import pk.woodyard.data.PublishedInvoice

class FirestoreInvoiceVerifier(private val firestore: FirebaseFirestore) : InvoiceVerifier {
    override suspend fun verify(code: String): PublishedInvoice? {
        val snapshot = try {
            firestore.collection(PUBLIC_INVOICES).document(code).get().await()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            throw FirebaseErrors.wrap(failure)
        }
        val data = snapshot.data ?: return null
        val doc = Doc(data)
        return PublishedInvoice(
            code = code,
            invoiceNumber = doc.long("invoiceNumber").toInt(),
            businessName = doc.string("businessName"),
            businessCity = doc.string("businessCity"),
            receiverName = doc.string("receiverName"),
            weightKg = doc.long("weightKg"),
            trucks = doc.string("trucks"),
            totalPaisa = doc.long("totalPaisa"),
            paidPaisa = doc.long("paidPaisa"),
            issuedEpochDay = doc.long("issuedEpochDay"),
            isVoided = doc.bool("isVoided"),
        )
    }
}
