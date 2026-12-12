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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.data.LearningPlanner
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.ProgressMath
import com.lamansami7.fidelna.domain.Quiz
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.DetailsPlaceholder
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.FidelText
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.components.AnswerFeedback
import com.lamansami7.fidelna.ui.components.AnswerOption
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PageIntro
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.QuizProgressHeader
import com.lamansami7.fidelna.ui.components.ScoreHero
import com.lamansami7.fidelna.ui.components.ScriptText
import com.lamansami7.fidelna.ui.components.SecondaryButton
import com.lamansami7.fidelna.ui.components.TagPill
import com.lamansami7.fidelna.ui.rememberHaptics
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun QuizHubScreen(
    state: AppState,
    onBack: () -> Unit,
    onStartQuiz: (String) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val attempted = FidelContent.quizzes.count { (state.quizAttempts[it.id] ?: 0) > 0 }
    val average = if (attempted == 0) 0 else {
        val scores = FidelContent.quizzes.mapNotNull { state.quizBest[it.id] }
        if (scores.isEmpty()) 0 else scores.sum() / scores.size
    }
    DetailScaffold(
        title = "Quizzes",
        subtitle = "Check what you know",
        onBack = onBack,
    ) { _ ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .pageWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Your quiz record")
                            Spacer(Modifier.height(5.dp))
                            Text(
                                if (attempted == 0) "Ready when you are" else "$attempted quizzes attempted",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                if (attempted == 0) "Every quiz gives an explanation, right or wrong."
                                else "Average best score: $average%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Box(
                            Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(extras.goldSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = null, tint = extras.forest)
                        }
                    }
                }
            }

            items(FidelContent.quizzes, key = { it.id }) { quiz ->
                QuizCard(
                    quiz = quiz,
                    best = state.quizBest[quiz.id],
                    attempts = state.quizAttempts[quiz.id] ?: 0,
                    onClick = { onStartQuiz(quiz.id) },
                )
            }

            item {
                FidelnaCard(onClick = { onNavigate(Destinations.RECOGNITION) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.Psychology, background = extras.sage, size = 46, iconSize = 22)
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Character recognition", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "A focused drill for seeing a character and knowing its sound.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                FidelnaCard(containerColor = extras.sage.copy(alpha = 0.55f), border = false) {
                    Text("How scoring works", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "Each correct answer earns XP. Your best percentage is saved for every quiz, and every question comes with a short explanation so a mistake teaches you something.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizCard(quiz: Quiz, best: Int?, attempts: Int, onClick: () -> Unit) {
    val extras = LocalFidelnaColors.current
    FidelnaCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(quiz.accent)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (quiz.category == "Reading") Icons.Filled.CheckCircle else Icons.Filled.Quiz,
                    contentDescription = null,
                    tint = extras.forest,
                    modifier = Modifier.size(23.dp),
                )
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(quiz.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    quiz.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (best != null) {
                Column(horizontalAlignment = Alignment.End) {
                    Text("$best%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text("best", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            TagPill(quiz.category, background = Color(quiz.accent), foreground = extras.forest)
            Spacer(Modifier.width(8.dp))
            Text(
                "${quiz.questions.size} questions · ${quiz.minutes} min",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.weight(1f))
            if (attempts > 0) {
                Text(
                    "$attempts ${if (attempts == 1) "attempt" else "attempts"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun QuizRunnerScreen(
    quizId: String,
    state: AppState,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val today = ProgressMath.dayKey(System.currentTimeMillis())
    val quiz = remember(quizId) {
        FidelContent.quiz(quizId) ?: if (quizId == "review") LearningPlanner.reviewQuiz(state, today) else null
    }
    if (quiz == null) {
        DetailScaffold(title = "Quiz", onBack = onBack) { _ ->
            DetailsPlaceholder("That quiz could not be found.", onBack)
        }
        return
    }
    val repository = LocalRepository.current
    val haptic = rememberHaptics()
    val extras = LocalFidelnaColors.current

    var index by remember(quiz.id) { mutableIntStateOf(0) }
    var selected by remember(quiz.id) { mutableStateOf<Int?>(null) }
    var correctCount by remember(quiz.id) { mutableIntStateOf(0) }
    var finished by remember(quiz.id) { mutableStateOf(false) }
    val answers = remember(quiz.id) { mutableStateListOf<Int>() }
    val question = quiz.questions[index]

    DetailScaffold(
        title = quiz.title,
        subtitle = if (finished) "Results" else "Question ${index + 1} of ${quiz.questions.size}",
        onBack = onBack,
    ) { _ ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .pageWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (!finished) {
                item {
                    QuizProgressHeader(index = index, total = quiz.questions.size, score = correctCount)
                }
                item {
                    FidelnaCard {
                        Text(
                            question.prompt,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (question.tigrinya != null) {
                            Spacer(Modifier.height(16.dp))
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(extras.goldSoft.copy(alpha = 0.5f))
                                    .padding(vertical = 22.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                FidelText(
                                    question.tigrinya,
                                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 56.sp, lineHeight = 68.sp),
                                    color = extras.forest,
                                )
                            }
                        }
                    }
                }
                items(question.options.size) { optionIndex ->
                    val option = question.options[optionIndex]
                    AnswerOption(
                        letter = ('A' + optionIndex).toString(),
                        text = option,
                        onClick = if (selected == null) {
                            {
                                selected = optionIndex
                                answers.add(optionIndex)
                                if (optionIndex == question.correctIndex) {
                                    correctCount++
                                    haptic(HapticFeedbackType.LongPress)
                                } else {
                                    haptic(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        } else null,
                        revealed = selected != null,
                        isCorrect = optionIndex == question.correctIndex,
                        isSelected = optionIndex == selected,
                    )
                }
                if (selected != null) {
                    item {
                        AnswerFeedback(
                            correct = selected == question.correctIndex,
                            explanation = question.explanation,
                        )
                    }
                    item {
                        PrimaryButton(
                            text = if (index == quiz.questions.lastIndex) "See results" else "Next question",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (index == quiz.questions.lastIndex) {
                                    finished = true
                                    repository.recordQuiz(quiz.id, quiz.title, correctCount, quiz.questions.size)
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
                        total = quiz.questions.size,
                        title = "Quiz complete",
                        subtitle = if (correctCount == quiz.questions.size) "A perfect run. Your best score is saved." else "Review the explanations below, then try again.",
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecondaryButton(
                            text = "All quizzes",
                            modifier = Modifier.weight(1f),
                            onClick = onBack,
                        )
                        PrimaryButton(
                            text = "Try again",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                index = 0
                                selected = null
                                correctCount = 0
                                answers.clear()
                                finished = false
                            },
                        )
                    }
                }
                item {
                    Text("Review", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                }
                items(quiz.questions.size) { questionIndex ->
                    val q = quiz.questions[questionIndex]
                    val answer = answers.getOrNull(questionIndex)
                    val isCorrect = answer == q.correctIndex
                    FidelnaCard {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(q.prompt, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                if (q.tigrinya != null) {
                                    Spacer(Modifier.height(4.dp))
                                    FidelText(q.tigrinya, style = MaterialTheme.typography.headlineSmall)
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Your answer: ${answer?.let { q.options.getOrNull(it) } ?: "—"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                )
                                if (!isCorrect) {
                                    Text(
                                        "Correct: ${q.options[q.correctIndex]}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Spacer(Modifier.height(5.dp))
                                ScriptText(q.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                item {
                    SecondaryButton(
                        text = "Practise more",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onNavigate(Destinations.PRACTICE) },
                    )
                }
            }
        }
    }
}
