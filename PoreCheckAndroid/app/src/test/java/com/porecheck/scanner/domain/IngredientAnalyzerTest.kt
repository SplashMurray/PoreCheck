package com.porecheck.scanner.domain

import org.junit.Assert.*
import org.junit.Test

class IngredientAnalyzerTest {
    private val analyzer=IngredientAnalyzer()
    @Test fun flagsIsopropylMyristateForPoreCloggingAndFungalAcne() {
        val result=analyzer.analyze("Water, Isopropyl Myristate, Glycerin")
        assertTrue(result.poreClogging.state==AssessmentState.CAUTION)
        assertTrue(result.fungalAcneCompatibility.state==AssessmentState.CAUTION)
    }
    @Test fun humectantsHaveNoCurrentRuleMatches() {
        val result=analyzer.analyze("Water, Glycerin, Niacinamide, Panthenol")
        assertTrue(result.findings.isEmpty())
    }
    @Test fun fragranceProducesIrritationCaution() {
        val result=analyzer.analyze("Aqua, Glycerin, Parfum")
        assertEquals(AssessmentState.CAUTION,result.acneCompatibility.state)
    }
}
