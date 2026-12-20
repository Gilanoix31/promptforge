# PromptForge — AI Prompt Maker

[![Release](https://img.shields.io/github/v/release/Gilanoix31/promptforge?label=download%20APK&color=6D5BFF)](https://github.com/Gilanoix31/promptforge/releases/latest)
[![License: MIT](https://img.shields.io/badge/license-MIT-E85D75.svg)](LICENSE)
[![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B-0F8F7E.svg)](https://developer.android.com)

A fully offline prompt workshop for Android. Turn a rough idea — typed or spoken — into a structured,
ready-to-paste prompt at four levels of depth, for the model you pick.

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
- **Library** — save, favourite, search, filter by depth, duplicate, delete; persisted in private storage.
- **26 starter templates** across marketing, product, engineering, writing, research, planning and visual work.
- **Copy & share** — send a prompt to any AI chat, notes app or teammate.
- **Themes** — system / light / dark, each depth with its own accent palette.
- **Target-aware prompts** — pick from 38 model targets across chat, code, image and video (ChatGPT, Claude, Gemini, Grok, Llama, Mistral, DeepSeek, Perplexity, Cohere, Qwen, Meta AI, Microsoft Copilot, Pi, Poe, GitHub Copilot, Cursor, Claude Code, Gemini Code Assist, Codex, Replit, Windsurf, Amazon Q, Devin, Midjourney, DALL-E, Stable Diffusion, Flux, Ideogram, Leonardo, Adobe Firefly, Imagen, Recraft, Sora, Veo, Runway, Pika, Kling, Luma Dream Machine, MiniMax Hailuo) and the prompt is formatted for it (e.g. Midjourney `--ar`/`--style raw`, Stable Diffusion negative prompt, Perplexity source-grounded research, code specs/acceptance criteria, video shot/camera/motion plans).
- **Voice input** — tap the mic on the Studio or Builder goal field and say the task; it fills the same field.
- **No network, no account, no tracking** — prompts are assembled locally from your words.

## Project

```
app/src/main/java/com/antigem/promptforge/
├── MainActivity.kt
├── data/          Templates.kt · PromptStore.kt
├── logic/         PromptEngine.kt         (generation, target formatting, scoring, tips)
├── model/         Models.kt               (levels, draft, saved prompt, options)
└── ui/
    ├── App.kt, PromptViewModel.kt
    ├── components/Components.kt
    ├── screens/   Studio · Templates · Builder · Preview · Library · Settings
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

`PromptEngineTest` (11 tests) covers per-level prompt structure, target-specific
formatting (Midjourney parameters, Sora shot plans, Copilot acceptance
criteria), techniques, scoring expectations, tips for a missing goal, and
every template converting into a usable draft.
