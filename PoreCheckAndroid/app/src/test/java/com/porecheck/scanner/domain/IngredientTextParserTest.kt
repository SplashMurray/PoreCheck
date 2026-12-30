package com.porecheck.scanner.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IngredientTextParserTest {
    @Test
    fun cleansTextAroundIngredientSection() {
        val raw = """
            FACE CREAM
            Ingredients: Water, Glycerin, Niacinamide,
            Panthenol
            Directions: Apply twice daily.
        """.trimIndent()

        val cleaned = IngredientTextParser.cleanOcrText(raw)

        assertTrue(cleaned.startsWith("Water"))
        assertTrue(cleaned.contains("Panthenol"))
        assertFalse(cleaned.contains("Directions", ignoreCase = true))
    }

    @Test
    fun parsesCommasSemicolonsAndLines() {
        val parsed = IngredientTextParser.parse("Water, Glycerin; Niacinamide\nPanthenol")

        assertEquals(listOf("Water", "Glycerin", "Niacinamide", "Panthenol"), parsed)
    }

    @Test
    fun joinsNamesWrappedAcrossLines() {
        assertEquals(
            listOf("Aqua", "Cetearyl Alcohol", "Isopropyl Myristate", "Stearic Acid", "Niacinamide"),
            IngredientTextParser.parse("Aqua, Cetearyl\nAlcohol, Isopropyl\nMyristate, Stearic\nAcid, Niacinamide")
        )
    }

    @Test
    fun scannedCommaListKeepsNamesThatWrapAnywhere() {
        val scanned = "INGREDIENTS: Aqua, Cocos\nNucifera Oil, Camellia\nSinensis Leaf Extract, Ammonium\n" +
            "Acryloyldimethyltaurate/VP Copolymer, Theobroma\nCacao Seed Butter, Parfum."
        val expected = listOf(
            "Aqua", "Cocos Nucifera Oil", "Camellia Sinensis Leaf Extract",
            "Ammonium Acryloyldimethyltaurate/VP Copolymer", "Theobroma Cacao Seed Butter", "Parfum"
        )
        assertEquals(expected.joinToString(", "), IngredientTextParser.cleanOcrText(scanned))
        assertEquals(expected, IngredientTextParser.parse(IngredientTextParser.cleanOcrText(scanned)))
        assertEquals(expected, IngredientTextParser.parse(scanned))
    }

    @Test
    fun joinsHyphenatedLineBreaksButKeepsNumberHyphens() {
        assertEquals(
            listOf("Isopropyl Myristate", "PEG-100 Stearate", "GLYCERIN"),
            IngredientTextParser.parse("Isopropyl Myri-\nstate, PEG-\n100 Stearate, GLYCE-\nRIN")
        )
    }

    @Test
    fun doesNotJoinSeparateIngredientsOnSeparateLines() {
        assertEquals(
            listOf("Water", "Glycerin", "Alcohol Denat", "Coconut Oil", "Niacinamide"),
            IngredientTextParser.parse("Water\nGlycerin\nAlcohol Denat.\nCoconut Oil\nNiacinamide")
        )
    }

    @Test
    fun scannedOnePerLineListStaysSeparateAfterCleaning() {
        val cleaned = IngredientTextParser.cleanOcrText("Ingredients\nAqua\nGlycerin\nCoconut Oil")
        assertEquals("Aqua, Glycerin, Coconut Oil", cleaned)
        assertEquals(listOf("Aqua", "Glycerin", "Coconut Oil"), IngredientTextParser.parse(cleaned))
    }

    @Test
    fun keepsChemicalNumbersTogether() {
        val expected = listOf("Aqua", "1,2-Hexanediol", "Polysorbate 20", "Glycerin")
        assertEquals(expected, IngredientTextParser.parse("Aqua, 1,2-Hexanediol, Polysorbate 20,Glycerin"))
        assertEquals(expected, IngredientTextParser.parse("Aqua, 1, 2-Hexanediol, Polysorbate 20, Glycerin"))
        assertEquals(listOf("Ceramide 3", "1,2-Hexanediol"), IngredientTextParser.parse("Ceramide 3, 1,2-Hexanediol"))
    }

    @Test
    fun findsTheRealHeading() {
        val expected = listOf("Aqua", "Coconut Oil")
        listOf(
            "Made with natural ingredients for soft skin.\nIngredients: Aqua, Coconut Oil",
            "Key ingredients: Vitamin C. Ingredients: Aqua, Coconut Oil",
            "Full ingredients: Aqua, Coconut Oil",
            "INGREDIENTS Aqua, Coconut Oil",
            "Aqua, Coconut Oil"
        ).forEach { assertEquals(it, expected, IngredientTextParser.parse(it)) }
    }

    @Test
    fun keepsActiveAndInactiveIngredients() {
        assertEquals(
            listOf("Zinc Oxide 10%", "Water", "Glycerin"),
            IngredientTextParser.parse("Active ingredients: Zinc Oxide 10%\nInactive ingredients: Water, Glycerin")
        )
    }

    @Test
    fun trailingClaimDoesNotDeleteTheList() {
        val parsed = IngredientTextParser.parse("Aqua, Coconut Oil, Glycerin. 98% natural origin ingredients")
        assertEquals(listOf("Aqua", "Coconut Oil", "Glycerin"), parsed.take(3))
    }

    @Test
    fun ignoresDirectionsInPastedText() {
        assertEquals(
            listOf("Aqua", "Glycerin"),
            IngredientTextParser.parse("Ingredients: Aqua, Glycerin. Directions: apply olive oil after use")
        )
    }

    @Test
    fun keepsEveryNonLatinName() {
        assertEquals(3, IngredientTextParser.parse("น้ำ, กลีเซอรีน, น้ำมันมะพร้าว").size)
    }

    @Test
    fun acceptsOtherSeparatorsAndRemovesDuplicates() {
        assertEquals(
            listOf("Aqua", "Glycerin", "Coconut Oil", "Panthenol"),
            IngredientTextParser.parse("Aqua ● Glycerin ∙ Coconut Oil， Panthenol、 AQUA")
        )
    }
}
