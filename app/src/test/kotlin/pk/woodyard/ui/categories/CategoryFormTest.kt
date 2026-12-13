package pk.woodyard.ui.categories

import org.junit.Assert.assertTrue
import org.junit.Test
import pk.woodyard.ui.model.CategoryFormValues

class CategoryFormTest {
    @Test
    fun referenceSheeshamRatesAreValid() {
        val values = CategoryFormValues(
            name = "Sheesham planks",
            unit = "CFT",
            lowStockThreshold = "50",
            buyingRate = "2900",
            sellingRate = "4200",
            wholesaleRate = "4000",
            lowestAllowedRate = "3800",
        )

        assertTrue(validateCategory(values).isEmpty())
    }

    @Test
    fun lowestAllowedRateCannotExceedSellingRate() {
        val values = CategoryFormValues(
            name = "Sheesham planks",
            unit = "CFT",
            lowStockThreshold = "50",
            buyingRate = "2900",
            sellingRate = "4200",
            wholesaleRate = "4000",
            lowestAllowedRate = "4300",
        )

        assertTrue(CategoryField.LowestAllowedRate in validateCategory(values))
    }
}
