package com.porecheck.scanner.domain

enum class ConcernType(val displayName: String) {
    PORE_CLOGGING("Pore-clogging risk"),
    ACNE_IRRITATION("Acne-prone skin caution"),
    FUNGAL_ACNE("Fungal-acne caution")
}

enum class ConcernLevel(val rank: Int, val displayName: String) {
    LOW(1, "Low"),
    MODERATE(2, "Moderate"),
    HIGH(3, "High")
}

data class Concern(
    val type: ConcernType,
    val level: ConcernLevel,
    val reason: String
)

data class IngredientRule(
    val canonicalName: String,
    val aliases: Set<String>,
    val concerns: List<Concern>
)

data class IngredientFinding(
    val ingredient: String,
    val matchedRule: String,
    val concerns: List<Concern>
) {
    val highestLevel: ConcernLevel = concerns.maxByOrNull { it.level.rank }?.level
        ?: ConcernLevel.LOW
}

enum class AssessmentState {
    NO_LISTED_FLAGS,
    CAUTION,
    NOT_ENOUGH_INFORMATION
}

data class CategoryAssessment(
    val state: AssessmentState,
    val flaggedCount: Int,
    val title: String,
    val detail: String
)

data class AnalysisResult(
    val ingredients: List<String>,
    val findings: List<IngredientFinding>,
    val poreClogging: CategoryAssessment,
    val acneCompatibility: CategoryAssessment,
    val fungalAcneCompatibility: CategoryAssessment,
    /** Names that match neither a screening rule nor the recognition list. Unknown, not cleared. */
    val unrecognizedIngredients: List<String> = emptyList()
) {
    val unflaggedCount: Int = (ingredients.size - findings.size).coerceAtLeast(0)
}
