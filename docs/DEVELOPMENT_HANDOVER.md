# PoreCheck — development handover

**Owner:** SplashMurray  
**Repository:** https://github.com/SplashMurray/PoreCheck  
**Current baseline:** Android app 1.0.2, versionCode 3  
**Prepared:** 30 December 2026

## 1. Product purpose

PoreCheck is a native Android utility for checking cosmetic ingredient labels. A user can photograph a label or paste the ingredient list. OCR extracts text locally, the user can edit the text, and a local rule engine assesses ingredients in three separate categories:

1. Potential pore-clogging / comedogenic concern.
2. Potential acne-related concern.
3. Potential fungal-acne / Malassezia-related concern.

The app is not a medical diagnostic tool. The results are screening flags and educational explanations, not guarantees about a finished formulation or an individual's skin response.

## 2. Current implementation

- Kotlin Android app.
- Jetpack Compose UI.
- CameraX for capture.
- ML Kit Latin text recognition, bundled model.
- Local parser normalizes OCR/pasted text into candidate ingredient names.
- Local ingredient rules and analyzer return category assessments and explanations.
- No account, backend, analytics, advertising, or cloud service in the current architecture.
- User can paste text; UI wording should say “Paste the ingredients list”, not “Paste the INCI list”.

The 1.0.2 release-source baseline includes the following important files (paths relative to `PoreCheckAndroid/app/src/main/java/com/porecheck/scanner/`):

- `MainActivity.kt`: Android activity and Compose entry point.
- `MainViewModel.kt`: screen state and orchestration between OCR, parsing, and analysis.
- `ui/PoreCheckApp.kt`: main Compose UI.
- `ui/CameraScreen.kt`: CameraX screen/capture workflow.
- `ocr/TextRecognizerService.kt`: ML Kit OCR wrapper.
- `domain/IngredientModels.kt`: domain result types.
- `domain/IngredientTextParser.kt`: text normalization and ingredient splitting.
- `domain/IngredientAnalyzer.kt`: category assessment and rule matching.
- `data/IngredientRules.kt`: local ingredient rules and explanatory metadata.
- `ui/theme/*`: Compose theme.
- Unit tests under `app/src/test/java/com/porecheck/scanner/domain/`.

## 3. Build environment

- JDK 17.
- Android SDK Platform 36.
- Application ID: `com.porecheck.scanner`.
- minSdk 23, targetSdk 36, compileSdk 36.
- Gradle wrapper configuration is in `gradle/wrapper/gradle-wrapper.properties`. The wrapper JAR is intentionally fetched/verified by the project's launcher scripts rather than committed.
- Standard local checks: `./gradlew test`, `./gradlew assembleDebug`.
- Play bundle: `./gradlew clean test bundleRelease`, with local signing config.

## 4. Immediate priorities for Claude

### P0 — establish reproducible baseline

- Confirm the complete Android source is present in the repository under `PoreCheckAndroid/`.
- Open/build with JDK 17 and SDK 36.
- Run all unit tests and record actual results.
- Verify the final merged manifest has no INTERNET or ACCESS_NETWORK_STATE permission.
- Verify the OCR dependency/model really works offline on a clean install, including first-run behavior with airplane mode enabled.
- Validate APK/AAB packaging on a 16 KB page-size emulator/device.

### P1 — scientific quality of the ingredient rules

The current rules are a heuristic screening database, not a clinically validated classifier. Audit each entry:
- exact INCI spelling and aliases;
- rule category/categories;
- evidence quality and source;
- whether evidence concerns pure ingredient, concentration, vehicle, or finished formulation;
- whether the fungal-acne rule has a plausible mechanism and appropriate caveat;
- false positives/false negatives and test coverage.

Add evidence metadata and a source register. Do not invent citations. Do not present a single “acne safe” verdict as medical fact. Consider “No concerns identified in our current ingredient database” rather than “safe”.

### P2 — usability and accessibility

- Improve OCR editing flow and ingredient token highlighting.
- Handle OCR confidence/uncertain segmentation explicitly.
- Add tests for comma/semicolon separators, parentheses, ingredient percentages, duplicate names, hyphenated INCI terms, botanical names, and OCR substitutions.
- Ensure paste works without camera permission.
- Check TalkBack, large font, dark theme, contrast, and camera denial states.
- Consider a manual “unknown / not in database” status so users understand incomplete coverage.

### P3 — Play release readiness

- Verify permanent package ID and version code policy before first upload.
- Use owner-controlled upload key, kept outside Git.
- Rebuild a signed AAB from checked-in source; do not use the debug APK or the repackaged compatibility APK as the Play artifact.
- Complete Play Console Data safety and Health apps declarations based on actual release behavior.
- Publish the privacy policy at a public HTTPS URL and replace placeholders.
- Capture genuine screenshots from the release build.
- Test internal track, pre-launch report, Android 16 KB compatibility, and install/update path.

## 5. Privacy and signing

The app is intended to work locally. The manifest should request camera permission only. Do not add Internet access or send image/text data to remote systems without explicit approval and a full policy review.

The Play upload keystore and credentials are not in this repository. They were supplied separately to the owner. Keep them encrypted and backed up; never commit them. If the key is lost, follow the Play Console upload-key reset process.

## 6. Important previous build history

Earlier debug APKs had differing signing certificates, which caused Android update conflicts. A repackaged test APK also failed due to native library alignment. A later compatible APK installed successfully on the owner's Pixel device. Treat that as device-install evidence only; it is not a substitute for a clean release AAB build and Play pre-launch verification.

The app's visible wording was changed from “Paste the INCI list” to “Paste the ingredients list”. Preserve the plain-language wording.

## 7. What not to do

- Do not commit the upload JKS, credentials file, populated keystore properties, APK/AAB, or local SDK paths.
- Do not claim scientific validation without a documented review.
- Do not add remote APIs, accounts, telemetry, ads, or analytics without owner approval.
- Do not change package ID after first Play publication.
- Do not call the app medically acne-safe or fungal-acne-safe.
- Do not treat a missing database match as proof of safety.

## 8. First Claude task

Start by inspecting repository contents and confirming the full app source tree is present. If the repo contains only this handover material or a source archive, restore the source into `PoreCheckAndroid/` as normal files, then run tests. Report missing files and build blockers before changing product behavior.
