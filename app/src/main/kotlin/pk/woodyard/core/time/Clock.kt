package pk.woodyard.core.time

import java.lang.System
import pk.woodyard.domain.calc.EpochDays

/** Source of "now" so business rules that depend on today's date can be tested. */
interface Clock {
    fun nowMillis(): Long
    fun todayEpochDay(): Long

    object System : Clock {
        override fun nowMillis(): Long = System.currentTimeMillis()
        override fun todayEpochDay(): Long = EpochDays.fromMillis(nowMillis())
    }
}
