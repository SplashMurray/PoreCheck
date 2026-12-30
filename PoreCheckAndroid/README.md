# PoreCheck Android — Google Play release source

PoreCheck is a native Kotlin/Jetpack Compose Android app that photographs or accepts a pasted cosmetic ingredient list and screens it against a local ingredient rule set.

## Release identity

- Application ID: `com.porecheck.scanner`
- Version name: `1.0.4`
- Version code: `5`
- Minimum SDK: 23
- Target/compile SDK: 36
- Java: 17

The application ID can still be changed before the first Play Console upload. After the app is published under an application ID, that ID must remain unchanged for future updates.

## Privacy and permissions

The manifest requests camera permission only. Internet, network-state, and advertising-ID permissions are explicitly removed. The bundled ML Kit Latin text-recognition model processes camera frames on the device. The app has no account system, advertising, analytics, server, or cloud storage.

## Build a signed Play bundle

1. Install JDK 17 and Android SDK Platform 36.
2. Copy `keystore.properties.template` to `keystore.properties`.
3. Put your upload keystore in a secure location and complete the four values in `keystore.properties`.
4. Run:

```bash
./gradlew clean test bundleRelease
```

The signed Android App Bundle is produced at:

```text
app/build/outputs/bundle/release/app-release.aab
```

Upload that `.aab` to a Play Console testing track and enrol the app in Play App Signing. Do not publish the debug or compatibility-test APKs.

## Important medical limitation

PoreCheck is an ingredient-screening aid, not a medical device. It does not diagnose, treat, cure, or prevent acne, folliculitis, or any other condition. Ingredient concentration, complete formulation, exposure, allergies, and individual response are not inferable from a label alone.

## Included release materials

The parent submission package contains:

- Play store icon, feature graphic, and four phone screenshots;
- store title, descriptions, and release notes;
- a host-ready privacy-policy webpage;
- suggested Play Console answers for Data safety, Health apps, content rating, ads, app access, and target audience;
- release build scripts and signing instructions.

Replace every `REPLACE_...` placeholder before submission. The generated screenshots are polished listing previews; capture final screenshots from the signed release on a physical device before production submission when practical.
