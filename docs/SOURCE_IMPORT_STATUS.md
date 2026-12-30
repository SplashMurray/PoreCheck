# Source import status — 30 December 2026

The repository has been initialized with the project README, Claude instructions, architecture and development handover documentation, security/privacy notes, Play release checklist, and a subset of the Kotlin/Gradle implementation.

**This is not yet a complete, buildable source import.** The following parts of the 1.0.2 source package still need to be added from the supplied release-source archive before a clean build can be expected:

- `app/src/main/java/com/porecheck/scanner/data/IngredientRules.kt`
- `app/src/main/java/com/porecheck/scanner/ui/PoreCheckApp.kt`
- `app/src/main/java/com/porecheck/scanner/ui/CameraScreen.kt`
- `app/src/main/java/com/porecheck/scanner/ui/theme/`
- `app/src/main/res/`
- `app/src/test/`
- `app/src/main/AndroidManifest.xml`
- `app/proguard-rules.pro`
- `gradle/wrapper/gradle-wrapper.properties`, wrapper launcher scripts, and the remaining project metadata.

The original full source archive is `PoreCheck-1.0.2-release-source.zip` from the handover package. Restore the full contents into `PoreCheckAndroid/` (preserving its internal paths) and verify that the files above are present. Do not overwrite the handover docs or `.gitignore` without reviewing them.

No upload keystore, signing password, populated `keystore.properties`, APK, or AAB has been committed. Keep those private.

Claude should begin by completing and verifying this source import, then run the unit tests and build. Do not treat this repository as release-ready until that work is done.
