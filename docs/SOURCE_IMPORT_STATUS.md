# Source import status — 30 December 2026

At commit `c032dc1`, `PoreCheckAndroid/` matched the original `PoreCheck-1.0.2-release-source.zip`, compared file by file. This replaces an earlier condensed rewrite that had a placeholder camera screen and 17 of the 45 ingredient rules.

Intentional differences from the archive:

- `LICENSE` (MIT) is at the repository root, added with the owner's approval on 30 December 2026.
- `PoreCheckAndroid/.gitignore` keeps the repository version, which also excludes APK and AAB files.

Verification:

- The parser, analyser and rules compile, and the 7 original unit tests pass when run directly with JUnit (not through Gradle).
- GitHub Actions run 52715067212 passed for commit `c032dc1`: unit tests, debug APK and unsigned release APK. Neither APK requests internet, network-state or advertising-ID permission.
- The camera, OCR and screens have not been tested on a device, so do not describe this as release-ready.

No keystore, signing password, populated `keystore.properties`, APK or AAB is committed.
