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
}
