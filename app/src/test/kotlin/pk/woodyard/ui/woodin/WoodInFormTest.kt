package pk.woodyard.ui.woodin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WoodInFormTest {
    @Test
    fun referenceLogMeasurementAndSettlementAreValid() {
        val values = WoodInFormValues()

        assertEquals(120.0, woodInVolume(values), 0.0001)
        assertTrue(validateWoodIn(values).isEmpty())
    }

    @Test
    fun supplierPaymentCannotExceedBalanceAfterAdvance() {
        val errors = validateWoodIn(WoodInFormValues(paidNow = "80000"))

        assertTrue(WoodInField.PaidNow in errors)
    }
}
