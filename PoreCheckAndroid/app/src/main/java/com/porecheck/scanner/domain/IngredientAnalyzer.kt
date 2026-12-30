package com.porecheck.scanner.domain

import com.porecheck.scanner.data.IngredientRules
import com.porecheck.scanner.data.RecognizedIngredients

class IngredientAnalyzer(
    private val rules: List<IngredientRule> = IngredientRules.exactRules
) {
    private val normalizedRules = rules.map { rule ->
        rule to rule.aliases.map(IngredientTextParser::normalize)
    }

    private val fungalEsterEndings = setOf(
        "myristate", "palmitate", "stearate", "oleate", "laurate", "linoleate"
    )

    fun analyze(rawText: String): AnalysisResult {
        val ingredients = IngredientTextParser.parse(rawText)
        val findings = ingredients.mapNotNull(::analyzeIngredient)
        val flaggedNames = findings.map { it.ingredient }.toSet()
        val unrecognized = ingredients.filter { it !in flaggedNames && !isRecognized(it) }
        val recognizedCount = ingredients.size - unrecognized.size
        val coverage = Coverage(recognizedCount, ingredients.size)

        return AnalysisResult(
            ingredients = ingredients,
            findings = findings,
            poreClogging = assessmentFor(
                type = ConcernType.PORE_CLOGGING,
                findings = findings,
                coverage = coverage,
                clearTitle = "No listed pore-clogging flags",
                cautionTitle = "Potential pore-clogging ingredients found",
                clearDetail = "No matches were found in the app's local pore-clogging rule set.",
                cautionDetail = "Review the flagged ingredients, particularly in leave-on facial products."
            ),
            acneCompatibility = assessmentForAcne(findings, coverage),
            fungalAcneCompatibility = assessmentFor(
                type = ConcernType.FUNGAL_ACNE,
                findings = findings,
                coverage = coverage,
                clearTitle = "No listed fungal-acne flags",
                cautionTitle = "Potential fungal-acne triggers found",
                clearDetail = "No matches were found in the app's local Malassezia screening rules.",
                cautionDetail = "The product contains lipids or derivatives commonly screened for Malassezia-sensitive skin."
            ),
            unrecognizedIngredients = unrecognized
        )
    }

    private data class Coverage(val recognized: Int, val total: Int) {
        /**
         * Three known names show that an ingredient list was read. Shorter lists need half.
         * Names that were not recognised are always listed for the user as well.
         */
        val isSufficient: Boolean
            get() = recognized >= 3 || (recognized > 0 && recognized * 2 >= total)
    }

    private fun isRecognized(original: String): Boolean {
        val withoutPercentage = original.replace(Regex("\\(?\\d+(?:[.,]\\d+)?\\s?%\\)?"), " ")
        val candidates = withoutPercentage.split('/', '(', ')') +
            withoutPercentage + withoutPercentage.replace(Regex("\\([^)]*\\)"), " ")
        return candidates.map(IngredientTextParser::normalize).any {
            it in RecognizedIngredients.names || Regex("ci \\d{5}").matches(it)
        }
    }

    private fun clearOrUnknown(coverage: Coverage, title: String, detail: String) =
        if (coverage.isSufficient) {
            CategoryAssessment(AssessmentState.NO_LISTED_FLAGS, 0, title, detail)
        } else {
            CategoryAssessment(
                AssessmentState.NOT_ENOUGH_INFORMATION,
                0,
                "Not enough information",
                "The app recognised ${coverage.recognized} of ${coverage.total} names, which is too few to give a result. Check the text for reading errors or missing commas."
            )
        }

    private fun analyzeIngredient(original: String): IngredientFinding? {
        val normalized = IngredientTextParser.normalize(original)
        if (normalized.isBlank()) return null
        // Claims such as "oil-free" or "fragrance-free" state that something is absent.
        if ("free" in normalized.split(' ')) return null

        val matchedRules = normalizedRules.filter { (_, aliases) ->
            aliases.any { alias -> containsWholePhrase(normalized, alias) }
        }.map { it.first }

        val concerns = matchedRules.flatMap { it.concerns }.toMutableList()
        var matchedName = matchedRules.maxByOrNull { it.concerns.maxOfOrNull { concern -> concern.level.rank } ?: 0 }
            ?.canonicalName

        // The broad patterns are a fallback; a specific rule already explains its own concern.
        if (concerns.none { it.type == ConcernType.FUNGAL_ACNE }) {
            addPatternConcerns(normalized, concerns)?.let { patternName ->
                if (matchedName == null) matchedName = patternName
            }
        }

        val deduplicated = concerns
            .groupBy { it.type to it.reason }
            .map { (_, values) -> values.maxBy { it.level.rank } }
            .sortedWith(
                compareByDescending<Concern> { it.level.rank }
                    .thenBy { it.type.ordinal }
            )

        return if (deduplicated.isEmpty()) {
            null
        } else {
            IngredientFinding(
                ingredient = original,
                matchedRule = matchedName ?: "Pattern rule",
                concerns = deduplicated
            )
        }
    }

    private fun addPatternConcerns(
        normalized: String,
        concerns: MutableList<Concern>
    ): String? {
        var matchedName: String? = null
        val words = normalized.split(' ')

        val isException = IngredientRules.fungalOilExceptions.any { exception ->
            containsWholePhrase(normalized, IngredientTextParser.normalize(exception))
        }

        if (!isException && words.any { it == "oil" || it == "butter" }) {
            concerns += Concern(
                type = ConcernType.FUNGAL_ACNE,
                level = ConcernLevel.MODERATE,
                reason = "Botanical oils and butters contain long-chain lipids that may be unsuitable for Malassezia-sensitive skin."
            )
            matchedName = "Botanical oil or butter"
        }

        if (words.any { word -> fungalEsterEndings.any(word::endsWith) }) {
            concerns += Concern(
                type = ConcernType.FUNGAL_ACNE,
                level = ConcernLevel.MODERATE,
                reason = "Long-chain fatty-acid esters are commonly screened as potential Malassezia triggers."
            )
            matchedName = matchedName ?: "Long-chain fatty ester"
        }

        if (words.any { it.startsWith("polysorbate") }) {
            concerns += Concern(
                type = ConcernType.FUNGAL_ACNE,
                level = ConcernLevel.MODERATE,
                reason = "Polysorbates contain fatty-acid ester groups and are commonly screened as potential Malassezia triggers."
            )
            matchedName = matchedName ?: "Polysorbate"
        }

        return matchedName
    }

    private fun assessmentFor(
        type: ConcernType,
        findings: List<IngredientFinding>,
        coverage: Coverage,
        clearTitle: String,
        cautionTitle: String,
        clearDetail: String,
        cautionDetail: String
    ): CategoryAssessment {
        val count = findings.count { finding -> finding.concerns.any { it.type == type } }
        return if (count == 0) {
            clearOrUnknown(coverage, clearTitle, clearDetail)
        } else {
            CategoryAssessment(AssessmentState.CAUTION, count, cautionTitle, cautionDetail)
        }
    }

    /** Pore-clogging matches are deliberately stated here as well as in their own category. */
    private fun assessmentForAcne(
        findings: List<IngredientFinding>,
        coverage: Coverage
    ): CategoryAssessment {
        fun countOf(type: ConcernType) = findings.count { f -> f.concerns.any { it.type == type } }
        val poreClogging = countOf(ConcernType.PORE_CLOGGING)
        val irritation = countOf(ConcernType.ACNE_IRRITATION)
        val total = findings.count { f ->
            f.concerns.any { it.type == ConcernType.PORE_CLOGGING || it.type == ConcernType.ACNE_IRRITATION }
        }
        if (total == 0) {
            return clearOrUnknown(
                coverage,
                "No listed acne-prone skin flags",
                "No matches were found in the app's pore-clogging or irritation rule sets."
            )
        }
        val reasons = listOfNotNull(
            "potential pore-clogging ($poreClogging)".takeIf { poreClogging > 0 },
            "possible irritation ($irritation)".takeIf { irritation > 0 }
        ).joinToString(" and ")
        return CategoryAssessment(
            AssessmentState.CAUTION,
            total,
            "Review for acne-prone skin",
            "Ingredients are flagged for $reasons. Individual response varies."
        )
    }

    private fun containsWholePhrase(text: String, phrase: String): Boolean {
        if (phrase.isBlank()) return false
        if (text == phrase) return true
        return Regex("(?:^| )${Regex.escape(phrase)}(?: |$)").containsMatchIn(text)
    }
}
