package pk.woodyard.app

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

enum class AppLanguage(val tag: String) {
    ENGLISH("en"),
    URDU("ur"),
    ;

    companion object {
        fun fromTag(tag: String?): AppLanguage = entries.firstOrNull { it.tag == tag } ?: ENGLISH
    }
}

/** Small device-local settings. The business data itself lives in Firestore, not here. */
class AppPreferences(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    var language: AppLanguage
        get() = AppLanguage.fromTag(preferences.getString(KEY_LANGUAGE, null))
        set(value) {
            preferences.edit().putString(KEY_LANGUAGE, value.tag).apply()
        }

    private companion object {
        const val FILE = "wood_yard_preferences"
        const val KEY_LANGUAGE = "language"
    }
}

/**
 * Applies the saved app language to an Activity's resources. Compose reads strings and layout direction
 * from these resources, so Urdu switches the whole screen to right-to-left.
 */
object LocaleContext {
    fun wrap(base: Context): Context {
        val language = AppPreferences(base).language
        val locale = Locale.forLanguageTag(language.tag)
        Locale.setDefault(locale)
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(locale)
        return base.createConfigurationContext(configuration)
    }
}
