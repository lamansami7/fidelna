package com.lamansami7.fidelna

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lamansami7.fidelna.navigation.FidelnaApp
import com.lamansami7.fidelna.ui.LocalAudioPlayer
import com.lamansami7.fidelna.ui.LocalHapticsEnabled
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.LocalSpeech
import com.lamansami7.fidelna.ui.theme.FidelnaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as FidelnaApplication
        setContent {
            val state by app.repository.state.collectAsStateWithLifecycle()
            FidelnaTheme(mode = state.themeMode) {
                CompositionLocalProvider(
                    LocalRepository provides app.repository,
                    LocalSpeech provides app.speech,
                    LocalAudioPlayer provides app.audioPlayer,
                    LocalHapticsEnabled provides state.hapticsEnabled,
                ) {
                    FidelnaApp(state = state, repository = app.repository)
                }
            }
        }
    }
}
