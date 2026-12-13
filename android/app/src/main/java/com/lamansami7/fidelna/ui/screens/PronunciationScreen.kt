package com.lamansami7.fidelna.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamansami7.fidelna.audio.SpeechController
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.VocabWord
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.SyntheticAudioNote
import com.lamansami7.fidelna.ui.components.FidelText
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.LocalSpeech
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.ProgressTrack
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.ScoreHero
import com.lamansami7.fidelna.ui.components.SecondaryButton
import com.lamansami7.fidelna.ui.rememberHaptics
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun PronunciationScreen(
    state: AppState,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val speech = LocalSpeech.current
    val repository = LocalRepository.current
    val haptic = rememberHaptics()
    val phrases = remember {
        listOf("g_selam", "g_kemey_m", "g_thanks", "g_please", "ph_where", "ph_water")
            .mapNotNull { FidelContent.wordById[it] }
    }
    var started by remember { mutableStateOf(false) }
    var index by remember { mutableIntStateOf(0) }
    var confident by remember { mutableIntStateOf(0) }
    var attempted by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    val current = phrases.getOrNull(index)

    LaunchedEffect(started, index, finished, speech.status, state.ttsEnabled) {
        if (started && !finished && current != null && speech.status == SpeechController.Status.READY && state.ttsEnabled) {
            speech.speak(current.tigrinya, slow = true)
        }
    }

    DetailScaffold(
        title = "Pronunciation",
        subtitle = "Listen • repeat • notice",
        onBack = onBack,
    ) { _ ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .pageWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (!started) {
                item {
                    FidelnaCard(containerColor = extras.forest, contentColor = extras.onForest, border = false) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBubble(Icons.Filled.RecordVoiceOver, tint = extras.forest, background = extras.gold, size = 52, iconSize = 25)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Eyebrow("Speaking studio", color = extras.gold)
                                Spacer(Modifier.height(4.dp))
                                Text("Find your Tigrinya voice.", style = MaterialTheme.typography.titleMedium, color = extras.onForest)
                                Text(
                                    "Listen closely, repeat out loud, and check yourself honestly.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extras.onForest.copy(alpha = 0.7f),
                                )
                            }
                        }
                    }
                }
                item {
                    FidelnaCard {
                        Text("A note on feedback", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Fidelna does not record or machine-score your speech. You will hear a clear model, slow it down, repeat, and mark how it felt. That keeps the exercise private and gives your ear a real reference.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                item {
                    FidelnaCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Voice engine", style = MaterialTheme.typography.titleSmall)
                                Text(speech.languageLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (!speech.ethiopicVoiceAvailable) {
                                Text("Check settings", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (!speech.ethiopicVoiceAvailable) {
                            Spacer(Modifier.height(8.dp))
                            SecondaryButton(
                                text = "Open voice settings",
                                icon = Icons.Filled.Settings,
                                onClick = { onNavigate(Destinations.SETTINGS) },
                            )
                        }
                    }
                }
                item {
                    FidelnaCard {
                        Text("What you'll practise", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        phrases.forEach { phrase ->
                            Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                FidelText(phrase.tigrinya, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "· ${phrase.english}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                item {
                    SyntheticAudioNote()
                }
                item {
                    PrimaryButton(
                        text = "Start speaking practice",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            started = true
                            finished = false
                            index = 0
                            confident = 0
                            attempted = 0
                            haptic(HapticFeedbackType.LongPress)
                        },
                    )
                }
            } else if (!finished && current != null) {
                val phrase = current
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Phrase ${index + 1} of ${phrases.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.weight(1f))
                        Text("$confident confident", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(8.dp))
                    ProgressTrack(progress = index.toFloat() / phrases.size, height = 6)
                }
                item {
                    FidelnaCard {
                        Text(phrase.english, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(12.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(extras.goldSoft.copy(alpha = 0.4f))
                                .padding(horizontal = 18.dp, vertical = 26.dp),
                        ) {
                            Column {
                                FidelText(
                                    phrase.tigrinya,
                                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 34.sp, lineHeight = 50.sp),
                                    color = extras.forest,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(phrase.transliteration, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ListenButton(
                                label = "Listen",
                                icon = Icons.Filled.PlayArrow,
                                modifier = Modifier.weight(1f),
                                onClick = { speech.speak(phrase.tigrinya) },
                            )
                            ListenButton(
                                label = "Slowly",
                                icon = Icons.Filled.SlowMotionVideo,
                                modifier = Modifier.weight(1f),
                                onClick = { speech.speak(phrase.tigrinya, slow = true) },
                            )
                        }
                    }
                }
                item {
                    FidelnaCard {
                        Text("Now say it out loud", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Listen once more if you need to, then choose honestly. “Again” simply means another turn, not failure.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SelfCheckButton(
                                label = "Again",
                                modifier = Modifier.weight(1f),
                                background = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                attempted++
                                if (index == phrases.lastIndex) {
                                    repository.recordPronunciationSession("Everyday phrases")
                                    finished = true
                                } else {
                                    index++
                                }
                                haptic(HapticFeedbackType.TextHandleMove)
                            }
                            SelfCheckButton(
                                label = "Almost",
                                modifier = Modifier.weight(1f),
                                background = extras.goldSoft,
                            ) {
                                attempted++
                                if (index == phrases.lastIndex) {
                                    repository.recordPronunciationSession("Everyday phrases")
                                    finished = true
                                } else {
                                    index++
                                }
                                haptic(HapticFeedbackType.LongPress)
                            }
                            SelfCheckButton(
                                label = "Got it",
                                modifier = Modifier.weight(1f),
                                background = extras.sage,
                            ) {
                                attempted++
                                confident++
                                if (index == phrases.lastIndex) {
                                    repository.recordPronunciationSession("Everyday phrases")
                                    finished = true
                                } else {
                                    index++
                                }
                                haptic(HapticFeedbackType.LongPress)
                            }
                        }
                    }
                }
                item {
                    QuotedNote(
                        "Tigrinya has its own rhythm: consonants can be doubled, and several sounds are made with a sharp release. Listening repeatedly matters more than reading about them.",
                        icon = Icons.Filled.Mic,
                    )
                }
            } else {
                item {
                    ScoreHero(
                        correct = confident,
                        total = phrases.size,
                        title = "Speaking session",
                        subtitle = "$attempted phrases attempted. Confidence grows with repetition.",
                    )
                }
                item {
                    FidelnaCard {
                        Text("Where to go next", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Pair this with listening practice, then take a short quiz. Hearing a word, saying it, and recognising it are three different skills.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecondaryButton(
                            text = "Listening",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Destinations.LISTENING) },
                        )
                        PrimaryButton(
                            text = "Practise again",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                index = 0
                                confident = 0
                                attempted = 0
                                finished = false
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ListenButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier,
    ) {
        Row(
            Modifier.padding(vertical = 13.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(7.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun SelfCheckButton(
    label: String,
    modifier: Modifier = Modifier,
    background: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(15.dp),
        color = background,
        modifier = modifier.height(48.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
