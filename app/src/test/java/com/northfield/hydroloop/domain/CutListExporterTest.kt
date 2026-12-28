package com.northfield.hydroloop.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CutListExporterTest {

    @Test
    fun `escapeCsvCell neutralizes spreadsheet formula prefixes`() {
        assertEquals("\"'=CMD('calc')\"", CutListExporter.escapeCsvCell("=CMD('calc')"))
        assertEquals("\"'+1+2\"", CutListExporter.escapeCsvCell("+1+2"))
        assertEquals("\"'-10\"", CutListExporter.escapeCsvCell("-10"))
        assertEquals("\"'@SUM(A1)\"", CutListExporter.escapeCsvCell("@SUM(A1)"))
        assertEquals("\"Living Room\"", CutListExporter.escapeCsvCell("Living Room"))
    }

    @Test
    fun `toPlainText and toCsv include manifold ports and coil counts`() {
        val summary = HydronicCalculator.calculateManifold(
            projectName = "Nordic Slab",
            zones = listOf(
                ZoneInput(id = "z1", name = "=EvilZone", lengthFt = 20.0, widthFt = 12.0),
            ),
        )
        val csv = CutListExporter.toCsv(summary)
        val text = CutListExporter.toPlainText(summary)

        assertTrue(csv.contains("\"'=EvilZone\""))
        assertTrue(csv.contains("Port,Zone,HeatedFt"))
        assertTrue(text.contains("HydroLoop Manifold Schedule"))
        assertTrue(text.contains("Port #1"))
    }

    @Test
    fun `parseBackupJson rejects oversized or empty payloads and roundtrips valid backup`() {
        val oversized = ByteArray(600_000) { 'a'.code.toByte() }
        assertTrue(CutListExporter.parseBackupJson(oversized).isFailure)
        assertTrue(CutListExporter.parseBackupJson(ByteArray(0)).isFailure)

        val zones = listOf(
            ZoneInput(id = "z1", name = "Kitchen", lengthFt = 18.0, widthFt = 14.0),
        )
        val raw = CutListExporter.toBackupJson("Test House", GlycolMix.PROPYLENE_30, 280.0, zones)
        val parsed = CutListExporter.parseBackupJson(raw.toByteArray(Charsets.UTF_8))

        assertTrue(parsed.isSuccess)
        assertEquals("Test House", parsed.getOrThrow().projectName)
        assertEquals(GlycolMix.PROPYLENE_30, parsed.getOrThrow().glycolMix)
    }
}
