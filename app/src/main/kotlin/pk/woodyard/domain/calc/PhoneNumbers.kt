package pk.woodyard.domain.calc

import java.net.URLEncoder

object PhoneNumbers {
    /** Digits only, e.g. "+92 300 1234567" -> "923001234567". Returns null when too short to be a number. */
    fun toInternationalDigits(raw: String, defaultCountryCode: String = "92"): String? {
        var digits = raw.filter { it.isDigit() }
        if (digits.startsWith("00")) digits = digits.drop(2)
        digits = when {
            digits.startsWith(defaultCountryCode) && digits.length >= 11 -> digits
            digits.startsWith("0") -> defaultCountryCode + digits.drop(1)
            digits.length == 10 -> defaultCountryCode + digits
            else -> digits
        }
        return digits.takeIf { it.length in 10..15 }
    }

    fun isValid(raw: String): Boolean = toInternationalDigits(raw) != null

    /** A wa.me link that opens a WhatsApp chat with the number, optionally with a prefilled message. */
    fun whatsAppLink(raw: String, message: String?): String? {
        val digits = toInternationalDigits(raw) ?: return null
        val base = "https://wa.me/$digits"
        return if (message.isNullOrBlank()) base else base + "?text=" + URLEncoder.encode(message, "UTF-8")
    }
}
