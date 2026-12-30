package com.porecheck.scanner.domain

object IngredientTextParser {
    private val sectionStops = listOf(
        "directions", "direction", "warnings", "warning", "caution",
        "how to use", "made in", "distributed by", "manufactured by",
        "keep out of reach", "net wt", "net weight"
    )

    fun cleanOcrText(rawText: String): String {
        if (rawText.isBlank()) return ""
        var text = rawText.replace('\u2022', ',').replace('\u00B7', ',')
            .replace(Regex("[\\t ]+"), " ").trim()
        Regex("(?i)\\bingredients?\\s*[:.-]?").find(text)?.let {
            text = text.substring(it.range.last + 1)
        }
        val lower = text.lowercase()
        val stopIndex = sectionStops.mapNotNull { stop ->
            Regex("(?i)(?:^|[\\n.;])\\s*${Regex.escape(stop)}\\b").find(lower)?.range?.first
        }.minOrNull()
        if (stopIndex != null && stopIndex > 0) text = text.substring(0, stopIndex)
        return text.lines().joinToString(" ") { it.trim() }
            .replace(Regex("\\s*,\\s*"), ", ")
            .replace(Regex("\\s*;\\s*"), ", ")
            .replace(Regex("\\s+"), " ")
            .trim(' ', ',', ';', ':')
    }

    fun parse(text: String): List<String> {
        if (text.isBlank()) return emptyList()
        val cleaned = text.replace('\u2022', ',').replace('\u00B7', ',')
            .replace(Regex("(?i)^\\s*ingredients?\\s*[:.-]?\\s*"), "")
        return cleaned.split(Regex("[,;\\n|]+"))
            .map { it.replace(Regex("^\\s*[•*\\-–—]+\\s*"), "")
                .replace(Regex("\\s+"), " ").trim(' ', '.', ':') }
            .filter { it.length >= 2 }
            .distinctBy { normalize(it) }
    }

    fun normalize(value: String): String = value.lowercase()
        .replace('&', ' ')
        .replace(Regex("[^a-z0-9]+"), " ")
        .replace(Regex("\\s+"), " ").trim()
}
