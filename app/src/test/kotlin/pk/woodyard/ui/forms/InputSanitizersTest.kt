package pk.woodyard.ui.forms

import org.junit.Assert.assertEquals
import org.junit.Test

class InputSanitizersTest {
    @Test
    fun digitsOnlyRemovesFormattingAndLetters() {
        assertEquals("120800", "120 CFT @ Rs 800".onlyDigits())
    }

    @Test
    fun decimalInputKeepsOnlyTheFirstDecimalPoint() {
        assertEquals("12.34", "12..3.4".onlyDecimal())
    }
}
