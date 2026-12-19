package pk.woodyard.data.firebase

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestoreException
import pk.woodyard.R
import pk.woodyard.core.error.AppException
import pk.woodyard.core.text.UiText
import pk.woodyard.core.text.uiText

/** Turns Firebase exceptions into [AppException]s with localized text, so screens never see SDK types. */
internal object FirebaseErrors {
    fun wrap(throwable: Throwable): Throwable = when (throwable) {
        is AppException -> throwable
        is FirebaseNetworkException -> AppException(uiText(R.string.error_network), throwable)
        is FirebaseTooManyRequestsException -> AppException(uiText(R.string.auth_error_too_many), throwable)
        is FirebaseAuthException -> AppException(authMessage(throwable.errorCode), throwable)
        is FirebaseFirestoreException -> AppException(firestoreMessage(throwable.code), throwable)
        else -> throwable
    }

    fun authMessage(errorCode: String): UiText = when (errorCode) {
        "ERROR_INVALID_EMAIL" -> uiText(R.string.error_email_invalid)
        "ERROR_EMAIL_ALREADY_IN_USE" -> uiText(R.string.auth_error_email_in_use)
        "ERROR_WEAK_PASSWORD" -> uiText(R.string.auth_error_weak_password)
        "ERROR_INVALID_CREDENTIAL",
        "ERROR_INVALID_LOGIN_CREDENTIALS",
        "ERROR_WRONG_PASSWORD",
        "ERROR_USER_NOT_FOUND" -> uiText(R.string.auth_error_credentials)
        "ERROR_USER_DISABLED" -> uiText(R.string.auth_error_disabled)
        "ERROR_REQUIRES_RECENT_LOGIN" -> uiText(R.string.auth_error_recent_login)
        "ERROR_TOO_MANY_REQUESTS" -> uiText(R.string.auth_error_too_many)
        "ERROR_NETWORK_REQUEST_FAILED" -> uiText(R.string.error_network)
        else -> uiText(R.string.error_unknown)
    }

    private fun firestoreMessage(code: FirebaseFirestoreException.Code): UiText = when (code) {
        FirebaseFirestoreException.Code.UNAVAILABLE,
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> uiText(R.string.error_network)
        FirebaseFirestoreException.Code.PERMISSION_DENIED,
        FirebaseFirestoreException.Code.UNAUTHENTICATED -> uiText(R.string.error_permission)
        else -> uiText(R.string.error_unknown)
    }
}
