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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lamansami7.fidelna.data.AudioLibrary
import com.lamansami7.fidelna.domain.AudioCategory
import com.lamansami7.fidelna.domain.AudioClip
import com.lamansami7.fidelna.navigation.DetailScaffold
import com.lamansami7.fidelna.navigation.pageWidth
import com.lamansami7.fidelna.ui.components.AudioPlayerCard
import com.lamansami7.fidelna.ui.components.ChipPill
import com.lamansami7.fidelna.ui.components.ClipPlayButton
import com.lamansami7.fidelna.ui.components.Eyebrow
import com.lamansami7.fidelna.ui.components.FidelnaCard
import com.lamansami7.fidelna.ui.components.ReviewStatusChip
import com.lamansami7.fidelna.ui.components.ScriptText
import com.lamansami7.fidelna.ui.components.SectionHeader
import com.lamansami7.fidelna.ui.components.SyntheticAudioNote
import com.lamansami7.fidelna.ui.theme.LocalFidelnaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioLibraryScreen(onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<AudioCategory?>(null) }
    var selected by remember { mutableStateOf<AudioClip?>(null) }
    val stats = AudioLibrary.stats()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val filtered = AudioLibrary.search(query, category)

    DetailScaffold(
        title = "Audio library",
        subtitle = "${stats.total} catalogue items · ${stats.verifiedNative} verified",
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
                FidelnaCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Native-speaker library")
                            Spacer(Modifier.height(5.dp))
                            Text(
                                "Every recording belongs to a verified speaker — or it is clearly pending.",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        ReviewStatusChip(com.lamansami7.fidelna.domain.ReviewStatus.PENDING_NATIVE_REVIEW, text = "No approved clips yet")
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "This build contains no native-speaker recordings. The catalogue, player, speaker attribution, dialect labels, review state and offline structure are ready for the first approved content pack. Playback here uses the device voice and is marked synthetic.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniLibraryStat("${stats.total}", "items", Modifier.weight(1f))
                        MiniLibraryStat("${stats.bundled}", "bundled", Modifier.weight(1f))
                        MiniLibraryStat("${stats.downloadable}", "downloadable", Modifier.weight(1f))
                    }
                }
            }

            item {
                SyntheticAudioNote()
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search a word, phrase or meaning") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                )
            }

            item {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ChipPill("All", selected = category == null, onClick = { category = null })
                    AudioCategory.entries.forEach { cat ->
                        ChipPill(cat.label, selected = category == cat, onClick = { category = cat })
                    }
                }
            }

            item {
                SectionHeader(
                    "Catalogue",
                    subtitle = "${filtered.size} of ${stats.total} items",
                )
            }

            if (filtered.isEmpty()) {
                item {
                    FidelnaCard {
                        Text("No audio items match that search.", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Try a Tigrinya letter, a transliteration such as “selam”, or an English meaning.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { clip ->
                AudioClipRow(clip = clip, onOpen = { selected = clip })
            }

            item {
                FidelnaCard(containerColor = LocalFidelnaColors.current.goldSoft.copy(alpha = 0.35f), border = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Offline-ready structure",
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "Bundled native clips will play without a network. Remote clips will show a download state and only play when the file is present. No download button is shown for content that does not exist.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    selected?.let { clip ->
        ModalBottomSheet(
            onDismissRequest = { selected = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 30.dp)) {
                AudioPlayerCard(clip = clip)
                Spacer(Modifier.height(10.dp))
                Text(
                    clip.notes.ifBlank { "No recording is attached to this catalogue item yet." },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MiniLibraryStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AudioClipRow(clip: AudioClip, onOpen: () -> Unit) {
    FidelnaCard(onClick = onOpen, padding = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ClipPlayButton(clip = clip)
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                ScriptText(
                    clip.text,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    clip.transliteration,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Text(
                    clip.english,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            ReviewStatusChip(clip.reviewStatus, text = if (clip.isVerifiedNative) "Native" else "Pending")
        }
    }
}
