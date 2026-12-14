package pk.woodyard.domain.formatting

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Shared display formatting rules from the Lakri design-system specification.
 * These functions format values only; they do not perform or persist business calculations.
 */
object YardFormatters {
    private val numberSymbols = DecimalFormatSymbols(Locale.US)

    fun money(amount: BigDecimal, includePositiveSign: Boolean = false): String {
        val roundedAmount = amount.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()
        val sign = when {
            roundedAmount.signum() < 0 -> "−"
            includePositiveSign && roundedAmount.signum() > 0 -> "+"
            else -> ""
        }
        val formatted = DecimalFormat("#,##0.##", numberSymbols)
            .format(roundedAmount.abs())
        return "Rs $sign$formatted"
    }

    /** Formats a count or quantity without adding a currency symbol. */
    fun quantity(value: BigDecimal): String {
        val rounded = value.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()
        return DecimalFormat("#,##0.##", numberSymbols).format(rounded)
    }

    /** e.g. 20.67 -> "20.67 CFT". */
    fun cubicFeet(value: BigDecimal): String {
        val rounded = value.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros()
        val formatted = DecimalFormat("#,##0.##", numberSymbols).format(rounded)
        return "$formatted CFT"
    }

    /** 1 munn = 40 kg; e.g. 1,630 kg -> "40 munn 30 kg". */
    fun weightParts(totalKilograms: Long): String {
        require(totalKilograms >= 0) { "Weight cannot be negative." }
        val munn = totalKilograms / KILOGRAMS_PER_MUNN
        val kilograms = totalKilograms % KILOGRAMS_PER_MUNN
        return when {
            munn == 0L -> "$kilograms kg"
            kilograms == 0L -> "$munn munn"
            else -> "$munn munn $kilograms kg"
        }
    }

    /** e.g. 1,630 kg -> "40.75 munn". Uses three decimal places to avoid losing kg precision. */
    fun weightInMunn(totalKilograms: Long): String {
        require(totalKilograms >= 0) { "Weight cannot be negative." }
        val munn = BigDecimal.valueOf(totalKilograms)
            .divide(BigDecimal.valueOf(KILOGRAMS_PER_MUNN), 3, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        return "${munn.toPlainString()} munn"
    }

    /** e.g. 1,630 kg -> "1,630 kg". */
    fun kilograms(totalKilograms: Long): String {
        require(totalKilograms >= 0) { "Weight cannot be negative." }
        val formatted = DecimalFormat("#,##0", numberSymbols).format(totalKilograms)
        return "$formatted kg"
    }

    /** e.g. 13 Dec 2026. The caller may provide a timezone for deterministic output. */
    fun date(value: Date, timeZone: TimeZone = TimeZone.getDefault()): String =
        formatter("d MMM yyyy", timeZone).format(value)

    /** e.g. 4:12 pm. The caller may provide a timezone for deterministic output. */
    fun time(value: Date, timeZone: TimeZone = TimeZone.getDefault()): String =
        formatter("h:mm a", timeZone).format(value).lowercase(Locale.ENGLISH)

    private fun formatter(pattern: String, timeZone: TimeZone) =
        SimpleDateFormat(pattern, Locale.ENGLISH).apply {
            this.timeZone = timeZone
        }

    private const val KILOGRAMS_PER_MUNN = 40L
}
