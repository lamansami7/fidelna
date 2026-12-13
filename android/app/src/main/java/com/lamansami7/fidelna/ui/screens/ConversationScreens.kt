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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.data.AudioLibrary
import com.lamansami7.fidelna.data.ConversationContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.Conversation
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.ui.components.ClipPlayButton
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PrimaryButton
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.ReviewStatusChip
import com.lamansami7.fidelna.ui.components.ScriptText
import com.lamansami7.fidelna.ui.components.SecondaryButton
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.SyntheticAudioNote
import com.lamansami7.fidelna.ui.components.TagPill
import com.lamansami7.fidelna.ui.rememberHaptics
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun ConversationsScreen(
    state: AppState,
    onBack: () -> Unit,
    onOpenConversation: (String) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    DetailScaffold(
        title = "Conversations",
        subtitle = "Role-play real everyday situations",
        onBack = onBack,
    ) { _ ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().pageWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                FidelnaCard(containerColor = extras.forest, contentColor = extras.onForest, border = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBubble(Icons.Filled.People, tint = extras.forest, background = extras.gold, size = 50, iconSize = 24)
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Speaking in context", color = extras.gold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${state.completedConversations.size} of ${ConversationContent.conversations.size} conversations practised",
                                style = MaterialTheme.typography.titleMedium,
                                color = extras.onForest,
                            )
                            Text(
                                "Read each role, answer the checks, then choose or record a reply.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.7f),
                            )
                        }
                    }
                }
            }
            item { SyntheticAudioNote() }
            items(ConversationContent.conversations, key = { it.id }) { conversation ->
                val completed = conversation.id in state.completedConversations
                FidelnaCard(onClick = { onOpenConversation(conversation.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(if (completed) extras.forest else extras.goldSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (completed) Icon(Icons.Filled.Check, contentDescription = null, tint = extras.gold)
                            else Text("${conversation.level.order}", style = MaterialTheme.typography.titleMedium, color = extras.onGoldSoft)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(conversation.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${conversation.setting} · ${conversation.turns.size} turns",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (completed) TagPill("Practised", background = extras.sage, foreground = extras.onSage) else ReviewStatusChip(conversation.reviewStatus)
                    }
                    Spacer(Modifier.height(9.dp))
                    Text(
                        conversation.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                SecondaryButton(
                    text = "Open pronunciation coach",
                    icon = Icons.Filled.Mic,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onNavigate(Destinations.coach()) },
                )
            }
            item {
                QuotedNote(
                    "Conversation scripts are learning drafts, pending native review. Roles are not recordings from real people, and no dialect is claimed for synthetic playback.",
                )
            }
        }
    }
}

@Composable
fun ConversationDetailScreen(
    conversationId: String,
    state: AppState,
    onBack: () -> Unit,
    onOpenConversation: (String) -> Unit,
    onNavigate: (String) -> Unit,
) {
    val conversation = ConversationContent.conversation(conversationId)
    val repository = LocalRepository.current
    val haptic = rememberHaptics()
    val extras = LocalFidelnaColors.current
    DetailScaffold(
        title = conversation?.title ?: "Conversation",
        subtitle = conversation?.level?.title,
        onBack = onBack,
    ) { _ ->
        if (conversation == null) {
            Column(Modifier.fillMaxSize().padding(24.dp)) {
                Text("This conversation could not be found.", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                SecondaryButton("Back", onBack)
            }
            return@DetailScaffold
        }
        val completed = conversation.id in state.completedConversations
        var showTranslations by remember(conversation.id) { mutableStateOf(true) }
        val answers = remember(conversation.id) { mutableStateMapOf<Int, Int>() }
        var practiceSelection by remember(conversation.id) { mutableStateOf<Int?>(null) }
        var justCompleted by remember { mutableStateOf(false) }
        val allAnswered = answers.size == conversation.questions.size

        LazyColumn(
            modifier = Modifier.fillMaxSize().pageWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            item {
                FidelnaCard(containerColor = extras.forest, contentColor = extras.onForest, border = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Situation", color = extras.gold)
                            Spacer(Modifier.height(4.dp))
                            Text(conversation.description, style = MaterialTheme.typography.bodySmall, color = extras.onForest.copy(alpha = 0.75f))
                        }
                        if (completed) TagPill("Practised", background = extras.gold, foreground = extras.forest)
                    }
                }
            }
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 15.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Show translations", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(
                        checked = showTranslations,
                        onCheckedChange = { showTranslations = it },
                    )
                }
            }
            item {
                Text(
                    "Use the play buttons to hear the synthetic fallback. Verified native audio will replace it when a reviewed recording is attached.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(conversation.turns.size) { index ->
                val turn = conversation.turns[index]
                FidelnaCard(padding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (turn.speaker == "A") extras.sage else extras.goldSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(turn.speaker, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            turn.role,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        val clip = AudioLibrary.forText(turn.tigrinya)
                        if (clip != null) ClipPlayButton(clip, modifier = Modifier.size(36.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    ScriptText(turn.tigrinya, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(3.dp))
                    Text(turn.transliteration, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (showTranslations) {
                        Text(turn.english, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            item {
                SectionHeader("Check the conversation")
                Spacer(Modifier.height(8.dp))
            }
            conversation.questions.forEachIndexed { questionIndex, question ->
                item(key = "cq_$questionIndex") {
                    val selected = answers[questionIndex]
                    FidelnaCard {
                        Text(question.prompt, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        question.options.forEachIndexed { optionIndex, option ->
                            val revealed = selected != null
                            val isCorrect = optionIndex == question.correctIndex
                            val isSelected = optionIndex == selected
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        when {
                                            revealed && isCorrect -> extras.sage
                                            revealed && isSelected -> MaterialTheme.colorScheme.errorContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        },
                                    )
                                    .then(
                                        if (selected == null) Modifier.clickable {
                                            answers[questionIndex] = optionIndex
                                            haptic(
                                                if (isCorrect) HapticFeedbackType.LongPress
                                                else HapticFeedbackType.TextHandleMove,
                                            )
                                        } else Modifier,
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(option, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                if (revealed && (isCorrect || isSelected)) {
                                    Icon(
                                        if (isCorrect) Icons.Filled.CheckCircle else Icons.Filled.People,
                                        contentDescription = null,
                                        tint = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                        if (selected != null) {
                            Spacer(Modifier.height(7.dp))
                            Text(question.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item {
                FidelnaCard(containerColor = extras.sage.copy(alpha = 0.55f), border = false) {
                    Text("Your reply", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(5.dp))
                    Text(conversation.practice.prompt, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(9.dp))
                    conversation.practice.options.forEachIndexed { index, option ->
                        val revealed = practiceSelection != null
                        val correct = index == conversation.practice.correctIndex
                        val selected = practiceSelection == index
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        revealed && correct -> extras.sage
                                        revealed && selected -> MaterialTheme.colorScheme.errorContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    },
                                )
                                .then(
                                    if (practiceSelection == null) Modifier.clickable { practiceSelection = index } else Modifier,
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ScriptText(option, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            if (revealed && (correct || selected)) {
                                Icon(
                                    if (correct) Icons.Filled.CheckCircle else Icons.Filled.People,
                                    contentDescription = null,
                                    tint = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                    if (practiceSelection != null) {
                        Spacer(Modifier.height(7.dp))
                        Text(conversation.practice.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        SecondaryButton(
                            text = "Record this reply",
                            icon = Icons.Filled.Mic,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onNavigate(Destinations.coach(conversation.practice.replyText)) },
                        )
                    }
                }
            }

            item {
                if (!completed) {
                    PrimaryButton(
                        text = if (allAnswered && practiceSelection != null) "Mark conversation practised" else "Answer and choose a reply",
                        enabled = allAnswered && practiceSelection != null,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            repository.completeConversation(conversation.id, conversation.title)
                            haptic(HapticFeedbackType.LongPress)
                            justCompleted = true
                        },
                    )
                } else {
                    SecondaryButton(
                        text = if (justCompleted) "Practised ✓ Next conversation" else "Next conversation",
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val next = ConversationContent.conversations.firstOrNull {
                                it.id != conversation.id && it.id !in state.completedConversations
                            }
                            if (next != null) onOpenConversation(next.id) else onNavigate(Destinations.SPEAK)
                        },
                    )
                }
            }

            item {
                ReviewStatusChip(conversation.reviewStatus)
            }
        }
    }
}
