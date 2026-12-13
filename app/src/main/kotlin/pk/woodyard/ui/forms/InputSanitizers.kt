package pk.woodyard.ui.forms

internal fun String.onlyDigits(): String = filter(Char::isDigit)

internal fun String.onlyDecimal(): String {
    val filtered = filter { it.isDigit() || it == '.' }
    val firstDot = filtered.indexOf('.')
    return if (firstDot < 0) {
        filtered
    } else {
        filtered.take(firstDot + 1) + filtered.drop(firstDot + 1).replace(".", "")
    }
}
