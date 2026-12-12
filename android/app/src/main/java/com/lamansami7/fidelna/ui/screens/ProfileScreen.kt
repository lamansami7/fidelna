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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.data.FidelContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.components.ChipPill
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PageIntro
import com.lamansami7.fidelna.ui.components.ProgressTrack
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.formatDay
import com.lamansami7.fidelna.ui.formatMinutes
import com.lamansami7.fidelna.ui.initials
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun ProfileScreen(
    state: AppState,
    onNavigate: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val repository = LocalRepository.current
    var editingName by remember { mutableStateOf(false) }
    var draftName by remember { mutableStateOf(state.name) }
    val focus = LocalFocusManager.current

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
                    eyebrow = "Profile",
                    title = "Your learning space.",
                    subtitle = "A quiet record of the language you are building.",
                )
            }

            item {
                FidelnaCard(containerColor = extras.forest, contentColor = extras.onForest, border = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(extras.gold),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                initials(state.name).ifBlank { "ፊ" },
                                style = MaterialTheme.typography.headlineMedium,
                                color = extras.forest,
                            )
                        }
                        Spacer(Modifier.width(15.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                state.name.ifBlank { "Friend" },
                                style = MaterialTheme.typography.headlineSmall,
                                color = extras.onForest,
                            )
                            Text(
                                "Level ${state.level} · ${state.xp} XP",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.7f),
                            )
                            if (state.startedDay != null) {
                                Text(
                                    "Learning since ${formatDay(state.startedDay)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extras.onForest.copy(alpha = 0.55f),
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                draftName = state.name
                                editingName = true
                            },
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit name", tint = extras.gold)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    ProgressTrack(
                        progress = state.levelProgress,
                        height = 7,
                        color = extras.gold,
                        trackColor = extras.onForest.copy(alpha = 0.15f),
                    )
                    Spacer(Modifier.height(15.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProfileStat("${state.streak}", "day streak", Modifier.weight(1f))
                        ProfileStat(formatMinutes(state.totalMinutes), "learned", Modifier.weight(1f))
                        ProfileStat("${state.learnedCharacters.size}", "characters", Modifier.weight(1f))
                    }
                }
            }

            item {
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.LocalFireDepartment, background = extras.goldSoft, size = 44, iconSize = 21)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Daily goal", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${state.dailyGoalMinutes} minutes a day · ${state.daily.minutes} today",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(13.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 10, 15, 20, 30).forEach { minutes ->
                            ChipPill(
                                "$minutes",
                                selected = state.dailyGoalMinutes == minutes,
                                onClick = { repository.setDailyGoal(minutes) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    Spacer(Modifier.height(7.dp))
                    Text(
                        "A smaller goal you keep beats a bigger goal you postpone.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                SectionHeader("Your journey")
                Spacer(Modifier.height(10.dp))
                FidelnaCard(padding = PaddingValues(0.dp)) {
                    ProfileLink(
                        title = "Progress & statistics",
                        subtitle = "Streaks, minutes and skill growth",
                        icon = Icons.Filled.Insights,
                        onClick = { onNavigate(Destinations.PROGRESS) },
                    )
                    ProfileDivider()
                    ProfileLink(
                        title = "Learning path",
                        subtitle = "Five levels · ${state.completedCurriculum.size} lessons complete",
                        icon = Icons.Filled.MenuBook,
                        onClick = { onNavigate(Destinations.CURRICULUM) },
                    )
                    ProfileDivider()
                    ProfileLink(
                        title = "Speak & audio",
                        subtitle = "Pronunciation coach, conversations and native-pending audio",
                        icon = Icons.Filled.Mic,
                        onClick = { onNavigate(Destinations.SPEAK) },
                    )
                    ProfileDivider()
                    ProfileLink(
                        title = "Smart review",
                        subtitle = "Due cards and weak topics",
                        icon = Icons.Filled.Insights,
                        onClick = { onNavigate(Destinations.REVIEW) },
                    )
                    ProfileDivider()
                    ProfileLink(
                        title = "Achievements",
                        subtitle = "${state.achievementsUnlocked.size} of ${FidelContent.achievements.size} unlocked",
                        icon = Icons.Filled.EmojiEvents,
                        onClick = { onNavigate(Destinations.ACHIEVEMENTS) },
                    )
                    ProfileDivider()
                    ProfileLink(
                        title = "Contributor studio",
                        subtitle = "Native-speaker recording and consent",
                        icon = Icons.Filled.Mic,
                        onClick = { onNavigate(Destinations.STUDIO) },
                    )
                    ProfileDivider()
                    ProfileLink(
                        title = "Settings",
                        subtitle = "Theme, daily goal, voice and data",
                        icon = Icons.Filled.Settings,
                        onClick = { onNavigate(Destinations.SETTINGS) },
                    )
                }
            }

            item {
                FidelnaCard {
                    Eyebrow("About Fidelna")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Your journey to Tigrinya starts here.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "A calm, independent learning companion for the fidel, everyday vocabulary, conversations and real Tigrinya. Native audio is clearly labelled pending until verified. No account, no ads, no tracking.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            "Version 1.0.0 · Native audio review in progress",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                QuotedNote("Progress is saved on this device. Clearing app data or resetting progress in Settings cannot be undone.")
            }
        }
    }

    if (editingName) {
        AlertDialog(
            onDismissRequest = { editingName = false },
            title = { Text("What should we call you?") },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it.take(40) },
                    singleLine = true,
                    label = { Text("Name") },
                    placeholder = { Text("Optional") },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        repository.setName(draftName)
                        focus.clearFocus()
                        editingName = false
                    }),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    repository.setName(draftName)
                    focus.clearFocus()
                    editingName = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingName = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ProfileStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(13.dp))
            .background(LocalFidelnaColors.current.onForest.copy(alpha = 0.09f))
            .padding(vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = LocalFidelnaColors.current.onForest)
        Text(label, style = MaterialTheme.typography.labelSmall, color = LocalFidelnaColors.current.onForest.copy(alpha = 0.6f))
    }
}

@Composable
private fun ProfileLink(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBubble(icon, background = LocalFidelnaColors.current.sage, size = 40, iconSize = 19)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun ProfileDivider() {
    Spacer(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 66.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    )
}
