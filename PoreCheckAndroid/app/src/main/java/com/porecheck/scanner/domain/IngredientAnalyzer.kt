package com.porecheck.scanner.domain

import com.porecheck.scanner.data.IngredientRules

class IngredientAnalyzer(
    private val rules: List<IngredientRule> = IngredientRules.exactRules
) {
    private val normalizedRules = rules.map { rule ->
        rule to rule.aliases.map(IngredientTextParser::normalize)
    }
    private val fungalEsterEndings = setOf("myristate", "palmitate", "stearate", "oleate", "laurate", "linoleate")

    fun analyze(rawText: String): AnalysisResult {
        val ingredients = IngredientTextParser.parse(rawText)
        val findings = ingredients.mapNotNull(::analyzeIngredient)
        return AnalysisResult(
            ingredients = ingredients,
            findings = findings,
            poreClogging = assessmentFor(
                ConcernType.PORE_CLOGGING, findings,
                "No listed pore-clogging flags", "Potential pore-clogging ingredients found",
                "No matches were found in the app's local pore-clogging rule set.",
                "Review the flagged ingredients, particularly in leave-on facial products."
            ),
            acneCompatibility = assessmentForAcne(findings),
            fungalAcneCompatibility = assessmentFor(
                ConcernType.FUNGAL_ACNE, findings,
                "No listed fungal-acne flags", "Potential fungal-acne triggers found",
                "No matches were found in the app's local Malassezia screening rules.",
                "The product contains lipids or derivatives commonly screened for Malassezia-sensitive skin."
            )
        )
    }

    private fun analyzeIngredient(original: String): IngredientFinding? {
        val normalized = IngredientTextParser.normalize(original)
        if (normalized.isBlank()) return null
        val matchedRules = normalizedRules.filter { (_, aliases) ->
            aliases.any { alias -> containsWholePhrase(normalized, alias) }
        }.map { it.first }
        val concerns = matchedRules.flatMap { it.concerns }.toMutableList()
        var matchedName = matchedRules.maxByOrNull {
            it.concerns.maxOfOrNull { c -> c.level.rank } ?: 0
        }?.canonicalName
        addPatternConcerns(normalized, concerns)?.let { if (matchedName == null) matchedName = it }
        val deduplicated = concerns.groupBy { it.type to it.reason }
            .map { (_, values) -> values.maxBy { it.level.rank } }
            .sortedWith(compareByDescending<Concern> { it.level.rank }.thenBy { it.type.ordinal })
        return if (deduplicated.isEmpty()) null else IngredientFinding(
            ingredient = original,
            matchedRule = matchedName ?: "Pattern rule",
            concerns = deduplicated
        )
    }

    private fun addPatternConcerns(normalized: String, concerns: MutableList<Concern>): String? {
        var matchedName: String? = null
        val words = normalized.split(' ')
        val isException = IngredientRules.fungalOilExceptions.any {
            containsWholePhrase(normalized, IngredientTextParser.normalize(it))
        }
        if (!isException && words.any { it == "oil" || it == "butter" }) {
            concerns += Concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE,
                "Botanical oils and butters contain long-chain lipids that may be unsuitable for Malassezia-sensitive skin.")
            matchedName = "Botanical oil or butter"
        }
        if (words.any { word -> fungalEsterEndings.any(word::endsWith) }) {
            concerns += Concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE,
                "Long-chain fatty-acid esters are commonly screened as potential Malassezia triggers.")
            matchedName = matchedName ?: "Long-chain fatty ester"
        }
        if (words.any { it.startsWith("polysorbate") }) {
            concerns += Concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE,
                "Polysorbates contain fatty-acid ester groups and are commonly screened as potential Malassezia triggers.")
            matchedName = matchedName ?: "Polysorbate"
        }
        return matchedName
    }

    private fun assessmentFor(
        type: ConcernType, findings: List<IngredientFinding>,
        clearTitle: String, cautionTitle: String, clearDetail: String, cautionDetail: String
    ): CategoryAssessment {
        val count = findings.count { f -> f.concerns.any { it.type == type } }
        return if (count == 0) CategoryAssessment(AssessmentState.NO_LISTED_FLAGS, 0, clearTitle, clearDetail)
        else CategoryAssessment(AssessmentState.CAUTION, count, cautionTitle, cautionDetail)
    }

    private fun assessmentForAcne(findings: List<IngredientFinding>): CategoryAssessment {
        val count = findings.count { f ->
            f.concerns.any { it.type == ConcernType.PORE_CLOGGING || it.type == ConcernType.ACNE_IRRITATION }
        }
        return if (count == 0) CategoryAssessment(
            AssessmentState.NO_LISTED_FLAGS, 0, "No listed acne-prone skin flags",
            "No matches were found in the app's pore-clogging or irritation rule sets."
        ) else CategoryAssessment(
            AssessmentState.CAUTION, count, "Review for acne-prone skin",
            "The formula contains ingredients associated with congestion or irritation for some users."
        )
    }

    private fun containsWholePhrase(text: String, phrase: String): Boolean {
        if (phrase.isBlank()) return false
        if (text == phrase) return true
        return Regex("(?:^| )${Regex.escape(phrase)}(?: |$)").containsMatchIn(text)
    }
}
