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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PageIntro
import com.lamansami7.fidelna.ui.components.ProgressTrack
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.StreakChip
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun PracticeScreen(
    state: AppState,
    onNavigate: (String) -> Unit,
    onOpenReading: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val nextReading = FidelContent.nextReading(state)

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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        PageIntro(
                            eyebrow = "Practice",
                            title = "Make it stick.",
                            subtitle = "Short, focused drills that turn recognition into recall.",
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    StreakChip(state.streak)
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
                            size = 48,
                            iconSize = 23,
                        )
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Today's challenge", color = extras.gold)
                            Spacer(Modifier.height(3.dp))
                            Text(
                                if (state.daily.challengeClaimed) "Complete — see you tomorrow"
                                else "${FidelContent.dailyTasks.count { FidelContent.dailyProgress(it, state) >= FidelContent.dailyTarget(it, state) }} of 4 tasks done",
                                style = MaterialTheme.typography.titleMedium,
                                color = extras.onForest,
                            )
                            Text(
                                "Four tiny steps. One clear win.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.7f),
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = extras.gold)
                    }
                }
            }

            item {
                SectionHeader("Quick drills")
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PracticeCard(
                            "Recognition", "See it, know it", Icons.Filled.Psychology,
                            extras.sage, null, Modifier.weight(1f),
                        ) { onNavigate(Destinations.RECOGNITION) }
                        PracticeCard(
                            "Flashcards", "${state.flashKnown.size} known", Icons.Filled.Style,
                            extras.goldSoft, null, Modifier.weight(1f),
                        ) { onNavigate(Destinations.FLASHCARDS) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PracticeCard(
                            "Quizzes", "${state.quizAttempts.size} attempted", Icons.Filled.Quiz,
                            extras.goldSoft, null, Modifier.weight(1f),
                        ) { onNavigate(Destinations.QUIZZES) }
                        PracticeCard(
                            "Listening", "${state.listeningSessions} sessions", Icons.Filled.Headphones,
                            extras.sage, null, Modifier.weight(1f),
                        ) { onNavigate(Destinations.LISTENING) }
                    }
                }
            }

            item {
                SectionHeader("Skill studio")
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PracticeCard(
                            "Writing", "Trace the fidel", Icons.Filled.Draw,
                            extras.goldSoft, null, Modifier.weight(1f),
                        ) { onNavigate(Destinations.WRITING) }
                        PracticeCard(
                            "Pronunciation", "Find your voice", Icons.Filled.RecordVoiceOver,
                            extras.sage, null, Modifier.weight(1f),
                        ) { onNavigate(Destinations.PRONUNCIATION) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PracticeCard(
                            "Alphabet", "${state.learnedCharacters.size}/32", Icons.Filled.TextFields,
                            extras.sage, null, Modifier.weight(1f),
                        ) { onNavigate(Destinations.ALPHABET) }
                        PracticeCard(
                            "Vocabulary", "${state.learnedWords.size} words", Icons.Filled.Translate,
                            extras.goldSoft, null, Modifier.weight(1f),
                        ) { onNavigate(Destinations.VOCABULARY) }
                    }
                }
            }

            item {
                SectionHeader("Pick up a thread")
                Spacer(Modifier.height(10.dp))
                FidelnaCard(
                    onClick = {
                        if (nextReading != null) onOpenReading(nextReading.id) else onNavigate(Destinations.READING)
                    },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.MenuBook, background = extras.sage, size = 48, iconSize = 22)
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                nextReading?.title ?: "Revisit a reading lesson",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                nextReading?.subtitle ?: "Choose any story to read again",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.LocalFireDepartment, background = extras.goldSoft, size = 46, iconSize = 22)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Your practice rhythm", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${state.totalMinutes} minutes learned · best streak ${state.bestStreak} days",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    ProgressTrack(progress = state.goalProgress, height = 7)
                }
            }

            item {
                QuotedNote(
                    "Recognition is not the same as recall. When a card feels easy, say the answer before you flip it — that is the rep that counts.",
                )
            }
        }
    }
}

@Composable
private fun PracticeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    background: Color,
    badge: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    FidelnaCard(modifier = modifier, onClick = onClick, padding = PaddingValues(15.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(icon, background = background, size = 42, iconSize = 20)
            Spacer(Modifier.weight(1f))
            if (badge != null) {
                Text(badge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
