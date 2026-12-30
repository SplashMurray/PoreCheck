package com.porecheck.scanner.domain

import org.junit.Assert.*
import org.junit.Test

class IngredientTextParserTest {
    @Test fun parsesCommaSemicolonAndLineSeparatedIngredients() {
        assertEquals(listOf("Water","Glycerin","Niacinamide","Panthenol"),
            IngredientTextParser.parse("Water, Glycerin; Niacinamide\nPanthenol"))
    }
    @Test fun removesIngredientHeading() {
        assertEquals(listOf("Water","Glycerin"),IngredientTextParser.parse("Ingredients: Water, Glycerin"))
    }
    @Test fun deduplicatesCaseInsensitiveNames() {
        assertEquals(listOf("Water"),IngredientTextParser.parse("Water, water"))
    }
}
