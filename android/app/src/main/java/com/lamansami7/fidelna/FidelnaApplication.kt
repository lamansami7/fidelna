package com.lamansami7.fidelna

import android.app.Application
import com.lamansami7.fidelna.audio.AudioPlayerController
import com.lamansami7.fidelna.audio.SpeechController
import com.lamansami7.fidelna.data.FidelRepository

class FidelnaApplication : Application() {
    lateinit var repository: FidelRepository
        private set
    lateinit var speech: SpeechController
        private set
    lateinit var audioPlayer: AudioPlayerController
        private set

    override fun onCreate() {
        super.onCreate()
        repository = FidelRepository(this)
        speech = SpeechController(this)
        audioPlayer = AudioPlayerController(this, speech)
    }
}
