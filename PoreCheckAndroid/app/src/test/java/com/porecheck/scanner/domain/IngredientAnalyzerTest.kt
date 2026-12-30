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

    @Test
    fun wrappedIngredientIsStillFlagged() {
        val result = analyzer.analyze("Aqua, Glycerin, Isopropyl\nMyristate, Niacinamide")
        assertEquals(AssessmentState.CAUTION, result.poreClogging.state)
        assertEquals("Isopropyl Myristate", result.findings.single().ingredient)
    }

    @Test
    fun unreadableTextIsNotReportedAsClear() {
        listOf("Radiance Glow Serum 30ml New Look", "น้ำ, กลีเซอรีน, ไนอาซินาไมด์").forEach { text ->
            val result = analyzer.analyze(text)
            listOf(result.poreClogging, result.acneCompatibility, result.fungalAcneCompatibility).forEach {
                assertEquals(text, AssessmentState.NOT_ENOUGH_INFORMATION, it.state)
            }
        }
    }

    @Test
    fun longGenuineLabelWithUnusualNamesStillGetsAResult() {
        val result = analyzer.analyze(
            "Water, Dibutyl Adipate, Propylheptyl Caprylate, Oryza Sativa Extract, Glycerin, Niacinamide, " +
                "Bis-Ethylhexyloxyphenol Methoxyphenyl Triazine, Panthenol, Lactobacillus Ferment, Pullulan"
        )
        assertEquals(AssessmentState.NO_LISTED_FLAGS, result.poreClogging.state)
        assertTrue(result.unrecognizedIngredients.contains("Pullulan"))
    }

    @Test
    fun unknownNamesAreListedWithoutHidingAMatch() {
        val result = analyzer.analyze("Qwertyol, Asdfamide, Zxcvbn Extract, Coconut Oil")
        assertEquals(listOf("Qwertyol", "Asdfamide", "Zxcvbn Extract"), result.unrecognizedIngredients)
        assertEquals(AssessmentState.CAUTION, result.poreClogging.state)
    }

    @Test
    fun recognisesCommonLabelVariants() {
        val result = analyzer.analyze("Water (Aqua), Aqua/Eau, Niacinamide 5%, 1,2-Hexanediol, CI 77491, Caprylic/Capric Triglyceride")
        assertTrue(result.unrecognizedIngredients.isEmpty())
        assertEquals(AssessmentState.NO_LISTED_FLAGS, result.poreClogging.state)
    }

    @Test
    fun poreCloggingMatchStatesBothWarnings() {
        val result = analyzer.analyze("Water, Glycerin, Algae Extract")
        assertEquals(AssessmentState.CAUTION, result.poreClogging.state)
        assertEquals(AssessmentState.CAUTION, result.acneCompatibility.state)
        assertTrue(result.acneCompatibility.detail.contains("pore-clogging (1)"))
        assertFalse(result.acneCompatibility.detail.contains("irritation"))
        assertEquals(AssessmentState.NO_LISTED_FLAGS, result.fungalAcneCompatibility.state)
    }

    @Test
    fun irritantDoesNotCreateAPoreCloggingWarning() {
        val result = analyzer.analyze("Water, Glycerin, Parfum")
        assertEquals(AssessmentState.NO_LISTED_FLAGS, result.poreClogging.state)
        assertTrue(result.acneCompatibility.detail.contains("irritation (1)"))
    }

    @Test
    fun specificRuleIsNotRepeatedByABroadPattern() {
        val finding = analyzer.analyze("Water, Coconut Oil").findings.single()
        assertEquals(1, finding.concerns.count { it.type == ConcernType.FUNGAL_ACNE })
    }

    @Test
    fun freeFromClaimsAreNotFlagged() {
        assertTrue(analyzer.analyze("Water, Oil-free, Fragrance-free").findings.isEmpty())
    }
}
