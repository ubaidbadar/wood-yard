package pk.woodyard.ui.common

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import pk.woodyard.R
import pk.woodyard.domain.calc.EpochDays
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.Weight
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Display formatting for money, weights and dates in the current app language.
 * Numbers always use Western digits with comma grouping so amounts stay easy to compare at a glance.
 */
class Formats(private val context: Context) {
    private val symbols = DecimalFormatSymbols(Locale.US)
    private val locale: Locale = Locale.Builder()
        .setLanguageTag(context.resources.configuration.locales[0].toLanguageTag())
        .setUnicodeLocaleKeyword("nu", "latn")
        .build()

    fun number(value: Long): String = DecimalFormat("#,##0", symbols).format(value)

    fun money(amount: Money, showPlus: Boolean = false): String {
        val paisa = Math.abs(amount.paisa)
        val whole = paisa / Money.PAISA_PER_RUPEE
        val fraction = paisa % Money.PAISA_PER_RUPEE
        val text = if (fraction == 0L) {
            number(whole)
        } else {
            number(whole) + "." + fraction.toString().padStart(2, '0')
        }
        val sign = when {
            amount.paisa < 0L -> "−"
            showPlus && amount.paisa > 0L -> "+"
            else -> ""
        }
        return sign + context.getString(R.string.format_rupees, text)
    }

    /** "40 munn 30 kg", "40 munn" or "30 kg". Negative weights keep their sign. */
    fun weight(weight: Weight): String {
        val sign = if (weight.isNegative) "−" else ""
        val kg = Math.abs(weight.kg)
        val munn = kg / Weight.KG_PER_MUNN
        val rest = kg % Weight.KG_PER_MUNN
        val text = when {
            munn == 0L -> context.getString(R.string.format_kg, number(rest))
            rest == 0L -> context.getString(R.string.format_munn, number(munn))
            else -> context.getString(R.string.format_munn_kg, number(munn), number(rest))
        }
        return sign + text
    }

    fun kilograms(weight: Weight): String = context.getString(R.string.format_kg, number(weight.kg))

    fun rate(rate: Money): String = context.getString(R.string.format_rate_per_munn, money(rate))

    /** A stored calendar day, for example 13 Dec 2026. */
    fun day(epochDay: Long): String =
        SimpleDateFormat("d MMM yyyy", locale).apply { timeZone = EpochDays.utcZone }.format(EpochDays.toDate(epochDay))

    fun time(millis: Long): String =
        SimpleDateFormat("h:mm a", locale).apply { timeZone = TimeZone.getDefault() }.format(Date(millis))

    fun dayAndTime(epochDay: Long, createdAt: Long): String = day(epochDay) + " · " + time(createdAt)
}

@Composable
fun rememberFormats(): Formats {
    val context = LocalContext.current
    return remember(context) { Formats(context) }
}
