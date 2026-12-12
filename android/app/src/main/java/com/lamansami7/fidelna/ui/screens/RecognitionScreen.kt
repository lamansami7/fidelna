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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Psychology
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.QuizQuestion
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.FidelText
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.components.AnswerFeedback
import com.lamansami7.fidelna.ui.components.AnswerOption
import com.lamansami7.fidelna.ui.components.ChipPill
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.QuizProgressHeader
import com.lamansami7.fidelna.ui.components.ScoreHero
import com.lamansami7.fidelna.ui.components.ScriptText
import com.lamansami7.fidelna.ui.components.SecondaryButton
import com.lamansami7.fidelna.ui.rememberHaptics
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

private data class RecognitionItem(
    val letterId: String,
    val display: String,
    val displayIsCharacter: Boolean,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

@Composable
fun RecognitionScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val repository = LocalRepository.current
    val haptic = rememberHaptics()
    var mode by remember { mutableStateOf("See → sound") }
    var started by remember { mutableStateOf(false) }
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(0) }
    val questions = remember(mode, round) { buildRecognitionItems(mode, round) }
    val item = questions.getOrNull(index)

    DetailScaffold(
        title = "Recognition",
        subtitle = "See it. Know it.",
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
                            IconBubble(Icons.Filled.Psychology, tint = extras.forest, background = extras.gold, size = 50, iconSize = 24)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Eyebrow("Quick recall", color = extras.gold)
                                Spacer(Modifier.height(4.dp))
                                Text("Ten characters. A few seconds each.", style = MaterialTheme.typography.titleMedium, color = extras.onForest)
                                Text(
                                    "Train the bridge between a shape and its sound.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extras.onForest.copy(alpha = 0.7f),
                                )
                            }
                        }
                    }
                }
                item {
                    Text("Choose a direction", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(9.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChipPill("See → sound", selected = mode == "See → sound", onClick = { mode = "See → sound" })
                        ChipPill("Sound → see", selected = mode == "Sound → see", onClick = { mode = "Sound → see" })
                    }
                }
                item {
                    FidelnaCard {
                        Text("How it works", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (mode == "See → sound") "A character appears. Pick the transliteration that matches its consonant family."
                            else "You see a sound. Pick the character that starts that family.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                item {
                    PrimaryButton(
                        text = "Start the drill",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            started = true
                            index = 0
                            selected = null
                            correctCount = 0
                            finished = false
                            round++
                            haptic(HapticFeedbackType.LongPress)
                        },
                    )
                }
            } else if (!finished && item != null) {
                item {
                    QuizProgressHeader(index = index, total = questions.size, score = correctCount)
                }
                item {
                    FidelnaCard {
                        Text(item.prompt, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(18.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(extras.goldSoft.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (item.displayIsCharacter) {
                                FidelText(
                                    item.display,
                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 76.sp, lineHeight = 90.sp),
                                    color = extras.forest,
                                )
                            } else {
                                Text(
                                    item.display,
                                    style = MaterialTheme.typography.displayMedium,
                                    color = extras.forest,
                                )
                            }
                        }
                    }
                }
                items(item.options.size) { optionIndex ->
                    AnswerOption(
                        letter = ('A' + optionIndex).toString(),
                        text = item.options[optionIndex],
                        onClick = if (selected == null) {
                            {
                                selected = optionIndex
                                if (optionIndex == item.correctIndex) {
                                    correctCount++
                                    haptic(HapticFeedbackType.LongPress)
                                } else {
                                    haptic(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        } else null,
                        revealed = selected != null,
                        isCorrect = optionIndex == item.correctIndex,
                        isSelected = optionIndex == selected,
                    )
                }
                if (selected != null) {
                    item {
                        AnswerFeedback(
                            correct = selected == item.correctIndex,
                            explanation = item.explanation,
                        )
                    }
                    item {
                        PrimaryButton(
                            text = if (index == questions.lastIndex) "See results" else "Next character",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (index == questions.lastIndex) {
                                    finished = true
                                    repository.recordQuiz("recognition", "Character recognition", correctCount, questions.size)
                                    haptic(HapticFeedbackType.LongPress)
                                } else {
                                    index++
                                    selected = null
                                }
                            },
                        )
                    }
                }
            } else {
                item {
                    ScoreHero(
                        correct = correctCount,
                        total = questions.size,
                        title = "Recognition complete",
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecondaryButton(
                            text = "Change mode",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                started = false
                                finished = false
                                index = 0
                                selected = null
                                correctCount = 0
                            },
                        )
                        PrimaryButton(
                            text = "New round",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                round++
                                index = 0
                                selected = null
                                correctCount = 0
                                finished = false
                                started = true
                            },
                        )
                    }
                }
                item {
                    FidelnaCard {
                        Text("Recognition is a foundation, not the finish line.", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(5.dp))
                        Text(
                            "Once the shapes feel familiar, practise writing them and hearing them inside whole words.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(10.dp))
                        SecondaryButton(
                            text = "Open the fidel",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onNavigate(Destinations.ALPHABET) },
                        )
                    }
                }
            }
        }
    }
}

private fun buildRecognitionItems(mode: String, round: Int): List<RecognitionItem> {
    val letters = FidelContent.letters
    val base = listOf(0, 3, 6, 9, 12, 15, 18, 21, 24, 27, 30, 2, 5, 8, 11, 14)
    val shift = (round * 5) % base.size
    val chosen = base.drop(shift) + base.take(shift)
    return chosen.take(10).mapIndexed { index, letterIndex ->
        val letter = letters[letterIndex % letters.size]
        val others = listOf(
            letters[(letterIndex + 4) % letters.size],
            letters[(letterIndex + 9) % letters.size],
            letters[(letterIndex + 14) % letters.size],
        )
        if (mode == "See → sound") {
            val options = others.map { it.transliterations.first() }.toMutableList().also {
                it.add(index % 4, letter.transliterations.first())
            }
            RecognitionItem(
                letterId = letter.id,
                display = letter.base,
                displayIsCharacter = true,
                prompt = "Which sound does this character make?",
                options = options,
                correctIndex = options.indexOf(letter.transliterations.first()),
                explanation = "${letter.base} is the first order of the “${letter.name}” family. Its seven forms are ${letter.forms.joinToString(" ")}.",
            )
        } else {
            val options = others.map { it.base }.toMutableList().also { it.add(index % 4, letter.base) }
            RecognitionItem(
                letterId = letter.id,
                display = letter.transliterations.first(),
                displayIsCharacter = false,
                prompt = "Which character starts this sound family?",
                options = options,
                correctIndex = options.indexOf(letter.base),
                explanation = "The sound “${letter.transliterations.first()}” belongs to ${letter.base} (${letter.name}).",
            )
        }
    }
}
