# CI and tester builds

Two GitHub Actions workflows live in `.github/workflows/`.

| Workflow | Runs on | What it does |
|---|---|---|
| `ci.yml` (CI) | every pull request, pushes to `main`, manual | Secret scan: every PR commit and all tracked files ([`SECURITY.md`](SECURITY.md)). Android: debug + release build and lint (Ubuntu). iOS: links the Kotlin framework and builds the whole iOS app for the simulator with `xcodebuild`, unsigned (macOS). The `CI passed` job sums them up and is the required check. |
| `distribute.yml` (Distribute tester builds) | pushes to `main`, manual | Android release APK to Firebase App Distribution, iOS archive to TestFlight. Each job runs only when its secrets are set; otherwise it is skipped with a notice. |

## Branch protection

`main` accepts changes only through pull requests whose `CI passed` check is green and up to date with `main`. Admins follow the same rules, and force pushes and branch deletion are off.

Apply it to a repo (needs `gh` with admin rights on that repo):

```bash
scripts/protect-main.sh <owner>/<repo>
```

The same settings by hand: Settings → Branches → Add rule for `main` → *Require a pull request before merging* (0 approvals), *Require status checks to pass* + *Require branches to be up to date*, add `CI passed`, *Require linear history*, *Do not allow bypassing the above settings*.

The required check is the `CI passed` job, not `Android` or `iOS` directly, so jobs can be added or renamed in `ci.yml` without touching branch protection.

## Secrets

Secrets live only in **Settings → Secrets and variables → Actions** of the repo. Never commit them, and never put them in `gradle.properties`, `local.properties` or the Xcode project.

### Firebase App Distribution (Android)

| Secret | Value |
|---|---|
| `FIREBASE_ANDROID_APP_ID` | Firebase Android app ID, e.g. `1:1234567890:android:abc123` |
| `FIREBASE_SERVICE_ACCOUNT_JSON` | JSON key of a service account with the *Firebase App Distribution Admin* role |
| `ANDROID_KEYSTORE_BASE64` | `base64 -i release.jks` of the upload keystore |
| `ANDROID_KEYSTORE_PASSWORD` | keystore password |
| `ANDROID_KEY_ALIAS` | key alias |
| `ANDROID_KEY_PASSWORD` | key password |

Optional repository **variable** `FIREBASE_TESTER_GROUPS`: comma-separated tester group aliases.

The build reads signing data only from the environment (`ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`). Without them a release build is unsigned. `BUILD_NUMBER` (the workflow run number) becomes `versionCode`.

### TestFlight (iOS)

| Secret | Value |
|---|---|
| `APPLE_TEAM_ID` | 10-character Apple Developer team ID |
| `ASC_KEY_ID` | App Store Connect API key ID |
| `ASC_ISSUER_ID` | App Store Connect issuer ID |
| `ASC_KEY_P8_BASE64` | `base64 -i AuthKey_XXXX.p8` |

Signing is automatic and cloud-managed through the API key (`-allowProvisioningUpdates`), so no certificates or profiles are stored. The key needs the *Admin* role for cloud signing, and the app (bundle ID from `iosApp/Configuration/Config.xcconfig`) must exist in App Store Connect. The workflow run number becomes `CURRENT_PROJECT_VERSION` (build number).
