package com.lamansami7.fidelna.audio

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.TextToSpeech.OnInitListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * Thin wrapper around the platform TextToSpeech engine. Tigrinya voices are not available on every
 * device, so we negotiate the best Ethiopic voice and surface the result instead of pretending.
 */
class SpeechController(context: Context) : OnInitListener {

    enum class Status { LOADING, READY, UNAVAILABLE }

    private val appContext = context.applicationContext
    private var engine: TextToSpeech? = TextToSpeech(appContext, this)
    var status by mutableStateOf(Status.LOADING)
        private set
    var languageLabel by mutableStateOf("Preparing voice…")
        private set
    var ethiopicVoiceAvailable by mutableStateOf(false)
        private set

    override fun onInit(statusCode: Int) {
        if (statusCode != TextToSpeech.SUCCESS) {
            status = Status.UNAVAILABLE
            languageLabel = "Text-to-speech is not available on this device"
            return
        }
        val tts = engine ?: return
        val tigrinya = Locale("ti", "ET")
        val amharic = Locale("am", "ET")
        val result = when {
            tts.isLanguageAvailable(tigrinya) >= TextToSpeech.LANG_AVAILABLE -> {
                tts.language = tigrinya
                ethiopicVoiceAvailable = true
                languageLabel = "Tigrinya voice"
                true
            }
            tts.isLanguageAvailable(amharic) >= TextToSpeech.LANG_AVAILABLE -> {
                tts.language = amharic
                ethiopicVoiceAvailable = true
                languageLabel = "Amharic voice (closest match)"
                true
            }
            else -> {
                tts.language = Locale.getDefault()
                ethiopicVoiceAvailable = false
                languageLabel = "Device default voice — Ethiopic support not detected"
                false
            }
        }
        if (!result) {
            // A default voice can still speak some words, but we tell the learner the truth.
            tts.language = Locale.getDefault()
        }
        tts.setSpeechRate(0.85f)
        tts.setPitch(1.0f)
        status = Status.READY
    }

    fun speak(text: String, slow: Boolean = false) {
        val tts = engine ?: return
        if (status != Status.READY) return
        tts.setSpeechRate(if (slow) 0.62f else 0.85f)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "fidelna_${text.hashCode()}")
    }

    fun stop() {
        engine?.stop()
    }

    fun openSystemSettings(context: Context) {
        val intent = Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
            .onFailure {
                runCatching {
                    context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
    }

    fun shutdown() {
        engine?.stop()
        engine?.shutdown()
        engine = null
        status = Status.UNAVAILABLE
    }
}
