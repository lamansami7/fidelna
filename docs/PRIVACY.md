# Fidelna Privacy Notes (v2.0.0)

Fidelna is offline-first and does not require an account, advertising ID, analytics
SDK or cloud sync for core learning.

## Microphone

- `RECORD_AUDIO` is declared but requested only when the learner taps **Record**.
- Before the first recording, the app explains that audio is stored locally in
  app-private storage, is not uploaded by default and can be deleted in the app.
- The learner can listen back, re-record and delete a take.
- If the learner explicitly uses on-device speech recognition, Android's
  recognizer may process audio according to the device's speech provider. The app
  labels this as device transcription and never presents it as a pronunciation
  score.
- No recording is used for AI training. A separate, explicit consent screen is
  required before a future contributor clip can be used for model training.

## Audio and text-to-speech

- Verified native recordings, when added, play from bundled assets or downloaded
  files. Bundled content works offline.
- Device TextToSpeech is a local fallback. It may be synthetic and may not have a
  Tigrinya voice. The UI labels this clearly.
- No vendor speech API is called in this build because no credentials/backend are
  configured. The documented backend contract keeps vendor keys off the device.

## Local data

- Progress, preferences, local recordings and contributor drafts are stored in
  app-private storage.
- Reset learning progress is available in Settings.
- Local recordings can be deleted from the pronunciation studio or contributor
  studio.
- Uninstalling the app removes app-private data.

## Network

The v2.0.0 build does not require internet for bundled lessons. If a future
content pack or speech backend is enabled, it must use HTTPS, disclose the
provider, provide a retention policy and offer deletion.
