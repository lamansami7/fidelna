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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Quiz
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.data.CurriculumContent
import com.lamansami7.fidelna.data.PlacementContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.PlacementResult
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.components.AnswerFeedback
import com.lamansami7.fidelna.ui.components.AnswerOption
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

@Composable
fun PlacementAssessmentScreen(
    state: AppState,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val repository = LocalRepository.current
    val haptic = rememberHaptics()
    val extras = LocalFidelnaColors.current
    var started by remember { mutableStateOf(false) }
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var correct by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<PlacementResult?>(null) }
    val questions = PlacementContent.questions
    val question = questions.getOrNull(index)

    DetailScaffold(
        title = "Placement check",
        subtitle = "A starting point, not a formal exam",
        onBack = onBack,
    ) { _ ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().pageWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            if (!started) {
                item {
                    FidelnaCard {
                        IconBubble(Icons.Filled.Quiz, background = extras.goldSoft, size = 52, iconSize = 24)
                        Spacer(Modifier.height(12.dp))
                        Eyebrow("Placement")
                        Spacer(Modifier.height(5.dp))
                        Text("Find a comfortable start.", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(7.dp))
                        Text(
                            "Twelve questions sample the fidel, vocabulary, copula, possession, negation and reading. Answer what you know; guessing is allowed but will not help you choose a useful level.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        PrimaryButton(
                            text = "Start the check",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                started = true
                                index = 0
                                selected = null
                                correct = 0
                                finished = false
                                result = null
                            },
                        )
                    }
                }
                item {
                    Text(
                        "This is not a certification or a proficiency score. The recommendation can be changed at any time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (!finished && question != null) {
                item {
                    QuizProgressHeader(index = index, total = questions.size, score = correct)
                }
                item {
                    FidelnaCard {
                        Text(question.question.prompt, style = MaterialTheme.typography.titleMedium)
                        question.question.tigrinya?.let {
                            Spacer(Modifier.height(10.dp))
                            ScriptText(it, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                items(question.question.options.size) { optionIndex ->
                    val option = question.question.options[optionIndex]
                    AnswerOption(
                        letter = ('A' + optionIndex).toString(),
                        text = option,
                        onClick = if (selected == null) {
                            {
                                selected = optionIndex
                                if (optionIndex == question.question.correctIndex) {
                                    correct++
                                    haptic(HapticFeedbackType.LongPress)
                                } else {
                                    haptic(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        } else null,
                        revealed = selected != null,
                        isCorrect = optionIndex == question.question.correctIndex,
                        isSelected = optionIndex == selected,
                    )
                }
                if (selected != null) {
                    item {
                        AnswerFeedback(
                            correct = selected == question.question.correctIndex,
                            explanation = question.question.explanation,
                        )
                    }
                    item {
                        PrimaryButton(
                            text = if (index == questions.lastIndex) "See recommendation" else "Next",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (index == questions.lastIndex) {
                                    val computed = PlacementContent.result(correct, questions.size)
                                    result = computed
                                    repository.savePlacementLevel(computed.recommendedLevel.order)
                                    finished = true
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
                val recommendation = result ?: PlacementContent.result(correct, questions.size)
                item {
                    ScoreHero(
                        correct = recommendation.correct,
                        total = recommendation.total,
                        title = "Placement complete",
                        subtitle = "A guide, not a grade. No XP is awarded for placement.",
                        showXp = false,
                    )
                }
                item {
                    FidelnaCard(containerColor = extras.forest, contentColor = extras.onForest, border = false) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Eyebrow("Suggested start", color = extras.gold)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Level ${recommendation.recommendedLevel.order} · ${recommendation.recommendedLevel.title}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = extras.onForest,
                                )
                                Text(
                                    recommendation.recommendedLevel.goal,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extras.onForest.copy(alpha = 0.7f),
                                )
                            }
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = extras.gold)
                        }
                        Spacer(Modifier.height(12.dp))
                        PrimaryButton(
                            text = "Open the learning path",
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = extras.gold,
                            contentColor = extras.forest,
                            onClick = { onNavigate(Destinations.CURRICULUM) },
                        )
                    }
                }
                item {
                    if (state.completedCurriculum.isNotEmpty()) {
                        FidelnaCard {
                            Text("You have already completed lessons", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Your recommendation is a starting suggestion, not a reset. Completed lessons and XP are untouched.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecondaryButton(
                            text = "Retake",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                index = 0
                                selected = null
                                correct = 0
                                finished = false
                                result = null
                                started = true
                            },
                        )
                        SecondaryButton(
                            text = "Learning path",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Destinations.CURRICULUM) },
                        )
                    }
                }
                item {
                    Text(
                        "Placement uses the same conservative, pending-review curriculum. You can ignore the suggestion and start at Level 1.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
