# Analysis methodology

## What the app does

PoreCheck performs deterministic, local string matching. It splits a photographed or pasted INCI list into ingredient names, normalizes spelling and punctuation, checks exact aliases, applies a small number of transparent pattern rules, and groups the findings into three categories.

### Pore-clogging screening

The local database includes a conservative group of ingredients repeatedly flagged in historical comedogenicity references, such as isopropyl myristate, isopropyl palmitate, ethylhexyl palmitate, acetylated lanolin, and several rich oils or esters.

Comedogenicity data have substantial limitations. Tests have used different models, concentrations, raw materials, body sites, and scoring methods. Research also shows that the behavior of an individual ingredient does not necessarily predict the behavior of a complete formulation.

Background:

- Waranuch N, et al. *Safety assessment on comedogenicity of dermatological products containing d-alpha tocopheryl polyethylene glycol 1000 succinate*. Heliyon. 2021. https://pmc.ncbi.nlm.nih.gov/articles/PMC8387765/
- Tory S, et al. *Comedogenicity in cosmeceuticals: A review of clinical relevance, testing methods, and regulatory considerations*. Journal of the American Academy of Dermatology International. 2025. https://www.sciencedirect.com/science/article/pii/S2950198925000881

### Acne-prone-skin screening

The acne-prone-skin result combines pore-clogging flags with common irritation or sensitization cautions, including fragrance, selected fragrance allergens, denatured alcohol, strong surfactants, menthol, and aromatic essential oils. These ingredients do not cause acne in every user; the category indicates that they may aggravate reactive or inflamed skin.

### Malassezia or “fungal acne” screening

“Fungal acne” is a popular term for Malassezia folliculitis, which is distinct from acne vulgaris. Malassezia species are lipid-dependent and use host or environmental lipids. The app therefore flags selected long-chain fatty acids, fatty-acid esters, polysorbates, plant oils, and butters as potential concerns. This is a deliberately cautious ingredient-screening heuristic, not proof that a finished product will cause or worsen folliculitis.

Background:

- Liebregts J, et al. *Lipid-dependent growth of Malassezia spp. in defined medium*. 2025. https://pmc.ncbi.nlm.nih.gov/articles/PMC12416284/
- Billamboz M, et al. *Anti-Malassezia Drug Candidates Based on Virulence Factors*. Journal of Fungi. 2023. https://pmc.ncbi.nlm.nih.gov/articles/PMC10609646/
- Saunte DML, et al. *Malassezia-Associated Skin Diseases, the Use of Diagnostics and Treatment*. Frontiers in Cellular and Infection Microbiology. 2020. https://www.frontiersin.org/articles/10.3389/fcimb.2020.00112/full
- DermNet. *Malassezia infections*. https://dermnetnz.org/topics/malassezia-infections

## Interpretation rules

- **Potential concern found:** one or more ingredients matched the local rules.
- **Not enough information:** nothing matched, and fewer than three names and less than half of the list were recognised, so no result is given.
- **No listed flags:** at least three names, or half of a shorter list, were recognised and none of the parsed ingredients matched. This is not equivalent to proven safety.
- **Low/moderate/high:** a triage label for the app's own rules, not a validated clinical probability.

## Known limitations

- OCR can misread small, curved, reflective, or low-contrast labels.
- INCI synonyms and spelling variants are not exhaustive.
- Ingredient order provides only approximate concentration information and is not currently weighted.
- Encapsulation, neutralization, processing, and interactions between ingredients are not modeled.
- Rinse-off and leave-on products are assessed using the same rules.
- The app does not diagnose acne, rosacea, dermatitis, allergy, or folliculitis.

## Recommended governance

For a public release, maintain rule changes in a reviewed changelog. Each addition should include a source, rationale, aliases, intended category, and review date. A dermatologist or cosmetic chemist should review claims and user-facing wording.
