# PoreCheck

Native Android ingredient-screening app for cosmetic ingredient labels.

PoreCheck lets a user photograph an ingredient label or paste an ingredient list. Text recognition runs locally using the bundled ML Kit Latin model. The resulting ingredient text is parsed and compared with a local, explainable rule set for three screening dimensions:

- potential pore-clogging concerns;
- potential acne-related concerns;
- potential fungal-acne (Malassezia folliculitis) concerns.

**Important:** PoreCheck is an informational screening aid, not a medical device. It does not diagnose, treat, cure, or prevent acne, folliculitis, allergies, or any other condition. “No listed concerns found” is not a guarantee of safety.

## Project status

- Android app version: 1.0.4 (versionCode 5)
- Application ID: `com.porecheck.scanner`
- Native stack: Kotlin, Jetpack Compose, CameraX, ML Kit Text Recognition
- Minimum SDK: 23
- Compile/target SDK: 36
- Java toolchain: 17
- OCR: bundled Latin model; designed for on-device/offline use
- No account, backend, analytics, advertising, or cloud sync is part of the current design.

## Source and takeover notes

Read [CLAUDE.md](CLAUDE.md) first, then [docs/DEVELOPMENT_HANDOVER.md](docs/DEVELOPMENT_HANDOVER.md). These are the working instructions for Claude and future contributors.

The source snapshot and Google Play submission assets were prepared in the 1.0.2 handover package. Do not commit signing keys, passwords, `keystore.properties`, local SDK paths, APKs, or private credentials. The Android source project belongs under `PoreCheckAndroid/`; keep application code, tests, and Gradle files in normal version control rather than treating a release ZIP as the only source of truth.

## Build

Requirements: Android Studio with JDK 17 and Android SDK Platform 36.

```bash
cd PoreCheckAndroid
./gradlew test
./gradlew assembleDebug
```

For a Play release, configure a local `keystore.properties` from the template and run `./gradlew clean test bundleRelease`. Never commit the keystore or populated properties file.

To build on GitHub instead, run the **Signed release** workflow from the Actions tab on `main`. It needs the repository secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`. It publishes a signed APK as a public pre-release and keeps the Google Play bundle as a build artifact.

## Key documentation

- [Claude instructions](CLAUDE.md)
- [Development handover](docs/DEVELOPMENT_HANDOVER.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Ingredient methodology](PoreCheckAndroid/docs/ANALYSIS_METHODOLOGY.md)
- [Release and Play checklist](docs/PLAY_RELEASE_CHECKLIST.md)
- [Security and privacy](docs/SECURITY_PRIVACY.md)
- [Known limitations and roadmap](docs/KNOWN_LIMITATIONS.md)
