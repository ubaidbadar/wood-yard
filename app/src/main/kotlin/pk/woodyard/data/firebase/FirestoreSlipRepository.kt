package pk.woodyard.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import pk.woodyard.data.SlipRepository

class FirestoreSlipRepository(
    firestore: FirebaseFirestore,
    uid: String,
) : SlipRepository {
    private val slips = firestore.collection(USERS).document(uid).collection(SLIPS)

    /** Reads the local cache first so a photo taken offline opens instantly, then falls back to the server. */
    override suspend fun load(slipId: String): ByteArray? {
        val reference = slips.document(slipId)
        val cached = try {
            reference.get(Source.CACHE).await().getBlob(FIELD_BYTES)?.toBytes()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (miss: Exception) {
            null
        }
        if (cached != null) return cached
        return try {
            reference.get().await().getBlob(FIELD_BYTES)?.toBytes()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            throw FirebaseErrors.wrap(failure)
        }
    }

    private companion object {
        const val FIELD_BYTES = "bytes"
    }
}
