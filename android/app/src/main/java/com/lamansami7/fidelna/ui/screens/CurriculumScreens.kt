package com.lamansami7.fidelna.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.data.CurriculumContent
import com.lamansami7.fidelna.data.LearningPlanner
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.CurriculumLevel
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.SyntheticAudioNote
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.ProgressTrack
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.ReviewStatusChip
import com.lamansami7.fidelna.ui.components.SecondaryButton
import com.lamansami7.fidelna.ui.components.ScriptText
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.TagPill
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun CurriculumPathScreen(
    state: AppState,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val next = LearningPlanner.nextCurriculumLesson(state)
    val overall = if (CurriculumContent.lessons.isEmpty()) 0f
    else state.completedCurriculum.size.toFloat() / CurriculumContent.lessons.size

    DetailScaffold(
        title = "Learning path",
        subtitle = "Five levels · real lessons · native review pending",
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
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Your path", color = extras.gold)
                            Spacer(Modifier.height(5.dp))
                            Text(
                                next?.let { "Level ${it.level.order} · ${it.level.title}" } ?: "Curriculum complete",
                                style = MaterialTheme.typography.headlineMedium,
                                color = extras.onForest,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (next != null) next.title else "Keep reviewing and speaking.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.72f),
                            )
                        }
                        Box(
                            Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(extras.gold),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "${(overall * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = extras.forest,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    ProgressTrack(
                        progress = overall,
                        height = 7,
                        color = extras.gold,
                        trackColor = extras.onForest.copy(alpha = 0.16f),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "${state.completedCurriculum.size} of ${CurriculumContent.lessons.size} lessons complete · placement ${state.placementLevel?.let { "Level $it" } ?: "not taken"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = extras.onForest.copy(alpha = 0.65f),
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrimaryButton(
                            text = if (next != null) "Continue" else "Review",
                            modifier = Modifier.weight(1f),
                            containerColor = extras.gold,
                            contentColor = extras.forest,
                            onClick = {
                                if (next != null) onOpenLesson(next.id) else onNavigate(Destinations.REVIEW)
                            },
                        )
                        SecondaryButton(
                            text = "Placement",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Destinations.PLACEMENT) },
                        )
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ReviewStatusChip(com.lamansami7.fidelna.domain.ReviewStatus.PENDING_NATIVE_REVIEW)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Curriculum content is in native review. Audio is synthetic until verified recordings arrive.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            CurriculumLevel.entries.sortedBy { it.order }.forEach { level ->
                item(key = "level_${level.order}") {
                    val lessons = CurriculumContent.lessonsFor(level)
                    val progress = CurriculumContent.levelProgress(level, state.completedCurriculum)
                    FidelnaCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(
                                        if (progress >= 1f) extras.forest else extras.goldSoft,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (progress >= 1f) {
                                    Icon(Icons.Filled.Check, contentDescription = null, tint = extras.gold)
                                } else {
                                    Text("${level.order}", style = MaterialTheme.typography.titleLarge, color = extras.onGoldSoft)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(level.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${level.subtitle} · ${lessons.count { it.id in state.completedCurriculum }}/${lessons.size} lessons",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (state.placementLevel == level.order) {
                                TagPill("Start here", background = extras.gold, foreground = extras.forest)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(level.goal, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        ProgressTrack(progress = progress, height = 6)
                        Spacer(Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            lessons.forEach { lesson ->
                                val done = lesson.id in state.completedCurriculum
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .padding(vertical = 6.dp, horizontal = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        if (done) Icons.Filled.CheckCircle else Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        lesson.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(
                                        "${lesson.minutes} min",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    androidx.compose.material3.IconButton(onClick = { onOpenLesson(lesson.id) }) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Open ${lesson.title}",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                QuotedNote(
                    "Accuracy beats volume. This path starts with ten reviewed-before-production lesson drafts rather than hundreds of unverified pages. A qualified Tigrinya reviewer must approve content before release.",
                    icon = Icons.Filled.MenuBook,
                )
            }
        }
    }
}

@Composable
fun CurriculumLessonScreen(
    lessonId: String,
    state: AppState,
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val lesson = CurriculumContent.lesson(lessonId)
    val repository = com.lamansami7.fidelna.ui.LocalRepository.current
    val haptic = com.lamansami7.fidelna.ui.rememberHaptics()
    val extras = LocalFidelnaColors.current

    DetailScaffold(
        title = lesson?.title ?: "Lesson",
        subtitle = lesson?.let { "Level ${it.level.order} · ${it.level.title}" },
        onBack = onBack,
    ) { _ ->
        if (lesson == null) {
            Column(Modifier.fillMaxSize().padding(24.dp)) {
                Text("This lesson could not be found.", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                SecondaryButton("Back to path", onBack)
            }
            return@DetailScaffold
        }
        val completed = lesson.id in state.completedCurriculum
        var showModelAnswer by remember { mutableStateOf(false) }
        val answers = remember(lesson.id) { mutableStateMapOf<Int, Int>() }
        val allAnswered = answers.size == lesson.questions.size
        val correct = answers.count { (index, answer) -> lesson.questions[index].correctIndex == answer }
        var justCompleted by remember { mutableStateOf(false) }

        LazyColumn(
            modifier = Modifier.fillMaxSize().pageWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                FidelnaCard(containerColor = extras.forest, contentColor = extras.onForest, border = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Level ${lesson.level.order} · ${lesson.level.title}", color = extras.gold)
                            Spacer(Modifier.height(5.dp))
                            Text(lesson.subtitle, style = MaterialTheme.typography.titleMedium, color = extras.onForest)
                            Text(
                                "${lesson.minutes} min · ${lesson.questions.size} knowledge checks",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.7f),
                            )
                        }
                        if (completed) TagPill("Complete", background = extras.gold, foreground = extras.forest)
                    }
                }
            }

            item {
                ReviewStatusChip(lesson.reviewStatus)
                Spacer(Modifier.height(7.dp))
                SyntheticAudioNote(compact = true)
            }

            item {
                FidelnaCard {
                    Text("By the end", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    lesson.objectives.forEach { objective ->
                        Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(objective, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            lesson.sections.forEach { section ->
                item {
                    FidelnaCard {
                        Text(section.heading, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        ScriptText(section.body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                SectionHeader("Examples")
                Spacer(Modifier.height(9.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    lesson.examples.forEach { example ->
                        FidelnaCard(padding = PaddingValues(13.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    ScriptText(example.tigrinya, style = MaterialTheme.typography.titleMedium)
                                    Text(example.transliteration, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(example.english, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                val clip = com.lamansami7.fidelna.data.AudioLibrary.forText(example.tigrinya)
                                if (clip != null) com.lamansami7.fidelna.ui.components.ClipPlayButton(clip)
                            }
                        }
                    }
                }
            }

            item {
                FidelnaCard(containerColor = extras.sage.copy(alpha = 0.55f), border = false) {
                    Text("Practice", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(5.dp))
                    Text(lesson.practice.prompt, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(lesson.practice.hint, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    SecondaryButton(
                        text = if (showModelAnswer) "Hide model answer" else "Show model answer",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showModelAnswer = !showModelAnswer },
                    )
                    if (showModelAnswer) {
                        Spacer(Modifier.height(8.dp))
                        ScriptText(lesson.practice.modelAnswer, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            item {
                SectionHeader("Knowledge check")
                Spacer(Modifier.height(9.dp))
            }

            lesson.questions.forEachIndexed { questionIndex, question ->
                item(key = "q_${question.id}") {
                    val selected = answers[questionIndex]
                    FidelnaCard {
                        Text("Question ${questionIndex + 1} of ${lesson.questions.size}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(5.dp))
                        ScriptText(question.prompt, style = MaterialTheme.typography.titleMedium)
                        question.tigrinya?.let {
                            Spacer(Modifier.height(8.dp))
                            ScriptText(it, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(10.dp))
                        question.options.forEachIndexed { optionIndex, option ->
                            val isSelected = selected == optionIndex
                            val correctOption = question.correctIndex == optionIndex
                            val revealed = selected != null
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            revealed && correctOption -> extras.sage
                                            revealed && isSelected -> MaterialTheme.colorScheme.errorContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        },
                                    )
                                    .clickableIf(selected == null) {
                                        answers[questionIndex] = optionIndex
                                        haptic(
                                            if (optionIndex == question.correctIndex) HapticFeedbackType.LongPress
                                            else HapticFeedbackType.TextHandleMove,
                                        )
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(option, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                if (revealed && (isSelected || correctOption)) {
                                    Icon(
                                        if (correctOption) Icons.Filled.CheckCircle else Icons.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = if (correctOption) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(17.dp),
                                    )
                                }
                            }
                        }
                        if (selected != null) {
                            Spacer(Modifier.height(8.dp))
                            ScriptText(question.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item {
                FidelnaCard {
                    Text("Review", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(7.dp))
                    lesson.reviewPoints.forEach { point ->
                        Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(point, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    lesson.dialectNote?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                if (!completed) {
                    PrimaryButton(
                        text = if (allAnswered) "Complete lesson" else "Answer the checks to complete",
                        enabled = allAnswered,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            repository.completeCurriculumLesson(lesson.id, lesson.title)
                            haptic(HapticFeedbackType.LongPress)
                            justCompleted = true
                        },
                    )
                } else {
                    SecondaryButton(
                        text = if (justCompleted) "Lesson recorded ✓ Next lesson" else "Open next lesson",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val next = CurriculumContent.lessons.firstOrNull {
                                it.id != lesson.id && it.id !in state.completedCurriculum
                            }
                            if (next != null) onOpenLesson(next.id) else onNavigate(Destinations.REVIEW)
                        },
                    )
                }
            }

            item {
                Text(
                    "Content is pending native-speaker review. If a form differs in your region, keep the difference and flag it for review rather than assuming one version is wrong.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun Modifier.clickableIf(enabled: Boolean, onClick: () -> Unit): Modifier =
    if (enabled) this.clickable(onClick = onClick) else this
