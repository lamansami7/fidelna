package com.lamansami7.fidelna.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.audio.SpeechController
import com.lamansami7.fidelna.audio.VoiceRecorder
import com.lamansami7.fidelna.data.AudioLibrary
import com.lamansami7.fidelna.domain.AudioCategory
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.LocalSpeech
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.ReviewStatusChip
import com.lamansami7.fidelna.ui.components.SecondaryButton
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors
import java.io.File

@Composable
fun AudioDownloadsScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val context = LocalContext.current
    val speech = LocalSpeech.current
    val extras = LocalFidelnaColors.current
    val stats = AudioLibrary.stats()
    var cleared by remember { mutableIntStateOf(-1) }

    DetailScaffold(
        title = "Audio & offline",
        subtitle = "What plays without a network",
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
                        IconBubble(Icons.Filled.OfflinePin, tint = extras.forest, background = extras.gold, size = 52, iconSize = 24)
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Offline-first", color = extras.gold)
                            Spacer(Modifier.height(4.dp))
                            Text("Text and exercises always work offline.", style = MaterialTheme.typography.titleMedium, color = extras.onForest)
                            Text(
                                "Native recordings will be bundled or downloaded. Device TTS availability depends on the phone.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.7f),
                            )
                        }
                    }
                }
            }

            item {
                FidelnaCard {
                    SectionHeader("Recording status")
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Headphones, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Verified native clips", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${stats.verifiedNative} available · ${stats.pending} pending review",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        ReviewStatusChip(com.lamansami7.fidelna.domain.ReviewStatus.PENDING_NATIVE_REVIEW, text = "Pending")
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "There are no remote audio URLs configured in this build. No download button is shown for content that does not exist; bundled native recordings will appear as “Bundled” automatically when a verified content pack is added.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                SectionHeader("By category")
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AudioCategory.entries.forEach { category ->
                        val clips = AudioLibrary.inCategory(category)
                        val bundled = clips.count { it.hasBundledAudio }
                        FidelnaCard(padding = PaddingValues(13.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(category.label, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${clips.size} items · ${bundled} bundled · ${clips.count { it.hasRemoteAudio }} remote",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    if (bundled > 0) "Offline" else "Pending",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (bundled > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item {
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(9.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Device voice", style = MaterialTheme.typography.titleSmall)
                            Text(
                                speech.languageLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            if (speech.status == SpeechController.Status.READY) "Ready" else "Check",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (speech.status == SpeechController.Status.READY) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    SecondaryButton(
                        text = "Open voice settings",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { speech.openSystemSettings(context) },
                    )
                }
            }

            item {
                FidelnaCard {
                    Text("Storage", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Fidelna keeps learning data small. Cached audio previews and pronunciation takes are app-private and can be cleared here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton(
                        text = "Clear cached audio & takes",
                        icon = Icons.Filled.DeleteSweep,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val cacheFiles = context.cacheDir.listFiles()
                                ?.filter { it.name.startsWith("audio_") && it.name.endsWith(".m4a") }
                                .orEmpty()
                            val deleted = cacheFiles.count { it.delete() }
                            cleared = deleted + VoiceRecorder.clearPreviews(context)
                        },
                    )
                    if (cleared >= 0) {
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.width(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Cleared $cleared cached file${if (cleared == 1) "" else "s"}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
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
                        text = "Settings",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(Destinations.SETTINGS) },
                    )
                }
            }

            item {
                QuotedNote(
                    "Offline text is not the same as offline audio. A native clip is only guaranteed offline when it is marked “bundled” or “downloaded”.",
                    icon = Icons.Filled.CloudDownload,
                )
            }
        }
    }
}
