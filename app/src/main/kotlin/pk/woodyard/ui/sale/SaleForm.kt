package pk.woodyard.ui.sale

import androidx.compose.runtime.saveable.listSaver
import kotlin.math.roundToLong
import pk.woodyard.ui.forms.yardFormSaver
import pk.woodyard.ui.model.WoodCategoryUi

internal data class SaleDraft(
    val quantities: Map<String, String> = mapOf("sheesham" to "20.67", "kikar" to "15"),
    val paid: String = "60000",
)

internal data class SaleLine(
    val name: String,
    val quantity: String,
    val unit: String,
    val rate: Long,
) {
    val amount: Long get() = ((quantity.toDoubleOrNull()?.takeIf { it.isFinite() && it in 0.0..1_000_000.0 } ?: 0.0) * rate).roundToLong()
}

internal data class SaleReceipt(
    val lines: List<SaleLine>,
    val paid: Long,
    val transport: Long = 1500L,
    val discount: Long = 680L,
    val oldBalance: Long = 35000L,
) {
    val subtotal: Long get() = lines.sumOf { it.amount }
    val total: Long get() = subtotal + transport - discount
    val remaining: Long get() = total - paid
    val balance: Long get() = oldBalance + remaining
}

internal enum class SaleField { Quantity, Paid }

internal fun SaleDraft.receipt(categories: List<WoodCategoryUi>): SaleReceipt = SaleReceipt(
    lines = categories.mapNotNull { category ->
        quantities[category.id]?.let { SaleLine(category.name, it, category.unit.suffix, category.wholesaleRate) }
    },
    paid = paid.toLongOrNull() ?: 0L,
)

internal fun validateSale(draft: SaleDraft, categories: List<WoodCategoryUi>): Map<SaleField, String> = buildMap {
    val receipt = draft.receipt(categories)
    if (receipt.lines.isEmpty() || receipt.lines.any {
            val amount = it.quantity.toDoubleOrNull()
            amount == null || !amount.isFinite() || amount <= 0.0 || amount > 1_000_000.0
        } || receipt.total <= 0L) {
        put(SaleField.Quantity, "Select wood and enter a valid quantity.")
    }
    val paid = draft.paid.toLongOrNull()
    if (paid == null || paid < 0L || paid > receipt.total) {
        put(SaleField.Paid, "Enter a cash payment between zero and the bill total.")
    }
}

internal fun saleFormSaver(categories: () -> List<WoodCategoryUi>) = yardFormSaver(
    saveValues = { draft: SaleDraft -> listOf(draft.paid) + draft.quantities.flatMap { listOf(it.key, it.value) } },
    restoreValues = { saved -> SaleDraft(saved.drop(1).chunked(2).associate { it[0] to it[1] }, saved.first()) },
    validator = { draft -> validateSale(draft, categories()) },
)

internal val saleReceiptSaver = listSaver<SaleReceipt, String>(
    save = { receipt -> listOf(receipt.paid.toString(), receipt.transport.toString(), receipt.discount.toString(), receipt.oldBalance.toString()) +
        receipt.lines.flatMap { listOf(it.name, it.quantity, it.unit, it.rate.toString()) } },
    restore = { saved -> SaleReceipt(
        lines = saved.drop(4).chunked(4).map { SaleLine(it[0], it[1], it[2], it[3].toLong()) },
        paid = saved[0].toLong(), transport = saved[1].toLong(), discount = saved[2].toLong(), oldBalance = saved[3].toLong(),
    ) },
)
