# Claude project instructions — PoreCheck

## Mission

Continue development of PoreCheck, a native Android app that screens cosmetic ingredient lists for potential pore-clogging, acne-related, and fungal-acne-related concerns. The current implementation is Kotlin + Jetpack Compose with CameraX and on-device ML Kit OCR.

## Read first

1. `docs/DEVELOPMENT_HANDOVER.md`
2. `docs/ARCHITECTURE.md`
3. `PoreCheckAndroid/docs/ANALYSIS_METHODOLOGY.md`
4. `docs/SECURITY_PRIVACY.md`
5. `docs/KNOWN_LIMITATIONS.md`

## Non-negotiable product principles

- Do not describe a product as medically “safe”, “unsafe”, acne-proof, or guaranteed non-comedogenic. Use calibrated language: “potential concern”, “no listed concerns found”, “not enough information”, and explain why.
- Keep pore-clogging, acne-related, and fungal-acne-related assessments separate. They are different evidence questions and must not be conflated. Owner decision (30 December 2026): a pore-clogging match is stated in both the pore-clogging and acne-prone-skin results, and the acne result must say which reason applies. Irritation matches must not create a pore-clogging warning, and fungal-acne matches must not affect the other two.
- Never imply that a rule match predicts an individual's reaction. Ingredient order is not a reliable concentration measurement except for limited labelling conventions; do not infer concentrations.
- Preserve local/offline processing. Do not add network permission, analytics, advertising SDKs, cloud OCR, telemetry, or remote ingredient submission without explicit product-owner approval and a corresponding privacy-policy/Data safety review.
- Camera permission must be requested only when the user chooses camera scanning. Paste/manual entry must work without camera permission.
- Keep ingredient explanations visible and traceable to the matched rule. Do not silently expand the rule set with unsupported claims.
- No medical diagnosis or treatment advice. The app is an informational cosmetic-label screening aid.

## Engineering constraints

- Native Android only; Kotlin and Jetpack Compose.
- JDK 17; compile/target SDK currently 36; min SDK 23.
- Use the established Gradle dependency versions unless there is a clear compatibility or security reason to update.
- Keep parsing and ingredient analysis in pure Kotlin domain classes and unit-test them independently of Android UI.
- Keep OCR concerns inside the OCR/service layer; do not couple ML Kit types to domain logic.
- Preserve accessibility: labels for controls, adequate touch targets, readable contrast, and useful error states.
- Avoid adding permissions unless strictly required and documented.
- Do not commit signing material, credentials, local.properties, generated APK/AAB files, or user data.

## Working process

1. Inspect current code and tests before changing behavior.
2. State the intended behavior and evidence basis for ingredient-rule changes.
3. Add or update unit tests for parser/rule changes.
4. Run `./gradlew test`; run `./gradlew assembleDebug` or `bundleRelease` when the Android SDK and signing setup are available.
5. Update documentation and version metadata when shipping a release.
6. Report what was actually built and tested. Never claim a build, install, or Play upload that was not performed.

## Ingredient database governance

Before adding a flagged ingredient:
- identify the exact INCI name and synonyms;
- identify the concern category and evidence strength;
- distinguish ingredient-level evidence from whole-formula performance;
- document why the rule applies and its limitations;
- add positive and negative test cases;
- avoid turning anecdotal lists into definitive scientific classifications.

Prefer transparent evidence tiers (for example, stronger / limited / disputed evidence) over a single unexplained score. If the evidence is uncertain, show uncertainty rather than a binary verdict.

## Release identity

Current planned Play identity is `com.porecheck.scanner`, version 1.0.5 / versionCode 6. The application ID must not change after first Play publication. The upload keystore is intentionally not in this repository. Obtain it through the owner's secure channel; never ask them to paste credentials into an issue or commit them.

## Definition of done

A change is complete only when relevant tests pass, privacy/permission behavior is unchanged or explicitly reviewed, user-facing wording is accurate, and docs are updated.
