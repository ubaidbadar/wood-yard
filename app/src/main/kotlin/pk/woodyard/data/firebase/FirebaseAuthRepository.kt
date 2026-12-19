package pk.woodyard.data.firebase

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.tasks.await
import pk.woodyard.data.AuthRepository
import pk.woodyard.data.AuthState

class FirebaseAuthRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    scope: CoroutineScope,
) : AuthRepository {

    override val state: StateFlow<AuthState> = callbackFlow<AuthState> {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser.toAuthState())
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.stateIn(scope, SharingStarted.Eagerly, AuthState.Loading)

    override suspend fun signIn(email: String, password: String) = guarded {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        Unit
    }

    override suspend fun createAccount(name: String, email: String, password: String) = guarded {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val request = UserProfileChangeRequest.Builder().setDisplayName(name.trim()).build()
        result.user?.updateProfile(request)?.await()
        Unit
    }

    override suspend fun sendPasswordReset(email: String) = guarded {
        auth.sendPasswordResetEmail(email.trim()).await()
        Unit
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    override suspend fun deleteAccount(password: String) = guarded {
        val user = auth.currentUser ?: return@guarded
        val email = user.email.orEmpty()
        user.reauthenticate(EmailAuthProvider.getCredential(email, password)).await()
        eraseBusinessData(user.uid)
        user.delete().await()
    }

    private suspend fun eraseBusinessData(uid: String) {
        val userDoc = firestore.collection(USERS).document(uid)
        for (collection in listOf(ENTRIES, SLIPS, PEOPLE, WAREHOUSES)) {
            val documents = userDoc.collection(collection).get().await().documents
            documents.chunked(DELETE_BATCH_SIZE).forEach { chunk ->
                val batch = firestore.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
        }
        val invoices = firestore.collection(PUBLIC_INVOICES).whereEqualTo("ownerUid", uid).get().await().documents
        invoices.chunked(DELETE_BATCH_SIZE).forEach { chunk ->
            val batch = firestore.batch()
            chunk.forEach { batch.delete(it.reference) }
            batch.commit().await()
        }
        userDoc.delete().await()
    }

    private suspend fun guarded(block: suspend () -> Unit) {
        try {
            block()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            throw FirebaseErrors.wrap(failure)
        }
    }

    private fun FirebaseUser?.toAuthState(): AuthState =
        if (this == null) {
            AuthState.SignedOut
        } else {
            AuthState.SignedIn(uid = uid, email = email.orEmpty(), displayName = displayName.orEmpty())
        }

    private companion object {
        const val DELETE_BATCH_SIZE = 400
    }
}
