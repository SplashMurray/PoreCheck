package com.porecheck.scanner.domain

import java.text.Normalizer

object IngredientTextParser {
    private val sectionStops = listOf(
        "directions", "direction", "warnings", "warning", "caution",
        "how to use", "made in", "distributed by", "manufactured by",
        "keep out of reach", "net wt", "net weight"
    )
    private val sectionStop = Regex(
        "(?:^|[\\n.;])\\s*(?:${sectionStops.joinToString("|") { Regex.escape(it) }})\\b",
        RegexOption.IGNORE_CASE
    )

    // "Ingredients:" anywhere, or "Ingredients" at the start of a line.
    private val labelledHeader = Regex("\\bingredients?\\s*[:：]", RegexOption.IGNORE_CASE)
    private val lineHeader = Regex("(?m)^[ ]*ingredients?\\b[ ]*[.\\-–]?", RegexOption.IGNORE_CASE)
    private val highlightsPrefix = Regex("\\b(?:key|hero|star|free from|without)\\s+$", RegexOption.IGNORE_CASE)
    private val laterHeader = Regex(
        "(?:\\b(?:inactive|active|other|full)\\s+)?\\bingredients?\\s*[:：]",
        RegexOption.IGNORE_CASE
    )

    private val alternativeSeparators = Regex("[•·∙●・▪■◦，、；;|]")

    // Commas inside chemical locants and decimals (1,2-Hexanediol; 0,5%) are not separators.
    private val separatorComma = Regex(",(?!(?<=(?<!\\d)\\d,)\\d(?!\\d))")
    private val spacedLocant = Regex("(^|[,\\n]\\s*)(\\d),[ ]+(\\d-)(?=[A-Za-z])")

    /** First words that cannot begin an ingredient name, so they continue the line above. */
    private val continuationWords = setOf(
        "acid", "oil", "butter", "extract", "glycol", "sulfate", "sulphate", "chloride", "oxide",
        "gum", "triglyceride", "triglycerides", "copolymer", "crosspolymer", "phosphate",
        "seed", "leaf", "fruit", "root", "flower", "kernel", "germ", "peel", "bark",
        "denat", "liquidum", "wax", "myristate", "palmitate", "stearate", "isostearate",
        "oleate", "laurate", "linoleate", "lactate", "acetate", "benzoate", "sorbate"
    )

    /** Last words that cannot end an ingredient name, so the line below continues them. */
    private val incompleteWords = setOf(
        "sodium", "disodium", "trisodium", "tetrasodium", "potassium", "calcium", "magnesium",
        "butylene", "propylene", "hydrogenated", "hydrolyzed", "acetylated", "denatured", "sd", "wool"
    )

    /** Returns the ingredient section as an editable, comma-separated list. */
    fun cleanOcrText(rawText: String): String = tokens(rawText, scanned = true).joinToString(", ")

    fun parse(text: String): List<String> = tokens(text, scanned = false).distinctBy(::identityKey)

    private fun tokens(rawText: String, scanned: Boolean): List<String> {
        if (rawText.isBlank()) return emptyList()
        val lines = rawText
            .replace("\r\n", "\n").replace('\r', '\n')
            .replace(Regex("[\\t \\u00A0]+"), " ")
            .replace(alternativeSeparators, ",")
        return joinWrappedLines(ingredientSection(lines).replace(laterHeader, ","), scanned)
            .replace(spacedLocant, "$1$2,$3")
            // A percentage claim after a full stop is a new statement, not part of the ingredient.
            .replace(Regex("\\.\\s+(?=\\d+\\s?%)"), ",")
            .split(separatorComma)
            .flatMap { it.split('\n') }
            .map { token ->
                token.replace(Regex("^\\s*[*\\-–—]+\\s*"), "")
                    .replace(Regex("\\s+"), " ")
                    .trim(' ', '.', ':')
            }
            .filter { it.length >= 2 }
    }

    private fun ingredientSection(text: String): String {
        fun usable(end: Int) = text.substring(end).any(Char::isLetter)
        val header = labelledHeader.findAll(text).firstOrNull {
            usable(it.range.last + 1) && !highlightsPrefix.containsMatchIn(text.substring(0, it.range.first))
        } ?: lineHeader.findAll(text).firstOrNull { usable(it.range.last + 1) }

        val section = if (header == null) text else text.substring(header.range.last + 1)
        val stop = sectionStop.find(section)?.range?.first
        return if (stop != null && stop > 0) section.substring(0, stop) else section
    }

    /**
     * In a list separated by commas, line breaks only wrap the text, so every line is joined.
     * Otherwise a line break normally separates ingredients, and lines are joined only where the
     * words on either side show that a name is incomplete. A two-line paste is too short to tell.
     */
    private fun joinWrappedLines(text: String, scanned: Boolean): String {
        val lines = text.split('\n').map(String::trim).filter(String::isNotEmpty)
        val linesWithCommas = lines.count { separatorComma.containsMatchIn(it) }
        val commasSeparate = linesWithCommas * 2 >= lines.size && (scanned || lines.size > 2)
        val result = StringBuilder()
        for (line in lines) {
            when {
                result.isEmpty() -> result.append(line)
                result.endsWith("-") && result.length > 1 && result[result.length - 2] != ' ' -> {
                    if (isSplitWord(result[result.length - 2], line)) result.setLength(result.length - 1)
                    result.append(line)
                }
                result.endsWith("/") || line.startsWith("/") -> result.append(line)
                (commasSeparate && !result.endsWith(".")) || continuesName(result, line) -> result.append(' ').append(line)
                else -> result.append('\n').append(line)
            }
        }
        return result.toString()
    }

    private fun isSplitWord(before: Char, next: String): Boolean =
        (before.isLowerCase() && next.first().isLowerCase()) ||
            (before.isUpperCase() && next.length > 1 && next[0].isUpperCase() && next[1].isUpperCase())

    private fun continuesName(previous: CharSequence, next: String): Boolean {
        val lastPart = previous.toString().substringAfterLast('\n').substringAfterLast(',')
        val lastWord = normalize(lastPart).substringAfterLast(' ')
        if (lastWord.isEmpty() || previous.endsWith(".")) return false
        val firstWord = normalize(next).substringBefore(' ')
        return firstWord in continuationWords ||
            lastWord in incompleteWords ||
            (lastWord.length > 3 && lastWord.endsWith("yl")) ||
            (lastWord == "lanolin" && firstWord == "alcohol") ||
            Regex("(?:^| )(?:peg|ppg) \\d+$").containsMatchIn(normalize(lastPart))
    }

    /** Names in other scripts have no normalized form, so compare their original text. */
    private fun identityKey(value: String): String {
        val hasOtherScript = value.any {
            it.isLetter() && Character.UnicodeScript.of(it.code) != Character.UnicodeScript.LATIN
        }
        return if (hasOtherScript) value.lowercase() else normalize(value).ifBlank { value }
    }

    fun normalize(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase()
        .replace(Regex("[^a-z0-9]+"), " ")
        .trim()
}
