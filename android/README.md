# Fidelna Android

Native Kotlin / Jetpack Compose / Material 3 Tigrinya learning app.

**Your journey to Tigrinya starts here.**

The primary learning direction is **Eritrean Tigrinya**. Tigray Tigrinya is
included only when content or audio has an identified speaker and completed
review. No synthetic voice is labelled native or assigned a dialect.

## Requirements

- Android Studio with a compatible SDK
- JDK 17
- Android SDK 36
- Gradle 8.13 wrapper
- Android 7.0 (API 24) or newer

## Build and test

```bash
cd android
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew lintDebug
```

Debug APK:

```
android/app/build/outputs/apk/debug/app-debug.apk
```

Gradle is intentionally small-machine friendly: 1.2 GB heap, one worker, no
persistent daemon.

## Native-audio and learning upgrade

- **Dedicated Speak tab**: pronunciation coach, audio library, conversations,
  dialect guidance, contributor studio and offline-audio centre.
- **Native-audio catalogue**: 370+ entries covering fidel, all seven orders,
  words, phrases, sentences and conversation turns, with speaker, dialect,
  consent, review status, version and offline metadata.
- **Honest audio labels**: every item is pending native review in this build.
  Playback uses device TTS and is labelled synthetic. No native clip is faked.
- **Reusable audio player**: bundled/asset and downloaded-file playback,
  play/pause, replay, slow playback with preserved pitch, progress, loading and
  error states. TTS fallback is separated and labelled.
- **Pronunciation coach**: microphone permission on demand, consent explanation,
  local recording, A/B playback, delete, optional device transcription with
  confidence caveat, manual listen-repeat path and no fabricated accuracy score.
- **Contributor studio**: speaker profile, pseudonym/anonymous attribution,
  dialect, consent scopes, separate ML consent, local recording, draft queue,
  deletion and pending-review state. Nothing is uploaded or self-approved.
- **Five-level curriculum**: 10 conservative lessons with objectives, explanation,
  examples, practice, knowledge checks and review, marked for native review.
- **Conversation practice**: five everyday dialogues with roles, translations,
  synthetic-labelled audio, comprehension checks, written replies and a
  microphone hand-off to the coach.
- **Dialect transparency**: Eritrean default, Tigray-only-with-verification,
  sourced general statements and no invented word-by-word dialect table.
- **Placement check**: 12 questions with a recommended starting level saved
  locally; no XP or fake certification.
- **Smart review**: Leitner-style due cards (1/3/7/14/30-day intervals), due-card
  deck, weak-quiz detection, mixed review quiz and recommendations.
- **Achievements extended**: curriculum, conversations, placement and voice
  milestones in addition to the v1 set.
- **Settings/Profile updates**: dialect preference, audio/offline links,
  recording privacy and cleanup, contributor studio; app version remains 1.0.0.
- Existing v1 learning screens remain: fidel, character lessons, recognition,
  vocabulary, reading, writing, listening, flashcards, quizzes, daily challenge,
  progress, achievements, profile and settings.
- Light/dark/system themes, Ethiopic typography, adaptive layouts and the cream/
  forest/gold design language are preserved and extended.

## Native voices: current truth

This environment contained **no approved native-speaker recordings, speakers, or
speech API credentials**. The code therefore does **not** claim any native audio.

- `AudioLibrary` starts with `verifiedNative = 0`.
- All entries are `PENDING_NATIVE_REVIEW`.
- Playback falls back to device TTS with a visible **synthetic** label.
- The contributor studio can capture local drafts, but there is no review
  backend configured and no publishing path in the app.
- See `docs/AUDIO_CONTENT_SPEC.md` for the metadata schema, consent and review
  workflow, and `docs/SPEECH_TECHNOLOGY.md` for the vendor evaluation.

When verified recordings are available, put them under
`app/src/main/assets/audio/` with metadata marked `APPROVED`; the player and
library already support bundled playback and offline use.

## Speech technology decision

- **Primary:** verified native recordings.
- **Optional TTS:** Addis AI (first candidate), Hasab AI (fallback). Both require
  a secure backend; no keys ship in the APK.
- **Transcription-based practice:** Addis Scribe first candidate; Hasab beta
  fallback. ASR is not treated as phoneme-level pronunciation evaluation.
- **On-device:** Android TTS and SpeechRecognizer as honest fallbacks.
- **Not suitable:** Google Cloud STT and Whisper do not list Tigrinya.
- **Research/eval:** Meta MMS (CC-BY-NC 4.0), Phonetico (CC-BY-4.0), Common Voice
  Tigrinya (very small). Details in `docs/SPEECH_TECHNOLOGY.md`.

## Privacy

- `RECORD_AUDIO` is requested only when the learner taps record.
- Audio stays in app-private storage; nothing uploads automatically.
- Recordings are deletable; previews can be cleared in Settings.
- Contributor ML consent is separate and off by default.
- No account, ads, tracking SDK or network requirement for bundled learning.
- No API keys or vendor secrets in the client.
- Full notes: `docs/PRIVACY.md`.

## Architecture

```
com.lamansami7.fidelna
├── FidelnaApplication.kt        repository, TTS and shared audio player
├── MainActivity.kt              edge-to-edge Compose host + locals
├── domain/                      models, pure progress/review/placement rules
├── data/
│   ├── FidelContent.kt          fidel, vocabulary, readings, quizzes, achievements
│   ├── CurriculumContent.kt     5-level lesson path
│   ├── ConversationContent.kt   role-play dialogues
│   ├── AudioLibrary.kt          native-audio catalogue and review metadata
│   ├── AudioContributionStore.kt local speaker/consent/draft workflow
│   ├── PlacementContent.kt      placement questions and mapping
│   ├── LearningPlanner.kt       due cards, weak topics, recommendations, review quiz
│   └── FidelRepository.kt       JSON state, persistence and learning events
├── audio/
│   ├── SpeechController.kt      device TTS + status + utterance callbacks
│   ├── AudioPlayerController.kt shared native/TTS player
│   ├── VoiceRecorder.kt         local MediaRecorder takes
│   └── SpeechRecognizerService.kt optional on-device transcription
├── navigation/                  routes, bottom bar, app shell
└── ui/
    ├── theme/                   palette, type, shape tokens
    ├── components/              cards, charts, quiz kit, audio UI
    └── screens/                 v1 screens + Speak/audio/curriculum/conversation/dialect/
                                 placement/review/contributor screens
```

Progress, review boxes, placement, curriculum, conversations and downloaded-audio
flags are serialised into local SharedPreferences JSON. JVM tests cover content
integrity, scheduling, planner output, repository restart/day rollover and full
state round-trip.

## Testing

Current automated coverage (JVM):

- content integrity: fidel, vocabulary, readings, quizzes, achievements
- progress math: levels, XP, streaks, day keys, goals, review intervals, placement
- learning flow: daily challenge, achievements, reading progression
- repository: restart persistence, day rollover, malformed-data fallback
- state codec: full JSON round-trip with new upgrade fields
- curriculum: levels, objectives, examples, answerable checks
- conversations: roles, translations, practice options, no approved-audio claims
- audio catalogue: coverage, unique IDs, zero fake native clips, consent guard
- planner: due cards, weak topics, review quiz, placement mapping

The environment had **no emulator or Android device**. Build, JVM tests and lint
are verified; microphone, MediaRecorder, SpeechRecognizer, TTS voice availability,
audio playback and touch UX require a hardware smoke test. This limitation is
reported rather than hidden.

## Package

`com.lamansami7.fidelna`
Version 1.0.0 (versionCode 1)
