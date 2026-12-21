package com.greencare

import com.greencare.data.model.DiagnosticAdvisor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiagnosticAdvisorTest {

    @Test
    fun yellowingLeavesTriggersOverwateringAdvice() {
        val result = DiagnosticAdvisor.analyzeSymptoms(
            category = "Feuillage",
            symptomsText = "Les feuilles jaunissent à la base depuis une semaine",
            speciesHint = "Monstera deliciosa"
        )
        assertTrue(result.probableCauses.any { it.contains("humidité", ignoreCase = true) })
        assertTrue(result.adviceBullets.any { it.contains("soucoupe", ignoreCase = true) })
    }

    @Test
    fun parasitesSymptomsMarkCriticalAndSuggestBlackSoap() {
        val result = DiagnosticAdvisor.analyzeSymptoms(
            category = "Parasites",
            symptomsText = "Pucerons et dépôts collants sous les feuilles",
            speciesHint = "Lavande"
        )
        assertEquals("CRITIQUE", result.suggestedSeverity)
        assertTrue(result.adviceBullets.any { it.contains("savon noir", ignoreCase = true) })
        assertTrue(result.formatAdviceText().contains("Conseils d'entretien"))
    }
}
