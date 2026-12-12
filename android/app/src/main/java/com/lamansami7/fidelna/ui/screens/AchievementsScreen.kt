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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AchievementDef
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.AchievementMedallion
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.ProgressRing
import com.lamansami7.fidelna.ui.components.ProgressTrack
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.TagPill
import com.lamansami7.fidelna.ui.formatDay
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun AchievementsScreen(
    state: AppState,
    onBack: () -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val unlocked = FidelContent.achievements.filter { it.id in state.achievementsUnlocked }
    val locked = FidelContent.achievements.filter { it.id !in state.achievementsUnlocked }
        .sortedByDescending { achievement ->
            val progress = achievement.progress(state).coerceAtMost(achievement.target)
            progress.toFloat() / achievement.target
        }
    val ordered = unlocked + locked
    val totalXp = unlocked.sumOf { it.xp }

    DetailScaffold(
        title = "Achievements",
        subtitle = "${unlocked.size} of ${FidelContent.achievements.size} unlocked",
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
                FidelnaCard(containerColor = extras.forest, contentColor = extras.onForest, border = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Rewards", color = extras.gold)
                            Spacer(Modifier.height(5.dp))
                            Text(
                                when {
                                    unlocked.isEmpty() -> "Your first reward is close."
                                    unlocked.size < 5 -> "A good beginning."
                                    unlocked.size < 12 -> "You're collecting moments."
                                    else -> "A shelf to be proud of."
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = extras.onForest,
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                "${unlocked.size} unlocked · $totalXp bonus XP earned",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.7f),
                            )
                        }
                        ProgressRing(
                            progress = unlocked.size.toFloat() / FidelContent.achievements.size,
                            size = 88,
                            stroke = 8,
                            color = extras.gold,
                            trackColor = extras.onForest.copy(alpha = 0.15f),
                        ) {
                            Text(
                                "${unlocked.size}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = extras.onForest,
                            )
                        }
                    }
                }
            }

            if (locked.isNotEmpty()) {
                item {
                    FidelnaCard(containerColor = extras.goldSoft.copy(alpha = 0.35f), border = false) {
                        val next = locked.first()
                        val progress = next.progress(state).coerceAtMost(next.target)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AchievementMedallion(next.iconName, unlocked = false, size = 48)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Next reward", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(next.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.height(6.dp))
                                ProgressTrack(progress = progress.toFloat() / next.target, height = 6)
                                Text(
                                    "$progress of ${next.target}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader("All achievements", subtitle = "Unlocked and still ahead")
            }

            items(ordered, key = { it.id }) { achievement ->
                val isUnlocked = achievement.id in state.achievementsUnlocked
                AchievementRow(achievement, state, isUnlocked)
            }

            item {
                QuotedNote(
                    "Achievements are a record of practice, not a measure of talent. The quiet reps are the ones that change how you read.",
                    icon = Icons.Filled.EmojiEvents,
                )
            }
        }
    }
}

@Composable
private fun AchievementRow(achievement: AchievementDef, state: AppState, unlocked: Boolean) {
    val extras = LocalFidelnaColors.current
    val progress = achievement.progress(state).coerceAtMost(achievement.target)
    val date = state.achievementDates[achievement.id]
    FidelnaCard(
        modifier = Modifier.fillMaxWidth().alpha(if (unlocked) 1f else 0.82f),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                AchievementMedallion(achievement.iconName, unlocked = unlocked, size = 52)
                if (!unlocked) {
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                    }
                }
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        achievement.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    if (unlocked) {
                        TagPill("Unlocked", background = extras.sage, foreground = extras.onSage)
                    } else if (achievement.xp > 0) {
                        TagPill("+${achievement.xp} XP", background = extras.goldSoft, foreground = extras.onGoldSoft)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    achievement.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(9.dp))
                ProgressTrack(
                    progress = if (achievement.target == 0) 1f else progress.toFloat() / achievement.target,
                    height = 6,
                    color = if (unlocked) MaterialTheme.colorScheme.primary else extras.gold,
                )
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (unlocked) "Completed" else "$progress of ${achievement.target}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (unlocked && !date.isNullOrBlank()) {
                        Spacer(Modifier.weight(1f))
                        Text(
                            formatDay(date),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
