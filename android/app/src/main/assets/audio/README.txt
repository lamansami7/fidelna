Fidelna native-speaker audio directory
======================================

No unverified native recordings are bundled in this build.

Approved clips will live here using this layout:

  fidel/          one clip per base letter
  orders/         all seven vowel orders per letter
  words/          vocabulary
  phrases/        greetings and useful phrases
  sentences/      reading sentences
  conversations/  dialogue turns
  readings/       full reading passages
  numbers/        numbers, dates, greetings

Each clip must have:
  - explicit speaker consent (recording, storage, distribution, offline)
  - verified or explicitly unspecified dialect
  - a second qualified reviewer's approval
  - version, checksum, duration and attribution metadata
  - mono speech, clean levels and no clipping

The Android client only labels a clip "native" when its metadata says APPROVED
and the speaker consent covers distribution. Otherwise playback uses the device
TTS fallback and is labelled synthetic.

See docs/AUDIO_CONTENT_SPEC.md for the full schema and review workflow.
