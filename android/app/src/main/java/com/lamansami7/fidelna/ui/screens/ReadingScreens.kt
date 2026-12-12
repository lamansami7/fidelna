package com.lamansami7.fidelna.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.ReadingLesson
import com.lamansami7.fidelna.navigation.DetailsPlaceholder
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
import com.lamansami7.fidelna.ui.components.ScriptText
import com.lamansami7.fidelna.ui.components.SecondaryButton
import com.lamansami7.fidelna.ui.components.TagPill
import com.lamansami7.fidelna.ui.rememberHaptics
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun ReadingListScreen(
    state: AppState,
    onBack: () -> Unit,
    onOpenReading: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    DetailScaffold(
        title = "Reading",
        subtitle = "Short lessons with careful glosses",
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
                            Eyebrow("Reading path")
                            Spacer(Modifier.height(5.dp))
                            Text(
                                "${state.completedReadings.size} of ${FidelContent.readings.size} lessons complete",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Start with simple sentences, then grow into real conversations.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconBubble(Icons.Filled.MenuBook, background = extras.goldSoft, size = 52, iconSize = 24)
                    }
                    Spacer(Modifier.height(14.dp))
                    ProgressTrack(
                        progress = state.completedReadings.size.toFloat() / FidelContent.readings.size,
                        height = 7,
                    )
                }
            }

            items(FidelContent.readings, key = { it.id }) { lesson ->
                val completed = lesson.id in state.completedReadings
                FidelnaCard(onClick = { onOpenReading(lesson.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(17.dp))
                                .background(
                                    if (completed) extras.forest
                                    else Color(lesson.accent),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (completed) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = extras.gold, modifier = Modifier.size(24.dp))
                            } else {
                                Text(
                                    "${FidelContent.readings.indexOf(lesson) + 1}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = extras.forest,
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(lesson.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                lesson.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TagPill(lesson.level, background = Color(lesson.accent), foreground = extras.forest)
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    "${lesson.minutes} min · ${lesson.questions.size} questions",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            item {
                QuotedNote(
                    "Read each sentence aloud before checking the translation. Your ear learns the rhythm even when the meaning is still new.",
                    icon = Icons.Filled.VolumeUp,
                )
            }
        }
    }
}

@Composable
fun ReadingLessonScreen(
    lessonId: String,
    state: AppState,
    onBack: () -> Unit,
    onOpenReading: (String) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val lesson = FidelContent.reading(lessonId)
    val repository = LocalRepository.current
    val speech = LocalSpeech.current
    val haptic = rememberHaptics()
    val extras = LocalFidelnaColors.current

    DetailScaffold(
        title = lesson?.title ?: "Reading lesson",
        subtitle = lesson?.level,
        onBack = onBack,
    ) { _ ->
        if (lesson == null) {
            DetailsPlaceholder("That reading lesson could not be found.", onBack)
            return@DetailScaffold
        }
        val completed = lesson.id in state.completedReadings
        var showTranslations by remember(lesson.id) { mutableStateOf(false) }
        val answers = remember(lesson.id) { mutableStateMapOf<Int, Int>() }
        val correctAnswers = answers.count { (index, answer) -> lesson.questions[index].correctIndex == answer }
        val allAnswered = answers.size == lesson.questions.size
        var justCompleted by remember(lesson.id) { mutableStateOf(false) }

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
                            Eyebrow("Reading lesson", color = extras.gold)
                            Spacer(Modifier.height(5.dp))
                            Text(
                                lesson.subtitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = extras.onForest,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "${lesson.minutes} min · ${lesson.paragraphs.size} sentences · ${lesson.questions.size} questions",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.7f),
                            )
                        }
                        if (completed) {
                            TagPill("Completed", background = extras.gold, foreground = extras.forest)
                        }
                    }
                }
            }

            item {
                SyntheticAudioNote()
            }

            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 15.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Show translations",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = showTranslations,
                        onCheckedChange = { showTranslations = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                    )
                }
            }

            items(lesson.paragraphs) { sentence ->
                val index = lesson.paragraphs.indexOf(sentence)
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { speech.speak(sentence.tigrinya, slow = true) }) {
                            Icon(
                                Icons.Filled.VolumeUp,
                                contentDescription = "Listen to sentence",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    FidelText(
                        sentence.tigrinya,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 27.sp, lineHeight = 43.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(sentence.transliteration, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (showTranslations) {
                        Spacer(Modifier.height(7.dp))
                        Text(sentence.english, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    }
                    if (sentence.words.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            sentence.words.forEach { gloss ->
                                Row(
                                    Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    FidelText(
                                        gloss.tigrinya,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        gloss.english,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionTitleBlock("Check your understanding")
            }

            items(lesson.questions.size) { index ->
                val question = lesson.questions[index]
                val selected = answers[index]
                FidelnaCard {
                    Text(
                        "Question ${index + 1} of ${lesson.questions.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(question.prompt, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(12.dp))
                    question.options.forEachIndexed { optionIndex, option ->
                        val isSelected = selected == optionIndex
                        val isCorrect = question.correctIndex == optionIndex
                        val showResult = selected != null
                        val background = when {
                            showResult && isCorrect -> extras.sage
                            showResult && isSelected -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(background)
                                .border(
                                    1.dp,
                                    when {
                                        showResult && isCorrect -> MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                                        showResult && isSelected -> MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
                                        else -> Color.Transparent
                                    },
                                    RoundedCornerShape(13.dp),
                                )
                                .then(
                                    if (selected == null) Modifier.clickable {
                                        answers[index] = optionIndex
                                        haptic(
                                            if (optionIndex == question.correctIndex) HapticFeedbackType.LongPress
                                            else HapticFeedbackType.TextHandleMove,
                                        )
                                    } else Modifier,
                                )
                                .padding(horizontal = 13.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                option,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            if (showResult && isSelected) {
                                Icon(
                                    if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                    if (selected != null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            question.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (allAnswered) {
                item {
                    FidelnaCard(containerColor = extras.sage.copy(alpha = 0.7f), border = false) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "$correctAnswers of ${lesson.questions.size} correct",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    if (correctAnswers == lesson.questions.size) "Beautiful reading. You caught every detail."
                                    else "Good work. Read the sentences once more and the details will settle.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item {
                if (!completed) {
                    PrimaryButton(
                        text = if (allAnswered) "Mark lesson complete" else "Answer the questions to finish",
                        enabled = allAnswered,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            haptic(HapticFeedbackType.LongPress)
                            repository.completeReading(lesson.id, lesson.title)
                            justCompleted = true
                        },
                    )
                } else if (justCompleted) {
                    CelebrationCard(
                        title = "Reading complete",
                        message = "Your reading path grew by one lesson. Keep the streak alive with a short review.",
                        extras = extras,
                    )
                }
            }

            item {
                val next = FidelContent.readings.firstOrNull { it.id != lesson.id && it.id !in state.completedReadings }
                    ?: FidelContent.readings.firstOrNull { it.id != lesson.id }
                if (next != null) {
                    SecondaryButton(
                        text = "Next: ${next.title}",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenReading(next.id) },
                    )
                }
            }

            item {
                SecondaryButton(
                    text = "Explore more reading",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onNavigate(Destinations.READING) },
                )
            }
        }
    }
}

@Composable
private fun SectionTitleBlock(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 10.dp),
    )
}

@Composable
fun CelebrationCard(title: String, message: String, extras: com.lamansami7.fidelna.ui.theme.FidelnaExtraColors) {
    FidelnaCard(containerColor = extras.forest, contentColor = extras.onForest, border = false) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = extras.gold)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = extras.onForest)
                Text(message, style = MaterialTheme.typography.bodySmall, color = extras.onForest.copy(alpha = 0.72f))
            }
        }
    }
}
