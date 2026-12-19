package pk.woodyard.domain.rules

import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.Weight

/** Parsing of text typed into number fields. Empty text means zero; anything else must be whole digits. */
object Inputs {
    private const val MAX_DIGITS = 12

    /** Removes grouping commas and spaces typed or pasted by the user. */
    fun digitsOnly(raw: String): String = raw.filter { it.isDigit() }.take(MAX_DIGITS)

    fun wholeNumber(raw: String): Long? {
        val cleaned = raw.replace(",", "").trim()
        if (cleaned.isEmpty()) return 0L
        if (cleaned.length > MAX_DIGITS || !cleaned.all { it.isDigit() }) return null
        return cleaned.toLong()
    }

    fun rupees(raw: String): Money? = wholeNumber(raw)?.let { Money.ofRupees(it) }

    /** Total weight from separate munn and kg fields; kg above 39 simply carries over into munn. */
    fun weight(munn: String, kg: String): Weight? {
        val m = wholeNumber(munn) ?: return null
        val k = wholeNumber(kg) ?: return null
        return Weight.of(m, k)
    }
}
