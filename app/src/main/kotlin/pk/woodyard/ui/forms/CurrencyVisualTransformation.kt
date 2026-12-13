package pk.woodyard.ui.forms

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

internal fun groupIntegerDigits(value: String): String {
    val digits = value.filter(Char::isDigit)
    if (digits.isEmpty()) return ""
    return digits.reversed().chunked(3).joinToString(",").reversed()
}

internal object YardThousandsSeparatorTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val formatted = groupIntegerDigits(raw)
        val separatorPositions = buildList {
            val firstGroupSize = raw.length % 3
            var position = if (firstGroupSize == 0) 3 else firstGroupSize
            while (position < raw.length) {
                add(position)
                position += 3
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, raw.length)
                return safeOffset + separatorPositions.count { it <= safeOffset }
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safeOffset = offset.coerceIn(0, formatted.length)
                return formatted.take(safeOffset).count(Char::isDigit)
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}
