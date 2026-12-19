package pk.woodyard.core.pdf

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.OutputStream

/** A line of an invoice or statement. Kept as data so documents can be described without touching the canvas. */
sealed interface PdfBlock {
    data class Title(val text: String) : PdfBlock
    data class Heading(val text: String) : PdfBlock
    data class Text(val text: String) : PdfBlock

    /** Label on one side and value on the other, for example "Total" and "Rs 52,000". */
    data class Pair(val label: String, val value: String, val bold: Boolean = false) : PdfBlock

    /** A table row. [weights] set the relative width of each column; the last column is right aligned. */
    data class Columns(val cells: List<String>, val weights: List<Float>, val bold: Boolean = false) : PdfBlock

    data object Gap : PdfBlock
    data object Rule : PdfBlock
}

/**
 * Draws simple text documents onto A4 pages with Android's built-in PdfDocument, so no PDF library is needed.
 * With [rightToLeft] the layout is mirrored for Urdu: labels sit on the right and tables run right to left.
 */
class SimplePdf(private val rightToLeft: Boolean) {

    fun write(blocks: List<PdfBlock>, output: OutputStream) {
        val document = PdfDocument()
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create())
        var pageNumber = 1
        var y = MARGIN

        fun newPage() {
            document.finishPage(page)
            pageNumber += 1
            page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            y = MARGIN
        }

        blocks.forEach { block ->
            val height = heightOf(block)
            if (y + height > PAGE_HEIGHT - MARGIN) newPage()
            val canvas = page.canvas
            when (block) {
                is PdfBlock.Title -> drawLine(canvas, block.text, y + height, titlePaint, edge = Edge.START)
                is PdfBlock.Heading -> drawLine(canvas, block.text, y + height, headingPaint, edge = Edge.START)
                is PdfBlock.Text -> drawWrapped(canvas, block.text, y, bodyPaint)
                is PdfBlock.Pair -> {
                    val paint = if (block.bold) boldPaint else bodyPaint
                    drawLine(canvas, block.label, y + height, paint, edge = Edge.START)
                    drawLine(canvas, block.value, y + height, paint, edge = Edge.END)
                }
                is PdfBlock.Columns -> drawColumns(canvas, block, y + height)
                PdfBlock.Gap -> Unit
                PdfBlock.Rule -> canvas.drawLine(MARGIN, y + height / 2, PAGE_WIDTH - MARGIN, y + height / 2, rulePaint)
            }
            y += height
        }
        document.finishPage(page)
        document.writeTo(output)
        document.close()
    }

    private enum class Edge { START, END }

    private fun heightOf(block: PdfBlock): Float = when (block) {
        is PdfBlock.Title -> 34f
        is PdfBlock.Heading -> 26f
        is PdfBlock.Text -> lineCount(block.text) * LINE_HEIGHT
        is PdfBlock.Pair, is PdfBlock.Columns -> LINE_HEIGHT
        PdfBlock.Gap -> 10f
        PdfBlock.Rule -> 10f
    }

    private fun lineCount(text: String): Int = wrap(text, bodyPaint).size.coerceAtLeast(1)

    private fun wrap(text: String, paint: Paint): List<String> {
        val maxWidth = PAGE_WIDTH - 2 * MARGIN
        val lines = ArrayList<String>()
        var current = StringBuilder()
        text.split(' ').forEach { word ->
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth || current.isEmpty()) {
                current = StringBuilder(candidate)
            } else {
                lines.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }

    private fun drawWrapped(canvas: Canvas, text: String, top: Float, paint: Paint) {
        var y = top
        wrap(text, paint).forEach { line ->
            y += LINE_HEIGHT
            drawLine(canvas, line, y, paint, Edge.START)
        }
    }

    private fun drawLine(canvas: Canvas, text: String, baseline: Float, paint: Paint, edge: Edge) {
        val atRight = (edge == Edge.END) != rightToLeft
        paint.textAlign = if (atRight) Paint.Align.RIGHT else Paint.Align.LEFT
        val x = if (atRight) PAGE_WIDTH - MARGIN else MARGIN
        canvas.drawText(text, x, baseline - 4f, paint)
    }

    private fun drawColumns(canvas: Canvas, block: PdfBlock.Columns, baseline: Float) {
        val paint = if (block.bold) boldPaint else bodyPaint
        val totalWeight = block.weights.sum()
        val usable = PAGE_WIDTH - 2 * MARGIN
        var offset = 0f
        block.cells.forEachIndexed { index, cell ->
            val width = usable * block.weights[index] / totalWeight
            val columnLeft = if (rightToLeft) PAGE_WIDTH - MARGIN - offset - width else MARGIN + offset
            val isLast = index == block.cells.lastIndex
            val alignRight = isLast != rightToLeft
            paint.textAlign = if (alignRight) Paint.Align.RIGHT else Paint.Align.LEFT
            val x = if (alignRight) columnLeft + width else columnLeft
            val fitted = ellipsize(cell, paint, width - 6f)
            canvas.drawText(fitted, x, baseline - 4f, paint)
            offset += width
        }
    }

    private fun ellipsize(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 0 && paint.measureText(text.substring(0, end) + "…") > maxWidth) end--
        return text.substring(0, end) + "…"
    }

    private val titlePaint = paint(22f, bold = true)
    private val headingPaint = paint(15f, bold = true)
    private val bodyPaint = paint(12f, bold = false)
    private val boldPaint = paint(12f, bold = true)
    private val rulePaint = Paint().apply {
        color = 0xFFB0B0B0.toInt()
        strokeWidth = 0.8f
    }

    private fun paint(size: Float, bold: Boolean) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        color = 0xFF14201A.toInt()
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }

    private companion object {
        const val PAGE_WIDTH = 595
        const val PAGE_HEIGHT = 842
        const val MARGIN = 40f
        const val LINE_HEIGHT = 18f
    }
}
