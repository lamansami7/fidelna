# Fidelna Pronunciation & Learning Upgrade — Phase 1 Assessment

Date: 2026-12-12
Branch: `feature/fidelna-2-native-pronunciation-redesign`
Baseline: `main` @ `72e0ffd` (Fidelna 1.0)

## 1. What already works

The v1 native Android app is a real, tested Compose application, not a prototype.

- 37 Kotlin source files, ~11,000 lines, package `com.lamansami7.fidelna`.
- 18 working screens: onboarding, home, learn, alphabet, character lesson,
  recognition, vocabulary, reading list/lesson, writing, listening,
  pronunciation, flashcards, quiz hub/runner, daily challenge, progress,
  achievements, profile and settings.
- SharedPreferences + JSON persistence with restart and day-rollover tests.
- 26 passing JVM tests covering content integrity, progress math, learning flow,
  repository persistence and state serialisation.
- Material 3 design system with light/dark/system themes, cream/forest/gold
  palette, bundled Noto Sans Ethiopic/Manrope/Fraunces fonts and OFL licenses.
- Working navigation (routes reviewed and lint/build verified), streak/XP/daily
  goals, achievements, quizzes, flashcards, drawing canvas, TTS listening and
  self-assessed pronunciation.
- Android Lint completes with 0 errors.
- React/Vite website at the repository root is separate and preserved.

## 2. What needs improvement

- **No native-speaker audio.** The app uses the device TextToSpeech engine,
  which is usually an Amharic/default voice. It is usable as a fallback but is
  not authentic pronunciation and is not labelled clearly enough in every flow.
- **No audio content system.** There is no audio metadata model, speaker
  attribution, dialect field, review status, consent record, versioning,
  playback waveform/progress or download state.
- **No microphone workflow.** Pronunciation is self-assessment only. There is no
  recording, consent, playback comparison, speech transcription or privacy
  deletion flow.
- **No structured five-level curriculum.** Lessons are separate activity types
  rather than a progression with objectives, explanations, examples, practice,
  quiz and review.
- **No conversations, placement assessment, dialect comparison, audio library,
  download centre or dedicated speaking hub.**
- **Smart review is shallow.** Flashcards expose "known/review" but there is no
  due-date scheduling, weak-topic model or mixed review session.
- **TTS status is visible in some screens but synthetic audio is not labelled at
  the point of play everywhere.**
- **No contributor/reviewer workflow** for speaker applications, consent,
  recording review, approval, replacement or attribution.
- **No real API/backend integration.** This is correct from a secrets standpoint,
  but the app needs a secure adapter boundary for optional verified TTS/ASR.
- **No device-level runtime verification** is possible in this environment:
  `adb devices` is empty, no emulator package is installed and hardware testing
  cannot be claimed.

## 3. What needs rebuilding

- Pronunciation coaching: from self-check-only to listen → record → compare →
  optional transcription → honest feedback → retry.
- Audio playback: from ad-hoc TTS calls to one reusable player with
  native/asset/remote/TTS sources, play/pause, replay, slow playback, progress,
  loading/error and offline states.
- Learn navigation: from a flat dashboard to a level-based path plus a dedicated
  Speak tab.
- Review: from known/review flags to a lightweight spaced-repetition queue and
  weak-topic recommendations.
- Content governance: every audio clip and curriculum item must carry review
  state, dialect label and speaker attribution where applicable.

## 4. What must be preserved

- Existing 32-letter fidel data, vocabulary, readings, quizzes and explanations.
- Repository/state-flow architecture and local persistence.
- All 18 existing screens and their navigation entry points.
- Design language, Ethiopic typography and accessibility work.
- Working tests and the debug APK build.
- The React/Vite website.
- No account requirement, no ads and no tracking.

## 5. Required new functionality

1. Native-speaker audio library with metadata and honest "pending review" state.
2. Reusable audio player with TTS fallback clearly labelled synthetic.
3. Pronunciation coach with microphone permission, consent, recording,
   playback, deletion and optional on-device transcription.
4. Contributor studio for speaker profile, dialect, consent and local
   recording submissions (pending review; no fake approval).
5. Five-level curriculum with real lessons, objectives, practice and review.
6. Conversation practice with roles, translations and comprehension checks.
7. Dialect information/comparison screen, defaulting to Eritrean Tigrinya and
   refusing to invent unverified Tigray variants.
8. Placement assessment that recommends a starting level.
9. Audio library/download centre with offline-state clarity.
10. Spaced repetition, due-card review and recommended next steps.
11. Dedicated Speak navigation and a more useful home/learn recommendation.
12. Backend contract and privacy documentation for future verified TTS/ASR.

## 6. Hard constraints discovered

- No native-speaker recordings or approved speakers are available in this
  environment. Therefore this build ships **no claimed native recordings**. The audio
  library infrastructure and contributor/review workflow are real, but entries
  remain `PENDING_NATIVE_REVIEW` and playback falls back to device TTS, labelled
  `SYNTHETIC` at the point of play.
- No API keys or consent to use paid speech services. Vendor integration is
  limited to a documented, secret-free adapter path and a comparison report.
- No emulator/device means microphone, MediaRecorder, SpeechRecognizer, audio
  playback and touch UX must be reported as not hardware-tested.
- Content must not be inflated with unverified lessons. New curriculum is
  deliberately small, uses grammar documented in reliable references, and is
  marked `PENDING_NATIVE_REVIEW`.

## 7. Milestones

- **M1 Foundation:** assessment, speech-tech report, design tokens, feature branch
  (application version intentionally unchanged).
- **M2 Audio:** metadata model, audio repository, player, library, download
  status, synthetic labelling.
- **M3 Voice:** recorder, consent, pronunciation coach, contributor studio.
- **M4 Learning:** curriculum levels/lessons, conversations, placement,
  dialect screen, smart review.
- **M5 Navigation/design:** Speak tab, integrated dashboards, consistent states.
- **M6 QA:** unit tests, lint, APK, documentation, commit, push, PR.

## 8. Acceptance criteria

- No unverified audio is presented as native or dialect-specific.
- Every new button navigates or performs a real local action.
- App remains fully usable offline for bundled content.
- Existing progress and screens continue to work.
- Build, tests and lint pass.
- The PR contains the actual diff and known limitations; it is not merged.
