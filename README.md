# PromptForge — AI Prompt Maker

A fully offline prompt workshop for Android. Turn a rough idea into a structured,
ready-to-paste prompt at four levels of depth.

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
adev ./gradlew assembleDebug --console=plain        # debug APK
adev ./gradlew testDebugUnitTest --console=plain   # 7 unit tests
termux-open app/build/outputs/apk/debug/app-debug.apk   # Android installer
```

APK: `app/build/outputs/apk/debug/app-debug.apk` (~12 MB)

> Without a connected adb device, install by confirming the Android package
> installer that `termux-open` opens.

## Tests

`PromptGeneratorTest` covers per-level prompt structure, guardrails, reasoning,
system/user splitting for Complex, scoring expectations, tips for a missing
goal, and every template converting into a usable draft.
