package com.lamansami7.fidelna.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

sealed interface TranscriptionState {
    data object Idle : TranscriptionState
    data object Listening : TranscriptionState
    data class Result(val text: String, val confidence: Float?) : TranscriptionState
    data class Unavailable(val message: String) : TranscriptionState
    data class Error(val message: String) : TranscriptionState
}

/**
 * Uses the platform SpeechRecognizer opportunistically. It is NOT a pronunciation scorer and it
 * does not transcribe an existing file. When Tigrinya recognition is unavailable, the UI must say
 * so and fall back to listen/compare/self-check.
 */
class SpeechRecognizerService(private val context: Context) {

    var state by mutableStateOf<TranscriptionState>(TranscriptionState.Idle)
        private set

    private var recognizer: SpeechRecognizer? = null

    val isAvailable: Boolean
        get() = SpeechRecognizer.isRecognitionAvailable(context)

    fun start(languageTag: String = "ti-ET") {
        if (!isAvailable) {
            state = TranscriptionState.Unavailable("This device has no speech recognizer available.")
            return
        }
        stop()
        state = TranscriptionState.Listening
        runCatching {
            val recognition = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer = recognition
            recognition.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    state = TranscriptionState.Listening
                }

                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit

                override fun onError(error: Int) {
                    val message = when (error) {
                        SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ->
                            "The device recognizer does not support Tigrinya."
                        SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
                            "Tigrinya recognition is not installed on this device."
                        SpeechRecognizer.ERROR_NO_MATCH ->
                            "No clear speech was recognised. Try again in a quieter place."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                            "No speech was detected. Tap the microphone and try again."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            "Recognition needs a network or a different offline language pack."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                            "Microphone permission is required for recognition."
                        else -> "The device recognizer could not complete this attempt (code $error)."
                    }
                    state = if (error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                        error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE
                    ) {
                        TranscriptionState.Unavailable(message)
                    } else {
                        TranscriptionState.Error(message)
                    }
                    releaseRecognizer()
                }

                override fun onResults(results: Bundle?) {
                    val texts = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val scores = results?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)
                    val best = texts?.firstOrNull()?.takeIf { it.isNotBlank() }
                    state = if (best == null) {
                        TranscriptionState.Unavailable("No Tigrinya words were recognised.")
                    } else {
                        TranscriptionState.Result(best, scores?.firstOrNull()?.takeIf { it > 0f })
                    }
                    releaseRecognizer()
                }

                override fun onPartialResults(partialResults: Bundle?) = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, languageTag)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            }
            recognition.startListening(intent)
        }.onFailure {
            state = TranscriptionState.Unavailable(
                it.message?.takeIf { message -> message.isNotBlank() }
                    ?: "Speech recognition is unavailable on this device.",
            )
            releaseRecognizer()
        }
    }

    fun stop() {
        runCatching { recognizer?.stopListening() }
        releaseRecognizer()
        if (state == TranscriptionState.Listening) state = TranscriptionState.Idle
    }

    fun reset() {
        state = TranscriptionState.Idle
    }

    private fun releaseRecognizer() {
        runCatching { recognizer?.cancel() }
        runCatching { recognizer?.destroy() }
        recognizer = null
    }

    @Suppress("unused")
    fun languageTag(): String = Locale.forLanguageTag("ti-ET").toLanguageTag()
}
