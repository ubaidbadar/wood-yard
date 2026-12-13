# Wood Yard Google Play release

A push to `main` runs the release workflow. It reads the highest existing Google Play bundle version code and increments it by exactly one, builds and verifies a signed APK and AAB, then publishes the AAB to the **internal testing** track.

The application ID is `pk.woodyard`. Create the matching app in Play Console and grant the service account access to it before enabling automatic publication.

## GitHub Actions secrets

Configure these in **Wood Yard → Settings → Secrets and variables → Actions**:

- `PLAY_SERVICE_ACCOUNT_JSON`: Google Play Android Publisher service-account JSON with access to the Wood Yard app and internal testing track.
- `ANDROID_KEYSTORE_BASE64`: Base64-encoded upload keystore. For large values, the workflow also supports the split secrets below.
- `ANDROID_KEYSTORE_PASSWORD`: upload keystore password.
- `ANDROID_KEY_ALIAS`: upload key alias.
- `ANDROID_KEY_PASSWORD`: upload key password.

For a split keystore, provide all five values instead of `ANDROID_KEYSTORE_BASE64`:

- `ANDROID_KEYSTORE_B64_1`
- `ANDROID_KEYSTORE_B64_2`
- `ANDROID_KEYSTORE_B64_3`
- `ANDROID_KEYSTORE_B64_4A`
- `ANDROID_KEYSTORE_B64_4B`

The split format follows the established Qist Retailer release workflow; its key password is the same as the store password.

## CI and validation

- Pushes to `dev`, pull requests targeting `dev`, `stage` or `main`, reusable workflow calls and manual runs execute build, lint and unit tests.
- A manual CI run also builds a signed validation APK without publishing it.
- Main-branch releases are serialized so two runs cannot select the same version code. The signed build reuses Gradle's dependency and configuration caches. Play CD only runs for app, Gradle, release-script or version-baseline changes; documentation-only commits do not create a new Play release.
- Debug APKs and check reports are retained for 14 days; signed release artifacts are retained for 14–30 days.

If the upload-keystore secrets are missing, the main-branch workflow completes with a warning and skips signed builds and publication; this keeps an unconfigured new app from producing a misleading failed deployment. Once the upload key is configured, a missing Play service-account secret still produces signed manual-upload artifacts using `build-woodyard.txt` and fails the publication gate with a clear message. Update that baseline after a manual Play upload. No signing key or service-account JSON belongs in the repository.
