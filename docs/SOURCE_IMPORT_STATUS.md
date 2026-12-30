# Source import status — 30 December 2026

`PoreCheckAndroid/` now matches the original `PoreCheck-1.0.2-release-source.zip`, compared file by file. This replaces an earlier condensed rewrite that had a placeholder camera screen and 17 of the 45 ingredient rules.

Intentional differences from the archive:

- `LICENSE` (MIT) is at the repository root, added with the owner's approval on 30 December 2026.
- `PoreCheckAndroid/.gitignore` keeps the repository version, which also excludes APK and AAB files.

Verification:

- The parser, analyser and rules compile, and the 7 original unit tests pass when run directly with JUnit (not through Gradle).
- No Android build has been run. The UI, camera, OCR and merged manifest are untested, so do not describe this as release-ready.

No keystore, signing password, populated `keystore.properties`, APK or AAB is committed.
