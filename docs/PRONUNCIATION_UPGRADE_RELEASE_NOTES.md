# Fidelna Pronunciation & Learning Upgrade — Release Notes / PR Summary

Branch: `feature/fidelna-2-native-pronunciation-redesign`
Base: `main`
App version: 1.0.0 (versionCode 1) — unchanged

## What was improved

- Added a dedicated **Speak** tab with an audio library, pronunciation coach,
  conversations, dialect guidance, contributor studio and offline-audio centre.
- Replaced scattered TTS calls with a reusable player that distinguishes verified
  bundled/downloaded native audio from synthetic device TTS.
- Added a 370+ item native-audio catalogue covering fidel, all seven orders,
  words, phrases, sentences and conversation turns, with speaker/dialect/consent/
  review/version metadata.
- Added a microphone workflow with runtime permission, local recording,
  playback, delete and optional on-device transcription.
- Added a contributor studio with speaker profile, dialect, explicit consent
  scopes, separate ML consent and a local pending-review draft queue.
- Added a five-level, 10-lesson curriculum with objectives, explanations,
  examples, practice, checks and review.
- Added five conversation role-plays with translations, comprehension checks,
  written response practice and microphone hand-off.
- Added a placement check, dialect comparison guidance and smart review
  (Leitner due cards, weak quizzes, mixed quiz, recommendations).
- Extended achievements, progress skills, flashcards scheduling, settings and
  profile for the new learning system.
- Preserved and relabelled existing pronunciation/listening/character/vocabulary/
  reading audio as synthetic fallback where applicable.
- Added documentation for the Phase 1 assessment, speech-technology evaluation,
  native-audio content specification, privacy and release notes.

## What was added (new screens)

- Speak hub
- Audio library
- Audio & offline downloads status
- Pronunciation coach
- Contributor studio
- Conversations
- Conversation detail
- Dialect comparison
- Curriculum path
- Curriculum lesson
- Placement assessment
- Smart review

## Existing functionality changed

- Bottom navigation: Practice replaced by Speak; the existing Practice hub
  remains reachable from Learn/Home.
- Home: recommended-next card, structured path card, Speak shortcut.
- Learn: curriculum card, conversation/audio/review/dialect/offline cards,
  Practice hub link.
- Flashcards: due-card deck and spaced-repetition scheduling.
- Profile/Settings: upgrade links, dialect preference, microphone/privacy cleanup;
  app version remains 1.0.0.
- App state/schema: curriculum, conversations, placement, card boxes/due dates,
  downloaded audio and dialect preference, with migration-safe defaults.

## External services and costs

None are called in this build. No API keys are embedded. `docs/SPEECH_TECHNOLOGY.md`
compares Addis AI, Hasab AI, MMS, Google STT, Whisper, Phonetico and Common Voice.
Addis AI is the recommended first backend candidate; Hasab is a fallback; native
recordings remain primary. Any future vendor use requires a secure backend and
explicit privacy review.

## Native audio status (important)

There are **no native-speaker recordings** in this build. No recording was
available in the environment and unverified audio would violate the review rule.
`AudioLibrary.stats().verifiedNative == 0`; all clips are `PENDING_NATIVE_REVIEW`.
Playback uses device TTS and is visibly labelled synthetic. The contributor studio
saves local drafts only; it cannot approve or publish.

## Tests and build

- `./gradlew testDebugUnitTest` — **50 tests, 0 failures** across content,
  curriculum, conversations, audio catalogue, planner, progress, persistence and
  state codec, including three new recorder-file regression tests and three
  placement-aware lesson recommendation tests.
- `./gradlew lintDebug` — **0 errors, 6 warnings** (all dependency-version
  advisories; no functional/security lint errors).
- `./gradlew assembleDebug` — signed debug APK, **versionCode 1 / versionName
  1.0.0**, ~20 MB (version intentionally unchanged).
- APK SHA-256:
  `ae51f12d1188f71293fe58cca6f94d37cd635d975b4f5bf15bba2e5c6a34dc05`
  (rebuild may produce a different archive checksum due to build metadata).
- `aapt2` confirms package `com.lamansami7.fidelna`, launcher
  `com.lamansami7.fidelna.MainActivity`, minSdk 24, targetSdk 36.
- `apksigner verify` confirms the debug signature.

Device testing limitation: the environment has no emulator/device. Microphone,
MediaRecorder, SpeechRecognizer, TTS voice availability, playback and touch UX
must be smoke-tested on hardware.

## Known limitations

- Native audio content pack is not yet populated; TTS is a labelled fallback.
- No review backend or upload path; contributor drafts stay local and pending.
- No live vendor TTS/ASR integration because no credentials/backend were provided.
- ASR, when available, is transcription-only; no phoneme-level pronunciation score.
- Curriculum and conversation scripts are pending qualified native review.
- Remote audio download UI intentionally has no fake content; bundled-asset
  playback and local-file playback paths are implemented.
- No cloud sync or account system.

## Review fixes applied

- Restored the original application identity: **versionName 1.0.0, versionCode 1**.
  No version change is claimed or shipped in this PR.
- **VoiceRecorder saved-draft bug fixed:** a successful stop transfers ownership of
  the take file to the caller and clears the active temp slot. `release()` no longer
  deletes completed/saved audio. Explicit `cancel()` deletes only an active,
  uncommitted temp file. Regression tests cover completed-take retention, explicit
  cancel and lifecycle release.
- **Placement-aware lesson routing fixed:** `LearningPlanner.nextCurriculumLesson`
  now starts at the first incomplete lesson at or above the placement level. A
  Level 3 placement starts at the first Level 3 lesson, while completed lessons and
  earlier progress are preserved. Home, Learn, Curriculum Continue and Smart Review
  all use the same planner. Regression tests cover placements 1–5, completed
  progress and the generated recommendation route.
- Native audio remains truthfully incomplete: no approved Eritrean Tigrinya
  recordings are bundled; synthetic fallback is labelled and no accuracy score is
  invented.

## Review checklist

- [x] Branch created from latest main
- [x] No changes on main
- [x] React/Vite website preserved
- [x] Existing screens preserved
- [x] Unit tests added for new content/state
- [x] No secrets/API keys
- [ ] Device smoke test (unavailable in environment)
- [ ] PR created (not merged)
