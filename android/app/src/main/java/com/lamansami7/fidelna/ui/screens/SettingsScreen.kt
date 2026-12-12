package com.lamansami7.fidelna.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.audio.SpeechController
import com.lamansami7.fidelna.audio.VoiceRecorder
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.ThemeMode
import com.lamansami7.fidelna.domain.TigrinyaDialect
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.LocalSpeech
import com.lamansami7.fidelna.ui.components.ChipPill
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.SecondaryButton
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun SettingsScreen(
    state: AppState,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val repository = LocalRepository.current
    val speech = LocalSpeech.current
    val context = LocalContext.current
    val extras = LocalFidelnaColors.current
    var showResetDialog by remember { mutableStateOf(false) }
    var showLicenses by remember { mutableStateOf(false) }
    var resetDone by remember { mutableStateOf(false) }
    var clearedPreviews by remember { mutableIntStateOf(-1) }

    DetailScaffold(
        title = "Settings",
        subtitle = "Make Fidelna yours",
        onBack = onBack,
    ) { _ ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .pageWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                SectionHeader("Appearance")
                Spacer(Modifier.height(10.dp))
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.Palette, background = extras.sage, size = 42, iconSize = 20)
                        Spacer(Modifier.width(11.dp))
                        Column {
                            Text("Theme", style = MaterialTheme.typography.titleSmall)
                            Text("Light, dark or follow the system", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(13.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            ChipPill(
                                text = when (mode) {
                                    ThemeMode.SYSTEM -> "System"
                                    ThemeMode.LIGHT -> "Light"
                                    ThemeMode.DARK -> "Dark"
                                },
                                selected = state.themeMode == mode,
                                onClick = { repository.setTheme(mode) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader("Learning")
                Spacer(Modifier.height(10.dp))
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Daily goal", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Text("${state.dailyGoalMinutes} min", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15, 20, 30).forEach { minutes ->
                            ChipPill(
                                "$minutes",
                                selected = state.dailyGoalMinutes == minutes,
                                onClick = { repository.setDailyGoal(minutes) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    SettingsSwitchRow(
                        title = "Automatic audio",
                        subtitle = "Play words aloud in listening and speaking drills",
                        checked = state.ttsEnabled,
                        onCheckedChange = {
                            repository.setTtsEnabled(it)
                            if (!it) speech.stop()
                        },
                    )
                    Spacer(Modifier.height(12.dp))
                    SettingsSwitchRow(
                        title = "Haptic feedback",
                        subtitle = "A gentle tap when answers and lessons are completed",
                        checked = state.hapticsEnabled,
                        onCheckedChange = { repository.setHapticsEnabled(it) },
                    )
                }
            }

            item {
                SectionHeader("Language & audio")
                Spacer(Modifier.height(10.dp))
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.Language, background = extras.sage, size = 42, iconSize = 20)
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Default variety", style = MaterialTheme.typography.titleSmall)
                            Text(
                                state.dialectPreference.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        listOf(TigrinyaDialect.ERITREAN, TigrinyaDialect.TIGRAY, TigrinyaDialect.UNSPECIFIED).forEach { dialect ->
                            ChipPill(
                                dialect.shortName,
                                selected = state.dialectPreference == dialect,
                                modifier = Modifier.weight(1f),
                                onClick = { repository.setDialectPreference(dialect) },
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecondaryButton(
                            text = "Audio library",
                            icon = Icons.Filled.Headphones,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Destinations.AUDIO) },
                        )
                        SecondaryButton(
                            text = "Dialect guide",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Destinations.DIALECTS) },
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecondaryButton(
                            text = "Contributor studio",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Destinations.STUDIO) },
                        )
                        SecondaryButton(
                            text = "Offline audio",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Destinations.DOWNLOADS) },
                        )
                    }
                }
            }

            item {
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.Mic, background = extras.goldSoft, size = 42, iconSize = 20)
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Microphone & recordings", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Local only · never uploaded automatically",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(9.dp))
                    Text(
                        "Microphone permission is requested only when you tap record. Pronunciation takes are temporary app-private files. Contributor drafts stay on this device until a review backend is configured. Both can be deleted.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    SecondaryButton(
                        text = "Clear pronunciation previews",
                        icon = Icons.Filled.DeleteSweep,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { clearedPreviews = VoiceRecorder.clearPreviews(context) },
                    )
                    if (clearedPreviews >= 0) {
                        Spacer(Modifier.height(7.dp))
                        Text(
                            "Cleared $clearedPreviews take${if (clearedPreviews == 1) "" else "s"}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            item {
                SectionHeader("Voice")
                Spacer(Modifier.height(10.dp))
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.VolumeUp, background = extras.goldSoft, size = 44, iconSize = 21)
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Text-to-speech", style = MaterialTheme.typography.titleSmall)
                            Text(
                                speech.languageLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        val statusText = when (speech.status) {
                            SpeechController.Status.READY -> if (speech.ethiopicVoiceAvailable) "Ready" else "Limited"
                            SpeechController.Status.LOADING -> "Loading"
                            SpeechController.Status.UNAVAILABLE -> "Off"
                        }
                        Text(
                            statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (speech.status == SpeechController.Status.READY) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Fidelna uses your device's speech engine. Tigrinya voices are not installed on every phone. If audio sounds unclear, install an Ethiopic voice in Android settings — the app works without it.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecondaryButton(
                            text = "Test voice",
                            icon = Icons.Filled.PlayArrow,
                            modifier = Modifier.weight(1f),
                            onClick = { speech.speak("ሰላም") },
                        )
                        SecondaryButton(
                            text = "Voice settings",
                            modifier = Modifier.weight(1f),
                            onClick = { speech.openSystemSettings(context) },
                        )
                    }
                }
            }

            item {
                SectionHeader("Data")
                Spacer(Modifier.height(10.dp))
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.Storage, background = MaterialTheme.colorScheme.errorContainer, tint = MaterialTheme.colorScheme.error, size = 42, iconSize = 20)
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Learning progress", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Stored only on this device",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "${state.learnedCharacters.size} characters · ${state.learnedWords.size} words · ${state.achievementsUnlocked.size} achievements · ${state.xp} XP",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    SecondaryButton(
                        text = "Reset learning progress",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showResetDialog = true },
                    )
                    if (resetDone) {
                        Spacer(Modifier.height(9.dp))
                        Text(
                            "Progress reset. Your name and preferences were kept.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            item {
                SectionHeader("About")
                Spacer(Modifier.height(10.dp))
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.Info, background = extras.sage, size = 42, iconSize = 20)
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Fidelna", style = MaterialTheme.typography.titleSmall)
                            Text("Version 2.0.0", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("ፊ", style = MaterialTheme.typography.titleLarge.copy(fontFamily = com.lamansami7.fidelna.ui.theme.Ethiopic), color = extras.gold)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Your journey to Tigrinya starts here. Fidelna 2.0 adds a five-level path, conversations, an honest pronunciation coach and a native-audio review workflow. No native clips are labelled as verified in this build.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    SecondaryButton(
                        text = "Fonts & open-source licenses",
                        icon = Icons.Filled.Language,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showLicenses = true },
                    )
                }
            }

            item {
                QuotedNote(
                    "Fidelna does not collect personal data, require an account, or show advertisements. Everything you do stays in local app storage.",
                )
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset learning progress?") },
            text = {
                Text(
                    "This clears XP, streaks, learned characters and words, quiz scores, flashcard review boxes, curriculum lesson progress, conversations, placement and achievements. Your name, dialect preference, theme and daily goal stay. This cannot be undone.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    repository.resetProgress()
                    showResetDialog = false
                    resetDone = true
                }) {
                    Text("Reset", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showLicenses) {
        AlertDialog(
            onDismissRequest = { showLicenses = false },
            title = { Text("Fonts & licenses") },
            text = {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                    Text(
                        "Bundled typefaces",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "• Noto Sans Ethiopic — for Ge'ez characters\n• Manrope — interface text\n• Fraunces — display headings",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "All three are licensed under the SIL Open Font License, Version 1.1. The complete license texts are included in the app's assets/licenses folder and may be copied and redistributed with the fonts.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Learning content was written for Fidelna using the modern 32-letter Tigrinya fidel. Tigrinya is spoken in Eritrea and northern Ethiopia; regional usage can vary.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showLicenses = false }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
        )
    }
}
