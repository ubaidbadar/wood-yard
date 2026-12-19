package pk.woodyard.domain.export

import pk.woodyard.domain.calc.ActivityFeed
import pk.woodyard.domain.calc.EpochDays
import pk.woodyard.domain.model.Ledger
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * The whole history as a spreadsheet-friendly file. Headings and codes are always English so the file reads the
 * same wherever it is opened; names and notes are exported as typed.
 */
object CsvExporter {
    private const val HEADER = "date,type,party,counterpart,warehouse,detail,weight_kg,weight_sign,amount_rupees,has_slip,voided,note"

    fun entries(ledger: Ledger): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = EpochDays.utcZone }
        val notes = ledger.entries.associate { it.id to it.note }
        val builder = StringBuilder(HEADER).append('\n')
        ActivityFeed.build(ledger, includeVoided = true).asReversed().forEach { item ->
            val amountRupees = item.amount?.let { amount ->
                val whole = Math.abs(amount.paisa) / 100
                val fraction = Math.abs(amount.paisa) % 100
                (if (amount.paisa < 0) "-" else "") + whole + "." + fraction.toString().padStart(2, '0')
            }.orEmpty()
            val row = listOf(
                dateFormat.format(EpochDays.toDate(item.epochDay)),
                item.type.name.lowercase(Locale.US),
                item.partyName.orEmpty(),
                item.counterpartName.orEmpty(),
                item.warehouseName.orEmpty(),
                item.detail.orEmpty(),
                item.weight?.kg?.toString().orEmpty(),
                item.weightSign.toString(),
                amountRupees,
                if (item.hasSlip) "yes" else "no",
                if (item.isVoided) "yes" else "no",
                notes[item.entryId].orEmpty(),
            )
            builder.append(row.joinToString(",") { escape(it) }).append('\n')
        }
        return builder.toString()
    }

    /** Quotes a field when it contains a comma, quote or line break, and neutralises spreadsheet formulas. */
    internal fun escape(raw: String): String {
        val safe = if (raw.isNotEmpty() && raw[0] in FORMULA_STARTS) "'$raw" else raw
        val needsQuotes = safe.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) "\"" + safe.replace("\"", "\"\"") + "\"" else safe
    }

    private val FORMULA_STARTS = charArrayOf('=', '+', '@', '\t')
}
