package com.lamansami7.fidelna.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.lamansami7.fidelna.audio.AudioPlayerController
import com.lamansami7.fidelna.audio.SpeechController
import com.lamansami7.fidelna.data.FidelRepository

val LocalRepository = staticCompositionLocalOf<FidelRepository> {
    error("FidelRepository was not provided")
}

val LocalSpeech = staticCompositionLocalOf<SpeechController> {
    error("SpeechController was not provided")
}

val LocalAudioPlayer = staticCompositionLocalOf<AudioPlayerController> {
    error("AudioPlayerController was not provided")
}

val LocalHapticsEnabled = staticCompositionLocalOf { true }
