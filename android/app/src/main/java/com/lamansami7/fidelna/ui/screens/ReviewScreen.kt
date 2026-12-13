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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.data.CurriculumContent
import com.lamansami7.fidelna.data.LearningPlanner
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.ProgressMath
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.ScriptText
import com.lamansami7.fidelna.ui.components.SecondaryButton
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.TagPill
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun ReviewScreen(
    state: AppState,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val today = ProgressMath.dayKey(System.currentTimeMillis())
    val due = LearningPlanner.dueCardWords(state, today)
    val weak = LearningPlanner.weakQuizzes(state)
    val nextLesson = LearningPlanner.nextCurriculumLesson(state)
    val extras = LocalFidelnaColors.current
    val plan = LearningPlanner.recommendations(state, today)

    DetailScaffold(
        title = "Smart review",
        subtitle = "What actually needs your attention",
        onBack = onBack,
    ) { _ ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().pageWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                FidelnaCard(containerColor = extras.forest, contentColor = extras.onForest, border = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Today's review", color = extras.gold)
                            Spacer(Modifier.height(5.dp))
                            Text(
                                when {
                                    due.isNotEmpty() -> "${due.size} cards are due"
                                    weak.isNotEmpty() -> "${weak.size} weak ${if (weak.size == 1) "topic" else "topics"}"
                                    else -> "Nothing overdue. Build forward."
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = extras.onForest,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "A short mixed review is generated from your due cards, unfinished fidel and weaker quizzes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.7f),
                            )
                        }
                        IconBubble(Icons.Filled.AutoAwesome, tint = extras.forest, background = extras.gold, size = 50, iconSize = 24)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrimaryButton(
                            text = "Review due cards",
                            icon = Icons.Filled.Style,
                            modifier = Modifier.weight(1f),
                            containerColor = extras.gold,
                            contentColor = extras.forest,
                            onClick = { onNavigate(Destinations.FLASHCARDS_DUE) },
                        )
                        SecondaryButton(
                            text = "Mixed quiz",
                            icon = Icons.Filled.Quiz,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Destinations.quiz("review")) },
                        )
                    }
                }
            }

            item {
                SectionHeader("Due now", subtitle = "${due.size} vocabulary cards")
                Spacer(Modifier.height(9.dp))
                if (due.isEmpty()) {
                    FidelnaCard {
                        Text(
                            "No reviewed vocabulary is due. New cards become due after one day, then three, seven, fourteen and thirty days when recalled.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        due.take(8).forEach { word ->
                            FidelnaCard(padding = PaddingValues(13.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ScriptText(
                                        word.tigrinya,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(word.english, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            "box ${state.cardBoxes[word.id] ?: 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader("Weak topics", subtitle = "Based on your own quiz history")
                Spacer(Modifier.height(9.dp))
                if (weak.isEmpty()) {
                    FidelnaCard {
                        Text(
                            "No quiz is below 70% so far. Keep moving through the curriculum and speak aloud.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        weak.forEach { quiz ->
                            FidelnaCard(onClick = { onNavigate(Destinations.quiz(quiz.id)) }) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconBubble(Icons.Filled.TrackChanges, background = extras.goldSoft, size = 40, iconSize = 19)
                                    Spacer(Modifier.width(11.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(quiz.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Best ${state.quizBest[quiz.id] ?: 0}% · ${state.quizAttempts[quiz.id] ?: 0} attempts",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    TagPill("Retry", background = extras.sage, foreground = extras.onSage)
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader("Recommended next")
                Spacer(Modifier.height(9.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    plan.forEach { recommendation ->
                        FidelnaCard(
                            onClick = {
                                onNavigate(
                                    if (recommendation.route == "review") Destinations.FLASHCARDS_DUE
                                    else recommendation.route,
                                )
                            },
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(recommendation.title, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        recommendation.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    recommendation.cta,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            item {
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.MenuBook, background = extras.sage, size = 42, iconSize = 20)
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Next lesson", style = MaterialTheme.typography.titleSmall)
                            Text(
                                nextLesson?.title ?: "Curriculum review",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        SecondaryButton(
                            text = "Open",
                            onClick = {
                                if (nextLesson != null) onNavigate(Destinations.curriculumLesson(nextLesson.id))
                                else onNavigate(Destinations.CURRICULUM)
                            },
                        )
                    }
                }
            }

            item {
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.CalendarMonth, background = extras.goldSoft, size = 42, iconSize = 20)
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Daily challenge", style = MaterialTheme.typography.titleSmall)
                            Text(
                                if (state.daily.challengeClaimed) "Complete for today" else "Complete the four small tasks",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        SecondaryButton(
                            text = "Open",
                            onClick = { onNavigate(Destinations.CHALLENGE) },
                        )
                    }
                }
            }

            item {
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.Style, background = extras.goldSoft, size = 42, iconSize = 20)
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Flashcard deck", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${state.flashKnown.size} known · ${state.flashReview.size} to revisit",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        SecondaryButton(
                            text = "Open",
                            onClick = { onNavigate(Destinations.FLASHCARDS) },
                        )
                    }
                }
            }

            item {
                QuotedNote(
                    "This is a transparent review model: the app shows why an item is due. It does not hide a proprietary “mastery score” or pretend that XP equals fluency.",
                    icon = Icons.Filled.AutoAwesome,
                )
            }
        }
    }
}
