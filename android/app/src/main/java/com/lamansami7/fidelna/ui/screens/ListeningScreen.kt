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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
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
import com.lamansami7.fidelna.audio.SpeechController
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.VocabCategory
import com.lamansami7.fidelna.domain.VocabWord
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.LocalSpeech
import com.lamansami7.fidelna.ui.components.SyntheticAudioNote
import com.lamansami7.fidelna.ui.components.AnswerFeedback
import com.lamansami7.fidelna.ui.components.AnswerOption
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.QuizProgressHeader
import com.lamansami7.fidelna.ui.components.ScoreHero
import com.lamansami7.fidelna.ui.components.SecondaryButton
import com.lamansami7.fidelna.ui.rememberHaptics
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

private data class ListeningItem(
    val word: VocabWord,
    val options: List<String>,
    val correctIndex: Int,
)

@Composable
fun ListeningScreen(
    state: AppState,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val speech = LocalSpeech.current
    val repository = LocalRepository.current
    val haptic = rememberHaptics()
    var started by remember { mutableStateOf(false) }
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var revealWord by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(0) }
    val sessionItems = remember(round) { buildListeningItems(round) }
    val current = sessionItems.getOrNull(index)

    LaunchedEffect(started, index, finished, speech.status, state.ttsEnabled) {
        if (started && !finished && current != null && speech.status == SpeechController.Status.READY && state.ttsEnabled) {
            speech.speak(current.word.tigrinya, slow = false)
        }
    }

    DetailScaffold(
        title = "Listening",
        subtitle = "Train your ear",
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
                            IconBubble(Icons.Filled.Headphones, tint = extras.forest, background = extras.gold, size = 52, iconSize = 25)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Eyebrow("Listening lab", color = extras.gold)
                                Spacer(Modifier.height(4.dp))
                                Text("Close your eyes. Listen first.", style = MaterialTheme.typography.titleMedium, color = extras.onForest)
                                Text(
                                    "Hear a Tigrinya word, then choose what it means.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extras.onForest.copy(alpha = 0.7f),
                                )
                            }
                        }
                    }
                }
                item {
                    FidelnaCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Voice engine", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    speech.languageLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (speech.status == SpeechController.Status.UNAVAILABLE) {
                                Text("Unavailable", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                            } else if (speech.ethiopicVoiceAvailable) {
                                Text("Ready", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        if (!speech.ethiopicVoiceAvailable) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "This device does not report a Tigrinya or Amharic voice. You can still use the drill: reveal the word if audio is unclear, then choose the meaning.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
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
                        Text("In this drill", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "8 everyday words from greetings, family, food, numbers and places. Tap the speaker to replay as often as you need.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                item {
                    SyntheticAudioNote()
                }
                item {
                    PrimaryButton(
                        text = "Start listening",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            started = true
                            index = 0
                            selected = null
                            correctCount = 0
                            finished = false
                            revealWord = false
                            round++
                            haptic(HapticFeedbackType.LongPress)
                        },
                    )
                }
            } else if (!finished && current != null) {
                val active = current
                item {
                    QuizProgressHeader(index = index, total = sessionItems.size, score = correctCount)
                }
                item {
                    FidelnaCard {
                        Text(
                            "Listen, then choose the meaning.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(14.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(extras.sage.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Surface(
                                    onClick = { speech.speak(active.word.tigrinya) },
                                    shape = CircleShape,
                                    color = extras.forest,
                                    modifier = Modifier.size(72.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play word", tint = extras.gold, modifier = Modifier.size(34.dp))
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    if (state.ttsEnabled) "Tap to hear it again" else "Automatic playback is off · tap to hear it",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (speech.status == SpeechController.Status.UNAVAILABLE || !speech.ethiopicVoiceAvailable) {
                                    Text(
                                        "Voice quality depends on your device.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                    )
                                }
                            }
                        }
                        if (revealWord) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                active.word.tigrinya,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                active.word.transliteration,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                onClick = { revealWord = true },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.heightIn(min = 44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        "Can't hear it? Show the word",
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }
                items(active.options.size) { optionIndex ->
                    AnswerOption(
                        letter = ('A' + optionIndex).toString(),
                        text = active.options[optionIndex],
                        onClick = if (selected == null) {
                            {
                                selected = optionIndex
                                if (optionIndex == active.correctIndex) {
                                    correctCount++
                                    haptic(HapticFeedbackType.LongPress)
                                } else {
                                    haptic(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        } else null,
                        revealed = selected != null,
                        isCorrect = optionIndex == active.correctIndex,
                        isSelected = optionIndex == selected,
                    )
                }
                if (selected != null) {
                    item {
                        AnswerFeedback(
                            correct = selected == active.correctIndex,
                            explanation = "${active.word.tigrinya} (${active.word.transliteration}) means “${active.word.english}”.",
                        )
                    }
                    item {
                        PrimaryButton(
                            text = if (index == sessionItems.lastIndex) "See results" else "Next word",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (index == sessionItems.lastIndex) {
                                    finished = true
                                    repository.recordListeningSession("Everyday words")
                                    repository.recordQuiz("listening", "Listening drill", correctCount, sessionItems.size)
                                    haptic(HapticFeedbackType.LongPress)
                                } else {
                                    index++
                                    selected = null
                                    revealWord = false
                                }
                            },
                        )
                    }
                }
            } else {
                item {
                    ScoreHero(
                        correct = correctCount,
                        total = sessionItems.size,
                        title = "Listening session",
                        subtitle = "Your ear is learning the shapes of Tigrinya words.",
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecondaryButton(
                            text = "Back to practice",
                            modifier = Modifier.weight(1f),
                            onClick = onBack,
                        )
                        PrimaryButton(
                            text = "Listen again",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                round++
                                started = true
                                finished = false
                                index = 0
                                selected = null
                                correctCount = 0
                                revealWord = false
                            },
                        )
                    }
                }
            }
        }
    }
}

private fun buildListeningItems(round: Int): List<ListeningItem> {
    val chosenIds = listOf(
        "g_selam", "p_ade", "f_bun", "n_three", "pl_idaga",
        "f_injera", "p_memhir", "t_lomi", "f_may", "na_tsehay",
    )
    val ordered = chosenIds.mapNotNull { FidelContent.wordById[it] }
    val rotated = if (ordered.isEmpty()) ordered else ordered.drop(round % ordered.size) + ordered.take(round % ordered.size)
    val pool = FidelContent.vocabulary.filter { it.category != VocabCategory.PHRASES }
    return rotated.take(8).mapIndexed { index, word ->
        val distractors = pool.filter { it.id != word.id }.map { it.english }.distinct()
        val picks = (0..2).map { distractors[(index * 3 + it * 7) % distractors.size] }
        val options = picks.toMutableList().also { it.add(index % 4, word.english) }
        ListeningItem(word, options, options.indexOf(word.english))
    }
}

