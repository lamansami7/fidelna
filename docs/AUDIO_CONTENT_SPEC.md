# Fidelna Audio Content & Native-Speaker Review Specification

## Publishing rule

A clip may be labelled **native**, **Eritrean**, or **Tigray** only when all of the
following are true:

1. The speaker has given explicit, signed/timestamped consent for recording,
   storage, in-app distribution and offline download.
2. The speaker has identified their dialect/region (or chosen "unspecified").
3. A second qualified reviewer has listened to the clip and approved its script
   match and pronunciation.
4. The reviewer has recorded review status, date and version.
5. Attribution display name or anonymous label is recorded.

Clips that fail any condition stay `PENDING_NATIVE_REVIEW` and are not published
as native teaching audio.

## Clip metadata schema

```json
{
  "id": "fidel_ha_01",
  "text": "ሀ",
  "transliteration": "hä",
  "english": "first order of the h family",
  "category": "FIDEL",
  "dialect": "ERITREAN",
  "speaker": {
    "id": "spk_er_001",
    "displayName": "Anonymous Eritrean speaker 01",
    "anonymous": true,
    "region": "Maekel, Eritrea",
    "consentVersion": "2026-12-01",
    "consentScopes": ["recording", "storage", "distribution", "offline_download"],
    "machineLearningConsent": false
  },
  "review": {
    "status": "APPROVED",
    "reviewerId": "rev_001",
    "reviewedAt": "2026-12-10T10:00:00Z",
    "notes": "Script and gemination checked."
  },
  "version": 2,
  "supersedes": "fidel_ha_01_v1",
  "assetPath": "audio/fidel/fidel_ha_01_v2.m4a",
  "remoteUrl": null,
  "durationMs": 1200,
  "sampleRate": 48000,
  "channels": 1,
  "checksumSha256": "…",
  "license": "Fidelna native recording agreement v1"
}
```

## Directory layout

```
assets/audio/
  fidel/
  orders/
  words/
  phrases/
  sentences/
  conversations/
  readings/
  numbers/
  contributors/       # local drafts only, never published from the APK
```

File naming: `<category>_<slug>_v<version>.m4a`, mono, 48 kHz, AAC-LC 96–128 kbps
or Opus. Peak below -3 dBFS, loudness around -16 LUFS, no clipping, no music.

## Contributor workflow

1. **Apply:** display name/pseudonym, dialect (Eritrean / Tigray / unspecified),
   region (optional), languages, consent scopes, machine-learning consent
   (separate opt-in), contact (optional).
2. **Record:** script shown, 2 takes maximum per item, preview and local delete.
3. **Submit:** local queue with pending status, checksum, consent snapshot,
   timestamp and app version. No automatic publishing.
4. **Review:** a qualified reviewer checks script match, pronunciation, dialect
   claim, background noise, levels and consent completeness. Reject with reason
   or approve with a version.
5. **Publish:** approved clip enters a signed content pack, gets a version and
   optional remote URL. Superseded clips are archived, not overwritten.
6. **Takedown:** speaker can revoke future distribution subject to the signed
   agreement; the content pack removes the clip and records an audit event.

## Backend API contract (not yet deployed)

All endpoints require TLS and an anonymous learner token or optional account.

```
POST /v1/speakers/apply
  body: profile + consent snapshot
  -> { speakerId, status: PENDING_REVIEW }

POST /v1/recordings
  multipart: audio + metadata JSON
  -> { recordingId, status: PENDING_REVIEW, checksum }

GET  /v1/recordings/{id}
  -> metadata + review status

POST /v1/review/{recordingId}/approve   (reviewer role)
POST /v1/review/{recordingId}/reject    (reviewer role)

GET  /v1/audio/manifest?since=version
  -> signed clip manifest + download URLs + checksums

POST /v1/speech/transcribe
  body: short audio + language=ti
  -> { transcript, confidence, provider, warning }
  NOTE: transcription only; no pronunciation score.

POST /v1/speech/synthesize
  body: text, voiceId, speed
  -> audio stream + { synthetic: true, provider, dialect: null }

DELETE /v1/recordings/{id}
  -> { deleted: true }
```

Vendor keys stay on the server. The Android client receives only short-lived
learner tokens. No API key, vendor secret or personal contact list is embedded.

## QA checklist per clip

- [ ] Script exactly matches the displayed Fidel text (including vowel order).
- [ ] Speaker dialect label verified or explicitly set to unspecified.
- [ ] No background speech, clipping, hum or long silence.
- [ ] Slow/normal rendering does not change pitch unnaturally.
- [ ] Consent covers offline download.
- [ ] Reviewer approval recorded.
- [ ] Version and checksum recorded.
- [ ] Attribution matches speaker preference.

## Current build status

The Android app ships the schema, library UI, player, contributor studio and
review states, but **no native-speaker clips were available or ethically
sourceable in this environment**. Library entries are therefore marked
`PENDING_NATIVE_REVIEW`; playback uses the device's synthetic voice, clearly
labelled. This is deliberate and must not be changed by adding unverified audio.
