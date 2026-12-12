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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.DailyTaskDef
import com.lamansami7.fidelna.domain.ProgressMath
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.ProgressRing
import com.lamansami7.fidelna.ui.components.ProgressTrack
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.StreakChip
import com.lamansami7.fidelna.ui.formatDay
import com.lamansami7.fidelna.ui.rememberHaptics
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun DailyChallengeScreen(
    state: AppState,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val repository = LocalRepository.current
    val haptic = rememberHaptics()
    var claimedNow by remember { mutableStateOf(state.daily.challengeClaimed) }
    val completedTasks = FidelContent.dailyTasks.count {
        FidelContent.dailyProgress(it, state) >= FidelContent.dailyTarget(it, state)
    }
    val allDone = FidelContent.dailyComplete(state)
    val alreadyClaimed = state.daily.challengeClaimed

    DetailScaffold(
        title = "Daily challenge",
        subtitle = formatDay(state.daily.dayKey),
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
                            Eyebrow("Today's four", color = extras.gold)
                            Spacer(Modifier.height(5.dp))
                            Text(
                                if (alreadyClaimed) "Challenge complete" else if (allDone) "All four done" else "One small win at a time",
                                style = MaterialTheme.typography.headlineMedium,
                                color = extras.onForest,
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                "$completedTasks of 4 tasks complete",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.7f),
                            )
                            Spacer(Modifier.height(12.dp))
                            StreakChip(state.streak)
                        }
                        ProgressRing(
                            progress = completedTasks / 4f,
                            size = 92,
                            stroke = 8,
                            color = extras.gold,
                            trackColor = extras.onForest.copy(alpha = 0.16f),
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$completedTasks/4", style = MaterialTheme.typography.titleLarge, color = extras.onForest)
                                Text("tasks", style = MaterialTheme.typography.labelSmall, color = extras.onForest.copy(alpha = 0.6f))
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    if (alreadyClaimed || claimedNow) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = extras.gold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Reward claimed. Come back tomorrow for a fresh challenge.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest,
                            )
                        }
                    } else {
                        PrimaryButton(
                            text = if (allDone) "Claim ${ProgressMath.DAILY_CHALLENGE_XP} XP" else "Complete all four to claim",
                            enabled = allDone,
                            modifier = Modifier.fillMaxWidth(),
                            icon = Icons.Filled.EmojiEvents,
                            containerColor = extras.gold,
                            contentColor = extras.forest,
                            onClick = {
                                if (repository.claimDailyChallenge()) {
                                    claimedNow = true
                                    haptic(HapticFeedbackType.LongPress)
                                }
                            },
                        )
                    }
                }
            }

            item {
                SectionHeader("Your tasks")
            }

            FidelContent.dailyTasks.forEach { task ->
                item(key = task.id) {
                    DailyTaskCard(
                        task = task,
                        progress = FidelContent.dailyProgress(task, state),
                        target = FidelContent.dailyTarget(task, state),
                        onClick = { onNavigate(task.route) },
                    )
                }
            }

            item {
                SectionHeader("Streak calendar", subtitle = "The last two weeks")
                Spacer(Modifier.height(12.dp))
                FidelnaCard {
                    val today = ProgressMath.dayKey(System.currentTimeMillis())
                    val days = (13 downTo 0).map { ProgressMath.offsetDayKey(today, -it) }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        days.forEach { day ->
                            val minutes = state.weeklyMinutes[day] ?: 0
                            val isToday = day == today
                            Column(
                                Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(38.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(
                                            when {
                                                minutes >= state.dailyGoalMinutes -> extras.forest
                                                minutes > 0 -> extras.sage
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            },
                                        )
                                        .then(
                                            if (isToday) Modifier.background(extras.gold.copy(alpha = 0.22f)) else Modifier,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (minutes > 0) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = if (minutes >= state.dailyGoalMinutes) extras.gold else extras.onSage,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    ProgressMath.shortWeekday(day),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "A filled square means you studied that day. Darker means you met your goal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.CalendarMonth, background = extras.goldSoft, size = 46, iconSize = 22)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Why a daily challenge?", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Short daily reps build the habit that makes everything else easier.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item {
                QuotedNote(
                    "Missed a day? No guilt. Your best streak is still recorded, and today is a perfectly good day to begin again.",
                )
            }
        }
    }
}

@Composable
private fun DailyTaskCard(
    task: DailyTaskDef,
    progress: Int,
    target: Int,
    onClick: () -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val done = progress >= target
    val icon: ImageVector = when (task.id) {
        "characters" -> Icons.Filled.TextFields
        "quiz" -> Icons.Filled.Quiz
        "flashcards" -> Icons.Filled.Style
        else -> Icons.Filled.Timer
    }
    FidelnaCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(
                icon,
                background = if (done) extras.sage else MaterialTheme.colorScheme.surfaceVariant,
                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                size = 46,
                iconSize = 22,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(task.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    task.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (done) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Complete", tint = MaterialTheme.colorScheme.primary)
            } else {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(12.dp))
        ProgressTrack(
            progress = if (target == 0) 1f else (progress.toFloat() / target).coerceIn(0f, 1f),
            height = 6,
            color = if (done) MaterialTheme.colorScheme.primary else extras.gold,
        )
        Spacer(Modifier.height(5.dp))
        Text(
            "${progress.coerceAtMost(target)} of $target",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End,
        )
    }
}
