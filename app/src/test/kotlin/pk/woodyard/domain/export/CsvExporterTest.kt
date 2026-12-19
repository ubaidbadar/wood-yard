package pk.woodyard.domain.export

import org.junit.Assert.assertEquals
import org.junit.Test

class CsvExporterTest {
    @Test
    fun plainTextIsLeftAlone() {
        assertEquals("Hassan Traders", CsvExporter.escape("Hassan Traders"))
    }

    @Test
    fun commasQuotesAndLineBreaksAreQuoted() {
        assertEquals("\"a,b\"", CsvExporter.escape("a,b"))
        assertEquals("\"say \"\"hi\"\"\"", CsvExporter.escape("say \"hi\""))
        assertEquals("\"line1\nline2\"", CsvExporter.escape("line1\nline2"))
    }

    @Test
    fun spreadsheetFormulasAreNeutralised() {
        assertEquals("'=SUM(A1)", CsvExporter.escape("=SUM(A1)"))
    }
}
