package pk.woodyard.domain.calc

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import pk.woodyard.domain.calc.TestLedgers.delivery
import java.util.Random

class InvoicingTest {
    @Test
    fun numbersAreSequentialAndPadded() {
        assertEquals(1, Invoicing.nextNumber(emptyList()))
        assertEquals(3, Invoicing.nextNumber(listOf(delivery("d1", 1, "r", listOf("w" to 1L), 1, number = 2))))
        assertEquals("D-0142", Invoicing.displayNumber(142))
    }

    @Test
    fun generatedCodesAlwaysPassNormalization() {
        val random = Random(7)
        repeat(200) { index ->
            val code = Invoicing.newVerifyCode(index + 1) { bound -> random.nextInt(bound) }
            assertEquals(code, Invoicing.normalizeCode(code))
        }
    }

    @Test
    fun normalizationIgnoresCaseAndSpaces() {
        assertEquals("D0142-7XQ9KM", Invoicing.normalizeCode("d0142 7xq9km"))
    }

    @Test
    fun wrongShapesAreRejected() {
        assertNull(Invoicing.normalizeCode(""))
        assertNull(Invoicing.normalizeCode("D0142-7XQ9K"))
        assertNull(Invoicing.normalizeCode("X0142-7XQ9KM"))
        assertNull(Invoicing.normalizeCode("D0142-7XQ0KM")) // 0 is not in the alphabet
        assertNotNull(Invoicing.normalizeCode("D0001-AAAAAA"))
    }
}
