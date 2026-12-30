package com.porecheck.scanner.data

/**
 * Common label names used only to judge whether text was read as an ingredient list.
 * Inclusion makes no claim about suitability, and it never clears or lowers a rule match.
 */
object RecognizedIngredients {
    val names: Set<String> = """
        water, aqua, eau, glycerin, glycerol, niacinamide, panthenol, allantoin, betaine, urea,
        sodium hyaluronate, hyaluronic acid, hydrolyzed hyaluronic acid, sodium pca, trehalose,
        butylene glycol, propylene glycol, dipropylene glycol, pentylene glycol, caprylyl glycol,
        propanediol, 1 2 hexanediol, ethylhexylglycerin, sorbitol, xylitol, glucose,
        dimethicone, dimethiconol, cyclopentasiloxane, cyclohexasiloxane, cyclomethicone,
        dimethicone vinyl dimethicone crosspolymer, caprylyl methicone, phenyl trimethicone,
        mineral oil, paraffinum liquidum, petrolatum, squalane, hydrogenated polyisobutene,
        isododecane, isohexadecane, c13 15 alkane, caprylic capric triglyceride,
        cetyl alcohol, cetearyl alcohol, stearyl alcohol, behenyl alcohol, alcohol, ethanol,
        phenoxyethanol, benzyl alcohol, sodium benzoate, potassium sorbate, benzoic acid,
        sorbic acid, dehydroacetic acid, methylparaben, ethylparaben, propylparaben, butylparaben,
        chlorphenesin, disodium edta, tetrasodium edta, trisodium ethylenediamine disuccinate,
        citric acid, sodium citrate, lactic acid, sodium lactate, glycolic acid, salicylic acid,
        mandelic acid, azelaic acid, gluconolactone, sodium gluconate, sodium hydroxide,
        potassium hydroxide, triethanolamine, tromethamine, aminomethyl propanol, sodium chloride,
        carbomer, xanthan gum, hydroxyethylcellulose, cellulose gum, sclerotium gum,
        acrylates c10 30 alkyl acrylate crosspolymer, ammonium acryloyldimethyltaurate vp copolymer,
        ascorbic acid, sodium ascorbyl phosphate, magnesium ascorbyl phosphate,
        3 o ethyl ascorbic acid, ascorbyl glucoside, tocopherol, tocopheryl acetate, retinol, retinal,
        adenosine, caffeine, ceramide np, ceramide ap, ceramide eop, cholesterol, phytosphingosine,
        glycine, arginine, serine, proline, alanine, hydrolyzed collagen, bakuchiol, bisabolol,
        benzoyl peroxide, zinc oxide, titanium dioxide, zinc pca, silica, mica, talc, kaolin,
        iron oxides, magnesium sulfate, aluminum hydroxide, tin oxide, bentonite,
        sodium laureth sulfate, cocamidopropyl betaine, coco glucoside, decyl glucoside,
        lauryl glucoside, sodium cocoyl isethionate, sodium lauroyl sarcosinate,
        sodium cocoyl glutamate, cocamide mea, cetearyl glucoside, ceteareth 20, steareth 21,
        avobenzone, butyl methoxydibenzoylmethane, octocrylene, homosalate, ethylhexyl salicylate,
        ethylhexyl methoxycinnamate, ethylhexyl triazone, aloe barbadensis leaf juice,
        aloe barbadensis leaf extract, camellia sinensis leaf extract, centella asiatica extract,
        chamomilla recutita flower extract, glycyrrhiza glabra root extract, madecassoside
    """.split(',').map { it.trim() }.toSet()
}
