# Security and privacy notes

## Intended data handling

The current product design is local-first:
- Camera permission is used for user-initiated label capture.
- OCR is performed on-device using the bundled ML Kit Latin model.
- Pasted and recognized ingredient text is processed locally.
- No user account, backend, cloud storage, analytics, advertising, or telemetry is intended.

These statements must be re-verified against the final merged manifest and dependency graph before release. A dependency update can add permissions or network behavior.

## Repository exclusions

Never commit:
- `*.jks`, `*.keystore`;
- `keystore.properties`;
- passwords, tokens, API keys, signing credentials;
- `local.properties`;
- user photos, OCR dumps, crash logs containing user content;
- generated APK/AAB files unless the owner explicitly requests a release artifact repository.

## Release signing

The upload key was created separately for the owner's Play Console release workflow. The private key and passwords are not part of this repository. Keep encrypted backups in owner-controlled storage. The public certificate may be shared if needed for fingerprint verification; the private keystore must not be.

## Permission verification

Before release, inspect the merged release manifest and verify that only justified permissions remain. The expected runtime permission is CAMERA. In particular, ensure INTERNET and ACCESS_NETWORK_STATE are absent if the app remains fully offline.

## Privacy-policy maintenance

If any feature starts transmitting images, ingredient text, diagnostics, analytics, identifiers, or crash reports, stop and update:
1. in-app disclosure;
2. public privacy policy;
3. Play Console Data safety declaration;
4. consent and retention behavior where applicable.

Do not assume that “on-device” is true simply because source code does not explicitly call a network API; inspect transitive SDK behavior and the final binary.
