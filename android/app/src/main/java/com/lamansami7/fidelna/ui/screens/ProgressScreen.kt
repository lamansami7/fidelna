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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.ProgressMath
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.AchievementMedallion
import com.lamansami7.fidelna.ui.components.CharacterMasteryGrid
import com.lamansami7.fidelna.ui.components.EmptyState
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.PageIntro
import com.lamansami7.fidelna.ui.components.ProgressTrack
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.SkillProgressRows
import com.lamansami7.fidelna.ui.components.StatBlock
import com.lamansami7.fidelna.ui.components.WeeklyBars
import com.lamansami7.fidelna.ui.formatMinutes
import com.lamansami7.fidelna.ui.relativeActivity
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun ProgressScreen(
    state: AppState,
    onNavigate: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val achievementsUnlocked = state.achievementsUnlocked.size
    val thisWeek = ProgressMath.weekDayKeys(ProgressMath.dayKey(System.currentTimeMillis()))
        .sumOf { state.weeklyMinutes[it] ?: 0 }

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
                    eyebrow = "Progress",
                    title = "Your learning, in numbers.",
                    subtitle = "A clear view of the work you have put in — and what is growing.",
                )
            }

            item {
                FidelnaCard(containerColor = extras.forest, contentColor = extras.onForest, border = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(66.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(extras.gold),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "${state.level}",
                                style = MaterialTheme.typography.headlineLarge,
                                color = extras.forest,
                            )
                        }
                        Spacer(Modifier.width(15.dp))
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Level", color = extras.gold)
                            Spacer(Modifier.height(3.dp))
                            Text(
                                when {
                                    state.level < 3 -> "Curious beginner"
                                    state.level < 5 -> "Fidel explorer"
                                    state.level < 8 -> "Steady learner"
                                    else -> "Tigrinya traveller"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = extras.onForest,
                            )
                            Text(
                                "${state.xp} XP total · ${state.xpIntoLevel}/${ProgressMath.XP_PER_LEVEL} to next level",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.7f),
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    ProgressTrack(
                        progress = state.levelProgress,
                        height = 7,
                        color = extras.gold,
                        trackColor = extras.onForest.copy(alpha = 0.15f),
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        value = formatMinutes(state.totalMinutes),
                        label = "Time learned",
                        icon = Icons.Filled.Timer,
                        accent = extras.terracotta,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        value = "${state.streak} d",
                        label = "Current streak",
                        icon = Icons.Filled.LocalFireDepartment,
                        accent = extras.gold,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        value = "${state.learnedCharacters.size}/${FidelContent.letters.size}",
                        label = "Fidel learned",
                        icon = Icons.Filled.Star,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        value = "${state.learnedWords.size}",
                        label = "Words saved",
                        icon = Icons.Filled.CheckCircle,
                        accent = extras.terracotta,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        value = "$achievementsUnlocked",
                        label = "Achievements",
                        icon = Icons.Filled.EmojiEvents,
                        accent = extras.gold,
                        modifier = Modifier.weight(1f),
                    )
                    StatCard(
                        value = "${state.quizBest.values.maxOrNull() ?: 0}%",
                        label = "Best quiz",
                        icon = Icons.Filled.Insights,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                FidelnaCard {
                    SectionHeader("This week", subtitle = "$thisWeek minutes in the last seven days")
                    Spacer(Modifier.height(14.dp))
                    WeeklyBars(state)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Daily goal: ${state.dailyGoalMinutes} min · best streak ${state.bestStreak} days",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                FidelnaCard {
                    SectionHeader("Skill journey", subtitle = "Where your practice is landing")
                    Spacer(Modifier.height(16.dp))
                    SkillProgressRows(state)
                }
            }

            item {
                FidelnaCard {
                    SectionHeader("Fidel mastery", subtitle = "Every tile you have learned")
                    Spacer(Modifier.height(14.dp))
                    CharacterMasteryGrid(state)
                }
            }

            item {
                SectionHeader("Quiz history", actionLabel = "Quizzes", onAction = { onNavigate(Destinations.QUIZZES) })
                Spacer(Modifier.height(12.dp))
                val attempted = FidelContent.quizzes.filter { (state.quizAttempts[it.id] ?: 0) > 0 }
                if (attempted.isEmpty()) {
                    FidelnaCard {
                        EmptyState(
                            icon = Icons.Filled.Insights,
                            title = "No quiz scores yet",
                            message = "A short quiz is a friendly way to see what has stuck.",
                            actionLabel = "Try a quiz",
                            onAction = { onNavigate(Destinations.QUIZZES) },
                        )
                    }
                } else {
                    FidelnaCard {
                        attempted.forEachIndexed { index, quiz ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(quiz.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        "${state.quizAttempts[quiz.id]} attempts",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    "${state.quizBest[quiz.id] ?: 0}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            if (index != attempted.lastIndex) Spacer(Modifier.height(12.dp))
                        }
                    }
                }
            }

            item {
                SectionHeader("Recent activity")
                Spacer(Modifier.height(12.dp))
                if (state.recentActivity.isEmpty()) {
                    FidelnaCard {
                        EmptyState(
                            icon = Icons.Filled.CheckCircle,
                            title = "Your story starts here",
                            message = "Finish a character lesson or a quiz and it will appear here.",
                            actionLabel = "Start learning",
                            onAction = { onNavigate(Destinations.LEARN) },
                        )
                    }
                } else {
                    FidelnaCard {
                        state.recentActivity.take(6).forEachIndexed { index, event ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(extras.gold),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(event.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        event.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    relativeActivity(event.timestamp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (index != state.recentActivity.take(6).lastIndex) Spacer(Modifier.height(12.dp))
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FidelnaCard(modifier = Modifier.weight(1f), onClick = { onNavigate(Destinations.ACHIEVEMENTS) }) {
                        AchievementMedallion("star", unlocked = true, size = 42)
                        Spacer(Modifier.height(10.dp))
                        Text("Achievements", style = MaterialTheme.typography.titleSmall)
                        Text("View rewards", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FidelnaCard(modifier = Modifier.weight(1f), onClick = { onNavigate(Destinations.SETTINGS) }) {
                        Box(
                            Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Settings", style = MaterialTheme.typography.titleSmall)
                        Text("Tune your app", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    value: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    FidelnaCard(modifier = modifier, padding = PaddingValues(15.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.width(9.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
        }
        Spacer(Modifier.height(7.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
