# JARVIS-AI Android Starter

Hindi-first Android voice assistant starter built with Kotlin and Jetpack Compose.

## Included in this starter
- Dark JARVIS-style interface
- Hindi speech recognition using Android's speech-recognition service
- Hindi text-to-speech when Hindi voice data is installed
- Basic commands: web search, open YouTube, open browser, tell time
- Microphone permission requested only when the voice button is tapped

## Important limitations
- This is a starter app, not a finished autonomous assistant.
- General ChatGPT-like answers require a secure AI backend; no API key is included.
- Always-on wake word is not implemented.
- Arbitrary phone control, messages, calls, and sensitive actions require separate Android APIs, permissions, and user confirmation.
- Speech recognition and Hindi voice availability depend on services installed on the device.

## Build
Open this project in Android Studio with JDK 17 and Android SDK 35, sync Gradle, then Build > Build APK(s).
