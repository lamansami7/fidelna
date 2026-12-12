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
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lamansami7.fidelna.data.AudioLibrary
import com.lamansami7.fidelna.data.ConversationContent
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.navigation.Destinations
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.PageIntro
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.ReviewStatusChip
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.TagPill
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun SpeakHubScreen(
    state: AppState,
    onNavigate: (String) -> Unit,
) {
    val extras = LocalFidelnaColors.current
    val stats = AudioLibrary.stats()
    val pending = stats.pending
    val conversationDone = state.completedConversations.size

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
                    eyebrow = "Speak",
                    title = "Hear it. Say it. Own it.",
                    subtitle = "Authentic audio comes first. When a native recording is not yet available, Fidelna says so instead of pretending.",
                )
            }

            item {
                FidelnaCard(containerColor = extras.forest, contentColor = extras.onForest, border = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Native audio library", color = extras.gold)
                            Spacer(Modifier.height(5.dp))
                            Text(
                                if (stats.verifiedNative == 0) "Recordings are being prepared."
                                else "${stats.verifiedNative} verified recordings available",
                                style = MaterialTheme.typography.headlineMedium,
                                color = extras.onForest,
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                if (stats.verifiedNative == 0)
                                    "Every entry is labelled pending native review. Playback currently uses the device voice as a synthetic fallback."
                                else "$pending entries still await native review.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.72f),
                            )
                        }
                        IconBubble(
                            Icons.Filled.GraphicEq,
                            tint = extras.forest,
                            background = extras.gold,
                            size = 56,
                            iconSize = 27,
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatChip("${stats.total}", "catalogue items", Modifier.weight(1f))
                        StatChip("0", "native verified", Modifier.weight(1f))
                        StatChip("$pending", "pending review", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpeakAction(
                            "Open audio library",
                            Icons.Filled.Headphones,
                            Modifier.weight(1f),
                        ) { onNavigate(Destinations.AUDIO) }
                        SpeakAction(
                            "Downloads",
                            Icons.Filled.CloudDownload,
                            Modifier.weight(1f),
                        ) { onNavigate(Destinations.DOWNLOADS) }
                    }
                }
            }

            item {
                SectionHeader("Practice your voice", subtitle = "Listen, compare and repeat — without fake scores")
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SpeakCard(
                            title = "Pronunciation coach",
                            subtitle = "Record, compare, optional transcription",
                            icon = Icons.Filled.Mic,
                            background = extras.goldSoft,
                            modifier = Modifier.weight(1f),
                        ) { onNavigate(Destinations.coach()) }
                        SpeakCard(
                            title = "Listen & repeat",
                            subtitle = "${state.pronunciationSessions} sessions completed",
                            icon = Icons.Filled.RecordVoiceOver,
                            background = extras.sage,
                            modifier = Modifier.weight(1f),
                        ) { onNavigate(Destinations.PRONUNCIATION) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SpeakCard(
                            title = "Conversations",
                            subtitle = "$conversationDone of ${ConversationContent.conversations.size} practised",
                            icon = Icons.Filled.People,
                            background = extras.sage,
                            modifier = Modifier.weight(1f),
                        ) { onNavigate(Destinations.CONVERSATIONS) }
                        SpeakCard(
                            title = "Listening drills",
                            subtitle = "${state.listeningSessions} sessions",
                            icon = Icons.Filled.Headphones,
                            background = extras.goldSoft,
                            modifier = Modifier.weight(1f),
                        ) { onNavigate(Destinations.LISTENING) }
                    }
                }
            }

            item {
                SectionHeader("Audio and dialect", subtitle = "Verified sources, transparent labels")
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SpeakWideCard(
                        title = "Dialect comparison",
                        subtitle = "Eritrean default · Tigray included only when verified",
                        icon = Icons.Filled.Language,
                    ) { onNavigate(Destinations.DIALECTS) }
                    SpeakWideCard(
                        title = "Contributor studio",
                        subtitle = "Speak? Apply, consent and record a local take for review.",
                        icon = Icons.Filled.VolumeUp,
                    ) { onNavigate(Destinations.STUDIO) }
                    SpeakWideCard(
                        title = "Reading aloud",
                        subtitle = "Sentences with native-pending playback",
                        icon = Icons.Filled.AutoStories,
                    ) { onNavigate(Destinations.READING) }
                }
            }

            item {
                FidelnaCard(containerColor = extras.goldSoft.copy(alpha = 0.4f), border = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ReviewStatusChip(com.lamansami7.fidelna.domain.ReviewStatus.PENDING_NATIVE_REVIEW)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "What “pending” means",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "A script can be written carefully and still need a native speaker to check pronunciation, gemination and dialect. Pending entries are not presented as authentic recordings, and no synthetic voice is labelled Eritrean or Tigray.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                QuotedNote(
                    "Fidelna never uploads a recording without an explicit action and consent. Local takes can be deleted at any time.",
                    icon = Icons.Filled.Storage,
                )
            }
        }
    }
}

@Composable
private fun StatChip(value: String, label: String, modifier: Modifier = Modifier) {
    val extras = LocalFidelnaColors.current
    Column(
        modifier
            .clip(RoundedCornerShape(13.dp))
            .background(extras.onForest.copy(alpha = 0.08f))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = extras.onForest)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = extras.onForest.copy(alpha = 0.62f),
            maxLines = 1,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

@Composable
private fun SpeakAction(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = LocalFidelnaColors.current.onForest.copy(alpha = 0.11f),
        modifier = modifier,
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = LocalFidelnaColors.current.gold, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(7.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = LocalFidelnaColors.current.onForest)
        }
    }
}

@Composable
private fun SpeakCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    background: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    FidelnaCard(modifier = modifier, onClick = onClick, padding = PaddingValues(15.dp)) {
        IconBubble(icon, background = background, size = 42, iconSize = 20)
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
        )
    }
}

@Composable
private fun SpeakWideCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    FidelnaCard(onClick = onClick, padding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(icon, background = LocalFidelnaColors.current.sage, size = 42, iconSize = 20)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
