# Vikunja Voice

Android app: **speak a task out loud — it appears in [Vikunja](https://vikunja.io)**.

English · [Русский](README.ru.md)

| Voice | Tasks |
|:---:|:---:|
| ![Voice](docs/screens/voice_screen.png) | ![Tasks](docs/screens/tasks_screen.png) |

## How it works

1. On first launch — a connection screen: your Vikunja server URL and API token.
2. The app fetches the project list (`GET /api/v1/projects`) and you pick one.
3. The **Voice** screen: hold the button, speak, release — the text is recognised and
   sent as a task to the selected project (`PUT /api/v1/projects/{id}/tasks`).
4. The **Tasks** screen: your project tasks. Tap a row to toggle done, **✎** to edit the title
   or due date, **×** to delete (with confirmation). Tap the project chip to switch projects.
5. **Settings** (gear icon): server URL, API token, show-completed toggle, reminder lead time.

Speech recognition uses the built-in Android `SpeechRecognizer` (`ru-RU`); the app is entirely
local except the STT step and the Vikunja API itself.

## Features

- **Voice capture**: hold-to-talk with haptic feedback, live rings, waveform and a mascot whose
  mouth follows your voice.
- **Undo**: a just-created task can be cancelled for a few seconds.
- **Local Russian date parser**: "tomorrow at 10", "day after tomorrow", "in 3 days",
  "on Friday", "20 November", "in the morning / afternoon / evening", "in an hour and a half".
- **Voice commands** over existing tasks: "выполни …" (complete), "удали …" (delete),
  "перенеси … на завтра в 10" (reschedule), "что на сегодня" (list today's tasks).
- **Tasks**: list, done toggle, editing (title and due date), delete, filters
  (All / Overdue / Today), completed hidden by default.
- **Reminders**: a WorkManager job checks due dates and posts notifications with
  **Done** and **Snooze** actions; lead time is configurable in settings.
- **Offline queue**: tasks created without a network connection are queued and sent later.
- **Share target**: share text from any app → Vikunja task with parsed due date.
- **Launcher shortcut** "New task" and **widgets**: 1×1 quick record and 2×2 upcoming tasks.
- **Project cache**: projects are cached and refreshed in the background.

## Download

Signed APKs are on the [Releases](https://github.com/glukogenerator-hue/vikunja-voice/releases) page.

The release is signed with a separate key (`keystore.properties`, not committed), so it cannot
be installed over a debug build — uninstall the debug version first (server settings reset).

## Releases

Pushing a `v*` tag runs GitHub Actions: unit tests, signed release build and release publishing.

```bash
git tag v0.14
git push origin v0.14
```

Signing secrets: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`
(see `.github/workflows/release.yml`).

## Build

Requires JDK 17 and the Android SDK (platform 34, build-tools 34.0.0). Android Studio is optional:

```bash
export JAVA_HOME=/path/to/jdk-17
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Stack

Kotlin · Jetpack Compose (Material 3) · OkHttp · coroutines · WorkManager · SharedPreferences.
minSdk 26, targetSdk 34.

## Vikunja API notes

- Creating a task uses **PUT**; `POST` returns 405.
- Task updates reset fields that are not sent, so the app always sends both title and due date.
- The project list includes virtual entries with negative ids (Favorites, Priority) — filtered out.
- The token is created in Vikunja: Settings → API Tokens (scopes: Projects read, Tasks create).

Quick API check from the console:

```bash
VIKUNJA_URL=https://vikunja.example.com VIKUNJA_TOKEN=tk_... python tools/check_api.py
```

## Design

Palette and philosophy — [design/DESIGN.md](design/DESIGN.md); mascot states — `design/face_states.png`.

## License

[MIT](LICENSE)
