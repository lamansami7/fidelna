# Fidelna 2.0 — Speech Technology Evaluation

Research date: 2026-12-12. This is a product/engineering decision record, not a
benchmark of live credentials. No API keys were available, so published vendor
documentation and open model cards are the evidence base. A production decision
must include a blinded evaluation with Eritrean and Tigray Tigrinya speakers.

## Decision summary

1. **Primary source: verified native-speaker recordings.** Human recordings are
   the only source allowed to be labelled "native" or assigned a dialect.
2. **Optional synthetic TTS: Addis AI (Addis Voices 2)** as the first backend
   candidate, with **Hasab AI** as a fallback. Both advertise Tigrinya TTS;
   neither publishes a verified Eritrean-vs-Tigray dialect split. Generated audio
   must be labelled `SYNTHETIC`, never native.
3. **ASR: Addis Scribe** as the first backend candidate for transcription-based
   speaking practice. Feedback is transcription-based, not phoneme-level
   pronunciation scoring. Hasab AI is a fallback (Tigrinya is beta).
4. **On-device fallback:** Android TextToSpeech and SpeechRecognizer when a
   Tigrinya voice/recognizer exists. The app clearly says when it does not.
5. **Research-only:** Meta MMS (CC-BY-NC 4.0), Phonetico Speech and Common Voice
   Tigrinya. They are not shipped as cloud dependencies.
6. **Not suitable for Tigrinya:** Google Cloud Speech-to-Text and OpenAI Whisper
   do not list Tigrinya among supported languages.

## Comparison

| Option | Tigrinya ASR | Tigrinya TTS | Dialect evidence | Licensing / cost | Offline | Integration notes |
|---|---|---|---|---|---|---|
| **Verified native recordings** | N/A | N/A | Can be tagged only after speaker verification | Per-speaker consent + attribution | Yes, bundled/downloaded | Recommended primary source. Needs consent, review and versioning. |
| **Addis AI** | Yes (Addis Scribe) | Yes (Addis Voices 2) | No published Asmara/Tigray split | Commercial. TTS ~US$0.032/min; STT ~US$0.022 per 1k output characters; free signup credit. Terms/privacy must be reviewed. | No | REST/SDK, needs secret API key. Use a backend proxy. Best documented Tigrinya speech stack. |
| **Hasab AI** | Yes, Tigrinya marked **Beta** | Yes | No published dialect split; accuracy may change | Commercial API; consult current plan. | No | REST API; secret key; suitable fallback while Tigrinya ASR is beta. |
| **Meta MMS** (`mms-tts-tir`, `mms-1b-all`) | Yes, language coverage claims Tigrinya | Yes | No dialect guarantee | Model weights **CC-BY-NC 4.0** (non-commercial) | Possible with a large local runtime, not practical on a 4 GB phone | 36M-param TTS / 1B-param ASR; research or server-side only. TTS requires uroman romanisation. |
| **Google Cloud Speech-to-Text** | **No Tigrinya entry found** in official supported-language table (Amharic and Oromo are listed) | Google TTS does not list Tigrinya | — | — | No | Do not use for Tigrinya. |
| **OpenAI Whisper** | **No Tigrinya in the 99-language tokenizer table** | No | — | — | Local model possible but unsupported language | Not suitable; do not silently feed Tigrinya into it. |
| **Phonetico Speech** | Dataset, not an API | No | Unspecified | CC-BY-4.0 dataset | Training/eval only | 14.7 hours Tigrinya; useful for future fine-tuning/evaluation, not runtime. |
| **Mozilla Common Voice Tigrinya** | Dataset only | No | Contributor-dependent | CC0 | Training/eval only | Very small release found (~0.65 h, 17 speakers, 0.1 h validated). Not enough for production ASR. |
| **Android TTS / SpeechRecognizer** | Device-dependent; Tigrinya usually absent | Device-dependent | Unknown | Platform | Often on-device TTS | Use as an honest fallback only. Never call it native. |
| **Phonetico speech resources / academic corpora** | Research | No | Varies | Varies | No | Useful for model evaluation; not a turnkey product. |

## Why Addis AI first

- Publishes both Tigrinya TTS and STT, not just a claim of "support".
- Documents a self-trained stack, per-minute TTS pricing and a per-character STT
  price, plus free credit for evaluation.
- Supports Tigrinya in the same API family as Amharic and Oromo, which reduces
  integration risk.
- Still requires a paid account, and its privacy terms, retention policy and
  dialect performance must be verified before production.

## Why native recordings still win

Synthetic TTS can produce a fluent-sounding sentence while missing gemination,
ejective release, pharyngeal colouring or regional vowel quality. It cannot be
used to teach a learner that a pronunciation is Eritrean or Tigray. For that
reason:

- Fidel, vocabulary, phrase and conversation screens prefer a verified clip when
  one exists.
- When no verified clip exists, the UI labels device TTS as **synthetic**.
- The app never assigns a dialect label to synthetic audio.
- The audio library exposes review status and speaker attribution.

## Honest pronunciation feedback

Ordinary ASR answers "what words were probably spoken", not "how accurate was
your pronunciation". Fidelna therefore:

- Uses ASR only to show a transcript and word-level confidence when available.
- Never displays a fabricated pronunciation percentage.
- Never says "your pronunciation is correct" based on ASR.
- Offers model playback, self-recording, A/B comparison, replay and manual
  self-assessment when evaluation is unavailable.
- States when a recording cannot be reliably evaluated.

A future phoneme/forced-alignment service can be added behind the same backend
interface after a proper evaluation.

## Backend security and privacy

- No vendor API key may ship in the APK.
- The app talks to a first-party backend that authenticates the learner
  anonymously (or via an optional account) and attaches the vendor key.
- Voice recordings are uploaded only after explicit in-app consent, over HTTPS,
  with a stated retention window and a delete endpoint.
- Default posture: recordings stay on device; no upload occurs unless the learner
  opts into evaluation.
- Recordings are never used for model training without separate, explicit consent.

## Recommended production evaluation

1. Recruit at least 3 Eritrean and 3 Tigray speakers with documented consent.
2. Record the same 100-item balanced set (fidel names, syllables, words, phrases,
   minimal pairs, gemination) in a quiet room.
3. Evaluate Addis AI and Hasab AI TTS with native listeners (naturalness,
   intelligibility, dialect acceptability, ejective/gemination accuracy).
4. Evaluate ASR WER/CER on read and spontaneous speech, separately by dialect and
   gender.
5. Only then choose a paid vendor; keep native recordings as the canonical
   teaching source regardless of vendor results.
