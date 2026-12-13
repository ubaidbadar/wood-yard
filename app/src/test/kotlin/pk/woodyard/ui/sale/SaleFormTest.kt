package pk.woodyard.ui.sale

import org.junit.Assert.*
import org.junit.Test
import pk.woodyard.ui.model.WoodYardPreviewData

class SaleFormTest {
    private val categories = WoodYardPreviewData.categories

    @Test fun sampleReceiptMatchesReference() {
        val draft = SaleDraft()
        val receipt = draft.receipt(categories)
        assertEquals(109680L, receipt.subtotal)
        assertEquals(110500L, receipt.total)
        assertEquals(50500L, receipt.remaining)
        assertEquals(85500L, receipt.balance)
        assertTrue(validateSale(draft, categories).isEmpty())
    }

    @Test fun selectionAndRateChangesAreReflectedInNewReceiptsOnly() {
        val original = SaleDraft().receipt(categories)
        val draft = SaleDraft(mapOf("kikar" to "10"), "0")
        val changed = categories.map { if (it.id == "kikar") it.copy(wholesaleRate = 2000L) else it }
        val receipt = draft.receipt(changed)
        assertEquals(1, receipt.lines.size)
        assertEquals(20000L, receipt.subtotal)
        assertEquals(110500L, original.total)
    }

    @Test fun invalidQuantitiesAndOverpaymentsAreRejected() {
        assertTrue(SaleField.Quantity in validateSale(SaleDraft(mapOf("kikar" to "NaN"), "0"), categories))
        assertTrue(SaleField.Quantity in validateSale(SaleDraft(emptyMap(), "0"), categories))
        assertTrue(SaleField.Paid in validateSale(SaleDraft(paid = "999999"), categories))
    }
}
