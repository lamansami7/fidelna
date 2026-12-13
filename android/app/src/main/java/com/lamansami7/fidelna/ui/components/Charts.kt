package com.lamansami7.fidelna.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.ProgressMath
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

fun achievementIcon(name: String): ImageVector = when (name) {
    "flag" -> Icons.Filled.Flag
    "alphabet" -> Icons.Filled.TextFields
    "crown" -> Icons.Filled.EmojiEvents
    "book" -> Icons.Filled.MenuBook
    "cards" -> Icons.Filled.Style
    "flame" -> Icons.Filled.LocalFireDepartment
    "fire" -> Icons.Filled.Whatshot
    "target" -> Icons.Filled.TrackChanges
    "quiz" -> Icons.Filled.Quiz
    "reader" -> Icons.Filled.AutoStories
    "pen" -> Icons.Filled.Draw
    "headphones" -> Icons.Filled.Headphones
    "mic" -> Icons.Filled.Mic
    "sun" -> Icons.Filled.WbSunny
    "calendar" -> Icons.Filled.CalendarMonth
    "star" -> Icons.Filled.Star
    "spark" -> Icons.Filled.AutoAwesome
    "school" -> Icons.Filled.School
    "route" -> Icons.Filled.Route
    "people" -> Icons.Filled.People
    "compass" -> Icons.Filled.Explore
    else -> Icons.Filled.Star
}

fun skillIcon(route: String): ImageVector = when (route) {
    "alphabet" -> Icons.Filled.TextFields
    "vocabulary" -> Icons.Filled.Translate
    "reading" -> Icons.Filled.MenuBook
    "writing" -> Icons.Filled.Draw
    "listening" -> Icons.Filled.Headphones
    "pronunciation" -> Icons.Filled.RecordVoiceOver
    "flashcards" -> Icons.Filled.Style
    "quiz" -> Icons.Filled.Quiz
    "recognition" -> Icons.Filled.Psychology
    else -> Icons.Filled.AutoStories
}

@Composable
fun AchievementMedallion(
    iconName: String,
    unlocked: Boolean,
    modifier: Modifier = Modifier,
    size: Int = 46,
) {
    val extras = LocalFidelnaColors.current
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size * 0.32f).dp))
            .background(
                if (unlocked) extras.goldSoft else MaterialTheme.colorScheme.surfaceVariant,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            achievementIcon(iconName),
            contentDescription = null,
            tint = if (unlocked) extras.onGoldSoft else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.size((size * 0.5f).dp),
        )
    }
}

@Composable
fun WeeklyBars(state: AppState, modifier: Modifier = Modifier) {
    val today = ProgressMath.dayKey(System.currentTimeMillis())
    val days = ProgressMath.weekDayKeys(today)
    val extras = LocalFidelnaColors.current
    val values = days.map { state.weeklyMinutes[it] ?: 0 }
    val maxValue = maxOf(state.dailyGoalMinutes, values.maxOrNull() ?: 0, 1)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(128.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        days.forEachIndexed { index, day ->
            val value = values[index]
            val target = (value.toFloat() / maxValue).coerceIn(0.06f, 1f)
            val animated by animateFloatAsState(
                targetValue = target,
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                label = "bar$day",
            )
            val isToday = day == today
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Bottom,
            ) {
                Text(
                    value.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (value > 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .width(20.dp)
                        .height((78 * animated).dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isToday) extras.gold
                            else if (value > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                            else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    ProgressMath.shortWeekday(day),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun SkillProgressRows(state: AppState, modifier: Modifier = Modifier) {
    val characters = FidelContent.letters.size
    val vocab = FidelContent.vocabulary.size
    val readings = FidelContent.readings.size
    val quizzes = FidelContent.quizzes.size
    val rows = listOf(
        Triple("Fidel", state.learnedCharacters.size to characters, MaterialTheme.colorScheme.primary),
        Triple("Vocabulary", state.learnedWords.size to vocab, LocalFidelnaColors.current.terracotta),
        Triple("Reading", state.completedReadings.size to readings, LocalFidelnaColors.current.gold),
        Triple("Writing", state.writingPractices.size to 8, MaterialTheme.colorScheme.primary),
        Triple("Listening", state.listeningSessions.coerceAtMost(5) to 5, LocalFidelnaColors.current.terracotta),
        Triple("Speaking", state.pronunciationSessions.coerceAtMost(5) to 5, LocalFidelnaColors.current.gold),
        Triple("Quizzes", state.quizAttempts.size.coerceAtMost(quizzes) to quizzes, MaterialTheme.colorScheme.primary),
        Triple("Lessons", state.completedCurriculum.size to FidelContent.curriculumSize, LocalFidelnaColors.current.success),
        Triple("Conversations", state.completedConversations.size to FidelContent.conversationCount, LocalFidelnaColors.current.terracotta),
    )
    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        rows.forEach { (label, pair, color) ->
            val (done, total) = pair
            Column {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "$done / $total",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(6.dp))
                ProgressTrack(
                    progress = if (total == 0) 0f else done.toFloat() / total,
                    height = 7,
                    color = color,
                )
            }
        }
    }
}

@Composable
fun CharacterMasteryGrid(state: AppState, modifier: Modifier = Modifier, columns: Int = 8) {
    val letters = FidelContent.letters
    val extras = LocalFidelnaColors.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        letters.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { letter ->
                    val learned = letter.id in state.learnedCharacters
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (learned) extras.forest
                                else MaterialTheme.colorScheme.surfaceVariant,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        FidelText(
                            letter.base,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (learned) extras.onForest else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        )
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun MiniGoalStrip(state: AppState, modifier: Modifier = Modifier) {
    val extras = LocalFidelnaColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (state.goalMet) extras.sage else extras.goldSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (state.goalMet) Icons.Filled.Star else Icons.Filled.WbSunny,
                contentDescription = null,
                tint = if (state.goalMet) extras.onSage else extras.onGoldSoft,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (state.goalMet) "Daily goal complete" else "Today's goal",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                "${state.daily.minutes} of ${state.dailyGoalMinutes} min · ${ProgressMath.goalPercent(state.daily.minutes, state.dailyGoalMinutes)}%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(Modifier.width(94.dp)) {
            ProgressTrack(
                progress = state.goalProgress,
                height = 6,
                color = if (state.goalMet) extras.success else MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
fun StreakChip(days: Int, modifier: Modifier = Modifier) {
    val extras = LocalFidelnaColors.current
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Filled.LocalFireDepartment,
            contentDescription = "Study streak",
            tint = extras.terracotta,
            modifier = Modifier.size(17.dp),
        )
        Spacer(Modifier.width(5.dp))
        Text(
            if (days == 1) "1 day" else "$days days",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun IconLabelRow(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun DotDivider(color: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)) {
    Text("·", style = MaterialTheme.typography.bodySmall, color = color)
}
