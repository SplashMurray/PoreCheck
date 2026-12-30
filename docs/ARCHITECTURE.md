# Architecture

## High-level data flow

```text
CameraX capture ──> ML Kit TextRecognizer ──┐
                                            ├─> editable ingredient text
Clipboard paste / manual input ─────────────┘
                                                    |
                                                    v
                                         IngredientTextParser
                                                    |
                                                    v
                                           IngredientAnalyzer
                                                    |
                                  local IngredientRules database
                                                    |
                                                    v
                               three independent category assessments
                                                    |
                                                    v
                                         Compose results UI
```

## Layers

### UI

Jetpack Compose screens own user interaction and presentation. Camera capture is implemented separately from the main screen. UI should display uncertainty and explanations, not overstate a category as a diagnosis.

### ViewModel

The ViewModel coordinates input state, OCR results, parsing, and analysis. Keep long-running OCR work off the main thread. Expose immutable state to Compose.

### OCR

The ML Kit wrapper reads the whole, unmodified photo and then keeps the lines whose centres are inside the on-screen frame (`ScanFrame`). Do not crop first: cut letters make OCR invent characters. If no line is inside, all text is returned for the user to edit. It should not decide whether an ingredient is comedogenic or acne-triggering. Keep OCR-specific classes out of the domain layer.

### Domain

- Parser: normalizes line breaks, punctuation, and common OCR noise; splits candidate ingredient tokens.
- Analyzer: compares normalized tokens with known rule entries and produces independent category outcomes.
- Models: typed results and category metadata.

### Data

The rule set is a local Kotlin data source. It should remain auditable and version-controlled. Each entry should eventually carry canonical INCI, aliases, category, evidence tier, concise rationale, and source references.

## Key invariants

1. A single ingredient may have different status across categories. Pore-clogging matches are also stated in the acne-prone-skin result, with the reason shown.
2. Unknown ingredients are not automatically safe. They are listed, and a category with no match reports `NOT_ENOUGH_INFORMATION` unless at least three names, or half of a shorter list, are recognised.
3. A rule match is a screening flag, not a prediction of individual response.
4. Ingredient order is not used to calculate a concentration.
5. The app should continue to work without network access.
6. The parser must preserve user-editable source text and avoid silently deleting unrecognized content.
