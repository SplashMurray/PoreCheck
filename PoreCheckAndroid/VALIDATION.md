# Validation report

Date: 13 July 2026

## Passed

- The pure Kotlin ingredient parser and analysis engine compiled and ran a smoke test successfully.
- The test ingredient list produced the expected pore-clogging and fungal-acne findings.
- All nine Android XML resource/manifest files parsed successfully.
- No `com.example.porecheck` sample package references remain in release source or documentation.
- Application ID and namespace are both `com.porecheck.scanner`.
- Version is `1.0.2`, version code `3`.
- The runtime source contains no unresolved `REPLACE_...` placeholders.
- The manifest requests camera access and explicitly removes internet, network-state, and advertising-ID permissions contributed by dependencies.
- Store title is 28 characters; the short description is 79 characters.
- Store icon, feature graphic, and four screenshots have the expected pixel dimensions and image modes.
- The upload keystore contains a 4,096-bit RSA private key and a SHA-256 certificate valid through 23 December 2094.

## Not performed in this runtime

A complete Android Gradle `bundleRelease` build was not performed because this execution environment does not contain an Android SDK and cannot download Android/Gradle components directly. Consequently, this package does not claim that an AAB was generated or Play Console validated.

The publisher must run the included release build script on a machine with JDK 17, Android SDK Platform 36, and network access for dependency resolution. Upload the resulting signed AAB to an internal-testing track and review Play Console’s bundle inspection and pre-launch report before production.
