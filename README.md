# Fidelna

**Your journey to Tigrinya starts here.**

Fidelna is a Tigrinya learning app focused on helping beginners and heritage learners read, write, understand, and speak Tigrinya.

## Android app

The native Android project is in the [android](./android) directory and uses:

- Kotlin
- Jetpack Compose
- Material 3
- Android Gradle Plugin

### Open the Android project

1. Install Android Studio on a supported Windows, macOS, or Linux computer.
2. In Android Studio, choose **Open** and select this repository's `android` folder.
3. Allow Gradle to sync and install the Android SDK platforms requested by the project.
4. Run the `app` configuration on an Android emulator or connected Android device.

Fidelna 2.0 is a complete learning experience: onboarding, a 32-letter fidel
course, a five-level structured path, vocabulary, reading, writing, listening,
conversations, an honest pronunciation coach, flashcards, quizzes, daily
challenges, smart review, progress statistics, achievements, profile and working
settings. A dedicated Speak tab adds an audio library, dialect guidance,
contributor studio and offline-audio centre.

Native audio is the primary pronunciation source by design. This build contains
no approved native-speaker recordings, so every audio fallback is explicitly
labelled synthetic, never native or dialect-specific. Progress is saved locally
and survives restarts. See [android/README.md](./android/README.md) and the
[docs](./docs) folder for architecture, speech-technology evaluation, audio
review policy, privacy and testing details.

## Product direction

- Learn the Fidel (Ge'ez) alphabet
- Build Tigrinya vocabulary
- Practice reading and writing
- Listen to spoken Tigrinya
- Practice pronunciation
- Complete interactive quizzes
- Track learning progress

## Project status

The v2.0 native Android app is implemented on
`feature/fidelna-2-native-pronunciation-redesign`. The original React/Vite
website remains preserved at the repository root. JVM tests cover learning
content, curriculum, conversations, audio-catalogue integrity, spaced
repetition, progress rules, achievements and persistence. Lint and the debug APK
build are run separately. Device-level microphone/TTS/audio smoke testing still
requires hardware or an emulator.

## License

MIT
