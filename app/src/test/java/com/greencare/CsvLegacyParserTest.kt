package com.greencare

import com.greencare.data.local.sqlite.LegacyCsvParser
import org.junit.Assert.assertEquals
import org.junit.Test

class CsvLegacyParserTest {

    @Test
    fun parsesSemicolonCsvLinesIgnoringHeaderAndComments() {
        val raw = """
            # Export carnet jardin
            plante;espece;date;hauteur;etat;notes
            Monstera Salon;Monstera deliciosa;2026-10-15;31.5;Excellente;Croissance vigoureuse
            Basilic;Ocimum basilicum;2026-11-01;22,0;Moyenne;Arrosage régulier
        """.trimIndent()

        val rows = LegacyCsvParser.parseLines(raw)
        assertEquals(2, rows.size)
        assertEquals("Monstera Salon", rows[0].plantName)
        assertEquals(31.5f, rows[0].heightCm)
        assertEquals("EXCELLENT", rows[0].healthLabel)
        assertEquals(22.0f, rows[1].heightCm)
        assertEquals("MOYEN", rows[1].healthLabel)
    }

    @Test fun rejectsInvalidDatesAndNonPositiveOrInfiniteHeights() {
        val rows = LegacyCsvParser.parseLines("""
            A;B;2026-02-30;2
            A;B;2026-02-20extra;1
            A;B;2026-02-20;NaN
            A;B;2026-02-20;-3
            A;B;2026-02-20;1e99
            A;B;2026-02-20;
        """.trimIndent())
        assertEquals(1, rows.size)
        assertEquals(null, rows.single().heightCm)
    }
}
