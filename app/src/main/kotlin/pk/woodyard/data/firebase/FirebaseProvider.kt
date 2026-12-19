package pk.woodyard.data.firebase

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import pk.woodyard.BuildConfig

/**
 * Creates the Firebase app from build-time values instead of a committed google-services.json,
 * so no project identifiers or keys live in the repository. See docs/firebase-setup.md.
 */
class FirebaseProvider(private val context: Context) {
    val isConfigured: Boolean =
        BuildConfig.FIREBASE_API_KEY.isNotBlank() &&
            BuildConfig.FIREBASE_APP_ID.isNotBlank() &&
            BuildConfig.FIREBASE_PROJECT_ID.isNotBlank()

    private val app: FirebaseApp by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        check(isConfigured) { "Firebase is not configured." }
        FirebaseApp.getApps(context).firstOrNull() ?: FirebaseApp.initializeApp(
            context,
            FirebaseOptions.Builder()
                .setApiKey(BuildConfig.FIREBASE_API_KEY)
                .setApplicationId(BuildConfig.FIREBASE_APP_ID)
                .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
                .build(),
        )
    }

    fun auth(): FirebaseAuth = FirebaseAuth.getInstance(app)

    /** Firestore keeps a persistent offline cache on Android by default, which is what lets writes queue offline. */
    fun firestore(): FirebaseFirestore = FirebaseFirestore.getInstance(app)
}
