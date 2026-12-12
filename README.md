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

The Android app is now a complete learning experience: onboarding, a 32-letter fidel course, vocabulary, reading, writing, listening, pronunciation, flashcards, quizzes, daily challenges, progress statistics, achievements, profile and working settings. Progress is saved locally and survives restarts. See [android/README.md](./android/README.md) for architecture, testing, and build details.

## Product direction

- Learn the Fidel (Ge'ez) alphabet
- Build Tigrinya vocabulary
- Practice reading and writing
- Listen to spoken Tigrinya
- Practice pronunciation
- Complete interactive quizzes
- Track learning progress

## Project status

The native Android app is implemented and builds successfully as a debug APK. The original React/Vite website is preserved at the repository root. JVM tests cover learning content, progress rules, achievements, and state persistence; device-level smoke testing should still be done on an Android phone or emulator.

## License

MIT
