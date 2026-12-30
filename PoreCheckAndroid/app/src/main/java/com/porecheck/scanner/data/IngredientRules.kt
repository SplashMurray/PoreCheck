package com.porecheck.scanner.data

import com.porecheck.scanner.domain.Concern
import com.porecheck.scanner.domain.ConcernLevel
import com.porecheck.scanner.domain.ConcernType
import com.porecheck.scanner.domain.IngredientRule

/**
 * A deliberately conservative local rule set.
 *
 * These entries identify ingredients commonly discussed as potential concerns for
 * acne-prone or Malassezia-sensitive skin. They are screening flags, not diagnoses.
 * Product concentration, formulation, contact time and individual response matter.
 */
object IngredientRules {
    private fun concern(
        type: ConcernType,
        level: ConcernLevel,
        reason: String
    ) = Concern(type, level, reason)

    private fun rule(
        name: String,
        aliases: Set<String> = setOf(name),
        vararg concerns: Concern
    ) = IngredientRule(name, aliases, concerns.toList())

    val exactRules: List<IngredientRule> = listOf(
        rule(
            "Isopropyl Myristate",
            setOf("isopropyl myristate", "ipm"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.HIGH, "A fatty ester frequently flagged as highly comedogenic in screening lists."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "A myristate ester can provide long-chain fatty material that may be unsuitable for Malassezia-sensitive skin.")
        ),
        rule(
            "Isopropyl Palmitate",
            setOf("isopropyl palmitate"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.HIGH, "A rich palmitate ester commonly flagged for pore-clogging potential."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "A palmitate ester is a potential Malassezia trigger.")
        ),
        rule(
            "Isopropyl Isostearate",
            setOf("isopropyl isostearate"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.HIGH, "A heavy ester commonly flagged for pore-clogging potential."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE, "A long-chain fatty ester may be unsuitable for Malassezia-sensitive skin.")
        ),
        rule(
            "Myristyl Myristate",
            setOf("myristyl myristate"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.HIGH, "A waxy fatty ester commonly flagged as strongly comedogenic."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "Contains myristate-derived long-chain fatty material.")
        ),
        rule(
            "Myristyl Lactate",
            setOf("myristyl lactate"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.HIGH, "A fatty ester commonly flagged for pore-clogging potential."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE, "Contains a long-chain myristyl group that may be unsuitable for Malassezia-sensitive skin.")
        ),
        rule(
            "Ethylhexyl Palmitate",
            setOf("ethylhexyl palmitate", "octyl palmitate"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.HIGH, "A rich emollient ester frequently flagged as comedogenic."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "A palmitate ester is a potential Malassezia trigger.")
        ),
        rule(
            "Ethylhexyl Stearate",
            setOf("ethylhexyl stearate", "octyl stearate"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.HIGH, "A heavy stearate ester commonly flagged for pore-clogging potential."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "A stearate ester is a potential Malassezia trigger.")
        ),
        rule(
            "Butyl Stearate",
            setOf("butyl stearate"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.HIGH, "A heavy fatty ester commonly flagged as comedogenic."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "A stearate ester is a potential Malassezia trigger.")
        ),
        rule(
            "Decyl Oleate",
            setOf("decyl oleate"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.MODERATE, "A rich oleate ester that may be problematic for some acne-prone users."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "An oleate ester is a potential Malassezia trigger.")
        ),
        rule(
            "Oleyl Alcohol",
            setOf("oleyl alcohol"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.MODERATE, "A long-chain fatty alcohol that can feel heavy and is flagged on some comedogenicity lists."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE, "A C18 fatty alcohol may be unsuitable for some Malassezia-sensitive users.")
        ),
        rule(
            "Laureth-4",
            setOf("laureth 4", "laureth-4"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.HIGH, "Frequently flagged as strongly comedogenic in ingredient-screening references."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE, "A lauryl-derived ingredient may be unsuitable for Malassezia-sensitive skin.")
        ),
        rule(
            "Oleth-3",
            setOf("oleth 3", "oleth-3"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.HIGH, "Frequently flagged as strongly comedogenic in ingredient-screening references."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE, "An oleyl-derived ingredient may be unsuitable for Malassezia-sensitive skin.")
        ),
        rule(
            "Acetylated Lanolin",
            setOf("acetylated lanolin", "acetylated lanolin alcohol"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.HIGH, "Lanolin derivatives are commonly flagged for pore-clogging potential in acne-prone skin."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE, "Lanolin contains complex lipids that may be unsuitable for Malassezia-sensitive skin.")
        ),
        rule(
            "Lanolin",
            setOf("lanolin", "lanolin alcohol", "wool wax", "wool alcohols"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.MODERATE, "A rich occlusive lipid that may clog pores for some users."),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.LOW, "Lanolin can also cause contact sensitivity in some people."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE, "Contains complex lipids that may be unsuitable for Malassezia-sensitive skin.")
        ),
        rule(
            "Coconut Oil",
            setOf("coconut oil", "cocos nucifera oil", "cocos nucifera coconut oil"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.HIGH, "A highly occlusive oil that commonly causes congestion in acne-prone facial skin."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "Contains fatty acids and triglycerides that can be unsuitable for Malassezia-sensitive skin.")
        ),
        rule(
            "Cocoa Butter",
            setOf("cocoa butter", "theobroma cacao seed butter", "theobroma cacao cocoa seed butter"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.MODERATE, "A rich butter that can be congesting for some acne-prone users."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "A plant butter rich in long-chain fatty material.")
        ),
        rule(
            "Wheat Germ Oil",
            setOf("wheat germ oil", "triticum vulgare germ oil"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.HIGH, "A rich oil commonly placed high on comedogenicity screening lists."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "A plant oil containing long-chain fatty acids and triglycerides.")
        ),
        rule(
            "Algae Extract",
            setOf("algae extract", "algin", "alginic acid", "laminaria digitata extract", "laminaria saccharina extract"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.MODERATE, "Some algae-derived ingredients are reported as congesting for acne-prone users, though evidence is inconsistent.")
        ),
        rule(
            "Carrageenan",
            setOf("carrageenan", "chondrus crispus extract", "irish moss extract"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.MODERATE, "Often flagged on acne ingredient lists, although real-world effects depend on formulation.")
        ),
        rule(
            "Glyceryl Stearate",
            setOf("glyceryl stearate", "glyceryl stearate se", "glycerol monostearate"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.LOW, "A fatty emulsifier that may be congesting in richer formulations for some users."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "A stearate ester is a potential Malassezia trigger.")
        ),
        rule(
            "Glyceryl Oleate",
            setOf("glyceryl oleate"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.MODERATE, "A rich oleate ester that may be congesting for some users."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "An oleate ester is a potential Malassezia trigger.")
        ),
        rule(
            "PEG-100 Stearate",
            setOf("peg 100 stearate", "peg-100 stearate"),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE, "A stearate-derived emulsifier that may be unsuitable for Malassezia-sensitive skin.")
        ),
        rule(
            "Sorbitan Oleate",
            setOf("sorbitan oleate"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.LOW, "A fatty ester that may contribute to a richer, potentially congesting formula."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "An oleate ester is a potential Malassezia trigger.")
        ),
        rule(
            "Sorbitan Stearate",
            setOf("sorbitan stearate", "sorbitan sesquistearate"),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "A stearate ester is a potential Malassezia trigger.")
        ),
        rule(
            "Polysorbates",
            setOf("polysorbate 20", "polysorbate 40", "polysorbate 60", "polysorbate 80"),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE, "Polysorbates contain fatty-acid esters and are commonly screened as potential Malassezia triggers.")
        ),
        rule(
            "Stearic Acid",
            setOf("stearic acid", "octadecanoic acid"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.LOW, "A long-chain fatty acid that may feel heavy in some formulations."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "A C18 fatty acid can be used by Malassezia species.")
        ),
        rule(
            "Oleic Acid",
            setOf("oleic acid", "octadecenoic acid"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.MODERATE, "May disrupt the barrier or contribute to congestion for some acne-prone users."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "A C18 fatty acid can be used by Malassezia species.")
        ),
        rule(
            "Palmitic Acid",
            setOf("palmitic acid", "hexadecanoic acid"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.LOW, "A long-chain fatty acid that may feel heavy in some formulations."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "A C16 fatty acid can be used by Malassezia species.")
        ),
        rule(
            "Myristic Acid",
            setOf("myristic acid", "tetradecanoic acid"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.MODERATE, "A fatty acid commonly flagged for pore-clogging potential."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "A C14 fatty acid can be used by Malassezia species.")
        ),
        rule(
            "Lauric Acid",
            setOf("lauric acid", "dodecanoic acid"),
            concern(ConcernType.PORE_CLOGGING, ConcernLevel.MODERATE, "A fatty acid commonly flagged for pore-clogging potential."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.HIGH, "A C12 fatty acid can be used by Malassezia species.")
        ),
        rule(
            "Linoleic Acid",
            setOf("linoleic acid"),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE, "A long-chain fatty acid that may be metabolized by Malassezia.")
        ),
        rule(
            "Fragrance",
            setOf("fragrance", "parfum", "aroma"),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.MODERATE, "Fragrance can irritate or sensitize reactive, inflamed or acne-prone skin.")
        ),
        rule(
            "Alcohol Denat.",
            setOf("alcohol denat", "denatured alcohol", "sd alcohol 40", "sd alcohol 40 b"),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.MODERATE, "High amounts can be drying or irritating, which may aggravate sensitive acne-prone skin.")
        ),
        rule(
            "Isopropyl Alcohol",
            setOf("isopropyl alcohol", "isopropanol"),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.MODERATE, "Can be drying and irritating, especially in leave-on products.")
        ),
        rule(
            "Sodium Lauryl Sulfate",
            setOf("sodium lauryl sulfate", "sls"),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.MODERATE, "A strong surfactant that can irritate or dry sensitive skin; rinse-off contact time matters.")
        ),
        rule(
            "Menthol",
            setOf("menthol"),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.MODERATE, "Cooling sensation can mask irritation and may aggravate reactive skin.")
        ),
        rule(
            "Peppermint Oil",
            setOf("peppermint oil", "mentha piperita oil", "mentha piperita peppermint oil"),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.MODERATE, "An aromatic essential oil that can irritate or sensitize acne-prone skin."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE, "A botanical oil with lipid components that may be unsuitable for Malassezia-sensitive skin.")
        ),
        rule(
            "Eucalyptus Oil",
            setOf("eucalyptus oil", "eucalyptus globulus leaf oil"),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.MODERATE, "An aromatic essential oil that can irritate or sensitize reactive skin."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE, "A botanical oil that may be unsuitable for Malassezia-sensitive skin.")
        ),
        rule(
            "Tea Tree Oil",
            setOf("tea tree oil", "melaleuca alternifolia leaf oil"),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.LOW, "Can cause irritation or allergic contact dermatitis despite antimicrobial activity."),
            concern(ConcernType.FUNGAL_ACNE, ConcernLevel.MODERATE, "A botanical oil that may be unsuitable for Malassezia-sensitive skin.")
        ),
        rule(
            "Limonene",
            setOf("limonene", "d limonene"),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.LOW, "An oxidizable fragrance allergen that can sensitize some users.")
        ),
        rule(
            "Linalool",
            setOf("linalool"),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.LOW, "An oxidizable fragrance allergen that can sensitize some users.")
        ),
        rule(
            "Citral",
            setOf("citral"),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.LOW, "A fragrance allergen that can irritate or sensitize reactive skin.")
        ),
        rule(
            "Citronellol",
            setOf("citronellol"),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.LOW, "A fragrance allergen that can irritate or sensitize reactive skin.")
        ),
        rule(
            "Eugenol",
            setOf("eugenol"),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.LOW, "A fragrance allergen that can irritate or sensitize reactive skin.")
        ),
        rule(
            "Geraniol",
            setOf("geraniol"),
            concern(ConcernType.ACNE_IRRITATION, ConcernLevel.LOW, "A fragrance allergen that can irritate or sensitize reactive skin.")
        )
    )

    /** Oils and butters that should not be caught by the broad fungal-acne lipid rule. */
    val fungalOilExceptions: Set<String> = setOf(
        "mineral oil",
        "paraffinum liquidum",
        "liquid paraffin",
        "petrolatum",
        "petroleum jelly",
        "squalane",
        "hemisqualane",
        "c13 15 alkane",
        "c13-15 alkane",
        "hydrogenated polyisobutene"
    )
}
