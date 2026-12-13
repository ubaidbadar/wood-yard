package pk.woodyard.ui.forms

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyVisualTransformationTest {
    @Test
    fun groupsIntegerDigitsInThreesFromTheRight() {
        assertEquals("60,000", groupIntegerDigits("60000"))
        assertEquals("1,234,567", groupIntegerDigits("1234567"))
        assertEquals("148,500", groupIntegerDigits("148,500"))
        assertEquals("", groupIntegerDigits(""))
    }

    @Test
    fun mapsCursorOffsetsAcrossInsertedSeparators() {
        val transformed = YardThousandsSeparatorTransformation.filter(AnnotatedString("1234567"))

        assertEquals("1,234,567", transformed.text.text)
        assertEquals(7, transformed.offsetMapping.originalToTransformed(5))
        assertEquals(5, transformed.offsetMapping.transformedToOriginal(7))
        assertEquals(0, transformed.offsetMapping.originalToTransformed(0))
        assertEquals(7, transformed.offsetMapping.transformedToOriginal(9))
    }
}
