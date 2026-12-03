# Rout — v1.0.0

A PocketPal-style private AI chat app, built from scratch in Kotlin +
Jetpack Compose. **Powered by Gyan.**

- Package: `com.gyan.rout`
- Version: **1.0.0 (versionCode 1)**
- minSdk **26**, targetSdk **34**, compileSdk 34
- AGP **8.5.2**, Kotlin **2.0.21**, Gradle **8.7**

## What it is

Rout is an AI chat app in the style of PocketPal AI: pick a model, pick a
persona ("Pal"), and chat. Chat history is saved on the device, no account
needed.

**Real chat, no fake replies.** Messages go to the free Pollinations text
API (`GET https://text.pollinations.ai/{prompt}?model=openai`, no API key
needed — verified working 2026-12-03). If the request fails (no internet,
rate limit, server error), the app shows an honest error message in the
chat instead of inventing an answer.

**Honest note about the R-Series names:** R1 Pro, R2.5 Complex, R11
Flagship, R3 Pro, R5 Complex and R12 Flagship are Rout model identities,
not trained models. Each one is a distinct system prompt + personality
served through the demo provider above. The app never claims a model is
trained or running on-device.

## Features (v1.0.0)

- **Chat** — real AI replies, typing indicator, copy + regenerate on the
  latest reply, auto-generated chat titles from the first message.
- **6 R-Series models**, each with its own system prompt/personality:
  R1 Pro (fast, general), R2.5 Complex (detailed), R11 Flagship (deep
  reasoning), R3 Pro (creative), R5 Complex (analytical), R12 Flagship
  (expert, precise). Model picker as a glass pill at the top of every chat.
- **Pals (personas)** — Rout Assistant, Hinglish Dost (replies in Roman
  Hinglish), Script Writer, Study Teacher, Idea Machine — plus custom Pals
  you create yourself (name + personality prompt), saved on the device.
- **Chat list + local history** — chats saved as JSON in the app's private
  files dir; delete one chat or clear them all from Settings.
- **Settings** — your name (Rout greets you with it), default model,
  clear all chats, About.
- **iOS liquid glass UI** — dark aurora gradient background (violet /
  cyan / pink drifting blobs), frosted translucent glass cards and chat
  bubbles, glass pill model selector, floating glass bottom tab bar
  (Chats, Models, Pals, Settings), smooth animations and transitions.
  Matches the approved concept design (dark aurora, "Rout R1" pill).

## How to build the APK (GitHub Actions — no local build needed)

The local Gradle build is blocked in this sandbox (Gradle's daemon cannot
talk over loopback TCP), so the APK is built on GitHub's servers:

1. Create a **private** repo on GitHub (you already have an account).
2. Upload this whole `source-native` folder to the repo (all files,
   including the hidden `.github` folder).
3. In the repo: **Actions → "Build Rout APK" → Run workflow**.
4. When it finishes, download the artifact **Rout-v1.0.0-apk** —
   it contains `app-debug.apk`.
5. Send the APK to your phone and install it (allow "Install unknown
   apps" for the browser/files app once, if Android asks).

The workflow installs JDK 17 + Android SDK 34 and runs
`./gradlew assembleDebug`. No secrets or API keys are needed anywhere.

## Project layout

```
source-native/
├── settings.gradle.kts / build.gradle.kts / gradle.properties
├── gradle/wrapper/            Gradle 8.7 wrapper
├── .github/workflows/build-apk.yml
└── app/
    ├── build.gradle.kts       com.gyan.rout, minSdk 26, targetSdk 34
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/values/        strings, colors, Theme.Rout
        ├── res/drawable/      launcher icon (sparkle mark)
        └── java/com/gyan/rout/
            ├── MainActivity.kt        tabs + floating glass tab bar
            ├── data/
            │   ├── Models.kt          6 R-Series models, 5 Pals, chat types
            │   ├── PollinationsApi.kt free text API client (no key)
            │   ├── ChatStore.kt       JSON chat + custom-Pal storage
            │   └── SettingsStore.kt   DataStore: name, default model, Pal
            └── ui/
                ├── RoutViewModel.kt   state, send/regenerate, persistence
                ├── theme/Theme.kt     liquid-glass palette
                ├── components/Glass.kt aurora bg, glass cards, typing dots
                └── screens/           Chats, Chat, Models, Pals, Settings
```

## Privacy

Chats and custom Pals are stored only on the device. The only network
traffic is the chat request itself, sent to the Pollinations text API
when you send a message. No account, no analytics, no ads.

## Not yet in v1.0.0

- Voice input / voice replies (PocketPal has on-device Whisper + TTS).
- On-device (offline) models — that needs GGUF + llama.cpp and a phone
  with 6 GB+ RAM; v1.0.0 chats through the free demo provider instead.
- Image input / vision models, model download manager, local API server.
