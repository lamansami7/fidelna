package com.lamansami7.fidelna.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamansami7.fidelna.data.CurriculumContent
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.data.LearningPlanner
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.ProgressMath
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.FidelText
import com.lamansami7.fidelna.ui.LocalSpeech
import com.lamansami7.fidelna.ui.components.AchievementMedallion
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.HeroGradient
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.ProgressRing
import com.lamansami7.fidelna.ui.components.ProgressTrack
import com.lamansami7.fidelna.ui.components.ScriptText
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.StreakChip
import com.lamansami7.fidelna.ui.components.TagPill
import com.lamansami7.fidelna.ui.components.WeeklyBars
import com.lamansami7.fidelna.ui.greeting
import com.lamansami7.fidelna.ui.initials
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors
import java.util.Calendar

@Composable
fun HomeScreen(
    state: AppState,
    onNavigate: (String) -> Unit,
    onOpenCharacter: (String) -> Unit,
    onOpenReading: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val speech = LocalSpeech.current
    val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    val fidelOfDay = FidelContent.letters[dayOfYear % FidelContent.letters.size]
    val nextReading = FidelContent.nextReading(state)
    val nextLesson = LearningPlanner.nextCurriculumLesson(state)
    val recommendations = LearningPlanner.recommendations(state, ProgressMath.dayKey(System.currentTimeMillis()))
    val nextAchievements = FidelContent.achievements
        .filter { it.id !in state.achievementsUnlocked }
        .sortedBy { achievement ->
            val progress = achievement.progress(state).coerceAtMost(achievement.target)
            progress.toFloat() / achievement.target
        }
        .reversed()
        .take(3)

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .pageWidth()
                .align(Alignment.TopCenter),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(extras.forest),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        initials(state.name),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = extras.gold,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Eyebrow(greeting(state), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Ready for a little Tigrinya?",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                StreakChip(state.streak)
            }
        }

        item {
            HeroGradient {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Eyebrow("Daily rhythm", color = extras.gold)
                        Spacer(Modifier.height(7.dp))
                        Text(
                            if (state.goalMet) "Goal reached. Beautiful." else "A few minutes today.",
                            style = MaterialTheme.typography.headlineMedium,
                            color = extras.onForest,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (state.goalMet) "Your streak is safe — come back tomorrow for more."
                            else "${state.daily.minutes} of ${state.dailyGoalMinutes} minutes · ${ProgressMath.goalPercent(state.daily.minutes, state.dailyGoalMinutes)}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.onForest.copy(alpha = 0.68f),
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    ProgressRing(
                        progress = state.goalProgress,
                        size = 84,
                        stroke = 7,
                        color = extras.gold,
                        trackColor = extras.onForest.copy(alpha = 0.16f),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                if (state.goalMet) "✓" else state.daily.minutes.toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                color = extras.onForest,
                            )
                            Text(
                                if (state.goalMet) "done" else "min",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp),
                                color = extras.onForest.copy(alpha = 0.65f),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
                Surface(
                    color = extras.onForest.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(15.dp),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onNavigate(Destinations.CHALLENGE) },
                ) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = extras.gold, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(9.dp))
                        Text(
                            if (state.daily.challengeClaimed) "Daily challenge complete"
                            else "Daily challenge · ${FidelContent.dailyTasks.count { FidelContent.dailyProgress(it, state) >= FidelContent.dailyTarget(it, state) }}/4 done",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.onForest,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = extras.onForest, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }

        recommendations.firstOrNull()?.let { recommendation ->
            item {
                SectionHeader("Recommended now", actionLabel = "Plan", onAction = { onNavigate(Destinations.REVIEW) })
                Spacer(Modifier.height(10.dp))
                FidelnaCard(onClick = { onNavigate(recommendation.route) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.AutoAwesome, background = extras.goldSoft, size = 44, iconSize = 21)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(recommendation.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                recommendation.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(recommendation.cta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        item {
            FidelnaCard(
                onClick = {
                    if (nextReading != null) onOpenReading(nextReading.id) else onNavigate(Destinations.ALPHABET)
                },
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(66.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(extras.goldSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (nextReading != null) {
                            FidelText("ሰ", style = MaterialTheme.typography.headlineLarge, color = extras.forest)
                        } else {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = extras.forest)
                        }
                    }
                    Spacer(Modifier.width(15.dp))
                    Column(Modifier.weight(1f)) {
                        Eyebrow(if (nextReading != null) "Continue reading" else "Fidel complete", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            nextReading?.title ?: "Keep your fidel sharp",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            nextReading?.let { "${it.level} · ${it.minutes} min" } ?: "Revisit characters and quizzes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Box(
                        Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Continue", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }

        item {
            SectionHeader("Start something", actionLabel = "Learn", onAction = { onNavigate(Destinations.LEARN) })
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickAction(
                        "Fidel", "${state.learnedCharacters.size} of 32 learned", Icons.Filled.TextFields,
                        extras.sage, Modifier.weight(1f),
                    ) { onNavigate(Destinations.ALPHABET) }
                    QuickAction(
                        "Words", "${state.learnedWords.size} saved", Icons.Filled.Translate,
                        extras.goldSoft, Modifier.weight(1f),
                    ) { onNavigate(Destinations.VOCABULARY) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickAction(
                        "Flashcards", "${state.flashKnown.size} known", Icons.Filled.Style,
                        extras.goldSoft, Modifier.weight(1f),
                    ) { onNavigate(Destinations.FLASHCARDS) }
                    QuickAction(
                        "Quiz", "${state.quizAttempts.size} tried", Icons.Filled.Quiz,
                        extras.sage, Modifier.weight(1f),
                    ) { onNavigate(Destinations.QUIZZES) }
                }
            }
        }

        item {
            FidelnaCard(onClick = { onNavigate(Destinations.CURRICULUM) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble(Icons.Filled.MenuBook, background = extras.sage, size = 46, iconSize = 22)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Eyebrow("Structured learning path")
                        Spacer(Modifier.height(3.dp))
                        Text(
                            nextLesson?.let { "Level ${it.level.order} · ${it.title}" } ?: "Review your learning path",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "${state.completedCurriculum.size} lessons complete · ${nextLesson?.subtitle ?: "keep practising"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text("${state.completedCurriculum.size}/${CurriculumContent.lessons.size}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(11.dp))
                ProgressTrack(
                    progress = state.completedCurriculum.size.toFloat() / CurriculumContent.lessons.size,
                    height = 6,
                )
            }
        }

        item {
            FidelnaCard(
                containerColor = extras.forest,
                contentColor = extras.onForest,
                border = false,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(extras.onForest.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        FidelText(fidelOfDay.base, style = MaterialTheme.typography.displaySmall, color = extras.gold)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Eyebrow("Fidel of the day", color = extras.gold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${fidelOfDay.name} · ${fidelOfDay.latin}",
                            style = MaterialTheme.typography.titleMedium,
                            color = extras.onForest,
                        )
                        Text(
                            fidelOfDay.forms.joinToString("  "),
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 18.sp),
                            color = extras.onForest.copy(alpha = 0.8f),
                            maxLines = 1,
                        )
                    }
                    Surface(
                        onClick = { speech.speak(fidelOfDay.base) },
                        shape = CircleShape,
                        color = extras.gold,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = "Hear ${fidelOfDay.name}",
                                tint = extras.forest,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = { speech.speak(fidelOfDay.base) },
                        color = extras.onForest.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(Modifier.padding(vertical = 11.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Headphones, contentDescription = null, tint = extras.onForest, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Hear it", style = MaterialTheme.typography.labelMedium, color = extras.onForest)
                        }
                    }
                    Surface(
                        onClick = { onOpenCharacter(fidelOfDay.id) },
                        color = extras.gold,
                        shape = RoundedCornerShape(13.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(Modifier.padding(vertical = 11.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            Text("Open lesson", style = MaterialTheme.typography.labelMedium, color = extras.forest)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = extras.forest, modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(
                        "Playback is the device voice (synthetic) until a verified native clip is attached.",
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.onForest.copy(alpha = 0.55f),
                    )
                }
            }
        }

        item {
            FidelnaCard {
                SectionHeader("This week", subtitle = "Minutes of learning")
                Spacer(Modifier.height(14.dp))
                WeeklyBars(state)
                Spacer(Modifier.height(10.dp))
                ProgressTrack(progress = (state.daily.minutes.toFloat() / state.dailyGoalMinutes).coerceIn(0f, 1f), height = 6)
                Spacer(Modifier.height(6.dp))
                Text(
                    "${state.totalMinutes} minutes learned so far",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            SectionHeader("Explore skills", actionLabel = "All", onAction = { onNavigate(Destinations.LEARN) })
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(
                    listOf(
                        ExploreItem("Reading", "Real sentences", Icons.Filled.MenuBook, Destinations.READING, extras.sage),
                        ExploreItem("Writing", "Trace the fidel", Icons.Filled.Draw, Destinations.WRITING, extras.goldSoft),
                        ExploreItem("Listening", "Train your ear", Icons.Filled.Headphones, Destinations.LISTENING, extras.goldSoft),
                        ExploreItem("Speaking", "Find your voice", Icons.Filled.RecordVoiceOver, Destinations.PRONUNCIATION, extras.sage),
                        ExploreItem("Recognition", "Quick recall", Icons.Filled.Psychology, Destinations.RECOGNITION, extras.sage),
                        ExploreItem("Speak", "Audio & coach", Icons.Filled.Mic, Destinations.SPEAK, extras.goldSoft),
                    ),
                ) { item ->
                    ExploreSkillCard(item) { onNavigate(item.route) }
                }
            }
        }

        if (nextAchievements.isNotEmpty()) {
            item {
                SectionHeader("Next rewards", actionLabel = "View all", onAction = { onNavigate(Destinations.ACHIEVEMENTS) })
                Spacer(Modifier.height(12.dp))
                FidelnaCard(padding = androidx.compose.foundation.layout.PaddingValues(16.dp)) {
                    nextAchievements.forEachIndexed { index, achievement ->
                        val progress = achievement.progress(state).coerceAtMost(achievement.target)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AchievementMedallion(achievement.iconName, unlocked = false, size = 44)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(achievement.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.height(4.dp))
                                ProgressTrack(progress = progress.toFloat() / achievement.target, height = 5)
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "$progress/${achievement.target}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (index != nextAchievements.lastIndex) {
                            Spacer(Modifier.height(14.dp))
                        }
                    }
                }
            }
        }

        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(extras.goldSoft.copy(alpha = 0.5f))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = extras.gold, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "“ቀስ ቀስ” (qes qes) means “slowly”. Small steps take you far.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
    }
}

private data class ExploreItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val background: Color,
)

@Composable
private fun QuickAction(
    title: String,
    subtitle: String,
    icon: ImageVector,
    background: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    FidelnaCard(modifier = modifier, onClick = onClick, padding = androidx.compose.foundation.layout.PaddingValues(15.dp)) {
        IconBubble(icon, background = background, size = 42, iconSize = 20)
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun ExploreSkillCard(item: ExploreItem, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.width(152.dp),
    ) {
        Column(Modifier.padding(15.dp)) {
            IconBubble(item.icon, background = item.background, size = 42, iconSize = 20)
            Spacer(Modifier.height(13.dp))
            Text(item.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}
