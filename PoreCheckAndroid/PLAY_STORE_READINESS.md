# Google Play readiness status — 13 July 2026

## Completed in this package

- Permanent-style application ID selected: `com.porecheck.scanner`.
- Version advanced to `1.0.2` (`versionCode 3`).
- Release signing configuration added.
- Only camera permission remains; network and advertising-ID permissions are removed.
- In-app privacy policy and medical limitation are visible.
- Adaptive launcher icon and Play listing graphics are included.
- Store listing copy and suggested Play Console declarations are included.
- A dedicated upload keystore and public certificate are supplied separately from the public submission ZIP.

## Must be completed by the publisher

1. Replace the developer name, contact email, and hosted privacy-policy URL placeholders.
2. Host `privacy-policy-site/index.html` at an active public HTTPS URL.
3. Build a clean signed `.aab` using JDK 17, Android SDK 36, and the supplied upload key.
4. Create the app in Play Console using the exact application ID.
5. Enrol in Play App Signing and upload the release AAB to internal testing first.
6. Complete every App content declaration, using the prepared answers as a guide.
7. Review the health-app declaration and avoid absolute medical or safety claims.
8. Run Play pre-launch reports and test the final Play-delivered build.

## Strongly recommended before production

- Have the ingredient rules and user-facing explanations reviewed by a dermatologist or appropriately qualified cosmetic scientist.
- Publish a dated methodology/evidence page and a correction route.
- Capture screenshots from the final release build on a real phone.
- Test TalkBack, large text, dark mode, camera denial, low-quality labels, and API 23 through current Android versions.
- Back up the upload keystore and credentials in two secure offline locations.
