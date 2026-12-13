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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.data.CurriculumContent
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.data.LearningPlanner
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.FidelText
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PageIntro
import com.lamansami7.fidelna.ui.components.ProgressTrack
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.ScriptText
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.TagPill
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun LearnScreen(
    state: AppState,
    onNavigate: (String) -> Unit,
    onOpenReading: (String) -> Unit,
    onOpenCharacter: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val nextLesson = LearningPlanner.nextCurriculumLesson(state)
    val overall = (
        state.learnedCharacters.size.toFloat() / FidelContent.letters.size +
            state.completedReadings.size.toFloat() / FidelContent.readings.size +
            state.learnedWords.size.toFloat() / FidelContent.vocabulary.size
        ) / 3f

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .pageWidth()
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                PageIntro(
                    eyebrow = "Learn",
                    title = "Build your foundation.",
                    subtitle = "The fidel, everyday words and real reading — in the order that makes sense.",
                )
            }

            item {
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Your path")
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "You're ${((overall * 100).toInt()).coerceIn(0, 100)}% along the beginner path",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = extras.goldSoft,
                            modifier = Modifier.size(52.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "${((overall * 100).toInt()).coerceIn(0, 100)}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extras.forest,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    ProgressTrack(progress = overall, height = 8)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        MiniStat("${state.learnedCharacters.size}", "characters", Modifier.weight(1f))
                        MiniStat("${state.learnedWords.size}", "words", Modifier.weight(1f))
                        MiniStat("${state.completedReadings.size}", "readings", Modifier.weight(1f))
                        MiniStat("Lv ${state.level}", "level", Modifier.weight(1f))
                    }
                }
            }

            item {
                FidelnaCard(onClick = { onNavigate(Destinations.CURRICULUM) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.MenuBook, background = extras.goldSoft, size = 46, iconSize = 22)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Structured path")
                            Spacer(Modifier.height(3.dp))
                            Text(
                                nextLesson?.let { "Level ${it.level.order} · ${it.title}" } ?: "Review the curriculum",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                "${state.completedCurriculum.size} of ${CurriculumContent.lessons.size} lessons · ${nextLesson?.level?.subtitle ?: "keep growing"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(11.dp))
                    ProgressTrack(
                        progress = state.completedCurriculum.size.toFloat() / CurriculumContent.lessons.size,
                        height = 6,
                    )
                }
            }

            item {
                SectionHeader("The writing system", subtitle = "32 letters · seven vowel orders")
                Spacer(Modifier.height(12.dp))
                FidelnaCard(onClick = { onNavigate(Destinations.ALPHABET) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("The fidel", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "${state.learnedCharacters.size} of ${FidelContent.letters.size} characters learned",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconBubble(Icons.Filled.TextFields, background = extras.sage, size = 44, iconSize = 21)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        FidelContent.letters.take(7).forEachIndexed { index, letter ->
                            val learned = letter.id in state.learnedCharacters
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(if (learned) extras.forest else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center,
                            ) {
                                FidelText(
                                    letter.base,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (learned) extras.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    ProgressTrack(progress = state.learnedCharacters.size.toFloat() / FidelContent.letters.size, height = 6)
                }
            }

            item {
                SectionHeader("Skills & practice")
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PathCard(
                            "Vocabulary", "${state.learnedWords.size} of ${FidelContent.vocabulary.size} words",
                            Icons.Filled.Translate, extras.sage, Modifier.weight(1f),
                        ) { onNavigate(Destinations.VOCABULARY) }
                        PathCard(
                            "Reading", "${state.completedReadings.size} of ${FidelContent.readings.size} lessons",
                            Icons.Filled.MenuBook, extras.goldSoft, Modifier.weight(1f),
                        ) { onNavigate(Destinations.READING) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PathCard(
                            "Writing", "${state.writingPractices.size} characters traced",
                            Icons.Filled.Draw, extras.goldSoft, Modifier.weight(1f),
                        ) { onNavigate(Destinations.WRITING) }
                        PathCard(
                            "Listening", "${state.listeningSessions} sessions",
                            Icons.Filled.Headphones, extras.sage, Modifier.weight(1f),
                        ) { onNavigate(Destinations.LISTENING) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PathCard(
                            "Pronunciation", "${state.pronunciationSessions} sessions",
                            Icons.Filled.RecordVoiceOver, extras.sage, Modifier.weight(1f),
                        ) { onNavigate(Destinations.PRONUNCIATION) }
                        PathCard(
                            "Recognition", "Quick recall",
                            Icons.Filled.Psychology, extras.goldSoft, Modifier.weight(1f),
                        ) { onNavigate(Destinations.RECOGNITION) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PathCard(
                            "Flashcards", "${state.flashKnown.size} known",
                            Icons.Filled.Style, extras.goldSoft, Modifier.weight(1f),
                        ) { onNavigate(Destinations.FLASHCARDS) }
                        PathCard(
                            "Quizzes", "${state.quizAttempts.size} attempted",
                            Icons.Filled.Quiz, extras.sage, Modifier.weight(1f),
                        ) { onNavigate(Destinations.QUIZZES) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PathCard(
                            "Conversations", "${state.completedConversations.size} practised",
                            Icons.Filled.Mic, extras.sage, Modifier.weight(1f),
                        ) { onNavigate(Destinations.CONVERSATIONS) }
                        PathCard(
                            "Audio library", "Native-pending catalogue",
                            Icons.Filled.Headphones, extras.goldSoft, Modifier.weight(1f),
                        ) { onNavigate(Destinations.AUDIO) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PathCard(
                            "Smart review", "Due cards & weak topics",
                            Icons.Filled.TrackChanges, extras.goldSoft, Modifier.weight(1f),
                        ) { onNavigate(Destinations.REVIEW) }
                        PathCard(
                            "Practice hub", "Drills in one place",
                            Icons.Filled.MenuBook, extras.sage, Modifier.weight(1f),
                        ) { onNavigate(Destinations.PRACTICE) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PathCard(
                            "Dialects", "Eritrean default",
                            Icons.Filled.Language, extras.sage, Modifier.weight(1f),
                        ) { onNavigate(Destinations.DIALECTS) }
                        PathCard(
                            "Offline audio", "What works offline",
                            Icons.Filled.CloudDownload, extras.goldSoft, Modifier.weight(1f),
                        ) { onNavigate(Destinations.DOWNLOADS) }
                    }
                }
            }

            item {
                SectionHeader(
                    "Reading lessons",
                    actionLabel = "See all",
                    onAction = { onNavigate(Destinations.READING) },
                )
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FidelContent.readings.take(2).forEachIndexed { index, lesson ->
                        FidelnaCard(onClick = { onOpenReading(lesson.id) }, padding = PaddingValues(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(if (index == 0) extras.sage else extras.goldSoft),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (lesson.id in state.completedReadings) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = extras.forest, modifier = Modifier.size(21.dp))
                                    } else {
                                        Text("${index + 1}", style = MaterialTheme.typography.titleMedium, color = extras.forest)
                                    }
                                }
                                Spacer(Modifier.width(13.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(lesson.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        "${lesson.level} · ${lesson.minutes} min",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (lesson.id in state.completedReadings) {
                                    TagPill("Done", background = extras.sage, foreground = extras.onSage)
                                } else {
                                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader("Fidel spotlight")
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FidelContent.letters.take(4).forEach { letter ->
                        FidelnaCard(
                            modifier = Modifier.weight(1f),
                            onClick = { onOpenCharacter(letter.id) },
                            padding = PaddingValues(12.dp),
                        ) {
                            FidelText(letter.base, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                letter.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            item {
                FidelnaCard(
                    containerColor = extras.forest,
                    contentColor = extras.onForest,
                    border = false,
                    onClick = { onNavigate(Destinations.CHALLENGE) },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(
                            Icons.Filled.CalendarMonth,
                            tint = extras.forest,
                            background = extras.gold,
                            size = 46,
                            iconSize = 22,
                        )
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Daily challenge", style = MaterialTheme.typography.titleMedium, color = extras.onForest)
                            Text(
                                if (state.daily.challengeClaimed) "Completed today — well done"
                                else "Four small tasks. One satisfying tick.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.7f),
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = extras.gold)
                    }
                }
            }

            item {
                QuotedNote(
                    "Tip: finish a lesson, then close the app and come back. Every step is saved automatically.",
                )
            }
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PathCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    background: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    FidelnaCard(modifier = modifier, onClick = onClick, padding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(icon, background = background, size = 40, iconSize = 19)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.height(11.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
