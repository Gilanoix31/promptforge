# PromptForge — AI Prompt Maker

[![Release](https://img.shields.io/github/v/release/Gilanoix31/promptforge?label=download%20APK&color=6D5BFF)](https://github.com/Gilanoix31/promptforge/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-E85D75.svg)](LICENSE)
[![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B-0F8F7E.svg)](https://developer.android.com)

A fully offline prompt workshop for Android. Turn a rough idea into a structured,
ready-to-paste prompt at four levels of depth.

**[Download the latest APK](https://github.com/Gilanoix31/promptforge/releases/latest)** · Kotlin + Jetpack Compose · no account, no network permission.

## Four depth levels

| Level | What you fill in | What you get |
| --- | --- | --- |
| **Simple** | Goal, tone, format, length | A short, clean prompt |
| **Intermediate** | + role, context, audience, guardrails | A focused, on-target brief |
| **Advanced** | + examples, reasoning approach, quality bar, language | A nuanced prompt that tells the model how to think and self-check |
| **Complex** | + variables, workflow, edge cases, output contract | A full system + user prompt architecture |

## Features

- **Live builder** — fields change with the selected depth; switching levels keeps your text.
- **Quality score** — 0–98 with actionable tips computed on-device.
- **Preview** — combined / system / user views, word & token estimate, selectable monospace text.
- **Library** — save, favourite, search, filter by depth, delete; persisted in private storage.
- **21 starter templates** across marketing, product, engineering, writing, research and planning.
- **Copy & share** — send a prompt to any AI chat, notes app or teammate.
- **Themes** — system / light / dark, each depth with its own accent palette.
- **No network, no account, no tracking** — prompts are assembled locally from your words.

## Project

```
app/src/main/java/com/antigem/promptforge/
├── MainActivity.kt
├── data/          Templates.kt · PromptStore.kt
├── logic/         PromptGenerator.kt      (generation, scoring, tips)
├── model/         Models.kt               (levels, draft, saved prompt, options)
└── ui/
    ├── App.kt, PromptViewModel.kt
    ├── components/Components.kt
    ├── screens/   Home · Templates · Builder · Preview · Library · Settings
    └── theme/Theme.kt
```

Kotlin + Jetpack Compose (Material 3), AGP 9.5.1, Kotlin 2.4.21, minSdk 24,
target/compile SDK 37. Persistence uses SharedPreferences + `org.json`; no
Room, no DataStore, no network permission.

## Build & install

```bash
cd ~/AndroidProjects/promptforge
adev ./gradlew assembleDebug --console=plain              # debug APK
adev ./gradlew testDebugUnitTest --console=plain         # 7 unit tests
ADEV_ALL_ABIS=1 adev ./gradlew bundleRelease assembleRelease   # Play AAB + signed APK
termux-open app/build/outputs/apk/release/app-release.apk      # Android installer
```

| Artifact | Path |
| --- | --- |
| Debug APK | `app/build/outputs/apk/debug/app-debug.apk` |
| Signed release APK (universal) | `app/build/outputs/apk/release/app-release.apk` |
| Play upload bundle | `app/build/outputs/bundle/release/app-release.aab` |

> Without a connected adb device, install by confirming the Android package
> installer that `termux-open` opens.

## Play Store

The app is ready for the Play Store: signed AAB (validated with
`bundletool`), targetSdk 37, no internet permission, `allowBackup="false"`,
privacy policy, 512×512 store icon, 1024×500 feature graphic and listing copy
in `fastlane/metadata/android/en-US/`.

See **[PLAY_STORE.md](PLAY_STORE.md)** for the upload key, console
declarations (data safety, content rating) and rollout steps, and
**[PRIVACY.md](PRIVACY.md)** for the privacy policy.

Release signing uses `keystore/promptforge-upload.jks`, configured through
`keystore.properties`. Both are git-ignored — **back them up off the phone**;
losing the upload key means a key reset before you can publish updates.

## Tests

`PromptGeneratorTest` covers per-level prompt structure, guardrails, reasoning,
system/user splitting for Complex, scoring expectations, tips for a missing
goal, and every template converting into a usable draft.
