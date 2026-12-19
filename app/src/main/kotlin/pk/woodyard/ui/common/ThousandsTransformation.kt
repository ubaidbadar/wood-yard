package pk.woodyard.ui.common

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Shows 1250000 as 1,250,000 while the field still holds plain digits, so nothing downstream has to
 * strip separators.
 */
object ThousandsTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val length = raw.length
        if (length <= 3) return TransformedText(text, OffsetMapping.Identity)

        val commaCount = (length - 1) / GROUP
        val formattedLength = length + commaCount
        val originalToTransformed = IntArray(length + 1)
        val transformedToOriginal = IntArray(formattedLength + 1)
        val formatted = StringBuilder(formattedLength)

        var position = 0
        for (index in 0 until length) {
            if (index > 0 && (length - index) % GROUP == 0) {
                formatted.append(',')
                transformedToOriginal[position] = index
                position++
            }
            originalToTransformed[index] = position
            transformedToOriginal[position] = index
            formatted.append(raw[index])
            position++
        }
        originalToTransformed[length] = position
        transformedToOriginal[position] = length

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = originalToTransformed[offset.coerceIn(0, length)]
            override fun transformedToOriginal(offset: Int): Int =
                transformedToOriginal[offset.coerceIn(0, formattedLength)]
        }
        return TransformedText(AnnotatedString(formatted.toString()), mapping)
    }

    private const val GROUP = 3
}
