# Play Store release guide

Everything needed to publish PromptForge on Google Play is in this folder.
The build is a signed Android App Bundle (AAB); Play generates per-device APKs
from it.

## Ready-made artifacts

| Artifact | Path |
| --- | --- |
| Play upload bundle | `app/build/outputs/bundle/release/app-release.aab` |
| Universal release APK (sideload) | `app/build/outputs/apk/release/app-release.apk` |
| 512×512 store icon | `fastlane/metadata/android/en-US/images/icon.png` |
| 1024×500 feature graphic | `fastlane/metadata/android/en-US/images/featureGraphic.png` |
| Listing copy | `fastlane/metadata/android/en-US/*.txt` |
| Release notes | `fastlane/metadata/android/en-US/changelogs/1.txt` |

Build them with:

```bash
ADEV_ALL_ABIS=1 adev ./gradlew bundleRelease assembleRelease --console=plain
```

`ADEV_ALL_ABIS=1` is required on this phone so the bundle contains 32-bit and
64-bit native libraries (arm64-v8a, armeabi-v7a, x86, x86_64). Without it the
AntiGem Gradle init script packages arm64-v8a only.

## Signing

- Upload key: `keystore/promptforge-upload.jks`, alias `promptforge`, RSA 4096.
- Passwords and the store path: `keystore.properties` (both are git-ignored).
- Certificate SHA-256: `8F:39:B1:0C:63:CC:6F:E3:29:AC:4E:00:16:5C:5F:F6:B3:65:AD:29:98:61:50:CB:57:6D:10:D1:AD:11:F8:A` (raw:
  `8f39b10c63cc6fe329ac4e00165c5ff6b365ad29986150cb5766d10d1ad11f8a`).

> **Back up `keystore/promptforge-upload.jks` and `keystore.properties` now.**
> Without this key you cannot upload updates to the same Play listing unless
> you request an upload-key reset from Google. Store a copy off the phone
> (password manager, encrypted archive, hardware backup) and never commit it.

If the key is ever lost, Play Console → App integrity offers an upload-key
reset (the app signing key held by Google is not affected).

The first upload can also be opted into **Play App Signing** (recommended and
the default): Google holds the app signing key, this keystore remains the
upload key.

## 1. Create the app in Play Console

1. <https://play.google.com/console> → **Create app**.
2. App name: **PromptForge** (listing title: "PromptForge: Prompt Maker").
3. Default language: **English (United States)**.
4. App or game: **App** · Free or paid: **Free**.
5. Accept the developer program policies and US export declaration.

## 2. Upload the bundle

**Testing → Internal testing → Create new release**:
- Upload `app-release.aab`.
- Release name: `1.0.0 (1)`.
- Release notes: paste `fastlane/metadata/android/en-US/changelogs/1.txt`.
- Add yourself as a tester, roll out, install from the opt-in link and smoke-test
  the exact bundle (this is the only runtime check a bundle needs).

The first upload also asks whether to use Play App Signing. Keep the default.

## 3. Store listing

Use the copy in `fastlane/metadata/android/en-US/`:

- **App name:** `PromptForge: Prompt Maker` (25/30)
- **Short description:** `Write sharper AI prompts in four depths — offline, private, ready to paste.`
- **Full description:** `full_description.txt`

Graphics:
- **App icon:** `images/icon.png` (512×512, 32-bit PNG).
- **Feature graphic:** `images/featureGraphic.png` (1024×500 PNG, no transparency).
- **Phone screenshots:** **you must add 2–8.** The app cannot be captured from
  this build environment, so install the release APK and take them on the phone:
  Home, Builder (Complex level), Preview with the quality card, Library. Use
  JPEG/PNG, 16:9–9:16, min 1080 px on the long edge, no device frames required.

## 4. App content declarations

| Section | Answer |
| --- | --- |
| **Privacy policy** | `https://github.com/Gilanoix31/promptforge/blob/main/PRIVACY.md` (or host `PRIVACY.md` on any public URL) |
| **Data safety** | No data collected, no data shared. Data is processed only on-device and is not transmitted. No account creation. |
| **Ads** | No ads. |
| **Content rating** | Utility / productivity. No user-generated content sharing, no violence, no gambling, no mature content. |
| **Target audience** | 13+ (general productivity tool). |
| **News app** | No. |
| **COVID-19 apps** | No. |
| **Data deletion** | Not applicable — no accounts. Users delete data in-app or by uninstalling. |
| **Government app** | No. |
| **Financial features** | None. |
| **Health** | No. |
| **Photo/video permissions** | None requested. |

The app requests **no runtime permissions** and declares **no `INTERNET`
permission**; the only entry in the manifest is the AndroidX-injected
`DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (not a user-facing permission).

## 5. Rollout

1. Internal testing → verify.
2. Closed testing (optional, 12 testers for 14 days if you want the
   "tested by real users" path for new personal developer accounts).
3. Production → choose countries → roll out.

> New personal Play developer accounts must run a closed test with at least
> 12 testers for 14 continuous days before production access. Plan for it.

## 6. Publishing updates

1. Bump `versionCode` (and `versionName` if the user-facing version changes) in
   `app/build.gradle.kts`.
2. Add `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`.
3. Build: `ADEV_ALL_ABIS=1 adev ./gradlew bundleRelease assembleRelease`.
4. Upload the new `app-release.aab` to a new release in Play Console.
5. Tag and publish the GitHub release with the APK + AAB.

```bash
git tag -a v1.0.1 -m "PromptForge 1.0.1"
git push origin v1.0.1
gh release create v1.0.1 \
  app/build/outputs/apk/release/app-release.apk \
  app/build/outputs/bundle/release/app-release.aab \
  --title "PromptForge 1.0.1" --notes-file RELEASE_NOTES.md
```

## Pre-flight checklist

- [x] Signed AAB builds and validates with `bundletool validate`
- [x] Signed universal APK builds (all four ABIs)
- [x] `versionCode 1`, `versionName 1.0.0`
- [x] targetSdk 37 (above the current Play requirement)
- [x] No internet permission, no analytics SDKs, no ads
- [x] `allowBackup="false"` (data stays on device, excluded from cloud backup)
- [x] Adaptive launcher icon + monochrome-safe legacy icon
- [x] Privacy policy written (`PRIVACY.md`)
- [x] Store icon, feature graphic, listing copy, changelog
- [x] `lintVitalRelease` clean
- [ ] 2–8 phone screenshots (take from the installed release build)
- [ ] Play Console app created, data safety + content rating completed
- [ ] Upload key backed up off the phone
