package pk.woodyard.app

import android.app.Application
import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.StateFlow
import pk.woodyard.core.error.ErrorMessages
import pk.woodyard.core.feedback.FeedbackBus
import pk.woodyard.core.query.QueryState
import pk.woodyard.core.query.summaries
import pk.woodyard.core.time.Clock
import pk.woodyard.data.AuthRepository
import pk.woodyard.data.InvoiceVerifier
import pk.woodyard.data.LedgerRepository
import pk.woodyard.data.SlipRepository
import pk.woodyard.data.firebase.FirebaseAuthRepository
import pk.woodyard.data.firebase.FirebaseProvider
import pk.woodyard.data.firebase.FirestoreInvoiceVerifier
import pk.woodyard.data.firebase.FirestoreLedgerRepository
import pk.woodyard.data.firebase.FirestoreSlipRepository
import pk.woodyard.domain.calc.LedgerSummary
import java.security.SecureRandom

/** Everything that belongs to one signed-in user. Closed on sign-out so nothing leaks to the next account. */
class Session(
    val uid: String,
    val ledger: LedgerRepository,
    val summary: StateFlow<QueryState<LedgerSummary>>,
    val slips: SlipRepository,
    private val scope: CoroutineScope,
) {
    /**
     * Holds every ViewModel of the signed-in screens. It outlives rotation and language changes (the session does)
     * and is cleared together with the session, so the next account can never see the previous one's screens.
     */
    val viewModelStore = ViewModelStore()

    fun close() {
        viewModelStore.clear()
        scope.cancel()
    }
}

/**
 * Hand-written dependency container. The app is small enough that a DI framework would add build
 * complexity without removing code; each dependency is created once and shared.
 */
class AppContainer(application: Application) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val clock: Clock = Clock.System
    val random: SecureRandom = SecureRandom()
    val preferences = AppPreferences(application)
    val feedback = FeedbackBus()
    val firebase = FirebaseProvider(application)
    val appContext: Application = application

    val auth: AuthRepository? by lazy {
        if (firebase.isConfigured) FirebaseAuthRepository(firebase.auth(), firebase.firestore(), appScope) else null
    }

    val invoiceVerifier: InvoiceVerifier? by lazy {
        if (firebase.isConfigured) FirestoreInvoiceVerifier(firebase.firestore()) else null
    }

    private var activeSession: Session? = null

    /** Returns the session for [uid], replacing a different user's session. Call from the main thread. */
    fun openSession(uid: String): Session {
        activeSession?.let { existing ->
            if (existing.uid == uid) return existing
            existing.close()
        }
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val firestore = firebase.firestore()
        val ledgerRepository = FirestoreLedgerRepository(
            firestore = firestore,
            uid = uid,
            scope = scope,
            clock = clock::nowMillis,
            onLateFailure = { failure -> feedback.show(ErrorMessages.from(failure)) },
        )
        val session = Session(
            uid = uid,
            ledger = ledgerRepository,
            summary = ledgerRepository.summaries(scope),
            slips = FirestoreSlipRepository(firestore, uid),
            scope = scope,
        )
        activeSession = session
        return session
    }

    fun closeSession(uid: String) {
        val session = activeSession ?: return
        if (session.uid == uid) {
            session.close()
            activeSession = null
        }
    }

    /** Closes whichever session is open; called when the auth state becomes signed-out. */
    fun closeActiveSession() {
        activeSession?.close()
        activeSession = null
    }

    fun requireSession(): Session = checkNotNull(activeSession) { "No signed-in session." }
}
