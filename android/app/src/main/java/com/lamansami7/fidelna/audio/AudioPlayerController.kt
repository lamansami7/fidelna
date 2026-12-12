package com.lamansami7.fidelna.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.lamansami7.fidelna.domain.AudioClip
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

/**
 * Single shared audio player. It prefers a verified bundled recording, then a downloaded native
 * recording. When neither exists it falls back to the device voice and reports that source as
 * synthetic. No fake waveform or text-to-speech progress is generated.
 */
class AudioPlayerController(
    private val context: Context,
    private val speech: SpeechController,
) {
    var currentClipId by mutableStateOf<String?>(null)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var isLoading by mutableStateOf(false)
        private set
    var isSynthetic by mutableStateOf(false)
        private set
    var isSlow by mutableStateOf(false)
        private set
    var positionMs by mutableLongStateOf(0L)
        private set
    var durationMs by mutableLongStateOf(0L)
        private set
    var progress by mutableFloatStateOf(0f)
        private set
    var sourceLabel by mutableStateOf("")
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var localFile: File? = null
    private var localLabel: String = ""
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    fun toggle(clip: AudioClip) {
        if (currentClipId == clip.id && isPlaying) {
            stop()
            return
        }
        if (currentClipId == clip.id && !isPlaying && !isSynthetic && mediaPlayer != null) {
            resume()
            return
        }
        play(clip)
    }

    fun play(clip: AudioClip, slow: Boolean = false) {
        stop()
        error = null
        currentClipId = clip.id
        isSlow = slow
        localFile = null
        localLabel = ""
        val bundled = clip.assetPath
        if (clip.isVerifiedNative && bundled != null) {
            sourceLabel = clip.playbackSourceLabel
            isSynthetic = false
            playLocalAsset(clip.id, bundled, slow)
            return
        }
        val downloaded = File(context.filesDir, "audio_downloads/${clip.id}.m4a")
        if (clip.isVerifiedNative && downloaded.exists()) {
            sourceLabel = "Native recording · downloaded"
            isSynthetic = false
            playFile(downloaded, slow)
            return
        }
        if (clip.hasRemoteAudio && !downloaded.exists()) {
            sourceLabel = "Download required"
            isSynthetic = false
            isLoading = false
            isPlaying = false
            error = "This verified recording is not downloaded yet."
            return
        }
        // No verified native recording: use the device voice, clearly labelled synthetic.
        if (speech.status == SpeechController.Status.READY) {
            sourceLabel = "Device TTS · synthetic fallback"
            isSynthetic = true
            speech.speak(clip.text, slow)
            isPlaying = true
            progressJob?.cancel()
            progressJob = scope.launch {
                delay(120)
                while (isActive && speech.isSpeaking) {
                    isPlaying = true
                    delay(150)
                }
                isPlaying = false
                progress = 0f
            }
        } else {
            sourceLabel = "Voice unavailable"
            isSynthetic = false
            isPlaying = false
            error = "Text-to-speech is not ready on this device. Install an Ethiopic voice in Android settings."
        }
    }

    fun replay() {
        val file = localFile
        if (file != null && file.exists()) {
            playFile(file, isSlow)
            return
        }
        val id = currentClipId ?: return
        val clip = com.lamansami7.fidelna.data.AudioLibrary.clip(id) ?: return
        play(clip, isSlow)
    }

    fun playLocalFile(file: File, label: String = "Your recording") {
        stop()
        error = null
        localFile = file
        localLabel = label
        currentClipId = "local:${file.absolutePath}"
        sourceLabel = label
        isSynthetic = false
        isLoading = true
        playFile(file, isSlow)
    }

    fun pause() {
        if (isSynthetic) {
            speech.stop()
            isPlaying = false
            return
        }
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                isPlaying = false
            }
        }
    }

    fun resume() {
        mediaPlayer?.let {
            runCatching {
                it.start()
                isPlaying = true
                startProgressLoop()
            }
        }
    }

    fun setSlowMode(slow: Boolean) {
        isSlow = slow
        if (isSynthetic) {
            val id = currentClipId ?: return
            val clip = com.lamansami7.fidelna.data.AudioLibrary.clip(id) ?: return
            play(clip, slow)
        } else {
            mediaPlayer?.let { player ->
                runCatching {
                    player.playbackParams = PlaybackParams().setSpeed(if (slow) 0.75f else 1f).setPitch(1f)
                }
            }
        }
    }

    fun stop() {
        progressJob?.cancel()
        progressJob = null
        mediaPlayer?.let { player ->
            runCatching { if (player.isPlaying) player.pause() }
            runCatching { player.reset() }
            runCatching { player.release() }
        }
        mediaPlayer = null
        speech.stop()
        isPlaying = false
        isLoading = false
        positionMs = 0L
        durationMs = 0L
        progress = 0f
    }

    fun release() {
        stop()
        scope.cancel()
    }

    private fun playLocalAsset(clipId: String, assetPath: String, slow: Boolean) {
        isLoading = true
        runCatching {
            val afd = context.assets.openFd(assetPath)
            val player = MediaPlayer()
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build(),
            )
            player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            configure(player, slow)
        }.recoverCatching {
            // Compressed assets cannot be opened with openFd; copy to cache first.
            val target = File(context.cacheDir, "audio_${clipId}.m4a")
            if (!target.exists()) {
                context.assets.open(assetPath).use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
            }
            playFile(target, slow)
        }.onFailure {
            isLoading = false
            isPlaying = false
            error = "Could not open the bundled recording."
        }
    }

    private fun playFile(file: File, slow: Boolean) {
        isLoading = true
        runCatching {
            val player = MediaPlayer()
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build(),
            )
            player.setDataSource(file.absolutePath)
            configure(player, slow)
        }.onFailure {
            isLoading = false
            isPlaying = false
            error = "Could not play the recording."
        }
    }

    private fun configure(player: MediaPlayer, slow: Boolean) {
        mediaPlayer = player
        player.setOnPreparedListener { prepared ->
            isLoading = false
            durationMs = prepared.duration.coerceAtLeast(0).toLong()
            runCatching {
                prepared.playbackParams = PlaybackParams()
                    .setSpeed(if (slow) 0.75f else 1f)
                    .setPitch(1f)
            }
            prepared.start()
            isPlaying = true
            startProgressLoop()
        }
        player.setOnCompletionListener {
            isPlaying = false
            positionMs = durationMs
            progress = 1f
        }
        player.setOnErrorListener { _, _, _ ->
            isLoading = false
            isPlaying = false
            error = "Playback error. The file may be missing or unsupported."
            true
        }
        player.prepareAsync()
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive && isPlaying) {
                val player = mediaPlayer ?: break
                val position = runCatching { player.currentPosition }.getOrDefault(0)
                val total = runCatching { player.duration }.getOrDefault(0)
                positionMs = position.toLong()
                durationMs = total.toLong()
                progress = if (total > 0) (position.toFloat() / total).coerceIn(0f, 1f) else 0f
                delay(200)
            }
        }
    }
}
