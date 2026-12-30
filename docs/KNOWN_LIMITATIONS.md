# Known limitations and roadmap

## Current limitations

- Ingredient classifications are heuristic and should not be treated as clinically validated.
- Ingredient-level evidence does not determine finished-product behavior; concentration, vehicle, interactions, exposure, and individual response matter.
- OCR quality varies with label size, lighting, curvature, language, font, and image quality.
- The bundled ML Kit model is for Latin-script text; multilingual ingredient labels may not be recognized reliably.
- A name not found in the local rule database is unknown, not safe.
- `RecognizedIngredients` holds common label names used only to judge whether text was read properly. It is not exhaustive and makes no claim about suitability. An unusual but correctly read list can report “Not enough information”.
- A line break without punctuation is ambiguous. Lists with commas on most lines are joined. In other lists the parser joins lines only where the words show an incomplete name, so some wrapped names may still be split.
- Misread characters (such as `0` for `O`) are not corrected and can hide a match.
- Ingredient aliases and botanical naming can create false matches or misses.
- Fungal-acne compatibility is especially formulation-dependent; avoid simplistic blanket claims.
- No backend or automatic database updates exist in the current architecture.

## Suggested roadmap

1. Build a traceable ingredient evidence register with sources and review dates.
2. Add explicit evidence tiers and “unknown / insufficient evidence” states.
3. Improve OCR correction and confidence display.
4. Add robust parser tests for real-world label edge cases.
5. Add a rule-database coverage indicator and last-updated date.
6. Add an accessible ingredient detail view with category-specific rationale.
7. Consider optional curated database updates only after privacy, security, and maintenance implications are agreed.
8. Add screenshot/UI automation tests and a reproducible CI workflow.

Do not implement roadmap items that introduce new data collection or remote processing without owner approval.
