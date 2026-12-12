package com.lamansami7.fidelna.audio

import android.content.Context
import android.media.MediaMetadataRetriever
import android.media.MediaRecorder
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.util.UUID

sealed interface RecorderState {
    data object Idle : RecorderState
    data object Recording : RecorderState
    data class Ready(val file: File, val durationMs: Long) : RecorderState
    data class Error(val message: String) : RecorderState
}

/**
 * Records short AAC previews/takes into app-private storage. The caller is responsible for
 * requesting RECORD_AUDIO at the moment of use and for explaining retention.
 */
class VoiceRecorder(private val context: Context) {

    var state by mutableStateOf<RecorderState>(RecorderState.Idle)
        private set

    private var recorder: MediaRecorder? = null
    private var target: File? = null

    fun start(directory: File, prefix: String = "take"): File? {
        if (state == RecorderState.Recording) return null
        directory.mkdirs()
        val file = File(directory, "${prefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(4)}.m4a")
        return runCatching {
            @Suppress("DEPRECATION")
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                MediaRecorder()
            }
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mediaRecorder.setAudioEncodingBitRate(128_000)
            mediaRecorder.setAudioSamplingRate(44_100)
            mediaRecorder.setOutputFile(file.absolutePath)
            mediaRecorder.prepare()
            mediaRecorder.start()
            recorder = mediaRecorder
            target = file
            state = RecorderState.Recording
            file
        }.getOrElse {
            runCatching { recorder?.release() }
            recorder = null
            file.delete()
            state = RecorderState.Error(
                it.message?.takeIf { message -> message.isNotBlank() }
                    ?: "Could not start recording. Check that no other app is using the microphone.",
            )
            null
        }
    }

    fun stop(): File? {
        val active = recorder ?: return null
        val file = target
        return runCatching {
            active.stop()
            active.release()
            recorder = null
            if (file != null && file.exists()) {
                val duration = durationOf(file)
                state = RecorderState.Ready(file, duration)
                file
            } else {
                state = RecorderState.Error("The recording was not saved.")
                null
            }
        }.getOrElse {
            runCatching { active.release() }
            recorder = null
            file?.delete()
            state = RecorderState.Error("Recording stopped before a usable take was created.")
            null
        }
    }

    fun cancel() {
        val active = recorder
        recorder = null
        runCatching { active?.stop() }
        runCatching { active?.release() }
        target?.delete()
        target = null
        state = RecorderState.Idle
    }

    fun reset() {
        state = RecorderState.Idle
    }

    fun release() {
        cancel()
    }

    private fun durationOf(file: File): Long = runCatching {
        val retriever = MediaMetadataRetriever()
        retriever.setDataSource(file.absolutePath)
        val millis = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        retriever.release()
        millis
    }.getOrDefault(0L)

    companion object {
        fun previewDirectory(context: Context): File =
            File(context.cacheDir, "pronunciation_previews").apply { mkdirs() }

        fun submissionDirectory(context: Context): File =
            File(context.filesDir, "audio_submissions").apply { mkdirs() }

        fun deletePreview(context: Context, file: File?): Boolean {
            if (file == null) return false
            val canonical = runCatching { file.canonicalPath }.getOrNull() ?: return false
            val root = runCatching { previewDirectory(context).canonicalPath }.getOrNull() ?: return false
            if (!canonical.startsWith(root)) return false
            return file.delete()
        }

        fun clearPreviews(context: Context): Int {
            val directory = previewDirectory(context)
            val files = directory.listFiles().orEmpty()
            return files.count { it.delete() }
        }
    }
}
