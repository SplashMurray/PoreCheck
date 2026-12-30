# Google Play release checklist

## Before first submission

- [ ] Confirm `com.porecheck.scanner` is the intended permanent application ID.
- [ ] Confirm developer account type and applicable health-app account requirements in Play Console.
- [ ] Replace all `REPLACE_...` placeholders in listing/policy material.
- [ ] Host privacy policy at a public HTTPS URL and add the same URL in Play Console and the app.
- [ ] Review Data safety answers against the final release binary.
- [ ] Complete the Health apps declaration accurately.
- [ ] Complete target audience, content rating, ads, app access, and reviewer instructions.
- [ ] Capture genuine screenshots from the release build.
- [ ] Review store description for medical claims and unsupported safety guarantees.
- [ ] Confirm the ingredient rule methodology and evidence sources have been reviewed.

## Build

- [ ] JDK 17 and Android SDK Platform 36 installed.
- [ ] Owner-controlled upload key configured locally; no key in Git.
- [ ] Run `./gradlew clean test bundleRelease`.
- [ ] Confirm AAB signature and package/version metadata.
- [ ] Inspect merged release manifest for unexpected permissions.
- [ ] Check native libraries and 16 KB page-size compatibility.
- [ ] Test install, first launch, camera permission, paste flow, OCR, and update path.
- [ ] Upload to internal testing first; inspect Play pre-launch report.

## Release discipline

- Increment `versionCode` for every Play upload.
- Keep `applicationId` unchanged after first publication.
- Keep the upload key safe; do not rotate it casually.
- Tag source corresponding to the uploaded AAB.
- Record AAB SHA-256, commit SHA, version code, and Play track.
- Re-run privacy and policy review whenever dependencies or data flows change.
