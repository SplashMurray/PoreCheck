package com.porecheck.scanner.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IngredientAnalyzerTest {
    private val analyzer = IngredientAnalyzer()

    @Test
    fun parsesAndFlagsKnownHighRiskEster() {
        val result = analyzer.analyze(
            "Ingredients: Water, Glycerin, Isopropyl Myristate, Niacinamide"
        )

        assertEquals(4, result.ingredients.size)
        assertTrue(
            result.findings.any { finding ->
                finding.ingredient.equals("Isopropyl Myristate", ignoreCase = true) &&
                    finding.concerns.any { it.type == ConcernType.PORE_CLOGGING }
            }
        )
        assertTrue(
            result.findings.any { finding ->
                finding.concerns.any { it.type == ConcernType.FUNGAL_ACNE }
            }
        )
    }

    @Test
    fun commonHumectantsDoNotProduceListedFlags() {
        val result = analyzer.analyze("Water, Glycerin, Niacinamide, Panthenol, Sodium Hyaluronate")

        assertTrue(result.findings.isEmpty())
        assertEquals(AssessmentState.NO_LISTED_FLAGS, result.poreClogging.state)
        assertEquals(AssessmentState.NO_LISTED_FLAGS, result.acneCompatibility.state)
        assertEquals(AssessmentState.NO_LISTED_FLAGS, result.fungalAcneCompatibility.state)
    }

    @Test
    fun fragranceProducesAcneProneSkinCaution() {
        val result = analyzer.analyze("Aqua, Glycerin, Parfum")

        assertEquals(AssessmentState.CAUTION, result.acneCompatibility.state)
        assertTrue(
            result.findings.single().concerns.any {
                it.type == ConcernType.ACNE_IRRITATION
            }
        )
    }

    @Test
    fun squalaneIsExcludedFromBroadOilRule() {
        val result = analyzer.analyze("Water, Squalane, Glycerin")

        assertFalse(
            result.findings.any { finding ->
                finding.ingredient.equals("Squalane", ignoreCase = true)
            }
        )
    }

    @Test
    fun botanicalOilTriggersFungalAcnePatternRule() {
        val result = analyzer.analyze("Water, Jojoba Seed Oil, Glycerin")

        assertTrue(
            result.findings.any { finding ->
                finding.ingredient.contains("Jojoba", ignoreCase = true) &&
                    finding.concerns.any { it.type == ConcernType.FUNGAL_ACNE }
            }
        )
    }
}
