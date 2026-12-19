package pk.woodyard.domain.calc

import java.util.Calendar
import java.util.Date
import java.util.TimeZone

/** Calendar days are stored as days since 1970-01-01 in the user's local time zone. */
object EpochDays {
    const val MILLIS_PER_DAY: Long = 86_400_000L

    private val utc: TimeZone = TimeZone.getTimeZone("UTC")

    fun fromMillis(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): Long {
        val local = millis + timeZone.getOffset(millis)
        return Math.floorDiv(local, MILLIS_PER_DAY)
    }

    /** A date at midnight UTC that formats as the stored calendar day when [utcZone] is used for formatting. */
    fun toDate(epochDay: Long): Date = Date(epochDay * MILLIS_PER_DAY)

    val utcZone: TimeZone get() = utc

    /** Epoch day of a date-picker selection, which Material reports as midnight UTC of the picked day. */
    fun fromPickerMillis(utcMillis: Long): Long = Math.floorDiv(utcMillis, MILLIS_PER_DAY)

    fun toPickerMillis(epochDay: Long): Long = epochDay * MILLIS_PER_DAY

    fun startOfMonth(epochDay: Long): Long {
        val calendar = Calendar.getInstance(utc)
        calendar.timeInMillis = epochDay * MILLIS_PER_DAY
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        return Math.floorDiv(calendar.timeInMillis, MILLIS_PER_DAY)
    }
}

enum class ReportPeriod { TODAY, WEEK, MONTH }

object ReportRanges {
    /** WEEK is the last seven days including today; MONTH is the current calendar month so far. */
    fun rangeFor(period: ReportPeriod, today: Long): DayRange = when (period) {
        ReportPeriod.TODAY -> DayRange(today, today)
        ReportPeriod.WEEK -> DayRange(today - 6L, today)
        ReportPeriod.MONTH -> DayRange(EpochDays.startOfMonth(today), today)
    }
}
