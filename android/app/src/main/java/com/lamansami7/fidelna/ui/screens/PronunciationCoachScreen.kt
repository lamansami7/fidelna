package com.lamansami7.fidelna.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.lamansami7.fidelna.audio.RecorderState
import com.lamansami7.fidelna.audio.SpeechController
import com.lamansami7.fidelna.audio.SpeechRecognizerService
import com.lamansami7.fidelna.audio.TranscriptionState
import com.lamansami7.fidelna.audio.VoiceRecorder
import com.lamansami7.fidelna.data.AudioLibrary
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AudioClip
import com.lamansami7.fidelna.domain.VocabCategory
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.LocalAudioPlayer
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.LocalSpeech
import com.lamansami7.fidelna.ui.components.AudioPlayerCard
import com.lamansami7.fidelna.ui.components.ChipPill
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.LocalTakePlayer
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.ReviewStatusChip
import com.lamansami7.fidelna.ui.components.SecondaryButton
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.SpeakTtsButton
import com.lamansami7.fidelna.ui.components.SyntheticAudioNote
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors
import java.io.File

private data class CoachTarget(
    val text: String,
    val transliteration: String,
    val meaning: String,
    val clip: AudioClip?,
    val note: String = "",
)

@Composable
fun PronunciationCoachScreen(
    initialText: String?,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val context = LocalContext.current
    val repository = LocalRepository.current
    val speech = LocalSpeech.current
    val player = LocalAudioPlayer.current
    val haptic = com.lamansami7.fidelna.ui.rememberHaptics()
    val extras = LocalFidelnaColors.current
    val recorder = remember { VoiceRecorder(context) }
    val transcriber = remember { SpeechRecognizerService(context) }
    val targets = remember(initialText) { buildTargets(initialText) }
    var targetIndex by remember { mutableIntStateOf(0) }
    val target = targets.getOrNull(targetIndex) ?: targets.first()
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var takeFile by remember { mutableStateOf<File?>(null) }
    var saved by remember { mutableStateOf(false) }
    var showPermissionExplanation by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasMicPermission = granted
        if (granted) {
            recorder.start(VoiceRecorder.previewDirectory(context), "coach")
        } else {
            showPermissionExplanation = true
        }
    }

    fun clearTake() {
        player.stop()
        transcriber.stop()
        takeFile?.let { VoiceRecorder.deletePreview(context, it) }
        takeFile = null
        recorder.reset()
        transcriber.reset()
    }

    fun requestRecording() {
        if (hasMicPermission) {
            clearTake()
            saved = false
            recorder.start(VoiceRecorder.previewDirectory(context), "coach")
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            recorder.release()
            transcriber.stop()
            player.stop()
        }
    }

    DetailScaffold(
        title = "Pronunciation coach",
        subtitle = "Listen · record · compare · repeat",
        onBack = onBack,
    ) { _ ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .pageWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                FidelnaCard(containerColor = extras.forest, contentColor = extras.onForest, border = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.Mic, tint = extras.forest, background = extras.gold, size = 50, iconSize = 24)
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Speaking studio", color = extras.gold)
                            Spacer(Modifier.height(4.dp))
                            Text("Listen more than once. Then speak.", style = MaterialTheme.typography.titleMedium, color = extras.onForest)
                            Text(
                                "Fidelna records locally, lets you compare and gives you honest tools — never a fabricated accuracy score.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.7f),
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader("Choose what to practise")
                Spacer(Modifier.height(9.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(targets.size) { index ->
                        val item = targets[index]
                        Surface(
                            onClick = {
                                clearTake()
                                targetIndex = index
                                saved = false
                            },
                            shape = RoundedCornerShape(15.dp),
                            color = if (index == targetIndex) extras.forest else MaterialTheme.colorScheme.surface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (index == targetIndex) extras.forest else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Column(Modifier.padding(horizontal = 13.dp, vertical = 10.dp)) {
                                Text(
                                    item.text,
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = com.lamansami7.fidelna.ui.theme.Ethiopic),
                                    color = if (index == targetIndex) extras.gold else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                )
                                Text(
                                    item.meaning,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (index == targetIndex) extras.onForest.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            item {
                val clip = target.clip
                if (clip != null) {
                    AudioPlayerCard(clip = clip)
                } else {
                    FidelnaCard {
                        Text(target.text, style = MaterialTheme.typography.headlineMedium.copy(fontFamily = com.lamansami7.fidelna.ui.theme.Ethiopic))
                        Text(target.transliteration, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(target.meaning, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(10.dp))
                        SpeakTtsButton(target.text, label = "Play device voice")
                        Spacer(Modifier.height(8.dp))
                        SyntheticAudioNote(compact = true)
                    }
                }
            }

            item {
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Mic, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Your turn", style = MaterialTheme.typography.titleMedium)
                            Text(
                                when (val s = recorder.state) {
                                    RecorderState.Recording -> "Recording now — speak naturally."
                                    is RecorderState.Ready -> "Take ready. Listen back and compare."
                                    is RecorderState.Error -> s.message
                                    else -> "Tap record when you are ready. The take stays on this device."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (recorder.state is RecorderState.Error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (recorder.state == RecorderState.Recording) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.error),
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (recorder.state == RecorderState.Recording) {
                        PrimaryButton(
                            text = "Stop recording",
                            icon = Icons.Filled.Stop,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                takeFile = recorder.stop()
                                haptic(HapticFeedbackType.LongPress)
                            },
                        )
                    } else if (takeFile != null) {
                        LocalTakePlayer(file = takeFile!!, label = "Your take")
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SecondaryButton(
                                text = "Record again",
                                icon = Icons.Filled.Mic,
                                modifier = Modifier.weight(1f),
                                onClick = { requestRecording() },
                            )
                            SecondaryButton(
                                text = "Delete take",
                                icon = Icons.Filled.Delete,
                                modifier = Modifier.weight(1f),
                                onClick = { clearTake() },
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        PrimaryButton(
                            text = if (saved) "Practice recorded" else "Mark this practice",
                            icon = Icons.Filled.CheckCircle,
                            enabled = !saved,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                repository.recordPronunciationSession(target.text)
                                saved = true
                                haptic(HapticFeedbackType.LongPress)
                            },
                        )
                    } else {
                        PrimaryButton(
                            text = if (hasMicPermission) "Record my voice" else "Allow microphone and record",
                            icon = Icons.Filled.Mic,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { requestRecording() },
                        )
                    }
                    if (!hasMicPermission && showPermissionExplanation) {
                        Spacer(Modifier.height(9.dp))
                        Text(
                            "Microphone permission is needed only for local recording. If you denied it permanently, open app settings to allow it.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(7.dp))
                        SecondaryButton(
                            text = "Open app settings",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", context.packageName, null),
                                    ),
                                )
                            },
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Audio is stored in app-private storage. Nothing is uploaded automatically. You can delete the take above or clear previews in Settings/Audio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Device transcription", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        ReviewStatusChip(
                            com.lamansami7.fidelna.domain.ReviewStatus.SYNTHETIC,
                            text = "Optional",
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "If your device supports Tigrinya speech recognition, Fidelna can show a transcript. This is not phoneme scoring and cannot prove that pronunciation was correct. If Tigrinya recognition is unavailable, the app will say so.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    when (val state = transcriber.state) {
                        TranscriptionState.Listening -> {
                            Text("Listening… speak clearly.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            SecondaryButton(
                                text = "Stop listening",
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { transcriber.stop() },
                            )
                        }
                        is TranscriptionState.Result -> {
                            Text("Transcript: ${state.text}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                state.confidence?.let { "Device transcription confidence: ${(it * 100).toInt()}% — this is not a pronunciation score." }
                                    ?: "No confidence value was supplied. Treat this only as a rough transcript.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(8.dp))
                            SecondaryButton(
                                text = "Try again",
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { transcriber.start("ti-ET") },
                            )
                        }
                        is TranscriptionState.Unavailable -> {
                            Text(state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Use the listening and recording comparison above instead. That is the reliable path on this device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        is TranscriptionState.Error -> {
                            Text(state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(8.dp))
                            SecondaryButton(
                                text = "Try transcription again",
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { transcriber.start("ti-ET") },
                            )
                        }
                        TranscriptionState.Idle -> {
                            PrimaryButton(
                                text = "Check device transcript",
                                icon = Icons.Filled.PlayArrow,
                                enabled = hasMicPermission && recorder.state != RecorderState.Recording,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    if (hasMicPermission) transcriber.start("ti-ET")
                                    else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                },
                            )
                        }
                    }
                    if (!hasMicPermission) {
                        Spacer(Modifier.height(6.dp))
                        Text("Microphone permission is required.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                FidelnaCard(containerColor = extras.goldSoft.copy(alpha = 0.35f), border = false) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "How to use this without a score: play the model twice, record yourself, listen to both, then name one thing to change — a vowel, a doubled consonant, or the ending. Repeat once. That is the exercise.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryButton(
                        text = "Audio library",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Destinations.AUDIO) },
                    )
                    SecondaryButton(
                        text = "Conversations",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Destinations.CONVERSATIONS) },
                    )
                }
            }

            item {
                QuotedNote(
                    "Only a verified native speaker can confirm dialect. Fidelna will not label your device voice — or any synthetic voice — as Eritrean or Tigray.",
                    icon = Icons.Filled.VolumeUp,
                )
            }
        }
    }
}

private fun buildTargets(initialText: String?): List<CoachTarget> {
    val base = FidelContent.vocabulary
        .filter { it.category == VocabCategory.GREETINGS || it.category == VocabCategory.PHRASES }
        .take(8)
        .map { word ->
            CoachTarget(
                text = word.tigrinya,
                transliteration = word.transliteration,
                meaning = word.english,
                clip = AudioLibrary.forText(word.tigrinya),
                note = word.note.orEmpty(),
            )
        }
    val letters = FidelContent.letters.take(4).map { letter ->
        CoachTarget(
            text = letter.base,
            transliteration = letter.transliterations.first(),
            meaning = "${letter.name} — ${letter.sound}",
            clip = AudioLibrary.clip("audio_fidel_${letter.id}"),
        )
    }
    val targets = (base + letters).toMutableList()
    if (!initialText.isNullOrBlank()) {
        val existing = targets.indexOfFirst { it.text == initialText }
        if (existing > 0) {
            val item = targets.removeAt(existing)
            targets.add(0, item)
        } else if (existing < 0) {
            targets.add(
                0,
                CoachTarget(
                    text = initialText,
                    transliteration = "",
                    meaning = "From conversation practice",
                    clip = AudioLibrary.forText(initialText),
                ),
            )
        }
    }
    return targets.ifEmpty {
        listOf(CoachTarget("ሰላም", "selam", "hello", AudioLibrary.forText("ሰላም")))
    }
}
