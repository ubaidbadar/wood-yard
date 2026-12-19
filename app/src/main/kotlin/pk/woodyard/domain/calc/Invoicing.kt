package pk.woodyard.domain.calc

import pk.woodyard.domain.model.Entry
import pk.woodyard.domain.model.EntryBody

/** Invoice numbers and the code a receiver can use to check that an invoice is genuine. */
object Invoicing {
    // No 0/O or 1/I/L so a code read aloud over the phone is not ambiguous.
    private const val ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
    private const val CODE_SUFFIX_LENGTH = 6

    fun nextNumber(entries: List<Entry>): Int =
        (entries.mapNotNull { (it.body as? EntryBody.Delivery)?.invoiceNumber }.maxOrNull() ?: 0) + 1

    /** e.g. 142 -> "D-0142". */
    fun displayNumber(number: Int): String = "D-" + number.toString().padStart(4, '0')

    /** e.g. 142 with suffix "7XQ9KM" -> "D0142-7XQ9KM". [nextIndex] must return a value in 0 until the bound. */
    fun newVerifyCode(number: Int, nextIndex: (Int) -> Int): String {
        val suffix = buildString {
            repeat(CODE_SUFFIX_LENGTH) { append(ALPHABET[nextIndex(ALPHABET.length)]) }
        }
        return "D" + number.toString().padStart(4, '0') + "-" + suffix
    }

    /** Upper-cases and strips spaces so "d0142 7xq9km" matches "D0142-7XQ9KM". Returns null when the shape is wrong. */
    fun normalizeCode(raw: String): String? {
        val compact = raw.uppercase().filter { it.isLetterOrDigit() }
        val prefix = compact.take(5)
        val suffix = compact.drop(5)
        if (prefix.length != 5 || prefix[0] != 'D' || !prefix.drop(1).all { it.isDigit() }) return null
        if (suffix.length != CODE_SUFFIX_LENGTH || !suffix.all { it in ALPHABET }) return null
        return "$prefix-$suffix"
    }
}
