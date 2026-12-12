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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.data.AudioLibrary
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.TigrinyaDialect
import com.lamansami7.fidelna.ui.LocalRepository
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.ChipPill
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.IconBubble
import com.lamansami7.fidelna.ui.components.QuotedNote
import com.lamansami7.fidelna.ui.components.ReviewStatusChip
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@Composable
fun DialectComparisonScreen(
    state: AppState,
    onBack: () -> Unit,
) {
    val repository = LocalRepository.current
    val extras = LocalFidelnaColors.current
    DetailScaffold(
        title = "Dialects",
        subtitle = "Eritrean default · Tigray when verified",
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
                            Eyebrow("Language variety", color = extras.gold)
                            Spacer(Modifier.height(5.dp))
                            Text("One language, more than one centre of gravity.", style = MaterialTheme.typography.headlineMedium, color = extras.onForest)
                            Spacer(Modifier.height(5.dp))
                            Text(
                                "Fidelna’s default learning direction is Eritrean Tigrinya. We do not label a voice or word as Tigray unless a speaker identified the variety and a reviewer approved it.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onForest.copy(alpha = 0.7f),
                            )
                        }
                        IconBubble(Icons.Filled.Language, tint = extras.forest, background = extras.gold, size = 50, iconSize = 24)
                    }
                }
            }
            item {
                SectionHeader("Your default")
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf(TigrinyaDialect.ERITREAN, TigrinyaDialect.TIGRAY, TigrinyaDialect.UNSPECIFIED).forEach { dialect ->
                        ChipPill(
                            dialect.shortName,
                            selected = state.dialectPreference == dialect,
                            modifier = Modifier.weight(1f),
                            onClick = { repository.setDialectPreference(dialect) },
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    state.dialectPreference.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                FidelnaCard {
                    Text("What the sources agree on", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(7.dp))
                    listOf(
                        "Tigrinya speech varies phonetically, lexically and grammatically across Eritrea and Tigray.",
                        "The Asmara variety is the one most often used in books, film and news, but no single variety is universally accepted as the only standard.",
                        "The named Asmara and Tigray varieties are described as mutually intelligible.",
                        "A learner should not treat a regional difference as an error.",
                    ).forEach { point ->
                        Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.width(17.dp))
                            Spacer(Modifier.width(7.dp))
                            Text(point, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                FidelnaCard {
                    Text("What we will not invent", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(7.dp))
                    Text(
                        "We do not publish a word-by-word “Eritrean vs Tigray” table without sourced, speaker-verified examples. A difference in spelling, accent or usage is not enough evidence to assign a dialect. The comparison entries below will appear only after review.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                SectionHeader("Verified comparison entries")
                Spacer(Modifier.height(8.dp))
                val eritrean = AudioLibrary.approvedByDialect(TigrinyaDialect.ERITREAN)
                val tigray = AudioLibrary.approvedByDialect(TigrinyaDialect.TIGRAY)
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ReviewStatusChip(com.lamansami7.fidelna.domain.ReviewStatus.PENDING_NATIVE_REVIEW, text = "None approved")
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${eritrean.size} Eritrean · ${tigray.size} Tigray approved clips",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(9.dp))
                    Text(
                        "The catalogue contains ${AudioLibrary.pendingForDialect(TigrinyaDialect.ERITREAN)} Eritrean-intended and ${AudioLibrary.pendingForDialect(TigrinyaDialect.TIGRAY)} Tigray-intended items awaiting review. They are not evidence of dialect.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                FidelnaCard(containerColor = extras.goldSoft.copy(alpha = 0.35f), border = false) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "If you are a native speaker, the contributor studio lets you identify your variety and record a local draft. The draft is not published until a second qualified reviewer approves it.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item {
                QuotedNote("Default: Eritrean Tigrinya. The default is a product learning direction, not a claim that other varieties are incorrect.")
            }
        }
    }
}
