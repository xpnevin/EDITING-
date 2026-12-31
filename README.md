# EDITING AI — Android

An AI chat assistant for Android, built with Kotlin + Jetpack Compose and
powered by Google's **Gemini** API. Conversations are stored locally, and the
app ships with a built-in **demo mode** so it runs completely offline without
an API key.

## Features

- 💬 Chat with a Gemini model (streaming-free generate/send, full conversation history)
- 🧠 Multiple conversations, saved locally in Room — pick up where you left off
- 🔒 API key stored encrypted with `EncryptedSharedPreferences` (AES-256)
- 🎛️ Settings for API key, model name, and demo mode
- 🌙 Day/Night theming with Material 3
- 🤖 Demo mode: built-in offline responder, no key required

## Getting started

### 1. Open in Android Studio

Open the repository root in **Android Studio** (Hedgehog or newer). It will
sync the Gradle project and download dependencies automatically.

### 2. Build and run

```bash
# CLI (wrapper included)
./gradlew assembleDebug
./gradlew installDebug
```

Or select **Run ▶** from Android Studio on a connected device/emulator.

### 3. Configure the AI

Open **Settings** (gear icon, top-right):

1. **Demo mode** (default on): the app replies with an offline demo responder —
   no setup needed.
2. To get real AI replies: get a free API key from
   [Google AI Studio](https://aistudio.google.com/app/apikey), paste it under
   **Gemini API key**, and turn **Demo mode** off.
3. **Model** defaults to `gemini-2.5-flash` — change it if you prefer another
   Gemini model.

## Project structure

```
app/src/main/java/com/editing/ai/
├── EditingAiApp.kt          # Application + dependency container
├── AppContainer.kt          # Manual DI root
├── data/
│   ├── ChatMessage.kt       # Domain model
│   ├── ChatRepository.kt    # Chat logic (Room + Gemini)
│   ├── SettingsStore.kt     # Encrypted settings
│   ├── db/                  # Room: entities, DAO, database
│   └── gemini/GeminiClient.kt  # Gemini generateContent client
└── ui/
    ├── MainActivity.kt      # Activity + Compose entry
    ├── theme/               # Material 3 theme
    └── chat/                # ChatScreen, ChatViewModel, SettingsDialog
```

## Publishing notes

- `applicationId` is `com.editing.ai`, version `1.0.0`.
- For the Play Store, set `signingConfigs` for a release keystore in
  `app/build.gradle.kts`, then build with `./gradlew assembleRelease`.
- Bump `versionCode`/`versionName` for each release.

## Tech stack

| Area            | Choice                                  |
|-----------------|-----------------------------------------|
| Language        | Kotlin                                  |
| UI              | Jetpack Compose + Material 3            |
| Local storage   | Room + EncryptedSharedPreferences       |
| Networking      | OkHttp + Gson                           |
| AI backend      | Google Gemini `generateContent` API     |

## License

Provided as-is for the EDITING project.
