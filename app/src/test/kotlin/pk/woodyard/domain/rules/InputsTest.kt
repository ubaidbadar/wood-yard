package pk.woodyard.domain.rules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import pk.woodyard.domain.model.Money
import pk.woodyard.domain.model.Pricing
import pk.woodyard.domain.model.Weight

class InputsTest {
    @Test
    fun emptyTextIsZeroAndCommasAreIgnored() {
        assertEquals(0L, Inputs.wholeNumber(""))
        assertEquals(1_234_567L, Inputs.wholeNumber("1,234,567"))
    }

    @Test
    fun lettersAndDecimalsAreRejected() {
        assertNull(Inputs.wholeNumber("12a"))
        assertNull(Inputs.wholeNumber("1.5"))
    }

    @Test
    fun kilogramsCarryOverIntoMunn() {
        assertEquals(Weight(1_630), Inputs.weight("40", "30"))
        assertEquals(Weight(1_640), Inputs.weight("40", "40"))
    }

    @Test
    fun pricingRoundsHalfUpToPaisa() {
        assertEquals(Money.ofRupees(1_000), Pricing.amountFor(Weight.of(1, 0), Money.ofRupees(1_000)))
        assertEquals(Money(3), Pricing.amountFor(Weight(1), Money.ofRupees(1))) // 2.5 paisa rounds half up
    }
}
