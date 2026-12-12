# Fidelna Android

Native Android app built with Kotlin, Jetpack Compose, and Material 3.

Fidelna is a calm, offline-first Tigrinya learning app for beginners and heritage
learners. It teaches the modern 32-letter Ge'ez fidel, everyday vocabulary,
reading, writing, listening and pronunciation through short, focused sessions.

## Requirements

- Android Studio with a compatible Android SDK
- JDK 17
- Android SDK Platform 36
- Gradle 8.13 (wrapper included)
- Minimum Android version: Android 7.0 (API 24)

## Open and run

Open the `android` directory in Android Studio, let Gradle sync, and run the
`app` configuration on an emulator or Android device. The debug APK is written to:

```
android/app/build/outputs/apk/debug/app-debug.apk
```

### Command line

```bash
cd android
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The Gradle configuration is tuned for a small machine: 1.2 GB heap, one worker,
and no persistent daemon.

## What is implemented

- Three-page onboarding with name and daily-goal setup
- Home dashboard with daily rhythm, streak, continue-learning card, fidel of the
  day, quick actions, weekly chart and achievement preview
- Learn dashboard with curriculum progress and every skill entry point
- Complete 32-letter fidel grid, search/filter, and seven-order character lessons
- Character recognition drill with two directions (see → sound, sound → see)
- Vocabulary bank across nine categories with search, audio and learned-word state
- Five reading lessons with transliteration, toggleable translations, word
  glosses, per-sentence audio and comprehension checks
- Writing practice with a guided tracing canvas, undo/clear and per-character tracking
- Listening drill built on the platform text-to-speech engine
- Pronunciation studio with normal/slow playback, self-check and session tracking
- Flashcard decks with 3D flip, remembered/review queue and persistent progress
- Six quizzes plus recognition and listening checks, with instant explanations,
  scoring, best-score history and review screens
- Daily challenge with four tasks, XP claim and a two-week streak calendar
- Progress dashboard with XP/levels, weekly bars, skill bars, fidel mastery grid,
  quiz history and recent activity
- Seventeen achievements with progress, unlock dates and XP rewards
- Profile with editable name, level, daily goal and statistics
- Settings for light/dark/system theme, daily goal, automatic audio, haptics,
  reset progress and font licenses
- Persistent local storage via SharedPreferences (progress survives restarts)
- Light and dark themes, custom cream/forest/gold palette, bundled typefaces,
  tablet-friendly max widths and adaptive grids

## Architecture

```
com.lamansami7.fidelna
├── FidelnaApplication.kt      Application-scoped repository + speech controller
├── MainActivity.kt            Edge-to-edge Compose host
├── domain/                    Pure models and progress rules (unit tested)
├── data/
│   ├── FidelContent.kt        Fidel, vocabulary, readings, quizzes, achievements
│   └── FidelRepository.kt     JSON codec + SharedPreferences persistence
├── audio/                     Platform TextToSpeech wrapper
├── navigation/                Routes, app shell, bottom navigation
└── ui/
    ├── theme/                 Color, type, shape and theme tokens
    ├── components/            Reusable cards, charts, quiz kit, typography
    └── screens/               All 18 screens
```

Progress logic (levels, streaks, goal percentages, day keys, scoring) is kept free
of Android types in `domain/ProgressMath.kt` and covered by JVM tests. State is
serialised to JSON and stored locally; the JSON round-trip is also unit tested.

## Learning content

- The app teaches the modern 32-letter Tigrinya fidel. Two historic letters (ሠ and
  ፀ) are noted in the alphabet screen but are not part of the taught set.
- Transliterations use the seven vowel orders (ä, u, i, a, e, ə, o) and are written
  for beginners rather than as a strict linguistic transcription.
- Vocabulary notes gender where a phrase changes with the person addressed.
- Regional pronunciation varies; the app says so where it matters and does not
  claim to replace a human speaker.
- Content lives in one file (`data/FidelContent.kt`) so it can be reviewed and
  expanded without touching the UI.

## Audio

Pronunciation and listening use the device's TextToSpeech engine. Fidelna tries a
Tigrinya voice, then an Amharic voice, then the device default, and tells the
learner which one is in use. A Tigrinya voice is not installed on every Android
device; drills remain usable with a text reveal when audio is unclear. Manual
playback works even when automatic audio is switched off in Settings.

## Fonts and licenses

Bundled under the SIL Open Font License 1.1:

- Noto Sans Ethiopic (Ge'ez text)
- Manrope (interface text)
- Fraunces (display headings)

Full license texts are in `app/src/main/assets/licenses/` and the app's Settings
screen explains them. Illustrations and icons are original or Material icons.

## Testing

- `ContentIntegrityTest` verifies all 32 letters and 224 forms, vocabulary,
  readings, quizzes, daily tasks and achievements.
- `ProgressMathTest` verifies levels, XP, streaks, day keys, week windows and goals.
- `LearningFlowTest` verifies daily challenge rules, achievement counters and
  reading progression.
- `StateCodecTest` verifies a full app-state JSON round trip for persistence.

The project builds with `./gradlew assembleDebug` and all JVM unit tests pass.
The development environment used for this build had no Android emulator or
connected device, so final device-level smoke testing (TTS voice availability and
touch drawing on a physical screen) should be performed on hardware.

## Package

`com.lamansami7.fidelna`
