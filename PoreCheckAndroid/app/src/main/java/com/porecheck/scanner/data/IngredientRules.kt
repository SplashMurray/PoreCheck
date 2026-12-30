package com.porecheck.scanner.data

import com.porecheck.scanner.domain.*

/** Local screening rules. A match is not a diagnosis or proof of a product reaction. */
object IngredientRules {
    private fun c(t: ConcernType, l: ConcernLevel, why: String) = Concern(t,l,why)
    private fun r(name: String, aliases: Set<String> = setOf(name), vararg concerns: Concern) =
        IngredientRule(name,aliases,concerns.toList())

    val exactRules = listOf(
        r("Isopropyl Myristate",setOf("isopropyl myristate","ipm"),
            c(ConcernType.PORE_CLOGGING,ConcernLevel.HIGH,"Fatty ester frequently flagged for pore-clogging potential."),
            c(ConcernType.FUNGAL_ACNE,ConcernLevel.HIGH,"Myristate ester commonly screened as a potential Malassezia trigger.")),
        r("Isopropyl Palmitate",setOf("isopropyl palmitate"),
            c(ConcernType.PORE_CLOGGING,ConcernLevel.HIGH,"Rich palmitate ester commonly flagged for pore-clogging potential."),
            c(ConcernType.FUNGAL_ACNE,ConcernLevel.HIGH,"Palmitate ester commonly screened as a potential Malassezia trigger.")),
        r("Ethylhexyl Palmitate",setOf("ethylhexyl palmitate","octyl palmitate"),
            c(ConcernType.PORE_CLOGGING,ConcernLevel.HIGH,"Rich emollient ester frequently flagged in screening lists."),
            c(ConcernType.FUNGAL_ACNE,ConcernLevel.HIGH,"Palmitate ester commonly screened as a potential Malassezia trigger.")),
        r("Myristyl Myristate",setOf("myristyl myristate"),
            c(ConcernType.PORE_CLOGGING,ConcernLevel.HIGH,"Waxy fatty ester commonly flagged as potentially comedogenic."),
            c(ConcernType.FUNGAL_ACNE,ConcernLevel.HIGH,"Contains myristate-derived long-chain fatty material.")),
        r("Coconut Oil",setOf("coconut oil","cocos nucifera oil"),
            c(ConcernType.PORE_CLOGGING,ConcernLevel.HIGH,"Rich oil that may contribute to congestion for some users."),
            c(ConcernType.FUNGAL_ACNE,ConcernLevel.HIGH,"Contains fatty acids and triglycerides.")),
        r("Cocoa Butter",setOf("cocoa butter","theobroma cacao seed butter"),
            c(ConcernType.PORE_CLOGGING,ConcernLevel.MODERATE,"Rich butter may be congesting for some users."),
            c(ConcernType.FUNGAL_ACNE,ConcernLevel.HIGH,"Plant butter rich in long-chain fatty material.")),
        r("Wheat Germ Oil",setOf("wheat germ oil","triticum vulgare germ oil"),
            c(ConcernType.PORE_CLOGGING,ConcernLevel.HIGH,"Rich oil commonly flagged in screening lists."),
            c(ConcernType.FUNGAL_ACNE,ConcernLevel.HIGH,"Plant oil containing long-chain fatty acids and triglycerides.")),
        r("Glyceryl Stearate",setOf("glyceryl stearate","glyceryl stearate se"),
            c(ConcernType.PORE_CLOGGING,ConcernLevel.LOW,"Fatty emulsifier may be congesting in some formulations."),
            c(ConcernType.FUNGAL_ACNE,ConcernLevel.HIGH,"Stearate ester commonly screened as a potential Malassezia trigger.")),
        r("Glyceryl Oleate",setOf("glyceryl oleate"),
            c(ConcernType.PORE_CLOGGING,ConcernLevel.MODERATE,"Rich oleate ester may be congesting for some users."),
            c(ConcernType.FUNGAL_ACNE,ConcernLevel.HIGH,"Oleate ester commonly screened as a potential Malassezia trigger.")),
        r("Sorbitan Oleate",setOf("sorbitan oleate"),
            c(ConcernType.PORE_CLOGGING,ConcernLevel.LOW,"Fatty ester may contribute to a richer formula."),
            c(ConcernType.FUNGAL_ACNE,ConcernLevel.HIGH,"Oleate ester commonly screened as a potential Malassezia trigger.")),
        r("Stearic Acid",setOf("stearic acid","octadecanoic acid"),
            c(ConcernType.PORE_CLOGGING,ConcernLevel.LOW,"Long-chain fatty acid may feel heavy in some formulations."),
            c(ConcernType.FUNGAL_ACNE,ConcernLevel.HIGH,"C18 fatty acid commonly screened for Malassezia relevance.")),
        r("Oleic Acid",setOf("oleic acid"),
            c(ConcernType.PORE_CLOGGING,ConcernLevel.MODERATE,"May contribute to congestion or barrier effects for some users."),
            c(ConcernType.FUNGAL_ACNE,ConcernLevel.HIGH,"C18 fatty acid commonly screened for Malassezia relevance.")),
        r("Fragrance",setOf("fragrance","parfum","aroma"),
            c(ConcernType.ACNE_IRRITATION,ConcernLevel.MODERATE,"Fragrance can irritate or sensitise reactive skin.")),
        r("Alcohol Denat.",setOf("alcohol denat","denatured alcohol"),
            c(ConcernType.ACNE_IRRITATION,ConcernLevel.MODERATE,"High amounts can be drying or irritating.")),
        r("Sodium Lauryl Sulfate",setOf("sodium lauryl sulfate","sls"),
            c(ConcernType.ACNE_IRRITATION,ConcernLevel.MODERATE,"Strong surfactant can irritate or dry sensitive skin.")),
        r("Limonene",setOf("limonene"),
            c(ConcernType.ACNE_IRRITATION,ConcernLevel.LOW,"Oxidised fragrance allergen can sensitise some users.")),
        r("Linalool",setOf("linalool"),
            c(ConcernType.ACNE_IRRITATION,ConcernLevel.LOW,"Oxidised fragrance allergen can sensitise some users."))
    )

    val fungalOilExceptions = setOf("mineral oil","paraffinum liquidum","petrolatum","squalane","hemisqualane","c13 15 alkane")
}
